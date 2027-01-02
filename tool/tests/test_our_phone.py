"""Our Phone app in the three commands that handle the phone role."""

import re
import shutil
from pathlib import Path
from typing import Any

import pytest
from conftest import (
    FIXTURES,
    Phones,
    Program,
    StandIn,
    commands,
    edit,
    only,
    signed,
    write_replies,
)

from semaphone import check, config, install

CERT = "ab" * 32
OURS = "io.github.glw907.semaphone.dialer"
LINEAGES = "com.android.dialer"
SLAUNCHER = install.SLAUNCHER
ROLE = "android.app.role.DIALER"
GIVE = f"cmd role add-role-holder --user 0 {ROLE} {OURS}"
TAKE_BACK = f"cmd role remove-role-holder --user 0 {ROLE} {OURS}"
HOLDERS = f"cmd role get-role-holders --user 0 {ROLE}"
PRESENT = f"pm list packages --user 0 {LINEAGES}"
TURNED_ON = f"pm list packages --user 0 -e {LINEAGES}"
SERVICE = (
    "cmd package query-services --user 0 --components "
    f"-a android.telecom.InCallService -p {LINEAGES}"
)
LINE = "settings get secure semaphone_call_line"
READS = [PRESENT, TURNED_ON, SERVICE]

OUR_LAYOUT = f"""\
home {OURS} Phone
home com.example.camera Aunt's $(camera)
name com.example.clock Alarms
hide com.example.settings
hide {LINEAGES}"""
LINEAGES_LAYOUT = f"""\
home {LINEAGES} Phone
home com.example.camera Aunt's $(camera)
name com.example.clock Alarms
hide com.example.settings"""


def listing(package: str, missing: str) -> str:
    return (
        f"Packages:\n  Package [{package}] (1a2b3c4):\n"
        f"    requested permissions:\n      android.permission.CALL_PHONE\n      {missing}\n"
        "    User 0: installed=true\n      runtime permissions:\n"
        "        android.permission.CALL_PHONE: granted=true\n"
        f"        {missing}: granted=false\n"
    )


ANSWERS: dict[str, str] = {
    # The list holds every package whose name contains this one.
    PRESENT: f"package:{LINEAGES}.extra\npackage:{LINEAGES}\n",
    TURNED_ON: f"package:{LINEAGES}\n",
    SERVICE: f"{LINEAGES}/com.android.incallui.InCallServiceImpl\n",
    HOLDERS: f"{OURS}\n",
    LINE: "2\n",
    f"dumpsys package {OURS}": listing(OURS, "android.permission.READ_CONTACTS"),
    f"dumpsys package {SLAUNCHER}": listing(SLAUNCHER, "android.permission.CAMERA"),
    "cmd package list packages --show-versioncode": (
        f"package:{OURS} versionCode:5\npackage:{SLAUNCHER} versionCode:3\n"
    ),
}


@pytest.fixture
def setup(tmp_path: Path) -> Path:
    """Make a setup file whose phone has our Phone app on, and calls on line 2."""
    path = Path(shutil.copy(FIXTURES / "install/setup.toml", tmp_path))
    edit(path, '"com.example.phone"', f'"{LINEAGES}"')
    edit(path, "[phone.example]\n", "[phone.example]\nour_phone = true\ncall_line = 2\n")
    return path


@pytest.fixture
def answers(tmp_path: Path) -> Any:
    """Write a phone's answers, with some changed. A command with no answer prints nothing."""

    def write(changed: dict[str, str] | None = None, fails: str | None = None) -> str:
        rows: list[dict[str, Any]] = []
        if fails:
            rows.append({"command": f"shell {fails}", "exit": 255, "stderr": "Error: see logcat"})
        known = ANSWERS | (changed or {})
        rows += [{"command": f"shell {line}", "stdout": text} for line, text in known.items()]
        rows.append({"pattern": ".*"})
        write_replies(tmp_path / "phone", rows)
        return str(tmp_path / "phone")

    return write


@pytest.fixture
def files(tmp_path: Path, program: Program) -> list[str]:
    """Make the two apps' files, and stand-ins for the build tools that read them."""
    signed(program, CERT)
    program(
        "aapt2",
        f'case "$3" in */phone.apk) echo {OURS};; */slauncher.apk) echo {SLAUNCHER};; esac\n',
    )
    for name in ("slauncher.apk", "phone.apk"):
        (tmp_path / name).touch()
    return [str(tmp_path / "slauncher.apk"), "--phone-app", str(tmp_path / "phone.apk")]


def sent(phone: StandIn) -> list[str]:
    return [command.removeprefix("shell ") for command in commands(phone)]


