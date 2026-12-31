import shlex
from pathlib import Path

import pytest
from conftest import FIXTURES, Phones, StandIn

from semaphone import restore
from semaphone.adb import Adb, AdbError

TEXTS = FIXTURES / "restore" / "texts.txt"
CALLS = FIXTURES / "restore" / "calls.txt"
COPY = ("--texts", str(TEXTS), "--calls", str(CALLS))
NOTHING = "No result found.\n"

TWO_LINES = "First line\nsecond line \N{SUN WITH FACE}"
COMMAS = (
    "Bring milk, body=and eggs, service_center=none\n"
    "Row: 7 is the best at 5:30, see https://example.com/a\\b"
)
QUOTES = 'Quotes: it\'s "here", $(touch /sdcard/x) and `id`'

# What the phone holds before a run: one text and one call that the copy has too.
OLD_TEXT = {
    "_id": "40",
    "date": "1700000000000",
    "date_sent": "1700000000000",
    "type": "1",
    "read": "1",
    "seen": "1",
    "address": "+15550101",
    "body": "Already here",
}
OLD_CALL = {
    "_id": "50",
    "presentation": "1",
    "date": "1700000000500",
    "duration": "5",
    "type": "2",
    "new": "0",
    "is_read": "1",
    "number": "+15550101",
}


def printed(table: restore.Table, rows: list[dict[str, str]]) -> str:
    """Print rows as the phone answers the tool's own query."""
    if not rows:
        return NOTHING
    columns = ("_id", *table.numbers, *table.words, *table.end)
    return "".join(
        f"Row: {index} "
        + ", ".join(f"{column}={row.get(column, 'NULL')}" for column in columns)
        + "\n"
        for index, row in enumerate(rows)
    )


def with_added(table: restore.Table, before: list[dict], added: list[dict]) -> str:
    return printed(
        table, before + [{"_id": str(100 + number), **row} for number, row in enumerate(added)]
    )


class Phone:
    """Writes the stand-in's answers. Each list on the phone reads as the next state given."""

    def __init__(self, folder: Path, stand_in: Phones) -> None:
        self.folder = folder
        self.stand_in = stand_in

    def holding(
        self, texts: list[str], calls: list[str], *, airplane: str = "1", first: str = ""
    ) -> StandIn:
        self.folder.mkdir()
        replies = [
            first,
            f"[[reply]]\npattern = 'shell settings get .* airplane_mode_on'\nstdout = '{airplane}'\n",
            "[[reply]]\npattern = 'shell appops set .* WRITE_SMS (allow|default)'\n",
            "[[reply]]\npattern = 'shell content (insert|delete) .*'\n",
        ]
        for name, uri, states in (
            ("texts", "content://sms", texts),
            ("calls", "content://call_log/calls", calls),
        ):
            for number, state in enumerate(states):
                (self.folder / f"{name}{number}").write_bytes(state.encode())
                times = "times = 1\n" if number < len(states) - 1 else ""
                replies.append(
                    f"[[reply]]\npattern = 'shell content query --uri {uri} .*'\n"
                    f'stdout_file = "{name}{number}"\n{times}'
                )
        (self.folder / "replies.toml").write_text("\n".join(replies))
        return self.stand_in(str(self.folder))


@pytest.fixture
def phone(tmp_path: Path, stand_in: Phones) -> Phone:
    return Phone(tmp_path / "answers", stand_in)


def commands(stand_in: StandIn, *start: str) -> list[list[str]]:
    """The commands that began with these words, split as the phone's shell splits them."""
    words = [shlex.split(call[3]) for call in stand_in.calls()]
    return [each for each in words if each[: len(start)] == list(start)]


def bindings(command: list[str]) -> list[str]:
    return [command[index + 1] for index, word in enumerate(command) if word == "--bind"]


def ops(stand_in: StandIn) -> list[str]:
    return [command[-1] for command in commands(stand_in, "appops")]


def marker(stand_in: StandIn) -> Path:
    return stand_in.setup.parent / "restored" / "example"


def copied(table: restore.Table, path: Path) -> list[dict[str, str]]:
    """The copy's rows that aren't on the phone, oldest first."""
    return restore.read_copy(table, path)[-2::-1]


def before_and_after(*, lost: int = 0) -> tuple[list[str], list[str]]:
    """Each list before the run and after it, with the last `lost` texts missing."""
    texts = copied(restore.TEXTS, TEXTS)
    return (
        [
            printed(restore.TEXTS, [OLD_TEXT]),
            with_added(restore.TEXTS, [OLD_TEXT], texts[: len(texts) - lost]),
        ],
        [
            printed(restore.CALLS, [OLD_CALL]),
            with_added(restore.CALLS, [OLD_CALL], copied(restore.CALLS, CALLS)),
        ],
    )


