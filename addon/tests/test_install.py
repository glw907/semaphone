import hashlib
import shutil
import unittest

from harness import (
    ALLOWLIST,
    APK,
    FONT,
    FONT_EDIT,
    KEPT,
    LIST,
    SANS_SERIF,
    THEME,
    UPDATE_SCRIPT,
    Phone,
    payload,
    snapshot,
    without_times,
    write,
)


class Install(Phone):
    def setUp(self):
        super().setUp()
        self.start = snapshot(self.root)

    def test_first_install_puts_each_file_in_place(self):
        self.install()
        for path, content in payload().items():
            with self.subTest(path):
                self.assertEqual(self.on_phone(path).read_bytes(), content)
                mode = 0o755 if path.endswith(".sh") else 0o644
                self.assertEqual(self.on_phone(path).stat().st_mode & 0o777, mode)
        new = {str(self.on_phone(path).relative_to(self.root)) for path in (*payload(), LIST, KEPT)}
        files = {path for path, entry in snapshot(self.root).items() if len(entry) > 1}
        self.assertEqual(files - self.start.keys(), new)
        self.assert_labeled(self.start)

    def test_theme_goes_to_its_path(self):
        self.install()
        theme = self.partition("product") / "overlay/SemaphoneTheme/SemaphoneTheme.apk"
        self.assertEqual(theme.read_bytes(), payload()[THEME])
        folders = {path.name for path in theme.parents[1].iterdir()}
        self.assertEqual(folders, {"Other", "SemaphoneTheme"})

    def test_theme_goes_into_a_build_with_no_overlay_folder(self):
        shutil.rmtree(self.on_phone("/product/overlay"))
        before = snapshot(self.root)
        self.install()
        self.assertTrue(self.on_phone(THEME).is_file())
        self.assert_labeled(before)
        self.remove()
        self.assertEqual(snapshot(self.root).keys(), before.keys())

    def install_without_theme(self) -> None:
        """Leave the phone as the add-on from before the theme did."""
        self.install()
        self.on_phone(THEME).unlink()
        self.on_phone(THEME).parent.rmdir()
        listed = self.on_phone(LIST).read_text().splitlines(True)
        self.on_phone(LIST).write_text("".join(line for line in listed if THEME not in line))

    def test_theme_goes_in_over_an_addon_without_one(self):
        self.install_without_theme()
        self.install()
        self.assertEqual(self.on_phone(THEME).read_bytes(), payload()[THEME])

    def test_an_addon_without_the_theme_is_removed(self):
        self.install_without_theme()
        self.remove()
        self.assertEqual(snapshot(self.root), self.start)

    def test_removal_takes_the_theme_away(self):
        self.install()
        self.assertTrue(self.on_phone(THEME).is_file())
        self.remove()
        self.assertFalse(self.on_phone(THEME).parent.exists())
        self.assertTrue(self.on_phone("/product/overlay/Other/Other.apk").is_file())

    def test_font_file_is_edited_and_the_original_kept(self):
        original = self.on_phone(FONT).read_bytes()
        self.install()
        self.assertEqual(self.on_phone(KEPT).read_bytes(), original)
        self.assertNotIn("GoogleSans", self.on_phone(FONT).read_text())

    def test_only_the_running_slot_is_written(self):
        self.install()
        mounted = {arguments[-2].rsplit("/", 1)[1] for arguments in self.calls("mount")}
        self.assertEqual(mounted, {"product_a", "system_a"})
        for path, entry in snapshot(self.root).items():
            if entry != self.start.get(path):
                self.assertRegex(path, "^dev/block/mapper/(product|system)_a/")

    def test_both_partitions_are_unmounted(self):
        self.install()
        points = [arguments[-1] for arguments in self.calls("mount")]
        self.assertEqual([point for (point,) in self.calls("umount")], points)

    def test_a_build_with_no_fonts_folder(self):
        folder = self.on_phone("/product/fonts")
        (folder / "GoogleSansFlex-Regular.ttf").unlink()
        folder.rmdir()
        before = snapshot(self.root)
        self.install()
        self.assert_labeled(before)

    def test_second_install_gives_the_same_tree(self):
        self.install()
        first = without_times(snapshot(self.root))
        self.install()
        self.assertEqual(without_times(snapshot(self.root)), first)

    def install_three_fonts(self) -> None:
        """Leave the phone as the add-on from before the sans-serif family did."""
        self.install()
        files = payload()
        for name in ("zen_kaku_bold", "zen_kaku_black"):
            path = f"/product/fonts/{name}.ttf"
            del files[path]
            self.on_phone(path).unlink()
        for path in (UPDATE_SCRIPT, FONT_EDIT):
            files[path] = b"# an earlier script\n"
            self.on_phone(path).write_bytes(files[path])
        self.on_phone(LIST).write_text(
            "".join(f"{hashlib.sha256(files[path]).hexdigest()}  {path}\n" for path in files)
        )
        edited = self.on_phone(FONT).read_text()
        self.assertEqual(edited.count(SANS_SERIF), 1)
        self.on_phone(FONT).write_text(edited.replace(SANS_SERIF, ""))

    def test_five_fonts_go_in_over_three_and_removal_gives_back_the_original(self):
        original = self.on_phone(FONT).read_bytes()
        self.install()
        fresh = without_times(snapshot(self.root))
        self.remove()
        self.install_three_fonts()
        self.assertNotEqual(without_times(snapshot(self.root)), fresh)
        self.install()
        self.assertEqual(without_times(snapshot(self.root)), fresh)
        self.assertEqual(self.on_phone(KEPT).read_bytes(), original)
        self.remove()
        self.assertEqual(self.on_phone(FONT).read_bytes(), original)
        self.assertEqual(snapshot(self.root), self.start)

    def test_three_fonts_are_removed(self):
        self.install_three_fonts()
        self.remove()
        self.assertEqual(snapshot(self.root), self.start)

    def test_second_install_drops_a_file_the_new_zip_lacks(self):
        self.install()
        files = payload()
        del files[APK]
        self.install(files)
        self.assertFalse(self.on_phone(APK).parent.exists())

    def test_removal_gives_back_the_starting_tree(self):
        self.install()
        self.remove()
        self.assertEqual(snapshot(self.root).keys(), self.start.keys())
        for path, entry in snapshot(self.root).items():
            with self.subTest(path):
                self.assertEqual(entry, self.start[path])

    def test_removal_with_nothing_installed_changes_nothing(self):
        self.remove()
        self.assertEqual(snapshot(self.root), self.start)

    def test_removal_clears_what_an_update_left(self):
        write(self.on_phone(UPDATE_SCRIPT), "old")
        self.remove()
        self.assertEqual(snapshot(self.root), self.start)

    def test_install_over_what_an_update_left(self):
        write(self.on_phone(UPDATE_SCRIPT), "old")
        self.install()


