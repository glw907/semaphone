from pathlib import Path

import pytest

from semaphone import cli


@pytest.mark.parametrize("command", ["install", "back"])
def test_it_is_not_built_yet(command: str, setup: Path, capsys: pytest.CaptureFixture[str]):
    assert cli.main(["--config", str(setup), command, "example"]) == 2
    assert capsys.readouterr().out == "not built yet\n"
