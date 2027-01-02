"""Our Zen Kaku: accented letters, signs of a Latin width, and digits of one width."""

from pathlib import Path

from accents import ACUTE, Accents, DrawAccent
from face import Face, bar, polygon
from fontTools.otlLib.builder import buildPairPosGlyphsSubtable, buildValue
from fontTools.pens.basePen import AbstractPen
from fontTools.pens.transformPen import TransformPen
from fontTools.ttLib import TTFont
from fontTools.ttLib.tables import otTables

DIGITS = "0123456789"
DIGIT_WIDTH = 503
SIGN_WIDTH = 540
SIGN_INK = 440
# The height that +, -, and the other signs of arithmetic are centered on.
SIGN_MIDDLE = 350
# Roboto's, so that lines keep their height where ours takes its place.
ASCENT, DESCENT = 928, 244
# How far a quarter circle's handles reach, as a part of its radius.
ROUND = 0.5523

PAIR_ADJUSTMENT, EXTENSION = 2, 9


def _keep(code: int) -> bool:
    """Keep the Latin letters, the signs, and the black circle that hides a PIN."""
    return (
        code < 0x250
        # Without the separate accents from 0x300 on. An accented letter we lack then comes whole from
        # the phone's font, and never as our letter under an accent set in the wrong place.
        or 0x2B0 <= code < 0x300
        or 0x1E00 <= code < 0x1F00
        # Without three signs that are drawn for Japanese.
        or (0x2010 <= code < 0x20D0 and code not in (0x2016, 0x2025, 0x203B))
        or code in (0x2122, 0x25CF)
    )


def build(source: Path) -> TTFont:
    face = Face(source, _keep)
    # Measured before the l is redrawn, because its tail makes it wider.
    upright = face.box("l")
    # Strokes across are thinner than upright ones.
    thin = upright.width * 0.86

    _redraw_l(face, thin)
    _redraw_one(face, upright.width, thin)
    _redraw_signs(face, thin)
    _SansAccents(face, upright.width, thin).add_all()
    for digit in DIGITS:
        face.place(digit, (DIGIT_WIDTH - face.box(digit).width) / 2, DIGIT_WIDTH)
    _even_digit_pairs(face)
    _set_line(face.font)
    return face.font


def _redraw_l(face: Face, thin: float) -> None:
    """Give the l a tail, which tells it from a capital I and a 1."""
    left, _, right, top = face.box("l")
    stem = right - left
    tail = thin * 1.05
    outer = 120 + stem * 0.35
    inner_x, inner_y = max(outer - stem, 20), outer - tail
    end = stem * 1.15 + 105
    with face.redraw("l", left * 1.45 + end) as pen:
        pen.moveTo((left, top))
        pen.lineTo((right, top))
        pen.lineTo((right, outer))
        pen.curveTo(
            (right, outer - inner_y * ROUND),
            (right + inner_x * (1 - ROUND), tail),
            (right + inner_x, tail),
        )
        pen.lineTo((left + end, tail))
        pen.lineTo((left + end, 0))
        pen.lineTo((left + outer, 0))
        pen.curveTo((left + outer * (1 - ROUND), 0), (left, outer * (1 - ROUND)), (left, outer))
        pen.closePath()


def _redraw_one(face: Face, stem: float, thin: float) -> None:
    middle = face.box("1").right - stem / 2
    half = 150 + stem * 0.12
    with face.redraw("1", DIGIT_WIDTH) as pen:
        face.draw("1", pen)
        bar(pen, middle - half, 0, middle + half, thin)


