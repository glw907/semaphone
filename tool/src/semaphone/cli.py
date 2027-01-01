"""The command line. Each command's module adds its own commands to it.

A command's module has `add_commands(commands)`, which adds a parser for each of its commands and
sets that parser's `run` to a function that takes the parsed arguments and returns the exit code.
`args.config` is the setup file's path, and `args.phone` is a phone's id in it.
"""

import argparse
import sys
from collections.abc import Sequence
from pathlib import Path

from semaphone import (
    SemaphoneError,
    addon_phone,
    check,
    config,
    copy,
    install,
    probe,
    report,
    restore,
    update,
)

MODULES = (check, copy, restore, install, update, addon_phone, probe, report)


def main(argv: Sequence[str] | None = None) -> int:
    """Run one command. Exit 1 means it found something wrong, and 2 that it couldn't run."""
    parser = argparse.ArgumentParser(
        prog="semaphone", description="Set up and look after a Semaphone over the cable."
    )
    parser.add_argument(
        "--config",
        type=Path,
        default=config.SETUP_FILE,
        metavar="PATH",
        help="the setup file (default: %(default)s)",
    )
    commands = parser.add_subparsers(required=True, metavar="COMMAND")
    for module in MODULES:
        module.add_commands(commands)
    args = parser.parse_args(argv)
    try:
        return args.run(args)
    except SemaphoneError as error:
        print(f"semaphone: {error}", file=sys.stderr)
        return 2
