from pathlib import Path

import pytest

from semaphone import config
from semaphone.config import ConfigError


def test_a_phones_table_overrides_the_default(setup: Path):
    phone = config.load(setup, "example")
    assert phone.first_screen == ["Phone", "Messages", "Music", "Camera"]


def test_a_key_the_phone_leaves_out_comes_from_the_default(setup: Path):
    phone = config.load(setup, "example")
    assert phone.apps == ["Phone", "Messages", "Camera", "Clock"]
    assert phone.release_cert_sha256 == "00:11:22:33"


def test_the_phones_own_keys_are_read(setup: Path):
    phone = config.load(setup, "example")
    assert phone.serial == "EXAMPLE0001"
    assert phone.names == {"Clock": "Alarms"}
    assert phone.hide == []
    assert phone.password_manager == "none"
    assert phone.store == setup.parent


def test_an_app_is_read_by_name(setup: Path):
    phone = config.load(setup, "example")
    clock, music = phone.app("Clock"), phone.app("Music")
    assert (clock.package, clock.source) == ("com.example.clock", "github")
    assert (clock.version_code, clock.version, clock.cert_sha256) == (42, None, "AA:BB:CC:DD")
    assert (clock.repo, clock.file) == ("example/clock", "clock-*.apk")
    assert (music.repo, music.file) == (None, None)
    assert (music.version_code, music.version, music.cert_sha256) == (None, "1.2.3", None)


def test_an_unknown_phone_is_refused(setup: Path):
    with pytest.raises(ConfigError, match="names no phone 'someone'"):
        config.load(setup, "someone")


def test_an_app_with_no_table_is_refused(setup: Path):
    with pytest.raises(ConfigError, match="no table 'Maps'"):
        config.load(setup, "example").app("Maps")


@pytest.mark.parametrize(
    ("text", "reason"),
    [
        ("[phone.example]\n", "has no 'serial'"),
        ('[default]\nserial = "EXAMPLE0001"\n[phone.example]\n', "has no 'serial'"),
        ('[phone.example]\nserial = ""\n', "has no 'serial'"),
        ("[phone.example]\nserial = 1\n", "'serial' .* must be text"),
        ('[phone.example]\nserial = "A"\napps = "Clock"\n', "'apps' .* must be a list"),
        ('[phone.example]\nserial = "A"\nnames = { Clock = 1 }\n', "'names' .* one name"),
        ("phone = 1\n", "'phone' .* must be a table"),
        ("[phone.example\n", "isn't valid TOML"),
    ],
)
def test_a_broken_setup_file_is_refused(tmp_path: Path, text: str, reason: str):
    path = tmp_path / "setup.toml"
    path.write_text(text)
    with pytest.raises(ConfigError, match=reason):
        config.load(path, "example")


def test_a_missing_setup_file_is_refused(tmp_path: Path):
    with pytest.raises(ConfigError, match="can't read"):
        config.load(tmp_path / "none.toml", "example")
