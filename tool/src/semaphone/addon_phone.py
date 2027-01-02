"""Ready a phone for the add-on, send it, set the test app's access, and check what is there.

Nothing here restarts a phone. Recovery is started by hand. Source lines cited here are from
LineageOS's `lineage-24.0` branch.
"""

import argparse
import hashlib
import re
import subprocess
import tempfile
from collections.abc import Callable
from datetime import datetime
from pathlib import Path

from semaphone import addon, config, probe
from semaphone.adb import Adb, AdbError, one_line
from semaphone.addon import AddonError
from semaphone.config import Phone

FONT_FILE = "/product/etc/fonts_customization.xml"
FILE_LIST = "/product/etc/semaphone/semaphone.files"
FONT_EDIT = addon.SCRIPTS["font-edit.sh"]
LABEL = "u:object_r:system_file:s0"

# The five fonts are 188 KB, and the rest is room for the theme and the apps. `update-binary` wants
# twice the payload free and measures its own zip before it writes, so `ready` only finds a full
# partition early.
PAYLOAD_KILOBYTES = 20 * 1024

# What font-edit.sh exits with when the file already names our fonts.
ALREADY_EDITED = 3

# Our light and dark backgrounds, as the theme's colors.xml gives them to LineageOS's names.
BACKGROUNDS = {
    "system_background_light": "#DFD9D1",
    "system_background_dark": "#151310",
}

# The permissions in the test app's manifest that Android calls dangerous.
GRANTS = (
    "ACCESS_FINE_LOCATION",
    "ACCESS_COARSE_LOCATION",
    "NEARBY_WIFI_DEVICES",
    "BLUETOOTH_CONNECT",
    "BLUETOOTH_SCAN",
    "READ_PHONE_STATE",
    "READ_PHONE_NUMBERS",
    "READ_CALL_LOG",
    "WRITE_CALL_LOG",
)

type Check = Callable[[Phone, Adb], str | None]


def add_commands(commands: argparse._SubParsersAction) -> None:
    command = commands.add_parser("addon", help="build the add-on and look after it on a phone")
    actions = command.add_subparsers(required=True, metavar="ACTION")
    addon.add_build(actions)

    action = actions.add_parser("ready", help="read whether a phone can take the add-on")
    action.add_argument("phone", metavar="PHONE")
    action.add_argument(
        "--scripts",
        type=Path,
        default=Path("addon"),
        metavar="DIR",
        help="the folder that holds font-edit.sh (default: %(default)s)",
    )
    action.set_defaults(run=ready)
    action = actions.add_parser("send", help="send a zip to a phone that waits for a sideload")
    action.add_argument("phone", metavar="PHONE")
    action.add_argument("zip", metavar="ZIP", type=Path)
    action.set_defaults(run=send)
    action = actions.add_parser("grant", help="give the test app its permissions")
    action.add_argument("phone", metavar="PHONE")
    action.set_defaults(run=grant)
    action = actions.add_parser("revoke", help="take back the test app's two lasting accesses")
    action.add_argument("phone", metavar="PHONE")
    action.set_defaults(run=revoke)


def ready(args: argparse.Namespace) -> int:
    phone = config.load(args.config, args.phone)
    script = (args.scripts / "font-edit.sh").absolute()
    if not script.is_file():
        raise AddonError(f"{args.scripts} holds no font-edit.sh")
    adb = Adb(phone.serial)
    digest, font_reason = _try_font_edit(adb, script)
    reasons = {
        "LineageOS version": _version_fault(adb),
        "slot": _slot_fault(adb),
        "free space": _space_fault(adb),
        "font file": font_reason,
    }
    for name, reason in reasons.items():
        print(f"FAIL {name}: {reason}" if reason else f"ok {name}")
    # A file that is already edited, or isn't the one we know, is no record of LineageOS's own.
    if font_reason is None:
        print(f"note font file: {_keep_hash(phone, digest)}")
    return 1 if any(reasons.values()) else 0


def _version_fault(adb: Adb) -> str | None:
    version = adb.shell("getprop", "ro.lineage.version").strip()
    if re.match(r"24(?!\d)", version):
        return None
    return f"the add-on is for LineageOS 24, and the phone says {one_line(version) or 'nothing'}"


def _slot_fault(adb: Adb) -> str | None:
    slot = adb.shell("getprop", "ro.boot.slot_suffix").strip()
    return None if slot in ("_a", "_b") else "the phone doesn't say which slot it runs from"


def _space_fault(adb: Adb) -> str | None:
    lines = adb.shell("df", "-Pk", "/product").splitlines()
    row = re.match(r"\S+ +\d+ +\d+ +(\d{1,12}) ", lines[1], re.ASCII) if len(lines) == 2 else None
    if not row:
        return "the product partition's free space couldn't be read"
    free, needed = int(row[1]), 2 * PAYLOAD_KILOBYTES
    if free >= needed:
        return None
    return f"the product partition has {free} KB free and the add-on needs {needed}"


