from pathlib import Path

import pytest
from conftest import Phones, StandIn, write_replies

from semaphone import probe

PACKAGE = "io.github.glw907.semaphone.probe"
LIST = f"shell cmd package list packages -U {PACKAGE}"
LISTED = f"package:{PACKAGE} uid:10234\n"
LOGCAT = "logcat -d -v raw --uid=10234 -s semaphone-probe:I"
START = "shell am start -n io.github.glw907.semaphone.probe/.Run"
DIVIDER = "--------- beginning of main\n"
GOOD = "permission.CALL_PHONE ok granted\nblocked.restore ok removed\ndone 2\n"


@pytest.fixture(autouse=True)
def no_waiting(monkeypatch: pytest.MonkeyPatch) -> None:
    monkeypatch.setattr(probe, "PAUSE", 0)
    monkeypatch.setattr(probe, "LONGEST_RUN", 0.5)


def logs(stand_in: Phones, tmp_path: Path, printed: str, call: str | None = None) -> StandIn:
    """Set up a phone whose test app logs these lines, the last of them after a wait."""
    start = f"{START} --es call {call}" if call else START
    partial = DIVIDER + printed.partition("\n")[0] + "\n"
    replies = [
        {"command": LIST, "stdout": f"package:{PACKAGE}.other uid:10999\n{LISTED}"},
        {"command": "logcat -c"},
        {"command": start},
        {"command": LOGCAT, "stdout": partial, "times": 1},
        {"command": LOGCAT, "stdout": DIVIDER + printed},
    ]
    write_replies(tmp_path / "phone", replies)
    return stand_in(str(tmp_path / "phone"))


def saved(phone: StandIn) -> Path:
    [path] = (phone.setup.parent / "probes/example").iterdir()
    return path


def test_probe_prints_and_saves_the_lines(
    stand_in: Phones, tmp_path: Path, capsys: pytest.CaptureFixture[str]
):
    phone = logs(stand_in, tmp_path, GOOD)
    assert phone.run("probe", "example") == 0
    path = saved(phone)
    assert capsys.readouterr().out == f"{GOOD}ok probe: the lines are in {path}\n"
    assert path.read_text() == GOOD
    assert path.stat().st_mode & 0o777 == 0o600
    assert path.parent.stat().st_mode & 0o777 == 0o700
    assert [" ".join(call[2:]) for call in phone.calls()] == [
        LIST,
        "logcat -c",
        START,
        LOGCAT,
        LOGCAT,
    ]


@pytest.mark.parametrize(
    ("printed", "reason"),
    [
        ("blocked ok added\n", "the run's last line isn't `done`"),
        ("", "the run's last line isn't `done`"),
        ("blocked ok added\ndone 2\n", "the app counted 2 lines and the log holds 1"),
        ("forged ok line\nblocked ok added\ndone 1\n", "the app counted 1 lines"),
        (
            "font.size.restore failed IllegalStateException\ndone 1\n",
            "the phone wasn't put back: font.size.restore",
        ),
        (
            "blocked failed left 7 not-removed\ndone 1\n",
            "a made-up item is still on the phone: blocked",
        ),
        (
            "blocked refused left 7 java.lang.SecurityException\ndone 1\n",
            "a made-up item is still on the phone: blocked",
        ),
        ("done 0\n", "the app made no call"),
        ("blocked ok added\ndone 1\nfont ok set\ndone 3\n", "the log holds more than one `done`"),
    ],
    ids=[
        "no done",
        "nothing",
        "count too high",
        "count too low",
        "restore failed",
        "item left",
        "removal refused",
        "done 0",
        "two runs",
    ],
)
def test_probe_fails_loudly(
    stand_in: Phones,
    tmp_path: Path,
    capsys: pytest.CaptureFixture[str],
    printed: str,
    reason: str,
):
    phone = logs(stand_in, tmp_path, printed)
    assert phone.run("probe", "example") == 1
    assert f"FAIL probe: {reason}" in capsys.readouterr().out
    assert saved(phone).read_text() == printed


