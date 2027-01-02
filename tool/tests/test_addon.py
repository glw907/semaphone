import hashlib
import re
import sys
import zipfile
from collections.abc import Callable
from pathlib import Path
from xml.etree import ElementTree

import pytest
from conftest import Program

from semaphone import addon, cli

REPO = Path(__file__).parents[2]
SCRIPTS = REPO / "addon"
sys.path.insert(0, str(SCRIPTS / "tests"))
import harness

SIGNER = f"V2 Signer: certificate SHA-256 digest: {'ab' * 32}\n"
UPDATE_BINARY = "META-INF/com/google/android/update-binary"
PROBE = "io.github.glw907.semaphone.probe"

type AddApp = Callable[..., Path]
type Build = Callable[..., int]


@pytest.fixture
def add_app(tmp_path: Path, program: Program) -> AddApp:
    """Put a made-up APK in the apps' folder, with what the two build tools say of it."""
    apks = tmp_path / "apks"
    apks.mkdir()
    # Both answer from a file beside the APK. A missing one is an APK they can't accept.
    # The last argument is the APK in each call.
    answer = (
        'for apk in "$@"; do :; done\ncat "$apk.{0}" || {{ echo "DOES NOT VERIFY" >&2; exit 1; }}'
    )
    program(
        "aapt2",
        'case "$1 $2 $#" in\n'
        f'"dump permissions 3") {answer.format("aapt2")} ;;\n'
        f'"dump xmltree 5") [ "$3 $4" = "--file AndroidManifest.xml" ] || exit 99\n'
        f"{answer.format('tree')} ;;\n"
        f'"dump packagename 3") {answer.format("package")} ;;\n'
        "*) exit 99 ;;\nesac\n",
    )
    program("apksigner", f'[ "$1" = verify ] || exit 99\n{answer.format("signer")}\n')

    def add(name: str, printed: str, signed: bool = True) -> Path:
        apk = apks / f"{name}.apk"
        apk.write_bytes(f"made-up app {name}".encode() * 900)
        Path(f"{apk}.aapt2").write_text(printed)
        Path(f"{apk}.tree").write_text(tree("uses-permission", "uses-permission-sdk-23"))
        if signed:
            Path(f"{apk}.signer").write_text(SIGNER)
        return apk

    return add


@pytest.fixture
def build(tmp_path: Path) -> Build:
    """Run `addon build` on the made-up apps and theme, into `out`."""
    theme = tmp_path / "theme.apk"
    theme.write_bytes(b"made-up theme" * 500)
    Path(f"{theme}.package").write_text(f"{addon.THEME_PACKAGE}\n")
    Path(f"{theme}.signer").write_text(SIGNER)
    fonts = tmp_path / "fonts"
    fonts.mkdir()
    for name in addon.FONTS:
        (fonts / name).write_bytes(name.encode() * 500)

    def run(out: str = "out") -> int:
        folders = {"--apks": "apks", "--theme": "theme.apk", "--fonts": "fonts", "--out": out}
        paths = [part for flag, name in folders.items() for part in (flag, str(tmp_path / name))]
        return cli.main(["addon", "build", *paths, "--scripts", str(SCRIPTS)])

    return run


def asks(package: str, *permissions: str) -> str:
    """Print an app's permissions as aapt2 37.0.0 does."""
    lines = (f"uses-permission: name='android.permission.{name}'\n" for name in permissions)
    return f"package: {package}\n{''.join(lines)}"


def tree(*tags: str) -> str:
    """Print a manifest's elements as aapt2 37.0.0 does."""
    return "  E: manifest (line=2)\n" + "".join(f"      E: {tag} (line=3)\n" for tag in tags)


def probe() -> str:
    """Print what the test app's own manifest asks for."""
    manifest = (REPO / "apps/probe/src/main/AndroidManifest.xml").read_text()
    asked = re.findall(r'<uses-permission\s+android:name="android\.permission\.([^"]+)"', manifest)
    assert len(asked) == manifest.count("<uses-permission")
    return asks(PROBE, *asked)


def read(package: Path) -> dict[str, bytes]:
    with zipfile.ZipFile(package) as opened:
        return {name: opened.read(name) for name in opened.namelist()}


def allowed(package: Path) -> dict[str, list[str]]:
    """Map each package in a zip's allowlist to its lines."""
    root = ElementTree.fromstring(read(package)[addon.ALLOWLIST])
    return {app.attrib["package"]: [line.attrib["name"] for line in app] for app in root}