def _try_font_edit(adb: Adb, script: Path) -> tuple[str, str | None]:
    """Run the edit on a copy of the phone's font file. Return the copy's SHA-256 and any fault."""
    with tempfile.TemporaryDirectory() as folder:
        pulled = Path(folder) / "pulled.xml"
        adb.run("pull", FONT_FILE, str(pulled))
        try:
            digest = hashlib.sha256(pulled.read_bytes()).hexdigest()
            done = subprocess.run(
                ["sh", str(script), str(pulled), str(Path(folder) / "edited.xml")],
                check=False,
                capture_output=True,
                stdin=subprocess.DEVNULL,
                timeout=60,
            )
        except OSError as error:
            raise AddonError(f"can't try the font edit: {error.strerror}") from None
        except subprocess.TimeoutExpired:
            raise AddonError("font-edit.sh didn't finish in 60 seconds") from None
    if done.returncode == 0:
        return digest, None
    if done.returncode == ALREADY_EDITED:
        return digest, "it is already edited, so an add-on is on the phone"
    return digest, one_line(done.stderr.decode(errors="replace")) or "font-edit.sh gave no reason"


def _keep_hash(phone: Phone, digest: str) -> str:
    """Add the hash to the phone's list, and say how it compares with the last one there.

    The list keeps every hash, so a difference can still be seen after the command is run again.
    """
    path = phone.store / "fonts" / f"{phone.id}.txt"
    try:
        path.parent.mkdir(mode=0o700, exist_ok=True)
        path.touch(mode=0o600)
        kept = path.read_text(encoding="utf-8", errors="replace").splitlines()
        if not all(re.fullmatch(r"\S+ [0-9a-f]{64}", line) for line in kept):
            raise AddonError(f"{path} has a line that isn't a time and a SHA-256")
        with path.open("a", encoding="utf-8") as file:
            file.write(f"{datetime.now().astimezone().isoformat(timespec='seconds')} {digest}\n")
    except OSError as error:
        raise AddonError(f"can't write {path}: {error.strerror}") from None
    if not kept:
        return "its hash is saved, and none was saved before"
    before = kept[-1].split()[1]
    if before == digest:
        return "its hash equals the one saved before"
    return f"its hash DIFFERS from the one saved before. It was {before} and is {digest}"


def send(args: argparse.Namespace) -> int:
    phone = config.load(args.config, args.phone)
    package = args.zip.absolute()
    if not package.is_file():
        raise AddonError(f"{args.zip} isn't a file")
    adb = Adb(phone.serial)
    state = adb.run("get-state").strip()
    if state != "sideload":
        raise AddonError(
            f"refused: the phone says {one_line(state)!r}, and a sideload is started in recovery"
        )
    print("Sending the zip. The phone's screen shows how far it is.", flush=True)
    try:
        adb.run("sideload", str(package), timeout=None)
    except AdbError as error:
        # LineageOS's guide says `adb` can stop at 47% and report a failure after a good install.
        raise AddonError(
            f"{error}. The phone's screen says whether recovery installed it"
        ) from None
    print("ok: the zip is sent. The phone's screen says whether recovery installed it")
    return 0


def grant(args: argparse.Namespace) -> int:
    adb = Adb(config.load(args.config, args.phone).serial)
    for permission in GRANTS:
        adb.shell("pm", "grant", probe.PACKAGE, f"android.permission.{permission}")
    adb.shell("cmd", "appops", "set", probe.PACKAGE, "WRITE_SMS", "allow")
    _set_dnd_access(adb, "allow_dnd")
    print("ok: the test app has its permissions")
    return 0


def revoke(args: argparse.Namespace) -> int:
    adb = Adb(config.load(args.config, args.phone).serial)
    if _names_rule(adb.shell("dumpsys", "notification", "--zen")):
        # Without its access the app can't remove the rule.
        raise AddonError(
            "refused: the phone holds a Do Not Disturb rule of the test app's. "
            "Run `probe` to remove it, then this again"
        )
    adb.shell("cmd", "appops", "set", probe.PACKAGE, "WRITE_SMS", "default")
    _set_dnd_access(adb, "disallow_dnd")
    print("ok: the test app can't write texts or change Do Not Disturb")
    return 0


def _set_dnd_access(adb: Adb, action: str) -> None:
    # It prints nothing when it works, and exits 0 either way (NotificationShellCmd.java:450-454).
    if adb.shell("cmd", "notification", action, probe.PACKAGE).strip():
        raise AddonError("the phone didn't change the test app's Do Not Disturb access")


