"""A made-up phone in a folder, and only the commands that recovery has."""

import hashlib
import os
import re
import shutil
import subprocess
import tempfile
import unittest
import zipfile
from pathlib import Path

ADDON = Path(__file__).parents[1]
SCRIPTS = ("update-binary", "60-semaphone.sh", "font-edit.sh")
LABEL = "u:object_r:system_file:s0"

# What the scripts may call. The stand-ins answer for the phone's own commands, and
# for sync, which would flush the laptop's disks at each run.
LAPTOP = [
    "sh",
    "unzip",
    "basename",
    "cat",
    "chmod",
    "chown",
    "cmp",
    "cut",
    "dirname",
    "grep",
    "ls",
    "mkdir",
    "mktemp",
    "mv",
    "printf",
    "readlink",
    "rm",
    "rmdir",
    "sed",
    "sha256sum",
    "wc",
    "cp",
    "df",
]
STANDINS = ["getprop", "mount", "umount", "mountpoint", "blockdev", "chcon", "sync"]

FONT_FILE = """<?xml version="1.0" encoding="utf-8"?>
<fonts-modification version="1">
    <family customizationType="new-named-family" name="variable-display-large" fallback="google-sans">
        <font style="normal" weight="400">GoogleSansFlex-Regular.ttf
            <axis tag="wght" stylevalue="400"/>
            <axis tag="opsz" stylevalue="57.0"/>
        </font>
    </family>

    <family customizationType="new-named-family" name="google-sans-clock">
        <font>GoogleSansFlex-Regular.ttf
            <axis tag="ROND" stylevalue="100"/>
        </font>
    </family>
</fonts-modification>
"""

# What the edit adds. The order matters, because 600 is as near to 500 as to 700 and the first wins.
SANS_SERIF = """    <family customizationType="new-named-family" name="sans-serif">
        <font weight="300" style="normal">zen_kaku.ttf</font>
        <font weight="400" style="normal">zen_kaku_medium.ttf</font>
        <font weight="700" style="normal">zen_kaku_black.ttf</font>
        <font weight="500" style="normal">zen_kaku_bold.ttf</font>
        <font weight="900" style="normal">zen_kaku_black.ttf</font>
    </family>
"""

APK = "/product/priv-app/SemaphoneSettings/SemaphoneSettings.apk"
ALLOWLIST = "/product/etc/permissions/privapp-permissions-semaphone.xml"
UPDATE_SCRIPT = "/system/addon.d/60-semaphone.sh"
THEME = "/product/overlay/SemaphoneTheme/SemaphoneTheme.apk"
FONT_EDIT = "/product/etc/semaphone/font-edit.sh"
LIST = "/product/etc/semaphone/semaphone.files"
FONT = "/product/etc/fonts_customization.xml"
KEPT = FONT + ".semaphone-orig"


def payload() -> dict[str, bytes]:
    """Map each path on the phone to its content in a good zip."""
    fonts = (
        "shippori_mincho",
        "zen_kaku",
        "zen_kaku_medium",
        "zen_kaku_bold",
        "zen_kaku_black",
    )
    return {
        APK: b"made-up app" * 900,
        ALLOWLIST: b"<permissions/>\n",
        **{f"/product/fonts/{name}.ttf": name.encode() * 500 for name in fonts},
        THEME: b"made-up theme" * 300,
        UPDATE_SCRIPT: (ADDON / "60-semaphone.sh").read_bytes(),
        FONT_EDIT: (ADDON / "font-edit.sh").read_bytes(),
    }


def zip_name(path: str) -> str:
    folder = {"priv-app": "apps/", "fonts": "fonts/"}.get(path.split("/")[2], "")
    return folder + Path(path).name


def write(path: Path, content: bytes | str) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_bytes(content.encode() if isinstance(content, str) else content)


def snapshot(folder: Path) -> dict[str, tuple]:
    """Map each path under a folder to its mode and, for a file, its time and content."""
    tree = {}
    for path in sorted(folder.rglob("*")):
        status = path.lstat()
        content = (status.st_mtime_ns, path.read_bytes()) if path.is_file() else ()
        tree[str(path.relative_to(folder))] = (oct(status.st_mode), *content)
    return tree


