import os
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path

SCRIPT = Path(__file__).parents[1] / "scan.py"

# Made-up terms, on lines 2, 4, and 5. Line 3 is blank.
TERMS = "# a comment\nZebulon Quux\n\nEXAMPLE0001\na.b\n"


class Scan(unittest.TestCase):
    def setUp(self):
        folder = tempfile.TemporaryDirectory()
        self.addCleanup(folder.cleanup)
        self.terms = Path(folder.name) / "terms.txt"
        self.terms.write_text(TERMS)
        self.repo = Path(folder.name) / "repo"
        self.repo.mkdir()
        # A git hook sets GIT_DIR and others, which would point at the real repo.
        self.env = {k: v for k, v in os.environ.items() if not k.startswith("GIT_")}
        self.env |= {"GIT_CONFIG_GLOBAL": os.devnull, "GIT_CONFIG_NOSYSTEM": "1"}
        self.git("init", "-q")
        self.commit("A clean message")

    def git(self, *args: str) -> str:
        return subprocess.run(
            ["git", "-c", "user.name=Test", "-c", "user.email=test@example.com", *args],
            cwd=self.repo, env=self.env, check=True, capture_output=True, text=True,
        ).stdout.strip()

    def commit(self, message: str) -> str:
        self.git("commit", "-q", "--allow-empty", "-m", message)
        return self.git("rev-parse", "HEAD")

    def track(self, name: str, data: bytes) -> None:
        (self.repo / name).write_bytes(data)
        self.git("add", "--", name)

    def scan(self, *args: str, stdin: bytes = b"", cwd: Path | None = None) -> tuple[int, str]:
        done = subprocess.run(
            [sys.executable, SCRIPT, "--terms", self.terms, *args],
            cwd=cwd or self.repo, env=self.env, input=stdin,
            check=False, capture_output=True,
        )
        self.stderr = done.stderr.decode()
        shown = (done.stdout + done.stderr).decode().lower()
        for term in ("zebulon", "quux", "example0001"):
            self.assertNotIn(term, shown, "a term was printed")
        return done.returncode, done.stdout.decode()

    def test_clean_repo_prints_nothing(self):
        self.track("notes.md", b"nothing here, and axb isn't a term\n")
        self.assertEqual(self.scan(), (0, ""))

    def test_term_in_a_file(self):
        self.track("notes.md", b"one\nabout zebulon QUUX's phone\nexample0001 a.b\n")
        self.assertEqual(
            self.scan(), (1, "notes.md:2: term 2\nnotes.md:3: term 4\nnotes.md:3: term 5\n")
        )

    def test_term_in_a_binary_file(self):
        self.track("picture.png", b"\x89PNG\xff\x00EXAMPLE0001\xfe")
        self.assertEqual(self.scan(), (1, "picture.png:1: term 4\n"))

    def test_untracked_file_is_not_read(self):
        (self.repo / "notes.md").write_text("EXAMPLE0001")
        self.assertEqual(self.scan(), (0, ""))

    def test_whole_repo_is_read_from_a_subfolder(self):
        self.track("notes.md", b"EXAMPLE0001")
        (self.repo / "sub").mkdir()
        self.assertEqual(self.scan(cwd=self.repo / "sub"), (1, "notes.md:1: term 4\n"))

    def test_term_in_a_file_name_is_hidden(self):
        self.track("Example0001.md", b"a.b\n")
        self.assertEqual(self.scan(), (1, "[term 4].md:0: term 4\n[term 4].md:1: term 5\n"))

    def test_term_that_holds_a_shorter_term_is_hidden_whole(self):
        self.terms.write_text("Quux\nZebulon Quux\n")
        self.track("Zebulon Quux.md", b"")
        self.assertEqual(self.scan(), (1, "[term 2].md:0: term 1\n[term 2].md:0: term 2\n"))

    @unittest.skipIf(os.geteuid() == 0, "root can read any file")
    def test_term_in_an_unreadable_files_name_is_hidden(self):
        self.track("Example0001.md", b"")
        (self.repo / "Example0001.md").chmod(0)
        self.assertEqual(self.scan(), (2, "[term 4].md:0: term 4\n"))
        self.assertIn("[term 4].md: Permission denied", self.stderr)

    def test_term_in_a_missing_text_files_name_is_hidden(self):
        self.assertEqual(self.scan("--text", "example0001.md"), (2, ""))
        self.assertIn("[term 4].md", self.stderr)

    def test_link_is_read_as_its_target_path(self):
        (self.repo / "link").symlink_to("/nowhere/example0001")
        self.git("add", "link")
        self.assertEqual(self.scan(), (1, "link:1: term 4\n"))

    def test_term_in_a_commit_message(self):
        commit = self.commit("Fix a crash\n\nSeen on Zebulon Quux's phone")
        self.commit("A later clean message")
        self.assertEqual(self.scan(), (1, f"commit {commit}:3: term 2\n"))

    def test_text_reads_that_file_and_nothing_else(self):
        self.track("notes.md", b"EXAMPLE0001")
        body = self.repo / "body.md"
        body.write_text("clean\n")
        self.assertEqual(self.scan("--text", "body.md"), (0, ""))
        body.write_text("clean\nserial example0001\n")
        self.assertEqual(self.scan("--text", "body.md"), (1, "body.md:2: term 4\n"))

    def test_text_reads_standard_input(self):
        self.assertEqual(self.scan("--text", "-", stdin=b"x\nzebulon quux"), (1, "-:2: term 2\n"))

    def test_missing_text_file_is_an_error(self):
        self.assertEqual(self.scan("--text", "absent.md"), (2, ""))

    def test_missing_terms_file_is_an_error(self):
        self.terms.unlink()
        self.assertEqual(self.scan(), (2, ""))
        self.assertIn("can't read the terms file", self.stderr)

    def test_terms_file_with_no_term_is_an_error(self):
        for text in ("", "# only a comment\n\n"):
            with self.subTest(text):
                self.terms.write_text(text)
                self.assertEqual(self.scan(), (2, ""))

    def test_undecodable_terms_file_does_not_show_its_bytes(self):
        self.terms.write_bytes(b"EXAMPLE0001\xff\n")
        self.assertEqual(self.scan(), (2, ""))


if __name__ == "__main__":
    unittest.main()
