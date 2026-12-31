#!/usr/bin/env bash
set -euo pipefail
# The apps leg: the Kotlin style, the unit tests, Android Lint, and a debug build.
# Then two checks hold the look rules, which Lint doesn't know: a screen takes
# its colors and parts from the design module, and never calls Android.

(cd apps && ./gradlew -q ktlint)
(cd apps && ./gradlew -q testDebugUnitTest :slauncher:lintDebug :slauncher:assembleDebug)

shopt -s extglob
modules=(apps/!(design)/src/main)

# refuse WHY GREP-ARG...: fail when grep finds a line in any module but design.
# Only grep's exit 1 means that it looked and found none, so an error fails too.
refuse() {
  local why="$1" status=0
  shift
  grep -rn "$@" "${modules[@]}" || status=$?
  if [ "$status" -ne 1 ]; then
    echo "70-apps: $why" >&2
    exit 1
  fi
}

refuse "colors and page parts come from the design module" \
  --include='*.kt' -e 'Color(0x' -e 'Scaffold(' -e 'MaterialTheme'
refuse "a screen file never calls Android" \
  --include='*Screen.kt' -e '^import android\.'
