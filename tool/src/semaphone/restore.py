"""Put the old texts and calls back on a phone."""

import argparse


def add_commands(commands: argparse._SubParsersAction) -> None:
    command = commands.add_parser(
        "restore-texts", help="put the old texts and calls back on the phone"
    )
    command.add_argument("phone", metavar="PHONE")
    command.set_defaults(run=run)


def run(args: argparse.Namespace) -> int:
    print("not built yet")
    return 2
