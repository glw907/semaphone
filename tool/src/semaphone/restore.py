"""Put the old texts and calls back on a phone.

The copy is what `content query` printed for `content://sms` and `content://call_log/calls`. Source
lines cited here are from LineageOS's `lineage-24.0` branch.
"""

import argparse
import re
import time
from collections.abc import Callable, Sequence
from dataclasses import dataclass
from functools import partial
from pathlib import Path

from semaphone import SemaphoneError, config
from semaphone.adb import Adb

# A query prints every row a phone holds, and a delete may take out as many.
WHOLE_LIST_TIMEOUT = 600

# Column to value, without the columns that read NULL.
type Row = dict[str, str]


class RestoreError(SemaphoneError):
    """The restore is refused, or the copy or the phone can't be read."""


@dataclass(frozen=True)
class Table:
    """One of the phone's two lists, and what a restored row keeps from it.

    Attributes:
        numbers: The columns to restore that hold a number.
        words: The columns to restore that hold text.
        same: The columns that tell whether two rows are the same one.
        types: The kinds of row the phone shows to `adb`. Counts can't prove any other.
        shown: The same limit as a `where`. A delete isn't held to it, so without this one it would
            also take a draft or a hidden call with a higher `_id` than any row we were shown.
        end: The columns to ask the phone for last, because `row` needs them to find a row's end.
        row: A pattern for one printed row, up to the next row or the end.
    """

    name: str
    uri: str
    numbers: tuple[str, ...]
    words: tuple[str, ...]
    same: tuple[str, ...]
    types: frozenset[str]
    shown: str
    end: tuple[str, ...]
    row: re.Pattern[str]


ROW_END = r"(?:\n(?=Row: \d+ \w+=)|\n?\Z)"

TEXTS = Table(
    name="texts",
    uri="content://sms",
    numbers=("date", "date_sent", "type", "read", "seen"),
    words=("address", "body"),
    same=("address", "date", "body"),
    types=frozenset("12"),
    shown="type IN (1,2)",
    end=("service_center",),
    # A body may hold line breaks and anything that looks like a field, so it ends at the last
    # `service_center` before the next row.
    row=re.compile(
        r"Row: (?P<index>\d+) (?P<fields>[^\n]*?), body=(?P<body>.*?)"
        r"(?P<rest>, service_center=(?:(?!, service_center=)[^\n])*)" + ROW_END,
        re.DOTALL,
    ),
)
CALLS = Table(
    name="calls",
    uri="content://call_log/calls",
    numbers=("presentation", "date", "duration", "type", "new", "is_read"),
    words=("number",),
    same=("number", "date", "duration"),
    types=frozenset("123567"),
    shown="phone_account_hidden=0 AND uuid IS NULL",
    end=(),
    row=re.compile(r"Row: (?P<index>\d+) (?P<fields>.*?)" + ROW_END, re.DOTALL),
)

PROBE_TEXTS: list[Row] = [
    {
        "address": "5550100",
        "date": str(1_000_000_000_000 + number),
        "date_sent": str(1_000_000_000_000 + number),
        "body": body,
        "type": "1",
        "read": "1",
        "seen": "1",
    }
    for number, body in enumerate(
        [
            "Two lines, and a sun:\nhere it is \N{SUN WITH FACE}",
            "A comma, body=and a link: https://example.com/a\\b",
            'It\'s "quoted", with $(echo a command) and `echo another`',
        ]
    )
]
PROBE_CALLS: list[Row] = [
    {
        "number": "5550100",
        "presentation": "1",
        "date": "1000000000000",
        "duration": "61",
        "type": "1",
        "new": "0",
        "is_read": "1",
    }
]


@dataclass(frozen=True)
class Plan:
    """The rows to add to one list, with the phone's count and highest `_id` before the run."""

    table: Table
    held: int
    last_id: int
    rows: list[Row]


