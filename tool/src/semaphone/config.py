"""The setup file: every phone, every app, and the defaults they share.

`docs/decisions/0003-the-setup-files-shape.md` settles its shape. Keys this module doesn't know are
left alone.
"""

import tomllib
from collections.abc import Mapping
from dataclasses import dataclass, field
from pathlib import Path
from typing import Any

from semaphone import SemaphoneError

SETUP_FILE = Path.home() / "Backups/semaphone/phones.toml"

type Table = Mapping[str, Any]


class ConfigError(SemaphoneError):
    """A file in the private store can't be read, or lacks something a command needs."""


@dataclass(frozen=True)
class App:
    """One `[app.NAME]` table.

    `source` is "github" or "google" for an app that `update` looks after. A GitHub app also has
    `repo`, as OWNER/NAME, and `file`, a pattern for the release's one right file.
    """

    name: str
    package: str
    source: str | None
    repo: str | None
    file: str | None
    version_code: int | None
    version: str | None
    cert_sha256: str | None


@dataclass(frozen=True)
class Phone:
    """One phone's part of the setup file, with `[default]` filled in where it sets no key.

    A list or a table in `[phone.ID]` replaces the default one whole. `store` is the private store,
    the folder that holds the setup file, so a test's stand-in file keeps its writes out of the
    real one. `our_phone` says that our Phone app holds the phone role. `call_line` is the line it
    calls on, or None for the first.
    """

    id: str
    serial: str
    store: Path
    first_screen: list[str]
    apps: list[str]
    names: dict[str, str]
    hide: list[str]
    password_manager: str | None
    release_cert_sha256: str | None
    our_phone: bool
    call_line: int | None
    _app_tables: Table = field(repr=False)

    def app(self, name: str) -> App:
        """Look up an app when it is needed, so an unfinished table stops only what uses it."""
        where = f"[app.{name}]"
        table = _table(self._app_tables, name, "[app]")
        return App(
            name=name,
            package=_required(table, "package", where),
            source=_optional(table, "source", str, where),
            repo=_optional(table, "repo", str, where),
            file=_optional(table, "file", str, where),
            version_code=_optional(table, "version_code", int, where),
            version=_optional(table, "version", str, where),
            cert_sha256=_optional(table, "cert_sha256", str, where),
        )


def read_toml(path: Path, called: str) -> dict[str, Any]:
    """Read a TOML file. An error calls it `called`."""
    try:
        return tomllib.loads(path.read_text(encoding="utf-8"))
    except OSError as error:
        raise ConfigError(f"can't read {called} {path}: {error.strerror}") from None
    except ValueError as error:
        # Both a TOML error and a decoding error are ValueErrors.
        raise ConfigError(f"{called} {path} isn't valid TOML: {error}") from None


def load(path: Path, phone_id: str) -> Phone:
    """Read one phone from the setup file, and refuse a phone it doesn't name."""
    setup = read_toml(path, "the setup file")
    phones = _table(setup, "phone", "the setup file", default={})
    if phone_id not in phones:
        raise ConfigError(f"the setup file {path} names no phone {phone_id!r}")
    own = _table(phones, phone_id, "[phone]")
    where = f"[phone.{phone_id}]"
    merged = {**_table(setup, "default", "the setup file", default={}), **own}
    return Phone(
        id=phone_id,
        # From the phone's own table: a serial in [default] would send every phone's commands to one.
        serial=_required(own, "serial", where),
        store=path.absolute().parent,
        first_screen=_strings(merged, "first_screen", where),
        apps=_strings(merged, "apps", where),
        names=_names(merged, where),
        hide=_strings(merged, "hide", where),
        password_manager=_optional(merged, "password_manager", str, where),
        release_cert_sha256=_optional(merged, "release_cert_sha256", str, where),
        # From the phone's own table, because each phone moves when its owner is ready.
        our_phone=_optional(own, "our_phone", bool, where) or False,
        call_line=_optional(merged, "call_line", int, where),
        _app_tables=_table(setup, "app", "the setup file", default={}),
    )


def _table(parent: Table, key: str, where: str, default: Table | None = None) -> Table:
    value = parent.get(key, default)
    if value is None:
        raise ConfigError(f"{where} has no table {key!r}")
    if not isinstance(value, dict):
        raise ConfigError(f"{key!r} in {where} must be a table")
    return value


KINDS = {str: "text", int: "a number", bool: "true or false"}


def _optional[T](table: Table, key: str, kind: type[T], where: str) -> T | None:
    value = table.get(key)
    if value is not None and type(value) is not kind:
        raise ConfigError(f"{key!r} in {where} must be {KINDS[kind]}")
    return value


def _required(table: Table, key: str, where: str) -> str:
    value = _optional(table, key, str, where)
    if not value:
        raise ConfigError(f"{where} has no {key!r}")
    return value


def _strings(table: Table, key: str, where: str) -> list[str]:
    value = table.get(key, [])
    if not isinstance(value, list) or not all(isinstance(item, str) for item in value):
        raise ConfigError(f"{key!r} in {where} must be a list of names")
    return value


def _names(table: Table, where: str) -> dict[str, str]:
    value = _table(table, "names", where, default={})
    if not all(isinstance(shown, str) for shown in value.values()):
        raise ConfigError(f"'names' in {where} must give each app one name")
    return dict(value)
