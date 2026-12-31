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
  umount) rm "$1" && mkdir "$1" ;;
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
esac
