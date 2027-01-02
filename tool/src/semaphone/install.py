"""Install Slauncher and our Phone app on a phone, and go back from them.

Source lines cited here are from LineageOS's `lineage-24.0` branch.
"""

import argparse
import dataclasses
import os
import re
import subprocess
from pathlib import Path

from semaphone import SemaphoneError, config
from semaphone.adb import Adb, AdbError, one_line
from semaphone.config import Phone

SLAUNCHER = "io.github.glw907.semaphone.slauncher"
LISTENER = f"{SLAUNCHER}/io.github.glw907.semaphone.phone.MissedListener"
LINEAGE_LAUNCHER = "com.android.launcher3/.uioverrides.QuickstepLauncher"
LAYOUT_KEY = "semaphone_layout"
DND_PERMISSION = "android.permission.ACCESS_NOTIFICATION_POLICY"

OUR_PHONE = "io.github.glw907.semaphone.dialer"
OUR_PHONE_NAME = "our Phone app"
APP_NAMES = {SLAUNCHER: "Slauncher", OUR_PHONE: OUR_PHONE_NAME}

LINEAGE_PHONE = "com.android.dialer"
# Telecom shows this page for an emergency call, and when ours fails (Telecomm's config.xml:31).
LINEAGE_CALL_SERVICE = f"{LINEAGE_PHONE}/com.android.incallui.InCallServiceImpl"
PHONE_ROLE = "android.app.role.DIALER"
CALL_LINE_KEY = "semaphone_call_line"
VOICEMAIL_STEP = """\
by hand: visual voicemail must be off in LineageOS's Phone app before ours takes over.
  It is in that app's Settings, under Voicemail. A carrier without it shows nothing to turn off.
  If it was still on, run `back`, turn it off, and run `install` again."""

MOST_FIRST_SCREEN_APPS = 6
# Android refuses a longer setting (SettingsState.java:110, 645-655).
MOST_LAYOUT_CHARACTERS = 32_768

PACKAGE = re.compile(r"[A-Za-z]\w*(\.[A-Za-z]\w*)+", re.ASCII)

# What the phone runs. Without it, `apksigner` asks a split file, which names no Android version, for
# a signature that only versions before 7 read.
PHONE_API = ("--min-sdk-version", "37")


class InstallError(SemaphoneError):
    """The install is refused, or the phone didn't do one of its steps."""


def layout(phone: Phone) -> str:
    """Write the layout Slauncher reads, as `docs/decisions/0002-how-a-layout-reaches-slauncher.md`.

    Slauncher ignores a layout with one wrong line and shows no error, so anything its `parseLayout`
    would refuse is refused here.

    When our Phone app is on, it takes the place of LineageOS's, which is hidden.
    """
    count = len(phone.first_screen)
    if not 1 <= count <= MOST_FIRST_SCREEN_APPS:
        raise InstallError(
            f"refused: the first screen has {count} apps, and it holds 1 to {MOST_FIRST_SCREEN_APPS}"
        )
    renamed = [name for name in phone.names if name not in phone.first_screen]
    for names in (phone.first_screen, renamed):
        if len({_placed(phone, name) for name in names}) != len(names):
            raise InstallError("refused: the setup file places or renames one app twice")

    hidden = [package_name(phone, name) for name in phone.hide]
    if phone.our_phone and LINEAGE_PHONE not in hidden:
        hidden.append(LINEAGE_PHONE)

    text = "\n".join(
        [f"home {_placed(phone, name)} {_shown(phone, name)}" for name in phone.first_screen]
        + [f"name {_placed(phone, name)} {_shown(phone, name)}" for name in renamed]
        + [f"hide {package}" for package in hidden]
    )
    # Android counts a character outside the first 65,536 as two.
    length = len(text.encode("utf-16-le")) // 2
    if length > MOST_LAYOUT_CHARACTERS:
        raise InstallError(
            f"refused: the layout is {length} characters long, and Android holds "
            f"{MOST_LAYOUT_CHARACTERS}"
        )
    return text


def package_name(phone: Phone, name: str) -> str:
    package = phone.app(name).package
    if not PACKAGE.fullmatch(package):
        raise InstallError(f"refused: the package of {name!r} isn't an Android package name")
    return package


def _placed(phone: Phone, name: str) -> str:
    """Return the package an app's line names, which is ours for LineageOS's Phone app."""
    package = package_name(phone, name)
    return OUR_PHONE if phone.our_phone and package == LINEAGE_PHONE else package


