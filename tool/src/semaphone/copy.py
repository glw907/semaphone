"""Copy what is on a phone to the laptop.

Each copy is a new folder in the private store, and `manifest.toml` is written into it last, so a
folder without one is a copy that was cut off. What is printed holds counts only. A reason for a
failure goes in the manifest, because it may hold the name of someone's file.
"""

import argparse
import json
import re
from collections.abc import Callable
from dataclasses import dataclass
from datetime import datetime
from importlib import metadata
from pathlib import Path, PurePosixPath

from semaphone import SemaphoneError, config
from semaphone.adb import Adb, AdbError

MANIFEST = "manifest.toml"

# A phone with years of texts takes longer than one ordinary command.
QUERY_SECONDS = 600

# The message itself and its layout. The table of parts already holds their words.
PARTS_WITH_NO_FILE = {"text/plain", "application/smil"}


class CopyError(SemaphoneError):
    """A source wasn't copied whole. `copied` is how much of it was."""

    def __init__(self, reason: str, copied: int = 0) -> None:
        super().__init__(reason)
        self.copied = copied


@dataclass(frozen=True)
class Source:
    """One thing to copy. `copy` saves it in a copy's folder and returns how many `unit` it saved."""

    name: str
    unit: str
    copy: Callable[[Adb, Path], int]


@dataclass(frozen=True)
class Result:
    source: Source
    count: int
    error: str | None = None


def _rows(answer: str) -> list[str]:
    """Return the first line of each row that `content query` printed.

    A text can hold a line that looks like the start of a row, so a line counts only when it has the
    next row's number.
    """
    rows: list[str] = []
    for line in answer.split("\n"):
        if line.startswith(f"Row: {len(rows)} "):
            rows.append(line)
    if not rows and answer.strip() != "No result found.":
        raise CopyError("the phone's answer has no row, and doesn't say there are none")
    return rows


def _save(path: Path, answer: str) -> None:
    """Write the bytes the phone sent, undoing the way `Adb.run` decodes them."""
    path.write_bytes(answer.encode(errors="surrogateescape"))


def _query(file: str, uri: str) -> Callable[[Adb, Path], int]:
    def copy(adb: Adb, folder: Path) -> int:
        answer = adb.shell("content", "query", "--uri", uri, timeout=QUERY_SECONDS)
        _save(folder / file, answer)
        return len(_rows(answer))

    return copy


def _columns(adb: Adb, uri: str, *columns: str) -> list[tuple[str, ...]]:
    """Read a few columns, the first of them a number, so that no message's words are parsed."""
    answer = adb.shell(
        "content", "query", "--uri", uri, "--projection", ":".join(columns), timeout=QUERY_SECONDS
    )
    row = re.compile(
        r"Row: \d+ "
        + ", ".join([rf"{columns[0]}=(\d+)", *(rf"{name}=(.*)" for name in columns[1:])])
    )
    found = []
    for line in _rows(answer):
        match = row.fullmatch(line)
        if not match:
            raise CopyError("the phone's list of messages couldn't be read")
        found.append(match.groups())
    return found


def _each[T](items: list[T], copy: Callable[[T], int]) -> int:
    """Copy every item, going on past one that fails, and return the total."""
    copied, reasons = 0, []
    for item in items:
        try:
            copied += copy(item)
        except (SemaphoneError, OSError) as error:
            reasons.append(str(error))
    if reasons:
        raise CopyError(f"{len(reasons)} of {len(items)} failed. The first: {reasons[0]}", copied)
    return copied


def _message_people(adb: Adb, folder: Path) -> int:
    people = folder / "mms-addr"
    people.mkdir()

    def copy(message: tuple[str, ...]) -> int:
        return _query(f"{message[0]}.txt", f"content://mms/{message[0]}/addr")(adb, people)

    return _each(_columns(adb, "content://mms", "_id"), copy)


def _attachments(adb: Adb, folder: Path) -> int:
    attachments = folder / "attachments"
    attachments.mkdir()

    def copy(part: str) -> int:
        # Not `adb exec-out`, which mixes a failure's words into the file and exits 0
        # (adb's services.cpp:360-362 and shell_service.cpp:361). `adb shell` keeps them apart, and
        # leaves the bytes alone when it is given a command (commandline.cpp:751-757).
        _save(
            attachments / part,
            adb.shell("content", "read", "--uri", f"content://mms/part/{part}"),
        )
        return 1

    parts = _columns(adb, "content://mms/part", "_id", "ct")
    return _each([part for part, kind in parts if kind not in PARTS_WITH_NO_FILE], copy)


def _apps(adb: Adb, folder: Path) -> int:
    answer = adb.shell("pm", "list", "packages", "--show-versioncode")
    _save(folder / "apps.txt", answer)
    count = sum(line.startswith("package:") for line in answer.splitlines())
    if not count:
        raise CopyError("the phone listed no apps")
    return count


def _files(name: str) -> Callable[[Adb, Path], int]:
    """Copy one folder of the phone's shared storage. A folder the phone lacks holds 0 files."""

    def copy(adb: Adb, folder: Path) -> int:
        remote = f"/sdcard/{name}"
        # One size a line, because a file's name may hold a line break.
        sizes = adb.run(
            "shell",
            f"test ! -d {remote} || find {remote} -type f -exec stat -c %s {{}} +",
            timeout=QUERY_SECONDS,
        )
        listed = len(sizes.splitlines())
        if not listed:
            return 0
        local = folder / "files" / name
        local.parent.mkdir(parents=True, exist_ok=True)
        failure = None
        try:
            adb.run("pull", "-a", remote, str(local.parent), timeout=None)
        except AdbError as error:
            failure = str(error)
        copied = sum(path.is_file() for path in local.rglob("*"))
        if failure is None and copied < listed:
            failure = f"the phone listed {listed} files, and {copied} came"
        if failure:
            raise CopyError(failure, copied)
        return copied

    return copy


