from pathlib import Path

import pytest
from conftest import Phones

from semaphone import check, config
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
