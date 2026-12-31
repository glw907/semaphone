#!/usr/bin/env bash
set -euo pipefail
# The scan leg: no tracked file or commit message holds a private term. Its
# terms file is only on the laptop, so this leg fails on any other machine.

python3 scripts/scan.py
