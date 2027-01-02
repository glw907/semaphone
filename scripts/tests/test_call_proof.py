import contextlib
import dataclasses
import importlib.util
import io
import json
import os
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path
from unittest import mock

SCRIPT = Path(__file__).parents[1] / "call_proof.py"
SPEC = importlib.util.spec_from_file_location("call_proof", SCRIPT)
call_proof = importlib.util.module_from_spec(SPEC)
sys.modules["call_proof"] = call_proof
SPEC.loader.exec_module(call_proof)

SERIAL = "emulator-5554"
# The stand-in answers at once, so a page that will come has come by then.
QUICK = {
    "PAGE": 0.3, "STALL": 0.1, "RESTART": 0.1, "REPLY": 1.0, "BY_HAND": 1.0,
    "BETWEEN_CALLS": 0.0, "POLL": 0.01,
    "CASES": tuple(dataclasses.replace(case, limit=0.3) for case in call_proof.CASES),
}

# An emulator with a person beside it, who answers and ends each call on LineageOS's page. What it
# prints follows the dump methods in LineageOS's source.
ADB = r'''
import json, os, re, sys
here = os.path.dirname(__file__)
with open(f"{here}/state.json") as saved:
    state = json.load(saved)
flag, serial, kind, *rest = sys.argv[1:]
command = " ".join(rest)
with open(f"{here}/asked", "a") as asked:
    asked.write(f"{flag} {serial} {kind} {command}\n")

CODE = "io.github.glw907.semaphone.dialer"
OURS = f"{CODE}.debug"
PAGE = f"{OURS}/{CODE}.CallActivity"
THEIRS = "com.android.dialer/com.android.incallui.InCallActivity"

def show(page):
    state.update(page=page, awake=True, over_lock=state["locked"], polls=0)

def broken(fault):
    if fault in state["never"]:
        return
    if fault in state["ends_call"]:
        state["call"] = 0
    show(THEIRS)

if kind == "emu":
    if command.startswith("gsm call "):
        state["call"] = 1
        fault = next((f for f in ("fail-start", "hang-bind", "hang-added") if f in state["armed"]), "")
        if fault:
            state["armed"].remove(fault)
            broken(fault)
        elif not ("by-notice" in state["armed"] and "by-notice" in state["never"]):
            show(PAGE)
    elif command.startswith("gsm cancel "):
        if state["call"] == 0:
            print("KO: no such call")
        state.update(call=0, page="launcher/.Home")
elif command == "getprop ro.boot.qemu":
    print(state["qemu"])
elif command.startswith("pm list packages "):
    name = command.split()[-1]
    # It lists every package that holds the name.
    print("\n".join(f"package:{p}" for p in state["packages"] if name in p))
elif command.startswith("cmd role get-role-holders"):
    print(state["role"])
elif command.startswith("cmd role add-role-holder"):
    state["role"] = command.split()[-1]
elif command.startswith("am broadcast "):
    fault = re.search(r"--es fault (\S+)", command)[1]
    if "ListsFaultReceiver" in command:
        show("com.android.dialer/.main.impl.MainActivity")
    elif fault == "none":
        state["armed"] = []
    elif fault in ("end", "hang"):
        broken(fault)
    else:
        state["armed"].append(fault)
elif command.startswith("am start "):
    show(command.split()[-1])
elif command == "input keyevent KEYCODE_CALL":
    state["call"] = 2
elif command == "input keyevent KEYCODE_SLEEP":
    state.update(awake=False, locked=state["pin"], over_lock=False)
elif command == "input keyevent KEYCODE_HOME":
    state["page"] = "launcher/.Home"
elif command == "input keyevent KEYCODE_WAKEUP":
    state["awake"] = True
elif command == "wm dismiss-keyguard":
    state["locked"] = False
elif command.startswith("locksettings set-pin "):
    state["pin"] = True
elif command.startswith("locksettings clear --old "):
    state["pin"] = False
elif command == "dumpsys activity activities":
    print(f"  ResumedActivity: ActivityRecord{{1234 u0 {state['page']} t7}}")
    print("  KeyguardController:")
    print(f"     KeyguardShowing={str(state['locked']).lower()} AodShowing=false KeyguardGoingAway="
          f"false DismissalRequested=false  Occluded={str(state['over_lock']).lower()} "
          "DismissingKeyguardActivity=null TurnScreenOnActivity=null at display=0")
elif command == "dumpsys power":
    print("  mWakefulness=" + ("Awake" if state["awake"] else "Asleep"))
elif command == "dumpsys telephony.registry":
    print(f"last known state:\n  Phone Id=0\n    mCallState={state['call']}")
    if state["page"] == THEIRS and state["call"]:
        state["polls"] += 1
        if state["polls"] > 1:
            state.update(call={1: 2, 2: 0}[state["call"]], polls=1)
else:
    sys.exit(f"the stand-in doesn't know: {command}")
with open(f"{here}/state.json", "w") as saved:
    json.dump(state, saved)
'''


