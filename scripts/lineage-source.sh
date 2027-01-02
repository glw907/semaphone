#!/usr/bin/env bash
set -euo pipefail
# lineage-source.sh [REPO...]: copy LineageOS's source to this computer, or
# bring the copy up to date. With no REPO it takes every repo in the list
# below, and skips each one it updated in the last day. A REPO named here is
# always updated. It keeps the newest commit of each and no history.
#
# The copy is in ~/.cache/lineage-source, outside this repo. Nothing in it is
# worth keeping: an update throws away any change made there.

branch="lineage-24.0"
source_dir="${LINEAGE_SOURCE_DIR:-$HOME/.cache/lineage-source}"

repos=(
  android_bootable_recovery
  android_device_lineage_sepolicy
  android_frameworks_base
  android_frameworks_opt_telephony
  android_lineage-sdk
  android_packages_apps_DeskClock
  android_packages_apps_Dialer
  android_packages_apps_Launcher3
  android_packages_apps_Settings
  android_packages_apps_Updater
  android_packages_modules_Permission
  android_packages_modules_Wifi
  android_packages_overlays_Lineage
  android_packages_providers_BlockedNumberProvider
  android_packages_providers_ContactsProvider
  android_packages_services_Telecomm
  android_packages_services_Telephony
  android_system_core
  android_system_libziparchive
  android_system_sepolicy
  android_vendor_lineage
)
always=0
if [ "$#" -gt 0 ]; then
  repos=("$@")
  always=1
fi

# updated_today COPY: whether COPY holds this branch and is under a day old.
updated_today() {
  local stamp="$1/.git/lineage-source"
  [ -n "$(find "$stamp" -mmin -1440 2>/dev/null)" ] && [ "$(cat "$stamp")" = "$branch" ]
}

mkdir -p "$source_dir"
exec 9>"$source_dir/.lock"
flock 9

failed=0
for repo in "${repos[@]}"; do
  if [[ ! "$repo" =~ ^android_[A-Za-z0-9_-]+$ ]]; then
    echo "lineage-source.sh: $repo isn't a LineageOS repo name" >&2
    failed=1
    continue
  fi
  copy="$source_dir/$repo"
  if [ "$always" -eq 0 ] && updated_today "$copy"; then
    continue
  fi
  [ -d "$copy/.git" ] || git init -q "$copy"
  if git -C "$copy" fetch -q --depth 1 --no-tags "https://github.com/LineageOS/$repo" "$branch" &&
    git -C "$copy" checkout -q --force --detach FETCH_HEAD; then
    echo "$branch" >"$copy/.git/lineage-source"
    echo "$repo $(git -C "$copy" log -1 --format='%h %cs')"
  else
    echo "lineage-source.sh: $repo wasn't updated" >&2
    failed=1
  fi
done
[ "$failed" -eq 0 ] && echo "The source is up to date in $source_dir"
exit "$failed"
