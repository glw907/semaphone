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
# Every check comes before the first write. The font file is edited last, and the
# apps go in after their allowlist, for the reasons in update-binary.
# Nobody sees a stop here: `check --addon` finds it from the laptop.
#
# SEMAPHONE_ROOT goes in front of each path in the tests. It is unset on a phone.

set -u
umask 022

old="${SEMAPHONE_ROOT:-}"
new="$old/postinstall"

LIST=/product/etc/semaphone/semaphone.files
EDIT=/product/etc/semaphone/font-edit.sh
ALLOWLIST=/product/etc/permissions/privapp-permissions-semaphone.xml
UPDATE_SCRIPT=/system/addon.d/60-semaphone.sh
# The package that gives LineageOS's named colors ours.
THEME=/product/overlay/SemaphoneTheme/SemaphoneTheme.apk
# The fonts that font-edit.sh names. A test holds the two to each other.
FONTS="/product/fonts/shippori_mincho.ttf /product/fonts/zen_kaku.ttf
  /product/fonts/zen_kaku_medium.ttf /product/fonts/zen_kaku_bold.ttf
  /product/fonts/zen_kaku_black.ttf"
REQUIRED="$EDIT $ALLOWLIST $UPDATE_SCRIPT $THEME $FONTS"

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

# packed PATH: print the zip's name for a file that goes to PATH on the phone.
# It fails for any path that no add-on may write.
packed() {
  name="${1##*/}"
  case "$1" in
    *[!A-Za-z0-9/._-]* | */.*) return 1 ;;
    "$EDIT" | "$ALLOWLIST" | "$UPDATE_SCRIPT" | "$THEME") echo "$name" ;;
    "/product/fonts/${name%.ttf}.ttf") echo "fonts/$name" ;;
    "/product/priv-app/${name%.apk}/${name%.apk}.apk") echo "apps/$name" ;;
    *) return 1 ;;
  esac
}

# read_list FILE: print the paths in a semaphone.files, each with a space on
# both sides. A line is a SHA-256, two spaces, and a path, as sha256sum prints.
read_list() {
  # grep counts a last line that was cut short, and wc doesn't.
  lines="$(grep -c '' "$1")"
  [ "$lines" -gt 0 ] && [ "$(wc -l < "$1")" -eq "$lines" ] || return 1
  [ "$(grep -cE '^[0-9a-f]{64}  /[^ ]+$' "$1")" -eq "$lines" ] || return 1
  while read -r _ path; do
    packed "$path" >/dev/null || return 1
    printf ' %s ' "$path"
  done < "$1"
}

# missing_from PATHS: print the first required file that read_list didn't find.
missing_from() {
  for path in $REQUIRED; do
    case "$1" in
      *" $path "*) ;;
      *)
        echo "${path##*/}"
        return
      ;;
    esac
  done
}

