#!/usr/bin/env python3
"""Prove on an emulator that no call is left without a page to answer and end it on.

It breaks a debug build of our Phone app in each way that `Faults.kt` knows, and looks for the
page of LineageOS's Phone app, which has to come with nobody touching the phone. A person then
answers and ends that call by hand, and the run waits for it. Everything is done unlocked first,
and then behind a PIN.

SERIAL has to be an emulator's, because the run sets a PIN and makes fake calls. Build and install
the app first with this, which leaves a phone on the cable alone:

    (cd apps && ANDROID_SERIAL=emulator-5554 ./gradlew :dialer:installDebug)

The run leaves our app in the phone role. This gives it back:

    adb -s SERIAL shell cmd role remove-role-holder android.app.role.DIALER PACKAGE

Exit 0 means that every step passed, 1 that one failed, which is named, and 2 that SERIAL was
refused.
"""

import argparse
import re
import sys
import time
from collections.abc import Callable
from dataclasses import dataclass
from pathlib import Path

sys.path.insert(0, str(Path(__file__).parents[1] / "tool" / "src"))

from semaphone.adb import Adb, AdbError

CODE = "io.github.glw907.semaphone.dialer"
OURS = f"{CODE}.debug"
THEIRS = "com.android.dialer"
OUR_PAGE = f"{OURS}/{CODE}.CallActivity"
OUR_LISTS = f"{OURS}/{CODE}.PhoneActivity"
THEIR_PAGE = f"{THEIRS}/com.android.incallui.InCallActivity"
ROLE = "android.app.role.DIALER"
CALLER = "9075550142"
PIN = "1111"

# Seconds. The spec gives a page five of them, after the watchdog's three for a stall.
PAGE = 5.0
STALL = 3.0
# LineageOS starts a service again a second after its process dies.
RESTART = 1.0
REPLY = 15.0
BY_HAND = 120.0
# Telecom holds on to an app for about two seconds after the last call.
BETWEEN_CALLS = 5.0
POLL = 0.25

IDLE, RINGING, LIVE = 0, 1, 2


@dataclass(frozen=True)
class Case:
    """One way to break the process of the calls.

    Args:
        at: when it breaks, as the state the call is in. IDLE means as the call arrives.
        limit: how long LineageOS's page may take.
    """

    name: str
    fault: str
    at: int
    limit: float


CASES = (
    Case("killed while a call rings", "end", RINGING, PAGE),
    Case("killed after an answer", "end", LIVE, PAGE),
    Case("a failed start", "fail-start", IDLE, PAGE),
    Case("a hang in onBind", "hang-bind", IDLE, STALL + RESTART + PAGE),
    Case("a hang in onCallAdded", "hang-added", IDLE, STALL + PAGE),
    Case("a hang during a call", "hang", LIVE, STALL + PAGE),
)


class ProofError(Exception):
    """Carries what went wrong in a step."""


@dataclass(frozen=True)
class Screen:
    """What the emulator shows."""

    page: str
    awake: bool
    locked: bool
    over_lock: bool

    def shows(self, page: str, behind_pin: bool) -> bool:
        """Whether a person sees this page. Behind a PIN, the phone must also still be locked."""
        seen = self.awake and self.page.startswith(page)
        return seen and self.locked == behind_pin and self.over_lock == behind_pin


