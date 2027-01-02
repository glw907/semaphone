import runpy
import sys
import unicodedata
from functools import cache
from io import BytesIO
from pathlib import Path

import freetype
import pytest
import uharfbuzz
from fontTools.pens.boundsPen import BoundsPen
from fontTools.ttLib import TTFont

REPO = Path(__file__).parents[2]
FOLDER = REPO / "apps/design/src/main/res/font"
INK = REPO / "docs/mockups/draw/ink.py"
sys.path.insert(0, str(REPO / "tool/fonts"))
import build

SANS = ("zen_kaku.ttf", "zen_kaku_medium.ttf", "zen_kaku_bold.ttf", "zen_kaku_black.ttf")
SERIF = "shippori_mincho.ttf"
DIGITS = "0123456789"
# It shows only where a word breaks, and HarfBuzz hides it.
SOFT_HYPHEN = 0xAD
BOTH_GAIN = (
    "ĀāĂăĄąĆćĈĉĊċČčĎďĐđĒēĔĕĖėĘęĚěĜĝĞğĠġĢģĤĨĩĪīĬĭĮįİĶķĹĺĻļĽľŁłŃńŅņŇňŌōŎŏŐőŔŕŖŗŘřŚśŜŝŞşŠšŢţŤť"
    "ŨũŪūŬŭŮůŰűŲųŹźŻżŽžȘșȚț"
)
GAINED = {**dict.fromkeys(SANS, BOTH_GAIN + "ħ"), SERIF: BOTH_GAIN + "ŴŵŶŷŸ"}


def font(name: str) -> TTFont:
    return TTFont(FOLDER / name)


def width(opened: TTFont, char: str) -> int:
    return opened["hmtx"][opened.getBestCmap()[ord(char)]][0]


def room(opened: TTFont, char: str) -> tuple[int, int, int]:
    """Measure the space left and right of a character's ink, and its whole width."""
    pen = BoundsPen(opened.getGlyphSet())
    opened.getGlyphSet()[opened.getBestCmap()[ord(char)]].draw(pen)
    left, _, right, _ = pen.bounds
    return round(left), round(width(opened, char) - right), width(opened, char)


def shape(name: str, text: str) -> tuple[list[int], int]:
    """Lay out a text as a phone does, and return its glyphs and its whole width."""
    buffer = uharfbuzz.Buffer()
    buffer.add_str(text)
    buffer.guess_segment_properties()
    face = uharfbuzz.Face(uharfbuzz.Blob.from_file_path(str(FOLDER / name)))
    uharfbuzz.shape(uharfbuzz.Font(face), buffer)
    glyphs = [info.codepoint for info in buffer.glyph_infos]
    return glyphs, sum(position.x_advance for position in buffer.glyph_positions)


@cache
def drawn(name: str, size: int = 100) -> dict[int, bytes]:
    """Draw every glyph in FreeType, and return the picture of each."""
    face = freetype.Face(str(FOLDER / name))
    face.set_pixel_sizes(0, size)
    pictures = {}
    for glyph in range(face.num_glyphs):
        face.load_glyph(glyph, freetype.FT_LOAD_RENDER | freetype.FT_LOAD_NO_HINTING)
        pictures[glyph] = bytes(face.glyph.bitmap.buffer)
    return pictures


@pytest.mark.parametrize(("name", "count"), [*((name, 109) for name in SANS), (SERIF, 113)])
def test_each_added_letter_is_there_and_has_its_accent(name: str, count: int) -> None:
    opened, pictures = font(name), drawn(name)
    cmap = opened.getBestCmap()
    assert len(set(GAINED[name])) == count
    for char in GAINED[name]:
        assert ord(char) in cmap, char
        plain = {"Đ": "D", "đ": "d", "Ł": "L", "ł": "l", "ħ": "h"}.get(
            char, unicodedata.normalize("NFD", char)[0]
        )
        bare = {plain, "\u0131"} if plain == "i" else {plain}
        for other in bare:
            letter, base = (pictures[opened.getGlyphID(cmap[ord(each)])] for each in (char, other))
            assert letter != base, f"{char} is drawn without its accent"


@pytest.mark.parametrize("name", SANS)
def test_every_digit_of_the_sans_has_one_width_and_stands_in_its_middle(name: str) -> None:
    opened = font(name)
    for digit in DIGITS:
        left, right, wide = room(opened, digit)
        assert wide == 503, digit
        assert abs(left - right) <= 1, digit


@pytest.mark.parametrize("name", SANS)
def test_every_pair_of_digits_has_one_width(name: str) -> None:
    widths = {
        first + second: shape(name, first + second)[1] for first in DIGITS for second in DIGITS
    }
    assert {pair: wide for pair, wide in widths.items() if wide != 1006} == {}


@pytest.mark.parametrize("name", SANS)
def test_av_is_still_closer_than_its_widths(name: str) -> None:
    opened = font(name)
    assert shape(name, "AV")[1] < width(opened, "A") + width(opened, "V")


@pytest.mark.parametrize("name", SANS)
def test_the_line_of_the_sans_is_robotos(name: str) -> None:
    opened = font(name)
    line, windows = opened["hhea"], opened["OS/2"]
    assert (line.ascent, line.descent, line.lineGap) == (928, -244, 0)
    assert (windows.sTypoAscender, windows.sTypoDescender, windows.sTypoLineGap) == (928, -244, 0)