def _names_rule(zen: str) -> bool:
    """Tell whether the phone's rules name the test app, or refuse a listing that can't be read.

    An app chooses its rule's name, which can hold line breaks and forge the end of any part of the
    listing. So the app counts wherever it is listed, a removed rule that Android keeps included.
    """
    # The log after this line repeats old configs, so a rule removed long ago still shows in it. The
    # last such line is used, because a name can hold a false one.
    whole = re.match(
        r"(.*^ *mConfig=ZenModeConfig\[.*^automaticRules=.*)^ *mSuppressedEffects=",
        zen,
        re.MULTILINE | re.DOTALL,
    )
    if not whole or "DUMP TIMEOUT" in zen:
        raise AddonError("refused: the phone's list of Do Not Disturb rules can't be read")
    return re.search(rf"\bpkg={re.escape(probe.PACKAGE)}(?![\w.])", whole[1]) is not None


def app_is_privileged(phone: Phone, adb: Adb) -> str | None:
    printed = adb.shell("dumpsys", "package", probe.PACKAGE)
    # Settings.java:5345 prints the path and :5635 the flags. An app updated since has its system copy
    # under "Hidden system packages", in the same form.
    blocks = re.split(r"^  Package \[", printed, flags=re.MULTILINE)[1:]
    copies = [
        block
        for block in blocks
        if block.startswith(f"{probe.PACKAGE}]")
        and re.search(r"^ +codePath=/product/priv-app/", block, re.MULTILINE)
    ]
    if not copies:
        return "the phone has no system copy of the test app"
    if not any(
        re.search(r"^ +privatePkgFlags=\[.* PRIVILEGED .*\]$", copy, re.MULTILINE)
        for copy in copies
    ):
        return "the test app's system copy isn't privileged"
    return None


def files_match(phone: Phone, adb: Adb) -> str | None:
    for path, digest in _listed_files(adb).items():
        if adb.shell("sha256sum", path).split(" ")[0] != digest:
            return f"{path} isn't the file the add-on installed"
    return None


def labels_are_set(phone: Phone, adb: Adb) -> str | None:
    for path in _listed_files(adb):
        if adb.shell("ls", "-Z", path).split(" ")[0] != LABEL:
            return f"{path} doesn't have the label {LABEL}"
    return None


def _listed_files(adb: Adb) -> dict[str, str]:
    """Read the SHA-256 of each file the phone's list names, and refuse a list that lacks one."""
    listed = {}
    for line in adb.shell("cat", FILE_LIST).splitlines():
        # update-binary takes these characters and no part that starts with a dot.
        path = r"/(?:product|system)(?:/[A-Za-z0-9_-][A-Za-z0-9._-]*)+"
        row = re.fullmatch(rf"([0-9a-f]{{64}})  ({path})", line)
        if not row:
            raise AddonError("the add-on's list on the phone has a line that can't be read")
        listed[row[2]] = row[1]
    required = [
        *addon.SCRIPTS.values(),
        addon.ALLOWLIST_PATH,
        addon.THEME_PATH,
        *(f"{addon.FONT_FOLDER}/{name}" for name in addon.FONTS),
    ]
    missing = [path for path in required if path not in listed]
    if missing:
        raise AddonError(f"the add-on's list on the phone lacks {', '.join(missing)}")
    if not any(path.startswith("/product/priv-app/") for path in listed):
        raise AddonError("the add-on's list on the phone names no app")
    return listed


def font_file_is_edited(phone: Phone, adb: Adb) -> str | None:
    # Its exit says which file this is. `adb` would report any but 0 as a failure of its own.
    printed = adb.run("shell", f"sh {FONT_EDIT} {FONT_FILE} /dev/null 2>/dev/null; echo $?")
    if printed.strip() == str(ALREADY_EDITED):
        return None
    return "the phone's font file doesn't name our fonts"


def theme_is_there(phone: Phone, adb: Adb) -> str | None:
    # `ls` fails when the file is missing, and its error is the reason.
    adb.shell("ls", addon.THEME_PATH)
    return None


def colors_are_ours(phone: Phone, adb: Adb) -> str | None:
    """Read two colors, which are ours only while the theme is on and above every other overlay."""
    for name, ours in BACKGROUNDS.items():
        printed = adb.shell("cmd", "overlay", "lookup", "android", f"android:color/{name}")
        # A color that names another prints as `@NUMBER -> #COLOR`. The hex has no leading zeros
        # (OverlayManagerShellCommand.java:545-555, TypedValue.java:796-797).
        color = re.fullmatch(r"(?:\S+ -> )?#([0-9a-f]{1,8})", printed.strip())
        if not color:
            return f"{name} can't be read. The phone says {one_line(printed) or 'nothing'}"
        if int(color[1], 16) != int(f"ff{ours[1:]}", 16):
            return f"{name} reads #{color[1]}, not our {ours}. The theme is off or covered"
    return None


# What `check --addon` adds. Each returns None when it passes, or the reason it failed.
CHECKS: dict[str, Check] = {
    "add-on's test app": app_is_privileged,
    "add-on's files": files_match,
    "add-on's labels": labels_are_set,
    "add-on's font file": font_file_is_edited,
    "add-on's theme": theme_is_there,
    "add-on's colors": colors_are_ours,
}
