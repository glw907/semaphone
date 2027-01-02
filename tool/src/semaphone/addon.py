"""Build the add-on's two zips from the signed apps, the theme, and the fonts.

`addon/update-binary` installs what this writes, and refuses a zip whose list, names, or required
files differ from what it expects.
"""

import argparse
import contextlib
import hashlib
import re
import zipfile
from collections.abc import Iterable, Iterator
from dataclasses import dataclass
from io import BytesIO
from pathlib import Path

from semaphone import SemaphoneError
from semaphone.install import PACKAGE, InstallError, build_tool, signers

INSTALL_ZIP = "semaphone-addon.zip"
REMOVAL_ZIP = "semaphone-addon-remove.zip"

UPDATE_BINARY = "update-binary"
ALLOWLIST = "privapp-permissions-semaphone.xml"
LEVELS = "permission-levels.tsv"
# Where each script that stays on the phone goes.
SCRIPTS = {
    "60-semaphone.sh": "/system/addon.d/60-semaphone.sh",
    "font-edit.sh": "/product/etc/semaphone/font-edit.sh",
}
ALLOWLIST_PATH = f"/product/etc/permissions/{ALLOWLIST}"
# The package that gives LineageOS's named colors ours.
THEME = "SemaphoneTheme.apk"
THEME_PATH = f"/product/overlay/SemaphoneTheme/{THEME}"
THEME_PACKAGE = "io.github.glw907.semaphone.theme"
# The fonts that font-edit.sh names.
FONTS = (
    "shippori_mincho.ttf",
    "zen_kaku.ttf",
    "zen_kaku_medium.ttf",
    "zen_kaku_bold.ttf",
    "zen_kaku_black.ttf",
)
FONT_FOLDER = "/product/fonts"

# A file's name becomes part of a path on the phone, and update-binary takes no other characters.
SAFE_NAME = re.compile(r"[A-Za-z0-9_-][A-Za-z0-9._-]*", re.ASCII)

# Any app may hold the first two. `system` and `signatureOrSystem` are older words for `privileged`
# and `signature|privileged` (attrs_manifest.xml). Any other level takes the system's key or a role.
ORDINARY = {"normal", "dangerous"}
PRIVILEGED = {"privileged", "system", "signatureOrSystem"}
HOLDABLE = ORDINARY | PRIVILEGED | {"preinstalled"}

# The oldest time a zip can hold. A fixed one gives the same bytes at each build.
ZIP_TIME = (1980, 1, 1, 0, 0, 0)


class AddonError(SemaphoneError):
    """The add-on can't be built, or a step with it is refused or failed."""


@dataclass(frozen=True)
class Packed:
    """A file of the add-on: its name in the zip, its path on the phone, and its content."""

    name: str
    path: str
    content: bytes


def read_levels(path: Path) -> dict[str, list[set[str]]]:
    """Read each permission's levels.

    LineageOS defines some permissions twice, and a build flag picks one. The manifest doesn't say
    which, so both are kept.
    """
    levels: dict[str, list[set[str]]] = {}
    for line in _read(path).decode("utf-8", "replace").splitlines():
        if line.startswith("#"):
            continue
        row = re.fullmatch(r"([\w.]+)\t([\w|]+)", line, re.ASCII)
        if not row:
            raise AddonError(f"{path} has a line that isn't a permission and its level")
        levels.setdefault(row[1], []).append(set(row[2].split("|")))
    return levels


def privileged_permissions(asked: Iterable[str], levels: dict[str, list[set[str]]]) -> list[str]:
    """Pick the permissions that need a line in the allowlist, and refuse any the app can't hold."""
    picked = []
    for name in sorted(set(asked)):
        if name not in levels:
            raise AddonError(f"refused: {name!r} isn't in {LEVELS}")
        if not all(level & HOLDABLE for level in levels[name]):
            raise AddonError(f"refused: only the system's own key can hold {name}")
        if any(level & PRIVILEGED for level in levels[name]):
            picked.append(name)
    return picked


def asked_permissions(apk: Path) -> tuple[str, list[str]]:
    """Return an APK's package and the permissions its manifest asks for."""
    printed = build_tool("aapt2", "dump", "permissions", str(apk))
    package = re.match(r"package: (\S+)\n", printed)
    if not package or not PACKAGE.fullmatch(package[1]):
        raise AddonError("refused: aapt2 names no package")
    asked = []
    for line in printed.splitlines():
        if line.startswith("uses-permission"):
            name = re.fullmatch(r"uses-permission(?:-sdk-23)?: name='([^']+)'.*", line)
            if not name:
                raise AddonError("refused: its list of permissions can't be read")
            asked.append(name[1])
    # Android also reads uses-permission-sdk-m (ParsingPackageUtils.java:1072-1074), which
    # `dump permissions` leaves out. An unlisted privileged permission can stop the phone's start.
    # Android ignores a tag's namespace, and a namespace can hold a space or a line's end, so this
    # looks for the word anywhere.
    tree = build_tool("aapt2", "dump", "xmltree", "--file", "AndroidManifest.xml", str(apk))
    if "E: manifest" not in tree:
        raise AddonError("refused: its manifest can't be read")
    if "uses-permission-sdk-m" in tree:
        raise AddonError("refused: aapt2 doesn't list what its uses-permission-sdk-m asks for")
    return package[1], asked


def allowlist(apps: dict[str, list[str]]) -> bytes:
    """Write the file that lets each package hold its privileged permissions."""
    lines = ['<?xml version="1.0" encoding="utf-8"?>', "<permissions>"]
    for package, permissions in sorted(apps.items()):
        if permissions:
            lines.append(f'    <privapp-permissions package="{package}">')
            lines += [f'        <permission name="{name}"/>' for name in permissions]
            lines.append("    </privapp-permissions>")
    lines.append("</permissions>")
    return "".join(f"{line}\n" for line in lines).encode()


