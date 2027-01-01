"""Install the app that files a problem as a public issue, and give it its GitHub token."""

import argparse
import re
import sys
from pathlib import Path

from semaphone import SemaphoneError, config, install
from semaphone.adb import Adb

REPORT = "io.github.glw907.semaphone.report"
TOKEN_ADDRESS = f"content://{REPORT}.token/token"

# GitHub can hold a fine-grained token to one repo's issues. The app takes no other kind.
FINE_GRAINED = re.compile(rb"github_pat_[A-Za-z0-9_]{1,244}")


class ReportError(SemaphoneError):
    """The report app or its token is refused, or the phone didn't take one of them."""


def read_token() -> bytes:
    """Read the token from standard input. An error never shows what was read."""
    if sys.stdin.isatty():
        raise ReportError("refused: pipe the token in, so the terminal never shows it")
    typed = sys.stdin.buffer.read().strip()
    if not FINE_GRAINED.fullmatch(typed):
        raise ReportError("refused: standard input holds no fine-grained GitHub token")
    return typed


def check_file(pinned: str | None, apk: Path) -> None:
    """Refuse a file that isn't the report app's release build."""
    if install.signers(apk) != {install.certificate(pinned or "")}:
        raise ReportError("refused: the file isn't signed by the key pinned in the setup file")
    # A debug build has another package name, so this refuses it too.
    if install.build_tool("aapt2", "dump", "packagename", str(apk)).strip() != REPORT:
        raise ReportError("refused: the file isn't the report app's release build")


def add_commands(commands: argparse._SubParsersAction) -> None:
    command = commands.add_parser(
        "report", help="install the report app and give it the GitHub token on standard input"
    )
    command.add_argument("phone", metavar="PHONE")
    command.add_argument(
        "--apk",
        metavar="FILE",
        type=Path,
        required=True,
        help="the report app's signed release build",
    )
    command.set_defaults(run=report)


def report(args: argparse.Namespace) -> int:
    phone = config.load(args.config, args.phone)
    apk = args.apk.absolute()
    # Everything that can be refused comes before the first command to the phone.
    given = read_token()
    check_file(phone.release_cert_sha256, apk)
    record = install.read_record(phone)

    adb = Adb(phone.serial)
    adb.run("install", "-r", str(apk), timeout=None)
    version = install.installed_versions(adb).get(REPORT)
    if version is None:
        raise ReportError("the phone doesn't say which version of the report app it has")
    install.write_record(phone, record | {REPORT: version})
    adb.shell("content", "write", "--uri", TOKEN_ADDRESS, stdin=given)
    print(f"ok: the report app version {version} is installed and has its token")
    return 0
