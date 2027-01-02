#!/usr/bin/env bash
set -euo pipefail
# The parts leg: an app draws only with the shared parts. A look that design lacks
# is added there, by docs/code-rules.md, "Structure of the apps", rule 10.

python3 scripts/check_parts.py apps