class Stops(Phone):
    """Each stop leaves the tree as it was, and says so on the screen."""

    def assert_stops(self, reason: str, package=None) -> None:
        before = snapshot(self.root)
        status, screen = self.sideload(package or self.make_zip(payload()))
        self.assertEqual(status, 1)
        self.assertIn(reason, screen)
        self.assertIn("nothing was changed", screen)
        self.assertEqual(snapshot(self.root), before)
        self.assertEqual(len(self.calls("umount")), len(self.linked_mounts()))

    def linked_mounts(self) -> list[list[str]]:
        failed = self.answers["UNMOUNTABLE"]
        return [call for call in self.calls("mount") if call[-2].rsplit("/", 1)[1] != failed]

    def test_wrong_version(self):
        for version in ("23.2-made-up", "25.0", ""):
            with self.subTest(version):
                self.answers["VERSION"] = version
                self.assert_stops("isn't LineageOS 24")

    def test_no_slot(self):
        self.answers["SLOT"] = ""
        self.assert_stops("which slot")

    def test_too_little_space(self):
        self.stand_in("df")
        # The files take 57 KB, and twice that has to be free.
        self.answers["FREE"] = "8"
        self.assert_stops("too full")
        self.answers["FREE"] = "200"
        self.install()

    def test_partition_that_will_not_mount(self):
        for name in ("product", "system"):
            with self.subTest(name):
                self.answers["UNMOUNTABLE"] = f"{name}_a"
                self.assert_stops(f"couldn't mount the {name} partition")

    def test_partition_that_mounts_read_only(self):
        product = self.partition("product")
        product.chmod(0o555)
        self.addCleanup(product.chmod, 0o755)
        self.assert_stops("can't be written")

    def test_missing_font_file(self):
        self.on_phone(FONT).unlink()
        self.assert_stops("font file is missing")

    def test_font_file_already_edited(self):
        self.install()
        edited = self.on_phone(FONT).read_text()
        self.remove()
        self.on_phone(FONT).write_text(edited)
        self.assert_stops("something else edited the font file")

    def test_font_edit_that_fails_changes_nothing(self):
        before = snapshot(self.root)
        self.stand_in("sed")
        self.answers["BREAK_SED"] = r"shippori_mincho.ttf\1"
        status, screen = self.sideload(self.make_zip(payload()))
        self.assertEqual(status, 1)
        self.assertIn("can't write", screen)
        self.assertEqual(snapshot(self.root), before)

    def test_font_file_an_earlier_addon_edited_with_no_original_kept(self):
        self.install()
        edited = self.on_phone(FONT).read_text()
        self.remove()
        self.on_phone(FONT).write_text(edited.replace(SANS_SERIF, ""))
        self.assert_stops("an earlier add-on edited")

    def test_font_file_with_no_known_family(self):
        self.on_phone(FONT).write_text("<fonts-modification/>\n")
        self.assert_stops("no font family it knows")

    def test_wrong_hash(self):
        for path in (APK, FONT_EDIT):
            with self.subTest(path):
                self.assert_stops("is damaged", self.make_zip(payload(), damaged=path))

    def test_zip_without_a_needed_file(self):
        for path in payload():
            if path != APK:
                with self.subTest(path):
                    files = payload()
                    del files[path]
                    self.assert_stops("the zip lacks", self.make_zip(files))

    def test_zip_without_the_theme(self):
        files = payload()
        del files[THEME]
        self.assert_stops("the zip lacks SemaphoneTheme.apk", self.make_zip(files))

    def test_theme_that_the_build_already_has(self):
        write(self.on_phone(THEME), "the build's")
        self.assert_stops("LineageOS has its own SemaphoneTheme.apk")

    def test_list_that_names_another_path(self):
        good = "".join(f"{'0' * 64}  {path}\n" for path in payload())
        for path in (
            "/product/fonts/../../etc/x.ttf",
            "/product/priv-app/../...apk",
            "/product/priv-app/One/Two.apk",
            "/product/overlay/Other/Other.apk",
            "/product/overlay/SemaphoneTheme/Other.apk",
            "/product/overlay/SemaphoneTheme.apk",
            "/product/overlay/Other/SemaphoneTheme.apk",
            "/vendor/overlay/SemaphoneTheme/SemaphoneTheme.apk",
            "/product/etc/build.prop",
            "/system/addon.d/50-lineage.sh",
            "/data/local/tmp/x.ttf",
            "/product/fonts/$(ls).ttf",
        ):
            with self.subTest(path):
                listed = good + f"{'0' * 64}  {path}\n"
                self.assert_stops("list can't be read", self.make_zip(payload(), listed=listed))

    def test_list_cut_short(self):
        listed = f"{'0' * 64}  {APK}"
        self.assert_stops("list can't be read", self.make_zip(payload(), listed=listed))

    def test_file_that_is_not_a_zip(self):
        package = self.folder / "broken.zip"
        package.write_text("not a zip")
        self.assert_stops("couldn't open the zip", package)

    def test_app_that_the_build_already_has(self):
        write(self.on_phone(APK), "the build's")
        self.assert_stops("LineageOS has its own")

    def test_removal_without_the_kept_font_file(self):
        self.install()
        self.on_phone(KEPT).unlink()
        self.assert_stops("own font file is gone", self.make_zip({}))

    def test_font_file_that_is_a_link(self):
        original = self.on_phone(FONT)
        original.rename(original.with_name("elsewhere.xml"))
        original.symlink_to("elsewhere.xml")
        self.assert_stops("is a link")

    def test_file_the_list_leaves_out(self):
        files = payload()
        listed = "".join(
            f"{hashlib.sha256(files[path]).hexdigest()}  {path}\n" for path in files if path != APK
        )
        self.assert_stops("leaves out", self.make_zip(files, listed=listed))
        self.assert_stops("list can't be read", self.make_zip(files, listed=listed + "abc123"))

    def test_file_that_borrows_a_listed_name(self):
        listed = "".join(
            f"{hashlib.sha256(content).hexdigest()}  {path}\n"
            for path, content in payload().items()
        )
        for stray in (
            "/product/priv-app/SemaphoneTheme/SemaphoneTheme.apk",
            # Two listed names that follow each other, as one file.
            "/product/fonts/zen_kaku_black.ttf SemaphoneTheme.apk",
        ):
            with self.subTest(stray=stray):
                files = payload() | {stray: b"made up"}
                self.assert_stops("leaves out", self.make_zip(files, listed=listed))

    def test_installed_list_that_is_damaged(self):
        self.install()
        self.on_phone(LIST).write_text("")
        for package in (self.make_zip({}), None):
            with self.subTest(package):
                self.assert_stops("Install LineageOS again", package)


