"""Check that a phone is set up the way its part of the setup file says."""

import argparse
import re
from collections.abc import Callable

from semaphone import config
from semaphone.adb import Adb
from semaphone.config import Phone

STREAM_RING = "2"
SUPPRESSED_EFFECT_CALLS = 1 << 1


def calls_ring(phone: Phone, adb: Adb) -> str | None:
    """Tell whether a call from any number would sound.

    LineageOS rings when the ring volume is above 0 and Do Not Disturb's filter passes the caller
    (Telecomm's Ringer.java:859-869). The volume reads 0 while the phone is silenced or set to
    vibrate. The filter also refuses every call while a notification listener asks for quiet
    (ZenModeHelper.java:255-273).
    """
    volume = adb.shell("cmd", "audio", "get-stream-volume", STREAM_RING)
    zen = adb.shell("dumpsys", "notification", "--zen")

    level = re.search(rf"getStreamVolume\({STREAM_RING}\) -> (\d+)", volume)
    mode = re.search(r"^ *mZenMode=(\w+)", zen, re.MULTILINE)
    policy = re.search(
        r"^ *mConsolidatedPolicy=.*?\bpriorityCategories=(.*?),priorityCallSenders=(\w+)",
        zen,
        re.MULTILINE,
    )
    # Every match counts, because a rule's name comes before the real line, an app chooses the name,
    # and it can hold a line that looks the same. The two lines above come before any name.
    effects = re.findall(r"^ *mSuppressedEffects=(-?\d+)", zen, re.MULTILINE)
    if not (level and mode and policy and effects):
        return "the phone's ring volume or Do Not Disturb couldn't be read"

    if int(level[1]) == 0:
        return "the ring volume is 0"
    if any(int(effect) & SUPPRESSED_EFFECT_CALLS for effect in effects):
        return "an app that reads notifications is silencing calls"
    if mode[1] == "ZEN_MODE_OFF":
        return None
    if mode[1] != "ZEN_MODE_IMPORTANT_INTERRUPTIONS":
        return "Do Not Disturb is on and silences every call"
    if "PRIORITY_CATEGORY_CALLS" not in policy[1].split(","):
        return "Do Not Disturb is on and lets no calls through"
    if policy[2] != "PRIORITY_SENDERS_ANY":
        return "Do Not Disturb is on and lets calls through from some people only"
    return None


# Each check returns None when it passes, or the reason it failed.
CHECKS: dict[str, Callable[[Phone, Adb], str | None]] = {
    "calls ring": calls_ring,
}


def add_commands(commands: argparse._SubParsersAction) -> None:
    command = commands.add_parser("check", help="check the phone's setup, changing nothing")
    command.add_argument("phone", metavar="PHONE")
    command.set_defaults(run=run)


def run(args: argparse.Namespace) -> int:
    phone = config.load(args.config, args.phone)
    adb = Adb(phone.serial)
    passed = True
    for name, check in CHECKS.items():
        reason = check(phone, adb)
        print(f"FAIL {name}: {reason}" if reason else f"ok {name}")
        passed = passed and reason is None
    return 0 if passed else 1
