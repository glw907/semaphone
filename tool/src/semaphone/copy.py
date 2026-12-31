"""Copy what is on a phone to the laptop."""

import argparse


def add_commands(commands: argparse._SubParsersAction) -> None:
    command = commands.add_parser("copy", help="copy what is on the phone to the laptop")
    command.add_argument("phone", metavar="PHONE")
    command.set_defaults(run=run)


def run(args: argparse.Namespace) -> int:
    print("not built yet")
    return 2
