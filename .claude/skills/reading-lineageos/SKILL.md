---
name: reading-lineageos
description: Finds the answer to how a Semaphone phone behaves in a local copy of LineageOS's source, and keeps that copy up to date. Use before saying what LineageOS does, can do, or looks like, before planning or building on one of its settings, calls, permissions, or screens, before saying that something can't be done or isn't documented, before putting a question about the phone into a sitting, when code that calls LineageOS doesn't do what was expected, and when a spec's Sources section cites LineageOS.
---

# Reading LineageOS's source

The source is in `~/.cache/lineage-source`, one folder for each repo, on the branch for LineageOS 24.0. Start with the
update, from this repo's root. It skips what it updated in the last day.

```bash
bash scripts/lineage-source.sh
```

A subagent or a task session reads the same copy. A brief that asks about the phone names this skill.

## Follow it to the code that acts

A setting's own comment says what it is for, and often not when it is ignored. Before a spec or an answer relies on one:

1. Find where it is declared, and read its comment.
2. Find each place that reads the value, and read the conditions around it. Go on until you reach the code that does
   the thing: draws it, plays it, or refuses it.
3. Look for who may use it. Search for `@hide`, `enforce`, and `checkPermission` near it, and for the permission's
   `protectionLevel` in `android_frameworks_base/core/res/AndroidManifest.xml`.
4. Say what you read, as a repo, file, and line, and say that it was read and not run. What only a phone can show goes to
   a sitting.

On 2027-01-01 the Phone spec asked for a fade with `ActivityOptions.makeCustomAnimation`, from that method's comment
alone. Two files later, `DefaultTransitionHandler.java` ignores it when one app opens another.

## Search

```bash
cd ~/.cache/lineage-source
rg -n 'overrideTaskTransition' -g '*.java' -g '*.kt' android_frameworks_base
rg --files android_packages_services_Telecomm | rg InCallController
git -C android_frameworks_base rev-parse HEAD
```

Name a repo in each search, because `android_frameworks_base` alone is over a gigabyte. Add `-g '!**/tests/**'` when tests
crowd the results. The last command gives the commit to cite. Link a line as
`https://github.com/LineageOS/REPO/blob/COMMIT/PATH#L10`.

## Where things are

| Question | Repo, and where in it |
| --- | --- |
| Windows, animations, waking, the lock screen's rules | `android_frameworks_base`: `services/core/java/com/android/server/wm` and `policy`, and `libs/WindowManager/Shell` |
| The lock screen, the panel, notifications, and volume | `android_frameworks_base`: `packages/SystemUI` |
| What an app can call | `android_frameworks_base`: `core/java`, `telecomm`, and `telephony` |
| Default colors, animations, and settings | `android_frameworks_base`: `core/res/res` and `packages/SettingsProvider`, then `android_vendor_lineage` and `android_packages_overlays_Lineage`, which replace some of them |
| LineageOS's additions and their settings | `android_lineage-sdk` |
| Calls | `android_packages_services_Telecomm`, `android_packages_services_Telephony`, `android_frameworks_opt_telephony`, and `android_packages_apps_Dialer` |
| People and blocked numbers | `android_packages_providers_ContactsProvider` and `android_packages_providers_BlockedNumberProvider` |
| Permissions and roles | `android_packages_modules_Permission` |
| The launcher and the recent apps | `android_packages_apps_Launcher3`. Trebuchet, which `docs/code-rules.md` cites, has no branch for 24.0 |
| Installing, the add-on, and updates | `android_bootable_recovery`, `android_system_core`, `android_vendor_lineage`, and `android_packages_apps_Updater` |

For a repo that isn't here, add its name to the list in `scripts/lineage-source.sh` and run the script. The names are in
`github.com/LineageOS/android`, branch `lineage-24.0`, in `default.xml` and `snippets/lineage.xml`.

The phone may run an older build than this copy. When the two disagree, the phone is right about that phone.
