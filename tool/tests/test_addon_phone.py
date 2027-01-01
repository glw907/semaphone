import hashlib
import subprocess
import sys
from collections.abc import Callable
from pathlib import Path
from typing import Any

import pytest
from conftest import FIXTURES, Phones, StandIn, write_replies

from semaphone import probe

REPO = Path(__file__).parents[2]
SCRIPTS = REPO / "addon"
sys.path.insert(0, str(SCRIPTS / "tests"))
import harness

PROBE = "io.github.glw907.semaphone.probe"
ZEN = (FIXTURES / "check/dnd-off/zen.txt").read_text()
RULE = "ZenRule[id=made-up,state=STATE_FALSE,enabled=FALSE,name={},pkg={},type=0]"
SPACE = (
    "Filesystem     1024-blocks   Used Available Capacity Mounted on\n"
    "/dev/block/dm-1     900000 400000    {}      45% /product\n"
)

type Answer = Callable[..., StandIn]


@pytest.fixture
def answer(stand_in: Phones, tmp_path: Path) -> Answer:
    """Set up a phone that gives these answers, and refuses anything else."""

    def write(answers: dict[str, str | dict[str, Any]]) -> StandIn:
        rows = [
            {"pattern": pattern, **(reply if isinstance(reply, dict) else {"stdout": reply})}
            for pattern, reply in answers.items()
        ]
        write_replies(tmp_path / "phone", rows)
        return stand_in(str(tmp_path / "phone"))

    return write


@pytest.fixture
def phone_to_ready(answer: Answer, tmp_path: Path) -> Callable[..., StandIn]:
    def write(
        version: str = "24.0", slot: str = "_a", free: int = 500000, font: str = ""
    ) -> StandIn:
        (tmp_path / "phone").mkdir(exist_ok=True)
        (tmp_path / "phone/font.xml").write_text(font or harness.FONT_FILE)
        return answer(
            {
                "shell getprop ro.lineage.version": f"{version}\n",
                "shell getprop ro.boot.slot_suffix": f"{slot}\n",
                "shell df -Pk /product": SPACE.format(free),
                "pull /product/etc/fonts_customization.xml .*": {"puts": "font.xml"},
            }
        )

    return write


def commands(phone: StandIn) -> list[str]:
    """What the phone was told, after checking that each call named it."""
    assert all(call[:2] == ["-s", "EXAMPLE0001"] for call in phone.calls())
    return [" ".join(call[2:]) for call in phone.calls()]


def ready(phone: StandIn) -> int:
    return phone.run("addon", "ready", "example", "--scripts", str(SCRIPTS))


def assert_only_read(phone: StandIn) -> None:
    for command in commands(phone):
        assert command.startswith(
            ("shell getprop ro.", "shell df -Pk /product", "pull /product/etc/fonts_customization")
        )


def test_ready_passes_and_keeps_the_font_files_hash(
    phone_to_ready: Callable[..., StandIn], tmp_path: Path, capsys: pytest.CaptureFixture[str]
):
    phone = phone_to_ready()
    assert ready(phone) == 0
    assert capsys.readouterr().out == (
        "ok LineageOS version\nok slot\nok free space\nok font file\n"
        "note font file: its hash is saved, and none was saved before\n"
    )
    assert ready(phone) == 0
    assert "its hash equals the one saved before" in capsys.readouterr().out

    changed = harness.FONT_FILE.replace("57.0", "58.0")
    assert ready(phone_to_ready(font=changed)) == 0
    assert "its hash DIFFERS from the one saved before" in capsys.readouterr().out

    kept = tmp_path / "fonts/example.txt"
    digests = [hashlib.sha256(text.encode()).hexdigest() for text in (harness.FONT_FILE, changed)]
    assert [line.split()[1] for line in kept.read_text().splitlines()] == [
        digests[0],
        digests[0],
        digests[1],
    ]
    assert kept.stat().st_mode & 0o777 == 0o600
    assert_only_read(phone)