def test_the_zip_holds_the_files_and_a_list_of_them(tmp_path: Path, add_app: AddApp, build: Build):
    apk = add_app("Probe", probe())
    assert build() == 0
    files = read(tmp_path / "out/semaphone-addon.zip")
    assert set(files) == {
        UPDATE_BINARY,
        "semaphone.files",
        "apps/Probe.apk",
        "privapp-permissions-semaphone.xml",
        "SemaphoneTheme.apk",
        "fonts/shippori_mincho.ttf",
        "fonts/zen_kaku.ttf",
        "fonts/zen_kaku_medium.ttf",
        "fonts/zen_kaku_bold.ttf",
        "fonts/zen_kaku_black.ttf",
        "60-semaphone.sh",
        "font-edit.sh",
    }
    assert files["apps/Probe.apk"] == apk.read_bytes()
    assert files["SemaphoneTheme.apk"] == (tmp_path / "theme.apk").read_bytes()
    for name in ("60-semaphone.sh", "font-edit.sh"):
        assert files[name] == (SCRIPTS / name).read_bytes()
    assert files[UPDATE_BINARY] == (SCRIPTS / "update-binary").read_bytes()

    listed = dict(line.split("  ")[::-1] for line in files["semaphone.files"].decode().splitlines())
    paths = {
        "/product/priv-app/Probe/Probe.apk": "apps/Probe.apk",
        harness.ALLOWLIST: "privapp-permissions-semaphone.xml",
        harness.THEME: "SemaphoneTheme.apk",
        "/product/fonts/shippori_mincho.ttf": "fonts/shippori_mincho.ttf",
        "/product/fonts/zen_kaku.ttf": "fonts/zen_kaku.ttf",
        "/product/fonts/zen_kaku_medium.ttf": "fonts/zen_kaku_medium.ttf",
        "/product/fonts/zen_kaku_bold.ttf": "fonts/zen_kaku_bold.ttf",
        "/product/fonts/zen_kaku_black.ttf": "fonts/zen_kaku_black.ttf",
        harness.UPDATE_SCRIPT: "60-semaphone.sh",
        harness.FONT_EDIT: "font-edit.sh",
    }
    assert listed == {path: hashlib.sha256(files[name]).hexdigest() for path, name in paths.items()}


def test_the_removal_zip_has_the_script_and_no_payload(
    tmp_path: Path, add_app: AddApp, build: Build
):
    add_app("Probe", probe())
    assert build() == 0
    files = read(tmp_path / "out/semaphone-addon-remove.zip")
    assert files == {UPDATE_BINARY: (SCRIPTS / "update-binary").read_bytes()}


def test_each_app_gets_a_line_for_each_privileged_permission(
    tmp_path: Path, add_app: AddApp, build: Build
):
    # SYSTEM_CAMERA's level is `system`, and ACCESS_LAUNCHER_DATA's is `signatureOrSystem`, both older
    # words. EXECUTE_APP_FUNCTIONS has two levels, and one is privileged.
    add_app("Zoom", asks("com.example.zoom", "SYSTEM_CAMERA", "EXECUTE_APP_FUNCTIONS", "CAMERA"))
    later = "uses-permission-sdk-23: name='android.permission.BATTERY_STATS' maxSdkVersion='40'\n"
    add_app("Clock", f"{asks('com.example.clock', 'POWER_SAVER', 'POWER_SAVER')}{later}")
    add_app("Home", asks("com.example.home", "ACCESS_LAUNCHER_DATA"))
    add_app("Plain", asks("com.example.plain", "INTERNET", "WRITE_SETTINGS"))
    assert build() == 0
    assert allowed(tmp_path / "out/semaphone-addon.zip") == {
        "com.example.clock": [
            "android.permission.BATTERY_STATS",
            "android.permission.POWER_SAVER",
        ],
        "com.example.home": ["android.permission.ACCESS_LAUNCHER_DATA"],
        "com.example.zoom": [
            "android.permission.EXECUTE_APP_FUNCTIONS",
            "android.permission.SYSTEM_CAMERA",
        ],
    }


def test_the_test_app_gets_its_sixteen_lines(tmp_path: Path, add_app: AddApp, build: Build):
    add_app("Probe", probe())
    assert build() == 0
    lines = allowed(tmp_path / "out/semaphone-addon.zip")
    assert list(lines) == [PROBE]
    assert [name.removeprefix("android.permission.") for name in lines[PROBE]] == [
        "BATTERY_STATS",
        "BLUETOOTH_PRIVILEGED",
        "LOCAL_MAC_ADDRESS",
        "MANAGE_TIME_AND_ZONE_DETECTION",
        "MODIFY_DAY_NIGHT_MODE",
        "MODIFY_PHONE_STATE",
        "OVERRIDE_WIFI_CONFIG",
        "PACKAGE_USAGE_STATS",
        "POWER_SAVER",
        "READ_NETWORK_USAGE_HISTORY",
        "READ_PRIVILEGED_PHONE_STATE",
        "READ_WIFI_CREDENTIAL",
        "SET_TIME_ZONE",
        "TETHER_PRIVILEGED",
        "WRITE_EMBEDDED_SUBSCRIPTIONS",
        "WRITE_SECURE_SETTINGS",
    ]