def test_an_install_gives_the_role_before_any_grant(
    stand_in: Phones,
    setup: Path,
    answers: Any,
    files: list[str],
    capsys: pytest.CaptureFixture[str],
):
    phone = stand_in(answers())
    assert phone.run("install", "example", *files) == 0
    lines = sent(phone)
    assert lines[:9] == [
        *READS,
        f"install -r {files[2]}",
        GIVE,
        f"dumpsys package {OURS}",
        f"pm grant {OURS} android.permission.READ_CONTACTS",
        "settings put secure semaphone_call_line 2",
        "cmd package list packages --show-versioncode",
    ]
    assert lines[9] == f"install -r {files[0]}"
    layout = next(line for line in lines if line.startswith("settings put secure semaphone_layout"))
    assert f"hide {LINEAGES}" in layout
    assert install.layout(config.load(setup, "example")) == OUR_LAYOUT
    assert "visual voicemail" in capsys.readouterr().out
    assert (setup.parent / "records/example.toml").read_text() == (
        f'"{OURS}" = 5\n"{SLAUNCHER}" = 3\n'
    )


def test_with_no_line_named_the_phone_forgets_the_old_one(
    stand_in: Phones, setup: Path, answers: Any, files: list[str]
):
    edit(setup, "call_line = 2\n", "")
    phone = stand_in(answers())
    assert phone.run("install", "example", *files) == 0
    assert "settings delete secure semaphone_call_line" in sent(phone)


TROUBLES = [
    ({PRESENT: f"package:{LINEAGES}.extra\n"}, "isn't on the phone"),
    ({TURNED_ON: ""}, "is turned off"),
    ({SERVICE: "No services found\n"}, "has no call service"),
    ({SERVICE: f"{LINEAGES}/.Other\n"}, "has no call service"),
]


@pytest.mark.parametrize(("changed", "reason"), TROUBLES)
def test_an_install_changes_nothing_without_lineages_phone(
    stand_in: Phones,
    setup: Path,
    answers: Any,
    files: list[str],
    capsys: pytest.CaptureFixture[str],
    changed: dict[str, str],
    reason: str,
):
    phone = stand_in(answers(changed))
    assert phone.run("install", "example", *files) == 2
    assert f"refused: LineageOS's Phone app {reason}" in capsys.readouterr().err
    assert set(sent(phone)) <= set(READS)
    assert not (setup.parent / "records").exists()


def test_an_install_stops_when_the_role_is_refused(
    stand_in: Phones, answers: Any, files: list[str]
):
    phone = stand_in(answers(fails=GIVE))
    assert phone.run("install", "example", *files) == 2
    assert sent(phone)[-1] == GIVE


@pytest.mark.parametrize(
    ("old", "new", "given", "reason"),
    [
        ("", "", slice(0, 1), "--phone-app"),
        ("our_phone = true\n", "", slice(0, 3), "doesn't say our_phone = true"),
        ("call_line = 2", "call_line = 3", slice(0, 3), "must be 1 or 2"),
        ("call_line = 2", 'call_line = "2"', slice(0, 3), "must be a number"),
        ("our_phone = true", 'our_phone = "true"', slice(0, 3), "must be true or false"),
    ],
)
def test_a_wrong_request_is_refused_before_any_adb_call(
    stand_in: Phones,
    setup: Path,
    answers: Any,
    files: list[str],
    capsys: pytest.CaptureFixture[str],
    old: str,
    new: str,
    given: slice,
    reason: str,
):
    if old:
        edit(setup, old, new)
    phone = stand_in(answers())
    assert phone.run("install", "example", *files[given]) == 2
    assert reason in capsys.readouterr().err
    assert phone.calls() == []


def test_a_wrong_phone_file_is_refused_before_any_adb_call(
    stand_in: Phones, answers: Any, files: list[str], capsys: pytest.CaptureFixture[str]
):
    phone = stand_in(answers())
    assert phone.run("install", "example", files[0], "--phone-app", files[0]) == 2
    assert "the file isn't our Phone app" in capsys.readouterr().err
    assert phone.calls() == []


def test_the_default_table_turns_it_on_for_no_phone(setup: Path):
    edit(setup, "our_phone = true\n", "")
    edit(setup, "[default]\n", "[default]\nour_phone = true\n")
    assert config.load(setup, "example").our_phone is False


def test_lineages_phone_is_hidden_once(setup: Path):
    edit(setup, 'hide = ["Settings"]', 'hide = ["Settings", "Phone"]')
    assert install.layout(config.load(setup, "example")) == OUR_LAYOUT


