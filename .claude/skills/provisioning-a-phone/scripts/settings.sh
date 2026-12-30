#!/usr/bin/env bash
# Applies references/settings.tsv to one phone, or checks the phone against it.
# Usage: settings.sh apply|check SERIAL
# Exit status: 0 when every value on the phone matches, 1 when any differs, 2 on bad usage.
set -euo pipefail

mode=${1:-} serial=${2:-}
if [[ ! $mode =~ ^(apply|check)$ || -z $serial ]]; then
  echo "usage: settings.sh apply|check SERIAL" >&2
  exit 2
fi
table=$(dirname "$(readlink -f "$0")")/../references/settings.tsv

# adb reads stdin, so without /dev/null it would swallow the rest of the table.
phone() { adb -s "$serial" shell "$1" </dev/null; }

bad=0 rows=0
while IFS=$'\t' read -r provider namespace key value _; do
  [[ -z $provider || $provider == \#* ]] && continue
  flag=
  [[ $provider == lineage ]] && flag='--lineage '
  # The phone's shell parses the command again, so the value is quoted for it.
  [[ $mode == apply ]] && phone "settings put ${flag}$namespace $key '$value'"
  actual=$(phone "settings get ${flag}$namespace $key" | tr -d '\r')
  rows=$((rows + 1))
  if [[ $actual != "$value" ]]; then
    printf 'DIFFERS %s %s %s: want %s, phone has %s\n' "$provider" "$namespace" "$key" "$value" "$actual"
    bad=$((bad + 1))
  fi
done <"$table"

echo "$rows settings checked, $bad differ"
[[ $rows -gt 0 && $bad -eq 0 ]]
