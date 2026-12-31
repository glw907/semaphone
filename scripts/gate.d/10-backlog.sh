#!/usr/bin/env bash
set -euo pipefail
# The backlog leg: BACKLOG.md and its archive follow the shared grammar.
# check-backlog comes with the standards plugin, on the path in Claude Code.

# Without an archive, check-backlog prints "not adopted" and still exits 0, so
# only "ok" passes.
result="$(check-backlog)" && [ "$result" = ok ] || {
  echo "$result"
  exit 1
}
