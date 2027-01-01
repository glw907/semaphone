"""The only place that runs `adb`."""

import os
import shlex
import subprocess
from pathlib import Path

from semaphone import SemaphoneError


class AdbError(SemaphoneError):
    """`adb` is refused here, couldn't run, or reported a failure."""


def one_line(text: str) -> str:
    """Make what a program printed safe to show, with no terminal codes."""
    return " ".join("".join(char if char.isprintable() else " " for char in text).split())


class Adb:
    """One phone on the cable, named by its serial in every call."""

    def __init__(self, serial: str) -> None:
        """Pick the program: `SEMAPHONE_ADB` when it is set, which tests point at a stand-in."""
        self._serial = serial
        self._program = os.environ.get("SEMAPHONE_ADB") or "adb"
        if os.environ.get("CLAUDE_TASK_SESSION") == "1" and Path(self._program).name == "adb":
            raise AdbError(
                "refused: a task session never runs adb. Set SEMAPHONE_ADB to a stand-in"
            )

    def run(self, *args: str, timeout: float | None = 60, stdin: bytes | None = None) -> str:
        """Run one `adb` command and return what it printed, unchanged.

        Bytes that aren't UTF-8 come back as surrogate escapes. An error names only the command's
        first words, because the rest may hold someone's text.

        Args:
            args: The command, without the program or the serial.
            timeout: Seconds to wait, or None for a transfer whose length nobody can guess.
            stdin: What the command reads, for a secret that no argument may hold. Without it, the
                command reads nothing.
        """
        said = f"adb {args[0]}"
        if args[0] == "shell":
            said += f" {args[1].split(maxsplit=1)[0]}"
        fed = {"stdin": subprocess.DEVNULL} if stdin is None else {"input": stdin}
        try:
            done = subprocess.run(
                [self._program, "-s", self._serial, *args],
                check=False,
                capture_output=True,
                timeout=timeout,
                **fed,
            )
        except OSError as error:
            raise AdbError(f"can't run {self._program}: {error.strerror}") from None
        except subprocess.TimeoutExpired:
            raise AdbError(f"{said} didn't finish in {timeout} seconds") from None
        if done.returncode:
            raise AdbError(f"{said} failed with exit {done.returncode}: {self._reason(said, done)}")
        # Android's `content` command exits 0 even when it failed (Content.java:528-532). What
        # follows this line may hold a row, so the error leaves it out.
        if b"Error while accessing provider" in done.stderr:
            raise AdbError(f"{said} failed: the phone couldn't read or change that data")
        # Decoded here because subprocess's text mode would turn a text's \r\n into \n.
        return done.stdout.decode(errors="surrogateescape")

    def _reason(self, said: str, done: subprocess.CompletedProcess[bytes]) -> str:
        """Make an error safe to show: no serial, no terminal codes, and nothing from a database."""
        if said == "adb shell content":
            return "its reason isn't shown, because it may hold a row"
        reason = done.stderr.decode(errors="replace").replace(self._serial, "SERIAL")
        return one_line(reason) or "it gave no reason"

    def shell(self, *words: str, timeout: float | None = 60, stdin: bytes | None = None) -> str:
        """Run one command on the phone, each word quoted for the phone's shell."""
        return self.run("shell", shlex.join(words), timeout=timeout, stdin=stdin)
