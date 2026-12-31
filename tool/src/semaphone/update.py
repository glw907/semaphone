"""Update a phone's apps."""

import argparse


def add_commands(commands: argparse._SubParsersAction) -> None:
    command = commands.add_parser("update", help="update the phone's apps")
    command.add_argument("phone", metavar="PHONE")
    command.set_defaults(run=run)


def run(args: argparse.Namespace) -> int:
    print("not built yet")
    return 2
