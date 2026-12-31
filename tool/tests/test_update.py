import io
import json
import shutil
import urllib.error
import urllib.request
from pathlib import Path

import pytest
from conftest import FIXTURES, Phones, Program, StandIn, edit

from semaphone import config, update

# The made-up certificates of Clock, Notes, and the two store apps.
CLOCK, NOTES, STORE = "ab" * 32, "cd" * 32, "ef" * 32
TOKEN = "made-up-token"

# Each stand-in reads a made-up APK, which is one line: its package, version, and certificate.
APKSIGNER = """\
[ "$1 $2 $3 $4" = "verify --min-sdk-version 37 --print-certs" ] || exit 99
read -r package version cert < "$5"
echo "V3.0 Signer: certificate SHA-256 digest: $cert"
"""
AAPT2 = """\
[ "$1 $2" = "dump badging" ] || exit 99
read -r package version cert < "$3"
echo "package: name='$package' versionCode='$version' versionName='1'"
"""


@pytest.fixture
def setup(tmp_path: Path) -> Path:
    settings = tmp_path / "apkeep.ini"
    settings.write_text(f"[google]\naas_token = {TOKEN}\n")
    settings.chmod(0o600)
    return Path(shutil.copy(FIXTURES / "update/setup.toml", tmp_path))


class GitHub:
    """Two repos' releases, and the files in them."""

    def __init__(self) -> None:
        self.opened: list[str] = []
        self.pages: dict[str, bytes] = {}
        self.publish("clock", ("clock-43.apk", f"com.example.clock 43 {CLOCK}"))
        self.publish("notes", ("notes.apk", f"com.example.notes 5 {NOTES}"))

    def publish(self, repo: str, *files: tuple[str, str], **changes: object) -> None:
        """Make this the repo's only release."""
        self.releases(repo, self.release(repo, "2026-01-02", *files) | changes)

    def release(self, repo: str, date: str, *files: tuple[str, str]) -> dict:
        assets = []
        for name, content in files:
            url = f"https://github.com/example/{repo}/releases/download/{date}/{name}"
            self.pages[url] = f"{content}\n".encode()
            assets.append({"name": name, "browser_download_url": url})
        return {"draft": False, "prerelease": False, "published_at": date, "assets": assets}

    def releases(self, repo: str, *releases: dict) -> None:
        url = f"https://api.github.com/repos/example/{repo}/releases?per_page=100"
        self.pages[url] = json.dumps(releases).encode()

    def open(self, url: str) -> io.BytesIO:
        self.opened.append(url)
        if url not in self.pages:
            raise OSError("no network")
        return io.BytesIO(self.pages[url])


@pytest.fixture(autouse=True)
def github(monkeypatch: pytest.MonkeyPatch) -> GitHub:
    stand_in = GitHub()
    monkeypatch.setattr(update, "open_url", stand_in.open)
    return stand_in


def store_app(program: Program, log: Path, *files: str, says: str = "") -> None:
    """Set up an apkeep that saves these files as a split app, and logs its arguments."""
    says = says or "com.example.music downloaded successfully!"
    saves = "".join(
        f'echo "{content}" > "$folder/com.example.music.{number}.apk"\n'
        for number, content in enumerate(files)
    )
    program(
        "apkeep",
        f'echo "$*" >> {log}\nfor out; do :; done\nfolder="$out/com.example.music"\n'
        f'mkdir "$folder"\n{saves}echo "{TOKEN}" >&2\necho "{says}"\n',
    )


@pytest.fixture
def apkeep_log(program: Program, tmp_path: Path) -> Path:
    program("apksigner", APKSIGNER)
    program("aapt2", AAPT2)
    log = tmp_path / "apkeep.log"
    store_app(program, log, f"com.example.music 8 {STORE}", f"com.example.music 8 {STORE}")
    return log


pytestmark = pytest.mark.usefixtures("apkeep_log")


def installs(phone: StandIn) -> list[tuple[str, ...]]:
    """Every install, with each file by its name, after checking what no call may hold."""
    calls = [call[2:] for call in phone.calls()]
    for call in calls:
        words = " ".join(call).split()
        assert "uninstall" not in words
        assert "-d" not in words
    return [
        tuple(Path(word).name for word in call) for call in calls if call[0].startswith("install")
    ]


