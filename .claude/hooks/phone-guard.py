#!/usr/bin/env python3
"""PreToolUse hook that keeps Claude's sessions from reaching or wiping a phone.

A task session, which has `CLAUDE_TASK_SESSION=1` in its environment, is refused `adb` and
`fastboot` in any form. Any other session is refused `fastboot`, an `adb` command that can wipe,
and an `adb` command without `-s SERIAL`, except the few that reach no phone. It is also refused
a LineageOS setting read or written in Android's store, where it is missing. The rules are in
`docs/specs/2026-12-30-first-milestones-research.md`, "The guard's rules".

Only a command the line would run counts, so `grep fastboot notes.md` passes, and so does a commit
message or a file's text that mentions `adb`. A refusal is printed as JSON with exit 0
(https://code.claude.com/docs/en/hooks). A crash exits 1, which blocks the call, because the
registration sets `onFailure` to `block`.

This catches slips and isn't a security boundary. It doesn't read a script file, text piped to a
shell or to `adb shell`, a program named by a loop or a substitution, or a command run by a program
that isn't in WRAPPERS.
"""

import json
import os
import re
import shlex
import sys
from collections.abc import Iterator
from dataclasses import dataclass, field
from pathlib import Path

MENTIONS = re.compile(r"adb|fastboot")
NO_PHONE = {"devices", "version", "start-server", "kill-server"}
# "swipe" and "information" hold two of these terms, and `input swipe` is an everyday command.
WIPES = re.compile(
    r"reboot\W+(?:\w\W+)*(?:bootloader|recovery|fastboot|sideload)"
    r"|(?<!s)wipe|factory|master_clear|flashing|(?<!in)format",
    re.IGNORECASE)
ANDROID_SETTING = re.compile(
    r"\bsettings\s+(?:--user\s+\S+\s+)?(?:get|put|delete)\s+(?:--user\s+\S+\s+)?"
    r"(?:system|secure|global)\s+(\w+)")
LINEAGE_SETTINGS = Path(__file__).with_name("lineage-settings.txt")
ADB_VALUE_OPTIONS = {"-s", "-t", "-H", "-P", "-L", "--one-device"}

ASSIGNMENT = re.compile(r"([A-Za-z_]\w*)\+?=")
VARIABLE = re.compile(r"\$(\w+)|\$\{(\w+)\}")
KEYWORDS = {"!", "{", "if", "then", "elif", "else", "while", "until", "do", "coproc"}
SHELLS = {"bash", "sh", "dash", "zsh", "ksh"}
FIND_EXEC = {"-exec", "-execdir", "-ok", "-okdir"}
# Each program that runs the command after it, with its short options that take a value.
WRAPPERS = {
    "sudo": "CDRTUghprtu", "env": "Cu", "timeout": "ks", "nice": "n", "xargs": "EILPadns",
    "watch": "nq", "exec": "a", "time": "fo", "stdbuf": "eio", "nohup": "",
    "setsid": "", "command": "",
}
WRAPPER_LONG_VALUES = {
    "--adjustment", "--arg-file", "--chdir", "--delimiter", "--group", "--interval",
    "--kill-after", "--max-args", "--max-procs", "--signal", "--unset", "--user",
}

TASK_REASON = (
    "Refused: this is a task session, which never runs adb or fastboot. A phone may be on the "
    "cable, and nobody is here to approve a step. Test against a stand-in, and list a done item "
    "that needs a phone as unmet. Phone steps happen in a sitting (the semaphone-build skill)."
)
FASTBOOT_REASON = (
    "Refused: no Claude session in this repo runs fastboot, because it can erase a phone. "
    "Tell Geoff which step needs it."
)
WIPE_REASON = (
    "Refused: this adb command can wipe a phone or start it in a mode that can. The guard refuses "
    "a reboot to the bootloader, recovery, fastboot, or sideload, and any adb command holding "
    "wipe, factory, MASTER_CLEAR, flashing, or format. Tell Geoff which step needs it."
)
SERIAL_REASON = (
    "Refused: this adb command names no phone, and a second one may be on the cable. Put the "
    'serial first, as adb -s "$SERIAL" ... Only devices, version, start-server, and kill-server '
    "run without one."
)
LINEAGE_REASON = (
    "Refused: the phone runs LineageOS, which keeps this setting in its own store. Android's store "
    "would answer null. Use adb -s \"$SERIAL\" shell settings --lineage get|put NAMESPACE KEY."
)
UNREADABLE_REASON = (
    "Refused: the phone guard can't read this line, and it mentions adb or fastboot. Check its "
    "quotes and brackets, or split it into simpler commands."
)


@dataclass
class Command:
    """One simple command, with any here-document or here-string it is given."""

    words: list[str] = field(default_factory=list)
    stdin: str = ""