def call_line(phone: Phone) -> str | None:
    """Write the line our Phone app calls on, as it reads it. None leaves the phone's first."""
    if phone.call_line not in (None, 1, 2):
        raise InstallError("refused: 'call_line' in the setup file must be 1 or 2")
    return None if phone.call_line is None else str(phone.call_line)


def _shown(phone: Phone, name: str) -> str:
    shown = phone.names.get(name, name)
    if not shown or shown != shown.strip() or not shown.isprintable():
        raise InstallError(
            f"refused: the shown name of {name!r} must be one line with no blank end"
        )
    return shown


def check_file(phone: Phone, apk: Path, package: str, name: str) -> None:
    """Refuse a file that isn't the release build of one of this project's apps."""
    pinned = certificate(phone.release_cert_sha256 or "")
    if signers(apk) != {pinned}:
        raise InstallError("refused: the file isn't signed by the key pinned in the setup file")
    found = build_tool("aapt2", "dump", "packagename", str(apk)).strip()
    if found.endswith(".debug"):
        raise InstallError("refused: the file is a debug build")
    if found != package:
        raise InstallError(f"refused: the file isn't {name}")


def certificate(pinned: str) -> str:
    """Write a pinned certificate's SHA-256 as `apksigner` prints it, and refuse anything else."""
    pinned = pinned.replace(":", "").lower()
    if not re.fullmatch(r"[0-9a-f]{64}", pinned):
        raise InstallError("refused: the certificate pinned in the setup file isn't a SHA-256")
    return pinned


def signers(apk: Path) -> set[str]:
    """Return the SHA-256 of every certificate that signed a file, so a second signer's shows.

    Google's store adds a stamp of its own to a file. Android doesn't install by it, so its
    certificate is left out.
    """
    printed = build_tool("apksigner", "verify", *PHONE_API, "--print-certs", str(apk))
    lines = re.findall(r"^(.*)certificate SHA-256 digest: *(\S+)", printed, re.MULTILINE)
    return {digest for signer, digest in lines if not signer.startswith("Source Stamp Signer")}


def build_tool(name: str, *args: str) -> str:
    """Run one of Android's build tools, or its stand-in from `SEMAPHONE_` and the tool's name."""
    program = os.environ.get(f"SEMAPHONE_{name.upper()}") or name
    try:
        done = subprocess.run(
            [program, *args],
            check=False,
            capture_output=True,
            stdin=subprocess.DEVNULL,
            timeout=60,
            encoding="utf-8",
            errors="replace",
        )
    except OSError as error:
        raise InstallError(f"can't run {program}: {error.strerror}") from None
    except subprocess.TimeoutExpired:
        raise InstallError(f"{name} didn't finish in 60 seconds") from None
    if done.returncode:
        # A Java program follows its reason with a stack trace.
        reason = one_line(done.stderr.strip().partition("\n")[0]) or "it gave no reason"
        raise InstallError(f"refused: {name} can't accept the file: {reason}")
    return done.stdout


def permissions(adb: Adb, package: str) -> dict[str, bool]:
    """Read each permission an installed app of ours asks for, and whether it has it."""
    # Settings.java:5677-5685 prints what it asks for, and :6110 and :6181 what it has.
    printed = adb.shell("dumpsys", "package", package)
    if f"Package [{package}]" not in printed:
        raise InstallError(f"the phone doesn't list {APP_NAMES[package]} as installed")
    block = re.search(r"^( *)requested permissions:\n((?:\1 +\S.*\n)*)", printed, re.MULTILINE)
    # Every build asks for at least one, which AndroidX adds. `dumpsys` can also stop partway.
    if not block or "DUMP TIMEOUT" in printed:
        raise InstallError(
            f"the phone's list of the permissions of {APP_NAMES[package]} can't be read"
        )
    asked = re.findall(r"^ *([\w.]+)", block[2], re.MULTILINE | re.ASCII)
    granted = set(re.findall(r"^ *([\w.]+): granted=true", printed, re.MULTILINE | re.ASCII))
    return {permission: permission in granted for permission in asked}


def missing_permissions(asked: dict[str, bool]) -> list[str]:
    return [name for name, granted in asked.items() if not granted]


def grant_missing(adb: Adb, package: str) -> dict[str, bool]:
    """Grant an app what it asks for and lacks, and return what it had before."""
    asked = permissions(adb, package)
    for permission in missing_permissions(asked):
        adb.shell("pm", "grant", package, permission)
    return asked


