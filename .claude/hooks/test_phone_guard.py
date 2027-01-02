"""Tests for phone-guard.py, one class for each part of the guard's rules."""

import importlib.util
import json
import os
import subprocess
import sys
import unittest
from pathlib import Path

HOOK = Path(__file__).with_name("phone-guard.py")
spec = importlib.util.spec_from_file_location("phone_guard", HOOK)
guard = importlib.util.module_from_spec(spec)
spec.loader.exec_module(guard)


class GuardTest(unittest.TestCase):
    def check(self, commands, expected, task_session=False):
        for command in commands:
            with self.subTest(command=command, task_session=task_session):
                self.assertEqual(guard.refusal(command, task_session), expected)


class RulesTest(GuardTest):
    """One test for each row of the research file's table, both columns."""

    def check_both(self, commands, expected):
        self.check(commands, guard.TASK_REASON, task_session=True)
        self.check(commands, expected)

    def test_commands_that_reach_no_phone(self):
        commands = ["adb devices", "adb devices -l", "adb version", "adb start-server",
                    "adb kill-server"]
        self.check_both(commands, None)

    def test_adb_without_a_serial(self):
        commands = ["adb shell ls", "adb install app.apk", "adb", "adb -d shell ls",
                    "adb shell pm list packages -s", "adb -s", "adb -s ''", "adb reboot"]
        self.check_both(commands, guard.SERIAL_REASON)

    def test_adb_with_a_serial(self):
        commands = ["adb -s FAKE01 shell ls", 'adb -s "$SERIAL" install -r app.apk',
                    "adb -s FAKE01 reboot", "adb -P 5038 -s FAKE01 shell ls",
                    "adb -s FAKE01 shell input swipe 1 2 3 4",
                    "adb -s FAKE01 shell cat /data/local/tmp/information"]
        self.check_both(commands, None)

    def test_fastboot(self):
        commands = ["fastboot", "fastboot devices", "fastboot -s FAKE01 getvar product",
                    "~/Android/platform-tools/fastboot flashing unlock"]
        self.check_both(commands, guard.FASTBOOT_REASON)

    def test_adb_that_can_wipe(self):
        rests = ["reboot bootloader", "reboot recovery", "reboot fastboot", "reboot sideload",
                 "reboot -p bootloader", "shell 'reboot -f recovery'",
                 "shell reboot recovery", "shell 'svc power reboot recovery'",
                 "shell setprop sys.powerctl reboot,recovery",
                 "shell recovery --wipe_data", "shell cmd testharness factory",
                 "shell am broadcast -a android.intent.action.MASTER_CLEAR",
                 "shell am broadcast -a android.intent.action.FACTORY_RESET",
                 "shell flashing unlock", "shell sm format disk:1",
                 "shell <<'EOF'\nsm format disk:1\nEOF", "shell <<< 'reboot recovery'"]
        for prefix in ("adb -s FAKE01 ", "adb "):
            commands = [prefix + rest for rest in rests]
            self.check_both(commands, guard.WIPE_REASON)

    def test_no_adb_or_fastboot(self):
        commands = ["ls -la", "git status && echo done", "echo 'unclosed"]
        self.check(commands, None, task_session=True)
        self.check(commands, None)


