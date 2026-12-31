"""What every command's tests share: a made-up setup file, and a phone that isn't there."""

import json
import shutil
from collections.abc import Callable
from pathlib import Path

import pytest

from semaphone import cli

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
