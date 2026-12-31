from pathlib import Path

import pytest

from semaphone import cli


@pytest.mark.parametrize("command", ["copy", "restore-texts", "install", "back", "update"])
def test_a_command_not_built_yet_says_so(command: str, capsys: pytest.CaptureFixture[str]):
    assert cli.main([command, "example"]) == 2
    assert capsys.readouterr().out == "not built yet\n"


def test_help_names_every_command(capsys: pytest.CaptureFixture[str]):
    with pytest.raises(SystemExit) as stopped:
        cli.main(["--help"])
    assert stopped.value.code == 0
    out = capsys.readouterr().out
    for command in ("check", "copy", "restore-texts", "install", "back", "update"):
        assert f"\n    {command} " in out


def test_an_error_is_one_line_and_exit_2(setup: Path, capsys: pytest.CaptureFixture[str]):
    assert cli.main(["--config", str(setup), "check", "someone"]) == 2
    out, err = capsys.readouterr()
    assert out == ""
    assert err == f"semaphone: the setup file {setup} names no phone 'someone'\n"
