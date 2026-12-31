"""Update a phone's apps from GitHub, and one app that only Google's store has.

Nothing GitHub, Google's store, or the phone sends is trusted. A file goes on the phone only when its
certificate is the pinned one or the installed copy's.
"""

import argparse
import json
import os
import re
import shutil
import subprocess
import tempfile
import urllib.error
import urllib.parse
import urllib.request
from fnmatch import fnmatchcase
from http.client import HTTPException
from pathlib import Path
from typing import IO

from semaphone import SemaphoneError, config, install
from semaphone.adb import Adb, one_line
from semaphone.config import App, Phone

AUTHENTICATOR = "com.beemdevelopment.aegis"

# Holds the Google account's address and token, so nothing here reads it or shows what apkeep says.
APKEEP_SETTINGS = "apkeep.ini"
APKEEP_SECONDS = 1800


class UpdateError(SemaphoneError):
    """An app's update is refused, or one of its steps failed."""


def add_commands(commands: argparse._SubParsersAction) -> None:
    command = commands.add_parser(
        "update", help="update the phone's GitHub apps, then one store app if you name it"
    )
    command.add_argument("phone", metavar="PHONE")
    command.add_argument(
        "app", metavar="APP", nargs="?", help="an app from Google's store, by its setup-file name"
    )
    command.set_defaults(run=run)


def run(args: argparse.Namespace) -> int:
    phone = config.load(args.config, args.phone)
    # Everything that can be refused comes before the first install.
    apps = _chosen(phone, args.app)
    record = install.read_record(phone)
    adb = Adb(phone.serial)
    installed = install.installed_versions(adb)
    apps = [app for app in apps if _belongs(phone, app, installed)]

    for app in apps:
        try:
            with tempfile.TemporaryDirectory() as folder:
                version = _update(phone, app, adb, installed.get(app.package), Path(folder))
        except SemaphoneError as error:
            raise UpdateError(f"stopped at {app.name}: {error}") from None
        # Written after each app, so a failure later in the run can't lose it.
        record[app.package] = version
        install.write_record(phone, record)
    print(f"ok: the update is finished. Apps checked: {len(apps)}")
    return 0


def _chosen(phone: Phone, named: str | None) -> list[App]:
    """List the GitHub apps, then the store app the command named."""
    apps = [phone.app(name) for name in dict.fromkeys(phone.apps)]
    chosen = [app for app in apps if app.source == "github"]
    if named is not None:
        store = [app for app in apps if app.name == named and app.source == "google"]
        if not store:
            raise UpdateError(f"refused: {named!r} isn't one of this phone's store apps")
        settings = phone.store / APKEEP_SETTINGS
        if not settings.is_file():
            raise UpdateError(f"refused: the private store has no {APKEEP_SETTINGS}")
        if settings.stat().st_mode & 0o077:
            raise UpdateError(f"refused: {APKEEP_SETTINGS} holds a token, so set its mode to 600")
        chosen += store

    for app in chosen:
        install.package_name(phone, app.name)
        if app.cert_sha256 is not None:
            install.certificate(app.cert_sha256)
        if app.source == "github" and not (
            re.fullmatch(r"[\w-]+/[\w.-]+", app.repo or "", re.ASCII) and app.file
        ):
            raise UpdateError(f"refused: {app.name!r} needs a 'repo', as OWNER/NAME, and a 'file'")
    return chosen


def _belongs(phone: Phone, app: App, installed: dict[str, int]) -> bool:
    """Say whether to go on with an app, and refuse one that is missing and has no pin."""
    if app.package in installed:
        return True
    if app.package == AUTHENTICATOR and phone.password_manager not in (None, "none"):
        print(f"skipped: {app.name}, because this phone has a password manager")
        return False
    if app.cert_sha256 is None:
        raise UpdateError(
            f"refused: {app.name} isn't on the phone, and the setup file pins no certificate for it"
        )
    return True


def _update(phone: Phone, app: App, adb: Adb, current: int | None, folder: Path) -> int:
    """Bring one app up to date and return the version the phone then has."""
    github = app.source == "github"
    files = _from_github(app, folder) if github else _from_google(phone, app, folder)
    _check_signers(app, adb, files, folder)
    version = _version(app, files)
    if current is not None and version <= current:
        print(f"ok: {app.name} stays at version {current}. The newest file is {version}")
        return current

    # Neither command gets `-d`, so Android refuses an older version too.
    command = "install" if len(files) == 1 else "install-multiple"
    adb.run(command, "-r", *map(str, files), timeout=None)
    if install.installed_versions(adb).get(app.package) != version:
        raise UpdateError(f"the phone doesn't say it has version {version}")
    was = "it wasn't installed" if current is None else f"it was {current}"
    print(f"ok: {app.name} is now version {version}, and {was}")
    return version


