"""The accented letters that both typefaces lack, built from each font's letters and accents."""

import unicodedata
from abc import ABC, abstractmethod
from collections.abc import Callable

from face import Face
from fontTools.pens.basePen import AbstractPen
from fontTools.pens.reverseContourPen import ReverseContourPen

DOTLESS_I = "\u0131"
CIRCUMFLEX, ACUTE, CEDILLA = "\u02c6", "\u00b4", "\u00b8"
RING, MACRON, TILDE = "\u02da", "\u00af", "\u02dc"
COMMA, APOSTROPHE = ",", "\u2019"

# Draws an accent for the plain letter it is given.
type DrawAccent = Callable[[AbstractPen, str], None]


def plain(char: str) -> str:
    """Return the letter under an accent."""
    return unicodedata.normalize("NFD", char)[0]


class Accents(ABC):
    """Adds the letters. Each typeface says how its accents differ."""

    # How far each acute of a double acute stands from the letter's middle, and how wide it is drawn.
    double_acute: tuple[float, float]
    double_acute_scale: float
    # What a letter gains in width for the apostrophe beside it, as in the Czech d and t.
    apostrophe_room: float

    def __init__(self, face: Face) -> None:
        self.face = face
        self.cap_height = face.box("H").top
        circumflex = face.box(CIRCUMFLEX).height
        # Where the font sets the foot of an accent over a small letter and over a capital.
        self._over_small = face.box("ê").top - circumflex
        self._over_capital = face.box("Ê").top - circumflex

    @abstractmethod
    def breve(self, pen: AbstractPen, x: float, y: float) -> None: ...

    @abstractmethod
    def dot(self, pen: AbstractPen, x: float, y: float) -> None: ...

    @abstractmethod
    def ogonek(self, pen: AbstractPen, base: str) -> None: ...

    @abstractmethod
    def add_particular(self) -> None:
        """Add the letters whose drawing the two typefaces don't share."""

    def center(self, base: str) -> float:
        """Return the middle of the part of a letter that an accent above it lines up with."""
        return self.face.box(base).middle

    def foot(self, base: str) -> float:
        """Return the middle of the part of a letter that an accent below it lines up with."""
        return self.center(base)

    def right(self, base: str) -> float:
        """Return where the ink ends at the height of an apostrophe."""
        return self.face.box(base).right

    def over(self, base: str) -> float:
        """Return the height of the foot of an accent over a letter."""
        return self._over_capital if base.isupper() else self._over_small

    def mark(
        self,
        pen: AbstractPen,
        accent: str,
        x: float,
        y: float,
        *,
        scale: float = 1,
        flip: bool = False,
    ) -> None:
        """Draw an accent with its middle at `x` and its foot at `y`."""
        box = self.face.box(accent)
        across = x - box.middle * scale
        if flip:
            # Turning a shape over reverses its outline, which would then cut a hole.
            pen = ReverseContourPen(pen)
            self.face.draw(accent, pen, (scale, 0, 0, -1, across, y + box.top))
        else:
            self.face.draw(accent, pen, (scale, 0, 0, 1, across, y - box.bottom))

    def above(
        self, accent: str, *, shift: float = 0, lift: float = 0, flip: bool = False
    ) -> DrawAccent:
        """Return a function that draws an accent over the middle of a letter."""
        return lambda pen, base: self.mark(
            pen, accent, self.center(base) + shift, self.over(base) + lift, flip=flip
        )

    def add(
        self, letters: str, draw: DrawAccent, *, dotless: bool = False, wider: float = 0
    ) -> None:
        """Add each of the letters that the font lacks.

        Args:
            letters: The accented letters, each with the plain letter that Unicode gives it.
            draw: Draws the accent.
            dotless: Whether the accent takes the place of the dot of an i.
            wider: What each letter gains in width.
        """
        for char in letters:
            if char not in self.face:
                base = plain(char)
                self.add_one(char, DOTLESS_I if dotless and base == "i" else base, draw, wider)

    def add_one(self, char: str, base: str, draw: DrawAccent, wider: float = 0) -> None:
        with self.face.redraw(char, self.face.advance(base) + wider) as pen:
            self.face.draw(base, pen)
            draw(pen, base)

    def add_all(self) -> None:
        self._add_above()
        self._add_below()
        self._add_beside()
        self.add_particular()

    def _add_above(self) -> None:
        def double_acute(pen: AbstractPen, base: str) -> None:
            for shift in self.double_acute:
                x = self.center(base) + shift
                self.mark(pen, ACUTE, x, self.over(base), scale=self.double_acute_scale)

        def acute_on_l(pen: AbstractPen, base: str) -> None:
            rise = self.face.box(base).top - self.face.box("x").top
            self.mark(pen, ACUTE, self.center(base) + 20, self.over(base) + rise)

        def breve(pen: AbstractPen, base: str) -> None:
            self.breve(pen, self.center(base), self.over(base))

        def dot(pen: AbstractPen, base: str) -> None:
            self.dot(pen, self.center(base), self.over(base))

        def turned_comma(pen: AbstractPen, base: str) -> None:
            box, scale = self.face.box(APOSTROPHE), 0.85
            x = self.center(base) + scale * box.middle
            y = self.over(base) + scale * box.top
            self.face.draw(APOSTROPHE, pen, (-scale, 0, 0, -scale, x, y))

        self.add("čěňřšžČĚŇŘŠŽĎŤ", self.above(CIRCUMFLEX, flip=True))
        self.add("ćńśźŕĆŃŚŹŔ", self.above(ACUTE, shift=20))
        self.add("őűŐŰ", double_acute)
        self.add("ĺ", acute_on_l)
        self.add("ŵŷŴŶĝĜĉĈŝŜĤ", self.above(CIRCUMFLEX))
        self.add("ůŮ", self.above(RING))
        self.add("āēīōūĀĒĪŌŪ", self.above(MACRON, lift=20), dotless=True)
        self.add("ĩũĨŨ", self.above(TILDE), dotless=True)
        self.add("ğăĭŭŏĕĞĂĬŬŎĔ", breve, dotless=True)
        self.add("żėċġŻİĖĊĠ", dot)
        self.add("ģ", turned_comma)

    def _add_below(self) -> None:
        def cedilla(pen: AbstractPen, base: str) -> None:
            self.mark(pen, CEDILLA, self.foot(base), self.face.box("ç").bottom)

        def comma(pen: AbstractPen, base: str) -> None:
            y = -60 - self.face.box(COMMA).height
            self.mark(pen, COMMA, self.foot(base), y, scale=0.85)

        self.add("şţŞŢ", cedilla)
        self.add("ąęĄĘįĮųŲ", self.ogonek)
        self.add("șțȘȚņļķŅĻĶŗŖĢ", comma)

    def _add_beside(self) -> None:
        box = self.face.box(APOSTROPHE)

        def apostrophe(gap: float) -> DrawAccent:
            return lambda pen, base: self.mark(
                pen,
                APOSTROPHE,
                self.right(base) + gap + box.width * 0.4,
                self.cap_height - box.height * 0.8,
                scale=0.8,
            )

        self.add("ďľ", apostrophe(55), wider=self.apostrophe_room)
        self.add("ť", apostrophe(25), wider=self.apostrophe_room)
        # The capital L has room for it over its foot.
        self.add("Ľ", apostrophe(-110))