@pytest.mark.parametrize(
    "listed",
    ["", f"package:{PACKAGE}.other uid:10999\n", f"package:{PACKAGE} uid:1;reboot\n"],
    ids=["nothing", "a longer package", "no number"],
)
def test_probe_runs_nothing_without_the_test_apps_number(
    stand_in: Phones, tmp_path: Path, capsys: pytest.CaptureFixture[str], listed: str
):
    write_replies(tmp_path / "phone", [{"command": LIST, "stdout": listed}])
    phone = stand_in(str(tmp_path / "phone"))
    assert phone.run("probe", "example") == 2
    assert "doesn't list the test app as installed" in capsys.readouterr().err
    assert len(phone.calls()) == 1


def test_probe_reads_the_log_of_every_users_copy(stand_in: Phones, tmp_path: Path):
    replies = [
        {"command": LIST, "stdout": f"package:{PACKAGE} uid:10234,1010234\n"},
        {"command": "logcat -c"},
        {"command": START},
        {"command": LOGCAT.replace("10234", "10234,1010234"), "stdout": GOOD},
    ]
    write_replies(tmp_path / "phone", replies)
    assert stand_in(str(tmp_path / "phone")).run("probe", "example") == 0


def test_probe_keeps_the_lines_of_a_run_cut_off(
    stand_in: Phones, tmp_path: Path, capsys: pytest.CaptureFixture[str]
):
    line = "blocked failed left 7 not-removed\n"
    replies = [
        {"command": LIST, "stdout": LISTED},
        {"command": "logcat -c"},
        {"command": START},
        {"command": LOGCAT, "stdout": line, "times": 1},
        {"command": LOGCAT, "stderr": "adb: device offline\n", "exit": 1},
    ]
    write_replies(tmp_path / "phone", replies)
    phone = stand_in(str(tmp_path / "phone"))
    assert phone.run("probe", "example") == 2
    printed = capsys.readouterr()
    assert printed.out.startswith(line)
    assert "device offline" in printed.err
    assert saved(phone).read_text() == line


def test_probe_shows_no_terminal_codes(
    stand_in: Phones, tmp_path: Path, capsys: pytest.CaptureFixture[str]
):
    phone = logs(stand_in, tmp_path, "blocked ok \x1b[2Jadded\ndone 1\n")
    assert phone.run("probe", "example") == 0
    assert "\x1b" not in capsys.readouterr().out + saved(phone).read_text()


def test_a_call_off_the_list_never_reaches_the_phone(
    stand_in: Phones, tmp_path: Path, capsys: pytest.CaptureFixture[str]
):
    phone = logs(stand_in, tmp_path, GOOD)
    assert phone.run("probe", "example", "--call", "erase") == 2
    assert "refused: the by-hand calls are wifi.switch," in capsys.readouterr().err
    assert phone.calls() == []


@pytest.mark.parametrize("call", probe.BY_HAND)
def test_a_call_shows_its_readings(
    stand_in: Phones, tmp_path: Path, capsys: pytest.CaptureFixture[str], call: str
):
    printed = f"{call}.before ok on\n{call} ok called\n{call}.after ok on\ndone 3\n"
    phone = logs(stand_in, tmp_path, printed, call)
    assert phone.run("probe", "example", "--call", call) == 0
    assert capsys.readouterr().out.startswith(printed)
    assert ["-s", "EXAMPLE0001", "shell", f"{START[6:]} --es call {call}"] in phone.calls()


@pytest.mark.parametrize(
    ("printed", "reason"),
    [
        (
            "dark.before ok no\ndark ok set\ndark.after ok yes\ndone 3\n",
            "dark was no before the call and is yes after it",
        ),
        ("dark.before failed Exception\ndone 1\n", "one reading of dark before the call"),
        ("dark ok set\ndark.after ok no\ndone 2\n", "one reading of dark before the call"),
        ("dark.before ok no\ndark ok set\ndone 2\n", "one reading of dark after the call"),
    ],
    ids=["differ", "first failed", "no before", "no after"],
)
def test_a_call_fails_when_a_reading_differs_or_is_missing(
    stand_in: Phones,
    tmp_path: Path,
    capsys: pytest.CaptureFixture[str],
    printed: str,
    reason: str,
):
    phone = logs(stand_in, tmp_path, printed, "dark")
    assert phone.run("probe", "example", "--call", "dark") == 1
    out = capsys.readouterr().out
    assert out.startswith(printed)
    assert reason in out
