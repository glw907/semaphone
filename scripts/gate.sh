#!/usr/bin/env bash
set -euo pipefail
# gate.sh: run each file in scripts/gate.d in name order, from the repo root.
# It prints "ok NAME" for each leg that passes and stops at the first that
# fails. To add a leg, add a file. Nothing here changes.

cd "$(dirname "${BASH_SOURCE[0]}")/.."
export LC_ALL=C

shopt -s nullglob
legs=(scripts/gate.d/*.sh)
if [ "${#legs[@]}" -eq 0 ]; then
  echo "gate.sh: scripts/gate.d holds no leg" >&2
  exit 1
fi

for leg in "${legs[@]}"; do
  name="$(basename "$leg" .sh)"
  bash "$leg" || {
    status=$?
    echo "FAIL $name" >&2
    exit "$status"
  }
  echo "ok $name"
done