class CutOff(Phone):
    """The battery can die at any step, and the phone has to start and be cleared after."""

    def assert_each_state_starts(self) -> None:
        self.assertGreater(len(self.recorded()), len(payload()))
        for state in self.recorded():
            with self.subTest(state.name):
                self.assert_starts(state / "product_a")

    def test_install_and_what_clears_it(self):
        start = snapshot(self.root)
        partitions = self.partition("product").parent
        self.record(partitions)
        self.install()
        self.assert_flushed()
        self.assert_each_state_starts()
        self.answers["RECORD"] = ""
        for state in self.recorded():
            with self.subTest(state.name):
                shutil.rmtree(partitions)
                shutil.copytree(state, partitions)
                self.remove()
                self.assertEqual(snapshot(self.root), start)

    def test_second_install(self):
        self.install()
        self.record(self.partition("product").parent)
        self.install()
        self.assert_flushed()
        self.assert_each_state_starts()

    def test_removal(self):
        self.install()
        self.record(self.partition("product").parent)
        self.remove()
        self.assert_flushed()
        self.assert_each_state_starts()

    def test_unmount_that_fails(self):
        self.answers["STUCK"] = "product"
        status, screen = self.sideload(self.make_zip(payload()))
        self.assertEqual(status, 1)
        self.assertIn("couldn't unmount", screen)
        self.assertTrue(self.on_phone(APK).exists())