def record(phone: StandIn) -> str:
    path = phone.setup.parent / "records/example.toml"
    return path.read_text() if path.exists() else ""


CLOCK_INSTALL = ("install", "-r", "com.example.clock.apk")
NOTES_INSTALL = ("install", "-r", "com.example.notes.apk")


def test_github_apps_come_before_the_named_store_app(
    stand_in: Phones, apkeep_log: Path, capsys: pytest.CaptureFixture[str]
):
    phone = stand_in("update/phone")
    assert phone.run("update", "example", "Music") == 0
    music = ("install-multiple", "-r", "com.example.music.0.apk", "com.example.music.1.apk")
    assert installs(phone) == [CLOCK_INSTALL, NOTES_INSTALL, music]
    assert record(phone) == (
        '"com.example.clock" = 43\n"com.example.music" = 8\n"com.example.notes" = 5\n'
    )
    options = f"-d google-play -o split_apk=true -i {phone.setup.parent}/apkeep.ini"
    assert apkeep_log.read_text().startswith(f"-a com.example.music {options} /")
    said = capsys.readouterr()
    assert TOKEN not in said.out + said.err + apkeep_log.read_text()


def test_a_store_app_is_left_alone_unless_it_is_named(stand_in: Phones, apkeep_log: Path):
    phone = stand_in("update/phone")
    assert phone.run("update", "example") == 0
    assert installs(phone) == [CLOCK_INSTALL, NOTES_INSTALL]
    assert not apkeep_log.exists()


@pytest.mark.parametrize("name", ["Clock", "Phone", "Other"])
def test_only_one_of_the_phones_store_apps_can_be_named(
    stand_in: Phones, capsys: pytest.CaptureFixture[str], name: str
):
    phone = stand_in("update/phone")
    assert phone.run("update", "example", name) == 2
    assert "isn't one of this phone's store apps" in capsys.readouterr().err
    assert phone.calls() == []


@pytest.mark.parametrize("app", ["clock", "notes"])
def test_a_certificate_that_differs_is_refused(
    stand_in: Phones, github: GitHub, capsys: pytest.CaptureFixture[str], app: str
):
    """Clock is compared with its installed copy, and Notes with its pin."""
    name = "notes.apk" if app == "notes" else "clock-43.apk"
    github.publish(app, (name, f"com.example.{app} 99 {STORE}"))
    phone = stand_in("update/phone")
    assert phone.run("update", "example") == 2
    assert "refused: the file isn't signed by the key" in capsys.readouterr().err
    assert installs(phone) == ([] if app == "clock" else [CLOCK_INSTALL])


def test_the_pin_is_used_before_the_installed_copy(
    stand_in: Phones, setup: Path, capsys: pytest.CaptureFixture[str]
):
    edit(setup, 'file = "clock-*[0-9].apk"', f'file = "clock-*[0-9].apk"\ncert_sha256 = "{NOTES}"')
    phone = stand_in("update/phone")
    assert phone.run("update", "example") == 2
    assert "pinned in the setup file" in capsys.readouterr().err
    assert len(phone.calls()) == 1


def test_a_missing_app_with_no_pin_stops_the_run_before_any_install(
    stand_in: Phones, setup: Path, github: GitHub, capsys: pytest.CaptureFixture[str]
):
    edit(setup, 'cert_sha256 = "CD:', 'other = "CD:')
    phone = stand_in("update/phone")
    assert phone.run("update", "example") == 2
    assert "pins no certificate" in capsys.readouterr().err
    assert installs(phone) == []
    assert github.opened == []


def test_the_run_stops_at_the_first_failure(
    stand_in: Phones, github: GitHub, capsys: pytest.CaptureFixture[str]
):
    phone = stand_in("update/install-fails")
    assert phone.run("update", "example", "Music") == 2
    assert "stopped at Clock: adb install failed" in capsys.readouterr().err
    assert installs(phone) == [CLOCK_INSTALL]
    assert not any("notes" in url for url in github.opened)
    assert record(phone) == ""


