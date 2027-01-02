import shlex
import shutil
from collections.abc import Callable
from pathlib import Path

import pytest
from conftest import FIXTURES, Phones, Program, edit

from semaphone import config, install
from semaphone.adb import Adb

CERT = "ab" * 32
CAMERA = "Aunt's $(camera)"
LAYOUT = f"""\
home com.example.phone Phone
home com.example.camera {CAMERA}
name com.example.clock Alarms
hide com.example.settings"""

type SignedBy = Callable[..., Path]


@pytest.fixture
def setup(tmp_path: Path) -> Path:
    return Path(shutil.copy(FIXTURES / "install/setup.toml", tmp_path))


@pytest.fixture
def built(tmp_path: Path, program: Program) -> SignedBy:
    """Make a file, and stand-ins for the two build tools that read it."""

    def make(*certs: str, package: str = install.SLAUNCHER, verifies: bool = True) -> Path:
        apk = tmp_path / "slauncher.apk"
        apk.touch()
        # The first line is the shape apksigner 37.0.0 prints. A second signer's is made up.
        signers = "".join(
            f"V2 Signer: certificate DN: CN=Example {number}\n"
            f"V2 Signer: certificate SHA-256 digest: {cert}\n"
            f"V2 Signer: certificate SHA-1 digest: {'cd' * 20}\n"
            for number, cert in enumerate(certs)
        )
        stand_in(
            "apksigner",
            f"verify --min-sdk-version 37 --print-certs {apk}",
            signers,
            0 if verifies else 1,
        )
        stand_in("aapt2", f"dump packagename {apk}", f"{package}\n", 0)
        return apk

    def stand_in(name: str, expects: str, prints: str, code: int) -> None:
        program(
            name,
            f'[ "$*" = {shlex.quote(expects)} ] || exit 99\n'
            f"printf %s {shlex.quote(prints)}\n[ {code} = 0 ] || echo 'DOES NOT VERIFY' >&2\n"
            f"exit {code}\n",
        )

    return make


@pytest.mark.parametrize(
    ("folder", "allows_dnd"),
    [
        ("install", []),
        ("install-quiet", [f"cmd notification allow_dnd {install.SLAUNCHER}"]),
    ],
)
def test_an_install_runs_its_steps_in_order(
    stand_in: Phones, setup: Path, built: SignedBy, folder: str, allows_dnd: list[str]
):
    apk = built(CERT)
    phone = stand_in(f"install/{folder}")
    assert phone.run("install", "example", str(apk)) == 0

    slauncher = install.SLAUNCHER
    shell = [
        f"dumpsys package {slauncher}",
        f"pm grant {slauncher} android.permission.CAMERA",
        f"settings put secure semaphone_layout {shlex.quote(LAYOUT)}",
        f"cmd notification allow_listener {install.LISTENER}",
        *allows_dnd,
        f"cmd package set-home-activity {slauncher}",
        "cmd uimode night auto",
        "cmd package list packages --show-versioncode",
    ]
    assert phone.calls() == [
        ["-s", "EXAMPLE0001", "install", "-r", str(apk)],
        *(["-s", "EXAMPLE0001", "shell", line] for line in shell),
    ]
    record = setup.parent / "records/example.toml"
    assert record.read_text() == f'"{slauncher}" = 3\n'
    assert record.stat().st_mode & 0o777 == 0o600


def test_a_stores_stamp_isnt_a_signer(built: SignedBy):
    apk = built(CERT)
    program = apk.parent / "apksigner"
    stamp = f"Source Stamp Signer: certificate SHA-256 digest: {'cd' * 32}"
    program.write_text(program.read_text().replace("V2 Signer: certificate DN", f"{stamp}\nV2", 1))
    assert stamp in program.read_text()
    assert install.signers(apk) == {CERT}


def test_the_record_keeps_the_phones_other_apps(stand_in: Phones, setup: Path, built: SignedBy):
    record = setup.parent / "records/example.toml"
    record.parent.mkdir()
    record.write_text(f'"com.example.clock" = 42\n"{install.SLAUNCHER}" = 2\n')
    assert stand_in("install/install").run("install", "example", str(built(CERT))) == 0
    assert record.read_text() == f'"com.example.clock" = 42\n"{install.SLAUNCHER}" = 3\n'


@pytest.mark.parametrize(
    ("certs", "options", "reason"),
    [
        (["cd" * 32], {}, "isn't signed by the key pinned"),
        ([CERT, "cd" * 32], {}, "isn't signed by the key pinned"),
        ([], {}, "isn't signed by the key pinned"),
        ([CERT], {"verifies": False}, "apksigner can't accept the file: DOES NOT VERIFY"),
        ([CERT], {"package": f"{install.SLAUNCHER}.debug"}, "is a debug build"),
        ([CERT], {"package": "com.example.other"}, "isn't Slauncher"),
    ],
)
def test_a_wrong_file_is_refused_before_any_adb_call(
    stand_in: Phones,
    built: SignedBy,
    capsys: pytest.CaptureFixture[str],
    certs: list[str],
    options: dict,
    reason: str,
):
    phone = stand_in("install/install")
    assert phone.run("install", "example", str(built(*certs, **options))) == 2
    assert reason in capsys.readouterr().err
    assert phone.calls() == []


