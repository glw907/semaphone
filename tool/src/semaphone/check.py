"""Check that a phone is set up the way its part of the setup file says.

Each app names its own Do Not Disturb rules, and a name can hold line breaks and imitate any part of
the phone's listing. So the readers here trust what the phone prints before the first name, and take
an imitation as a reason to fail.
"""

import argparse
import functools
import re
from collections.abc import Callable

from semaphone import SemaphoneError, addon_phone, config, install
from semaphone.adb import Adb
from semaphone.config import ConfigError, Phone

STREAM_RING = "2"
SUPPRESSED_EFFECT_CALLS = 1 << 1

# Slauncher's rule as `Quiet.kt` and `QuietRule.kt` make it, from its name on. Its address holds when
# it ends, in seconds since 1970.
QUIET = re.compile(
    r"Quiet,zenMode=\w+,conditionId=semaphone://quiet/(?:hour|morning)/(\d{1,19}),"
    rf"pkg={re.escape(install.SLAUNCHER)},",
    re.ASCII,
)


class CheckError(SemaphoneError):
    """The phone's answer can't be read, so nothing can be said about it."""


@functools.cache
def _dnd_listing(adb: Adb) -> str:
    """Read the listing once, so that every line `check` prints is about the same moment."""
    return adb.shell("dumpsys", "notification", "--zen")


def _rules_on(zen: str, *, or_snoozed: bool = False) -> list[str]:
    """Return each Do Not Disturb rule that is on, as the phone prints it from its name on.

    A rule is on by the same test as ZenModeConfig.java:2646-2656. Its fields come before its name.
    A removed rule is never on (ZenModeHelper.java:896-902), so those need no skipping.

    Args:
        zen: The phone's listing.
        or_snoozed: Count a rule that someone turned off from Android's own panel too. Android
            forgets that at a restart, and the rule can come back (ZenModeConfig.java:2322-2329).
    """
    unreadable = CheckError("the phone's list of Do Not Disturb rules can't be read")
    # From the first line that looks like the start to the last that looks like the end, so that an
    # imitation adds rules and can't hide one. One pattern for the whole would take seconds on a
    # listing that imitates many of these lines.
    _, _, config = zen.partition("    mConfig=ZenModeConfig[")
    _, _, config = config.partition("\nautomaticRules={")
    listed, _, _ = config.rpartition("\n    mSuppressedEffects=")
    if "DUMP TIMEOUT" in zen or not re.search(
        r"^manualRule=(?:null|ZenRule\[)", listed, re.MULTILINE
    ):
        raise unreadable
    first, *rules = listed.split("ZenRule[id=")
    if first.strip() and not first.startswith("}"):
        raise unreadable
    found = []
    for rule in rules:
        fields = re.match(
            r"[^,\n]*,state=STATE_(\w+),enabled=(TRUE|FALSE),conditionOverride=OVERRIDE_(\w+),name=",
            rule,
        )
        if not fields:
            raise unreadable
        state, enabled, override = fields.groups()
        follows_state = override == "NONE" or or_snoozed
        if enabled == "TRUE" and (
            override == "ACTIVATE" or follows_state and state in ("TRUE", "UNKNOWN")
        ):
            found.append(rule[fields.end() :])
    return found


def _quiet_end(rule: str) -> int | None:
    """Read when Quiet ends from a rule that is on, or None when the rule isn't Quiet's.

    An app that may use Do Not Disturb could still name its rule as a whole copy of Quiet's. That
    gains it little, because `calls_ring` also reads who may call, which comes before any name.
    """
    quiet = QUIET.match(rule)
    if not quiet or rule.count(",conditionId=") != 1 or rule.count(",pkg=") != 1:
        return None
    return int(quiet[1])


def _slauncher_may_use_dnd(zen: str) -> bool:
    """Read the list that Android itself goes by (NotificationManagerService.java:7080).

    No setting holds a copy of it (ConditionProviders.java:126), and ManagedServices.java:384-408
    prints it.
    """
    heading = "    Allowed condition providers:\n"
    _, *lists = zen.split(heading)
    if len(lists) != 1 or "    Has user set:\n" not in lists[0]:
        raise CheckError("the phone's list of apps that may use Do Not Disturb can't be read")
    allowed = lists[0].partition("    Has user set:\n")[0]
    return any(
        install.SLAUNCHER in packages.split(":")
        for packages in re.findall(r"^      (\S*) \(user: 0 ", allowed, re.MULTILINE)
    )


def calls_ring(phone: Phone, adb: Adb) -> str | None:
    """Tell whether a call from any number would sound.

    LineageOS rings when the ring volume is above 0 and Do Not Disturb's filter passes the caller
    (Telecomm's Ringer.java:859-869). The volume reads 0 while the phone is silenced or set to
    vibrate. The filter also refuses every call while a notification listener asks for quiet
    (ZenModeHelper.java:255-273).

    Quiet passes too, though it lets through only favorites and a second call from one number.
    """
    volume = adb.shell("cmd", "audio", "get-stream-volume", STREAM_RING)
    zen = _dnd_listing(adb)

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
    kinds = policy[1].split(",")
    if "PRIORITY_CATEGORY_CALLS" not in kinds:
        return "Do Not Disturb is on and lets no calls through"
    if policy[2] == "PRIORITY_SENDERS_ANY":
        return None

    rules = _rules_on(zen)
    ends = [end for end in map(_quiet_end, rules) if end is not None]
    as_quiet = (
        policy[2] == "PRIORITY_SENDERS_STARRED" and "PRIORITY_CATEGORY_REPEAT_CALLERS" in kinds
    )
    if not (ends and as_quiet):
        return "Do Not Disturb is on and lets calls through from some people only"
    if len(rules) > 1:
        return "another Do Not Disturb rule is on besides Quiet"
    clock = re.fullmatch(r"(\d{1,19})\s*", adb.shell("date", "+%s"), re.ASCII)
    if not clock:
        return "Quiet is on, and the phone's clock couldn't be read"
    return None if ends[0] > int(clock[1]) else "Quiet is still on after its end"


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
    missing = install.missing_permissions(install.permissions(adb, install.SLAUNCHER, "Slauncher"))
    return f"Slauncher lacks {', '.join(missing)}" if missing else None