class FailedCopy(Phone):
    def test_copy_that_fails_halfway(self):
        """Fail each copy in turn, on a fresh phone and over an earlier add-on."""
        self.stand_in("cp")
        start = snapshot(self.root)
        fresh, installed = self.folder / "fresh", self.folder / "installed"
        shutil.copytree(self.root, fresh)
        self.install()
        shutil.copytree(self.root, installed)
        total = len(self.calls("cp"))
        self.assertGreater(total, len(payload()))
        for before in (fresh, installed):
            for count in range(1, total + 1):
                with self.subTest(copy=count, before=before.name):
                    shutil.rmtree(self.root)
                    shutil.copytree(before, self.root)
                    self.answers["FAIL_COPY"] = str(count)
                    status, screen = self.sideload(self.make_zip(payload()))
                    self.assertEqual(status, 1)
                    self.assertIn("everything was taken back", screen)
                    self.assertEqual(snapshot(self.root), start)

    def test_font_file_that_is_cut_short(self):
        self.stand_in("sed")
        start = snapshot(self.root)
        status, screen = self.sideload(self.make_zip(payload()))
        self.assertEqual(status, 1)
        self.assertIn("everything was taken back", screen)
        self.assertEqual(snapshot(self.root), start)

    def test_failed_copy_leaves_the_font_file_unedited(self):
        self.stand_in("cp")
        start = snapshot(self.root)
        self.answers["FAIL_COPY"] = "4"
        self.assertEqual(self.sideload(self.make_zip(payload()))[0], 1)
        self.assertIn("GoogleSansFlex", self.on_phone(FONT).read_text())
        self.assertFalse(self.on_phone(ALLOWLIST).exists())
        self.assertEqual(snapshot(self.root), start)


if __name__ == "__main__":
    unittest.main()
