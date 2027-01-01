import re
import unittest
from pathlib import Path

from harness import ADDON, SCRIPTS, Phone, payload

FUNCTION = re.compile(r"^(\w+)\(\) \{\n.*?^\}\n", re.MULTILINE | re.DOTALL)


def forbidden(text: str) -> list[str]:
    """List what failed in recovery or on a phone, wherever a script holds it."""
    code = re.sub(r"^\s*#.*", "", text, flags=re.MULTILINE)
    return re.findall(r"<<|/sbin\b", code)


class Scripts(Phone):
    def test_scripts_hold_nothing_forbidden(self):
        for name in SCRIPTS:
            with self.subTest(name):
                self.assertEqual(forbidden((ADDON / name).read_text()), [])

    def test_here_document_or_sbin_is_found(self):
        for name in SCRIPTS:
            for line in ("cat <<END\nhi\nEND\n", "/sbin/ls /\n", "PATH=/system/sbin\n"):
                with self.subTest(name=name, line=line):
                    self.assertEqual(len(forbidden((ADDON / name).read_text() + line)), 1)

    def with_awk(self, name: str) -> Path:
        copy = self.folder / name
        text = (ADDON / name).read_text()
        copy.write_text(text.replace("\nset -u\n", "\nset -u\nawk 'BEGIN { exit }'\n"))
        self.assertNotEqual(copy.read_text(), text)
        return copy

    def test_awk_fails_a_run(self):
        with self.assertRaisesRegex(AssertionError, "awk"):
            self.sideload(self.make_zip(payload()), self.with_awk("update-binary"))
        with self.assertRaisesRegex(AssertionError, "awk"):
            self.run_script(self.with_awk("60-semaphone.sh"), "backup")
        with self.assertRaisesRegex(AssertionError, "awk"):
            self.run_script(self.with_awk("font-edit.sh"), "in", "out")

    def test_installer_wants_each_font_the_edit_names(self):
        named = re.findall(r"^\w+=(\w+\.ttf)$", (ADDON / "font-edit.sh").read_text(), re.MULTILINE)
        listed = re.search(r'^FONTS="([^"]*)"', (ADDON / "update-binary").read_text(), re.MULTILINE)
        self.assertEqual({f"/product/fonts/{name}" for name in named}, set(listed[1].split()))

    def test_shared_paths_are_the_same(self):
        mine, theirs = (
            dict(re.findall(r'^([A-Z_]+)=("[^"]*"|\S+)$', (ADDON / name).read_text(), re.MULTILINE))
            for name in ("update-binary", "60-semaphone.sh")
        )
        del mine["LABEL"]
        self.assertIn("REQUIRED", mine)
        self.assertEqual(mine, theirs)

    def test_shared_functions_are_the_same(self):
        mine, theirs = (
            {match[1]: match[0] for match in FUNCTION.finditer((ADDON / name).read_text())}
            for name in ("update-binary", "60-semaphone.sh")
        )
        shared = (mine.keys() & theirs.keys()) - {"fail", "place", "put"}
        self.assertLessEqual({"take_out", "edit_font", "check_font", "has_room"}, shared)
        for name in shared:
            with self.subTest(name):
                self.assertEqual(mine[name], theirs[name])


if __name__ == "__main__":
    unittest.main()
