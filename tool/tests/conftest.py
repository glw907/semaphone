"""What every command's tests share: a made-up setup file, and a phone that isn't there."""

import json
import shlex
import shutil
from collections.abc import Callable
from pathlib import Path
from typing import Any

import pytest

from semaphone import addon_phone, check, cli
from semaphone.adb import Adb

TESTS = Path(__file__).parent
FIXTURES = TESTS / "fixtures"


class StandIn:
    """The stand-in phone, and the tool as run against it."""

    def __init__(self, setup: Path, log: Path) -> None:
        self.setup = setup
        self.log = log

    def calls(self) -> list[list[str]]:
        """Every call `adb` got, as its arguments, in order."""
        if not self.log.exists():
            return []
        return [json.loads(line) for line in self.log.read_text().splitlines()]

    def run(self, *args: str) -> int:
        """Run the tool with the made-up setup file and return its exit code."""
        return cli.main(["--config", str(self.setup), *args])


type Phones = Callable[[str], StandIn]


@pytest.fixture
def setup(tmp_path: Path) -> Path:
    """Copy the setup file out of the repo, because the private store is the folder it sits in."""
    return Path(shutil.copy(FIXTURES / "setup.toml", tmp_path))


@pytest.fixture
def stand_in(setup: Path, tmp_path: Path, monkeypatch: pytest.MonkeyPatch) -> Phones:
    """Set up the stand-in to answer from the named folder of `fixtures/`."""

    def answer_from(folder: str) -> StandIn:
        log = tmp_path / "adb.log"
        monkeypatch.setenv("SEMAPHONE_ADB", str(TESTS / "fake_adb.py"))
        monkeypatch.setenv("FAKE_ADB_REPLIES", str(FIXTURES / folder))
        monkeypatch.setenv("FAKE_ADB_LOG", str(log))
        return StandIn(setup, log)

    return answer_from


def write_replies(folder: Path, rows: list[dict[str, Any]]) -> None:
    """Write the answers a stand-in phone gives, for a test that makes its own."""
    folder.mkdir(exist_ok=True)
    (folder / "replies.toml").write_text(
        "\n".join(
            "[[reply]]\n" + "".join(f"{key} = {json.dumps(value)}\n" for key, value in row.items())
            for row in rows
        )
    )


type Program = Callable[[str, str], None]


@pytest.fixture
def program(tmp_path: Path, monkeypatch: pytest.MonkeyPatch) -> Program:
    """Write a shell script that stands in for one of the programs the tool runs."""

    def write(name: str, body: str) -> None:
        path = tmp_path / name
        path.write_text(f"#!/bin/sh\n{body}")
        path.chmod(0o755)
        monkeypatch.setenv(f"SEMAPHONE_{name.upper()}", str(path))

    return write


def edit(setup: Path, old: str, new: str) -> None:
    """Change the made-up setup file, and fail if it doesn't hold the old text."""
    text = setup.read_text()
    assert old in text
    setup.write_text(text.replace(old, new))


def commands(phone: StandIn) -> list[str]:
    """What the phone was told, after checking that each call named it."""
    assert all(call[:2] == ["-s", "EXAMPLE0001"] for call in phone.calls())
    return [" ".join(call[2:]) for call in phone.calls()]


def signed(program: Program, cert: str) -> None:
    program("apksigner", f"echo {shlex.quote(f'V2 Signer: certificate SHA-256 digest: {cert}')}\n")


def only(
    monkeypatch: pytest.MonkeyPatch,
    checks: dict[str, addon_phone.Check],
    notes: dict[str, Callable[[Adb], bool]] | None = None,
):
    """Run only these, so that a new check or note needs no replies in its tests."""
    monkeypatch.setattr(check, "CHECKS", checks)
    monkeypatch.setattr(check, "NOTES", notes or {})