def _authenticator(adb: Adb, folder: Path) -> int:
    """Copy each backup Aegis wrote. It writes one only when its vault is encrypted.

    The owner picks the folder, so this looks everywhere but in the apps' own folders. The name is
    from Aegis's VaultBackupManager.java:42-43.
    """
    found = adb.shell(
        *("find", "/sdcard/", "-path", "/sdcard/Android", "-prune", "-o"),
        *("-type", "f", "-name", "aegis-backup*.json", "-print0"),
        timeout=QUERY_SECONDS,
    )
    backups = folder / "aegis"
    backups.mkdir()

    def copy(numbered: tuple[int, str]) -> int:
        number, path = numbered
        # The number keeps apart two files of one name in different folders.
        name = f"{number}-{PurePosixPath(path).name}"
        adb.run("pull", "-a", path, str(backups / name), timeout=None)
        return 1

    paths = [path for path in found.split("\0") if path]
    return _each(list(enumerate(paths, start=1)), copy)


SOURCES = (
    Source("texts", "rows", _query("sms.txt", "content://sms")),
    Source("picture messages", "rows", _query("mms.txt", "content://mms")),
    Source("picture message parts", "rows", _query("mms-parts.txt", "content://mms/part")),
    Source("picture message people", "rows", _message_people),
    Source("picture message attachments", "files", _attachments),
    Source(
        "message addresses",
        "rows",
        _query("canonical-addresses.txt", "content://mms-sms/canonical-addresses"),
    ),
    Source(
        "threads",
        "rows",
        _query("threads.txt", "content://mms-sms/conversations?simple=true"),
    ),
    Source("calls", "rows", _query("calls.txt", "content://call_log/calls")),
    Source(
        "contact details",
        "rows",
        _query("contacts-data.txt", "content://com.android.contacts/data"),
    ),
    Source(
        "contacts",
        "rows",
        _query("contacts.txt", "content://com.android.contacts/raw_contacts"),
    ),
    # CalendarProvider2.java:4939 and 1036-1042. It includes events deleted but not yet synced.
    Source(
        "calendar events",
        "rows",
        _query("calendar-events.txt", "content://com.android.calendar/events"),
    ),
    Source("apps", "apps", _apps),
    *(
        Source(f"files in {name}", "files", _files(name))
        for name in (
            "DCIM",
            "Pictures",
            "Movies",
            "Download",
            "Recordings",
            "Documents",
            "Music",
            "Android/media",
        )
    ),
    Source("Authenticator backups", "files", _authenticator),
)


def add_commands(commands: argparse._SubParsersAction) -> None:
    command = commands.add_parser("copy", help="copy what is on the phone to the laptop")
    command.add_argument("phone", metavar="PHONE")
    command.set_defaults(run=run)


def run(args: argparse.Namespace) -> int:
    phone = config.load(args.config, args.phone)
    adb = Adb(phone.serial)
    started = _now()
    folder = _new_folder(phone.store / "copies" / phone.id, started)
    print(f"copying to {folder}")

    results = []
    for source in SOURCES:
        result = _copy(source, adb, folder)
        results.append(result)
        line = f"{source.name}: {result.count} {source.unit}"
        print(f"FAIL {line}, not all of them" if result.error else f"ok {line}", flush=True)
    _write_manifest(folder / MANIFEST, started, results)

    if any(result.error for result in results):
        print(f"{MANIFEST} in that folder says why each one failed")
        return 1
    return 0


def _now() -> datetime:
    return datetime.now().astimezone()


def _new_folder(parent: Path, started: datetime) -> Path:
    """Make this copy's folder, and refuse one that exists, so no earlier copy is written to."""
    folder = parent / started.strftime("%Y-%m-%d-%H%M%S")
    try:
        parent.mkdir(parents=True, exist_ok=True)
        folder.mkdir(mode=0o700)
    except OSError as error:
        raise CopyError(f"can't make the folder {folder}: {error.strerror}") from None
    return folder


def _copy(source: Source, adb: Adb, folder: Path) -> Result:
    try:
        return Result(source, source.copy(adb, folder))
    except CopyError as error:
        return Result(source, error.copied, str(error))
    except (SemaphoneError, OSError) as error:
        return Result(source, 0, str(error))


def _write_manifest(path: Path, started: datetime, results: list[Result]) -> None:
    lines = [
        f"tool_version = {_toml(metadata.version('semaphone'))}",
        f"started = {started.isoformat(timespec='seconds')}",
        f"finished = {_now().isoformat(timespec='seconds')}",
    ]
    for result in results:
        lines += [
            "",
            "[[source]]",
            f"name = {_toml(result.source.name)}",
            f"unit = {_toml(result.source.unit)}",
            f"count = {result.count}",
        ]
        if result.error:
            lines.append(f"error = {_toml(result.error)}")
    path.write_text("\n".join(lines) + "\n", encoding="utf-8")


def _toml(text: str) -> str:
    """Quote text for TOML, whose escapes are JSON's except that it bars half of a pair."""
    whole = text.encode(errors="replace").decode()
    return json.dumps(whole, ensure_ascii=False).replace("\x7f", "\\u007f")