def lineage_phone_fault(adb: Adb) -> str | None:
    """Return why LineageOS's Phone app couldn't take over a call, or None when it could."""
    # Each command exits 0 whatever it finds, and the lists hold every package whose name contains
    # this one (PackageManagerShellCommand.java).
    row = f"package:{LINEAGE_PHONE}"
    listing = ("pm", "list", "packages", "--user", "0")
    if row not in adb.shell(*listing, LINEAGE_PHONE).splitlines():
        return "LineageOS's Phone app isn't on the phone"
    if row not in adb.shell(*listing, "-e", LINEAGE_PHONE).splitlines():
        return "LineageOS's Phone app is turned off"
    services = adb.shell(
        *("cmd", "package", "query-services", "--user", "0", "--components"),
        *("-a", "android.telecom.InCallService", "-p", LINEAGE_PHONE),
    )
    if LINEAGE_CALL_SERVICE not in services.splitlines():
        return "LineageOS's Phone app has no call service"
    return None


def role_holders(adb: Adb, role: str) -> list[str]:
    return adb.shell("cmd", "role", "get-role-holders", "--user", "0", role).split()


def installed_versions(adb: Adb) -> dict[str, int]:
    """Read the version code of every app on the phone, by package."""
    printed = adb.shell("cmd", "package", "list", "packages", "--show-versioncode")
    found = re.findall(r"^package:(\S+) versionCode:(\d{1,19})$", printed, re.MULTILINE | re.ASCII)
    return {package: int(code) for package, code in found}


def read_record(phone: Phone) -> dict[str, int]:
    """Read the version code last installed for each package. A phone with no record has none."""
    path = _record_path(phone)
    if not path.exists():
        return {}
    record = config.read_toml(path, "the phone's record")
    if not all(PACKAGE.fullmatch(name) and type(code) is int for name, code in record.items()):
        raise InstallError(f"{path} must give each package one version code")
    return record


def write_record(phone: Phone, record: dict[str, int]) -> None:
    path = _record_path(phone)
    text = "".join(f'"{package}" = {code}\n' for package, code in sorted(record.items()))
    fresh = path.with_suffix(".new")
    try:
        path.parent.mkdir(mode=0o700, exist_ok=True)
        fresh.touch(mode=0o600)
        fresh.write_text(text, encoding="utf-8")
        # In one move, so a cut-off write can't lose the versions of the phone's other apps.
        fresh.replace(path)
    except OSError as error:
        raise InstallError(f"can't write {path}: {error.strerror}") from None


def record_version(phone: Phone, adb: Adb, record: dict[str, int], package: str, name: str) -> int:
    """Add the version the phone now has of one of our apps to its record, and return it."""
    version = installed_versions(adb).get(package)
    if version is None:
        raise InstallError(f"the phone doesn't say which version of {name} it has")
    record[package] = version
    write_record(phone, record)
    return version


def _record_path(phone: Phone) -> Path:
    return phone.store / "records" / f"{phone.id}.toml"


def add_commands(commands: argparse._SubParsersAction) -> None:
    command = commands.add_parser("install", help="install Slauncher and send it its layout")
    command.add_argument("phone", metavar="PHONE")
    command.add_argument("apk", metavar="APK", type=Path, help="Slauncher's signed release build")
    command.add_argument(
        "--phone-app",
        metavar="FILE",
        type=Path,
        help="our Phone app's signed release build, for a phone with our_phone = true",
    )
    command.set_defaults(run=install)
    command = commands.add_parser("back", help="go back to LineageOS's launcher and Phone app")
    command.add_argument("phone", metavar="PHONE")
    command.set_defaults(run=back)