def _version(app: App, files: list[Path]) -> int:
    """Read the files' one version code, and refuse files of another app or of two versions."""
    versions = set()
    for file in files:
        printed = install.build_tool("aapt2", "dump", "badging", str(file))
        found = re.match(r"package: name='([^']*)' versionCode='(\d{1,19})'", printed, re.ASCII)
        if not found or found[1] != app.package:
            raise UpdateError(f"refused: the file isn't {app.package}")
        versions.add(int(found[2]))
    if len(versions) != 1:
        raise UpdateError("refused: the files aren't all one version")
    return versions.pop()


def _check_signers(app: App, adb: Adb, files: list[Path], folder: Path) -> None:
    if app.cert_sha256 is not None:
        wanted, whose = {install.certificate(app.cert_sha256)}, "pinned in the setup file"
    else:
        wanted, whose = _installed_signers(app, adb, folder), "that signed the installed copy"
    for file in files:
        if install.signers(file) != wanted:
            raise UpdateError(f"refused: the file isn't signed by the key {whose}")


def _installed_signers(app: App, adb: Adb, folder: Path) -> set[str]:
    # The first path is the app's main file (PackageManagerShellCommand.java:742-744).
    path = adb.shell("pm", "path", app.package).partition("\n")[0].removeprefix("package:")
    if not re.fullmatch(r"/\S+\.apk", path):
        raise UpdateError("the phone doesn't say where the installed copy is")
    copy = folder / "installed-copy"
    adb.run("pull", path, str(copy), timeout=None)
    found = install.signers(copy)
    if not found:
        raise UpdateError("the installed copy's certificate can't be read")
    return found


class HttpsOnly(urllib.request.HTTPRedirectHandler):
    """Refuse a redirect to an address that anyone on the network could answer for."""

    def redirect_request(self, req, fp, code, msg, headers, newurl):
        if not newurl.lower().startswith("https://"):
            raise urllib.error.URLError("it redirects to an address that isn't https")
        return super().redirect_request(req, fp, code, msg, headers, newurl)


def open_url(url: str) -> IO[bytes]:
    """Open a page on GitHub. Everything here that uses the network goes through this function."""
    return urllib.request.build_opener(HttpsOnly).open(url, timeout=60)


def _from_github(app: App, folder: Path) -> list[Path]:
    file = folder / f"{app.package}.apk"
    try:
        with open_url(f"https://api.github.com/repos/{app.repo}/releases?per_page=100") as page:
            url = _newest_file(app, json.load(page))
        with open_url(url) as sent, file.open("wb") as saved:
            shutil.copyfileobj(sent, saved)
    except (OSError, HTTPException) as error:
        raise UpdateError(f"GitHub didn't send the file: {one_line(str(error))}") from None
    except (AttributeError, KeyError, TypeError, ValueError):
        raise UpdateError("GitHub's list of releases can't be read") from None
    return [file]


def _newest_file(app: App, releases: list[dict]) -> str:
    """Return the address of the newest release's one matching file.

    A repo can publish two apps, so a release with no matching file is passed over.
    """
    matching = []
    for release in releases:
        if release["draft"] or release["prerelease"]:
            continue
        urls = [
            asset["browser_download_url"]
            for asset in release["assets"]
            if fnmatchcase(asset["name"], app.file)
        ]
        if urls:
            matching.append((release["published_at"], urls))
    if not matching:
        raise UpdateError(f"no release of {app.repo} has a file named like {app.file!r}")
    _, urls = max(matching)
    if len(urls) > 1:
        raise UpdateError(f"refused: {len(urls)} files in the newest release match {app.file!r}")
    folder = f"https://github.com/{app.repo}/releases/download/".lower()
    climbs = ".." in urllib.parse.unquote(urls[0]).split("/")
    if climbs or not urls[0].lower().startswith(folder):
        raise UpdateError("refused: the file's address isn't in the app's own repo")
    return urls[0]


def _from_google(phone: Phone, app: App, folder: Path) -> list[Path]:
    """Download an app with apkeep, which saves a split app as several files in a folder."""
    program = os.environ.get("SEMAPHONE_APKEEP") or "apkeep"
    settings = str(phone.store / APKEEP_SETTINGS)
    options = ["-d", "google-play", "-o", "split_apk=true", "-i", settings]
    try:
        done = subprocess.run(
            [program, "-a", app.package, *options, str(folder)],
            check=False,
            capture_output=True,
            # With no account in its settings, apkeep asks for one here.
            stdin=subprocess.DEVNULL,
            timeout=APKEEP_SECONDS,
        )
    except OSError as error:
        raise UpdateError(f"can't run {program}: {error.strerror}") from None
    except subprocess.TimeoutExpired:
        raise UpdateError(f"apkeep didn't finish in {APKEEP_SECONDS // 60} minutes") from None
    # It exits 0 after a failed download and can leave some of the files
    # (EFForg/apkeep 1.1.0, src/download_sources/google_play.rs).
    files = sorted(folder.rglob("*.apk"))
    said = f"{app.package} downloaded successfully!".encode()
    if done.returncode or said not in done.stdout or not files:
        raise UpdateError(
            "apkeep didn't download the app. What it said isn't shown, because it may hold the "
            "account's token"
        )
    return files
