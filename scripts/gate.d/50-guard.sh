#!/usr/bin/env bash
set -euo pipefail
# The guard leg: the hook that keeps sessions off phones lints clean and passes
# its tests.

ruff check --quiet .claude/hooks
result="$(python3 -m unittest discover -s .claude/hooks 2>&1)" || {
  echo "$result"
  exit 1
}
