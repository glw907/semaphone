import shutil
import tomllib
from collections.abc import Callable
from datetime import datetime, timedelta
from pathlib import Path

import pytest
from conftest import FIXTURES, Phones, StandIn

from semaphone import copy

WHOLE = FIXTURES / "copy/whole"
STARTED = datetime.fromisoformat("2026-12-31T15:30:00-09:00")

COUNTS = {
    "texts": 3,
    "picture messages": 2,
    "picture message parts": 4,
    "picture message people": 3,
    "picture message attachments": 2,
    "message addresses": 3,
    "threads": 2,
    "calls": 1,
    "contact details": 2,
    "contacts": 1,
    "calendar events": 2,
    "apps": 2,
    "files in DCIM": 2,
    "files in Pictures": 0,
    "files in Movies": 0,
    "files in Download": 0,
    "files in Recordings": 0,
    "files in Documents": 0,
    "files in Music": 0,
    "files in Android/media": 1,
    "Authenticator backups": 1,
}

type FailingPhones = Callable[[str], StandIn]


@pytest.fixture(autouse=True)
def clock(monkeypatch: pytest.MonkeyPatch) -> None:
    monkeypatch.setattr(copy, "_now", lambda: STARTED)


@pytest.fixture
def failing(stand_in: Phones, tmp_path: Path) -> FailingPhones:
    """Set up the whole phone, except for what the given replies answer first."""

    def with_replies(replies: str) -> StandIn:
        folder = tmp_path / "replies"
        shutil.copytree(WHOLE, folder)
        path = folder / "replies.toml"
        path.write_text(replies + path.read_text())
        return stand_in(str(folder))

    return with_replies


def copied(phone: StandIn) -> Path:
    return phone.setup.parent / "copies/example/2026-12-31-153000"


def manifest(phone: StandIn) -> dict:
    return tomllib.loads((copied(phone) / "manifest.toml").read_text())


def failures(phone: StandIn) -> dict[str, tuple[int, str]]:
    sources = manifest(phone)["source"]
    return {each["name"]: (each["count"], each["error"]) for each in sources if "error" in each}


def files(folder: Path) -> dict[str, bytes]:
    return {
        str(path.relative_to(folder)): path.read_bytes()
        for path in folder.rglob("*")
        if path.is_file()
    }


def test_the_manifest_counts_every_source(stand_in: Phones):
    phone = stand_in("copy/whole")
    assert phone.run("copy", "example") == 0
    written = manifest(phone)
    assert {each["name"]: each["count"] for each in written["source"]} == COUNTS
    assert not any("error" in each for each in written["source"])
    assert written["tool_version"] == "0.1.0"
    assert written["started"] == STARTED


def test_what_is_saved_is_what_the_phone_sent(stand_in: Phones):
    phone = stand_in("copy/whole")
    phone.run("copy", "example")
    saved = files(copied(phone))
    del saved["manifest.toml"]
    same_name = {
        name: (WHOLE / name).read_bytes()
        for name in (
            *("sms.txt", "mms.txt", "mms-parts.txt", "canonical-addresses.txt", "threads.txt"),
            *("calls.txt", "contacts-data.txt", "contacts.txt", "calendar-events.txt", "apps.txt"),
        )
    }
    assert saved == same_name | {
        "mms-addr/11.txt": (WHOLE / "mms-addr-11.txt").read_bytes(),
        "mms-addr/12.txt": (WHOLE / "mms-addr-12.txt").read_bytes(),
        "attachments/22": (WHOLE / "part-22.bin").read_bytes(),
        "attachments/24": (WHOLE / "part-24.bin").read_bytes(),
        "files/DCIM/Camera/beans.jpg": b"\xff\xd8beans",
        "files/DCIM/Camera/choir.jpg": b"\xff\xd8choir",
        "files/Android/media/com.example.chat/note.opus": b"OggS",
        "aegis/1-aegis-backup-20261231-080000.json": (
            WHOLE / "aegis-backup-20261231-080000.json"
        ).read_bytes(),
    }


def test_only_the_owner_can_open_a_copy(stand_in: Phones):
    phone = stand_in("copy/whole")
    phone.run("copy", "example")
    assert copied(phone).stat().st_mode & 0o777 == 0o700


def test_the_output_is_counts_and_no_row(stand_in: Phones, capsys: pytest.CaptureFixture[str]):
    phone = stand_in("copy/whole")
    phone.run("copy", "example")
    units = {source.name: source.unit for source in copy.SOURCES}
    counts = [f"ok {name}: {count} {units[name]}" for name, count in COUNTS.items()]
    out, err = capsys.readouterr()
    assert out.splitlines() == [f"copying to {copied(phone)}", *counts]
    assert err == ""


def test_an_earlier_copy_is_left_byte_for_byte(stand_in: Phones, monkeypatch: pytest.MonkeyPatch):
    phone = stand_in("copy/whole")
    phone.run("copy", "example")
    earlier = files(copied(phone))
    monkeypatch.setattr(copy, "_now", lambda: STARTED + timedelta(seconds=1))
    assert phone.run("copy", "example") == 0
    assert files(copied(phone)) == earlier
    assert len(list(copied(phone).parent.iterdir())) == 2