def without_times(tree: dict[str, tuple]) -> dict[str, tuple]:
    """Drop the times, because an edit or a copy from a zip sets a new one."""
    return {path: (entry[0], *entry[2:]) for path, entry in tree.items()}


class Phone(unittest.TestCase):
    def setUp(self):
        folder = tempfile.TemporaryDirectory()
        self.addCleanup(folder.cleanup)
        self.folder = Path(folder.name)
        self.root = self.folder / "root"
        self.bin = self.folder / "bin"
        self.bin.mkdir()
        for name in LAPTOP:
            (self.bin / name).symlink_to(shutil.which(name))
        for name in STANDINS:
            self.stand_in(name)
        self.answers = {
            "VERSION": "24.0-made-up",
            "SLOT": "_a",
            "UNMOUNTABLE": "",
            "MOUNTED": str(self.root / "postinstall/product"),
            "FREE": "500000",
            "FAIL_COPY": "",
            "STUCK": "",
            "RECORD": "",
            "BREAK_SED": "",
            "SED_LINES": "0",
            "SED_STATUS": "1",
        }
        self.states = self.folder / "states"
        self.states.mkdir()
        (self.root / "tmp").mkdir(parents=True)
        for slot in "ab":
            self.make_build(self.partition("product", slot), self.partition("system", slot))

    def stand_in(self, name: str) -> None:
        (self.bin / name).unlink(missing_ok=True)
        (self.bin / name).symlink_to(ADDON / "tests/standin.sh")

    def partition(self, name: str, slot: str = "a") -> Path:
        return self.root / f"dev/block/mapper/{name}_{slot}"

    def make_build(self, product: Path, system: Path) -> None:
        write(product / "etc/fonts_customization.xml", FONT_FILE)
        write(product / "etc/permissions/privapp-permissions-product.xml", "<permissions/>\n")
        write(product / "fonts/GoogleSansFlex-Regular.ttf", "made-up font")
        write(product / "overlay/Other/Other.apk", "made-up overlay")
        write(product / "priv-app/Dialer/Dialer.apk", "made-up app")
        write(system / "system/addon.d/50-lineage.sh", "# made-up script\n")

    def on_phone(self, path: str, slot: str = "a") -> Path:
        """Find a path of the phone in a slot's partitions."""
        if path.startswith("/product/"):
            return self.partition("product", slot) / path.removeprefix("/product/")
        return self.partition("system", slot) / path[1:]

    def run_script(
        self, script: Path, *arguments: object, pass_fds: tuple[int, ...] = ()
    ) -> subprocess.CompletedProcess[str]:
        """Run a script as recovery would. A command that recovery lacks fails the test."""
        (self.folder / "calls").write_text("")
        done = subprocess.run(
            [self.bin / "sh", script, *map(str, arguments)],
            check=False,
            capture_output=True,
            text=True,
            pass_fds=pass_fds,
            env={
                "PATH": str(self.bin),
                "SEMAPHONE_ROOT": str(self.root),
                "STANDIN_CALLS": str(self.folder / "calls"),
                "STANDIN_STATES": str(self.states),
                "STANDIN_PATH": os.environ["PATH"],
                **{f"STANDIN_{name}": answer for name, answer in self.answers.items()},
            },
        )
        self.assertNotIn("not found", done.stderr)
        return done

    def record(self, folder: Path) -> None:
        """Keep a copy of a folder from before each cp, mv, and rm of the runs after this."""
        for name in ("cp", "mv", "rm"):
            self.stand_in(name)
        self.answers["RECORD"] = str(folder)

    def recorded(self) -> list[Path]:
        return sorted(self.states.iterdir(), key=lambda state: int(state.name))

    def assert_starts(self, product: Path) -> None:
        """Check that a phone could start from this product partition and be cleared."""
        good = payload()

        def holds(path: str, content: bytes) -> bool:
            file = product / path.removeprefix("/product/")
            return file.is_file() and file.read_bytes() == content

        if (product / APK.removeprefix("/product/")).exists():
            self.assertTrue(holds(ALLOWLIST, good[ALLOWLIST]), "an app without its allowlist")
        font = (product / FONT.removeprefix("/product/")).read_text()
        self.assertTrue(font.endswith("</fonts-modification>\n"))
        for path, content in good.items():
            if path.endswith(".ttf") and Path(path).name in font:
                self.assertTrue(holds(path, content), f"the font file names {path}")
        kept = product / KEPT.removeprefix("/product/")
        if kept.exists():
            self.assertEqual(kept.read_text(), FONT_FILE)
        elif "GoogleSans" not in font:
            self.fail("the build's font file is gone")

    def assert_flushed(self) -> None:
        """Check that each kind of change was flushed before the next kind began."""
        changes, last, flushed = 0, "", True
        for line in (self.folder / "calls").read_text().splitlines():
            command, *arguments = line.split("\t")
            if command == "sync":
                flushed = True
            if command not in ("cp", "mv", "rm") or arguments[0] == "-rf":
                continue
            path = next(argument for argument in arguments if argument.startswith("/"))
            if command != "rm" and not path.endswith(KEPT):
                kind = "copy" if command == "cp" else "rename"
            elif FONT in path:
                kind = "font file back"
            else:
                kind = "app" if "/priv-app/" in path else "list" if path.endswith(LIST) else "file"
            if kind == "rename" or (kind != last and (kind, last) != ("copy", "rename")):
                self.assertTrue(flushed, f"{last}, then {line}")
            changes, last, flushed = changes + 1, kind, False
        self.assertGreater(changes, len(payload()))

    def calls(self, name: str) -> list[list[str]]:
        """List the arguments of each call to a stand-in in the last run."""
        lines = (line.split("\t") for line in (self.folder / "calls").read_text().splitlines())
        return [arguments for command, *arguments in lines if command == name]

    def make_zip(self, files: dict[str, bytes], damaged: str = "", listed: str = "") -> Path:
        """Write an add-on zip. `listed` replaces the list, and `damaged` breaks a file."""
        path = self.folder / "addon.zip"
        with zipfile.ZipFile(path, "w") as package:
            package.writestr("META-INF/com/google/android/update-binary", "made up")
            package.writestr("META-INF/com/google/android/updater-script", "# made up\n")
            if files:
                lines = (f"{hashlib.sha256(files[name]).hexdigest()}  {name}\n" for name in files)
                package.writestr("semaphone.files", listed or "".join(lines))
            for name, content in files.items():
                package.writestr(zip_name(name), b"damaged" if name == damaged else content)
        return path

    def sideload(self, package: Path, script: Path = ADDON / "update-binary") -> tuple[int, str]:
        """Run update-binary and return its status and what recovery's screen shows."""
        read, write_end = os.pipe()
        with os.fdopen(read) as pipe:
            try:
                done = self.run_script(script, 3, write_end, package, pass_fds=(write_end,))
            finally:
                os.close(write_end)
            lines = pipe.read().splitlines()
        for line in lines:
            self.assertRegex(line, "^ui_print Semaphone: ")
        return done.returncode, "\n".join(lines)

    def install(self, files: dict[str, bytes] | None = None) -> None:
        status, screen = self.sideload(self.make_zip(files or payload()))
        self.assertEqual((status, screen), (0, "ui_print Semaphone: the add-on is installed."))

    def remove(self) -> None:
        status, screen = self.sideload(self.make_zip({}))
        self.assertEqual((status, screen), (0, "ui_print Semaphone: the add-on is removed."))

    def assert_labeled(self, before: dict[str, tuple]) -> None:
        """Check that each file and folder written since `before` was given the label."""
        labeled = set()
        for label, *paths in self.calls("chcon"):
            self.assertEqual(label, LABEL)
            for path in paths:
                match = re.fullmatch(r".*/tmp/semaphone\.\w+/(product|system)/(.*?)(\.new)?", path)
                labeled.add(f"dev/block/mapper/{match[1]}_a/{match[2]}")
        after = snapshot(self.root)
        written = {path for path in after if after[path] != before.get(path)}
        self.assertEqual(written, labeled)