def test_a_failure_keeps_the_record_of_the_apps_before_it(stand_in: Phones, github: GitHub):
    github.pages = {url: page for url, page in github.pages.items() if "notes" not in url}
    phone = stand_in("update/phone")
    assert phone.run("update", "example", "Music") == 2
    assert installs(phone) == [CLOCK_INSTALL]
    assert record(phone) == '"com.example.clock" = 43\n'


@pytest.mark.parametrize("version", [41, 42])
def test_a_file_no_newer_than_the_phones_is_not_installed(
    stand_in: Phones, setup: Path, github: GitHub, version: int
):
    edit(setup, '"Notes", ', "")
    github.publish("clock", ("clock-1.apk", f"com.example.clock {version} {CLOCK}"))
    phone = stand_in("update/phone")
    assert phone.run("update", "example") == 0
    assert installs(phone) == []
    assert record(phone) == '"com.example.clock" = 42\n'


def test_a_phone_that_keeps_its_old_version_is_a_failure(
    stand_in: Phones, github: GitHub, capsys: pytest.CaptureFixture[str]
):
    github.publish("clock", ("clock-44.apk", f"com.example.clock 44 {CLOCK}"))
    phone = stand_in("update/phone")
    assert phone.run("update", "example") == 2
    assert "doesn't say it has version 44" in capsys.readouterr().err
    assert record(phone) == ""


def test_another_apps_file_is_refused(
    stand_in: Phones, github: GitHub, capsys: pytest.CaptureFixture[str]
):
    github.publish("clock", ("clock-43.apk", f"com.example.other 43 {CLOCK}"))
    phone = stand_in("update/phone")
    assert phone.run("update", "example") == 2
    assert "the file isn't com.example.clock" in capsys.readouterr().err
    assert installs(phone) == []


@pytest.mark.parametrize(
    ("files", "says", "reason"),
    [
        ([f"com.example.music 8 {STORE}", f"com.example.music 8 {CLOCK}"], "", "isn't signed by"),
        ([f"com.example.music 8 {STORE}", f"com.example.music 9 {STORE}"], "", "all one version"),
        ([f"com.example.music 8 {STORE}"], f"Skipping {TOKEN}", "didn't download"),
        ([], "", "didn't download"),
    ],
)
def test_a_bad_store_download_is_refused(
    stand_in: Phones,
    program: Program,
    tmp_path: Path,
    capsys: pytest.CaptureFixture[str],
    files: list[str],
    says: str,
    reason: str,
):
    store_app(program, tmp_path / "apkeep.log", *files, says=says)
    phone = stand_in("update/phone")
    assert phone.run("update", "example", "Music") == 2
    said = capsys.readouterr()
    assert reason in said.err
    assert TOKEN not in said.out + said.err
    assert installs(phone) == [CLOCK_INSTALL, NOTES_INSTALL]


def test_a_store_app_needs_apkeeps_settings(
    stand_in: Phones, setup: Path, capsys: pytest.CaptureFixture[str]
):
    (setup.parent / "apkeep.ini").unlink()
    phone = stand_in("update/phone")
    assert phone.run("update", "example", "Music") == 2
    assert "has no apkeep.ini" in capsys.readouterr().err
    assert phone.calls() == []


def test_a_token_others_can_read_is_refused(
    stand_in: Phones, setup: Path, capsys: pytest.CaptureFixture[str]
):
    (setup.parent / "apkeep.ini").chmod(0o640)
    phone = stand_in("update/phone")
    assert phone.run("update", "example", "Music") == 2
    assert "set its mode to 600" in capsys.readouterr().err
    assert phone.calls() == []


@pytest.mark.parametrize(
    ("manager", "wanted"), [("none", [CLOCK_INSTALL, NOTES_INSTALL]), ("Vault", [CLOCK_INSTALL])]
)
def test_a_password_manager_replaces_authenticator(
    stand_in: Phones,
    setup: Path,
    monkeypatch: pytest.MonkeyPatch,
    manager: str,
    wanted: list[tuple[str, ...]],
):
    """Notes plays Authenticator."""
    monkeypatch.setattr(update, "AUTHENTICATOR", "com.example.notes")
    edit(setup, 'password_manager = "none"', f'password_manager = "{manager}"')
    phone = stand_in("update/phone")
    assert phone.run("update", "example") == 0
    assert installs(phone) == wanted


