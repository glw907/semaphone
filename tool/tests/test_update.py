from pathlib import Path

import pytest

from semaphone import cli


def test_it_is_not_built_yet(setup: Path, capsys: pytest.CaptureFixture[str]):
    assert cli.main(["--config", str(setup), "update", "example"]) == 2
    assert capsys.readouterr().out == "not built yet\n"