@pytest.mark.parametrize(
    ("state", "line"),
    [
        (
            {"version": "23.2"},
            "FAIL LineageOS version: the add-on is for LineageOS 24, and the phone says 23.2",
        ),
        ({"version": "240.1"}, "FAIL LineageOS version: "),
        ({"slot": ""}, "FAIL slot: the phone doesn't say which slot it runs from"),
        ({"free": 40959}, "FAIL free space: the product partition has 40959 KB free"),
        ({"font": "<fonts-modification/>"}, "FAIL font file: "),
    ],
    ids=["version", "longer version", "slot", "full", "font"],
)
def test_ready_says_what_is_wrong_and_writes_nothing_to_the_phone(
    phone_to_ready: Callable[..., StandIn],
    capsys: pytest.CaptureFixture[str],
    state: dict[str, Any],
    line: str,
):
    phone = phone_to_ready(**state)
    assert ready(phone) == 1
    out = capsys.readouterr().out
    assert line in out
    assert out.count("FAIL") == 1
    assert_only_read(phone)


def test_ready_keeps_no_hash_of_an_edited_font_file(
    phone_to_ready: Callable[..., StandIn], tmp_path: Path, capsys: pytest.CaptureFixture[str]
):
    original, edited = tmp_path / "original.xml", tmp_path / "edited.xml"
    original.write_text(harness.FONT_FILE)
    script = str(SCRIPTS / "font-edit.sh")
    subprocess.run(["sh", script, str(original), str(edited)], check=True)
    assert ready(phone_to_ready(font=edited.read_text())) == 1
    assert "FAIL font file: it is already edited" in capsys.readouterr().out
    assert not (tmp_path / "fonts").exists()


@pytest.fixture
def zip_file(tmp_path: Path) -> Path:
    path = tmp_path / "made-up.zip"
    path.write_bytes(b"made-up")
    return path


@pytest.mark.parametrize("state", ["device", "recovery", "unauthorized"])
def test_send_is_refused_outside_sideload(
    answer: Answer, zip_file: Path, capsys: pytest.CaptureFixture[str], state: str
):
    phone = answer({"get-state": f"{state}\n", "sideload .*": ""})
    assert phone.run("addon", "send", "example", str(zip_file)) == 2
    assert f"refused: the phone says '{state}'" in capsys.readouterr().err
    assert commands(phone) == ["get-state"]


def test_send_sends_the_zip(answer: Answer, zip_file: Path):
    phone = answer({"get-state": "sideload\n", "sideload .*": ""})
    assert phone.run("addon", "send", "example", str(zip_file)) == 0
    assert commands(phone) == ["get-state", f"sideload {zip_file}"]


def test_send_leaves_the_last_word_to_the_phones_screen(
    answer: Answer, zip_file: Path, capsys: pytest.CaptureFixture[str]
):
    failed = {"stderr": "adb: failed to read command: Success\n", "exit": 1}
    phone = answer({"get-state": "sideload\n", "sideload .*": failed})
    assert phone.run("addon", "send", "example", str(zip_file)) == 2
    assert "The phone's screen says whether recovery installed it" in capsys.readouterr().err


def test_grant_gives_the_test_app_its_permissions_and_nothing_else(answer: Answer):
    phone = answer({"shell (pm|cmd) .*": ""})
    assert phone.run("addon", "grant", "example") == 0
    permissions = [
        "ACCESS_FINE_LOCATION",
        "ACCESS_COARSE_LOCATION",
        "NEARBY_WIFI_DEVICES",
        "BLUETOOTH_CONNECT",
        "BLUETOOTH_SCAN",
        "READ_PHONE_STATE",
        "READ_PHONE_NUMBERS",
        "READ_CALL_LOG",
        "WRITE_CALL_LOG",
    ]
    assert commands(phone) == [
        *(f"shell pm grant {PROBE} android.permission.{name}" for name in permissions),
        f"shell cmd appops set {PROBE} WRITE_SMS allow",
        f"shell cmd notification allow_dnd {PROBE}",
    ]


def test_grant_fails_when_the_phone_complains(answer: Answer, capsys: pytest.CaptureFixture[str]):
    # `cmd notification` exits 0 after an error and says so on its output.
    phone = answer(
        {"shell cmd notification .*": "Error occurred.\n", "shell (pm|cmd appops) .*": ""}
    )
    assert phone.run("addon", "grant", "example") == 2
    assert "didn't change the test app's Do Not Disturb access" in capsys.readouterr().err