SEVEN = '"Phone", "Camera", "A", "B", "C", "D", "E"'


@pytest.mark.parametrize(
    ("old", "new", "reason"),
    [
        ('first_screen = ["Phone", "Camera"]', f"first_screen = [{SEVEN}]", "has 7 apps"),
        ('first_screen = ["Phone", "Camera"]', "first_screen = []", "has 0 apps"),
        ('["Phone", "Camera"]', '["Phone", "Phone"]', "one app twice"),
        ('"Alarms"', f'"{"a" * 32_768}"', "characters long"),
        ('"Alarms"', '"Alarms\\nhide com.example.phone"', "must be one line"),
        ('"Alarms"', '" "', "must be one line"),
        ('"com.example.clock"', '"com.example.clock x"', "isn't an Android package name"),
        ("AB:AB:", "AB:", "isn't a SHA-256"),
        ("release_cert_sha256", "other", "isn't a SHA-256"),
    ],
)
def test_a_wrong_setup_file_is_refused_before_any_adb_call(
    stand_in: Phones,
    setup: Path,
    built: SignedBy,
    capsys: pytest.CaptureFixture[str],
    old: str,
    new: str,
    reason: str,
):
    edit(setup, old, new)
    phone = stand_in("install/install")
    assert phone.run("install", "example", str(built(CERT))) == 2
    assert reason in capsys.readouterr().err
    assert phone.calls() == []


def test_a_broken_record_is_refused_before_any_adb_call(
    stand_in: Phones, setup: Path, built: SignedBy, capsys: pytest.CaptureFixture[str]
):
    record = setup.parent / "records/example.toml"
    record.parent.mkdir()
    record.write_text('"com.example.clock" = "42"\n')
    phone = stand_in("install/install")
    assert phone.run("install", "example", str(built(CERT))) == 2
    assert "must give each package one version code" in capsys.readouterr().err
    assert phone.calls() == []


def test_a_layout_is_as_long_as_android_counts_it(setup: Path):
    room = 32_768 - len(LAYOUT) + len("Alarms")
    edit(setup, '"Alarms"', f'"{"\N{SUN WITH FACE}" * (room // 2)}"')
    assert len(install.layout(config.load(setup, "example"))) < 32_768
    edit(setup, "\N{SUN WITH FACE}", "\N{SUN WITH FACE}" * 2)
    with pytest.raises(install.InstallError, match="characters long"):
        install.layout(config.load(setup, "example"))


@pytest.mark.parametrize(
    ("folder", "calls", "reason"),
    [
        ("not-installed", 1, "adb install failed with exit 1"),
        ("listener-refused", 5, "didn't let Slauncher read notifications"),
        ("dnd-refused", 6, "didn't let Slauncher use Do Not Disturb"),
    ],
)
def test_an_install_stops_at_the_first_failure(
    stand_in: Phones,
    setup: Path,
    built: SignedBy,
    capsys: pytest.CaptureFixture[str],
    folder: str,
    calls: int,
    reason: str,
):
    phone = stand_in(f"install/{folder}")
    assert phone.run("install", "example", str(built(CERT))) == 2
    assert reason in capsys.readouterr().err
    assert len(phone.calls()) == calls
    assert not (setup.parent / "records").exists()


CUT_OFF = "*** SERVICE 'package' DUMP TIMEOUT (10000ms) EXPIRED ***"


@pytest.mark.parametrize(
    "printed",
    [
        "permissions asked for:\n      android.permission.CAMERA\n",
        f"requested permissions:\n\n{CUT_OFF}\n",
        f"requested permissions:\n      android.permission.CAMERA\n\n{CUT_OFF}\n",
    ],
)
def test_permissions_that_cant_be_read_are_a_failure(
    stand_in: Phones, tmp_path: Path, printed: str
):
    folder = tmp_path / "phone"
    folder.mkdir()
    (folder / "package.txt").write_text(
        f"  Package [{install.SLAUNCHER}] (1a2b3c4):\n    {printed}"
    )
    (folder / "replies.toml").write_text(
        f'[[reply]]\ncommand = "shell dumpsys package {install.SLAUNCHER}"\n'
        'stdout_file = "package.txt"\n'
    )
    stand_in(str(folder))
    with pytest.raises(install.InstallError, match="can't be read"):
        install.permissions(Adb("EXAMPLE0001"), install.SLAUNCHER, "Slauncher")


def test_neither_command_drops_the_dnd_access(stand_in: Phones, built: SignedBy):
    phone = stand_in("install/install-quiet")
    assert phone.run("install", "example", str(built(CERT))) == 0
    assert stand_in("install/back").run("back", "example") == 0
    assert "allow_dnd" in str(phone.calls())
    assert "uimode night yes" in str(phone.calls())
    assert "disallow_dnd" not in str(phone.calls())


def test_back_makes_lineages_launcher_home_and_dark(stand_in: Phones):
    phone = stand_in("install/back")
    assert phone.run("back", "example") == 0
    lineage = "com.android.launcher3/.uioverrides.QuickstepLauncher"
    assert [call[3] for call in phone.calls()] == [
        f"cmd package set-home-activity {lineage}",
        "cmd uimode night yes",
    ]
