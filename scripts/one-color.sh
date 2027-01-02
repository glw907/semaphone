#!/usr/bin/env bash
set -euo pipefail
# one-color.sh: show that every app takes its text color from `design`.
#
# It copies apps/ to a temporary folder and changes Main text there, in the light
# set and the dark one. Then it compares every saved picture with one drawn in the
# new color. Each module with saved pictures must have some that differ. It prints
# a line for each of those modules and exits 1 if one has none. A test stops at its
# first picture that differs, so about half of a module's pictures is the most to expect.
#
# Nothing in the checkout changes. The run builds every app again, which takes
# minutes, so this is no leg of the gate. Run the gate first: a saved picture that
# was already out of date would count here as one that the color changed.

root=$(cd "$(dirname "$0")/.." && pwd)
# /tmp is in memory on Fedora, and the build is large.
copy=$(mktemp -d -p /var/tmp one-color.XXXXXX)
trap 'rm -rf "$copy"' EXIT

tar -C "$root" --exclude=build --exclude=.gradle --exclude=.kotlin -cf - apps | tar -C "$copy" -xf -

# repaint OLD NEW: give Main text another color. OLD says which set it is in.
colors="$copy/apps/design/src/main/kotlin/io/github/glw907/semaphone/design/Colors.kt"
repaint() {
  if ! grep -q "mainText = Color($1)" "$colors"; then
    echo "one-color: no Main text is $1 in Colors.kt, so mend the color in this script" >&2
    exit 1
  fi
  sed -i "s/mainText = Color($1)/mainText = Color($2)/" "$colors"
}
repaint 0xFF1F1C19 0xFFD00000
repaint 0xFFD0CDCA 0xFF00D000

# This is meant to fail. What it leaves in each module says how.
log="$copy/gradle.log"
(cd "$copy/apps" && ./gradlew -q verifyRoborazziDebug --continue) >"$log" 2>&1 || true

status=0
for pictures in "$copy"/apps/*/src/test/snapshots; do
  module=${pictures%/src/test/snapshots}
  saved=$(find "$pictures" -name '*.png' | wc -l)
  differ=0
  drawn="$module/build/outputs/roborazzi"
  # A picture that was never saved leaves a comparison too, and it proves nothing.
  if [ -d "$drawn" ]; then
    while IFS= read -r file; do
      name=${file#"$drawn/"}
      if [ -f "$pictures/${name%_compare.png}.png" ]; then differ=$((differ + 1)); fi
    done < <(find "$drawn" -name '*_compare.png')
  fi
  echo "${module##*/}: $differ of $saved pictures differ"
  if [ "$differ" -eq 0 ]; then status=1; fi
done

if [ "$status" -ne 0 ]; then
  echo "one-color: a module's pictures didn't change. The end of the build's output:" >&2
  tail -n 40 "$log" >&2
fi
exit "$status"
