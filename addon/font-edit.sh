#!/system/bin/sh
#
# Usage: sh font-edit.sh IN OUT
#
# Writes OUT, a copy of LineageOS's fonts_customization.xml in which every
# family named google-sans* or variable-* uses Semaphone's fonts. IN is never
# changed. Exits:
#   0  OUT is written.
#   3  IN is already edited: each of those families' font lines names one of
#      our fonts. OUT isn't touched.
#   1  IN can't be read, or holds no family or font line this script knows.
#      OUT isn't touched, and the reason is on standard error.
#
# Recovery, an update, and the laptop all run this file, so it keeps to the sed
# and grep options that toybox and GNU share.

set -u

serif=shippori_mincho.ttf
sans=zen_kaku.ttf
medium=zen_kaku_medium.ttf

# Both sed scripts keep the last <family line in the hold space and join it to
# each <font line, so a font line's pattern can test its family's name.
hold_family='/<family[[:space:]>]/h'
font_line='/<font([[:space:]>]|$)/'
forget_family='/<\/family>/{x;s/.*//;x;}'
known='\n.* name="(google-sans|variable-)'
serif_name='\n.* name="((google-sans|variable-)[^"]*clock|variable-(display|headline))'
file_name='>[^<>[:space:]]+((<\/font>)?[[:space:]]*'
heavy='^(.* weight="([5-9][0-9]{2}|[0-9]{4})".*)'

fail() {
  echo "font-edit.sh: $1" >&2
  exit 1
}

# known_font_lines: print each font line of the known families in the input.
known_font_lines() {
  sed -nE -e "$hold_family" \
    -e "$font_line{G;/$known/{s/\\n.*//;p;};s/\\n.*//;}" \
    -e "$forget_family"
}

# edit FILE: print FILE with the font names changed. The three substitutions
# run from the most general to the least, so the last that matches wins.
edit() {
  sed -E -e "$hold_family" -e "$font_line{" -e G \
    -e "s/$file_name$known)/>$sans\\1/" \
    -e "s/$heavy$file_name$known)/\\1>$medium\\3/" \
    -e "s/$file_name$serif_name)/>$serif\\1/" \
    -e 's/\n.*//' -e '}' \
    -e "$forget_family" "$1"
}

# names_another: succeed when a font line in the input doesn't name our font.
names_another() {
  grep -vqE ">($serif|$sans|$medium)(</font>)?[[:space:]]*\$"
}

[ $# -eq 2 ] || fail "usage: font-edit.sh IN OUT"
[ -f "$1" ] && [ -r "$1" ] || fail "can't read $1"
[ "$1" != "$2" ] || fail "IN and OUT are the same file"

known_font_lines < "$1" | grep -q . || fail "no font family it knows in $1"
known_font_lines < "$1" | names_another || exit 3
if edit "$1" | known_font_lines | names_another; then
  fail "a font line it can't read in $1"
fi

# OUT may be /dev/null, which holds nothing to compare and must stay.
edit "$1" > "$2"
status=$?
if [ -f "$2" ]; then
  # toybox's sed exits 0 when a write fails, so OUT is read back.
  edit "$1" | cmp -s - "$2" || status=1
fi
if [ "$status" -ne 0 ]; then
  [ ! -f "$2" ] || rm -f "$2"
  fail "can't write $2"
fi
