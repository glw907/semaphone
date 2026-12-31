#!/usr/bin/env bash
set -euo pipefail
# The addon leg: the add-on's three scripts lint clean as plain sh, and they
# pass their tests on a made-up phone.

shellcheck --shell=sh addon/update-binary addon/60-semaphone.sh addon/font-edit.sh
ruff check --quiet addon
result="$(python3 -m unittest discover -s addon/tests 2>&1)" || {
  echo "$result"
  exit 1
}