def _redraw_signs(face: Face, thin: float) -> None:
    """Narrow the signs, which came with a Japanese character's width."""
    left = (SIGN_WIDTH - SIGN_INK) / 2

    def across(pen: AbstractPen, y: float) -> None:
        bar(pen, left, y - thin / 2, left + SIGN_INK, y + thin / 2)

    def plus(pen: AbstractPen, y: float = SIGN_MIDDLE, size: float = SIGN_INK) -> None:
        x, t, h = SIGN_WIDTH / 2, thin / 2, size / 2
        polygon(
            pen,
            *((x - h, y - t), (x - h, y + t), (x - t, y + t)),
            *((x - t, y + h), (x + t, y + h), (x + t, y + t)),
            *((x + h, y + t), (x + h, y - t), (x + t, y - t)),
            *((x + t, y - h), (x - t, y - h), (x - t, y - t)),
        )

    with face.redraw("+", SIGN_WIDTH) as pen:
        plus(pen)
    with face.redraw("\u2212", SIGN_WIDTH) as pen:
        across(pen, SIGN_MIDDLE)
    with face.redraw("×", SIGN_WIDTH) as pen:
        # A plus turned an eighth of a circle about its middle.
        turn, x, y = 0.5**0.5, SIGN_WIDTH / 2, SIGN_MIDDLE
        matrix = (turn, turn, -turn, turn, x - turn * x + turn * y, y - turn * x - turn * y)
        plus(TransformPen(pen, matrix), size=SIGN_INK * 0.9)
    with face.redraw("÷", SIGN_WIDTH) as pen:
        across(pen, SIGN_MIDDLE)
        dot = face.box(".")
        move_x = SIGN_WIDTH / 2 - dot.middle
        move_y = SIGN_MIDDLE - (dot.bottom + dot.top) / 2
        for away in (-165, 165):
            face.draw(".", pen, (1, 0, 0, 1, move_x, move_y + away))
    with face.redraw("=", SIGN_WIDTH) as pen:
        across(pen, SIGN_MIDDLE - 90)
        across(pen, SIGN_MIDDLE + 90)
    with face.redraw("±", SIGN_WIDTH) as pen:
        plus(pen, SIGN_MIDDLE + 60, SIGN_INK * 0.92)
        across(pen, SIGN_MIDDLE - 250)
    for sign in "£¥¢§¶¬°":
        face.trim(sign, 40)
    step = face.advance(".")
    with face.redraw("…", 3 * step) as pen:
        for index in range(3):
            face.draw(".", pen, (1, 0, 0, 1, index * step, 0))
    # The font's U+2010 is a Japanese character wide, and would show at every line break.
    for hyphen in "\u2010\u2011":
        face.map(hyphen, face.name("-"))