class Emulator:
    """Everything the proof asks of adb."""

    def __init__(self, serial: str) -> None:
        self._adb = Adb(serial)

    def adb(self, *args: str) -> str:
        try:
            said = self._adb.run(*args).strip()
        except AdbError as failure:
            raise ProofError(str(failure)) from failure
        # The emulator's console answers KO, and adb still exits 0.
        if said.startswith("KO"):
            raise ProofError(f"adb {' '.join(args)} failed: {said}")
        return said

    def shell(self, command: str) -> str:
        return self.adb("shell", command)

    def press(self, key: str) -> None:
        self.shell(f"input keyevent KEYCODE_{key}")

    def is_one(self) -> bool:
        """Whether the phone itself says that it is an emulator. A serial is only a name."""
        return self.shell("getprop ro.boot.qemu") == "1"

    def screen(self) -> Screen:
        activities = self.shell("dumpsys activity activities")
        page = re.search(r"^ *ResumedActivity: \S+ u\d+ (\S+)", activities, re.MULTILINE)
        lock = re.search(r"KeyguardShowing=(\w+) .*Occluded=(\w+) .*at display=0\b", activities)
        if lock is None:
            raise ProofError("dumpsys names no lock screen, so nothing here can be judged")
        return Screen(
            page=page[1] if page else "",
            awake="mWakefulness=Awake" in self.shell("dumpsys power"),
            locked=lock[1] == "true",
            over_lock=lock[2] == "true",
        )

    def call_state(self) -> int:
        """Return the busiest state of any line."""
        states = re.findall(
            r"^\s*mCallState=(\d)", self.shell("dumpsys telephony.registry"), re.MULTILINE)
        if not states:
            raise ProofError("dumpsys names no state for a call")
        return max(map(int, states))

    def arm(self, fault: str) -> None:
        """Set a fault for later. `none` takes back every one that hasn't come yet."""
        self.shell(broadcast("CallFaultReceiver", fault))

    def break_now(self, receiver: str, fault: str) -> None:
        # `am` waits for the receiver, which never answers, so it is left behind on the emulator.
        self.shell(f"{broadcast(receiver, fault)} >/dev/null 2>&1 &")


def broadcast(receiver: str, fault: str) -> str:
    return (
        "am broadcast --receiver-foreground --include-stopped-packages "
        f"-n {OURS}/{CODE}.{receiver} --es fault {fault}"
    )


def wait_for(what: str, seconds: float, holds: Callable[[], bool]) -> float:
    """Return the seconds it took, or raise ProofError once they run out."""
    began = time.monotonic()
    while not holds():
        if time.monotonic() - began > seconds:
            raise ProofError(f"no {what} within {seconds:g} seconds")
        time.sleep(POLL)
    return time.monotonic() - began


