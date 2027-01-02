import os
import subprocess
import tempfile
import unittest
from pathlib import Path

SCRIPT = Path(__file__).parents[1] / "lineage-source.sh"
REPO = "android_made_up"


class LineageSource(unittest.TestCase):
    """Runs the script against a stand-in for GitHub in a temporary folder."""

    def setUp(self) -> None:
        folder = tempfile.TemporaryDirectory()
        self.addCleanup(folder.cleanup)
        self.github = Path(folder.name) / "github"
        self.copies = Path(folder.name) / "copies"
        self.copy = self.copies / REPO
        self.env = {
            **os.environ,
            "LINEAGE_SOURCE_DIR": str(self.copies),
            "GIT_CONFIG_GLOBAL": "/dev/null",
            "GIT_CONFIG_COUNT": "1",
            "GIT_CONFIG_KEY_0": f"url.{self.github}/.insteadOf",
            "GIT_CONFIG_VALUE_0": "https://github.com/LineageOS/",
        }
        self.git("init", "-q", "-b", "lineage-24.0", str(self.github / REPO))
        self.publish("first")

    def git(self, *args: str) -> None:
        name = ["-c", "user.name=Made Up", "-c", "user.email=made-up@example.com"]
        subprocess.run(["git", *name, *args], check=True, env=self.env)

    def publish(self, text: str) -> None:
        theirs = self.github / REPO
        (theirs / "Call.java").write_text(text)
        self.git("-C", str(theirs), "add", "Call.java")
        self.git("-C", str(theirs), "commit", "-q", "-m", text)

    def update(self, *repos: str, script: Path = SCRIPT) -> tuple[int, str]:
        command = ["bash", str(script), *repos]
        done = subprocess.run(command, check=False, capture_output=True, text=True, env=self.env)
        return done.returncode, done.stdout + done.stderr

    def copied(self) -> str:
        return (self.copy / "Call.java").read_text()

    def test_a_named_repo_is_copied_and_then_updated(self) -> None:
        self.assertEqual(self.update(REPO)[0], 0)
        self.assertEqual(self.copied(), "first")
        (self.copy / "Call.java").write_text("changed by hand")
        self.publish("second")
        self.assertEqual(self.update(REPO)[0], 0)
        self.assertEqual(self.copied(), "second")

    def test_the_list_skips_a_repo_updated_in_the_last_day(self) -> None:
        listed = self.copies.parent / "listed.sh"
        before, rest = SCRIPT.read_text().split("repos=(\n", 1)
        listed.write_text(f"{before}repos=(\n  {REPO}\n){rest.split(chr(10) + ')', 1)[1]}")
        self.assertEqual(self.update(script=listed)[0], 0)
        self.publish("second")
        self.assertEqual(self.update(script=listed)[0], 0)
        self.assertEqual(self.copied(), "first")
        os.utime(self.copy / ".git/lineage-source", (0, 0))
        self.assertEqual(self.update(script=listed)[0], 0)
        self.assertEqual(self.copied(), "second")

    def test_a_repo_that_cannot_be_fetched_fails_and_keeps_the_copy(self) -> None:
        self.update(REPO)
        (self.github / REPO).rename(self.github / "gone")
        status, output = self.update(REPO)
        self.assertEqual(status, 1)
        self.assertIn(f"{REPO} wasn't updated", output)
        self.assertEqual(self.copied(), "first")

    def test_a_name_that_is_not_a_repo_is_refused(self) -> None:
        status, output = self.update("../elsewhere")
        self.assertEqual(status, 1)
        self.assertIn("isn't a LineageOS repo name", output)


if __name__ == "__main__":
    unittest.main()
