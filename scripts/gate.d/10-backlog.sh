#!/usr/bin/env bash
set -euo pipefail
# The backlog leg: BACKLOG.md and its archive follow the shared grammar.
# check-backlog comes with the standards plugin, on the path in Claude Code.

result="$(check-backlog)" || {
  status=$?
  echo "$result"
  exit "$status"
}
# Without an archive, check-backlog prints "not adopted" and still exits 0.
if [ "$result" != ok ]; then
  echo "$result"
  exit 1
fi
