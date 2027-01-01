#!/usr/bin/env bash
set -euo pipefail
# The pictures leg: draws each screen again and compares it with its saved
# picture. README.md says how to renew one after a change you meant to make.

(cd apps && ./gradlew -q verifyRoborazziDebug)
