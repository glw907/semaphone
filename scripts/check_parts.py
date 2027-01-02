#!/usr/bin/env python3
"""Find app code that draws with anything but the shared parts in design.

Every .kt file under APPS/MODULE/src/main is read, for each module but design. A
name counts in an import, under an alias, in a `*` import, and written in full.
Exit 0 means no hit, 1 a hit, and 2 that the check couldn't run.

MODULE/parts-exempt.txt names the files that can't pass yet, one a line, as paths
from MODULE. A named file that is missing, or that would pass, is a hit too, so the
list only shrinks.

It misses a right part in the wrong place, wrong words, a color or size in an app's
res/, a name reached by reflection, a module with no src/main, and test code. It
also misses Java code, any source folder but main, and a dialog or Back handler
that REFUSED doesn't name, such as DatePickerDialog or OnBackPressedCallback.
"""

import argparse
import re
import sys
from collections.abc import Iterator
from pathlib import Path

# An entry covers the name itself and everything inside it.
ALLOWED = (
    "androidx.compose.runtime",
    "androidx.compose.ui.Modifier",
    "androidx.compose.ui.focus",
    "androidx.compose.ui.tooling.preview",
    # An app hands a loaded picture to the grid.
    "androidx.compose.ui.graphics.ImageBitmap",
    "androidx.compose.ui.graphics.asImageBitmap",
)
REFUSED = (
    "androidx.compose",
    "android.widget",
    "android.webkit",
    "android.app.AlertDialog",
    "android.app.Dialog",
    "com.google.android.material",
    "androidx.appcompat",
    # An app's Back goes through PageStack and BackAsks.
    "androidx.navigation3.ui",
    "androidx.activity.compose.BackHandler",
    "androidx.activity.compose.PredictiveBackHandler",
)
# Each of these imports brings in a refused name.
REFUSED_STARS = {name.rpartition(".")[0] + ".*" for name in REFUSED}

# What to look for next, by what the reader is inside of. A brace is code.
TOKENS = {
    "{": re.compile(r"""//[^\n]*|/\*|\$*(?:\"""|")|'(?:\\.|[^\\'\n])*'|`[^`\n]*`|[{}]"""),
    "/*": re.compile(r"/\*|\*/"),
    '"': re.compile(r'\\.|\$+\{|"'),
    '"""': re.compile(r'\$+\{|"{3,}'),
}
# Kotlin lets a name break before or after a dot.
NAME = re.compile(r"(\bpackage\s+)?\b(\w+(?:\s*\.\s*\w+)+(?:\s*\.\s*\*)?)")


class CheckError(Exception):
    """A reason the check can't give an answer."""


def code(text: str) -> str:
    """Blank the comments and the words in strings, and keep each line's number.

    The code inside a string's `${}` stays. Backticks go, because a name means the
    same without them.
    """
    kept: list[str] = []
    # A string that opens with two dollars needs two before a brace that holds code.
    code_mode = ("{", 0)
    inside = [code_mode]
    at = 0
    while token := TOKENS[inside[-1][0]].search(text, at):
        before, mark = text[at : token.start()], token[0].lstrip("$")
        dollars = len(token[0]) - len(mark)
        in_code = inside[-1] == code_mode
        kept.append(before if in_code else "\n" * before.count("\n"))
        # The spaces keep the names on both sides apart.
        if mark[0] == "`":
            kept.append(f" {mark.strip('`')} ")
        else:
            kept.append(mark if mark in ("{", "}", '"') else " ")
        if mark == "{":
            if in_code or dollars >= inside[-1][1]:
                inside.append(code_mode)
        elif mark == "/*" or (in_code and mark in TOKENS):
            inside.append((mark, max(dollars, 1)))
        elif mark in ("}", "*/") or (not in_code and mark[0] == '"'):
            # A file with one brace too many doesn't compile. Read on as code.
            inside = inside[:-1] or [code_mode]
        at = token.end()
    if inside[-1] == code_mode:
        kept.append(text[at:])
    return "".join(kept)


def covered(name: str, entries: tuple[str, ...]) -> bool:
    return any(f"{name}.".startswith(f"{entry}.") for entry in entries)


def refused(name: str) -> bool:
    if covered(name, ALLOWED):
        return False
    return covered(name, REFUSED) or name in REFUSED_STARS


def refusals(path: Path) -> Iterator[tuple[int, str]]:
    """Give each refused name in the file, with its line number."""
    text = code(path.read_text(encoding="utf-8"))
    for match in NAME.finditer(text):
        name = re.sub(r"\s", "", match[2])
        # A file sees every name in its own package, as if by a `*` import.
        if refused(name) or (match[1] and refused(f"{name}.*")):
            yield text.count("\n", 0, match.start(2)) + 1, name


def check_module(module: Path, use_exemptions: bool) -> Iterator[str]:
    exemptions = module / "parts-exempt.txt"
    exempt: list[str] = []
    if exemptions.exists():
        if use_exemptions:
            exempt = exemptions.read_text(encoding="utf-8").splitlines()
        else:
            yield f"{exemptions}: no file may be exempt"

    sources = {str(path.relative_to(module)): path for path in module.glob("src/main/**/*.kt")}
    for number, name in enumerate(exempt, 1):
        if name not in sources:
            yield f"{exemptions}:{number}: no such file under src/main: {name}"
        elif name in exempt[: number - 1]:
            yield f"{exemptions}:{number}: named twice: {name}"
        elif not any(refusals(sources[name])):
            yield f"{exemptions}:{number}: passes now, so take it off the list: {name}"
    for name in sorted(sources.keys() - set(exempt)):
        for line, found in refusals(sources[name]):
            yield f"{sources[name]}:{line}: not from the shared parts: {found}"


def check(apps: Path, use_exemptions: bool) -> Iterator[str]:
    if not any(apps.glob("*/src/main/**/*.kt")):
        raise CheckError(f"no app code under {apps}")
    for module in sorted(apps.iterdir()):
        if module.is_dir() and module.name != "design":
            yield from check_module(module, use_exemptions)


def main() -> int:
    parser = argparse.ArgumentParser(description="Hold app code to the parts in apps/design.")
    parser.add_argument("apps", type=Path, help="the folder that holds the modules")
    parser.add_argument(
        "--no-exemptions", action="store_true", help="fail if any parts-exempt.txt exists"
    )
    args = parser.parse_args()

    found = False
    try:
        for hit in check(args.apps, not args.no_exemptions):
            found = True
            print(hit)
    except (CheckError, OSError, UnicodeDecodeError) as error:
        print(f"check_parts.py: {error}", file=sys.stderr)
        return 2
    return int(found)


if __name__ == "__main__":
    sys.exit(main())
