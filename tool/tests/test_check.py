from collections.abc import Callable

import pytest
from conftest import StandIn

type Phones = Callable[[str], StandIn]


# The spec's four states come first. The rest are other ways a call stays silent.
@pytest.mark.parametrize(
    ("state", "line"),
    [
        ("dnd-off", "ok calls ring"),
        ("dnd-calls-from-anyone", "ok calls ring"),
        (
            "dnd-calls-from-starred",
            "FAIL calls ring: Do Not Disturb is on and lets calls through from some people only",
        ),
        ("ring-volume-0", "FAIL calls ring: the ring volume is 0"),
        (
            "dnd-no-calls",
            "FAIL calls ring: Do Not Disturb is on and lets no calls through",
        ),
        (
            "dnd-alarms-only",
            "FAIL calls ring: Do Not Disturb is on and silences every call",
        ),
        (
            "listener-silences-calls",
            "FAIL calls ring: an app that reads notifications is silencing calls",
        ),
        (
            "unreadable",
            "FAIL calls ring: the phone's ring volume or Do Not Disturb couldn't be read",
        ),
    ],
)
def test_calls_ring(stand_in: Phones, capsys: pytest.CaptureFixture[str], state: str, line: str):
    phone = stand_in(f"check/{state}")
    code = phone.run("check", "example")
    assert capsys.readouterr().out.splitlines() == [line]
    assert code == (0 if line.startswith("ok") else 1)
    assert phone.calls()
    assert all(call[:2] == ["-s", "EXAMPLE0001"] for call in phone.calls())
