import subprocess
import tempfile
import unittest
from pathlib import Path

SCRIPT = Path(__file__).parents[1] / "check-records.sh"
LONG = Path(__file__).parent / "fixtures/long-record"

GOOD = """# 1. A made-up record

## Status

Accepted

## Context

The plainest
option is to have none.

## Decision

Keep one.

## Consequences

Holding it costs a file. Undoing it means deleting that file.
"""


def check(folder: Path) -> tuple[int, list[str]]:
    done = subprocess.run(["bash", SCRIPT, folder], check=False, capture_output=True, text=True)
    return done.returncode, done.stderr.splitlines()


class CheckRecords(unittest.TestCase):
    def check_text(self, text: str) -> tuple[int, list[str]]:
        with tempfile.TemporaryDirectory() as folder:
            (Path(folder) / "0001-made-up.md").write_text(text)
            return check(Path(folder))

    def assert_one_problem(self, text: str, words: str) -> None:
        status, problems = self.check_text(text)
        self.assertEqual((status, len(problems)), (1, 1), problems)
        self.assertIn(words, problems[0])

    def test_good_record_passes(self):
        self.assertEqual(self.check_text(GOOD), (0, []))

    def test_each_allowed_status_passes(self):
        for status in ("Proposed", "Superseded by 0002"):
            with self.subTest(status):
                self.assertEqual(self.check_text(GOOD.replace("Accepted", status)), (0, []))

    def test_other_status_fails(self):
        for status in ("Rejected", "Superseded by", "Accepted later"):
            with self.subTest(status):
                self.assert_one_problem(GOOD.replace("Accepted", status), "status")

    def test_200_words_pass_and_201_fail(self):
        filler = " word" * (200 - len(GOOD.split()))
        self.assertEqual(self.check_text(GOOD + filler), (0, []))
        self.assert_one_problem(GOOD + filler + " word", "201 words")

    def test_fixture_of_201_words_fails(self):
        status, problems = check(LONG)
        self.assertEqual((status, len(problems)), (1, 1), problems)
        self.assertIn("201 words", problems[0])

    def test_headings_out_of_order_fail(self):
        swapped = GOOD.replace("## Context", "## X").replace("## Decision", "## Context")
        self.assert_one_problem(swapped.replace("## X", "## Decision"), "headings")

    def test_each_phrase_is_required(self):
        for phrase in ("The plainest\noption", "Holding it costs", "Undoing it"):
            with self.subTest(phrase):
                self.assert_one_problem(GOOD.replace(phrase, "Text"), " ".join(phrase.split()))

    def test_empty_folder_fails(self):
        with tempfile.TemporaryDirectory() as folder:
            self.assertEqual(check(Path(folder))[0], 1)


if __name__ == "__main__":
    unittest.main()