def parse(table: Table, printed: str, where: str, columns: Sequence[str] = ()) -> list[Row]:
    """Read the rows `content query` printed, keeping the columns a restore uses.

    An error names the row by its place, because the row itself is private.

    Args:
        table: The list the rows came from.
        printed: The query's whole output.
        where: What to call the source in an error.
        columns: Number columns to keep as well.
    """
    if printed.strip() == "No result found.":
        return []
    rows = []
    position = 0
    while position < len(printed):
        found = table.row.match(printed, position)
        this = f"row {len(rows)} of the {table.name} {where}"
        if not found or int(found["index"]) != len(rows):
            raise RestoreError(f"{this} can't be read")
        position = found.end()

        parts = found.groupdict()
        pairs = [
            part.partition("=")
            for part in re.split(r", (?=\w+=)", parts["fields"] + parts.get("rest", ""))
        ]
        values = {name: value for name, _, value in pairs}
        if len(values) != len(pairs):
            raise RestoreError(f"{this} names a field twice")
        if "body" in parts:
            values["body"] = parts["body"]

        row = {}
        for column in (*columns, *table.numbers, *table.words):
            if column not in values:
                raise RestoreError(f"{this} has no {column}")
            value = values[column]
            if value == "NULL":
                continue
            if column not in table.words and not re.fullmatch(r"-?[0-9]+", value):
                raise RestoreError(f"{this} has a {column} that isn't a number")
            if "\0" in value:
                raise RestoreError(f"{this} holds a character that adb can't send")
            row[column] = value
        if row.get("type") not in table.types:
            raise RestoreError(f"{this} is of a kind that adb can't check on the phone")
        rows.append(row)
    if not rows:
        raise RestoreError(f"the {table.name} {where} hold nothing, not even an empty result")
    return rows


def read_copy(table: Table, path: Path) -> list[Row]:
    try:
        # Bytes, because text mode would turn a text's \r\n into \n.
        printed = path.read_bytes().decode(errors="surrogateescape")
    except OSError as error:
        raise RestoreError(f"can't read the copy's {table.name}: {error.strerror}") from None
    return parse(table, printed, "in the copy")


def read_phone(adb: Adb, table: Table) -> list[Row]:
    """Read one list on the phone, in the order its rows were added."""
    printed = adb.shell(
        "content",
        "query",
        "--uri",
        table.uri,
        "--projection",
        ":".join(("_id", *table.numbers, *table.words, *table.end)),
        timeout=WHOLE_LIST_TIMEOUT,
    )
    rows = parse(table, printed, "on the phone", ["_id"])
    return sorted(rows, key=lambda row: int(row["_id"]))


def same(table: Table, row: Row) -> tuple[str | None, ...]:
    return tuple(row.get(column) for column in table.same)


def plan(adb: Adb, table: Table, wanted: list[Row]) -> Plan:
    """Leave out what the phone already has, and put the oldest first.

    The phone gives a thread the words of the last text added to it, whatever that text's date
    (MmsSmsDatabaseHelper.java:222-228). It also orders the threads by when that text was added.
    """
    before = read_phone(adb, table)
    there = {same(table, row) for row in before}
    rows = [row for row in wanted if same(table, row) not in there]
    rows.sort(key=lambda row: int(row.get("date", 0)))
    return Plan(table, len(before), int(before[-1]["_id"]) if before else 0, rows)


def insert(adb: Adb, table: Table, row: Row) -> None:
    words = ["content", "insert", "--uri", table.uri]
    for column in (*table.numbers, *table.words):
        if column in row:
            kind = "s" if column in table.words else "l"
            # `content` splits a binding at each colon and takes a backslash as an escape
            # (Content.java:434-460).
            value = row[column].replace("\\", "\\\\").replace(":", "\\:")
            words += ["--bind", f"{column}:{kind}:{value}"]
    # It prints nothing when it works. When it can't read its arguments it prints them and exits 0.
    if adb.shell(*words):
        raise RestoreError(f"the phone refused one of the {table.name}")


def add_rows(adb: Adb, plans: Sequence[Plan], probe: bool) -> None:
    # The shell holds the permission, but this op is off by default (AppOpsManager.java:3122).
    # The call list's op is on by default.
    adb.shell("appops", "set", "com.android.shell", "WRITE_SMS", "allow")
    for each in plans:
        for number, row in enumerate(each.rows, 1):
            start = time.perf_counter()
            insert(adb, each.table, row)
            if probe:
                took = time.perf_counter() - start
                print(f"{each.table.name} {number}: {took:.2f} seconds")


def check_added(adb: Adb, added: Plan, exact: bool) -> None:
    """Fail unless the phone holds what it held before and the planned rows.

    Args:
        adb: The phone.
        added: What was added to one list.
        exact: Whether to compare each added row, and not only the counts.
    """
    name = added.table.name
    after = read_phone(adb, added.table)
    expected = added.held + len(added.rows)
    if len(after) != expected:
        raise RestoreError(f"the phone should hold {expected} {name} and holds {len(after)}")
    new = [
        {column: value for column, value in row.items() if column != "_id"}
        for row in after
        if int(row["_id"]) > added.last_id
    ]
    if exact and new != added.rows:
        raise RestoreError(f"the {name} didn't read back as they were sent")


