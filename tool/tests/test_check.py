import shutil
import tomllib
from collections.abc import Callable
from pathlib import Path

import pytest
from conftest import FIXTURES, Phones, write_replies

from semaphone import SemaphoneError, addon, addon_phone, check, config, install
from semaphone.adb import Adb


def only(
    monkeypatch: pytest.MonkeyPatch,
    checks: dict[str, addon_phone.Check],
    notes: dict[str, Callable[[Adb], bool]] | None = None,
):
    """Run only these, so that a new check or note needs no replies here."""
    monkeypatch.setattr(check, "CHECKS", checks)
    monkeypatch.setattr(check, "NOTES", notes or {})


# The spec's four states come first. The rest are other ways a call stays silent.
@pytest.mark.parametrize(
    ("state", "reason"),
    [
        ("dnd-off", None),
        ("dnd-calls-from-anyone", None),
        (
            "dnd-calls-from-starred",
            "Do Not Disturb is on and lets calls through from some people only",
        ),
        ("ring-volume-0", "the ring volume is 0"),
        ("dnd-no-calls", "Do Not Disturb is on and lets no calls through"),
        ("dnd-alarms-only", "Do Not Disturb is on and silences every call"),
        ("listener-silences-calls", "an app that reads notifications is silencing calls"),
        ("rule-name-hides-listener", "an app that reads notifications is silencing calls"),
        ("quiet-on", None),
        ("quiet-on-by-hand", None),
        ("quiet-ended", "Quiet is still on after its end"),
        ("quiet-and-another", "another Do Not Disturb rule is on besides Quiet"),
        (
            "another-rule",
            "Do Not Disturb is on and lets calls through from some people only",
        ),
        ("unreadable", "the phone's ring volume or Do Not Disturb couldn't be read"),
    ],
)
def test_calls_ring(stand_in: Phones, setup: Path, state: str, reason: str | None):
    stand_in(f"check/{state}")
    phone = config.load(setup, "example")
    assert check.calls_ring(phone, Adb(phone.serial)) == reason


@pytest.mark.parametrize(
    ("state", "line", "code"),
    [
        ("dnd-off", "ok calls ring\n", 0),
        ("ring-volume-0", "FAIL calls ring: the ring volume is 0\n", 1),
    ],
)
def test_check_prints_a_line_and_names_the_phone_in_every_call(
    stand_in: Phones,
    monkeypatch: pytest.MonkeyPatch,
    capsys: pytest.CaptureFixture[str],
    state: str,
    line: str,
    code: int,
):
    only(monkeypatch, {"calls ring": check.calls_ring})
    phone = stand_in(f"check/{state}")
    assert phone.run("check", "example") == code
    assert capsys.readouterr().out == line
    assert phone.calls()
    assert all(call[:2] == ["-s", "EXAMPLE0001"] for call in phone.calls())


INSTALL_CHECKS = {name: run for name, run in check.CHECKS.items() if run is not check.calls_ring}


@pytest.mark.parametrize(
    ("state", "reasons"),
    [
        ("check-good", [None] * 7),
        (
            "check-bad",
            [
                "another app is the home app",
                "Slauncher may not read notifications, so it can't mark a missed call",
                "the layout on the phone isn't the one the setup file makes",
                "Slauncher lacks android.permission.CAMERA",
                None,
                f"the phone's record is wrong about {install.SLAUNCHER}",
                "light and dark don't follow the sun",
            ],
        ),
        (
            "check-not-installed",
            [
                "another app is the home app",
                "Slauncher may not read notifications, so it can't mark a missed call",
                "the layout on the phone isn't the one the setup file makes",
                "the phone doesn't list Slauncher as installed",
                "the phone doesn't list Slauncher as installed",
                f"the phone's record is wrong about {install.SLAUNCHER}",
                "light and dark don't follow the sun",
            ],
        ),
    ],
)
def test_what_an_install_leaves(
    stand_in: Phones,
    setup: Path,
    monkeypatch: pytest.MonkeyPatch,
    capsys: pytest.CaptureFixture[str],
    state: str,
    reasons: list[str | None],
):
    shutil.copy(FIXTURES / "install/setup.toml", setup)
    (setup.parent / "records").mkdir()
    (setup.parent / "records/example.toml").write_text(
        f'"com.example.clock" = 42\n"{install.SLAUNCHER}" = 3\n'
    )
    only(monkeypatch, INSTALL_CHECKS)
    assert stand_in(f"install/{state}").run("check", "example") == (1 if any(reasons) else 0)
    assert capsys.readouterr().out.splitlines() == [
        f"FAIL {name}: {reason}" if reason else f"ok {name}"
        for name, reason in zip(INSTALL_CHECKS, reasons, strict=True)
    ]


