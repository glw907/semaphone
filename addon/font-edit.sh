#!/system/bin/sh
#
# Usage: sh font-edit.sh IN OUT
#
# Writes OUT, a copy of LineageOS's fonts_customization.xml in which every
# family named google-sans* or variable-* uses Semaphone's fonts, and a family
# named sans-serif makes them the default for every other app. IN is never
# changed. Exits:
#   0  OUT is written.
#   3  IN is already edited: each of those families' font lines names one of
#      our fonts, and our sans-serif family is there, once, unchanged, and
#      last. OUT isn't touched.
#   1  IN can't be read, or isn't a file this script knows how to edit. OUT
#      isn't touched, and the reason is on standard error.
#
# LineageOS throws an error that it doesn't catch when two families share a
# name (FontCustomizationParser.java), which might stop the phone from starting.
# So any sans-serif but ours ends the edit.
#
# Recovery, an update, and the laptop all run this file, so it keeps to the sed
# and grep options that toybox and GNU share.

set -u

serif=shippori_mincho.ttf
sans=zen_kaku.ttf
medium=zen_kaku_medium.ttf
bold=zen_kaku_bold.ttf
black=zen_kaku_black.ttf

# Each weight is drawn one step heavier than its name, to match Roboto's stems.
# 700 comes before 500 because 600 is as near to both, and the first one wins.
family="    <family customizationType=\"new-named-family\" name=\"sans-serif\">
        <font weight=\"300\" style=\"normal\">$sans</font>
        <font weight=\"400\" style=\"normal\">$medium</font>
        <font weight=\"700\" style=\"normal\">$black</font>
        <font weight=\"500\" style=\"normal\">$bold</font>
        <font weight=\"900\" style=\"normal\">$black</font>
    </family>"
end="</fonts-modification>"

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

# edit FILE: print FILE with the font names changed and our family at its end.
# The three substitutions run from the most general to the least, so the last
# that matches wins. There is no pipe here, because one would hide a failed sed.
edit() {
  sed -E -e '/^<\/fonts-modification>$/,$d' \
    -e "$hold_family" -e "$font_line{" -e G \
    -e "s/$file_name$known)/>$sans\\1/" \
    -e "s/$heavy$file_name$known)/\\1>$medium\\3/" \
    -e "s/$file_name$serif_name)/>$serif\\1/" \
    -e 's/\n.*//' -e '}' \
    -e "$forget_family" "$1" &&
    printf '%s\n' "$family" &&
    sed -n '/^<\/fonts-modification>$/,$p' "$1"
}

# ends_once FILE: succeed when FILE has one closing tag, on a line by itself.
ends_once() {
  [ "$(grep -c '</fonts-modification' "$1")" -eq 1 ] && grep -qx "$end" "$1"
}

# default_families FILE: print the lines that hold "sans-serif" in quotes, other
# than where a family or an alias points to it. It doesn't look for name= beside
# it, because a tag can be spread over several lines.
default_families() {
  sed -nE -e "s/[[:space:]](to|fallback)=[\"']sans-serif[\"']//g" \
    -e "/[\"']sans-serif[\"']/p" "$1"
}

# has_our_family FILE: succeed when our family is FILE's one sans-serif, whole,
# and right before the closing tag.
has_our_family() {
  [ "$(default_families "$1" | grep -c .)" -eq 1 ] &&
    [ "$(sed -n '/ name="sans-serif">$/,/^<\/fonts-modification>$/p' "$1")" = "$family
$end" ]
}

# names_another: succeed when a font line in the input doesn't name our font.
names_another() {
  grep -vqE ">($serif|$sans|$medium|$bold|$black)(</font>)?[[:space:]]*\$"
}

[ $# -eq 2 ] || fail "usage: font-edit.sh IN OUT"
[ -f "$1" ] && [ -r "$1" ] || fail "can't read $1"
[ "$1" != "$2" ] || fail "IN and OUT are the same file"

known_font_lines < "$1" | grep -q . || fail "no font family it knows in $1"
ends_once "$1" || fail "no closing tag on a line by itself in $1"
if known_font_lines < "$1" | names_another; then
  others="$(default_families "$1")" || fail "can't look for a sans-serif family in $1"
  [ -z "$others" ] || fail "a sans-serif family is already in $1"
else
  has_our_family "$1" && exit 3
  fail "an earlier add-on edited $1, or something changed it since"
fi
if edit "$1" | known_font_lines | names_another; then
  fail "a font line it can't read in $1"
fi

# OUT may be /dev/null, which holds nothing to compare and must stay.
edit "$1" > "$2"
status=$?
if [ -f "$2" ]; then
  # toybox's sed exits 0 when a write fails, so OUT is read back.
  edit "$1" | cmp -s - "$2" || status=1
  # The edit adds our family's 7 lines and keeps every other. This finds a sed
  # that stops early the same way each time and still exits 0.
  [ "$(grep -c '^' "$2")" -eq $(($(grep -c '^' "$1") + 7)) ] || status=1
fi
if [ "$status" -ne 0 ]; then
  [ ! -f "$2" ] || rm -f "$2"
  fail "can't write $2"
fi
