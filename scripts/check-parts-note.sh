#!/usr/bin/env bash
set -euo pipefail
# check-parts-note.sh: when the commits since BASE change an app's Kotlin code,
# one of them carries a "Parts:" trailer with words in it. The shared parts, the
# catalog that shows them, and the test app don't count as apps.
#
# Usage: check-parts-note.sh [BASE], where BASE is origin/main by default.

base="${1:-origin/main}"

changed="$(git log --no-merges --format= --name-only "$base..HEAD" -- \
  ':(glob)apps/*/src/main/**/*.kt' \
  ':(exclude)apps/design' ':(exclude)apps/catalog' ':(exclude)apps/probe')"
[ -n "$changed" ] || exit 0

note="$(git log --no-merges --format='%(trailers:key=Parts,valueonly)' "$base..HEAD")"
if [ -z "${note//[[:space:]]/}" ]; then
  echo "These commits change an app, and none has a \"Parts:\" line. Say what was missing, wrong, or awkward" >&2
  echo "in the shared parts, by docs/code-rules.md, \"Improving the parts\"." >&2
  exit 1
fi