def write_zip(files: Iterable[tuple[str, bytes]]) -> bytes:
    """Zip the files with fixed times and modes.

    They are stored, not compressed, because another version of zlib could write other bytes.
    """
    buffer = BytesIO()
    with zipfile.ZipFile(buffer, "w", zipfile.ZIP_STORED) as package:
        for name, content in files:
            entry = zipfile.ZipInfo(name, ZIP_TIME)
            entry.create_system = 3  # Unix, whatever the laptop runs.
            entry.external_attr = 0o100644 << 16
            package.writestr(entry, content)
    return buffer.getvalue()


def _read(path: Path) -> bytes:
    try:
        return path.read_bytes()
    except OSError as error:
        raise AddonError(f"can't read {path}: {error.strerror}") from None


def _files(folder: Path, suffix: str) -> list[Path]:
    found = sorted(folder.glob(f"*{suffix}"))
    if not found:
        raise AddonError(f"refused: {folder} holds no {suffix} file")
    for path in found:
        if not SAFE_NAME.fullmatch(path.stem):
            raise AddonError(
                f"refused: {path.name!r} may have only letters, digits, and ._- in its name"
            )
    return found


@contextlib.contextmanager
def _signed(apk: Path) -> Iterator[None]:
    """Refuse an unsigned file, and name the file in any error the body raises."""
    try:
        if not signers(apk):
            raise AddonError("refused: it isn't signed")
        yield
    except (AddonError, InstallError) as error:
        raise AddonError(f"stopped at {apk.name}: {error}") from None


def _pack_apps(folder: Path, levels: dict[str, list[set[str]]]) -> list[Packed]:
    """Check each app, and return the apps and the allowlist they need."""
    packed = []
    allowed: dict[str, list[str]] = {}
    for apk in _files(folder, ".apk"):
        with _signed(apk):
            package, asked = asked_permissions(apk)
            if package == THEME_PACKAGE:
                raise AddonError("refused: the theme isn't an app. Give it with --theme")
            if package in allowed:
                raise AddonError(f"refused: another file is {package} too")
            allowed[package] = privileged_permissions(asked, levels)
        path = f"/product/priv-app/{apk.stem}/{apk.name}"
        packed.append(Packed(f"apps/{apk.name}", path, _read(apk)))
    return [*packed, Packed(ALLOWLIST, ALLOWLIST_PATH, allowlist(allowed))]


def _pack_theme(apk: Path) -> Packed:
    """Check that a file is the signed theme, and give it the one name the phone takes."""
    content = _read(apk)
    with _signed(apk):
        package = build_tool("aapt2", "dump", "packagename", str(apk)).strip()
        if package != THEME_PACKAGE:
            raise AddonError(f"refused: its package is {package!r}, not {THEME_PACKAGE}")
    return Packed(THEME, THEME_PATH, content)


def _pack_fonts(folder: Path) -> list[Packed]:
    fonts = _files(folder, ".ttf")
    for name in FONTS:
        if name not in {font.name for font in fonts}:
            raise AddonError(f"refused: {folder} lacks {name}")
    return [Packed(f"fonts/{f.name}", f"{FONT_FOLDER}/{f.name}", _read(f)) for f in fonts]


def add_build(actions: argparse._SubParsersAction) -> None:
    """Add `build` to the actions of `addon`, which `addon_phone` makes."""
    action = actions.add_parser("build", help="write the add-on zip and the removal zip")
    action.add_argument(
        "--apks", type=Path, required=True, metavar="DIR", help="the signed apps, as NAME.apk"
    )
    action.add_argument(
        "--theme", type=Path, required=True, metavar="FILE", help="the signed theme"
    )
    action.add_argument(
        "--fonts", type=Path, required=True, metavar="DIR", help="the fonts, as NAME.ttf"
    )
    action.add_argument(
        "--out", type=Path, required=True, metavar="DIR", help="where the two zips go"
    )
    action.add_argument(
        "--scripts",
        type=Path,
        default=Path("addon"),
        metavar="DIR",
        help="the add-on's scripts and its table of permissions (default: %(default)s)",
    )
    action.set_defaults(run=build)


def build(args: argparse.Namespace) -> int:
    script = (f"META-INF/com/google/android/{UPDATE_BINARY}", _read(args.scripts / UPDATE_BINARY))
    packed = [
        *_pack_apps(args.apks, read_levels(args.scripts / LEVELS)),
        _pack_theme(args.theme),
        *_pack_fonts(args.fonts),
        *(Packed(name, path, _read(args.scripts / name)) for name, path in SCRIPTS.items()),
    ]
    listed = "".join(f"{hashlib.sha256(f.content).hexdigest()}  {f.path}\n" for f in packed)
    payload = [("semaphone.files", listed.encode()), *((f.name, f.content) for f in packed)]
    # update-binary removes the add-on when a zip holds nothing but the script.
    zips = {INSTALL_ZIP: write_zip([script, *payload]), REMOVAL_ZIP: write_zip([script])}

    try:
        args.out.mkdir(parents=True, exist_ok=True)
        for name, content in zips.items():
            fresh = args.out / f"{name}.new"
            fresh.write_bytes(content)
            fresh.replace(args.out / name)
    except OSError as error:
        raise AddonError(f"can't write to {args.out}: {error.strerror}") from None
    for name in zips:
        print(f"ok: wrote {args.out / name}")
    return 0