def remove_rows(adb: Adb, added: Plan) -> None:
    """Delete every row above the `_id` recorded before the first insert, and check they're gone."""
    adb.shell(
        "content",
        "delete",
        "--uri",
        added.table.uri,
        "--where",
        f"_id>{added.last_id} AND {added.table.shown}",
        timeout=WHOLE_LIST_TIMEOUT,
    )
    left = len(read_phone(adb, added.table))
    if left != added.held:
        raise RestoreError(f"it held {added.held} {added.table.name} before and holds {left}")


def failures(*steps: Callable[[], object]) -> list[str]:
    """Run every step, whatever stops the ones before it, and say what stopped each."""
    problems = []
    for step in steps:
        try:
            step()
        except SemaphoneError as error:
            problems.append(str(error))
        # Whatever it is, Ctrl-C too: skipping the cleanup would leave a half-done restore.
        except BaseException as error:  # noqa: BLE001
            problems.append(f"stopped by {type(error).__name__}")
    return problems


def restore(adb: Adb, plans: Sequence[Plan], probe: bool) -> list[str]:
    """Add the planned rows, and take them out again after a failure or a probe.

    Returns:
        What went wrong, first to last. Empty when all of it worked.
    """
    problems = failures(partial(add_rows, adb, plans, probe))
    if not problems:
        problems = failures(*(partial(check_added, adb, each, probe) for each in plans))
    if problems or probe:
        left = failures(*(partial(remove_rows, adb, each) for each in plans))
        problems += [f"the phone may still hold rows this run added: {each}" for each in left]
        if problems and not left:
            problems.append("every row this run added is deleted")
    stuck = failures(
        partial(adb.shell, "appops", "set", "com.android.shell", "WRITE_SMS", "default")
    )
    return problems + [
        f"adb may still be allowed to change texts on the phone: {each}" for each in stuck
    ]


def add_commands(commands: argparse._SubParsersAction) -> None:
    command = commands.add_parser(
        "restore-texts",
        help="put the old texts and calls back on the phone",
        description="Put the old texts and calls back on a phone that is in airplane mode.",
    )
    command.add_argument("phone", metavar="PHONE")
    command.add_argument(
        "--texts", type=Path, metavar="FILE", help="the copy's saved query of content://sms"
    )
    command.add_argument(
        "--calls",
        type=Path,
        metavar="FILE",
        help="the copy's saved query of content://call_log/calls",
    )
    kind = command.add_mutually_exclusive_group()
    kind.add_argument("--dry-run", action="store_true", help="print the counts and change nothing")
    kind.add_argument(
        "--probe",
        action="store_true",
        help="add made-up rows in place of the copy's, compare them, and delete them",
    )
    command.set_defaults(run=run)


def run(args: argparse.Namespace) -> int:
    if args.probe == bool(args.texts or args.calls) or bool(args.texts) != bool(args.calls):
        raise RestoreError("name the copy with both --texts and --calls, or use --probe alone")
    phone = config.load(args.config, args.phone)
    marker = phone.store / "restored" / phone.id
    if marker.exists():
        raise RestoreError(f"refused: {phone.id} already has its texts and calls back, by {marker}")
    adb = Adb(phone.serial)
    if adb.shell("settings", "get", "global", "airplane_mode_on").strip() != "1":
        # A text that came in during the run would be deleted with ours on a mismatch.
        raise RestoreError("refused: turn on airplane mode on the phone first")

    if args.probe:
        texts, calls = PROBE_TEXTS, PROBE_CALLS
    else:
        texts, calls = read_copy(TEXTS, args.texts), read_copy(CALLS, args.calls)
    plans = [plan(adb, TEXTS, texts), plan(adb, CALLS, calls)]
    for each, wanted in zip(plans, (texts, calls), strict=True):
        print(
            f"{each.table.name}: {len(wanted)} in the copy, {each.held} on the phone, "
            f"{len(each.rows)} to add"
        )
    if args.dry_run:
        return 0
    if args.probe and [each.rows for each in plans] != [texts, calls]:
        raise RestoreError(
            "refused: made-up rows from an earlier probe are still on the phone. Delete the texts "
            f"and the call from {PROBE_CALLS[0]['number']} there first"
        )

    problems = restore(adb, plans, args.probe)
    if problems:
        print("\n".join(["FAIL", *problems]))
        return 1
    if args.probe:
        print("ok: every made-up row read back as it was sent, and is deleted")
        return 0
    try:
        marker.parent.mkdir(mode=0o700, exist_ok=True)
        marker.write_text("".join(f"{len(each.rows)} {each.table.name} added\n" for each in plans))
    except OSError as error:
        raise RestoreError(
            f"every row was added, but {marker} can't be written: {error.strerror}"
        ) from None
    print("ok: every row was added")
    return 0
