"""Build Semaphone's typefaces from the published ones.

Run it from the repo with `uv run --locked --project tool python tool/fonts/build.py`. It downloads
the originals and writes the files that the apps and the add-on use. With `--check` it writes
nothing, and fails unless the files in the repo are the ones it would make. ORIGINALS says which
font each file comes from, and `sans.py` and `serif.py` say what changes.
"""

import argparse
import hashlib
import sys
import tempfile
import urllib.request
from collections.abc import Callable
from dataclasses import dataclass
from pathlib import Path

import sans
import serif
from fontTools.ttLib import TTFont

FOLDER = Path(__file__).parents[2] / "apps/design/src/main/res/font"
ZEN_KAKU = "ba225958c40ae6268a256861d80355a84b26e535/ofl/zenkakugothicnew"
SHIPPORI_MINCHO = "d0b2d1307ad5d6b579d627a6e5abd25952484b96/ofl/shipporimincho"


class FontError(Exception):
    """An original isn't the file we built from, or a file in the repo isn't the one we make."""


@dataclass(frozen=True)
class Original:
    """A published font, at one commit of github.com/google/fonts."""

    path: str
    sha256: str
    build: Callable[[Path], TTFont]

    @property
    def url(self) -> str:
        return f"https://raw.githubusercontent.com/google/fonts/{self.path}"


ORIGINALS = {
    "zen_kaku.ttf": Original(
        f"{ZEN_KAKU}/ZenKakuGothicNew-Regular.ttf",
        "b840cd07a67d89cacca44249ae49aa99ee7640eb5ce623be8d8983d6aabac801",
        sans.build,
    ),
    "zen_kaku_medium.ttf": Original(
        f"{ZEN_KAKU}/ZenKakuGothicNew-Medium.ttf",
        "651a3f7280b7f36262601ee76d8388a8dc4372dcc67aff025a608939a562b525",
        sans.build,
    ),
    "zen_kaku_bold.ttf": Original(
        f"{ZEN_KAKU}/ZenKakuGothicNew-Bold.ttf",
        "0081cedabc4921982fcd061f845a005664ac7fb642af2dd34b4007bc63ccd235",
        sans.build,
    ),
    "zen_kaku_black.ttf": Original(
        f"{ZEN_KAKU}/ZenKakuGothicNew-Black.ttf",
        "795819a979184981842994d8f4eb9e14ce443d687bd5e731d6ca67ded8f92261",
        sans.build,
    ),
    "shippori_mincho.ttf": Original(
        f"{SHIPPORI_MINCHO}/ShipporiMincho-Regular.ttf",
        "769b5269f0f9bc6534b352c0e6bd856a566e03ff788f107191c2d835863570b2",
        serif.build,
    ),
}


def download(original: Original, folder: Path) -> Path:
    """Save an original in a folder, unless it isn't the file we built from."""
    with urllib.request.urlopen(original.url, timeout=60) as reply:
        content = reply.read()
    found = hashlib.sha256(content).hexdigest()
    if found != original.sha256:
        raise FontError(f"{original.url} has SHA-256 {found}, not {original.sha256}")
    path = folder / original.path.rpartition("/")[2]
    path.write_bytes(content)
    return path


def build_all(folder: Path) -> None:
    for name, original in ORIGINALS.items():
        original.build(download(original, folder)).save(folder / name)


def check(made: Path, kept: Path) -> None:
    """Raise FontError unless `kept` holds the files just made, and no others."""
    wrong = [
        name
        for name in ORIGINALS
        if not (kept / name).is_file() or (kept / name).read_bytes() != (made / name).read_bytes()
    ]
    wrong += [path.name for path in kept.iterdir() if path.name not in ORIGINALS]
    if wrong:
        raise FontError(f"not what the script makes, in {kept}: {', '.join(sorted(wrong))}")


def main() -> int:
    parser = argparse.ArgumentParser(description="Build Semaphone's typefaces.")
    parser.add_argument(
        "--check", action="store_true", help="compare with the files in the repo and write nothing"
    )
    args = parser.parse_args()
    with tempfile.TemporaryDirectory() as scratch:
        made = Path(scratch)
        try:
            build_all(made)
            if args.check:
                check(made, FOLDER)
        except (FontError, OSError) as error:
            print(f"build.py: {error}", file=sys.stderr)
            return 1
        if not args.check:
            for name in ORIGINALS:
                (FOLDER / name).write_bytes((made / name).read_bytes())
    return 0


if __name__ == "__main__":
    sys.exit(main())
