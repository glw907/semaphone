#!/usr/bin/env bash
set -euo pipefail
# check-records.sh [DIR]: check the form of each decision record in DIR,
# docs/decisions by default. It prints one line for each problem and exits 1
# when it finds any, or when DIR holds no record.

if [ "$#" -gt 1 ]; then
  echo "usage: check-records.sh [DIR]" >&2
  exit 2
fi
dir="${1:-$(dirname "${BASH_SOURCE[0]}")/../docs/decisions}"

shopt -s nullglob
records=("$dir"/*)
if [ "${#records[@]}" -eq 0 ]; then
  echo "check-records.sh: $dir holds no record" >&2
  exit 1
fi

failed=0
problem() {
  echo "check-records.sh: ${record##*/}: $1" >&2
  failed=1
}

for record in "${records[@]}"; do
  headings="$(sed -n 's/^## //p' "$record" | paste -sd '|')"
  [ "$headings" = "Status|Context|Decision|Consequences" ] ||
    problem "its headings aren't Status, Context, Decision, and Consequences, in that order"

  status="$(awk 'found && NF { print; exit } /^## Status$/ { found = 1 }' "$record")"
  [[ "$status" =~ ^(Proposed|Accepted|Superseded\ by\ [0-9]+)$ ]] ||
    problem "its status isn't Proposed, Accepted, or Superseded by a number"

  words="$(wc -w <"$record")"
  [ "$words" -le 200 ] || problem "it has $words words, over the limit of 200"

  # Joined, because a phrase may break across two lines.
  body="$(tr -s '[:space:]' ' ' <"$record")"
  for phrase in "The plainest option" "Holding it costs" "Undoing it"; do
    [[ "$body" == *"$phrase"* ]] || problem "it doesn't say \"$phrase\""
  done
done
exit "$failed"