def test_a_copy_in_the_same_second_is_refused(stand_in: Phones, capsys: pytest.CaptureFixture[str]):
    phone = stand_in("copy/whole")
    phone.run("copy", "example")
    earlier = files(copied(phone))
    calls = len(phone.calls())
    assert phone.run("copy", "example") == 2
    assert "can't make the folder" in capsys.readouterr().err
    assert files(copied(phone)) == earlier
    assert len(phone.calls()) == calls


def test_a_failed_source_is_named_and_the_rest_are_copied(
    failing: FailingPhones, capsys: pytest.CaptureFixture[str]
):
    phone = failing("""
[[reply]]
command = "shell content query --uri content://sms"
stdout = "Row: 0 _id=1, body=Supper at six"
stderr = "Error while accessing provider:sms\\nbody=Supper at six"
""")
    assert phone.run("copy", "example") == 1
    counts = {each["name"]: each["count"] for each in manifest(phone)["source"]}
    assert counts == COUNTS | {"texts": 0}
    assert list(failures(phone)) == ["texts"]

    out, err = capsys.readouterr()
    assert "FAIL texts: 0 rows, not all of them\n" in out
    assert "manifest.toml in that folder says why" in out
    assert "ok picture messages: 2 rows\n" in out
    assert "Supper" not in out + err
    assert "Supper" not in (copied(phone) / "manifest.toml").read_text()


def test_a_failed_attachment_does_not_stop_the_next(failing: FailingPhones):
    phone = failing("""
[[reply]]
command = "shell content read --uri content://mms/part/22"
stderr = "Error while accessing provider:mms"
""")
    assert phone.run("copy", "example") == 1
    count, error = failures(phone)["picture message attachments"]
    assert count == 1
    assert error.startswith("1 of 2 failed.")
    # A file here would pass for the attachment.
    assert not (copied(phone) / "attachments/22").exists()
    assert (copied(phone) / "attachments/24").exists()


def test_a_folder_that_came_short_is_a_failure(failing: FailingPhones):
    phone = failing("""
[[reply]]
pattern = "shell test ! -d /sdcard/DCIM .*"
stdout = "7\\n7\\n7\\n"
""")
    assert phone.run("copy", "example") == 1
    assert failures(phone) == {"files in DCIM": (2, "the phone listed 3 files, and 2 came")}


def test_a_failed_pull_names_no_file_in_the_output(
    failing: FailingPhones, capsys: pytest.CaptureFixture[str]
):
    phone = failing("""
[[reply]]
pattern = "pull -a /sdcard/DCIM .*"
puts = "DCIM"
exit = 1
stderr = "adb: error: failed to copy '/sdcard/DCIM/Camera/\\"dentist\\"\\\\.jpg'"
""")
    assert phone.run("copy", "example") == 1
    count, error = failures(phone)["files in DCIM"]
    assert count == 2
    assert '"dentist"\\.jpg' in error
    out, err = capsys.readouterr()
    assert "FAIL files in DCIM: 2 files, not all of them\n" in out
    assert "dentist" not in out + err


def test_no_rows_is_0_and_not_a_failure(failing: FailingPhones):
    phone = failing("""
[[reply]]
command = "shell content query --uri content://com.android.calendar/events"
stdout = "No result found.\\n"
""")
    assert phone.run("copy", "example") == 0
    counts = {each["name"]: each["count"] for each in manifest(phone)["source"]}
    assert counts["calendar events"] == 0


@pytest.mark.parametrize(
    ("command", "source"),
    [
        ("content query --uri content://call_log/calls", "calls"),
        ("content query --uri content://mms --projection _id", "picture message people"),
        ("pm list packages --show-versioncode", "apps"),
    ],
)
@pytest.mark.parametrize("answer", ["", "something else"])
def test_an_answer_that_cannot_be_counted_is_a_failure(
    failing: FailingPhones, command: str, source: str, answer: str
):
    phone = failing(f'[[reply]]\ncommand = "shell {command}"\nstdout = "{answer}"\n')
    assert phone.run("copy", "example") == 1
    assert list(failures(phone)) == [source]


def test_an_id_that_is_not_a_number_is_never_used(failing: FailingPhones):
    phone = failing("""
[[reply]]
command = "shell content query --uri content://mms/part --projection _id:ct"
stdout = "Row: 0 _id=../../22, ct=image/png\\n"
""")
    assert phone.run("copy", "example") == 1
    assert list(failures(phone)) == ["picture message attachments"]
    assert not any("read" in call[-1] for call in phone.calls())


def test_a_backup_is_kept_inside_the_copy_whatever_its_name(failing: FailingPhones):
    phone = failing("""
[[reply]]
pattern = "shell find /sdcard/ .*"
stdout = "/sdcard/a/..\\u0000"

[[reply]]
pattern = "pull -a /sdcard/a/.. .*"
puts = "aegis-backup-20261231-080000.json"
""")
    assert phone.run("copy", "example") == 0
    assert (copied(phone) / "aegis/1-..").is_file()


def test_every_call_names_the_phone(stand_in: Phones):
    phone = stand_in("copy/whole")
    phone.run("copy", "example")
    assert all(call[:2] == ["-s", "EXAMPLE0001"] for call in phone.calls())
