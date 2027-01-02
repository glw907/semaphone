"""Tests for check-parts-note.sh, each in a made-up repo."""

import pathlib
import subprocess
import tempfile
import unittest

SCRIPT = pathlib.Path(__file__).parents[1] / "check-parts-note.sh"
APP = "apps/clock/src/main/kotlin/Clock.kt"


class PartsNote(unittest.TestCase):
    """What passes and what the check refuses."""

    def setUp(self):
        folder = tempfile.TemporaryDirectory()
        self.addCleanup(folder.cleanup)
        self.repo = pathlib.Path(folder.name)
        self.git("init", "-q", "-b", "main")
        self.commit("README.md", "Start")
        self.git("tag", "base")

    def git(self, *words):
        """Run git in the made-up repo, with a made-up author."""
        who = ("-c", "user.name=Test", "-c", "user.email=test@example.com")
        quiet = ("-c", "commit.gpgsign=false", "-c", "core.hooksPath=/dev/null")
        subprocess.run(["git", *who, *quiet, *words], cwd=self.repo, check=True)

    def commit(self, path, message):
        """Change one file and commit it with the message."""
        file = self.repo / path
        file.parent.mkdir(parents=True, exist_ok=True)
        with file.open("a") as out:
            out.write("line\n")
        self.git("add", path)
        self.git("commit", "-q", "-m", message)

    def check(self):
        """Return the script's exit code for the commits since the tag."""
        words = ["bash", str(SCRIPT), "base"]
        result = subprocess.run(words, cwd=self.repo, check=False, capture_output=True)
        return result.returncode

    def test_nothing_changed(self):
        self.assertEqual(self.check(), 0)

    def test_app_without_a_note(self):
        self.commit(APP, "Add a clock")
        self.assertEqual(self.check(), 1)

    def test_empty_note(self):
        self.commit(APP, "Add a clock\n\nParts:\nReviewed-by: Test")
        self.assertEqual(self.check(), 1)

    def test_note_beside_another_trailer(self):
        self.commit(APP, "Add a clock\n\nParts: nothing found\nReviewed-by: Test")
        self.assertEqual(self.check(), 0)

    def test_note_in_a_later_commit(self):
        self.commit(APP, "Add a clock")
        self.commit("README.md", "Describe it\n\nParts: the list lacks a time column")
        self.assertEqual(self.check(), 0)

    def test_files_that_are_not_an_app(self):
        for part in ("design", "catalog", "probe"):
            self.commit(f"apps/{part}/src/main/kotlin/A.kt", "Change it")
        self.commit("apps/clock/src/test/kotlin/A.kt", "Test it")
        self.assertEqual(self.check(), 0)


if __name__ == "__main__":
    unittest.main()