class Reader:
    """Reads a shell line into the commands it would run, those in substitutions included.

    Quoted text stays inside its word. A `ValueError` means a quote or a bracket never closes.
    """

    def __init__(self, text: str) -> None:
        self.text = text
        self.at = 0
        self.found: list[Command] = []

    def commands(self, closer: str = "") -> None:
        """Read commands up to `closer`, or to the end of the text when it is empty."""
        text = self.text
        command = Command()
        word: str | None = None
        redirect = ""
        heredocs: list[tuple[Command, str, bool, bool]] = []

        def add(more: str) -> None:
            nonlocal word
            word = (word or "") + more

        def end_word() -> None:
            nonlocal word, redirect
            if word is None:
                return
            if not redirect:
                command.words.append(word)
            elif redirect == "<<<":
                command.stdin += word
            word, redirect = None, ""

        def end_command() -> None:
            nonlocal command, redirect
            end_word()
            redirect = ""
            if command.words:
                self.found.append(command)
            command = Command()

        while self.at < len(text):
            char = text[self.at]
            pair = text[self.at:self.at + 2]
            if char == closer:
                end_command()
                self.at += 1
                return
            if pair == "\\\n":
                self.at += 2
            elif char == "\\":
                add(pair[1:])
                self.at += 2
            elif char == "'":
                end = text.index("'", self.at + 1)
                add(text[self.at + 1:end])
                self.at = end + 1
            elif char == '"':
                self.at += 1
                add(self.quoted('"'))
            elif pair == "$(" or char == "`":
                add(self.substitution())
            elif pair == "${":
                self.at += 2
                add("${" + self.quoted("}") + "}")
            elif pair in ("<(", ">("):
                end_word()
                word = self.substitution()
            elif char == "#" and word is None:
                end = text.find("\n", self.at)
                self.at = len(text) if end < 0 else end
            elif char == "\n":
                end_command()
                self.at += 1
                for owner, delimiter, quoted, tabs in heredocs:
                    owner.stdin += self.heredoc(delimiter, quoted, tabs)
                heredocs.clear()
            elif char in "<>" or pair == "&>":
                if word is not None and word.isdigit():
                    word = None
                end_word()
                operator = re.compile(r"&>>?|<<<|<<-?|<>|>\||>>|[<>]&?").match(text, self.at)
                self.at = operator.end()
                if operator[0] in ("<<", "<<-"):
                    delimiter, quoted = self.delimiter()
                    heredocs.append((command, delimiter, quoted, operator[0] == "<<-"))
                else:
                    redirect = operator[0]
            elif char == "(":
                if pair == "((" and word is None and not command.words:
                    self.arithmetic()
                else:
                    end_command()
                    self.at += 1
                    self.commands(")")
            elif char in ";&|)":
                end_command()
                self.at += 1
            elif char.isspace():
                end_word()
                self.at += 1
            else:
                add(char)
                self.at += 1
        if closer:
            raise ValueError(f"no closing {closer}")
        end_command()

    def quoted(self, closer: str = "") -> str:
        """Read text in which only a backslash and a substitution are special."""
        kept = ""
        while self.at < len(self.text):
            char = self.text[self.at]
            if char == closer:
                self.at += 1
                return kept
            if char == "\\":
                escaped = self.text[self.at + 1:self.at + 2]
                kept += {"\n": ""}.get(escaped, escaped if escaped in '$`"\\' else char + escaped)
                self.at += 2
            elif char == "`" or self.text.startswith("$(", self.at):
                kept += self.substitution()
            else:
                kept += char
                self.at += 1
        if closer:
            raise ValueError(f"no closing {closer}")
        return kept

    def substitution(self) -> str:
        """Read the commands of a substitution, and return its source text."""
        start = self.at
        if self.text.startswith("$((", start):
            self.at += 1
            self.arithmetic()
        elif self.text[start] == "`":
            self.at += 1
            self.commands("`")
        else:
            self.at += 2
            self.commands(")")
        return self.text[start:self.at]

    def arithmetic(self) -> None:
        """Read the substitutions in `((...))`, where `<<` is a shift and not a here-document."""
        depth = 0
        while self.at < len(self.text):
            char = self.text[self.at]
            if char == "`" or self.text.startswith("$(", self.at):
                self.substitution()
                continue
            self.at += 1
            depth += {"(": 1, ")": -1}.get(char, 0)
            if not depth:
                break
        # `$((a) | b)` is a subshell in a substitution, and too rare to read.
        if depth or not self.text.endswith("))", 0, self.at):
            raise ValueError("no closing ))")

    def delimiter(self) -> tuple[str, bool]:
        """Read a here-document's delimiter, and whether a quote in it keeps the body literal."""
        found = re.compile(r"[ \t]*((?:\\.|'[^']*'|\"[^\"]*\"|[^\s;&|<>()])+)").match(
            self.text, self.at)
        if not found:
            raise ValueError("no here-document delimiter")
        self.at = found.end()
        plain = re.sub(r"[\\'\"]", "", found[1])
        return plain, plain != found[1]

    def heredoc(self, delimiter: str, quoted: bool, tabs: bool) -> str:
        """Read a here-document's body, and the substitutions in one that isn't quoted."""
        body = ""
        while self.at < len(self.text):
            end = self.text.find("\n", self.at) + 1 or len(self.text)
            line = self.text[self.at:end]
            self.at = end
            if (line.lstrip("\t") if tabs else line).rstrip("\n") == delimiter:
                break
            body += line
        if not quoted:
            inner = Reader(body)
            inner.quoted()
            self.found += inner.found
        return body


