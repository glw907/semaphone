"""Install Slauncher on a phone, and go back from it.

Source lines cited here are from LineageOS's `lineage-24.0` branch.
"""

import argparse
import os
import re
import subprocess
from pathlib import Path

from semaphone import SemaphoneError, config
from semaphone.adb import Adb, one_line
from semaphone.config import Phone

SLAUNCHER = "io.github.glw907.semaphone.slauncher"
LISTENER = f"{SLAUNCHER}/io.github.glw907.semaphone.phone.MissedListener"
LINEAGE_LAUNCHER = "com.android.launcher3/.uioverrides.QuickstepLauncher"
LAYOUT_KEY = "semaphone_layout"
DND_PERMISSION = "android.permission.ACCESS_NOTIFICATION_POLICY"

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
    """
    count = len(phone.first_screen)
    if not 1 <= count <= MOST_FIRST_SCREEN_APPS:
        raise InstallError(
            f"refused: the first screen has {count} apps, and it holds 1 to {MOST_FIRST_SCREEN_APPS}"
        )
    renamed = [name for name in phone.names if name not in phone.first_screen]
    for names in (phone.first_screen, renamed):
        if len({phone.app(name).package for name in names}) != len(names):
            raise InstallError("refused: the setup file places or renames one app twice")

    text = "\n".join(
        [f"home {package_name(phone, name)} {_shown(phone, name)}" for name in phone.first_screen]
        + [f"name {package_name(phone, name)} {_shown(phone, name)}" for name in renamed]
        + [f"hide {package_name(phone, name)}" for name in phone.hide]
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


def permissions(adb: Adb) -> dict[str, bool]:
    """Read each permission the installed Slauncher asks for, and whether it has it."""
    # Settings.java:5677-5685 prints what it asks for, and :6110 and :6181 what it has.
    printed = adb.shell("dumpsys", "package", SLAUNCHER)
    if f"Package [{SLAUNCHER}]" not in printed:
        raise InstallError("the phone doesn't list Slauncher as installed")
    block = re.search(r"^( *)requested permissions:\n((?:\1 +\S.*\n)*)", printed, re.MULTILINE)
    # Every build asks for at least one, which AndroidX adds. `dumpsys` can also stop partway.
    if not block or "DUMP TIMEOUT" in printed:
        raise InstallError("the phone's list of Slauncher's permissions can't be read")
    asked = re.findall(r"^ *([\w.]+)", block[2], re.MULTILINE | re.ASCII)
    granted = set(re.findall(r"^ *([\w.]+): granted=true", printed, re.MULTILINE | re.ASCII))
    return {name: name in granted for name in asked}


def missing_permissions(asked: dict[str, bool]) -> list[str]:
    return [name for name, granted in asked.items() if not granted]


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
    write_record(phone, record | {package: version})
    return version


def _record_path(phone: Phone) -> Path:
    return phone.store / "records" / f"{phone.id}.toml"


def add_commands(commands: argparse._SubParsersAction) -> None:
    command = commands.add_parser("install", help="install Slauncher and send it its layout")
    command.add_argument("phone", metavar="PHONE")
    command.add_argument("apk", metavar="APK", type=Path, help="Slauncher's signed release build")
    command.set_defaults(run=install)
    command = commands.add_parser("back", help="make LineageOS's launcher the home app again")
    command.add_argument("phone", metavar="PHONE")
    command.set_defaults(run=back)


def install(args: argparse.Namespace) -> int:
    phone = config.load(args.config, args.phone)
    apk = args.apk.absolute()
    # Everything that can be refused comes before the first command to the phone.
    text = layout(phone)
    check_file(phone, apk, SLAUNCHER, "Slauncher")
    record = read_record(phone)

    adb = Adb(phone.serial)
    adb.run("install", "-r", str(apk), timeout=None)
    asked = permissions(adb)
    for permission in missing_permissions(asked):
        adb.shell("pm", "grant", SLAUNCHER, permission)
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


def back(args: argparse.Namespace) -> int:
    adb = Adb(config.load(args.config, args.phone).serial)
    adb.shell("cmd", "package", "set-home-activity", LINEAGE_LAUNCHER)
    # The phone was dark before Slauncher was installed.
    adb.shell("cmd", "uimode", "night", "yes")
    print("ok: LineageOS's launcher is the home app, and Slauncher is still installed")
    return 0