@pytest.mark.parametrize("name", SANS)
def test_the_signs_of_the_sans_are_as_narrow_as_letters(name: str) -> None:
    opened = font(name)
    widths = {sign: width(opened, sign) for sign in "£¥¢§¶+=×÷±…\u2212"}
    assert {sign: wide for sign, wide in widths.items() if not 469 <= wide <= 786} == {}
    assert 289 <= width(opened, "°") <= 301


@pytest.mark.parametrize("name", SANS)
def test_both_unicode_hyphens_are_the_plain_one(name: str) -> None:
    cmap = font(name).getBestCmap()
    assert cmap[0x2010] == cmap[0x2011] == cmap[ord("-")]


@pytest.mark.parametrize("name", SANS)
def test_the_sans_has_no_separate_accents(name: str) -> None:
    opened = font(name)
    for table in opened["cmap"].tables:
        assert [hex(code) for code in table.cmap if 0x300 <= code < 0x370] == []


@pytest.mark.parametrize("name", SANS)
def test_an_accented_letter_typed_in_two_parts_is_one_letter(name: str) -> None:
    assert shape(name, "c\u030c") == shape(name, "č")


@pytest.mark.parametrize("name", [*SANS, SERIF])
def test_every_glyph_draws_in_freetype(name: str) -> None:
    opened, pictures = font(name), drawn(name)
    order = opened.getGlyphOrder()
    assert len(pictures) == len(order)
    blank = {order[glyph] for glyph, picture in pictures.items() if not any(picture)}
    spaces = {
        glyph
        for code, glyph in opened.getBestCmap().items()
        if unicodedata.category(chr(code)) in ("Zs", "Cc")
    }
    # Zen Kaku's sign for a missing letter is blank. A phone shows its other fonts' letter instead.
    assert blank <= spaces | {".notdef", "NULL", "nonmarkingreturn"}


@pytest.mark.parametrize("name", [*SANS, SERIF])
def test_every_character_shapes_in_harfbuzz(name: str) -> None:
    opened = font(name)
    for code, glyph in opened.getBestCmap().items():
        if code == SOFT_HYPHEN:
            continue
        glyphs, wide = shape(name, chr(code))
        assert glyphs == [opened.getGlyphID(glyph)], hex(code)
        assert wide == opened["hmtx"][glyph][0], hex(code)


@pytest.mark.parametrize(
    ("name", "joined", "leftover"),
    # The sans keeps its old hyphen, a Japanese character wide, which no text brings up any more.
    [*((name, [], 1) for name in SANS), (SERIF, ["ff", "fi", "fl", "ffi", "ffl"], 0)],
)
def test_every_joined_letter_shapes_in_harfbuzz(
    name: str, joined: list[str], leftover: int
) -> None:
    opened = font(name)
    order, reached = opened.getGlyphOrder(), {".notdef", *opened.getBestCmap().values()}
    for text in joined:
        glyphs, wide = shape(name, text)
        assert len(glyphs) == 1, text
        glyph = order[glyphs[0]]
        assert glyph not in reached, text
        assert wide == opened["hmtx"][glyph][0], text
        reached.add(glyph)
    parts = {
        part for glyph in order for part in opened["glyf"][glyph].getComponentNames(opened["glyf"])
    }
    assert len(set(order) - reached - parts) == leftover


@pytest.mark.parametrize(("name", "project"), [(SANS[0], "Zen"), (SERIF, "Shippori Mincho")])
def test_the_copyright_and_license_stay(name: str, project: str) -> None:
    names = font(name)["name"]
    assert f"The {project} Project Authors" in names.getDebugName(0)
    assert "SIL Open Font License" in names.getDebugName(13)


@pytest.mark.parametrize(
    ("measured", "name"), [("Mincho", SERIF), ("Zen400", SANS[0]), ("Zen500", SANS[1])]
)
def test_the_drawings_hold_the_space_beside_each_character(measured: str, name: str) -> None:
    opened = font(name)
    for char, kept in runpy.run_path(str(INK))["INK"][measured].items():
        assert kept == room(opened, char), char


def test_an_original_that_changed_is_refused(
    tmp_path: Path, monkeypatch: pytest.MonkeyPatch
) -> None:
    monkeypatch.setattr(build.urllib.request, "urlopen", lambda *_, **__: BytesIO(b"another font"))
    with pytest.raises(build.FontError, match="has SHA-256"):
        build.download(build.ORIGINALS[SERIF], tmp_path)
    assert list(tmp_path.iterdir()) == []


def test_check_names_each_file_that_differs(tmp_path: Path) -> None:
    made, kept = tmp_path / "made", tmp_path / "kept"
    for folder in (made, kept):
        folder.mkdir()
        for name in build.ORIGINALS:
            (folder / name).write_text(name)
    build.check(made, kept)

    (kept / SERIF).write_text("edited")
    (kept / SANS[0]).unlink()
    (kept / "extra.ttf").touch()
    with pytest.raises(build.FontError, match=f"extra.ttf, {SERIF}, {SANS[0]}$"):
        build.check(made, kept)