def install(args: argparse.Namespace) -> int:
    phone = config.load(args.config, args.phone)
    apk = args.apk.absolute()
    # Everything that can be refused comes before the first command to the phone.
    text = layout(phone)
    check_file(phone, apk, SLAUNCHER, "Slauncher")
    phone_apk = _phone_file(phone, args.phone_app)
    line = call_line(phone)
    record = read_record(phone)

    adb = Adb(phone.serial)
    # First, so that Slauncher's layout never names an app that isn't there.
    if phone_apk:
        _install_our_phone(phone, adb, phone_apk, line, record)
    adb.run("install", "-r", str(apk), timeout=None)
    asked = grant_missing(adb, SLAUNCHER)
    adb.shell("settings", "put", "secure", LAYOUT_KEY, text)
    # It prints nothing when it works, and exits 0 either way (NotificationShellCmd.java:450-454).
    if adb.shell("cmd", "notification", "allow_listener", LISTENER).strip():
        raise InstallError("the phone didn't let Slauncher read notifications")
    # Its permission only lets a build ask. This access is what lets Quiet change Do Not Disturb.
    if DND_PERMISSION in asked and (
        adb.shell("cmd", "notification", "allow_dnd", SLAUNCHER).strip()
    ):
        raise InstallError("the phone didn't let Slauncher use Do Not Disturb")
    adb.shell("cmd", "package", "set-home-activity", SLAUNCHER)
    adb.shell("cmd", "uimode", "night", "auto")

    version = record_version(phone, adb, record, SLAUNCHER, "Slauncher")
    print(f"ok: Slauncher version {version} is installed and is the home app")
    return 0


def _phone_file(phone: Phone, given: Path | None) -> Path | None:
    """Return our Phone app's file, or None on a phone that keeps LineageOS's."""
    if not phone.our_phone:
        if given:
            raise InstallError(
                "refused: the setup file doesn't say our_phone = true for this phone"
            )
        return None
    if not given:
        raise InstallError(
            "refused: our_phone is on, so name our Phone app's file with --phone-app"
        )
    apk = given.absolute()
    check_file(phone, apk, OUR_PHONE, OUR_PHONE_NAME)
    return apk


def _install_our_phone(
    phone: Phone, adb: Adb, apk: Path, line: str | None, record: dict[str, int]
) -> None:
    """Install our Phone app and give it the phone role."""
    fault = lineage_phone_fault(adb)
    if fault:
        raise InstallError(f"refused: {fault}, and it must be there for when ours fails")
    print(VOICEMAIL_STEP, flush=True)

    adb.run("install", "-r", str(apk), timeout=None)
    # The role itself grants most of what the app asks for.
    _give_role(adb)
    grant_missing(adb, OUR_PHONE)
    if line:
        adb.shell("settings", "put", "secure", CALL_LINE_KEY, line)
    else:
        adb.shell("settings", "delete", "secure", CALL_LINE_KEY)
    version = record_version(phone, adb, record, OUR_PHONE, OUR_PHONE_NAME)
    print(f"ok: our Phone app version {version} is installed and has the phone role")


def _give_role(adb: Adb) -> None:
    adb.shell("cmd", "role", "add-role-holder", "--user", "0", PHONE_ROLE, OUR_PHONE)


def _return_role(adb: Adb) -> None:
    """Return the phone role to LineageOS's Phone app, or keep ours when that one can't take it.

    LineageOS takes the role from ours first, then offers it to its own app. With that app missing,
    the command succeeds and nobody has the role. With it off, the command fails and nobody has it
    (RoleControllerServiceImpl.java:304-335, 446-455).
    """
    refused = None
    try:
        adb.shell("cmd", "role", "remove-role-holder", "--user", "0", PHONE_ROLE, OUR_PHONE)
    except AdbError as error:
        refused = error
    holders = role_holders(adb, PHONE_ROLE)
    if holders == [LINEAGE_PHONE]:
        return
    if not holders:
        try:
            _give_role(adb)
        except AdbError as error:
            raise InstallError(
                f"the phone has no Phone app, and can't show a call: {error}"
            ) from None
        fault = lineage_phone_fault(adb) or "LineageOS's Phone app didn't take the phone role"
        raise InstallError(f"{fault}, so our Phone app has the role again")
    raise refused or InstallError(
        "LineageOS's Phone app didn't get the phone role: another app has it"
    )


def back(args: argparse.Namespace) -> int:
    phone = config.load(args.config, args.phone)
    adb = Adb(phone.serial)
    # Before all that could fail, because a phone that can't take a call matters most.
    if phone.our_phone:
        _return_role(adb)
        print("ok: LineageOS's Phone app has the phone role, and ours is still installed")
    adb.shell("cmd", "package", "set-home-activity", LINEAGE_LAUNCHER)
    # The phone was dark before Slauncher was installed.
    adb.shell("cmd", "uimode", "night", "yes")
    if phone.our_phone:
        adb.shell("settings", "delete", "secure", CALL_LINE_KEY)
        kept = layout(dataclasses.replace(phone, our_phone=False))
        adb.shell("settings", "put", "secure", LAYOUT_KEY, kept)
    print("ok: LineageOS's launcher is the home app, and Slauncher is still installed")
    return 0