def test_the_hard_texts_are_parsed_whole():
    rows = restore.read_copy(restore.TEXTS, TEXTS)
    assert [row.get("body") for row in rows] == [QUOTES, COMMAS, TWO_LINES, None, "Already here"]


def test_a_carriage_return_in_a_text_is_kept(tmp_path: Path):
    path = tmp_path / "texts.txt"
    path.write_bytes(TEXTS.read_bytes().replace(b"First line\n", b"First line\r\n"))
    assert restore.read_copy(restore.TEXTS, path)[2]["body"] == TWO_LINES.replace("\n", "\r\n")


def test_only_the_missing_rows_go_in_with_only_the_listed_columns(phone: Phone):
    stand_in = phone.holding(*before_and_after())
    assert stand_in.run("restore-texts", "example", *COPY) == 0

    commas = COMMAS.replace("\\", "\\\\").replace(":", "\\:")
    quotes = QUOTES.replace(":", "\\:")
    assert [bindings(each) for each in commands(stand_in, "content", "insert")] == [
        # This one's number and body read NULL in the copy, and the next one's `date_sent` does.
        ["date:l:1700000001000", "date_sent:l:1700000001000", "type:l:1", "read:l:0", "seen:l:1"],
        [
            "date:l:1700000002000",
            "type:l:2",
            "read:l:1",
            "seen:l:1",
            "address:s:+15550101",
            f"body:s:{TWO_LINES}",
        ],
        [
            "date:l:1700000003000",
            "date_sent:l:1700000003000",
            "type:l:1",
            "read:l:1",
            "seen:l:1",
            "address:s:+15550102",
            f"body:s:{commas}",
        ],
        [
            "date:l:1700000004000",
            "date_sent:l:1700000004000",
            "type:l:1",
            "read:l:1",
            "seen:l:1",
            "address:s:+15550103",
            f"body:s:{quotes}",
        ],
        [
            "presentation:l:2",
            "date:l:1700000005000",
            "duration:l:61",
            "type:l:1",
            "new:l:0",
            "number:s:",
        ],
        [
            "presentation:l:1",
            "date:l:1700000006000",
            "duration:l:0",
            "type:l:3",
            "new:l:1",
            "is_read:l:0",
            "number:s:+15550102",
        ],
    ]


def test_a_text_is_quoted_for_the_phones_shell(phone: Phone):
    stand_in = phone.holding(*before_and_after())
    stand_in.run("restore-texts", "example", *COPY)
    lines = [call[3] for call in stand_in.calls() if "/sdcard/x" in call[3]]
    assert len(lines) == 1
    assert lines[0].endswith(shlex.quote("body:s:" + QUOTES.replace(":", "\\:")))


def test_a_good_restore_deletes_nothing_and_leaves_a_marker(phone: Phone):
    stand_in = phone.holding(*before_and_after())
    assert stand_in.run("restore-texts", "example", *COPY) == 0
    assert commands(stand_in, "content", "delete") == []
    assert ops(stand_in) == ["allow", "default"]
    assert marker(stand_in).read_text() == "4 texts added\n2 calls added\n"


def test_a_marker_refuses_a_second_run(phone: Phone, capsys: pytest.CaptureFixture[str]):
    stand_in = phone.holding(*before_and_after())
    marker(stand_in).parent.mkdir()
    marker(stand_in).touch()
    assert stand_in.run("restore-texts", "example", *COPY) == 2
    assert "already has its texts and calls" in capsys.readouterr().err
    assert stand_in.calls() == []


@pytest.mark.parametrize("airplane", ["0", "null"])
def test_a_phone_out_of_airplane_mode_is_refused(
    phone: Phone, capsys: pytest.CaptureFixture[str], airplane: str
):
    stand_in = phone.holding(*before_and_after(), airplane=airplane)
    assert stand_in.run("restore-texts", "example", *COPY) == 2
    assert "airplane mode" in capsys.readouterr().err
    assert len(stand_in.calls()) == 1


def test_a_dry_run_changes_nothing(phone: Phone, capsys: pytest.CaptureFixture[str]):
    stand_in = phone.holding(*before_and_after())
    assert stand_in.run("restore-texts", "example", "--dry-run", *COPY) == 0
    assert capsys.readouterr().out == (
        "texts: 5 in the copy, 1 on the phone, 4 to add\n"
        "calls: 3 in the copy, 1 on the phone, 2 to add\n"
    )
    log = stand_in.log.read_text()
    assert "content query" in log
    for change in ("insert", "delete", "appops set"):
        assert change not in log
    assert not marker(stand_in).exists()


