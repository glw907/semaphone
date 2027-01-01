import shutil
from pathlib import Path

import pytest
from conftest import FIXTURES, Phones

from semaphone import SemaphoneError, addon, addon_phone, check, config, install
from semaphone.adb import Adb


# The spec's four states come first. The rest are other ways a call stays silent.
@pytest.mark.parametrize(
    ("state", "reason"),
    [
        ("dnd-off", None),
        ("dnd-calls-from-anyone", None),
        (
            "dnd-calls-from-starred",
            "Do Not Disturb is on and lets calls through from some people only",
        ),
        ("ring-volume-0", "the ring volume is 0"),
        ("dnd-no-calls", "Do Not Disturb is on and lets no calls through"),
        ("dnd-alarms-only", "Do Not Disturb is on and silences every call"),
        ("listener-silences-calls", "an app that reads notifications is silencing calls"),
        ("rule-name-hides-listener", "an app that reads notifications is silencing calls"),
        ("unreadable", "the phone's ring volume or Do Not Disturb couldn't be read"),
    ],
)
def test_calls_ring(stand_in: Phones, setup: Path, state: str, reason: str | None):
    stand_in(f"check/{state}")
    phone = config.load(setup, "example")
    assert check.calls_ring(phone, Adb(phone.serial)) == reason


@pytest.mark.parametrize(
    ("state", "line", "code"),
    [
        ("dnd-off", "ok calls ring\n", 0),
        ("ring-volume-0", "FAIL calls ring: the ring volume is 0\n", 1),
    ],
)
def test_check_prints_a_line_and_names_the_phone_in_every_call(
    stand_in: Phones,
    monkeypatch: pytest.MonkeyPatch,
    capsys: pytest.CaptureFixture[str],
    state: str,
    line: str,
    code: int,
):
    # Only this check, so that a new one needs no replies here.
    monkeypatch.setattr(check, "CHECKS", {"calls ring": check.calls_ring})
    phone = stand_in(f"check/{state}")
    assert phone.run("check", "example") == code
    assert capsys.readouterr().out == line
    assert phone.calls()
    assert all(call[:2] == ["-s", "EXAMPLE0001"] for call in phone.calls())


INSTALL_CHECKS = {name: run for name, run in check.CHECKS.items() if run is not check.calls_ring}


@pytest.mark.parametrize(
    ("state", "reasons"),
    [
        ("check-good", [None] * 6),
        (
            "check-bad",
            [
                "another app is the home app",
                "Slauncher may not read notifications, so it can't mark a missed call",
                "the layout on the phone isn't the one the setup file makes",
                "Slauncher lacks android.permission.CAMERA",
                f"the phone's record is wrong about {install.SLAUNCHER}",
                "light and dark don't follow the sun",
            ],
        ),
        (
            "check-not-installed",
            [
                "another app is the home app",
                "Slauncher may not read notifications, so it can't mark a missed call",
                "the layout on the phone isn't the one the setup file makes",
                "the phone doesn't list Slauncher as installed",
                f"the phone's record is wrong about {install.SLAUNCHER}",
                "light and dark don't follow the sun",
            ],
        ),
    ],
)
def test_what_an_install_leaves(
    stand_in: Phones,
    setup: Path,
    monkeypatch: pytest.MonkeyPatch,
    capsys: pytest.CaptureFixture[str],
    state: str,
    reasons: list[str | None],
):
    shutil.copy(FIXTURES / "install/setup.toml", setup)
    (setup.parent / "records").mkdir()
    (setup.parent / "records/example.toml").write_text(
        f'"com.example.clock" = 42\n"{install.SLAUNCHER}" = 3\n'
    )
    monkeypatch.setattr(check, "CHECKS", INSTALL_CHECKS)
    assert stand_in(f"install/{state}").run("check", "example") == (1 if any(reasons) else 0)
    assert capsys.readouterr().out.splitlines() == [
        f"FAIL {name}: {reason}" if reason else f"ok {name}"
        for name, reason in zip(INSTALL_CHECKS, reasons, strict=True)
    ]


def test_a_phone_with_no_record_fails(stand_in: Phones, setup: Path):
    stand_in("install/check-good")
    phone = config.load(setup, "example")
    assert check.versions_match(phone, Adb(phone.serial)) == (
        "the phone's record doesn't name Slauncher"
    )


ADDON_BAD = [
    "the test app's system copy isn't privileged",
    "/product/priv-app/Probe/Probe.apk isn't the file the add-on installed",
    "/product/priv-app/Probe/Probe.apk doesn't have the label u:object_r:system_file:s0",
    "the phone's font file doesn't name our fonts",
]
NO_APP = [
    *addon.SCRIPTS.values(),
    addon.ALLOWLIST_PATH,
    *(f"{addon.FONT_FOLDER}/{name}" for name in addon.FONTS),
]
NO_LIST = (
    "adb shell cat failed with exit 1: "
    "cat: /product/etc/semaphone/semaphone.files: No such file or directory"
)


@pytest.mark.parametrize(
    ("state", "reasons"),
    [
        ("addon-good", [None] * 4),
        ("addon-bad", ADDON_BAD),
        (
            "addon-missing",
            [
                "the phone has no system copy of the test app",
                NO_LIST,
                NO_LIST,
                "the phone's font file doesn't name our fonts",
            ],
        ),
    ],
)
def test_check_covers_the_addon(
    stand_in: Phones,
    monkeypatch: pytest.MonkeyPatch,
    capsys: pytest.CaptureFixture[str],
    state: str,
    reasons: list[str | None],
):
    monkeypatch.setattr(check, "CHECKS", {"first": lambda phone, adb: None})
    phone = stand_in(f"check/{state}")
    assert phone.run("check", "example", "--addon") == int(any(reasons))
    lines = [
        f"FAIL {name}: {reason}" if reason else f"ok {name}"
        for name, reason in zip(addon_phone.CHECKS, reasons, strict=True)
    ]
    assert capsys.readouterr().out.splitlines() == ["ok first", *lines]


def test_check_leaves_the_addon_alone_unless_asked(
    stand_in: Phones, monkeypatch: pytest.MonkeyPatch, capsys: pytest.CaptureFixture[str]
):
    monkeypatch.setattr(check, "CHECKS", {"first": lambda phone, adb: None})
    phone = stand_in("check/addon-bad")
    assert phone.run("check", "example") == 0
    assert capsys.readouterr().out == "ok first\n"
    assert phone.calls() == []


@pytest.mark.parametrize(
    ("listed", "reason"),
    [
        ("", "lacks /system/addon.d/60-semaphone.sh"),
        (f"{'ab' * 32}  /data/local/tmp/x\n", "can't be read"),
        (f"{'ab' * 32}  /product/fonts/a b.ttf\n", "can't be read"),
        (f"{'ab' * 32}  /product/../data/x\n", "can't be read"),
        ("".join(f"{'ab' * 32}  {path}\n" for path in NO_APP), "names no app"),
    ],
)
def test_check_refuses_a_list_that_proves_nothing(
    stand_in: Phones, setup: Path, tmp_path: Path, listed: str, reason: str
):
    (tmp_path / "phone").mkdir()
    (tmp_path / "phone/list").write_text(listed)
    (tmp_path / "phone/replies.toml").write_text(
        f'[[reply]]\ncommand = "shell cat {addon_phone.FILE_LIST}"\nstdout_file = "list"\n'
    )
    stand_in(str(tmp_path / "phone"))
    phone = config.load(setup, "example")
    with pytest.raises(SemaphoneError, match=reason):
        addon_phone.files_match(phone, Adb(phone.serial))