def test_a_phone_with_no_record_fails(stand_in: Phones, setup: Path):
    stand_in("install/check-good")
    phone = config.load(setup, "example")
    assert check.versions_match(phone, Adb(phone.serial)) == (
        "the phone's record doesn't name Slauncher"
    )


DND_CHECKS = {
    "calls ring": check.calls_ring,
    "Do Not Disturb access": check.dnd_access_is_allowed,
}
STARRED_QUERY = (
    "content query --uri content://com.android.contacts/contacts --projection _id --where starred=1"
)
NO_ACCESS = (
    "FAIL Do Not Disturb access: Slauncher may not use Do Not Disturb, so Quiet can't change"
)


@pytest.mark.parametrize(
    ("state", "lines", "code"),
    [
        ("quiet-on", ["ok calls ring", "ok Do Not Disturb access", "note quiet-on"], 0),
        ("quiet-on-by-hand", ["ok calls ring", "ok Do Not Disturb access", "note quiet-on"], 0),
        ("quiet-no-access", ["ok calls ring", NO_ACCESS, "note quiet-on"], 1),
        (
            "quiet-ended",
            [
                "FAIL calls ring: Quiet is still on after its end",
                "ok Do Not Disturb access",
                "note quiet-on",
            ],
            1,
        ),
        ("quiet-off", ["ok calls ring", "ok Do Not Disturb access"], 0),
        (
            "quiet-off-nobody-starred",
            ["ok calls ring", "ok Do Not Disturb access", "note no-favorites"],
            0,
        ),
    ],
)
def test_what_check_says_of_quiet(
    stand_in: Phones,
    monkeypatch: pytest.MonkeyPatch,
    capsys: pytest.CaptureFixture[str],
    state: str,
    lines: list[str],
    code: int,
):
    monkeypatch.setattr(check, "CHECKS", DND_CHECKS)
    phone = stand_in(f"check/{state}")
    assert phone.run("check", "example") == code
    # The whole output, so no row, name, or number is in it.
    assert capsys.readouterr().out.splitlines() == lines
    asked = [call[3] for call in phone.calls() if call[3].startswith("content ")]
    assert asked == ([] if state == "quiet-no-access" else [STARRED_QUERY])


QUIET_ZEN = (FIXTURES / "check/quiet-on/zen.txt").read_text()
ANOTHER_ZEN = (FIXTURES / "check/another-rule/zen.txt").read_text()
QUIETS_FIELDS = (
    "Quiet,zenMode=ZEN_MODE_IMPORTANT_INTERRUPTIONS,"
    f"conditionId=semaphone://quiet/hour/1800001800,pkg={install.SLAUNCHER},component=null"
)
MANUAL = (
    "ZenRule[id=MANUAL_RULE,state=STATE_TRUE,enabled=TRUE,conditionOverride=OVERRIDE_NONE,"
    "name=,zenMode=ZEN_MODE_IMPORTANT_INTERRUPTIONS,conditionId=null,pkg=android,type=0]"
)
SOME_PEOPLE = "Do Not Disturb is on and lets calls through from some people only"
ANOTHER_TOO = "another Do Not Disturb rule is on besides Quiet"
RULES_UNREADABLE = "the phone's list of Do Not Disturb rules can't be read"


def zen_phone(stand_in: Phones, folder: Path, zen: str, clock: str = "1800000000\n") -> Adb:
    write_replies(
        folder,
        [
            {
                "command": "shell cmd audio get-stream-volume 2",
                "stdout": "AudioManager.getStreamVolume(2) -> 5\n",
            },
            {"command": "shell dumpsys notification --zen", "stdout": zen},
            {"command": "shell date +%s", "stdout": clock},
        ],
    )
    stand_in(str(folder))
    return Adb("EXAMPLE0001")


