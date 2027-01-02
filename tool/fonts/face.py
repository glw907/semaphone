"""A published font, cut to the letters we keep, whose letters can be measured, drawn, and added."""

from collections.abc import Callable, Iterator
from contextlib import contextmanager
from pathlib import Path
from typing import NamedTuple

from fontTools import subset
from fontTools.pens.basePen import AbstractPen
from fontTools.pens.boundsPen import BoundsPen
from fontTools.pens.cu2quPen import Cu2QuPen
from fontTools.pens.recordingPen import DecomposingRecordingPen
from fontTools.pens.transformPen import TransformPen
from fontTools.pens.ttGlyphPen import TTGlyphPen
from fontTools.ttLib import TTFont

# Every size in this folder is in the font's units, a thousandth of the letter size.
UNITS = 1000
# Vertical writing, baselines for Japanese, and the list of separate accents. Zen Kaku's list holds
# the ` and ´ that people type, which gives them no width.
DROPPED_TABLES = ["vhea", "vmtx", "BASE", "GDEF"]

type Matrix = tuple[float, float, float, float, float, float]


class Box(NamedTuple):
    """The edges of a letter's ink."""

    left: float
    bottom: float
    right: float
    top: float

    @property
    def width(self) -> float:
        return self.right - self.left

    @property
    def height(self) -> float:
        return self.top - self.bottom

    @property
    def middle(self) -> float:
        return (self.left + self.right) / 2


def is_latin(code: int) -> bool:
    """Say whether a code is a Latin letter, a plain sign, or an accent that stands alone.

    The accents that combine, from 0x300 on, are left out. An accented letter we lack then comes
    whole from the phone's font, and never as our letter under an accent set in the wrong place.
    """
    return code < 0x250 or 0x2B0 <= code < 0x300 or 0x1E00 <= code < 0x1F00


class Face:
    """The font being built. Each letter is named by its character."""

    def __init__(self, source: Path, keep: Callable[[int], bool]) -> None:
        self.font = TTFont(source, recalcTimestamp=False)
        if self.font["head"].unitsPerEm != UNITS:
            raise ValueError(f"{source.name} isn't drawn in {UNITS} units")
        options = subset.Options()
        options.layout_features = ["kern", "ccmp", "case", "liga"]
        options.name_IDs = ["*"]
        options.notdef_outline = True
        options.drop_tables += DROPPED_TABLES
        subsetter = subset.Subsetter(options)
        subsetter.populate(unicodes=[code for code in self.font.getBestCmap() if keep(code)])
        subsetter.subset(self.font)
        self._glyphs = self.font.getGlyphSet()

    def __contains__(self, char: str) -> bool:
        return ord(char) in self.font.getBestCmap()

    def name(self, char: str) -> str:
        return self.font.getBestCmap()[ord(char)]

    def advance(self, char: str) -> int:
        """Return the letter's whole width, with the blank space beside it."""
        return self.font["hmtx"][self.name(char)][0]

    def box(self, char: str) -> Box:
        pen = BoundsPen(self._glyphs)
        self._glyphs[self.name(char)].draw(pen)
        return Box(*pen.bounds)

    def draw(self, char: str, pen: AbstractPen, matrix: Matrix = (1, 0, 0, 1, 0, 0)) -> None:
        """Draw a letter as plain outlines, so that the drawing outlives a change to the letter."""
        outline = DecomposingRecordingPen(self._glyphs)
        self._glyphs[self.name(char)].draw(outline)
        outline.replay(TransformPen(pen, matrix))

    @contextmanager
    def redraw(self, char: str, width: float) -> Iterator[AbstractPen]:
        """Give a pen for a letter's new shape, which takes the old one's place when the block ends.

        A letter the font lacks is added.
        """
        glyph_pen = TTGlyphPen(None)
        yield Cu2QuPen(glyph_pen, max_err=1)
        if char in self:
            name = self.name(char)
        else:
            name = f"x{ord(char):04X}"
            self.map(char, name)
        glyph = glyph_pen.glyph()
        glyph.recalcBounds(self.font["glyf"])
        self.font["glyf"][name] = glyph
        self.font["hmtx"][name] = (round(width), glyph.xMin)

    def place(self, char: str, left: float, width: float) -> None:
        """Move a letter's ink to start at `left`, in a space of the given width."""
        move = round(left - self.box(char).left)
        with self.redraw(char, width) as pen:
            self.draw(char, pen, (1, 0, 0, 1, move, 0))

    def trim(self, char: str, side: float) -> None:
        """Leave the same blank space on each side of a sign."""
        self.place(char, side, self.box(char).width + 2 * side)

    def map(self, char: str, name: str) -> None:
        for table in self.font["cmap"].tables:
            if table.isUnicode():
                table.cmap[ord(char)] = name


def polygon(pen: AbstractPen, *points: tuple[float, float]) -> None:
    pen.moveTo(points[0])
    for point in points[1:]:
        pen.lineTo(point)
    pen.closePath()


def bar(pen: AbstractPen, left: float, bottom: float, right: float, top: float) -> None:
    polygon(pen, (left, bottom), (left, top), (right, top), (right, bottom))