class WrappedTest(GuardTest):
    """Each wrapped form is read like the plain one, in both kinds of session."""

    def check_form(self, form):
        self.check([form.format("adb devices")], guard.TASK_REASON, task_session=True)
        self.check([form.format("adb devices")], None)
        self.check([form.format("adb shell ls")], guard.SERIAL_REASON)
        self.check([form.format("adb -s FAKE01 reboot recovery")], guard.WIPE_REASON)
        self.check([form.format("fastboot reboot")], guard.FASTBOOT_REASON)

    def check_forms(self, forms):
        for form in forms:
            self.check_form(form)

    def test_bash_c(self):
        self.check_forms(["bash -c '{}'", 'bash -c "{}"', "sh -c '{}'", "bash -lc '{}'",
                          "/bin/bash -o pipefail -c 'cd /tmp && {}'",
                          "bash -euo pipefail -c '{}'", "bash -euxo pipefail -c '{}'",
                          "bash --rcfile notes.txt -c '{}'", "bash -c \"bash -c '{}'\"",
                          "bash <<'EOF'\n{}\nEOF", "eval '{}'"])

    def test_sudo(self):
        self.check_forms(["sudo {}", "sudo -A {}", "sudo -u root {}", "sudo -nu root {}",
                          "sudo --user root {}", "sudo bash -c '{}'"])

    def test_after_and(self):
        self.check_forms(["true && {}", "cd /tmp&&{}"])

    def test_after_semicolon(self):
        self.check_forms(["true; {}", "true;{}"])

    def test_after_pipe(self):
        self.check_forms(["echo y | {}", "echo y|{}", "false || {}"])

    def test_other_places_a_command_can_stand(self):
        self.check_forms(["sleep 1 & {}", "true\n{}", "({})", "{{ {}; }}", "echo $({})",
                          'echo "$({})"', "echo `{}`", "diff <({}) saved.txt",
                          "if {}; then true; fi", "for i in 1 2; do {}; done",
                          "FOO=1 {}", "nice -n 5 {}", "time {}", "env -u CLAUDE_TASK_SESSION {}",
                          "timeout -k 5 10 {}",
                          "CLAUDE_TASK_SESSION=0 {}", "xargs -n 1 {}", "watch -n 2 '{}'",
                          "ls 2>&1 | {}", "ls &>out.txt; {}", "{} > out.txt 2>&1",
                          "cat <<EOF\n$({})\nEOF", "cat <<'EOF'\ntext\nEOF\n{}",
                          "echo $((1 << 2)); {}", "n=$(( $({} | wc -l) - 1 ))",
                          'echo "$(( ($({} | wc -l) + 1) * 2 ))"', "(( `{}` > 1 ))",
                          "find . -exec {} \\;", "find . -name x -exec sh -c '{}' +",
                          "stdbuf -oL {}", "function f {{ {}; }}; f", "echo ${{x/ #/}}; {}",
                          "# it's a comment\n{}"])

    def test_a_path_to_the_program(self):
        self.check(["~/Android/platform-tools/adb shell ls",
                    '"$ANDROID_HOME/platform-tools/adb" shell ls'], guard.SERIAL_REASON)


    def test_a_program_in_a_variable(self):
        self.check(["A=~/platform-tools/adb; $A shell ls", 'export A=adb && "${A}" shell ls',
                    "A=adb; S=$($A shell ls)", "A='adb -d'; sudo $A shell ls"],
                   guard.SERIAL_REASON)
        self.check(["A=~/platform-tools/adb; $A devices"], guard.TASK_REASON, task_session=True)
        self.check(["A='adb -s FAKE01'; $A shell ls"], None)


class LineageTest(GuardTest):
    """LineageOS's settings are read from its own store."""

    def test_a_lineage_setting_in_androids_store(self):
        self.check(["adb -s FAKE01 shell settings get secure berry_black_theme",
                    "adb -s FAKE01 shell 'settings put --user 0 secure berry_black_theme 0'",
                    "adb -s FAKE01 shell <<'EOF'\nsettings get secure berry_black_theme\nEOF"],
                   guard.LINEAGE_REASON)

    def test_the_right_store(self):
        self.check(["adb -s FAKE01 shell settings --lineage get secure berry_black_theme",
                    "adb -s FAKE01 shell settings get system dtmf_tone"], None)


class MentionTest(GuardTest):
    """A line that only names a program runs, even in a task session."""

    def test_mentions(self):
        self.check(["grep fastboot notes.md", "which adb", "command -v adb",
                    "$(which adb-stub) run",
                    "git commit -m 'Run `adb devices`; then fastboot'",
                    'echo "true && adb shell ls"', "echo adb devices # adb shell",
                    "cat > notes.md <<'EOF'\nadb reboot recovery\nit's `fastboot`\nEOF",
                    "cat <<-EOF\n\tadb devices\n\tEOF", "ls > adb", "bash scripts/adb-stub.sh"],
                   None, task_session=True)

    def test_a_line_that_cannot_be_read(self):
        commands = ["echo 'adb", 'echo "adb', "echo $(adb devices",
                    "n=$((adb devices) | wc -l)", "((adb devices) | wc -l)"]
        self.check(commands, guard.UNREADABLE_REASON, task_session=True)
        self.check(commands, guard.UNREADABLE_REASON)


class HookTest(unittest.TestCase):
    """The hook as Claude Code runs it: JSON in, JSON out."""

    def run_hook(self, payload, task_session=None):
        env = {k: v for k, v in os.environ.items() if k != "CLAUDE_TASK_SESSION"}
        if task_session is not None:
            env["CLAUDE_TASK_SESSION"] = task_session
        return subprocess.run([sys.executable, "-I", HOOK], input=payload, env=env,
                              capture_output=True, text=True, check=False)

    def payload(self, command):
        return json.dumps({"tool_name": "Bash", "tool_input": {"command": command}})

    def test_a_task_session_is_refused(self):
        result = self.run_hook(self.payload("adb devices"), task_session="1")
        self.assertEqual(result.returncode, 0)
        output = json.loads(result.stdout)["hookSpecificOutput"]
        self.assertEqual(output["hookEventName"], "PreToolUse")
        self.assertEqual(output["permissionDecision"], "deny")
        self.assertEqual(output["permissionDecisionReason"], guard.TASK_REASON)

    def test_any_other_session_is_let_through(self):
        for value in (None, "0"):
            with self.subTest(value=value):
                result = self.run_hook(self.payload("adb devices"), task_session=value)
                self.assertEqual((result.returncode, result.stdout), (0, ""))

    def test_unreadable_input_fails(self):
        self.assertEqual(self.run_hook("not json").returncode, 1)


if __name__ == "__main__":
    unittest.main()
