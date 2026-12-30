#!/usr/bin/env python3
"""Set up and check a trial phone over the cable. It never erases or flashes anything.

phone.py ready SERIAL   Can this phone's bootloader be unlocked? Changes nothing.
phone.py setup SERIAL   After LineageOS and the add-on are installed.
phone.py layout SERIAL  Send layout.txt to the home screen.
phone.py check SERIAL   Compare the phone with the add-on and the setup. Changes nothing.

Add a zip name from addon/out after the serial when the phone has a different one from semaphone-trial.zip.
"""

import re
import shlex
import subprocess
import sys
import zipfile
from pathlib import Path

HERE = Path(__file__).resolve().parent
ADB = Path.home() / "Android/platform-tools/adb"
ADDONS = HERE / "addon/out"
HOME, SETTINGS = "com.semaphone.trial.home", "com.semaphone.trial.settings"
LISTENER = f"{HOME}/com.semaphone.home.MissedListener"
ROLE = "android.app.role.HOME"


class Phone:
    """One phone, always named by its serial number."""

    def __init__(self, serial: str, addon: str) -> None:
        self.serial = serial
        self.addon = ADDONS / addon

    def shell(self, *words: str) -> str:
        """Run one command on the phone and return what it prints."""
        line = shlex.join(words)
        done = subprocess.run([ADB, "-s", self.serial, "shell", line], check=False, capture_output=True, text=True,
                              timeout=60, stdin=subprocess.DEVNULL)
        if done.returncode:
            sys.exit(f"failed on the phone: {line}\n{done.stdout}{done.stderr}")
        return done.stdout.replace("\r", "").strip()

    def prop(self, name: str) -> str:
        return self.shell("getprop", name)


def report(label: str, passed: bool, found: str = "") -> bool:
    print(("PASS  " if passed else "FAIL  ") + label + ("" if passed else f": {found or 'nothing'}"))
    return passed


def ready(phone: Phone) -> bool:
    print(f"{phone.prop('ro.product.model')}, {phone.prop('ro.product.device')}, "
          f"Android {phone.prop('ro.build.version.release')}, {phone.prop('ro.build.id')}")
    device, allowed = phone.prop("ro.product.device"), phone.prop("sys.oem_unlock_allowed")
    results = [
        report("this is a Pixel 8", device == "shiba", device),
        report("the bootloader is allowed to unlock (OEM unlocking is on)", allowed == "1",
               f"{allowed}. Turn on OEM unlocking in Developer options. If the switch is gray a day after "
               "joining Wi-Fi, send the phone back"),
    ]
    return all(results)


def is_ours(phone: Phone) -> bool:
    """Check that this is the right system before anything is changed."""
    version, paths = phone.prop("ro.lineage.version"), phone.shell("pm", "list", "packages", "-s", "com.semaphone")
    results = [
        report("LineageOS 24 on a Pixel 8", version.startswith("24.") and version.endswith("shiba"), version),
        report("both trial apps are system apps", f"package:{HOME}" in paths and f"package:{SETTINGS}" in paths, paths),
    ]
    return all(results)


def layout(phone: Phone) -> bool:
    phone.shell("settings", "put", "secure", "semaphone_layout", (HERE / "layout.txt").read_text().strip())
    return report("layout sent", True)


def setup(phone: Phone) -> bool:
    if not is_ours(phone):
        return False
    phone.shell("cmd", "role", "add-role-holder", "--user", "0", ROLE, HOME)
    phone.shell("cmd", "notification", "allow_listener", LISTENER)
    phone.shell("appops", "set", SETTINGS, "WRITE_SETTINGS", "allow")
    layout(phone)
    return check(phone)


def check(phone: Phone) -> bool:
    results = [is_ours(phone)]
    with zipfile.ZipFile(phone.addon) as z:
        wanted = dict(reversed(line.split("  ")) for line in
                      z.read("product/etc/semaphone/SHA256SUMS").decode().splitlines())
        allowlist = z.read("product/etc/permissions/privapp-permissions-semaphone.xml").decode()
    # A missing file makes sha256sum fail, and the report has to name it, so the phone's shell hides the failure.
    names = " ".join(map(shlex.quote, wanted))
    found = dict(reversed(line.split(maxsplit=1)) for line in
                 phone.shell("sh", "-c", f"sha256sum {names} 2>/dev/null; true").splitlines())
    wrong = [n for n, digest in wanted.items() if found.get(n) != digest]
    results.append(report("every add-on file is on the phone and unchanged", not wrong, ", ".join(wrong)))

    fonts = phone.shell("cat", "/product/etc/fonts_customization.xml")
    results.append(report("the font list holds our typefaces", "ShipporiMincho" in fonts and "GoogleSansFlex-Regular.ttf" not in fonts,
                          "LineageOS's fonts"))

    package = phone.shell("dumpsys", "package", SETTINGS)
    refused = [p for p in re.findall(r'<permission name="([^"]+)"', allowlist)
               if not re.search(re.escape(p) + r": granted=true", package)]
    results.append(report("the settings app holds its system permissions", not refused, ", ".join(refused)))

    for label, wanted_text, words in (
        ("our home screen is the phone's home", HOME, ("cmd", "role", "get-role-holders", "--user", "0", ROLE)),
        ("the settings gear opens our settings", SETTINGS,
         ("cmd", "package", "resolve-activity", "--brief", "-a", "android.settings.SETTINGS")),
        ("the home screen can see missed calls and texts", LISTENER,
         ("settings", "get", "secure", "enabled_notification_listeners")),
        ("the layout matches layout.txt", (HERE / "layout.txt").read_text().strip(),
         ("settings", "get", "secure", "semaphone_layout")),
    ):
        said = phone.shell(*words)
        results.append(report(label, wanted_text in said, said))
    return all(results)


def main() -> None:
    commands = {"ready": ready, "setup": setup, "layout": layout, "check": check}
    if len(sys.argv) not in (3, 4) or sys.argv[1] not in commands:
        sys.exit(__doc__)
    sys.exit(not commands[sys.argv[1]](Phone(*sys.argv[2:3], *(sys.argv[3:] or ["semaphone-trial.zip"]))))


if __name__ == "__main__":
    main()