def test_a_mismatch_deletes_only_rows_above_the_recorded_ids(
    phone: Phone, capsys: pytest.CaptureFixture[str]
):
    texts, calls = before_and_after(lost=1)
    stand_in = phone.holding([*texts, texts[0]], [*calls, calls[0]])
    assert stand_in.run("restore-texts", "example", *COPY) == 1
    assert "should hold 5 texts and holds 4" in capsys.readouterr().out
    assert [each[3:] for each in commands(stand_in, "content", "delete")] == [
        ["content://sms", "--where", "_id>40 AND type IN (1,2)"],
        [
            "content://call_log/calls",
            "--where",
            "_id>50 AND phone_account_hidden=0 AND uuid IS NULL",
        ],
    ]
    assert ops(stand_in) == ["allow", "default"]
    assert not marker(stand_in).exists()


def test_a_failed_insert_deletes_what_went_in_and_puts_the_op_back(
    phone: Phone, capsys: pytest.CaptureFixture[str]
):
    texts, calls = before_and_after()
    stand_in = phone.holding(
        [texts[0]],
        [calls[0]],
        first="[[reply]]\npattern = 'shell content insert .*body:s:Bring.*'\nexit = 1\n",
    )
    assert stand_in.run("restore-texts", "example", *COPY) == 1
    said = capsys.readouterr()
    assert "Bring" not in said.out + said.err
    assert len(commands(stand_in, "content", "insert")) == 3
    assert len(commands(stand_in, "content", "delete")) == 2
    assert ops(stand_in) == ["allow", "default"]
    assert not marker(stand_in).exists()


def test_an_insert_the_phone_cant_read_is_a_failure(phone: Phone):
    texts, calls = before_and_after()
    stand_in = phone.holding(
        [texts[0]],
        [calls[0]],
        first="[[reply]]\npattern = 'shell content insert .*'\nstdout = '[ERROR] Binding'\n",
    )
    assert stand_in.run("restore-texts", "example", *COPY) == 1
    assert len(commands(stand_in, "content", "insert")) == 1
    assert ops(stand_in) == ["allow", "default"]


def test_every_failure_is_reported_when_the_cleanup_fails_too(
    phone: Phone, capsys: pytest.CaptureFixture[str]
):
    stand_in = phone.holding(
        *before_and_after(lost=1),
        first="[[reply]]\npattern = 'shell (content delete|appops .* default).*'\nexit = 1\n",
    )
    assert stand_in.run("restore-texts", "example", *COPY) == 1
    out = capsys.readouterr().out
    assert "should hold 5 texts and holds 4" in out
    assert "may still hold rows this run added" in out
    assert "may still be allowed to change texts" in out
    assert "is deleted" not in out
    assert not marker(stand_in).exists()


@pytest.mark.parametrize("stop", [AdbError("adb shell didn't finish"), KeyboardInterrupt()])
def test_a_dead_cable_or_ctrl_c_still_tries_every_cleanup(
    phone: Phone,
    monkeypatch: pytest.MonkeyPatch,
    capsys: pytest.CaptureFixture[str],
    stop: BaseException,
):
    answer = Adb.shell
    tried = []

    def shell(adb: Adb, *words: str, timeout: float | None = 60) -> str:
        if tried or words[1] == "insert":
            tried.append(words[1:] if words[0] == "appops" else words[1])
            raise stop
        return answer(adb, *words, timeout=timeout)

    monkeypatch.setattr(Adb, "shell", shell)
    stand_in = phone.holding(*before_and_after())
    assert stand_in.run("restore-texts", "example", *COPY) == 1
    assert tried == [
        "insert",
        "delete",
        "delete",
        ("set", "com.android.shell", "WRITE_SMS", "default"),
    ]
    out = capsys.readouterr().out
    assert "may still hold rows this run added" in out
    assert "may still be allowed to change texts" in out


def test_the_counts_are_reported_when_only_the_op_is_stuck(
    phone: Phone, capsys: pytest.CaptureFixture[str]
):
    texts, calls = before_and_after(lost=1)
    stand_in = phone.holding(
        [*texts, texts[0]],
        [*calls, calls[0]],
        first="[[reply]]\npattern = 'shell appops .* default'\nexit = 1\n",
    )
    assert stand_in.run("restore-texts", "example", *COPY) == 1
    out = capsys.readouterr().out
    assert "should hold 5 texts and holds 4" in out
    assert "every row this run added is deleted" in out
    assert "may still be allowed to change texts" in out


def test_a_failure_in_one_list_hides_and_skips_nothing_in_the_other(
    phone: Phone, capsys: pytest.CaptureFixture[str]
):
    texts, calls = before_and_after(lost=1)
    # The second read of the calls prints something that can't be read.
    stand_in = phone.holding(
        texts,
        [calls[0], "?", calls[0]],
        first="[[reply]]\npattern = 'shell content delete --uri content://sms .*'\nexit = 1\n",
    )
    assert stand_in.run("restore-texts", "example", *COPY) == 1
    out = capsys.readouterr().out
    assert "should hold 5 texts and holds 4" in out
    assert "calls on the phone can't be read" in out
    assert out.count("may still hold rows this run added") == 1
    assert len(commands(stand_in, "content", "delete")) == 2