def dnd_access_is_allowed(phone: Phone, adb: Adb) -> str | None:
    # A build from before Quiet doesn't ask, and `install` doesn't allow it.
    if install.DND_PERMISSION not in install.permissions(adb, install.SLAUNCHER, "Slauncher"):
        return None
    if _slauncher_may_use_dnd(_dnd_listing(adb)):
        return None
    return "Slauncher may not use Do Not Disturb, so Quiet can't change"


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


def our_phone_has_the_role(phone: Phone, adb: Adb) -> str | None:
    holders = adb.shell("cmd", "role", "get-role-holders", "--user", "0", install.PHONE_ROLE)
    return None if holders.strip() == install.OUR_PHONE else "another app has the phone role"


def our_phone_has_its_permissions(phone: Phone, adb: Adb) -> str | None:
    missing = install.missing_permissions(
        install.permissions(adb, install.OUR_PHONE, install.OUR_PHONE_NAME)
    )
    return f"our Phone app lacks {', '.join(missing)}" if missing else None


def lineage_phone_can_take_over(phone: Phone, adb: Adb) -> str | None:
    return install.lineage_phone_fault(adb)


def call_line_matches(phone: Phone, adb: Adb) -> str | None:
    held = adb.shell("settings", "get", "secure", install.CALL_LINE_KEY).strip()
    # `settings get` prints this for a key that isn't set.
    if held == (install.call_line(phone) or "null"):
        return None
    return "the line to call on isn't the one the setup file names"


# Each check returns None when it passes, or the reason it failed.
CHECKS: dict[str, addon_phone.Check] = {
    "calls ring": calls_ring,
    "Slauncher is the home app": slauncher_is_home,
    "listener allowed": listener_is_allowed,
    "layout": layout_matches,
    "permissions": permissions_are_granted,
    "Do Not Disturb access": dnd_access_is_allowed,
    "installed versions": versions_match,
    "light and dark": night_follows_the_sun,
}


# These run only on a phone whose table says our_phone = true.
OUR_PHONE_CHECKS: dict[str, addon_phone.Check] = {
    "our Phone app has the phone role": our_phone_has_the_role,
    "our Phone app's permissions": our_phone_has_its_permissions,
    "LineageOS's Phone app can take over": lineage_phone_can_take_over,
    "line to call on": call_line_matches,
}


def quiet_is_on(adb: Adb) -> bool:
    """Tell whether any rule of Slauncher's is on, or could come back on at a restart.

    Dropping Slauncher's access before then would leave it on for good. So this asks less of the
    rule than `calls_ring` does, and an unreadable listing is an error.
    """
    rules = _rules_on(_dnd_listing(adb), or_snoozed=True)
    return any(f",pkg={install.SLAUNCHER}," in rule for rule in rules)


def nobody_is_starred(adb: Adb) -> bool:
    """Tell whether Quiet, if it may start, would silence every first call."""
    if not _slauncher_may_use_dnd(_dnd_listing(adb)):
        return False
    # Only the rows' numbers are asked for, so no name or phone number reaches the laptop.
    answer = adb.shell(
        *("content", "query", "--uri", "content://com.android.contacts/contacts"),
        *("--projection", "_id", "--where", "starred=1"),
    )
    if answer.strip() == "No result found.":
        return True
    if not re.fullmatch(r"(?:Row: \d+ _id=\d+\n)+", answer, re.ASCII):
        raise CheckError("the phone's favorites can't be read")
    return False


# Each is printed when it holds, and fails nothing.
NOTES: dict[str, Callable[[Adb], bool]] = {
    "quiet-on": quiet_is_on,
    "no-favorites": nobody_is_starred,
}


def add_commands(commands: argparse._SubParsersAction) -> None:
    command = commands.add_parser("check", help="check the phone's setup, changing nothing")
    command.add_argument("phone", metavar="PHONE")
    command.add_argument("--addon", action="store_true", help="check the add-on too")
    command.set_defaults(run=run)


def run(args: argparse.Namespace) -> int:
    phone = config.load(args.config, args.phone)
    adb = Adb(phone.serial)
    checks = CHECKS | OUR_PHONE_CHECKS if phone.our_phone else CHECKS
    passed = _report(checks, phone, adb, (ConfigError, install.InstallError, CheckError))
    if args.addon:
        # A missing file makes `adb` fail, and that is a finding here.
        passed = _report(addon_phone.CHECKS, phone, adb, SemaphoneError) and passed
    passed = _print_notes(adb) and passed
    return 0 if passed else 1


def _print_notes(adb: Adb) -> bool:
    """Print the notes that hold. One that can't be read fails, so that it never looks absent."""
    read = True
    for name, holds in NOTES.items():
        try:
            if holds(adb):
                print(f"note {name}")
        except CheckError as error:
            print(f"FAIL note {name}: {error}")
            read = False
    return read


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
