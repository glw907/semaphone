import shutil
import unittest

from harness import (
    ADDON,
    APK,
    FONT,
    KEPT,
    LIST,
    THEME,
    UPDATE_SCRIPT,
    Phone,
    payload,
    snapshot,
    without_times,
    write,
)

STAGES = ("pre-backup", "backup", "post-backup", "pre-restore", "restore", "post-restore")


class Update(Phone):
    """LineageOS runs the script from the running build, with the new one mounted."""

    def setUp(self):
        super().setUp()
        self.install()
        (self.root / "product").symlink_to(self.partition("product"))
        self.new = self.root / "postinstall/product"
        self.make_build(self.new, self.root / "postinstall/system")
        self.start = snapshot(self.root)

    def run_stage(self, stage: str):
        return self.run_script(ADDON / "60-semaphone.sh", stage)

    def in_new(self, path: str):
        return self.new / path.removeprefix("/product/")

    def assert_restored(self) -> None:
        for path in (*payload(), LIST):
            if path != UPDATE_SCRIPT:
                with self.subTest(path):
                    copy, source = self.in_new(path), self.on_phone(path)
                    self.assertEqual(copy.read_bytes(), source.read_bytes())
                    self.assertEqual(copy.stat().st_mode, source.stat().st_mode)

    def assert_only_new_product_changed(self) -> None:
        for path, entry in snapshot(self.root).items():
            if entry != self.start.get(path):
                self.assertRegex(path, "^postinstall/product/")
        self.assertLessEqual(self.start.keys(), snapshot(self.root).keys())

    def assert_stops(self, reason: str) -> None:
        before = snapshot(self.root)
        done = self.run_stage("restore")
        self.assertEqual(done.returncode, 1)
        self.assertIn(reason, done.stderr)
        self.assertEqual(snapshot(self.root), before)

    def test_backup_then_restore_into_a_fresh_build(self):
        # The new build's font file has a line that the running one lacks.
        changed = self.in_new(FONT).read_text().replace("</fonts-", "<!-- new -->\n</fonts-")
        self.in_new(FONT).write_text(changed)
        for stage in STAGES:
            with self.subTest(stage):
                done = self.run_stage(stage)
                self.assertEqual((done.returncode, done.stderr), (0, ""))
        self.assert_restored()
        self.assertEqual(self.in_new(KEPT).read_text(), changed)
        self.assertIn("<!-- new -->", self.in_new(FONT).read_text())
        self.assertNotIn("GoogleSans", self.in_new(FONT).read_text())
        self.assert_only_new_product_changed()

    def test_restore_carries_the_theme_over(self):
        self.assertFalse(self.in_new(THEME).exists())
        self.assertEqual(self.run_stage("restore").returncode, 0)
        self.assertEqual(self.in_new(THEME).read_bytes(), payload()[THEME])
        self.assertTrue(self.in_new("/product/overlay/Other/Other.apk").is_file())

    def test_no_stage_but_restore_writes(self):
        for stage in STAGES:
            if stage != "restore":
                with self.subTest(stage):
                    self.assertEqual(self.run_stage(stage).returncode, 0)
                    self.assertEqual(snapshot(self.root), self.start)

    def test_restore_twice(self):
        self.run_stage("restore")
        first = without_times(snapshot(self.new))
        self.assertEqual(self.run_stage("restore").returncode, 0)
        self.assertEqual(without_times(snapshot(self.new)), first)

    def test_new_product_that_is_not_mounted(self):
        self.answers["MOUNTED"] = ""
        self.assert_stops("isn't mounted")

    def test_new_product_that_links_to_the_running_one(self):
        shutil.rmtree(self.new)
        self.new.symlink_to(self.root / "product")
        self.assert_stops("isn't mounted")

    def test_wrong_version(self):
        self.answers["VERSION"] = "23.2"
        self.assert_stops("isn't LineageOS 24")

    def test_too_little_space(self):
        self.stand_in("df")
        self.answers["FREE"] = "8"
        self.assert_stops("too full")

    def test_missing_font_file(self):
        self.in_new(FONT).unlink()
        self.assert_stops("font file is missing")

    def test_font_file_already_edited(self):
        shutil.copy(self.on_phone(FONT), self.in_new(FONT))
        self.assert_stops("something else edited the font file")

    def test_damaged_file_in_the_running_build(self):
        self.on_phone(APK).write_text("damaged")
        self.assert_stops("is damaged")

    def test_app_that_the_new_build_has(self):
        write(self.in_new(APK), "the build's")
        self.assert_stops("the new build has its own")

    def test_running_build_without_the_add_on(self):
        self.on_phone(LIST).unlink()
        self.assert_stops("isn't in the running build")

    def test_installed_list_that_is_damaged(self):
        whole = self.on_phone(LIST).read_text()
        font = next(line for line in whole.splitlines(True) if "zen_kaku.ttf" in line)
        theme = next(line for line in whole.splitlines(True) if THEME in line)
        overlay = f"{'0' * 64}  /product/overlay/Other/Other.apk\n"
        outside = f"{'0' * 64}  /product/etc/../../system/build.prop\n"
        for damaged, reason in (
            ("", "list is damaged"),
            (whole[:-20], "list is damaged"),
            (whole + outside, "list is damaged"),
            (whole + overlay, "list is damaged"),
            (whole.replace(theme, ""), "lacks SemaphoneTheme.apk"),
            (whole.replace(font, ""), "lacks zen_kaku.ttf"),
        ):
            with self.subTest(damaged[-80:]):
                self.on_phone(LIST).write_text(damaged)
                self.assert_stops(reason)

    def test_restore_that_is_cut_off(self):
        self.record(self.new)
        for _ in range(2):
            self.assertEqual(self.run_stage("restore").returncode, 0)
            self.assert_flushed()
        self.assertGreater(len(self.recorded()), len(payload()))
        for state in self.recorded():
            with self.subTest(state.name):
                self.assert_starts(state)

    def test_restore_after_another_add_on_was_installed(self):
        old_app = "/product/priv-app/Old/Old.apk"
        self.install({**payload(), old_app: b"old"})
        self.assertEqual(self.run_stage("restore").returncode, 0)
        self.assertTrue(self.in_new(old_app).exists())
        self.install()
        self.assertEqual(self.run_stage("restore").returncode, 0)
        self.assertFalse(self.in_new(old_app).parent.exists())
        self.assert_restored()

    def test_copy_that_fails_halfway(self):
        self.stand_in("cp")
        self.assertEqual(self.run_stage("restore").returncode, 0)
        total = len(self.calls("cp"))
        shutil.rmtree(self.new)
        self.make_build(self.new, self.root / "postinstall/system")
        self.start = snapshot(self.root)
        for count in range(1, total + 1):
            with self.subTest(copy=count):
                self.answers["FAIL_COPY"] = str(count)
                self.assertEqual(self.run_stage("restore").returncode, 1)
                self.assertEqual(snapshot(self.root), self.start)


if __name__ == "__main__":
    unittest.main()
