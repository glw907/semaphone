#!/usr/bin/env python3
"""A stand-in for `adb` that answers from a fixture folder and logs each call.

`FAKE_ADB_REPLIES` names the folder, and `FAKE_ADB_LOG` the log, which gets one JSON list of
arguments a line. The folder's `replies.toml` holds `[[reply]]` tables. A call gets the first reply
whose `command` equals its arguments after `-s SERIAL`, joined with spaces. For `adb shell` those
are "shell" and then the one line the phone's shell reads. The other keys may be left out:

    command      the whole command, or
    pattern      a regular expression for the whole command, where `.` also matches a line break
    times        how many calls this reply answers before the next match takes over (no limit)
    stdout       what to print, or
    stdout_file  a file in the folder whose bytes to print
    stderr       what to print as an error
    exit         the exit code (0)
    puts         a file or folder in the folder to copy to the command's last argument, as
                 `adb pull` does

With `FAKE_ADB_STDIN` set, each call adds what it read from standard input to the file it names.

A call with no reply, or with no serial, exits 99, so a test can't pass on a command it forgot.
"""

import json
import os
import re
import shutil
import sys
import tomllib
from pathlib import Path


def matches(reply: dict, command: str) -> bool:
    if "pattern" in reply:
        return re.fullmatch(reply["pattern"], command, re.DOTALL) is not None
    return reply["command"] == command


def pick(replies: list[dict], commands: list[str]) -> dict | None:
    """Replay the log's commands, so that `times` counts calls made by earlier processes."""
    used = [0] * len(replies)
    chosen = None
    for command in commands:
        chosen = None
        for index, reply in enumerate(replies):
            if used[index] < reply.get("times", sys.maxsize) and matches(reply, command):
                used[index] += 1
                chosen = reply
                break
    return chosen


def main() -> int:
    folder = Path(os.environ["FAKE_ADB_REPLIES"])
    log = Path(os.environ["FAKE_ADB_LOG"])
    with log.open("a") as file:
        file.write(json.dumps(sys.argv[1:]) + "\n")
    if "FAKE_ADB_STDIN" in os.environ:
        with Path(os.environ["FAKE_ADB_STDIN"]).open("ab") as file:
            file.write(sys.stdin.buffer.read())

    calls = [json.loads(line) for line in log.read_text().splitlines()]
    replies = tomllib.loads((folder / "replies.toml").read_text(encoding="utf-8"))["reply"]
    reply = pick(replies, [" ".join(call[2:]) for call in calls])
    if sys.argv[1:2] != ["-s"] or reply is None:
        print(f"fake_adb: no reply for {sys.argv[1:]}", file=sys.stderr)
        return 99

    if "puts" in reply:
        source, target = folder / reply["puts"], Path(sys.argv[-1])
        if target.is_dir():
            target /= source.name
        if source.is_dir():
            shutil.copytree(source, target)
        else:
            shutil.copy2(source, target)
    if "stdout_file" in reply:
        sys.stdout.buffer.write((folder / reply["stdout_file"]).read_bytes())
    else:
        sys.stdout.buffer.write(reply.get("stdout", "").encode())
    sys.stderr.write(reply.get("stderr", ""))
    return reply.get("exit", 0)


if __name__ == "__main__":
    sys.exit(main())
