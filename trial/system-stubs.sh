#!/usr/bin/env bash
# Fetches Google's definitions of the calls open to system apps, which the public SDK leaves out.
set -euo pipefail
dir="$HOME/.cache/semaphone-trial/android-system-stubs-37.0"
url='https://android.googlesource.com/platform/prebuilts/sdk/+/refs/tags/android-17.0.0_r1/37.0/system/android.jar?format=TEXT'
sum=49bdde3f7e0a312578f3dc4f327b344ee244a01e39dfedf853373ec135233188
mkdir -p "$dir"
if [[ ! -e "$dir/android.jar" ]]; then
  curl -fsSL --retry 3 "$url" | base64 -d > "$dir/android.jar.part"
  echo "$sum  $dir/android.jar.part" | sha256sum -c --quiet
  mv "$dir/android.jar.part" "$dir/android.jar"
fi
echo "$sum  $dir/android.jar" | sha256sum -c