def test_a_marker_that_cant_be_written_is_said_plainly(
    phone: Phone, capsys: pytest.CaptureFixture[str]
):
    stand_in = phone.holding(*before_and_after())
    marker(stand_in).parent.touch()
    assert stand_in.run("restore-texts", "example", *COPY) == 2
    assert "every row was added, but" in capsys.readouterr().err


@pytest.mark.parametrize(
    ("old", "new", "said"),
    [
        ("Row: 1 ", "Row: 2 ", "can't be read"),
        (" seen=1\nRow: 1", " seen=yes\nRow: 1", "a seen that isn't a number"),
        (" type=2,", " type=3,", "of a kind that adb can't check"),
        (" date_sent=NULL,", "", "has no date_sent"),
        (" locked=0,", " date=5,", "names a field twice"),
    ],
)
def test_a_copy_it_cant_trust_is_refused_without_showing_a_row(
    phone: Phone, tmp_path: Path, capsys: pytest.CaptureFixture[str], old: str, new: str, said: str
):
    path = tmp_path / "texts.txt"
    path.write_text(TEXTS.read_text().replace(old, new, 1))
    stand_in = phone.holding(*before_and_after())
    assert (
        stand_in.run("restore-texts", "example", "--texts", str(path), "--calls", str(CALLS)) == 2
    )
    error = capsys.readouterr().err
    assert said in error
    assert "555" not in error
    assert commands(stand_in, "content") == []


@pytest.mark.parametrize(
    "options", [(), ("--texts", "x"), ("--dry-run",), ("--probe", *COPY)], ids=str
)
def test_the_copy_is_named_whole_or_not_at_all(stand_in: Phones, options: tuple[str, ...]):
    phone = stand_in("restore")
    assert phone.run("restore-texts", "example", *options) == 2
    assert phone.calls() == []


def probe_states(texts: list[dict[str, str]]) -> tuple[list[str], list[str]]:
    return (
        [
            printed(restore.TEXTS, [OLD_TEXT]),
            with_added(restore.TEXTS, [OLD_TEXT], texts),
            printed(restore.TEXTS, [OLD_TEXT]),
        ],
        [NOTHING, with_added(restore.CALLS, [], restore.PROBE_CALLS), NOTHING],
    )


def test_the_probe_reads_its_rows_back_and_deletes_them(
    phone: Phone, capsys: pytest.CaptureFixture[str]
):
    stand_in = phone.holding(*probe_states(restore.PROBE_TEXTS))
    assert stand_in.run("restore-texts", "example", "--probe") == 0
    out = capsys.readouterr().out
    assert out.count(" seconds\n") == 4
    assert "read back as it was sent" in out
    assert len(commands(stand_in, "content", "insert")) == 4
    assert [each[-1].split(" AND ")[0] for each in commands(stand_in, "content", "delete")] == [
        "_id>40",
        "_id>0",
    ]
    assert ops(stand_in) == ["allow", "default"]
    assert not marker(stand_in).exists()


def test_the_probe_fails_when_a_row_reads_back_changed(
    phone: Phone, capsys: pytest.CaptureFixture[str]
):
    changed = [dict(row) for row in restore.PROBE_TEXTS]
    changed[0]["body"] = changed[0]["body"].replace("\n", " ")
    stand_in = phone.holding(*probe_states(changed))
    assert stand_in.run("restore-texts", "example", "--probe") == 1
    assert "the texts didn't read back as they were sent" in capsys.readouterr().out
    assert len(commands(stand_in, "content", "delete")) == 2


def test_a_probe_is_refused_while_an_earlier_ones_rows_remain(
    phone: Phone, capsys: pytest.CaptureFixture[str]
):
    texts, calls = probe_states(restore.PROBE_TEXTS)
    stand_in = phone.holding([texts[1]], [calls[0]])
    assert stand_in.run("restore-texts", "example", "--probe") == 2
    assert "from an earlier probe are still on the phone" in capsys.readouterr().err
    assert ops(stand_in) == []
    assert commands(stand_in, "content", "insert") == []


def test_the_probe_reports_a_row_it_couldnt_delete(
    phone: Phone, capsys: pytest.CaptureFixture[str]
):
    texts, calls = probe_states(restore.PROBE_TEXTS)
    stand_in = phone.holding(texts[:2], calls)
    assert stand_in.run("restore-texts", "example", "--probe") == 1
    assert "it held 1 texts before and holds 4" in capsys.readouterr().out