def test_back_returns_the_role_first_and_undoes_the_rest(
    stand_in: Phones, setup: Path, answers: Any
):
    phone = stand_in(answers({HOLDERS: f"{LINEAGES}\n"}))
    assert phone.run("back", "example") == 0
    lines = sent(phone)
    assert lines[:2] == [TAKE_BACK, HOLDERS]
    assert lines[2].startswith("cmd package set-home-activity com.android.launcher3/")
    assert "settings delete secure semaphone_call_line" in lines
    edit(setup, "our_phone = true\n", "")
    assert install.layout(config.load(setup, "example")) == LINEAGES_LAYOUT
    assert f"home {LINEAGES} Phone" in lines[-1]
    assert OURS not in lines[-1]


def test_back_returns_the_role_when_the_rest_of_the_setup_file_is_wrong(
    stand_in: Phones, setup: Path, answers: Any
):
    edit(setup, 'first_screen = ["Phone", "Camera"]', "first_screen = []")
    edit(setup, "call_line = 2", "call_line = 3")
    phone = stand_in(answers({HOLDERS: f"{LINEAGES}\n"}))
    assert phone.run("back", "example") == 2
    assert sent(phone)[0] == TAKE_BACK


@pytest.mark.parametrize(
    ("changed", "fails", "reason"),
    [
        (TROUBLES[0][0], None, "isn't on the phone"),
        (TROUBLES[1][0], TAKE_BACK, "is turned off"),
        ({}, None, "didn't take the phone role"),
    ],
)
def test_back_keeps_our_phone_when_lineages_cant_take_the_role(
    stand_in: Phones,
    answers: Any,
    capsys: pytest.CaptureFixture[str],
    changed: dict[str, str],
    fails: str | None,
    reason: str,
):
    phone = stand_in(answers(changed | {HOLDERS: "\n"}, fails))
    assert phone.run("back", "example") == 2
    lines = sent(phone)
    assert lines[:3] == [TAKE_BACK, HOLDERS, GIVE]
    assert set(lines[3:]) <= set(READS)
    shown = capsys.readouterr()
    assert reason in shown.err
    assert "has the role again" in shown.err
    assert "ok:" not in shown.out


def test_back_says_when_no_app_can_take_a_call(
    stand_in: Phones, answers: Any, capsys: pytest.CaptureFixture[str]
):
    phone = stand_in(answers({HOLDERS: "\n"}, GIVE))
    assert phone.run("back", "example") == 2
    assert sent(phone) == [TAKE_BACK, HOLDERS, GIVE]
    assert "the phone has no Phone app" in capsys.readouterr().err


@pytest.mark.parametrize(
    ("holder", "fails", "reason"),
    [
        ("com.example.other", None, "another app has it"),
        (OURS, TAKE_BACK, "failed with exit 255"),
    ],
)
def test_back_stops_when_someone_else_still_has_the_role(
    stand_in: Phones,
    answers: Any,
    capsys: pytest.CaptureFixture[str],
    holder: str,
    fails: str | None,
    reason: str,
):
    phone = stand_in(answers({HOLDERS: f"{holder}\n"}, fails))
    assert phone.run("back", "example") == 2
    assert sent(phone) == [TAKE_BACK, HOLDERS]
    assert reason in capsys.readouterr().err


HAS_ALL = {
    f"dumpsys package {OURS}": listing(OURS, "android.permission.READ_CONTACTS").replace(
        "false", "true"
    )
}
NAMES = list(check.OUR_PHONE_CHECKS)


@pytest.mark.parametrize(
    ("changed", "failed"),
    [
        (HAS_ALL, None),
        ({HOLDERS: f"{LINEAGES}\n"}, NAMES[0]),
        ({HOLDERS: "\n"}, NAMES[0]),
        (ANSWERS, NAMES[1]),
        *((changed, NAMES[2]) for changed, _ in TROUBLES),
        ({LINE: "1\n"}, NAMES[3]),
        ({LINE: "null\n"}, NAMES[3]),
    ],
)
def test_check_reads_what_our_phone_needs(
    stand_in: Phones,
    answers: Any,
    monkeypatch: pytest.MonkeyPatch,
    capsys: pytest.CaptureFixture[str],
    changed: dict[str, str],
    failed: str | None,
):
    only(monkeypatch, {})
    phone = stand_in(answers(HAS_ALL | changed))
    assert phone.run("check", "example") == (1 if failed else 0)
    printed = capsys.readouterr().out
    assert re.findall(r"^FAIL ([^:]+):", printed, re.MULTILINE) == ([failed] if failed else [])
    assert printed.count("\n") == len(NAMES)


def test_with_no_key_no_role_command_is_sent(
    stand_in: Phones, setup: Path, answers: Any, files: list[str]
):
    edit(setup, "our_phone = true\n", "")
    phone = stand_in(answers())
    assert phone.run("install", "example", files[0]) == 0
    assert phone.run("back", "example") == 0
    phone.run("check", "example")
    lines = sent(phone)
    assert not [line for line in lines if ROLE in line or OURS in line]
    assert f"home {LINEAGES} Phone" in "\n".join(lines)
