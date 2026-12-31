#!/system/bin/sh
#
# ADDOND_VERSION=3
#
# /system/addon.d/60-semaphone.sh
# LineageOS runs this after each update. It copies the add-on from the running
# build's product partition to the updated one, which LineageOS has mounted at
# /postinstall/product, and edits the new build's font file. It writes nowhere
# else. LineageOS carries this file itself.
#
# The line with the version is how LineageOS knows to mount that partition.
# Without it, the script would be deleted at the next update.
#
# Every check comes before the first write, and the font file is edited last.
# Nobody sees a stop here: `check --addon` finds it from the laptop.
#
# SEMAPHONE_ROOT goes in front of each path in the tests. It is unset on a phone.

set -u
umask 022

old="${SEMAPHONE_ROOT:-}"
new="$old/postinstall"

LIST=/product/etc/semaphone/semaphone.files
EDIT=/product/etc/semaphone/font-edit.sh

font="$new/product/etc/fonts_customization.xml"
kept="$font.semaphone-orig"

# The paths to delete if a step fails. Empty until the first write.
undo=""

fail() {
  echo "60-semaphone.sh: $1" >&2
  if [ -n "$undo" ]; then
    # shellcheck disable=SC2086 # A list of paths without spaces.
    take_out $undo || echo "60-semaphone.sh: some files couldn't be taken back" >&2
  fi
  exit 1
}

# place PATH: print where a path of the phone is in the updated build.
place() {
  echo "$new$1"
}

# right_version: succeed when this is the LineageOS the add-on was built for.
right_version() {
  case "$(getprop ro.lineage.version)" in
    24*) return 0 ;;
  esac
  return 1
}

hash_of() {
  sha256sum < "$1" | cut -d' ' -f1
}

# kilobytes FILE: print a file's size, rounded up.
kilobytes() {
  echo $((($(wc -c < "$1") + 1023) / 1024))
}

# has_room FOLDER KILOBYTES: succeed when the partition has twice that free.
has_room() {
  free="$(df -Pk "$1" | sed -nE '2s/^[^ ]+ +[0-9]+ +[0-9]+ +([0-9]+) .*/\1/p')"
  [ "${free:-0}" -ge $(($2 * 2)) ]
}

# check_font EDIT-SCRIPT: say why the font file can't be edited, and fail.
check_font() {
  if [ ! -f "$font" ]; then
    echo "the font file is missing"
    return 1
  fi
  # An earlier install kept the build's own file, and the edit starts from it.
  from="$font"
  [ ! -f "$kept" ] || from="$kept"
  why="$(sh "$1" "$from" /dev/null 2>&1)"
  case $? in
    0) return 0 ;;
    3) echo "something else edited the font file" ;;
    *) echo "${why:-the font edit failed}" ;;
  esac
  return 1
}

# edit_font EDIT-SCRIPT: keep the build's font file and put the edited one in
# its place. Each lands by a rename, so neither is ever half written.
edit_font() {
  cp -dp --preserve=a "$font" "$kept.new" &&
    mv -f "$kept.new" "$kept" &&
    cp -dp --preserve=a "$font" "$font.new" &&
    sh "$1" "$kept" "$font.new" &&
    mv -f "$font.new" "$font"
}

# take_out PATH...: put the build's font file back, then delete each file, the
# list, and each folder that leaves empty. The list goes last, so that a
# removal can try again after a file couldn't be deleted.
take_out() {
  if [ -f "$kept" ]; then
    mv -f "$kept" "$font" || return 1
  fi
  rm -f "$kept.new" "$font.new" || return 1
  for path in "$@" "$LIST"; do
    file="$(place "$path")"
    rm -f "$file" || return 1
    folder="${file%/*}"
    while [ ! -d "$folder" ] || rmdir "$folder" 2>/dev/null; do
      folder="${folder%/*}"
    done
  done
}

# put PATH: copy a file to the updated build with its owner, mode, and label.
put() {
  file="$(place "$1")"
  mkdir -p "${file%/*}" && cp -dp --preserve=a "$old$1" "$file"
}

# check_new_build: stop unless the updated build can take the add-on.
check_new_build() {
  right_version || fail "this isn't LineageOS 24"
  # A link here leads to the running build, which this script never writes.
  [ ! -L "$new/product" ] && mountpoint -q "$new/product" && [ -w "$new/product" ] ||
    fail "the updated product partition isn't mounted for writing"
}

# check_files: set $paths from the installed list. Stop unless each file is
# whole, takes no file of the new build's, and has room.
check_files() {
  [ -f "$old$LIST" ] || fail "the add-on isn't in the running build"
  paths=""
  size="$(kilobytes "$old$LIST")"
  while read -r sum path; do
    # LineageOS carries the one file outside the product partition.
    case "$path" in /product/*) ;; *) continue ;; esac
    [ -f "$old$path" ] && [ "$(hash_of "$old$path")" = "$sum" ] || fail "$path is damaged"
    # A list in the new build means that an earlier run was cut off.
    [ -f "$new$LIST" ] || [ ! -e "$new$path" ] || fail "the new build has its own $path"
    paths="$paths $path"
    size=$((size + $(kilobytes "$old$path")))
  done < "$old$LIST"
  has_room "$new/product" "$size" || fail "the updated product partition is too full"
  why="$(check_font "$old$EDIT")" || fail "$why"
}

restore() {
  check_new_build
  check_files
  undo="$paths"
  # shellcheck disable=SC2086 # A list of paths without spaces.
  take_out $paths || fail "couldn't clear an earlier run"
  # The list goes first, so that a removal can clear a run that was cut off.
  put "$LIST" || fail "couldn't copy the list"
  for path in $paths; do
    put "$path" && [ "$(hash_of "$new$path")" = "$(hash_of "$old$path")" ] ||
      fail "couldn't copy $path"
  done
  sync
  edit_font "$old$EDIT" || fail "couldn't edit the font file"
}

case "${1:-}" in
  restore)
    restore
  ;;
  backup | pre-backup | post-backup | pre-restore | post-restore)
    # The running build's files are still there at restore, so nothing waits.
  ;;
esac