@pytest.mark.parametrize(
    ("zen", "reason"),
    [
        pytest.param(
            ANOTHER_ZEN.replace("name=Sleeping", f"name={QUIETS_FIELDS}"),
            SOME_PEOPLE,
            id="a name that copies Quiet's fields",
        ),
        pytest.param(
            QUIET_ZEN.replace(
                "state=STATE_FALSE,enabled=TRUE,conditionOverride=OVERRIDE_NONE,name=Sleeping",
                "state=STATE_TRUE,enabled=TRUE,conditionOverride=OVERRIDE_NONE,name=Sleeping",
            ).replace("name=Sleeping", "name=x]},\nmanualRule=null,\ndeletedRules={}]\n"),
            ANOTHER_TOO,
            id="a name that ends the list early",
        ),
        pytest.param(
            QUIET_ZEN.replace("manualRule=null", f"manualRule={MANUAL}"),
            ANOTHER_TOO,
            id="Do Not Disturb turned on by hand",
        ),
        pytest.param(
            QUIET_ZEN.replace("PRIORITY_CATEGORY_REPEAT_CALLERS,", ""),
            SOME_PEOPLE,
            id="no repeat callers",
        ),
        pytest.param(
            QUIET_ZEN.replace(
                "priorityCallSenders=PRIORITY_SENDERS_STARRED",
                "priorityCallSenders=PRIORITY_SENDERS_CONTACTS",
            ),
            SOME_PEOPLE,
            id="callers other than Quiet's",
        ),
    ],
)
def test_nothing_but_quiet_passes_as_quiet(
    stand_in: Phones, setup: Path, tmp_path: Path, zen: str, reason: str
):
    assert zen not in (QUIET_ZEN, ANOTHER_ZEN)
    adb = zen_phone(stand_in, tmp_path / "phone", zen)
    assert check.calls_ring(config.load(setup, "example"), adb) == reason


@pytest.mark.parametrize(
    ("clock", "reason"),
    [
        ("1800001799\n", None),
        ("1800001800\n", "Quiet is still on after its end"),
        ("", "Quiet is on, and the phone's clock couldn't be read"),
        ("9" * 5000, "Quiet is on, and the phone's clock couldn't be read"),
    ],
)
def test_quiet_passes_only_before_its_end(
    stand_in: Phones, setup: Path, tmp_path: Path, clock: str, reason: str | None
):
    adb = zen_phone(stand_in, tmp_path / "phone", QUIET_ZEN, clock)
    assert check.calls_ring(config.load(setup, "example"), adb) == reason


QUIET_IS = "state=STATE_TRUE,enabled=TRUE,conditionOverride=OVERRIDE_NONE,name=Quiet,"
SLEEPING_IS = "state=STATE_FALSE,enabled=TRUE,conditionOverride=OVERRIDE_NONE,name=Sleeping,"


@pytest.mark.parametrize(
    ("state", "enabled", "override", "reason"),
    [
        ("TRUE", "FALSE", "NONE", None),
        ("TRUE", "TRUE", "DEACTIVATE", None),
        ("UNKNOWN", "TRUE", "NONE", ANOTHER_TOO),
        ("FALSE", "TRUE", "ACTIVATE", ANOTHER_TOO),
    ],
)
def test_a_second_rule_counts_when_android_has_it_on(
    stand_in: Phones,
    setup: Path,
    tmp_path: Path,
    state: str,
    enabled: str,
    override: str,
    reason: str | None,
):
    assert SLEEPING_IS in QUIET_ZEN
    second = f"state=STATE_{state},enabled={enabled},conditionOverride=OVERRIDE_{override},name=Sleeping,"
    adb = zen_phone(stand_in, tmp_path / "phone", QUIET_ZEN.replace(SLEEPING_IS, second))
    assert check.calls_ring(config.load(setup, "example"), adb) == reason


