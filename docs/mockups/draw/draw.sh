#!/usr/bin/env bash
set -euo pipefail
# Draw every page to design.html, and to design-large.html with Larger text on. Measure each one,
# and print what fails or "clean" for each size.
# With "pictures", save one picture for each group of pages in docs/mockups.
# Needs chromium-shot, a headless Chromium wrapper.
cd "$(dirname "$0")"

if [ "${1:-}" = pictures ]; then
  python3 gallery.py group.html pictures
  SIZE=large python3 gallery.py group.html pictures
  draw_group() {
    local shot="${1%.html}.shot.png" name="${1#group-}"
    chromium-shot "file://$PWD/$1" -w 2100 -H 6000 -t 6000 -o "$PWD/$shot" >/dev/null
    magick "$shot" -trim +repage -bordercolor '#6b655e' -border 30 -resize 60% -colors 128 "../design-${name%.html}.png"
  }
  running=()
  for page in group-*.html; do
    draw_group "$page" &
    running+=("$!")
  done
  for job in "${running[@]}"; do wait "$job"; done
  rm -f group-*.html group-*.shot.png
  exit
fi

# Measure the pages at the normal and the larger text size side by side.
measure() {
  local page="$1" size="$2" report
  SIZE="$size" python3 gallery.py "$page" check
  report="$(chromium-shot --dom -t 8000 "file://$PWD/$page" |
    python3 -I -c 'import html,re,sys
found = re.search(r"<pre id=\"report\">(.*?)</pre>", sys.stdin.read(), re.S)
print(html.unescape(found[1]) if found else "no report")')"
  echo "$size text: $report"
  [ "$report" = clean ]
}
measure design.html normal & normal="$!"
measure design-large.html large & large="$!"
failed=0
wait "$normal" || failed=1
wait "$large" || failed=1
exit "$failed"
