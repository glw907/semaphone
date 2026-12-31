#!/usr/bin/env bash
set -euo pipefail
# The scripts leg: lint every shell script in the repo and the Python in
# scripts/, then run the scripts' tests.

# --others takes in a new script that isn't staged yet.
git ls-files -z --cached --others --exclude-standard -- '*.sh' | xargs -0 shellcheck
ruff check --quiet scripts
python3 -m unittest discover -s scripts/tests
