import re
import unittest

from harness import ADDON, FONT_FILE, Phone

FONT_LINE = re.compile(r"<font[\s>]")


def family(name: str, *lines: str) -> str:
    return "\n".join(
        (f'    <family customizationType="x" name="{name}">', *lines, "    </family>\n")
    )


class FontEdit(Phone):
    def edit(self, text: str) -> tuple[int, str | None, str]:
        """Return the exit status, what OUT holds or None, and standard error."""
        source, target = self.folder / "in.xml", self.folder / "out.xml"
        source.write_text(text)
        target.unlink(missing_ok=True)
        done = self.run_script(ADDON / "font-edit.sh", source, target)
        self.assertEqual(source.read_text(), text)
        return done.returncode, target.read_text() if target.exists() else None, done.stderr

    def edited(self, text: str) -> str:
        status, out, problem = self.edit(text)
        self.assertEqual((status, problem), (0, ""))
        return out

    def test_only_font_lines_change_and_each_names_our_font(self):
        before, after = FONT_FILE.splitlines(), self.edited(FONT_FILE).splitlines()
        self.assertEqual(len(before), len(after))
        fonts = 0
        for old, new in zip(before, after, strict=True):
            if FONT_LINE.search(old):
                fonts += 1
                self.assertEqual(new, old.replace("GoogleSansFlex-Regular", "shippori_mincho"))
            else:
                self.assertEqual(new, old)
        self.assertEqual(fonts, 2)

    def test_second_run_exits_3(self):
        self.assertEqual(self.edit(self.edited(FONT_FILE)), (3, None, ""))

    def test_no_known_family_exits_1(self):
        for text in ("", "<fonts/>\n", family("roboto", "<font>Roboto.ttf</font>")):
            with self.subTest(text):
                status, out, problem = self.edit(text)
                self.assertEqual((status, out), (1, None))
                self.assertIn("no font family it knows", problem)

    def test_family_and_weight_pick_the_font(self):
        for name, weight, font in (
            ("google-sans", "400", "zen_kaku"),
            ("google-sans-text", "499", "zen_kaku"),
            ("google-sans-text", "500", "zen_kaku_medium"),
            ("google-sans-flex", "1000", "zen_kaku_medium"),
            ("variable-body-large", "400", "zen_kaku"),
            ("variable-title-large-emphasized", "700", "zen_kaku_medium"),
            ("variable-display-small-emphasized", "700", "shippori_mincho"),
            ("variable-headline-large", "400", "shippori_mincho"),
            ("google-sans-flex-clock", "700", "shippori_mincho"),
        ):
            with self.subTest(name=name, weight=weight):
                line = f'<font weight="{weight}" style="normal">Google.ttf{{}}'
                for end in ("", "</font>"):
                    text = family(name, line.format(end))
                    self.assertEqual(self.edited(text), text.replace("Google.ttf", f"{font}.ttf"))

    def test_other_families_stay(self):
        other = family("roboto-clock", "<font>Roboto.ttf</font>")
        alias = '    <alias name="variable-old" to="google-sans"/>\n    <font>Loose.ttf</font>\n'
        text = other + family("google-sans", "<font>Google.ttf</font>") + alias + other
        self.assertEqual(self.edited(text), text.replace("Google.ttf", "zen_kaku.ttf"))

    def test_font_line_it_cannot_read_exits_1(self):
        status, out, problem = self.edit(family("google-sans", "<font>", "Google.ttf</font>"))
        self.assertEqual((status, out), (1, None))
        self.assertIn("can't read", problem)

    def test_output_cut_short_exits_1(self):
        self.stand_in("sed")
        status, out, problem = self.edit(FONT_FILE)
        self.assertEqual((status, out), (1, None))
        self.assertIn("can't write", problem)

    def test_missing_input_exits_1(self):
        done = self.run_script(ADDON / "font-edit.sh", self.folder / "none", self.folder / "out")
        self.assertEqual(done.returncode, 1)

    def test_same_file_for_both_exits_1(self):
        path = self.folder / "in.xml"
        path.write_text(FONT_FILE)
        self.assertEqual(self.run_script(ADDON / "font-edit.sh", path, path).returncode, 1)
        self.assertEqual(path.read_text(), FONT_FILE)


if __name__ == "__main__":
    unittest.main()