def programs(text: str) -> Iterator[Command]:
    """Yield each command a shell would run for `text`, past wrappers and into `bash -c`.

    A program held in a variable that the same text sets, as in `A=~/bin/adb; $A devices`, is read
    as its value.
    """
    reader = Reader(text)
    reader.commands()
    held: dict[str, str] = {}
    for command in reader.found:
        for word in command.words:
            if assigned := ASSIGNMENT.match(word):
                held[assigned[1]] = word[assigned.end():]
        words = unwrapped(command.words)
        if words and (variable := VARIABLE.fullmatch(words[0])):
            value = held.get(variable[1] or variable[2], words[0])
            words = unwrapped([*value.split(), *words[1:]])
        if not words:
            continue
        name = os.path.basename(words[0])
        if name in SHELLS:
            yield from programs(shell_script(words[1:], command.stdin))
        elif name == "eval":
            yield from programs(" ".join(words[1:]))
        else:
            # `watch` takes a whole command as one quoted word. A substitution standing alone
            # comes back as the same text, and its commands are already in `found`.
            if " " in words[0] and words[0] != text:
                yield from programs(words[0])
            if name == "find":
                for at, word in enumerate(words):
                    if word in FIND_EXEC:
                        yield from programs(shlex.join(words[at + 1:]))
            yield Command([name, *words[1:]], command.stdin)


def unwrapped(words: list[str]) -> list[str]:
    """Drop what stands before the program: assignments, keywords, and wrappers like `sudo`."""
    words = list(words)
    while words:
        name = os.path.basename(words[0])
        if ASSIGNMENT.match(words[0]) or words[0] in KEYWORDS:
            del words[0]
            continue
        if words[0] == "function":
            del words[:2]
            continue
        if name not in WRAPPERS:
            break
        del words[0]
        while words and words[0].startswith("-") and words[0] != "-":
            option = words.pop(0)
            if option == "--":
                break
            if name == "command" and option in ("-v", "-V"):
                return []
            takes_value = option in WRAPPER_LONG_VALUES if option.startswith("--") else (
                re.fullmatch(rf"-[^{WRAPPERS[name]}]*[{WRAPPERS[name]}]", option)
                if WRAPPERS[name] else False)
            if takes_value:
                del words[:1]
        if name == "timeout":
            del words[:1]
    return words


def shell_script(args: list[str], stdin: str) -> str:
    """Return the script a shell is handed by `-c` or on its standard input, or an empty one."""
    args = list(args)
    inline = False
    while args and args[0][:1] in ("-", "+"):
        option = args.pop(0)
        if option == "--":
            break
        if option.startswith("--"):
            takes_value = option in ("--rcfile", "--init-file")
        else:
            inline = inline or "c" in option
            takes_value = "o" in option.lower()
        if takes_value:
            del args[:1]
    if inline:
        return args[0] if args else ""
    return "" if args else stdin


def adb_reason(args: list[str], stdin: str) -> str | None:
    """Return why an `adb` command is refused outside a task session, or None."""
    serial = ""
    while args and args[0].startswith("-"):
        if args[0] == "-s":
            serial = args[1] if len(args) > 1 else ""
        args = args[2 if args[0] in ADB_VALUE_OPTIONS else 1:]
    if WIPES.search(" ".join([*args, stdin])):
        return WIPE_REASON
    if not serial and not (args and args[0] in NO_PHONE):
        return SERIAL_REASON
    named = ANDROID_SETTING.findall(" ".join([*args, stdin]))
    if named and not set(named).isdisjoint(LINEAGE_SETTINGS.read_text().split("\n")):
        return LINEAGE_REASON
    return None


def refusal(text: str, task_session: bool) -> str | None:
    """Return why a Bash command is refused, or None to let it run."""
    if not MENTIONS.search(text):
        return None
    try:
        found = list(programs(text))
    except (ValueError, RecursionError):
        return UNREADABLE_REASON
    for command in found:
        name, *args = command.words
        if name not in ("adb", "fastboot"):
            continue
        if task_session:
            return TASK_REASON
        reason = FASTBOOT_REASON if name == "fastboot" else adb_reason(args, command.stdin)
        if reason:
            return reason
    return None


def main() -> None:
    """Read the hook's input and print a refusal, if there is one."""
    command = json.load(sys.stdin)["tool_input"]["command"]
    reason = refusal(command, os.environ.get("CLAUDE_TASK_SESSION") == "1")
    if reason:
        print(json.dumps({"hookSpecificOutput": {
            "hookEventName": "PreToolUse",
            "permissionDecision": "deny",
            "permissionDecisionReason": reason,
        }}))


if __name__ == "__main__":
    main()