def test_the_same_inputs_give_the_same_bytes(tmp_path: Path, add_app: AddApp, build: Build):
    apk = add_app("Probe", probe())
    add_app("Clock", asks("com.example.clock", "POWER_SAVER"))
    assert build("first") == 0
    for path in (apk, tmp_path / "fonts/zen_kaku.ttf"):
        path.chmod(0o600)
        content = path.read_bytes()
        path.unlink()
        path.write_bytes(content)
    assert build("second") == 0
    for name in ("semaphone-addon.zip", "semaphone-addon-remove.zip"):
        assert (tmp_path / "first" / name).read_bytes() == (tmp_path / "second" / name).read_bytes()
        with zipfile.ZipFile(tmp_path / "first" / name) as package:
            for entry in package.infolist():
                assert entry.date_time == (1980, 1, 1, 0, 0, 0)
                assert entry.compress_type == zipfile.ZIP_STORED


def test_the_scripts_install_and_remove_what_it_builds(
    tmp_path: Path, add_app: AddApp, build: Build
):
    apk = add_app("Probe", probe())
    assert build() == 0
    phone = harness.Phone()
    phone.setUp()
    try:
        before = harness.without_times(harness.snapshot(phone.root))
        for name, said in (("addon", "installed"), ("addon-remove", "removed")):
            package = tmp_path / f"out/semaphone-{name}.zip"
            # Recovery runs the script it finds in the zip.
            script = tmp_path / "update-binary"
            script.write_bytes(read(package)[UPDATE_BINARY])
            screen = f"ui_print Semaphone: the add-on is {said}."
            assert phone.sideload(package, script) == (0, screen)
            if said == "installed":
                installed = phone.on_phone("/product/priv-app/Probe/Probe.apk")
                assert installed.read_bytes() == apk.read_bytes()
                theme = (tmp_path / "theme.apk").read_bytes()
                assert phone.on_phone(harness.THEME).read_bytes() == theme
                listed = phone.on_phone(harness.LIST).read_text()
                for line in listed.splitlines():
                    digest, path = line.split("  ")
                    content = phone.on_phone(path).read_bytes()
                    assert hashlib.sha256(content).hexdigest() == digest
                assert "shippori_mincho.ttf" in phone.on_phone(harness.FONT).read_text()
        assert harness.without_times(harness.snapshot(phone.root)) == before
    finally:
        phone.doCleanups()


@pytest.mark.parametrize(
    ("printed", "signed", "reason"),
    [
        (
            asks("com.example.bad", "POWER_SAVER", "NETWORK_SETTINGS"),
            True,
            "refused: only the system's own key can hold android.permission.NETWORK_SETTINGS",
        ),
        # One of its two levels is privileged, and the other isn't.
        (
            asks("com.example.bad", "OBSERVE_ROLE_HOLDERS"),
            True,
            "refused: only the system's own key can hold android.permission.OBSERVE_ROLE_HOLDERS",
        ),
        (
            asks("com.example.bad", "MADE_UP"),
            True,
            "refused: 'android.permission.MADE_UP' isn't in permission-levels.tsv",
        ),
        (
            asks("com.example.bad", "POWER_SAVER"),
            False,
            "refused: apksigner can't accept the file:",
        ),
        (asks("com.example.good"), True, "refused: another file is com.example.good too"),
        (asks(addon.THEME_PACKAGE), True, "refused: the theme isn't an app"),
        ("package: com.example.bad\nuses-permission: name=''\n", True, "can't be read"),
        ("uses-permission: name='android.permission.CAMERA'\n", True, "aapt2 names no package"),
        ('package: a"b\n', True, "aapt2 names no package"),
    ],
)
def test_an_app_is_refused_before_a_zip_is_written(
    printed: str,
    signed: bool,
    reason: str,
    tmp_path: Path,
    add_app: AddApp,
    build: Build,
    capsys: pytest.CaptureFixture[str],
):
    add_app("AGood", asks("com.example.good", "POWER_SAVER"))
    add_app("Bad", printed, signed)
    assert build() == 2
    said = capsys.readouterr().err
    assert said.startswith("semaphone: stopped at Bad.apk: ")
    assert reason in said
    assert not (tmp_path / "out").exists()