class CallProof(unittest.TestCase):
    """Runs the proof against a stand-in for adb, which `SEMAPHONE_ADB` names."""

    def setUp(self) -> None:
        folder = tempfile.TemporaryDirectory()
        self.addCleanup(folder.cleanup)
        self.folder = Path(folder.name)
        adb = self.folder / "stand-in"
        adb.write_text(f"#!{sys.executable} -IS\n{ADB}")
        adb.chmod(0o755)
        for patch in (mock.patch.dict(os.environ, SEMAPHONE_ADB=str(adb)),
                      mock.patch.multiple(call_proof, **QUICK)):
            patch.start()
            self.addCleanup(patch.stop)
        self.emulator()

    def emulator(self, **changed: object) -> None:
        state = {
            "page": "launcher/.Home", "awake": True, "locked": False, "over_lock": False,
            "pin": False, "call": 0, "polls": 0, "armed": [], "role": "com.android.dialer",
            "packages": ["com.android.dialer", call_proof.OURS],
            "never": [], "ends_call": [], "qemu": "1",
        }
        (self.folder / "state.json").write_text(json.dumps(state | changed))

    def state(self) -> dict:
        return json.loads((self.folder / "state.json").read_text())

    def asked(self) -> list[str]:
        file = self.folder / "asked"
        return file.read_text().splitlines() if file.exists() else []

    def prove(self, serial: str = SERIAL) -> tuple[int, str]:
        said = io.StringIO()
        with (mock.patch.object(sys, "argv", ["call_proof.py", serial]),
              contextlib.redirect_stdout(said), contextlib.redirect_stderr(said)):
            try:
                status = call_proof.main()
            except SystemExit as left:
                status = left.code
        return status, said.getvalue()

    def assert_put_back(self) -> None:
        state = self.state()
        self.assertEqual(
            (state["call"], state["armed"], state["pin"]), (0, [], False))

    def test_it_passes_when_their_page_always_comes(self) -> None:
        status, said = self.prove()
        self.assertEqual(status, 0, said)
        steps = [line for line in said.splitlines() if line.startswith("ok ")]
        for case in call_proof.CASES:
            self.assertIn(f"ok {case.name}, unlocked", steps)
            self.assertIn(f"ok {case.name}, locked", steps)
        self.assertIn("ok a hung list", steps)
        self.assertIn("ok our page by a full-screen notice, locked", steps)
        self.assertTrue(all(line.startswith(f"-s {SERIAL} ") for line in self.asked()))
        self.assert_put_back()

    def test_it_names_the_step_where_no_page_took_over(self) -> None:
        kill = call_proof.CASES[0]
        self.emulator(never=[kill.fault])
        status, said = self.prove()
        self.assertEqual(status, 1)
        self.assertIn(f"failed {kill.name}, unlocked: no {call_proof.THEIR_PAGE} within", said)
        self.assert_put_back()

    def test_each_way_to_break_fails_when_no_page_takes_over(self) -> None:
        for case in call_proof.CASES:
            with self.subTest(case.name):
                self.emulator(never=[case.fault])
                with self.assertRaisesRegex(call_proof.ProofError, "InCallActivity within"):
                    call_proof.Proof(call_proof.Emulator(SERIAL)).takeover(case)

    def test_it_fails_behind_the_pin_and_takes_the_pin_away(self) -> None:
        kill = call_proof.CASES[0]
        proof = call_proof.Proof(call_proof.Emulator(SERIAL))
        self.emulator(never=[kill.fault])
        proof.set_pin()
        with self.assertRaisesRegex(call_proof.ProofError, "InCallActivity over the lock within"):
            proof.takeover(kill)
        proof.put_back()
        self.assert_put_back()

    def test_a_page_behind_the_lock_is_no_page(self) -> None:
        page = call_proof.THEIR_PAGE
        behind = call_proof.Screen(page, awake=True, locked=True, over_lock=False)
        dark = call_proof.Screen(page, awake=False, locked=True, over_lock=True)
        seen = call_proof.Screen(page, awake=True, locked=True, over_lock=True)
        self.assertEqual(
            [screen.shows(page, behind_pin=True) for screen in (behind, dark, seen)],
            [False, False, True])

    def test_it_fails_when_the_call_ended_with_our_process(self) -> None:
        kill = call_proof.CASES[0]
        self.emulator(ends_call=[kill.fault])
        status, said = self.prove()
        self.assertEqual(status, 1)
        self.assertIn(f"failed {kill.name}, unlocked: the call didn't go on", said)

    def test_a_notice_that_opens_nothing_is_only_noted(self) -> None:
        self.emulator(never=["by-notice"])
        with mock.patch.object(call_proof, "CASES", ()):
            status, said = self.prove()
        self.assertEqual(status, 0, said)
        self.assertIn("note our page by a full-screen notice, locked: no ", said)
        self.assert_put_back()

    def test_it_stops_at_once_without_the_app_behind_ours(self) -> None:
        # The name alone isn't enough: another package can hold it.
        self.emulator(packages=["com.android.dialer.other", call_proof.OURS])
        status, said = self.prove()
        self.assertEqual(status, 1)
        self.assertIn("failed set up: com.android.dialer isn't on the emulator", said)
        self.assertFalse(any("add-role-holder" in line for line in self.asked()))

    def test_it_refuses_a_serial_that_is_not_an_emulators(self) -> None:
        for serial in ("MADEUP0001", "emulator-5554x", "xemulator-5554", "emulator-", ""):
            with self.subTest(serial):
                status, said = self.prove(serial)
                self.assertEqual(status, 2)
                self.assertIn("isn't an emulator's serial", said)
        self.assertEqual(self.asked(), [])

    def test_it_changes_nothing_on_a_phone_with_an_emulators_serial(self) -> None:
        for answer in ("", "0"):
            with self.subTest(answer):
                self.emulator(qemu=answer)
                status, said = self.prove()
                self.assertEqual(status, 2)
                self.assertIn("doesn't say that it is an emulator", said)
        self.assertEqual(set(self.asked()), {f"-s {SERIAL} shell getprop ro.boot.qemu"})

    def test_it_never_runs_adb_in_a_task_session(self) -> None:
        with mock.patch.dict(os.environ, SEMAPHONE_ADB="adb", CLAUDE_TASK_SESSION="1"):
            status, said = self.prove()
        self.assertEqual(status, 2)
        self.assertIn("a task session never runs adb", said)

    def test_it_runs_by_name(self) -> None:
        done = subprocess.run(
            [sys.executable, SCRIPT, "MADEUP0001"], check=False, capture_output=True, text=True)
        self.assertEqual(done.returncode, 2)
        self.assertEqual(self.asked(), [])


if __name__ == "__main__":
    unittest.main()
