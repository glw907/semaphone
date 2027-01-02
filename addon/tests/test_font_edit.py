import re
import unittest
from xml.etree import ElementTree

from harness import ADDON, FONT_FILE, SANS_SERIF, Phone

FONT_LINE = re.compile(r"<font[\s>]")
END = "</fonts-modification>\n"


def family(name: str, *lines: str) -> str:
    return "\n".join(
        (f'    <family customizationType="x" name="{name}">', *lines, "    </family>\n")
    )


def before_end(text: str, added: str) -> str:
    """Put text on new lines just before a font file's closing tag."""
    return text.replace(END, added + END)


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

    def refused(self, text: str, reason: str) -> None:
        status, out, problem = self.edit(text)
        self.assertEqual((status, out), (1, None))
        self.assertIn(reason, problem)

    def test_only_font_lines_change_and_each_names_our_font(self):
        before = FONT_FILE.splitlines()
        after = self.edited(FONT_FILE).replace(SANS_SERIF, "").splitlines()
        fonts = 0
        for old, new in zip(before, after, strict=True):
            if FONT_LINE.search(old):
                fonts += 1
                self.assertEqual(new, old.replace("GoogleSansFlex-Regular", "shippori_mincho"))
            else:
                self.assertEqual(new, old)
        self.assertEqual(fonts, 2)

    def test_sans_serif_and_its_five_weights_are_added_once_at_the_end(self):
        edited = self.edited(FONT_FILE)
        self.assertTrue(edited.endswith("    </family>\n" + SANS_SERIF + END))
        self.assertEqual(edited.count("sans-serif"), 1)
        root = ElementTree.fromstring(edited.encode())
        (added,) = root.iterfind("family[@name='sans-serif']")
        self.assertEqual(
            [(font.get("weight"), font.get("style"), font.text) for font in added],
            [
                ("300", "normal", "zen_kaku.ttf"),
                ("400", "normal", "zen_kaku_medium.ttf"),
                ("700", "normal", "zen_kaku_black.ttf"),
                ("500", "normal", "zen_kaku_bold.ttf"),
                ("900", "normal", "zen_kaku_black.ttf"),
            ],
        )

    def test_second_run_exits_3(self):
        self.assertEqual(self.edit(self.edited(FONT_FILE)), (3, None, ""))

    def test_file_an_earlier_addon_edited_exits_1(self):
        earlier = self.edited(FONT_FILE).replace(SANS_SERIF, "")
        self.refused(earlier, "an earlier add-on edited")

    def test_any_other_sans_serif_exits_1(self):
        edited = self.edited(FONT_FILE)
        for other in (
            family("sans-serif", "<font>Roboto.ttf</font>"),
            '    <family-list name="sans-serif">\n    </family-list>\n',
            '    <alias name="sans-serif" to="google-sans"/>\n',
            "    <alias to='google-sans' name = 'sans-serif'/>\n",
            '    <family customizationType="x"\n        name="sans-serif">\n    </family>\n',
            '    <family name=\n        "sans-serif">\n    </family>\n',
            SANS_SERIF,
        ):
            with self.subTest(other):
                self.refused(before_end(FONT_FILE, other), "a sans-serif family is already in")
                for text in (
                    before_end(edited, other),
                    edited.replace(SANS_SERIF, other * 2),
                ):
                    self.refused(text, "an earlier add-on edited")

    def test_our_sans_serif_changed_exits_1(self):
        edited = self.edited(FONT_FILE)
        lines = SANS_SERIF.splitlines(True)
        for changed in (
            SANS_SERIF.replace('"300"', '"200"'),
            SANS_SERIF.replace("zen_kaku_bold", "zen_kaku_black"),
            "".join((*lines[:3], lines[4], lines[3], *lines[5:])),
            *("".join(lines[:at] + lines[at + 1 :]) for at in range(len(lines))),
            SANS_SERIF + "    <!-- new -->\n",
        ):
            with self.subTest(changed):
                self.assertNotEqual(changed, SANS_SERIF)
                self.refused(edited.replace(SANS_SERIF, changed), "an earlier add-on edited")

    def test_names_that_only_look_like_sans_serif_are_no_bar(self):
        others = (
            family("sans-serif-condensed", "<font>Roboto.ttf</font>")
            + '    <alias name="made-up" to="sans-serif" weight="400"/>\n'
            + '    <family name="made-up-two" fallback="sans-serif">\n    </family>\n'
        )
        edited = self.edited(before_end(FONT_FILE, others))
        self.assertTrue(edited.endswith(others + SANS_SERIF + END))
        self.assertEqual(self.edit(edited), (3, None, ""))

    def test_no_closing_tag_on_a_line_by_itself_exits_1(self):
        for end in (
            "",
            "    </family></fonts-modification>\n",
            "  " + END,
            END * 2,
            f"<!--\n{END}{END}",
        ):
            with self.subTest(end):
                self.refused(FONT_FILE.replace(END, end), "no closing tag")

    def test_no_known_family_exits_1(self):
        for text in ("", "<fonts/>\n", family("roboto", "<font>Roboto.ttf</font>")):
            with self.subTest(text):
                self.refused(text, "no font family it knows")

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
                    self.assertEqual(
                        self.edited(text + END),
                        text.replace("Google.ttf", f"{font}.ttf") + SANS_SERIF + END,
                    )

    def test_other_families_stay(self):
        other = family("roboto-clock", "<font>Roboto.ttf</font>")
        alias = '    <alias name="variable-old" to="google-sans"/>\n    <font>Loose.ttf</font>\n'
        text = other + family("google-sans", "<font>Google.ttf</font>") + alias + other
        self.assertEqual(
            self.edited(text + END),
            text.replace("Google.ttf", "zen_kaku.ttf") + SANS_SERIF + END,
        )

    def test_font_line_it_cannot_read_exits_1(self):
        text = family("google-sans", "<font>", "Google.ttf</font>") + END
        self.refused(text, "a font line it can't read")

    def test_output_cut_short_exits_1(self):
        self.stand_in("sed")
        self.refused(FONT_FILE, "can't write")

    def test_edit_that_stops_early_exits_1(self):
        self.stand_in("sed")
        self.answers["BREAK_SED"] = r"shippori_mincho.ttf\1"
        for lines, status in (("0", "1"), ("4", "1"), ("0", "0"), ("4", "0")):
            with self.subTest(lines=lines, status=status):
                self.answers |= {"SED_LINES": lines, "SED_STATUS": status}
                self.refused(FONT_FILE, "can't write")

    def test_failed_search_for_another_sans_serif_exits_1(self):
        self.stand_in("sed")
        self.answers["BREAK_SED"] = "fallback)="
        self.refused(before_end(FONT_FILE, SANS_SERIF), "can't look for a sans-serif family")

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
