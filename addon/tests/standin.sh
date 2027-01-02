#!/bin/sh
#
# Stands in for the commands that only work on a phone, and records each call
# as a line of tab-separated words in $STANDIN_CALLS. A link named after the
# command runs this file. The other STANDIN_ variables say what the made-up
# phone answers.

PATH="$STANDIN_PATH"
name="${0##*/}"
tab="$(printf '\t')"

(
  IFS="$tab"
  echo "$name$tab$*"
) >> "$STANDIN_CALLS"

# A test that asks for each state gets the folder as it was before each change.
case "$name" in
  cp | mv | rm)
    if [ -n "$STANDIN_RECORD" ]; then
      cp -a "$STANDIN_RECORD" "$STANDIN_STATES/$(find "$STANDIN_STATES" -maxdepth 1 | wc -l)"
    fi
    ;;
esac

case "$name" in
  getprop)
    case "$1" in
      ro.lineage.version) echo "$STANDIN_VERSION" ;;
      ro.boot.slot_suffix) echo "$STANDIN_SLOT" ;;
    esac
    ;;
  mount)
    # A partition is a folder here, and mounting it links the mount point to it.
    block="$3" point="$4"
    [ "${block##*/}" != "$STANDIN_UNMOUNTABLE" ] || exit 1
    rmdir "$point" && ln -s "$block" "$point"
    ;;
  umount)
    [ "${1##*/}" != "$STANDIN_STUCK" ] || exit 1
    rm "$1" && mkdir "$1"
    ;;
  mountpoint) [ "$2" = "$STANDIN_MOUNTED" ] ;;
  df)
    echo "Filesystem 1024-blocks Used Available Capacity Mounted on"
    echo "/dev/block/dm-1 9000000 1 $STANDIN_FREE 1% $2"
    ;;
  cp)
    if [ "$(grep -c "^cp$tab" "$STANDIN_CALLS")" = "$STANDIN_FAIL_COPY" ]; then
      while [ $# -gt 2 ]; do shift; done
      head -c 10 "$1" > "$2"
      exit 1
    fi
    exec cp "$@"
    ;;
  sed)
    # A test that names one sed by part of its script cuts that one short, and every other sed works.
    if [ -n "$STANDIN_BREAK_SED" ]; then
      case "$*" in
        *"$STANDIN_BREAK_SED"*)
          sed "$@" | head -n "$STANDIN_SED_LINES"
          exit "$STANDIN_SED_STATUS"
          ;;
      esac
      exec sed "$@"
    fi
    # toybox's sed exits 0 when it can't write its output to a file.
    [ -f /proc/self/fd/1 ] || exec sed "$@"
    sed "$@" | head -c 100
    ;;
  mv | rm) exec "$name" "$@" ;;
esac