# The note is the all-clear before Slauncher's access is dropped, and a restart undoes a snooze.
@pytest.mark.parametrize(
    ("state", "enabled", "override", "noted"),
    [
        ("TRUE", "TRUE", "DEACTIVATE", True),
        ("FALSE", "TRUE", "DEACTIVATE", False),
        ("TRUE", "FALSE", "NONE", False),
    ],
)
def test_quiet_is_noted_while_it_could_come_back(
    stand_in: Phones, tmp_path: Path, state: str, enabled: str, override: str, noted: bool
):
    assert QUIET_IS in QUIET_ZEN
    quiet = (
        f"state=STATE_{state},enabled={enabled},conditionOverride=OVERRIDE_{override},name=Quiet,"
    )
    adb = zen_phone(stand_in, tmp_path / "phone", QUIET_ZEN.replace(QUIET_IS, quiet))
    assert check.quiet_is_on(adb) is noted


@pytest.mark.parametrize(
    "zen",
    [
        QUIET_ZEN.replace("state=STATE_TRUE,", ""),
        QUIET_ZEN.replace("ZenRule[", "Rule["),
        QUIET_ZEN.replace("mConfig=", "config="),
        QUIET_ZEN + "*** SERVICE 'notification' DUMP TIMEOUT (10000ms) EXPIRED ***\n",
        "",
    ],
)
def test_rules_that_cant_be_read_never_look_off(
    stand_in: Phones,
    monkeypatch: pytest.MonkeyPatch,
    capsys: pytest.CaptureFixture[str],
    tmp_path: Path,
    zen: str,
):
    only(monkeypatch, {}, {"quiet-on": check.quiet_is_on})
    zen_phone(stand_in, tmp_path / "phone", zen)
    assert stand_in(str(tmp_path / "phone")).run("check", "example") == 1
    assert capsys.readouterr().out == f"FAIL note quiet-on: {RULES_UNREADABLE}\n"


def test_a_list_of_allowed_apps_that_a_name_copies_is_refused(stand_in: Phones, tmp_path: Path):
    copied = "x\n    Allowed condition providers:\n      {} (user: 0 isPrimary: true)\n"
    zen = (FIXTURES / "check/quiet-no-access/zen.txt").read_text()
    zen = zen.replace("name=Quiet", f"name={copied.format(install.SLAUNCHER)}")
    adb = zen_phone(stand_in, tmp_path / "phone", zen)
    with pytest.raises(check.CheckError, match="can't be read"):
        check.nobody_is_starred(adb)


def test_favorites_that_cant_be_read_fail_and_show_nothing(
    stand_in: Phones,
    monkeypatch: pytest.MonkeyPatch,
    capsys: pytest.CaptureFixture[str],
    tmp_path: Path,
):
    monkeypatch.setattr(check, "CHECKS", {})
    folder = shutil.copytree(FIXTURES / "check/quiet-off", tmp_path / "phone")
    replies = (folder / "replies.toml").read_text()
    changed = replies.replace("Row: 0 _id=7", "Row: 0 display_name=Example 555-0100")
    assert changed != replies
    (folder / "replies.toml").write_text(changed)
    assert stand_in(str(folder)).run("check", "example") == 1
    assert capsys.readouterr() == (
        "FAIL note no-favorites: the phone's favorites can't be read\n",
        "",
    )


NOT_OURS = "system_background_light reads #fffaf9fd, not our #DFD9D1. The theme is off or covered"
ADDON_BAD = [
    "the test app's system copy isn't privileged",
    "/product/priv-app/Probe/Probe.apk isn't the file the add-on installed",
    "/product/priv-app/Probe/Probe.apk doesn't have the label u:object_r:system_file:s0",
    "the phone's font file doesn't name our fonts",
    None,
    NOT_OURS,
]
NO_APP = [
    *addon.SCRIPTS.values(),
    addon.ALLOWLIST_PATH,
    addon.THEME_PATH,
    *(f"{addon.FONT_FOLDER}/{name}" for name in addon.FONTS),
]
NO_LIST = (
    "adb shell cat failed with exit 1: "
    "cat: /product/etc/semaphone/semaphone.files: No such file or directory"
)