@pytest.mark.parametrize(
    ("old", "new", "reason"),
    [
        ('repo = "example/clock"', "", "needs a 'repo'"),
        ("example/clock", "example/clock/../x", "needs a 'repo'"),
        ('file = "clock-*[0-9].apk"', "", "needs a 'repo'"),
        ('"com.example.clock"', '"-com.example.clock"', "isn't an Android package name"),
        ('"CD:CD:', '"CD:', "isn't a SHA-256"),
    ],
)
def test_a_wrong_setup_file_is_refused_before_any_adb_call(
    stand_in: Phones,
    setup: Path,
    capsys: pytest.CaptureFixture[str],
    old: str,
    new: str,
    reason: str,
):
    edit(setup, old, new)
    phone = stand_in("update/phone")
    assert phone.run("update", "example") == 2
    assert reason in capsys.readouterr().err
    assert phone.calls() == []


def newest_file(github: GitHub, setup: Path, *releases: dict) -> str:
    return update._newest_file(config.load(setup, "example").app("Clock"), list(releases))


def test_the_newest_full_release_with_a_matching_file_is_used(github: GitHub, setup: Path):
    early = github.release("clock", "2026-01-01", ("clock-1.apk", ""))
    right = github.release("clock", "2026-01-02", ("clock-2.apk", ""), ("clock-2-hw.apk", ""))
    other = github.release("clock", "2026-01-03", ("alarm-3.apk", ""))
    trial = github.release("clock", "2026-01-04", ("clock-4.apk", "")) | {"prerelease": True}
    draft = github.release("clock", "2026-01-05", ("clock-5.apk", "")) | {"draft": True}
    url = newest_file(github, setup, early, trial, right, draft, other)
    assert url.endswith("/2026-01-02/clock-2.apk")


def test_a_release_that_cant_give_one_file_is_refused(github: GitHub, setup: Path):
    two = github.release("clock", "2026-01-01", ("clock-1.apk", ""), ("clock-x1.apk", ""))
    with pytest.raises(update.UpdateError, match="2 files in the newest release"):
        newest_file(github, setup, two)
    with pytest.raises(update.UpdateError, match="no release of example/clock"):
        newest_file(github, setup)
    away = github.release("notes", "2026-01-01", ("clock-1.apk", ""))
    with pytest.raises(update.UpdateError, match="isn't in the app's own repo"):
        newest_file(github, setup, away)


@pytest.mark.parametrize("up", ["..", "%2e%2E", "%2E."])
def test_an_address_that_climbs_out_of_the_repo_is_refused(github: GitHub, setup: Path, up: str):
    climbs = github.release("clock", f"{up}/{up}/{up}/{up}/x/x", ("clock-1.apk", ""))
    with pytest.raises(update.UpdateError, match="isn't in the app's own repo"):
        newest_file(github, setup, climbs)


def test_only_an_https_redirect_is_followed():
    asked = urllib.request.Request("https://github.com/example/clock")
    handler = update.HttpsOnly()
    followed = handler.redirect_request(asked, None, 302, "", {}, "https://example.com/x.apk")
    assert followed.full_url == "https://example.com/x.apk"
    with pytest.raises(urllib.error.URLError, match="isn't https"):
        handler.redirect_request(asked, None, 302, "", {}, "http://example.com/x.apk")


NUMBER_FOR_ADDRESS = json.dumps(
    [
        {
            "draft": False,
            "prerelease": False,
            "published_at": "2026-01-01",
            "assets": [{"name": "clock-1.apk", "browser_download_url": 1}],
        }
    ]
).encode()


@pytest.mark.parametrize(
    "page", [b"{", b'{"message": "no"}', b'[{"draft": false}]', NUMBER_FOR_ADDRESS]
)
def test_a_list_github_garbles_is_a_failure(
    stand_in: Phones, github: GitHub, capsys: pytest.CaptureFixture[str], page: bytes
):
    github.pages["https://api.github.com/repos/example/clock/releases?per_page=100"] = page
    phone = stand_in("update/phone")
    assert phone.run("update", "example") == 2
    assert "list of releases can't be read" in capsys.readouterr().err
    assert installs(phone) == []
