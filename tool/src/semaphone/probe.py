"""Run the test app on a phone, and judge and keep the lines it logs.

Source lines cited here are from LineageOS's `lineage-24.0` branch.
"""

import argparse
import re
import time
from datetime import datetime
from pathlib import Path

from semaphone import SemaphoneError, config
from semaphone.adb import Adb, one_line
from semaphone.config import Phone

PACKAGE = "io.github.glw907.semaphone.probe"
ACTIVITY = f"{PACKAGE}/.Run"
TAG = "semaphone-probe"

# The ten calls in the app's `ByHand.kt`. The phone is asked for no other.
BY_HAND = (
    "wifi.switch",
    "bluetooth.switch",
    "data.switch",
    "volume.ring",
    "volume.alarm",
    "volume.music",
    "ringtone",
    "timezone",
    "dark",
    "hotspot",
)

# In seconds. A full run waits on the phone's radios, and nobody has timed one.
LONGEST_RUN = 300
PAUSE = 1


class ProbeError(SemaphoneError):
    """The test app's run is refused, or its lines can't be saved."""


def add_commands(commands: argparse._SubParsersAction) -> None:
    command = commands.add_parser("probe", help="run the test app and save its lines")
    command.add_argument("phone", metavar="PHONE")
    command.add_argument(
        "--call", metavar="NAME", help="make one by-hand call and nothing else, such as wifi.switch"
    )
    command.set_defaults(run=run)


def run(args: argparse.Namespace) -> int:
    if args.call is not None and args.call not in BY_HAND:
        raise ProbeError(f"refused: the by-hand calls are {', '.join(BY_HAND)}")
    phone = config.load(args.config, args.phone)
    lines = _logged(Adb(phone.serial), args.call)

    shown = [one_line(line) for line in lines]
    for line in shown:
        print(line)
    path = _save(phone, args.call or "run", shown)
    reasons = _run_faults(lines) + (_reading_faults(lines, args.call) if args.call else [])
    for reason in reasons:
        print(f"FAIL probe: {reason}")
    print(f"The lines are in {path}" if reasons else f"ok probe: the lines are in {path}")
    return 1 if reasons else 0


def _logged(adb: Adb, call: str | None) -> list[str]:
    """Start the app, and return its lines once `done` comes or the time runs out."""
    adb.run("logcat", "-c")
    extra = ("--es", "call", call) if call else ()
    adb.shell("am", "start", "-n", ACTIVITY, *extra)
    deadline = time.monotonic() + LONGEST_RUN
    while True:
        printed = adb.run("logcat", "-d", "-v", "raw", "-s", f"{TAG}:I")
        # logcat heads each of its buffers with a line of its own (logcat.cpp:323-336).
        lines = [line for line in printed.split("\n") if line and not line.startswith("--------- ")]
        if any(_count(line) is not None for line in lines) or time.monotonic() >= deadline:
            return lines
        time.sleep(PAUSE)


def _count(line: str) -> int | None:
    done = re.fullmatch(r"done (\d{1,6})", line, re.ASCII)
    return int(done[1]) if done else None


def _run_faults(lines: list[str]) -> list[str]:
    # Any app can log under the same tag, so a line from elsewhere counts too, and the count is off.
    faults = []
    count = _count(lines[-1]) if lines else None
    if count is None:
        faults.append(
            "the run's last line isn't `done`, so it stopped partway or another app wrote"
        )
    elif count != len(lines) - 1:
        faults.append(f"the app counted {count} lines and the log holds {len(lines) - 1}")
    unrestored = [line.split(" ")[0] for line in lines if re.match(r"\S+\.restore failed\b", line)]
    if unrestored:
        faults.append(f"the phone wasn't put back: {one_line(', '.join(unrestored))}")
    return faults


def _reading_faults(lines: list[str], call: str) -> list[str]:
    readings = {}
    for when in ("before", "after"):
        found = [re.fullmatch(rf"{re.escape(call)}\.{when} ok (\S+)", line) for line in lines]
        values = [match[1] for match in found if match]
        if len(values) != 1:
            return [f"the log doesn't hold one reading of {call} {when} the call"]
        readings[when] = values[0]
    if readings["before"] != readings["after"]:
        before, after = one_line(readings["before"]), one_line(readings["after"])
        return [f"{call} was {before} before the call and is {after} after it"]
    return []


def _save(phone: Phone, name: str, lines: list[str]) -> Path:
    folder = phone.store / "probes" / phone.id
    path = folder / f"{datetime.now().astimezone():%Y-%m-%d-%H%M%S}-{name}.txt"
    try:
        for parent in (folder.parent, folder):
            parent.mkdir(mode=0o700, exist_ok=True)
        # A by-hand reading is the one value of someone's that a line can hold.
        path.touch(mode=0o600, exist_ok=False)
        path.write_text("".join(f"{line}\n" for line in lines), encoding="utf-8")
    except OSError as error:
        raise ProbeError(f"can't write {path}: {error.strerror}") from None
    return path
