"""Our Shippori Mincho: accented letters, and signs of a Latin width."""

from pathlib import Path

from accents import ACUTE, Accents
from face import Face, bar, polygon
from fontTools.pens.basePen import AbstractPen
from fontTools.ttLib import TTFont

DIERESIS = "\u00a8"


def _keep(code: int) -> bool:
    """Keep the Latin letters and the signs that go with them."""
    return (
        code < 0x250
        # Without the separate accents from 0x300 on. An accented letter we lack then comes whole from
        # the phone's font, and never as our letter under an accent set in the wrong place.
        or 0x2B0 <= code < 0x300
        or 0x1E00 <= code < 0x1F00
        # Without three signs that are drawn for Japanese.
        or (0x2010 <= code < 0x2030 and code not in (0x2020, 0x2021, 0x2025))
        or code in (0x2039, 0x203A, 0x20AC, 0x2122)
    )


def build(source: Path) -> TTFont:
    face = Face(source, _keep)
    _SerifAccents(face).add_all()
    for sign in "£¥¢§¶¬±×÷":
        face.trim(sign, 45)
    return face.font


class _SerifAccents(Accents):
    double_acute = (-62, 72)
    double_acute_scale = 0.85
    apostrophe_room = 70

    def breve(self, pen: AbstractPen, x: float, y: float) -> None:
        pen.moveTo((x - 108, y + 98))
        pen.lineTo((x - 93, y + 98))
        pen.curveTo((x - 78, y + 52), (x - 45, y + 44), (x, y + 44))
        pen.curveTo((x + 45, y + 44), (x + 78, y + 52), (x + 93, y + 98))
        pen.lineTo((x + 108, y + 98))
        pen.curveTo((x + 102, y + 28), (x + 58, y - 12), (x, y - 12))
        pen.curveTo((x - 58, y - 12), (x - 102, y + 28), (x - 108, y + 98))
        pen.closePath()

    def dot(self, pen: AbstractPen, x: float, y: float) -> None:
        self.mark(pen, ".", x, y)

    def ogonek(self, pen: AbstractPen, base: str) -> None:
        box = self.face.box(base)
        x = {
            "a": box.right - 45,
            "e": box.middle + 75,
            "i": box.middle + 25,
            "u": box.right - 45,
            "A": box.right - 95,
            "E": box.right - 70,
            "I": box.middle + 30,
            "U": box.middle + 30,
        }[base]
        pen.moveTo((x + 14, 14))
        pen.curveTo((x - 20, -26), (x - 44, -74), (x - 44, -110))
        pen.curveTo((x - 44, -146), (x - 8, -152), (x + 46, -122))
        pen.lineTo((x + 54, -134))
        pen.curveTo((x + 22, -176), (x - 20, -190), (x - 52, -184))
        pen.curveTo((x - 92, -176), (x - 106, -138), (x - 98, -102))
        pen.curveTo((x - 86, -52), (x - 50, -8), (x - 16, 14))
        pen.closePath()

    def add_particular(self) -> None:
        def slash(pen: AbstractPen, x: float, y: float, half: float, rise: float) -> None:
            polygon(
                pen,
                (x - half, y - rise - 20),
                (x - half, y - rise + 20),
                (x + half, y + rise + 20),
                (x + half, y + rise - 20),
            )

        self.add_one("ł", "l", lambda pen, _: slash(pen, 161, 372, 112, 62))
        self.add_one("Ł", "L", lambda pen, _: slash(pen, 204, 375, 135, 75))
        self.add_one("đ", "d", lambda pen, _: bar(pen, 318, 578, 562, 614))
        self.add_one("Đ", "D", lambda pen, _: bar(pen, 42, 346, 352, 382))
        self.add(
            "Ĺ", lambda pen, base: self.mark(pen, ACUTE, self.center(base) - 60, self.over(base))
        )
        self.add(
            "Ÿ", lambda pen, base: self.mark(pen, DIERESIS, self.center(base), self.over(base))
        )
