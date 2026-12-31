from pathlib import Path

import pytest
from conftest import Phones

from semaphone.adb import Adb, AdbError


def test_every_call_names_the_phone_and_quotes_for_its_shell(stand_in: Phones):
    phone = stand_in("adb")
    # The \r\n has to come back whole, because a saved text may hold one.
    assert Adb("EXAMPLE0001").shell("echo", "it's $(here)") == "quoted\r\n"
    assert phone.calls() == [["-s", "EXAMPLE0001", "shell", "echo 'it'\"'\"'s $(here)'"]]


def test_an_answer_can_change_between_calls(stand_in: Phones):
    stand_in("adb")
    adb = Adb("EXAMPLE0001")
    assert [adb.shell("count") for _ in range(3)] == ["1", "2", "2"]


def test_a_pull_brings_files(stand_in: Phones, tmp_path: Path):
    stand_in("adb")
    Adb("EXAMPLE0001").run("pull", "-a", "/sdcard/folder", str(tmp_path), timeout=None)
    assert (tmp_path / "folder/note.txt").read_text() == "a note\n"


def test_a_failure_shows_neither_the_serial_nor_terminal_codes(stand_in: Phones):
    stand_in("adb")
    with pytest.raises(AdbError) as failed:
        Adb("EXAMPLE0001").shell("true")
    assert str(failed.value) == (
        "adb shell true failed with exit 1: error: [2Jdevice 'SERIAL' not found"
    )


def test_a_failed_insert_shows_no_row(stand_in: Phones):
    stand_in("adb")
    with pytest.raises(AdbError, match="adb shell content failed with exit 1") as failed:
        Adb("EXAMPLE0001").shell("content", "insert", "--bind", "body:s:hello")
    assert "hello" not in str(failed.value)


def test_a_failed_content_command_is_a_failure_though_it_exits_0(stand_in: Phones):
    stand_in("adb")
    with pytest.raises(AdbError) as failed:
        Adb("EXAMPLE0001").shell("content", "query", "--uri", "content://example")
    assert "adb shell content failed" in str(failed.value)
    assert "a row" not in str(failed.value)


def test_a_command_with_no_reply_fails(stand_in: Phones):
    stand_in("adb")
    with pytest.raises(AdbError, match="no reply"):
        Adb("EXAMPLE0001").shell("reboot")


@pytest.mark.parametrize("program", [None, "", "adb", "/somewhere/adb"])
def test_a_task_session_is_refused_the_real_adb(
    program: str | None, monkeypatch: pytest.MonkeyPatch
):
    monkeypatch.setenv("CLAUDE_TASK_SESSION", "1")
    if program is None:
        monkeypatch.delenv("SEMAPHONE_ADB", raising=False)
    else:
        monkeypatch.setenv("SEMAPHONE_ADB", program)
    with pytest.raises(AdbError, match="refused: a task session never runs adb"):
        Adb("EXAMPLE0001")


def test_a_task_session_may_use_a_stand_in(stand_in: Phones, monkeypatch: pytest.MonkeyPatch):
    stand_in("adb")
    monkeypatch.setenv("CLAUDE_TASK_SESSION", "1")
    assert Adb("EXAMPLE0001").shell("count") == "1"


def test_a_missing_program_is_named(monkeypatch: pytest.MonkeyPatch):
    monkeypatch.setenv("SEMAPHONE_ADB", "/nowhere/stand-in")
    with pytest.raises(AdbError, match="can't run /nowhere/stand-in"):
        Adb("EXAMPLE0001").shell("count")
