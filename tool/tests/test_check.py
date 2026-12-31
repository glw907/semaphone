import shutil
from pathlib import Path

import pytest
from conftest import FIXTURES, Phones

from semaphone import check, config, install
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
