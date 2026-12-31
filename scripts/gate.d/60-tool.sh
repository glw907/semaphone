#!/usr/bin/env bash
set -euo pipefail
# The tool leg: the laptop tool lints clean and passes its tests.

ruff check --quiet tool
# --locked fails on an outdated uv.lock, where uv would otherwise rewrite it.
result="$(uv run --locked --project tool pytest tool/tests -q 2>&1)" || {
  echo "$result"
  exit 1
}