@pytest.mark.parametrize(
    ("state", "reasons"),
    [
        ("addon-good", [None] * 6),
        ("addon-bad", ADDON_BAD),
        (
            "addon-missing",
            [
                "the phone has no system copy of the test app",
                NO_LIST,
                NO_LIST,
                "the phone's font file doesn't name our fonts",
                f"adb shell ls failed with exit 1: ls: {addon.THEME_PATH}: No such file or directory",
                NOT_OURS,
            ],
        ),
    ],
)
def test_check_covers_the_addon(
    stand_in: Phones,
    monkeypatch: pytest.MonkeyPatch,
    capsys: pytest.CaptureFixture[str],
    state: str,
    reasons: list[str | None],
):
    only(monkeypatch, {"first": lambda phone, adb: None})
    phone = stand_in(f"check/{state}")
    assert phone.run("check", "example", "--addon") == int(any(reasons))
    lines = [
        f"FAIL {name}: {reason}" if reason else f"ok {name}"
        for name, reason in zip(addon_phone.CHECKS, reasons, strict=True)
    ]
    assert capsys.readouterr().out.splitlines() == ["ok first", *lines]


@pytest.mark.parametrize("font", addon.FONTS)
@pytest.mark.parametrize("missing", ["from the list", "from the phone"])
def test_check_fails_when_any_font_is_missing(
    stand_in: Phones,
    monkeypatch: pytest.MonkeyPatch,
    capsys: pytest.CaptureFixture[str],
    tmp_path: Path,
    font: str,
    missing: str,
):
    only(monkeypatch, {"first": lambda phone, adb: None})
    path = f"/product/fonts/{font}"
    good = tmp_path / "phone"
    shutil.copytree(FIXTURES / "check/addon-good", good)
    if missing == "from the list":
        listed = (good / "semaphone.files").read_text().splitlines(keepends=True)
        kept = [line for line in listed if not line.endswith(f"  {path}\n")]
        assert len(kept) == len(listed) - 1
        (good / "semaphone.files").write_text("".join(kept))
        reason = f"the add-on's list on the phone lacks {path}"
    else:
        reason = f"sha256sum: {path}: No such file or directory"
        gone = {"command": f"shell sha256sum {path}", "stderr": f"{reason}\n", "exit": 1}
        replies = tomllib.loads((good / "replies.toml").read_text())["reply"]
        write_replies(good, [gone, *replies])
    phone = stand_in(str(good))
    assert phone.run("check", "example", "--addon") == 1
    fault = next(
        line
        for line in capsys.readouterr().out.splitlines()
        if line.startswith("FAIL add-on's files")
    )
    assert reason in fault


def test_check_leaves_the_addon_alone_unless_asked(
    stand_in: Phones, monkeypatch: pytest.MonkeyPatch, capsys: pytest.CaptureFixture[str]
):
    only(monkeypatch, {"first": lambda phone, adb: None})
    phone = stand_in("check/addon-bad")
    assert phone.run("check", "example") == 0
    assert capsys.readouterr().out == "ok first\n"
    assert phone.calls() == []


@pytest.mark.parametrize(
    ("listed", "reason"),
    [
        ("", "lacks /system/addon.d/60-semaphone.sh"),
        (f"{'ab' * 32}  /data/local/tmp/x\n", "can't be read"),
        (f"{'ab' * 32}  /product/fonts/a b.ttf\n", "can't be read"),
        (f"{'ab' * 32}  /product/../data/x\n", "can't be read"),
        ("".join(f"{'ab' * 32}  {path}\n" for path in NO_APP), "names no app"),
    ],
)
def test_check_refuses_a_list_that_proves_nothing(
    stand_in: Phones, setup: Path, tmp_path: Path, listed: str, reason: str
):
    (tmp_path / "phone").mkdir()
    (tmp_path / "phone/list").write_text(listed)
    (tmp_path / "phone/replies.toml").write_text(
        f'[[reply]]\ncommand = "shell cat {addon_phone.FILE_LIST}"\nstdout_file = "list"\n'
    )
    stand_in(str(tmp_path / "phone"))
    phone = config.load(setup, "example")
    with pytest.raises(SemaphoneError, match=reason):
        addon_phone.files_match(phone, Adb(phone.serial))
