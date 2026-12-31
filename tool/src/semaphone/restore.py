"""Put the old texts and calls back on a phone.

The copy is what `content query` printed for `content://sms` and `content://call_log/calls`. Source
lines cited here are from LineageOS's `lineage-24.0` branch.
"""

import argparse
import re
import time
from collections.abc import Sequence
from dataclasses import dataclass
from pathlib import Path

from semaphone import SemaphoneError, config
from semaphone.adb import Adb

# Both queries print every row a phone holds.
QUERY_TIMEOUT = 600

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
        row: A pattern for one printed row, up to the next row or the end.
    """

    name: str
    uri: str
    numbers: tuple[str, ...]
    words: tuple[str, ...]
    same: tuple[str, ...]
    types: frozenset[str]
    shown: str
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
class Listing:
    """The rows of one list on the phone, and the highest `_id` among them."""

    rows: list[Row]
    last_id: int


@dataclass(frozen=True)
class Plan:
    """The rows to add to one list, and what the phone held before."""

    table: Table
    before: Listing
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


def read_phone(adb: Adb, table: Table) -> Listing:
    columns = ["_id", *table.numbers, *table.words]
    if table is TEXTS:
        columns.append("service_center")  # It marks where a body ends.
    printed = adb.shell(
        "content",
        "query",
        "--uri",
        table.uri,
        "--projection",
        ":".join(columns),
        timeout=QUERY_TIMEOUT,
    )
    rows = parse(table, printed, "on the phone", ["_id"])
    rows.sort(key=lambda row: int(row["_id"]))
    return Listing(rows, int(rows[-1]["_id"]) if rows else 0)


def same(table: Table, row: Row) -> tuple[str | None, ...]:
    return tuple(row.get(column) for column in table.same)


def plan(adb: Adb, table: Table, wanted: list[Row]) -> Plan:
    """Leave out what the phone already has, and put the oldest first.

    The phone gives a thread the words of the last text added to it, whatever that text's date
    (MmsSmsDatabaseHelper.java:222-228). It also orders the threads by when that text was added.
    """
    before = read_phone(adb, table)
    there = {same(table, row) for row in before.rows}
    rows = [row for row in wanted if same(table, row) not in there]
    rows.sort(key=lambda row: int(row.get("date", 0)))
    return Plan(table, before, rows)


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


def mismatch(adb: Adb, plans: Sequence[Plan], exact: bool) -> str | None:
    """Say how the phone differs from what the plans should have left on it.

    Args:
        adb: The phone.
        plans: What was added.
        exact: Whether to compare each added row, and not only the counts.
    """
    problems = []
    for each in plans:
        after = read_phone(adb, each.table)
        expected = len(each.before.rows) + len(each.rows)
        if len(after.rows) != expected:
            problems.append(
                f"the phone should hold {expected} {each.table.name} and holds {len(after.rows)}"
            )
        elif exact:
            added = [
                {column: value for column, value in row.items() if column != "_id"}
                for row in after.rows
                if int(row["_id"]) > each.before.last_id
            ]
            if added != each.rows:
                problems.append(f"the {each.table.name} didn't read back as they were sent")
    return ", and ".join(problems) or None


def remove(adb: Adb, plans: Sequence[Plan]) -> None:
    """Delete every row above the `_id`s recorded before the first insert, and check they're gone."""
    try:
        for each in plans:
            where = f"_id>{each.before.last_id} AND {each.table.shown}"
            adb.shell("content", "delete", "--uri", each.table.uri, "--where", where)
        left = any(len(read_phone(adb, each.table).rows) != len(each.before.rows) for each in plans)
    except SemaphoneError as error:
        raise RestoreError(
            f"the phone may still hold rows this run added, because {error}"
        ) from None
    if left:
        raise RestoreError("the phone's counts aren't back to what they were before this run")


def add(adb: Adb, plans: Sequence[Plan], probe: bool) -> str | None:
    """Add the planned rows and check them, or leave the phone as it was and say what went wrong."""
    try:
        # The shell holds the permission, but this op is off by default (AppOpsManager.java:3122).
        # The call list's op is on by default.
        adb.shell("appops", "set", "com.android.shell", "WRITE_SMS", "allow")
        try:
            for each in plans:
                for number, row in enumerate(each.rows, 1):
                    start = time.perf_counter()
                    insert(adb, each.table, row)
                    if probe:
                        took = time.perf_counter() - start
                        print(f"{each.table.name} {number}: {took:.2f} seconds")
            problem = mismatch(adb, plans, exact=probe)
        except BaseException:  # Ctrl-C too: a half-done restore is worse than none.
            remove(adb, plans)
            raise
        if problem or probe:
            remove(adb, plans)
        return problem
    finally:
        put_op_back(adb)


def put_op_back(adb: Adb) -> None:
    """Take away the shell's right to write texts, without hiding an error already on its way."""
    try:
        adb.shell("appops", "set", "com.android.shell", "WRITE_SMS", "default")
    except SemaphoneError as error:
        first = error.__context__
        said = f"{first}. Also, " if isinstance(first, SemaphoneError) else ""
        raise RestoreError(
            f"{said}adb may still be allowed to change texts on the phone, because {error}"
        ) from None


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
            f"{each.table.name}: {len(wanted)} in the copy, {len(each.before.rows)} on the phone, "
            f"{len(each.rows)} to add"
        )
    if args.dry_run:
        return 0

    problem = add(adb, plans, args.probe)
    if problem:
        print(f"FAIL: {problem}. Every row this run added is deleted")
        return 1
    if args.probe:
        print("ok: every made-up row read back as it was sent, and is deleted")
        return 0
    marker.parent.mkdir(mode=0o700, exist_ok=True)
    marker.write_text("".join(f"{len(each.rows)} {each.table.name} added\n" for each in plans))
    print("ok: every row was added")
    return 0