is_app() {
  case "$1" in
    /product/priv-app/*) return 0 ;;
  esac
  return 1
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
  if [ ! -f "$font" ] || [ -L "$font" ]; then
    echo "the font file is missing or is a link"
    return 1
  fi
  # An earlier install kept the build's own file, and the edit starts from it.
  from="$font"
  [ ! -s "$kept" ] || from="$kept"
  why="$(sh "$1" "$from" /dev/null 2>&1)"
  case $? in
    0) return 0 ;;
    3) echo "something else edited the font file" ;;
    # The last line is the script's reason. A tool may have printed above it.
    *) echo "${why:-the font edit failed}" | sed -n '$p' ;;
  esac
  return 1
}

# edit_font EDIT-SCRIPT: keep the build's font file and put the edited one in
# its place. Each is on the disk before its rename, so neither is ever half
# written, and the build's file is safe before the edited one replaces it.
edit_font() {
  cp -dp --preserve=a "$font" "$kept.new" &&
    cmp -s "$font" "$kept.new" &&
    sync &&
    mv -f "$kept.new" "$kept" &&
    cp -dp --preserve=a "$font" "$font.new" &&
    sh "$1" "$kept" "$font.new" &&
    sync &&
    mv -f "$font.new" "$font"
}

# delete PATH: delete a file, and each folder that leaves empty.
delete() {
  file="$(place "$1")"
  rm -f "$file" "$file.new" || return 1
  folder="${file%/*}"
  while [ ! -d "$folder" ] || rmdir "$folder" 2>/dev/null; do
    folder="${folder%/*}"
  done
}

# take_out PATH...: put the build's font file back, then delete the apps, the
# other files, and the list. Each group is off the disk before the next one
# goes. The list is last, so that a removal can finish what was cut off.
take_out() {
  if [ -s "$kept" ]; then
    mv -f "$kept" "$font" || return 1
  fi
  rm -f "$kept" "$kept.new" "$font.new" || return 1
  sync
  for path in "$@"; do
    ! is_app "$path" || delete "$path" || return 1
  done
  sync
  for path in "$@"; do
    is_app "$path" || delete "$path" || return 1
  done
  sync
  delete "$LIST" || return 1
  sync
}

# put PATH: copy a file to the updated build with its owner, mode, and label. It
# is whole and on the disk before its rename, and so is every file before it.
put() {
  file="$(place "$1")"
  if ! {
    mkdir -p "${file%/*}" &&
      cp -dp --preserve=a "$old$1" "$file.new" &&
      [ "$(hash_of "$file.new")" = "$(hash_of "$old$1")" ] &&
      sync &&
      mv -f "$file.new" "$file"
  }; then
    fail "couldn't copy $1"
  fi
}

# check_new_build: stop unless the updated product partition can be written.
check_new_build() {
  # This is the running build's version. LineageOS runs no script like this one
  # when the updated build's version differs from it.
  right_version || fail "this isn't LineageOS 24"
  # A link here leads to the running build, which this script never writes.
  [ ! -L "$new/product" ] && mountpoint -q "$new/product" && [ -w "$new/product" ] ||
    fail "the updated product partition isn't mounted for writing"
}

# check_files: set $paths from the installed list, and $earlier from the list
# that an earlier run left in the new build. Stop unless each file is whole,
# takes no file of the new build's, and has room.
check_files() {
  [ -f "$old$LIST" ] || fail "the add-on isn't in the running build"
  listed="$(read_list "$old$LIST")" || fail "the installed list is damaged"
  lost="$(missing_from "$listed")"
  [ -z "$lost" ] || fail "the installed list lacks $lost"
  earlier=""
  if [ -f "$new$LIST" ]; then
    left="$(read_list "$new$LIST")" || fail "the new build's list is damaged"
    for path in $left; do
      # LineageOS carries the one file outside the product partition.
      [ "$path" = "$UPDATE_SCRIPT" ] || earlier="$earlier $path"
    done
  fi
  paths=""
  size="$(kilobytes "$old$LIST")"
  while read -r sum path; do
    [ "$path" != "$UPDATE_SCRIPT" ] || continue
    [ -f "$old$path" ] && [ "$(hash_of "$old$path")" = "$sum" ] || fail "$path is damaged"
    case "$earlier " in
      *" $path "*) ;;
      *) [ ! -e "$new$path" ] || fail "the new build has its own $path" ;;
    esac
    paths="$paths $path"
    size=$((size + $(kilobytes "$old$path")))
  done < "$old$LIST"
  has_room "$new/product" "$size" || fail "the updated product partition is too full"
  why="$(check_font "$old$EDIT")" || fail "$why"
}

restore() {
  check_new_build
  check_files
  undo="$earlier $paths"
  # shellcheck disable=SC2086 # A list of paths without spaces.
  take_out $undo || fail "couldn't clear an earlier run"
  # The list goes first, so that a removal can clear a run that was cut off.
  put "$LIST"
  for path in $paths; do
    is_app "$path" || put "$path"
  done
  for path in $paths; do
    ! is_app "$path" || put "$path"
  done
  edit_font "$old$EDIT" || fail "couldn't edit the font file"
  sync
}

case "${1:-}" in
  restore)
    restore
  ;;
  backup | pre-backup | post-backup | pre-restore | post-restore)
    # The running build's files are still there at restore, so nothing waits.
  ;;
esac