@pytest.mark.parametrize(
    ("printed", "reason"),
    [
        (
            tree("uses-permission", "uses-permission-sdk-m"),
            "refused: aapt2 doesn't list what its uses-permission-sdk-m asks for",
        ),
        (
            tree("http://example.com/a b:uses-permission-sdk-m"),
            "refused: aapt2 doesn't list what its uses-permission-sdk-m asks for",
        ),
        ("", "refused: its manifest can't be read"),
    ],
)
def test_a_request_aapt2_leaves_out_is_refused(
    printed: str,
    reason: str,
    tmp_path: Path,
    add_app: AddApp,
    build: Build,
    capsys: pytest.CaptureFixture[str],
):
    apk = add_app("Bad", asks("com.example.bad", "POWER_SAVER"))
    Path(f"{apk}.tree").write_text(printed)
    assert build() == 2
    assert reason in capsys.readouterr().err
    assert not (tmp_path / "out").exists()


def test_an_app_with_no_certificate_is_refused(tmp_path: Path, add_app: AddApp, build: Build):
    apk = add_app("Bad", asks("com.example.bad"))
    Path(f"{apk}.signer").write_text("")
    assert build() == 2
    assert not (tmp_path / "out").exists()


@pytest.mark.parametrize(
    ("ending", "content", "reason"),
    [
        ("", None, "can't read {}: No such file or directory"),
        (".signer", None, "stopped at theme.apk: refused: apksigner can't accept the file:"),
        (".signer", "", "stopped at theme.apk: refused:"),
        (".package", "com.example.other\n", "its package is 'com.example.other'"),
        # The debug build of the theme.
        (".package", f"{addon.THEME_PACKAGE}.debug\n", f"is '{addon.THEME_PACKAGE}.debug'"),
        (".package", "", "its package is ''"),
    ],
    ids=["missing", "unsigned", "no certificate", "another package", "debug build", "no package"],
)
def test_a_wrong_theme_is_refused_before_a_zip_is_written(
    ending: str,
    content: str | None,
    reason: str,
    tmp_path: Path,
    add_app: AddApp,
    build: Build,
    capsys: pytest.CaptureFixture[str],
):
    add_app("Probe", probe())
    changed = tmp_path / f"theme.apk{ending}"
    if content is None:
        changed.unlink()
    else:
        changed.write_text(content)
    assert build() == 2
    assert reason.format(changed) in capsys.readouterr().err
    assert not (tmp_path / "out").exists()


def test_build_refuses_with_no_theme_named(
    tmp_path: Path, add_app: AddApp, capsys: pytest.CaptureFixture[str]
):
    add_app("Probe", probe())
    paths = [f"--{name}={tmp_path / name}" for name in ("apks", "fonts", "out")]
    with pytest.raises(SystemExit) as stopped:
        cli.main(["addon", "build", *paths, "--scripts", str(SCRIPTS)])
    assert stopped.value.code == 2
    assert "the following arguments are required: --theme" in capsys.readouterr().err
    assert not (tmp_path / "out").exists()


def test_the_theme_is_the_one_apps_theme_builds():
    gradle = (REPO / "apps/theme/build.gradle.kts").read_text()
    assert f'"{addon.THEME_PACKAGE}"' in gradle
    assert harness.THEME == addon.THEME_PATH


def test_a_name_update_binary_wouldnt_take_is_refused(
    tmp_path: Path, add_app: AddApp, build: Build, capsys: pytest.CaptureFixture[str]
):
    add_app("My App", asks("com.example.good"))
    assert build() == 2
    assert "'My App.apk' may have only letters" in capsys.readouterr().err
    assert not (tmp_path / "out").exists()


@pytest.mark.parametrize("font", addon.FONTS)
def test_a_missing_font_is_refused(
    tmp_path: Path, add_app: AddApp, build: Build, capsys: pytest.CaptureFixture[str], font: str
):
    add_app("Probe", probe())
    (tmp_path / "fonts" / font).unlink()
    assert build() == 2
    assert f"lacks {font}" in capsys.readouterr().err
    assert not (tmp_path / "out").exists()


def test_the_fonts_are_the_ones_update_binary_requires():
    script = (SCRIPTS / "update-binary").read_text()
    required = re.search(r'^FONTS="([^"]+)"', script, re.MULTILINE)
    assert required
    assert required[1].split() == [f"/product/fonts/{name}" for name in addon.FONTS]
