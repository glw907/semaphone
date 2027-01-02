#!/usr/bin/env bash
set -euo pipefail
# The apps leg: the Kotlin style, then the unit tests, Android Lint, and a debug
# build of every module. ktlint passes a long comment, so a check here finds one.
# Then two checks hold the look rules, which Lint doesn't know: a screen takes
# its colors and parts from the design module, and never calls Android.

(cd apps && ./gradlew -q ktlint)
(cd apps && ./gradlew -q testDebugUnitTest lintDebug assembleDebug)

# refuse WHY GREP-ARG...: fail when grep finds a line. The folders come last.
# Only grep's exit 1 means that it looked and found none, so an error fails too.
refuse() {
  local why="$1" status=0
  shift
  grep -rn "$@" || status=$?
  if [ "$status" -ne 1 ]; then
    echo "70-apps: $why" >&2
    exit 1
  fi
}

# The gate's C locale would count bytes, and a curly quote is three.
LC_ALL=C.UTF-8 refuse "a Kotlin line holds at most 100 columns" \
  --include='*.kt' -E -e '.{101,}' apps/*/src

shopt -s extglob
modules=(apps/!(design)/src/main)
refuse "colors and page parts come from the design module" \
  --include='*.kt' -e 'Color(0x' -e 'Scaffold(' -e 'MaterialTheme' "${modules[@]}"
refuse "a screen file never calls Android" \
  --include='*Screen.kt' -e '^import android\.' "${modules[@]}"