class _SansAccents(Accents):
    double_acute_scale = 1

    def __init__(self, face: Face, stem: float, thin: float) -> None:
        super().__init__(face)
        self.stem = stem
        self.thin = thin
        self.double_acute = (-74 - stem * 0.12, 84 + stem * 0.12)
        self.apostrophe_room = 70 + stem * 0.6

    def center(self, base: str) -> float:
        return self._upright(base) if base == "l" else super().center(base)

    def foot(self, base: str) -> float:
        return self._upright(base) if base == "r" else super().foot(base)

    def _upright(self, base: str) -> float:
        """Return the middle of the upright stroke that a letter starts with."""
        return self.face.box(base).left + self.stem / 2

    def right(self, base: str) -> float:
        # The l's tail is far below an apostrophe.
        return self.face.box(base).left + self.stem if base == "l" else super().right(base)

    def breve(self, pen: AbstractPen, x: float, y: float) -> None:
        half, height, thick = 115, 92, self.thin * 0.9
        inner = half - thick
        pen.moveTo((x - half, y + height))
        pen.curveTo(
            (x - half, y - height * 0.33), (x + half, y - height * 0.33), (x + half, y + height)
        )
        pen.lineTo((x + inner, y + height))
        pen.curveTo(
            (x + inner, y + height * 0.3), (x - inner, y + height * 0.3), (x - inner, y + height)
        )
        pen.closePath()

    def dot(self, pen: AbstractPen, x: float, y: float) -> None:
        radius = self.stem * 0.62
        y += radius
        handle = radius * ROUND
        pen.moveTo((x + radius, y))
        pen.curveTo((x + radius, y - handle), (x + handle, y - radius), (x, y - radius))
        pen.curveTo((x - handle, y - radius), (x - radius, y - handle), (x - radius, y))
        pen.curveTo((x - radius, y + handle), (x - handle, y + radius), (x, y + radius))
        pen.curveTo((x + handle, y + radius), (x + radius, y + handle), (x + radius, y))
        pen.closePath()

    def ogonek(self, pen: AbstractPen, base: str) -> None:
        # How far inside the letter's right edge the hook hangs.
        inside = {"e": 130, "U": 230, "i": self.stem * 0.55, "I": self.stem * 0.55}.get(base, 40)
        x = self.face.box(base).right - inside
        thick = self.thin * 0.9
        pen.moveTo((x - thick * 0.5, 8))
        pen.curveTo((x - 95, -60), (x - 90, -175), (x + 45, -160))
        pen.lineTo((x + 45, -160 + thick * 0.85))
        pen.curveTo((x - 25, -118), (x - 10, -55), (x + thick * 0.6, 8))
        pen.closePath()

    def add_particular(self) -> None:
        def slash(shift: float, half: float) -> DrawAccent:
            def draw(pen: AbstractPen, base: str) -> None:
                x, y = self._upright(base) + shift, self.cap_height / 2
                rise, thick = 85, self.thin * 1.15
                polygon(
                    pen,
                    (x - half, y - rise),
                    (x - half, y - rise + thick),
                    (x + half, y + rise),
                    (x + half, y + rise - thick),
                )

            return draw

        thick = min(self.thin, 40 + self.thin * 0.2)

        def bar_d(pen: AbstractPen, base: str) -> None:
            box = self.face.box(base)
            y = box.top - 130
            bar(pen, box.right - self.stem - 150, y, box.right + 70, y + thick)

        def bar_capital_d(pen: AbstractPen, base: str) -> None:
            left, y = self.face.box(base).left, self.cap_height / 2 - self.thin / 2
            bar(pen, left - 65, y, left + 230, y + thick)

        def bar_h(pen: AbstractPen, base: str) -> None:
            box = self.face.box(base)
            y = box.top - 130
            bar(pen, box.left - 70, y, box.left + self.stem + 150, y + thick)

        def acute(pen: AbstractPen, base: str) -> None:
            self.mark(pen, ACUTE, self._upright(base) + 60, self.over(base))

        self.add_one("ł", "l", slash(shift=0, half=100))
        self.add_one("Ł", "L", slash(shift=25, half=115))
        self.add_one("đ", "d", bar_d)
        self.add_one("Đ", "D", bar_capital_d)
        self.add_one("ħ", "h", bar_h)
        self.add("Ĺ", acute)


def _even_digit_pairs(face: Face) -> None:
    """Stop the font from moving some pairs of digits together.

    The first table that holds a pair wins, so a table of zeros goes ahead of the font's spacing.
    """
    digits = [face.name(digit) for digit in DIGITS]
    zero = buildValue({"XAdvance": 0})
    pairs = {(first, second): (zero, None) for first in digits for second in digits}
    for lookup in face.font["GPOS"].table.LookupList.Lookup:
        kinds = {getattr(table, "ExtSubTable", table).LookupType for table in lookup.SubTable}
        if kinds != {PAIR_ADJUSTMENT}:
            continue
        table = buildPairPosGlyphsSubtable(pairs, face.font.getReverseGlyphMap())
        if lookup.LookupType == EXTENSION:
            extension = otTables.ExtensionPos()
            extension.Format = 1
            extension.ExtensionLookupType = PAIR_ADJUSTMENT
            extension.ExtSubTable = table
            table = extension
        lookup.SubTable.insert(0, table)
        lookup.SubTableCount = len(lookup.SubTable)


def _set_line(font: TTFont) -> None:
    line, windows = font["hhea"], font["OS/2"]
    line.ascent = windows.sTypoAscender = ASCENT
    line.descent = windows.sTypoDescender = -DESCENT
    line.lineGap = windows.sTypoLineGap = 0
    windows.usWinAscent = 1100
    windows.usWinDescent = 300
