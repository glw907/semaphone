#!/usr/bin/env bash
# Puts Android's definitions of the calls open to system apps, which the public
# SDK leaves out, in Semaphone's cache, and prints the file's path. It copies
# the trial's cached file and never downloads.
set -euo pipefail

url='https://android.googlesource.com/platform/prebuilts/sdk/+/refs/tags/android-17.0.0_r1/37.0/system/android.jar?format=TEXT'
sum=49bdde3f7e0a312578f3dc4f327b344ee244a01e39dfedf853373ec135233188
# apps/build.gradle.kts names this path too.
jar="$HOME/.cache/semaphone/android-system-stubs-37.0/android.jar"
trial="$HOME/.cache/semaphone-trial/android-system-stubs-37.0/android.jar"

# is_ours FILE: whether FILE exists and has the pinned hash.
is_ours() {
  [[ -f "$1" ]] && sha256sum --check --status <<<"$sum  $1"
}

if ! is_ours "$jar"; then
  if ! is_ours "$trial"; then
    {
      echo "system-stubs: no cached android.jar has the pinned hash"
      echo "address: $url"
      echo "sha256:  $sum"
    } >&2
    exit 1
  fi
  mkdir -p "${jar%/*}"
  # The move is one step, so a build that runs at the same time never reads half a file.
  part="$(mktemp "$jar.XXXXXX")"
  trap 'rm -f "$part"' EXIT
  cp "$trial" "$part"
  is_ours "$part"
  mv "$part" "$jar"
fi
echo "$jar"
