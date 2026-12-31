#!/usr/bin/env python3
"""Find private terms in this repo's files and commit messages.

The terms live outside the repo, one a line. A hit prints a term's line number
in that file and never the term. Exit 0 means no hit, 1 a hit, and 2 that the
scan couldn't run.
"""

import argparse
import os
import re
import subprocess
import sys
from collections.abc import Iterator
from pathlib import Path

TERMS = Path.home() / "Backups/semaphone/scan-terms.txt"

type Terms = dict[int, re.Pattern[str]]


class ScanError(Exception):
    """A reason the scan can't give an answer."""


def load_terms(path: Path) -> Terms:
    """Map each term's line number to a pattern that matches it in any case."""
    # The error's text is left out: a decoding error quotes the file's bytes.
    try:
        lines = path.read_text(encoding="utf-8-sig").split("\n")
    except (OSError, UnicodeDecodeError):
        raise ScanError(f"can't read the terms file {path}") from None
    terms = {
        number: re.compile(re.escape(line.strip()), re.IGNORECASE)
        for number, line in enumerate(lines, 1)
        if line.strip() and not line.startswith("#")
    }
    if not terms:
        raise ScanError(f"the terms file {path} holds no term")
    return terms


def redact(label: str, terms: Terms) -> str:
    """Hide any term in a file's name, which a hit would otherwise print."""
    for number, pattern in terms.items():
        label = pattern.sub(f"[term {number}]", label)
    return label


def hits(label: str, data: bytes, terms: Terms) -> Iterator[str]:
    label = redact(label, terms)
    # Only a newline ends a line, so the numbers agree with grep and git.
    for line_number, line in enumerate(data.decode(errors="replace").split("\n"), 1):
        for number, pattern in terms.items():
            if pattern.search(line):
                yield f"{label}:{line_number}: term {number}"


def git(*args: str) -> bytes:
    done = subprocess.run(["git", *args], check=False, capture_output=True)
    if done.returncode:
        raise ScanError(f"git {args[0]} failed: {os.fsdecode(done.stderr).strip()}")
    return done.stdout


def scan_files(terms: Terms) -> Iterator[str]:
    root = Path(os.fsdecode(git("rev-parse", "--show-toplevel")).removesuffix("\n"))
    names = git("-C", str(root), "ls-files", "-z").split(b"\0")
    for name in filter(None, map(os.fsdecode, names)):
        # A file's name is public too. Its hits are given as line 0.
        for number, pattern in terms.items():
            if pattern.search(name):
                yield f"{redact(name, terms)}:0: term {number}"
        path = root / name
        # Git stores a link as the path it points to, which may lead outside.
        if path.is_symlink():
            yield from hits(name, os.fsencode(os.readlink(path)), terms)
        elif path.is_file():
            yield from hits(name, path.read_bytes(), terms)


def scan_messages(terms: Terms) -> Iterator[str]:
    log = git("log", "-z", "--no-show-signature", "--format=%H%n%B")
    for entry in filter(None, log.split(b"\0")):
        commit, _, message = entry.partition(b"\n")
        yield from hits(f"commit {commit.decode()}", message, terms)


def scan(text: str | None, terms: Terms) -> Iterator[str]:
    if text is None:
        yield from scan_files(terms)
        yield from scan_messages(terms)
    elif text == "-":
        yield from hits(text, sys.stdin.buffer.read(), terms)
    else:
        yield from hits(text, Path(text).read_bytes(), terms)


def main() -> int:
    parser = argparse.ArgumentParser(description="Find private terms before they are public.")
    parser.add_argument("--terms", type=Path, default=TERMS, help="the terms file")
    parser.add_argument("--text", metavar="FILE", help="read only FILE, or - for standard input")
    args = parser.parse_args()
    sys.stdout.reconfigure(errors="backslashreplace")

    found = False
    try:
        for hit in scan(args.text, load_terms(args.terms)):
            found = True
            print(hit)
    except (ScanError, OSError) as error:
        print(f"scan.py: {error}", file=sys.stderr)
        return 2
    return int(found)


if __name__ == "__main__":
    sys.exit(main())