def with_rule(rule: str) -> str:
    """Add a rule after the one in the made-up listing, in both places Android prints it."""
    old = "pkg=com.example.clock]}"
    assert old in ZEN
    return ZEN.replace(old, f"pkg=com.example.clock],\n{rule}}}")


FORGED_END = "x]},\nmanualRule=null,\ndeletedRules={}]\n    mSuppressedEffects=0\n"


@pytest.mark.parametrize(
    "zen",
    [
        with_rule(RULE.format("semaphone-probe-1", PROBE)),
        with_rule(f"{RULE.format(FORGED_END, 'com.example.other')},\n{RULE.format('a', PROBE)}"),
        ZEN.replace("deletedRules={}", f"deletedRules={{\n{RULE.format('a', PROBE)}}}"),
    ],
    ids=["a rule", "a rule behind a forged end", "a removed rule Android kept"],
)
def test_revoke_waits_for_the_test_apps_rule_to_go(
    answer: Answer, capsys: pytest.CaptureFixture[str], zen: str
):
    phone = answer({"shell dumpsys notification --zen": zen, "shell cmd .*": ""})
    assert phone.run("addon", "revoke", "example") == 2
    assert "refused: the phone holds a Do Not Disturb rule" in capsys.readouterr().err
    assert commands(phone) == ["shell dumpsys notification --zen"]


@pytest.mark.parametrize(
    "zen",
    [
        "",
        ZEN.partition("    mConfig=")[0],
        ZEN.partition("    mSupp")[0],
        f"{ZEN}*** SERVICE 'notification' DUMP TIMEOUT (10000ms) EXPIRED ***\n",
    ],
    ids=["nothing", "no rules", "cut off", "timed out"],
)
def test_revoke_refuses_a_listing_it_cant_read(
    answer: Answer, capsys: pytest.CaptureFixture[str], zen: str
):
    phone = answer({"shell dumpsys notification --zen": zen, "shell cmd .*": ""})
    assert phone.run("addon", "revoke", "example") == 2
    assert "rules can't be read" in capsys.readouterr().err
    assert commands(phone) == ["shell dumpsys notification --zen"]


@pytest.mark.parametrize(
    "zen",
    [
        ZEN,
        with_rule(RULE.format("a", f"{PROBE}.other")),
        # The log under the listing repeats rules that are gone.
        ZEN.replace("  Zen Log:\n", f"  Zen Log:\n{RULE.format('a', PROBE)}\n"),
    ],
    ids=["another app's", "a longer package", "only in the log"],
)
def test_revoke_takes_back_both_accesses(answer: Answer, zen: str):
    phone = answer({"shell dumpsys notification --zen": zen, "shell cmd .*": ""})
    assert phone.run("addon", "revoke", "example") == 0
    assert commands(phone) == [
        "shell dumpsys notification --zen",
        f"shell cmd appops set {PROBE} WRITE_SMS default",
        f"shell cmd notification disallow_dnd {PROBE}",
    ]


def test_no_command_restarts_the_phone(
    answer: Answer, zip_file: Path, monkeypatch: pytest.MonkeyPatch
):
    monkeypatch.setattr(probe, "LONGEST_RUN", 0)
    # This phone takes any command, so a restart would be in the log.
    phone = answer(
        {
            "get-state": "sideload\n",
            "shell dumpsys notification --zen": ZEN,
            "shell cmd package list .*": f"package:{PROBE} uid:10234\n",
            "pull .*": {"puts": "replies.toml"},
            ".*": "",
        }
    )
    ready(phone)
    phone.run("addon", "send", "example", str(zip_file))
    phone.run("addon", "grant", "example")
    phone.run("addon", "revoke", "example")
    phone.run("probe", "example")
    phone.run("probe", "example", "--call", "dark")
    phone.run("check", "example", "--addon")
    said = commands(phone)
    for expected in ("shell getprop", "sideload", "shell pm grant", "shell am start", "shell cat"):
        assert any(command.startswith(expected) for command in said)
    assert any("disallow_dnd" in command for command in said)
    assert not any("reboot" in command for command in said)