class Proof:
    """One run. Each public method is a step, which `step` names and reports."""

    def __init__(self, emulator: Emulator) -> None:
        self.emulator = emulator
        self.behind_pin = False

    def set_up(self) -> None:
        for package in (THEIRS, OURS):
            listed = self.emulator.shell(f"pm list packages {package}").split()
            if f"package:{package}" not in listed:
                raise ProofError(f"{package} isn't on the emulator")
        self.emulator.shell(f"cmd role add-role-holder {ROLE} {OURS}")
        if self.emulator.shell(f"cmd role get-role-holders {ROLE}") != OURS:
            raise ProofError("our app didn't get the phone role")
        self.emulator.arm("none")
        self.emulator.press("WAKEUP")
        self.emulator.shell("wm dismiss-keyguard")
        self.wait_for_lock(False)

    def set_pin(self) -> None:
        self.emulator.shell(f"locksettings set-pin {PIN}")
        self.behind_pin = True

    def put_back(self) -> None:
        """Leave no call, fault, or PIN behind, whatever else failed."""
        commands = [
            lambda: self.emulator.adb("emu", "gsm", "cancel", CALLER),
            lambda: self.emulator.arm("none"),
        ]
        if self.behind_pin:
            commands.append(lambda: self.emulator.shell(f"locksettings clear --old {PIN}"))
        for command in commands:
            try:
                command()
            except ProofError as failure:
                print(f"not put back: {failure}", file=sys.stderr)

    def our_page(self) -> None:
        self.ring()
        self.wait_for_page(OUR_PAGE, PAGE)
        self.hang_up()

    def our_page_by_notice(self) -> None:
        self.emulator.arm("by-notice")
        self.our_page()

    def takeover(self, case: Case) -> None:
        if case.at == IDLE:
            self.emulator.arm(case.fault)
        self.ring()
        if case.at != IDLE:
            self.wait_for_page(OUR_PAGE, PAGE)
            if case.at == LIVE:
                # This key answers a ringing call.
                self.emulator.press("CALL")
                self.wait_for_call(LIVE, REPLY)
            self.emulator.break_now("CallFaultReceiver", case.fault)
        took = self.wait_for_page(THEIR_PAGE, case.limit)
        before = LIVE if case.at == LIVE else RINGING
        if self.emulator.call_state() != before:
            raise ProofError("the call didn't go on")
        print(f"   LineageOS's page came after {took:.1f} seconds", flush=True)
        self.finish_by_hand(before)

    def finish_by_hand(self, state: int) -> None:
        if state == RINGING:
            print("   Now answer the call on that page, then end it there", flush=True)
            self.wait_for_call(LIVE, BY_HAND)
        else:
            print("   Now end the call on that page", flush=True)
        self.wait_for_call(IDLE, BY_HAND)

    def hung_list(self) -> None:
        self.emulator.shell(f"am start -n {OUR_LISTS}")
        self.wait_for_page(OUR_LISTS, PAGE)
        self.emulator.break_now("ListsFaultReceiver", "hang")
        self.wait_for_page(f"{THEIRS}/", STALL + PAGE)

    def ring(self) -> None:
        time.sleep(BETWEEN_CALLS)
        if self.behind_pin:
            self.emulator.press("SLEEP")
            self.wait_for_lock(True)
        else:
            self.emulator.press("HOME")
        self.emulator.adb("emu", "gsm", "call", CALLER)
        self.wait_for_call(RINGING, REPLY)

    def hang_up(self) -> None:
        self.emulator.adb("emu", "gsm", "cancel", CALLER)
        self.wait_for_call(IDLE, REPLY)

    def wait_for_page(self, page: str, seconds: float) -> float:
        where = f"{page} over the lock" if self.behind_pin else page
        return wait_for(
            where, seconds, lambda: self.emulator.screen().shows(page, self.behind_pin))

    def wait_for_call(self, state: int, seconds: float) -> None:
        name = {IDLE: "end to the call", RINGING: "ringing call", LIVE: "answered call"}[state]
        wait_for(name, seconds, lambda: self.emulator.call_state() == state)

    def wait_for_lock(self, locked: bool) -> None:
        # A locked phone must also be dark, so that the call is what lights it.
        wait_for("locked, dark screen" if locked else "unlocked screen", REPLY, lambda: (
            (screen := self.emulator.screen()).locked == locked and screen.awake != locked))


def step(name: str, run: Callable[[], None]) -> None:
    """Run one step and print that it passed.

    Raises:
        ProofError: it failed. The message starts with the step's name.
    """
    try:
        run()
    except ProofError as failure:
        raise ProofError(f"{name}: {failure}") from failure
    print(f"ok {name}", flush=True)


def prove(proof: Proof) -> None:
    step("set up", proof.set_up)
    step("a hung list", proof.hung_list)
    for where in ("unlocked", "locked"):
        if where == "locked":
            step("set a PIN", proof.set_pin)
        step(f"our page, {where}", proof.our_page)
        for case in CASES:
            step(f"{case.name}, {where}", lambda case=case: proof.takeover(case))
    try:
        step("our page by a full-screen notice, locked", proof.our_page_by_notice)
    except ProofError as failure:
        # The app opens its page directly, so this only answers a question in the research.
        print(f"note {failure}", flush=True)


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("serial", metavar="SERIAL", help="such as emulator-5554")
    serial = parser.parse_args().serial
    if not re.fullmatch(r"emulator-\d+", serial):
        parser.error(f"{serial} isn't an emulator's serial")
    try:
        emulator = Emulator(serial)
        if not emulator.is_one():
            parser.error(f"{serial} doesn't say that it is an emulator")
    except (AdbError, ProofError) as failure:
        parser.error(str(failure))
    proof = Proof(emulator)
    try:
        prove(proof)
    except ProofError as failure:
        print(f"failed {failure}", file=sys.stderr)
        return 1
    finally:
        proof.put_back()
    return 0


if __name__ == "__main__":
    sys.exit(main())
