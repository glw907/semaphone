import io
import shlex
import shutil
from pathlib import Path
from typing import NamedTuple

import pytest
from conftest import FIXTURES, Phones, Program, StandIn, write_replies

from semaphone.report import REPORT

CERT = "ab" * 32
MADE_UP = "github_pat_made_up"
WRITE = f"shell content write --uri content://{REPORT}.token/token"
VERSIONS = "shell cmd package list packages --show-versioncode"


class Sent(NamedTuple):
    """One run's phone, the file to install, and what the phone read from standard input."""

    phone: StandIn
    apk: Path
    stdin: Path

    def run(self) -> int:
        return self.phone.run("report", "example", "--apk", str(self.apk))


@pytest.fixture
def setup(tmp_path: Path) -> Path:
    return Path(shutil.copy(FIXTURES / "install/setup.toml", tmp_path))


@pytest.fixture
def sent(
    stand_in: Phones, program: Program, tmp_path: Path, monkeypatch: pytest.MonkeyPatch
) -> Sent:
    apk = tmp_path / "report.apk"
    apk.touch()
    signed(program, CERT)
    program("aapt2", f"echo {REPORT}\n")
    give(monkeypatch, f"{MADE_UP}\n".encode())
    monkeypatch.setenv("FAKE_ADB_STDIN", str(tmp_path / "stdin"))
    answer(tmp_path / "phone", {"command": WRITE})
    return Sent(stand_in(str(tmp_path / "phone")), apk, tmp_path / "stdin")


def signed(program: Program, cert: str) -> None:
    program("apksigner", f"echo {shlex.quote(f'V2 Signer: certificate SHA-256 digest: {cert}')}\n")


def give(monkeypatch: pytest.MonkeyPatch, typed: bytes) -> None:
    monkeypatch.setattr("sys.stdin", io.TextIOWrapper(io.BytesIO(typed)))


def answer(folder: Path, write: dict) -> None:
    """Set up a phone that takes the app and answers the token's command with `write`."""
    write_replies(
        folder,
        [
            {"pattern": "install -r .*/report.apk"},
            {"command": VERSIONS, "stdout": f"package:{REPORT} versionCode:4\n"},
            write,
        ],
    )


def test_it_installs_the_app_then_passes_the_token(sent: Sent, capsys: pytest.CaptureFixture[str]):
    assert sent.run() == 0
    assert sent.phone.calls() == [
        ["-s", "EXAMPLE0001", "install", "-r", str(sent.apk)],
        ["-s", "EXAMPLE0001", "shell", VERSIONS.removeprefix("shell ")],
        ["-s", "EXAMPLE0001", "shell", WRITE.removeprefix("shell ")],
    ]
    record = sent.phone.setup.parent / "records/example.toml"
    assert record.read_text() == f'"{REPORT}" = 4\n'
    out, err = capsys.readouterr()
    assert out == "ok: the report app version 4 is installed and has its token\n"
    assert err == ""


def test_the_token_is_only_ever_on_standard_input(sent: Sent, capsys: pytest.CaptureFixture[str]):
    assert sent.run() == 0
    assert sent.stdin.read_text() == MADE_UP
    assert MADE_UP not in sent.phone.log.read_text()
    assert MADE_UP not in "".join(capsys.readouterr())


@pytest.mark.parametrize(
    "failure",
    [
        {"stderr": f"Error while accessing provider:x\n{MADE_UP}\n"},
        {"stderr": f"{MADE_UP}\n", "exit": 1},
    ],
)
def test_a_phone_that_refuses_the_token_is_an_error_without_it(
    sent: Sent, tmp_path: Path, capsys: pytest.CaptureFixture[str], failure: dict
):
    answer(tmp_path / "phone", {"command": WRITE, **failure})
    assert sent.run() == 2
    out, err = capsys.readouterr()
    assert err.startswith("semaphone: adb shell content failed")
    assert MADE_UP not in out + err


@pytest.mark.parametrize(
    "typed",
    [b"", b"\n", b"ghp_made_up", b"github_pat_a b", b"github_pat_a\ngithub_pat_b", b"\xff"],
)
def test_anything_but_one_fine_grained_token_is_refused_before_any_adb_call(
    sent: Sent, monkeypatch: pytest.MonkeyPatch, capsys: pytest.CaptureFixture[str], typed: bytes
):
    give(monkeypatch, typed)
    assert sent.run() == 2
    assert capsys.readouterr().err == (
        "semaphone: refused: standard input holds no fine-grained GitHub token\n"
    )
    assert sent.phone.calls() == []


def test_a_token_typed_at_a_terminal_is_refused(
    sent: Sent, monkeypatch: pytest.MonkeyPatch, capsys: pytest.CaptureFixture[str]
):
    monkeypatch.setattr("sys.stdin.isatty", lambda: True)
    assert sent.run() == 2
    assert "pipe the token in" in capsys.readouterr().err
    assert sent.phone.calls() == []


def test_a_file_signed_by_another_key_is_refused_before_any_adb_call(
    sent: Sent, program: Program, capsys: pytest.CaptureFixture[str]
):
    signed(program, "cd" * 32)
    assert sent.run() == 2
    assert "isn't signed by the key pinned" in capsys.readouterr().err
    assert sent.phone.calls() == []


@pytest.mark.parametrize(
    ("package", "reason"),
    [(f"{REPORT}.debug", "is a debug build"), ("com.example.other", "isn't the report app")],
)
def test_another_app_is_refused_before_any_adb_call(
    sent: Sent, program: Program, capsys: pytest.CaptureFixture[str], package: str, reason: str
):
    program("aapt2", f"echo {package}\n")
    assert sent.run() == 2
    assert reason in capsys.readouterr().err
    assert sent.phone.calls() == []
