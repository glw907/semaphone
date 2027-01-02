import subprocess
import sys
import tempfile
import unittest
from pathlib import Path

SCRIPT = Path(__file__).parents[1] / "check_parts.py"
FIXTURES = Path(__file__).parent / "fixtures/parts"
COLOR = "not from the shared parts: androidx.compose.ui.graphics.Color"


def check(folder: Path | str, *args: str) -> tuple[int, list[str], str]:
    done = subprocess.run(
        [sys.executable, SCRIPT, folder, *args],
        cwd=FIXTURES, check=False, capture_output=True, text=True,
    )
    return done.returncode, done.stdout.splitlines(), done.stderr


class Refused(unittest.TestCase):
    """Each bad file breaks one rule, on the line that the test names."""

    @classmethod
    def setUpClass(cls):
        cls.status, cls.hits, _ = check("refused")

    def refuses(self, name: str, line: int, found: str) -> None:
        path = f"refused/app/src/main/{name}.kt"
        self.assertEqual(self.status, 1)
        self.assertEqual(
            [hit for hit in self.hits if hit.startswith(f"{path}:")],
            [f"{path}:{line}: not from the shared parts: {found}"],
        )

    def test_every_bad_file_is_named(self):
        names = {path.stem for path in (FIXTURES / "refused").rglob("*.kt")}
        self.assertEqual({Path(hit.split(":")[0]).stem for hit in self.hits}, names)

    def test_compose(self):
        self.refuses("Compose", 3, "androidx.compose.foundation.layout.Column")

    def test_compose_material(self):
        self.refuses("Material", 3, "androidx.compose.material3.Text")

    def test_compose_ui_beside_the_allowed_names(self):
        self.refuses("UnitNextToAllowed", 3, "androidx.compose.ui.unit.dp")

    def test_widget(self):
        self.refuses("Widget", 3, "android.widget.TextView")

    def test_webkit(self):
        self.refuses("WebKit", 3, "android.webkit.WebView")

    def test_alert_dialog(self):
        self.refuses("AlertDialog", 3, "android.app.AlertDialog")

    def test_dialog(self):
        self.refuses("Dialog", 3, "android.app.Dialog")

    def test_google_material(self):
        self.refuses("GoogleMaterial", 3, "com.google.android.material.button.MaterialButton")

    def test_appcompat(self):
        self.refuses("AppCompat", 3, "androidx.appcompat.app.AppCompatActivity")

    def test_navigation_ui(self):
        self.refuses("Navigation", 3, "androidx.navigation3.ui.NavDisplay")

    def test_back_handler(self):
        self.refuses("BackHandler", 3, "androidx.activity.compose.BackHandler")

    def test_predictive_back_handler(self):
        self.refuses("PredictiveBackHandler", 3, "androidx.activity.compose.PredictiveBackHandler")

    def test_import_under_an_alias(self):
        self.refuses("Alias", 3, "androidx.compose.ui.graphics.Color")

    def test_name_written_in_full(self):
        self.refuses("InFull", 3, "androidx.compose.ui.graphics.Color.Black")

    def test_name_inside_a_refused_one_written_in_full(self):
        self.refuses("InFullNested", 3, "android.app.AlertDialog.Builder")

    def test_star_import_of_a_refused_package(self):
        self.refuses("Star", 3, "androidx.compose.ui.*")

    def test_star_import_that_covers_one_refused_name(self):
        self.refuses("StarOverOneName", 3, "androidx.activity.compose.*")

    def test_name_broken_by_lines_a_comment_and_backticks(self):
        self.refuses("BrokenName", 3, "androidx.compose.ui.graphics.Color.Black")

    def test_code_inside_a_string(self):
        self.refuses("InString", 3, "androidx.compose.ui.graphics.Color.Black")

    def test_code_after_quotes_that_hold_comment_marks(self):
        self.refuses("AfterString", 5, "androidx.compose.ui.graphics.Color.Black")

    def test_code_inside_a_string_with_two_dollars(self):
        self.refuses("InDollarString", 3, "androidx.compose.ui.graphics.Color.Black")

    def test_code_after_strings_with_two_dollars(self):
        self.refuses("AfterDollarString", 5, "androidx.compose.ui.graphics.Color.Black")

    def test_backtick_right_after_a_keyword(self):
        self.refuses("BacktickAfterKeyword", 3, "android.app.Dialog")

    def test_file_in_a_package_that_holds_a_refused_name(self):
        self.refuses("OwnPackage", 1, "android.app")

    def test_code_after_a_comment_inside_a_comment(self):
        self.refuses("AfterComment", 3, "androidx.compose.ui.graphics.Color.Black")


class Passes(unittest.TestCase):
    def test_allowed_names_comments_strings_tests_and_design(self):
        self.assertEqual(check("allowed"), (0, [], ""))

    def test_exempt_file(self):
        self.assertEqual(check("exempt"), (0, [], ""))


class BadExemptions(unittest.TestCase):
    def refuses(self, case: str, *hits: str) -> None:
        self.assertEqual(
            check(case), (1, [f"{case}/app/parts-exempt.txt:{hit}" for hit in hits], "")
        )

    def test_missing_file(self):
        self.refuses("exempt-missing", "1: no such file under src/main: src/main/Gone.kt")

    def test_file_that_would_pass(self):
        self.refuses(
            "exempt-passes", "1: passes now, so take it off the list: src/main/Good.kt"
        )

    def test_file_named_twice(self):
        self.refuses("exempt-twice", "2: named twice: src/main/Bad.kt")

    def test_blank_line(self):
        self.refuses("exempt-blank", "1: no such file under src/main: ")

    def test_file_of_another_module(self):
        path = "../other/src/main/Bad.kt"
        status, hits, _ = check("exempt-elsewhere")
        self.assertEqual(status, 1)
        self.assertEqual(
            hits,
            [
                f"exempt-elsewhere/app/parts-exempt.txt:1: no such file under src/main: {path}",
                f"exempt-elsewhere/other/src/main/Bad.kt:3: {COLOR}",
            ],
        )

    def test_module_with_no_source(self):
        self.refuses("exempt-no-source", "1: no such file under src/main: src/main/Gone.kt")

    def test_any_list_fails_with_no_exemptions(self):
        status, hits, _ = check("exempt", "--no-exemptions")
        self.assertEqual(status, 1)
        self.assertEqual(
            hits,
            [
                "exempt/app/parts-exempt.txt: no file may be exempt",
                f"exempt/app/src/main/Bad.kt:3: {COLOR}",
            ],
        )

    def test_empty_list_fails_with_no_exemptions(self):
        status, hits, _ = check("exempt-empty", "--no-exemptions")
        self.assertEqual(
            (status, hits), (1, ["exempt-empty/app/parts-exempt.txt: no file may be exempt"])
        )


class CannotRun(unittest.TestCase):
    def test_missing_folder(self):
        status, hits, error = check("absent")
        self.assertEqual((status, hits), (2, []))
        self.assertIn("no app code under absent", error)

    def test_undecodable_file(self):
        with tempfile.TemporaryDirectory() as folder:
            source = Path(folder) / "app/src/main"
            source.mkdir(parents=True)
            (source / "Bad.kt").write_bytes(b"val a = \xff")
            self.assertEqual(check(folder)[:2], (2, []))


if __name__ == "__main__":
    unittest.main()
