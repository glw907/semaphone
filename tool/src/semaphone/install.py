"""Install Slauncher on a phone, and go back from it."""

import argparse


def add_commands(commands: argparse._SubParsersAction) -> None:
    command = commands.add_parser("install", help="install Slauncher and send it its layout")
    command.add_argument("phone", metavar="PHONE")
    command.set_defaults(run=run)
    command = commands.add_parser("back", help="make mLauncher the home app again")
    command.add_argument("phone", metavar="PHONE")
    command.set_defaults(run=run)


def run(args: argparse.Namespace) -> int:
    print("not built yet")
    return 2
