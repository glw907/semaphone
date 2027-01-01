"""Check that a phone is set up the way its part of the setup file says."""

import argparse
import re

from semaphone import SemaphoneError, addon_phone, config, install
from semaphone.adb import Adb
from semaphone.config import ConfigError, Phone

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


def slauncher_is_home(phone: Phone, adb: Adb) -> str | None:
    role = "android.app.role.HOME"
    holders = adb.shell("cmd", "role", "get-role-holders", "--user", "0", role)
    return None if holders.strip() == install.SLAUNCHER else "another app is the home app"


def listener_is_allowed(phone: Phone, adb: Adb) -> str | None:
    # Android still copies the list it keeps to this setting (NotificationManagerService.java:14913).
    allowed = adb.shell("settings", "get", "secure", "enabled_notification_listeners")
    if install.LISTENER in allowed.strip().split(":"):
        return None
    return "Slauncher may not read notifications, so it can't mark a missed call"


def layout_matches(phone: Phone, adb: Adb) -> str | None:
    held = adb.shell("settings", "get", "secure", install.LAYOUT_KEY).removesuffix("\n")
    if held == install.layout(phone):
        return None
    return "the layout on the phone isn't the one the setup file makes"


def permissions_are_granted(phone: Phone, adb: Adb) -> str | None:
    missing = install.missing_permissions(adb)
    return f"Slauncher lacks {', '.join(missing)}" if missing else None


def versions_match(phone: Phone, adb: Adb) -> str | None:
    record = install.read_record(phone)
    if install.SLAUNCHER not in record:
        return "the phone's record doesn't name Slauncher"
    installed = install.installed_versions(adb)
    wrong = [package for package, code in record.items() if installed.get(package) != code]
    return f"the phone's record is wrong about {', '.join(wrong)}" if wrong else None


def night_follows_the_sun(phone: Phone, adb: Adb) -> str | None:
    # UiModeManagerService.java:2570-2576 prints it.
    mode = adb.shell("cmd", "uimode", "night").strip()
    return None if mode == "Night mode: auto" else "light and dark don't follow the sun"


# Each check returns None when it passes, or the reason it failed.
CHECKS: dict[str, addon_phone.Check] = {
    "calls ring": calls_ring,
    "Slauncher is the home app": slauncher_is_home,
    "listener allowed": listener_is_allowed,
    "layout": layout_matches,
    "permissions": permissions_are_granted,
    "installed versions": versions_match,
    "light and dark": night_follows_the_sun,
}


def add_commands(commands: argparse._SubParsersAction) -> None:
    command = commands.add_parser("check", help="check the phone's setup, changing nothing")
    command.add_argument("phone", metavar="PHONE")
    command.add_argument("--addon", action="store_true", help="check the add-on too")
    command.set_defaults(run=run)


def run(args: argparse.Namespace) -> int:
    phone = config.load(args.config, args.phone)
    adb = Adb(phone.serial)
    passed = _report(CHECKS, phone, adb, (ConfigError, install.InstallError))
    if args.addon:
        # A missing file makes `adb` fail, and that is a finding here.
        passed = _report(addon_phone.CHECKS, phone, adb, SemaphoneError) and passed
    return 0 if passed else 1


def _report(
    checks: dict[str, addon_phone.Check],
    phone: Phone,
    adb: Adb,
    findings: type[SemaphoneError] | tuple[type[SemaphoneError], ...],
) -> bool:
    """Print a line for each check. An error that isn't one of `findings` ends the command."""
    passed = True
    for name, check in checks.items():
        try:
            reason = check(phone, adb)
        except findings as error:
            reason = str(error)
        print(f"FAIL {name}: {reason}" if reason else f"ok {name}")
        passed = passed and reason is None
    return passed
