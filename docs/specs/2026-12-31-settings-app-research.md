# Research: the settings app, part one

This file holds the sources, probes, tables, and record texts behind `2026-12-31-settings-app.md`, which calls it
`research`. Everything here was read or run on 2026-12-31 at commit `4d7a644`. Files that exist only on `main` were read
there with `git show`, at `5edce71`. Nothing ran on a phone. Nothing here names a phone's owner, a serial, an account,
or a server.

The spec builds what proves the add-on on a phone and what doesn't need the add-on: the add-on itself, the test app,
Quiet, "Report a problem", and picture tests. The settings app, its door, its main list, and every page are part two.
"For part two" at the end keeps what was worked out for them.

## Sources

LineageOS source is the `lineage-24.0` branch on GitHub, read with `gh api` and never run. The commits read:

| Repo | Commit | License |
| --- | --- | --- |
| `LineageOS/android_frameworks_base` | `a13cf5bff16adc794aabde96c1855f2851fcbd4f` | Apache 2.0 |
| `LineageOS/android_packages_apps_Settings` | `e90f56f41a318b023ed85caf777c34238bf36b1b` | Apache 2.0 |
| `LineageOS/android_vendor_lineage` | `b160d7818d890f7737cfa8f5e64bbc8b47cd6da4` | Apache 2.0, by its `LICENSE` |
| `LineageOS/android_bootable_recovery` | `c0d862b4094df9890755dee23f05617d5bd37132` | Apache 2.0 |
| `LineageOS/android_packages_apps_DeskClock` | `3061ca2ac906e84a4bb53cf900efca96a2c2c09d` | Apache 2.0 |
| `LineageOS/android_packages_apps_Trebuchet` | `893f247c0e6768ec09288eb95c7b700af1cbf98b` | Apache 2.0 |
| `LineageOS/android_packages_apps_Updater` | `c5f34c1ff81f4bcce6aa535cf4f2c627ecd02c45` | Apache 2.0, by its SPDX headers |
| `LineageOS/android_packages_modules_Wifi` | `a037b186db71f3a2de964875925f026842c24d6f` | Apache 2.0 |
| `LineageOS/android_packages_providers_BlockedNumberProvider` | `1ae3f1eedcefb508e6ee2f4aeca275a07d33176c` | Apache 2.0 |
| `LineageOS/android_packages_overlays_Lineage` | `2195b5504f1cf1b8537a9b13267de92ff3b75d84` | Apache 2.0, by its SPDX headers |
| `LineageOS/android_system_core` | `65d661b1a536701e8b118be4e9728d7b5ca727c9` | Apache 2.0 |
| `LineageOS/android_system_libziparchive` | `8908f2ad624aa8b7ed15b2f877e0a26fb1156553` | Apache 2.0 |
| AOSP `platform/external/toybox` | The tag `android-17.0.0_r1`, which `default.xml:14` of `LineageOS/android` at `8600a0a3b8ec27d0d4b4cf228bb5ecf4715d1946` names | 0BSD |
| `LineageOS/android_system_sepolicy` | `50f04a0f2c10954c74fb4df1947db338332430d8` | None reported. Read for a fact, never as a model |
| `LineageOS/android_device_lineage_sepolicy` | `d6071a6cf321eb14fbab96b9c2910ea5eccb5baa` | None reported. Read for a fact, never as a model |
| `LineageOS/lineage_wiki` | `4e37025f36e3032fbdc24747d617447f3df99a2d` | None reported. Read for a fact, never as a model |

Each fact below is one the spec or part two rests on. Paths under `frameworks/base` drop that prefix, and `NMS` stands
for `services/core/java/com/android/server/notification/NotificationManagerService.java`.

The add-on and updates:

| Fact | File and lines |
| --- | --- |
| Recovery runs `META-INF/com/google/android/update-binary` from the zip with three arguments: the API version 3, a pipe for messages, and the zip's path | `install/install.cpp:340-375` of recovery |
| After an update, LineageOS runs each script in `/system/addon.d`. It reads a script's version from a line that starts `# ADDOND_VERSION=`. A script with no such line counts as version 1 and is removed. Version 3 or later gets `vendor`, `product`, and `system_ext` of the new slot mounted | `prebuilt/common/bin/backuptool_ab.sh:10-13`, `:20-24`, `:27-41`, and `:67-92` of `android_vendor_lineage` |
| The scripts run only when the running build is version 24. Otherwise none runs and the add-on is dropped | `backuptool_ab.sh:8` and `:53-64` |
| A script's exit status is ignored, and the wrapper that runs them after an update always exits 0. So a script that stops is silent, and the Updater still reports success | `backuptool_ab.sh:85`, and `prebuilt/common/bin/backuptool_postinstall.sh:6-11` |
| The update tool mounts the slot the phone isn't running. It takes the suffix opposite `ro.boot.slot_suffix`, finds `/dev/block/mapper/product` plus that suffix, makes it writable with `blockdev --setrw`, and mounts it at `/postinstall/product` | `backuptool_ab.sh:101-126`, `:128-143`, and `:145-157` |
| That mount is skipped without a word when `/postinstall/product` is already a mount point or a link, and when the block isn't found | `backuptool_ab.sh:148-155` |
| The update scripts run under the running build's shell and programs. The wrapper starts `#!/system/bin/sh`, and the tool rewrites a script's first line from `#!/sbin/sh` to `#!/system/bin/sh` | `backuptool_postinstall.sh:1-11`, and `backuptool_ab.sh:72` |
| Inside an update script, a path under `/product` is the running build's file, and the new slot's is under `/postinstall` | `prebuilt/common/bin/backuptool_ab.functions:49-61` |
| The tool carries `/system/addon.d` to the new slot itself, so a script needn't copy itself | `backuptool_ab.sh:27-50` |
| LineageOS's own scripts copy a file with `cp -dp --preserve=a`, which keeps its owner, mode, and label | `backuptool_ab.functions:10-17` |
| LineageOS's own addon.d script has one `case` with six stages: `backup`, `restore`, `pre-backup`, `post-backup`, `pre-restore`, and `post-restore` | `prebuilt/common/bin/50-lineage.sh` |
| After recovery installs a build on a phone with two slots, it must be restarted before an add-on goes on. "After the package is installed, recovery will inform you that reboot to recovery is required to install add-ons." | `_includes/alerts/specific/tip_ab_reboot_recovery.html` of `lineage_wiki`, included by `_includes/templates/device_install.md:153-155` |
| Every file under `/system` and under `/product` carries the label `u:object_r:system_file:s0`, but for a few named paths that aren't ours. LineageOS's own policy adds labels only for its three backup programs | `private/file_contexts:243` and `:523` of `android_system_sepolicy`, and `common/private/file_contexts:11-13` of `android_device_lineage_sepolicy` |
| The Updater refuses to install a build with a higher SDK level unless the property `lineage.updater.allow_major_upgrades` is set, and it defaults to false. Its message: "Major LineageOS version upgrades must be installed manually." | `app/src/main/java/org/lineageos/updater/util/InstallUtils.kt:25-37`, `deviceinfo/DeviceInfoUtils.kt:15` and `:57-58`, and `app/src/main/res/values/strings.xml:135` of the Updater |
| The Updater still lists a newer major version. It hides only older builds, lower SDK levels, and other release types | `data/UpdatesRepository.kt:94-113` of the Updater |
| A font file that can't be opened is skipped, and a family left with no file is dropped | `graphics/java/android/graphics/fonts/SystemFonts.java:270-279` and `:299-301` |
| An updated system app gets a privileged permission only if its system copy asked for it. The comment reads "For updated system applications, a privileged/oem permission is granted only if it had been defined by the original application" | `services/permission/java/com/android/server/permission/access/permission/AppIdPermissionPolicy.kt:1764-1786` |
| A privileged permission that the allowlist lacks is recorded as a violation, and this build enforces the allowlist | The same file, `:1570-1616` |
| `content write --uri URI` sends what it reads on standard input to a provider's `openFile`, opened with the mode `w`. `content read` opens it with `r` | `cmds/content/src/com/android/commands/content/Content.java:129-131`, `:627-629`, and `:635-650` |
| The shell holds `DUMP`, `WRITE_SECURE_SETTINGS`, `MANAGE_APP_OPS_MODES`, and `MANAGE_NOTIFICATIONS`. It also holds `READ_CONTACTS`, `WRITE_CONTACTS`, `WRITE_CALL_LOG`, `STATUS_BAR_SERVICE`, `WRITE_BLOCKED_NUMBERS`, and `READ_BLOCKED_NUMBERS` | `packages/Shell/AndroidManifest.xml:157`, `:172`, `:281`, and `:492`, then `:43`, `:44`, `:50`, `:319`, `:945`, and `:946` |

Quiet:

| Fact | File and lines |
| --- | --- |
| The call that starts do-not-disturb with an end time, `setZenMode(mode, conditionId, reason, fromUser)`, is for the system and SystemUI only | `NMS:6679-6693` and `:7004-7008` |
| That check passes a holder of `STATUS_BAR_SERVICE`, whose level is `signature\|recents`. No app of ours can hold it | `core/res/AndroidManifest.xml:6094-6095` |
| An app's `setInterruptionFilter` takes no end time. From an app that targets API 35 or later it becomes a rule of the app's own, with no timer. So does its `setNotificationPolicy`, so the manual rule's policy isn't ours to set | `NMS:6942-6965`, `:7040-7051`, `:7292-7300`, and `:7397-7398`, and `ZenModeHelper.java:631-682` in the same folder |
| The shell's `cmd notification set_dnd` takes a mode and no time | `NotificationShellCmd.java:72` and `:172-193` in the same folder |
| An app's rule can't use the system's own timer. The system refuses a rule from an app that names a system timer | `ZenModeConditions.java:125-138` in the same folder |
| A force stop removes the app's alarms. A package being replaced keeps them | `apex/jobscheduler/service/java/com/android/server/alarm/AlarmManagerService.java:5145-5169` |
| A force stop puts the package in the stopped state | `services/core/java/com/android/server/am/ActivityManagerService.java:4518` |
| Showing one of its activities takes a package out of the stopped state | `services/core/java/com/android/server/wm/TaskFragment.java:1515-1520` |
| A long press on an app's pull-down switch opens the activity in that app that answers `ACTION_QS_TILE_PREFERENCES`. With none, it opens LineageOS's page about the app | `packages/SystemUI/src/com/android/systemui/qs/external/CustomTile.java:392-403` |
| An app's switch is named `custom(PACKAGE/CLASS)` in the list of switches | `CustomTile.java:79` and `:558-560` |
| Taking an app's do-not-disturb access away removes none of its rules, so a rule that is on stays on | `NMS:1199-1221` |
| Every rule call checks the access first: listing, adding, removing, and setting a rule's state. Without the access an app can't end its own rule | `NMS:6696`, `:6716` and `:6725`, `:6848` and `:6851`, and `:6890` and `:6895` |
| A rule must name a configuration activity or a condition service, or the add throws. An activity that isn't found, or isn't enabled, counts as none | `NMS:6769-6817`, and `ZenModeHelper.java:467-474` and `:1153-1167` |
| `cmd notification set_dnd off` doesn't end an app's rule. The shell holds `STATUS_BAR_SERVICE`, so its change counts as the user's in SystemUI, and only a change from another origin turns the automatic rules off | `NotificationShellCmd.java:172-193`, `NMS:6920-6932`, and `ZenModeHelper.java:1593-1625` |
| When a package is removed and isn't being replaced, its rules and its access go with it | `NMS:2530-2531`, `ConditionProviders.java:227-243` in the same folder, and `ZenModeHelper.java:855-883` |
| A rule whose package went without that broadcast is dropped only at a system start, once the rule is 72 hours old | `ZenModeHelper.java:155`, `:319-328`, and `:1875-1917` |
| A rule's state is kept across a restart. The system never works out the state of an app's rule that has a configuration activity and no service, so only the app changes it | `core/java/android/service/notification/ZenModeConfig.java:954`, `:970`, `:1006`, and `:1031`, and `ZenModeConditions.java:73-83` and `:124` |
| A rule is on when it is enabled and either carries the override `OVERRIDE_ACTIVATE`, or carries none and its state is true or unknown | `ZenModeConfig.java:2646-2656` and `:2701-2704` |
| An app is given only its own rules unless it holds `MANAGE_NOTIFICATIONS` | `ZenModeHelper.java:433-446` and `:1072-1091` |
| `dumpsys notification --zen` prints each automatic rule on a line of its own inside `automaticRules={`, as `ZenRule[id=...,state=...,enabled=...,conditionOverride=...,name=...`. `conditionId=` and `pkg=` come after the name. The manual rule and the deleted rules follow, each under its own word | `ZenModeConfig.java:484-512` and `:2505-2550`, and `ZenModeHelper.java:1701-1704` |

Calls the test app makes or leaves alone:

| Fact | File and lines |
| --- | --- |
| `setAirplaneMode` needs a permission only the system's own key can hold | `packages/modules/Connectivity`, `ConnectivityService.java:4774-4779` and `:8897` |
| The blocked list opens to an app that holds the app op `WRITE_SMS`. Blocking unknown callers needs a signature permission. A delete takes one row's address or a `where`, and it also opens to a holder of `WRITE_BLOCKED_NUMBERS`, which the shell is | `BlockedNumberProvider.java:650-683`, `:369-370`, `:716-740`, `:195-214`, and `:708-714`, of `android_packages_providers_BlockedNumberProvider` |
| `WifiManager.connect`, `forget`, `save`, and `factoryReset` need `NETWORK_SETTINGS`, which is signature only. The hotspot's name and password take `OVERRIDE_WIFI_CONFIG` | `WifiManager.java:7908-7940`, `:8166-8209`, `:9170`, and `:6761-6765` |
| A saved Wi-Fi password needs `READ_WIFI_CREDENTIAL` with three ordinary permissions | `WifiManager.java:2417-2420` |
| Light and dark, and the custom hours for a chosen city, need `MODIFY_DAY_NIGHT_MODE` | `services/core/java/com/android/server/UiModeManagerService.java:979-991` and `:1223-1258` |
| `setNightMode` refuses without throwing: it writes a log line and returns. It also does nothing when the mode is the one already set | `UiModeManagerService.java:988-993` and `:1015` |
| The shell can put each by-hand change back: `svc wifi`, `svc data`, and `svc bluetooth`, each with `enable` or `disable`; `cmd wifi stop-softap`; `cmd time_zone_detector set_auto_detection_enabled`; `cmd uimode night`; and `media volume --stream N --set INDEX` | `cmds/svc/svc.sh:5-44`; `WifiShellCommand.java:1068` of the Wi-Fi module; `timezonedetector/TimeZoneDetectorShellCommand.java:73` and `UiModeManagerService.java:2483` under `services/core/java/com/android/server`; and `media/VolumeCtrl.java:42-49` there |
| The shell can forget a saved network by its id | `WifiShellCommand.java:1262` of the Wi-Fi module |
| Battery saver can't be set while the phone is powered: `setLowPowerModeInternal` answers false. So on the cable the call says nothing about the permission | `services/core/java/com/android/server/power/PowerManagerService.java:4619-4630`, and `:4624` for the test |
| `setActualDefaultRingtoneUri` returns without a word, and without a write, when the sound's type is null or isn't audio, Ogg, FLAC, video, or MP4 | `media/java/android/media/RingtoneManager.java:1088-1103` |

For part two:

| Fact | File and lines |
| --- | --- |
| A filter's priority is kept only for a privileged app on the system image. In an update, a new activity ("New activity; cap priority to 0") or a filter whose actions don't match the system copy's is cut to 0. An ordinary app's is always 0 | `services/core/java/com/android/server/pm/resolution/ComponentResolver.java:493-640` |
| When two activities answer and their priorities differ, Android opens the first and asks nobody | `services/core/java/com/android/server/pm/ResolveIntentHelper.java:153-177` |
| LineageOS's front page answers `android.settings.SETTINGS` at priority 1. Its highest priority anywhere is 32 | `AndroidManifest.xml` of Settings, parsed whole: 302 actions, 219 filters at 1 and 152 at 0 |
| A long press on one of the system's pull-down switches sends a settings action: airplane mode, battery saver, Bluetooth, hotspot, and Wi-Fi | `packages/SystemUI/src/com/android/systemui/qs/tiles/AirplaneModeTile.java:142`, `BatterySaverTile.java:130`, `BluetoothTile.java:171`, `HotspotTile.java:109`, and `impl/wifi/domain/interactor/WifiTileUserActionInteractor.kt:46` |
| The three buttons take their colors from `taskbar_nav_icon_light_color_on_home` and three like it in the launcher, or from `navigation_bar_icon_color` in SystemUI | `quickstep/src/com/android/launcher3/taskbar/NavbarButtonsViewController.java:257-261` of Trebuchet, and `packages/SystemUI/res/values/colors.xml:113` |

Outside LineageOS:

| Source | What it gives | License |
| --- | --- | --- |
| Robolectric 4.18.1, `robolectric/src/main/java/org/robolectric/plugins/DefaultSdkProvider.java:78-79` | It lists Android 16, `BAKLAVA`, and Android 17, `CINNAMON_BUN`, among the versions it can draw, and each needs Java 21. Android 14 and 15 need Java 17 | MIT |
| Roborazzi 1.85.0, released 2026-12-30 | Picture tests on the laptop's Java, with no emulator | Apache 2.0 |
| <https://download.geonames.org/export/dump/readme.txt> | "This work is licensed under a Creative Commons Attribution 4.0 License". `cities15000.zip` holds "all cities with a population > 15000 or capitals (ca 25.000)", each with a time zone | CC BY 4.0, which is data and needs a credit |
| DeskClock, `res/values/cities.xml` | 340 cities, each with its zone, such as `Lisbon` and `Europe/Lisbon` | Apache 2.0 |
| <https://source.android.com/docs/core/runtime/rros> | A resource overlay in `/product/overlay`, turned on by `overlay/config/config.xml` | Documentation |

No source here is under the GPL. `trial/addon/` followed MindTheGapps, which is GPL 2.0, so no task reads either. The
facts the trial add-on found are in `docs/phone-software-notes.md`, "Trial add-on", and a task may read those.

## Probes

Each command ran in Claude Code on the laptop on 2026-12-31, in the worktree at `4d7a644`.

| Command | What it printed |
| --- | --- |
| `bash scripts/gate.sh` | `ok 10-backlog`, `ok 20-records`, `ok 30-scan`, 25 tests `OK`, `ok 40-scripts`, `ok 50-guard`, exit 0 |
| `bash scripts/check-records.sh` | Nothing, exit 0 |
| `check-backlog` | `ok`, exit 0 |
| `check-backlog --due` | Nothing, exit 0 |
| `claude -p "/usage" --model haiku` | `Current week (all models): 56% used`, day 6 of 7. `Current week (Fable): 17% used` |
| `task-report --since 2026-12-15 --repo dubplate` | 110 tasks with a planned path. Planned minutes: middle value 85. Actual over planned: middle value 1.1, nine in ten under 2.2 |
| `task-report --since 2026-12-15 --repo semaphone` | 3 merged tasks. Planned: middle value 75. Actual: middle value 11, nine in ten under 85 |
| `gh pr list --repo glw907/semaphone --state all` | 8, 7, and 6 open, from `worktree-first-screen`, `worktree-restore-texts`, and `worktree-copy`. 5, 4, 3, 2, and 1 merged. 5 and 4 are `apps-skeleton` and `tool-skeleton` |
| `sha256sum ~/.cache/semaphone-trial/android-system-stubs-37.0/android.jar` | `49bdde3f7e0a312578f3dc4f327b344ee244a01e39dfedf853373ec135233188`, the pinned value |
| `which shellcheck zip unzip vale tellgrader android` | All found. `busybox`, `dash`, and `aapt2` aren't on the path. `aapt2` is in `~/Android/build-tools/37.0.0/` |
| `claude-chain-stops --help` | `usage: claude-chain-stops [-h] --repo REPO spec` |
| `ls apps tool addon` | `No such file or directory` for each. The worktree is behind `main`, which has `apps/` and `tool/` since pull requests 5 and 4, and no `addon/` |
| `"$(brew --prefix openjdk@21)/bin/java" -version` | `No such file or directory`, exit 127. Only `openjdk@17` is installed, and its Java home is `$(brew --prefix openjdk@17)/libexec` |
| `git show origin/main:scripts/gate.d/70-apps.sh` | It runs `./gradlew -q testDebugUnitTest :slauncher:lintDebug :slauncher:assembleDebug` in `apps`, so every module's unit tests are in leg 70 |
| `sed -n 5p docs/decisions/0004-no-stock-settings.md` | `Accepted` |
| `grep -n '^### \(full backup\|settings app\)' BACKLOG.md` | `50:### full backup`, then `52:### settings app` |
| `grep -n set-tiles .claude/skills/provisioning-a-phone/SKILL.md` | Line 126, the `cmd statusbar set-tiles` command that lists the pull-down switches |
| `python3 scripts/scan.py --text hello` | `scan.py: hello: No such file or directory`, exit 2. The option takes a file |
| A GitHub code search of the LineageOS organization for `allow_major_upgrades` | One file, the Updater's `DeviceInfoUtils.kt`. The search covers default branches only |

The denials log, `~/.local/state/claude-denials.jsonl`, holds 23 refusals from the last 30 days. None names `gradlew`,
`uv`, `pytest`, `ruff`, `zip`, `unzip`, `apksigner`, `sha256sum`, `check-backlog`, or `gh api`. Three are a session
fetching a program with `curl`, one of them `shellcheck`. Seven are a `grep` used in a loop that waited on a file.

## The cut

Nothing in `trial/` has run on a phone (`docs/STATUS.md`). Two things are unproved, and the settings app rests on
both: the add-on, and the calls a privileged app may make. Part one is this spec. It keeps what proves those two and
what needs neither. Part two is a second spec, written after sitting 7 with the test app's lines in hand.

| Piece | Part |
| --- | --- |
| The add-on, carrying the test app, its allowlist, and our typefaces | One |
| The test app (#7) | One, `system-calls`, `probe`, and `probe-writes` |
| Quiet (#1) | One, `quiet`, `quiet-page`, and `morning-page`, inside Slauncher |
| Report a problem | One, `report`, as its own app. More lists it on a phone where it is installed |
| Picture tests (#2) | One, `picture-tests` |
| The settings app: its main list, its door, and "Settings" under More | Two |
| Wi-Fi, Bluetooth, Mobile, Hotspot, SIM, Data used, Calls, Blocked numbers | Two |
| Sound, with its line that opens Quiet, Ringtone, Sound for texts, Hearing | Two |
| Display, Dark screen, Lock, Emergency, This phone, Battery, Storage, Device info, Clear history, Reset | Two |
| Time zone, Choose a city, "Still in Lisbon?" (#6) | Two |
| "Morning starts" | One, `morning-page`, inside Slauncher |
| Slauncher and the settings app in the add-on | Two, at its sitting |
| Gray navigation buttons | Two. They stay white |
| Retiring `trial/` (#4) | Two. `trial/` stays, and no task here edits it |

No drawn page is dropped. Until part two, the gear in the pull-down panel opens LineageOS's Settings as it does today,
"Settings" isn't listed under More, and nothing of ours opens a LineageOS screen. Record 0004 stays in force,
unchanged.

Slauncher stays out of the first add-on. It asks for no privileged permission: Quiet uses do-not-disturb access,
which `cmd notification allow_dnd` grants over the cable, and `USE_EXACT_ALARM`, a normal permission. So nothing in
the source makes it a system copy yet, and the owner's first screen shouldn't rest on a script no phone has run.

## The test app's permissions

The test app's own manifest holds the list. It is the list a settings app would ask for, less three that could do
harm nobody can undo: `MASTER_CLEAR`, `REBOOT`, and `CHANGE_COMPONENT_ENABLED_STATE`. An app that can't erase the
phone is safer than one that promises not to. The builder writes the allowlist from the APK's own list.

A privileged permission is granted only from an app's system copy, so adding one later takes a new add-on through
recovery. Part two chooses the settings app's list from the test app's results.

| Permission | Level in LineageOS 24.0 | For |
| --- | --- | --- |
| `OVERRIDE_WIFI_CONFIG` | signature, privileged, knownSigner | The hotspot's name and password |
| `READ_WIFI_CREDENTIAL` | signature, privileged | Showing a saved Wi-Fi password |
| `TETHER_PRIVILEGED` | signature, privileged | Turning the hotspot on |
| `BLUETOOTH_PRIVILEGED` | signature, privileged | Forgetting and renaming a device |
| `MODIFY_PHONE_STATE` | signature, privileged, role | Mobile data, roaming, Wi-Fi calling, a SIM on or off |
| `READ_PRIVILEGED_PHONE_STATE` | signature, privileged, role | Device info |
| `WRITE_EMBEDDED_SUBSCRIPTIONS` | signature, privileged, development | Switching between eSIMs |
| `READ_NETWORK_USAGE_HISTORY` | signature, privileged | Data used |
| `PACKAGE_USAGE_STATS` | signature, privileged, development, appop | Storage |
| `MODIFY_DAY_NIGHT_MODE` | signature, privileged, role | Dark screen |
| `SET_TIME_ZONE` | signature, privileged, role | A chosen city |
| `MANAGE_TIME_AND_ZONE_DETECTION` | signature, privileged | "Automatic" on the time zone page |
| `WRITE_SECURE_SETTINGS` | signature, privileged, development, role, installer | Magnifier, press and hold, locks after, captions, power button help |
| `POWER_SAVER` | signature, privileged | Battery saver |
| `BATTERY_STATS` | signature, privileged, development | Battery |
| `LOCAL_MAC_ADDRESS` | signature, privileged | Device info |
| `WRITE_SETTINGS` | signature, preinstalled, appop | Brightness, match the room, turns off after, ringtone |
| `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`, `NEARBY_WIFI_DEVICES` | dangerous | The list of Wi-Fi networks |
| `BLUETOOTH_CONNECT`, `BLUETOOTH_SCAN` | dangerous | Bluetooth |
| `READ_PHONE_STATE`, `READ_PHONE_NUMBERS` | dangerous | SIM and device info |
| `READ_CALL_LOG`, `WRITE_CALL_LOG` | dangerous | The made-up call log row |
| `ACCESS_WIFI_STATE`, `CHANGE_WIFI_STATE`, `ACCESS_NETWORK_STATE`, `CHANGE_NETWORK_STATE`, `ACCESS_NOTIFICATION_POLICY`, `MODIFY_AUDIO_SETTINGS`, `QUERY_ALL_PACKAGES`, `GET_PACKAGE_SIZE`, `USE_BIOMETRIC` | normal | Reading state, the volumes, and the made-up rule |

That is 35 names. The test app doesn't ask for `INTERNET`. The laptop tool grants each dangerous permission, sets the
app op `WRITE_SMS`, which opens the blocked list, and allows do-not-disturb access for the made-up rule.

Left off because only the system's own key can hold them: `NETWORK_SETTINGS`, `NETWORK_AIRPLANE_MODE`,
`WRITE_BLOCKED_NUMBERS`, `CONTROL_DISPLAY_BRIGHTNESS`, `MANAGE_NOTIFICATIONS`, and `SUGGEST_MANUAL_TIME_AND_ZONE`. The
builder stops when an app asks for a permission whose level has neither `privileged` nor `preinstalled` nor an
ordinary level.

## Every line, its call, and how the test app treats it

"Read" under Standing means read in the source named under "Sources" or in the brief's earlier read. "Documented"
means Android's reference gives the call. "Unknown" means nobody has read it. None is proved on a phone.

The last column is the call's one treatment, which "The test app" defines. "By hand" marks a skipped call that
sitting 7 may ask for by name. "Part two" marks one that waits for part two's sitting.

| Line | Call | Permission | Standing | Treatment |
| --- | --- | --- | --- | --- |
| Wi-Fi on and off | `WifiManager.setWifiEnabled` | `CHANGE_WIFI_STATE` | Unknown for a system app that targets API 37 | Skip: a person would notice. The run reads `isWifiEnabled`. By hand |
| The network list | `startScan`, `getScanResults` | The three location permissions | Documented | Read. The detail is a count |
| Joining | `addNetwork`, `enableNetwork` | `CHANGE_WIFI_STATE` | Read. `connect` is closed to us | Made-up item: a network with a made-up name is added and marked for use without connecting. Joining a real network is skipped, since it leaves the one in use. Part two |
| A saved password | `getPrivilegedConfiguredNetworks` | `READ_WIFI_CREDENTIAL` | Read | Read. The detail is a count |
| Forgetting a network | `removeNetwork` | `CHANGE_WIFI_STATE` | Read. `forget` is closed to us | Made-up item: only the id `addNetwork` just returned |
| "Another network" | LineageOS's screen | | Part two reads its entry | No call |
| Bluetooth on and off | `BluetoothAdapter.enable`, `disable` | `BLUETOOTH_CONNECT` | Unknown | Skip: a person would notice. The run reads `isEnabled`. By hand |
| Adding a device | `startDiscovery`, `createBond` | `BLUETOOTH_SCAN`, `BLUETOOTH_CONNECT` | Documented | Skip: a search can break up sound to a connected device, and pairing needs a real one. Part two |
| Forgetting and renaming a device | `removeBond`, `setAlias` | `BLUETOOTH_PRIVILEGED` | Unknown | Skip: no made-up device can be added, so both would touch a real one. The run reads a count of paired devices. Part two, on a device paired for the test |
| Mobile data | `TelephonyManager.setDataEnabledForReason` | `MODIFY_PHONE_STATE` | Documented | Skip: it could cut a call. The run reads `isDataEnabled`. By hand |
| Hotspot on and off | `TetheringManager.startTethering`, `stopTethering` | `TETHER_PRIVILEGED` | Read | Skip: a person would notice. By hand |
| Hotspot name and password | `setSoftApConfiguration` | `OVERRIDE_WIFI_CONFIG` | Read | Skip: a write that went wrong would lose the owner's password. The run reads `getSoftApConfiguration` and reports only whether it answered. Part two |
| Roaming | `setDataRoamingEnabled` | `MODIFY_PHONE_STATE` | Documented | Skip: it can cost money abroad, and no cable command to put it back was found. Part two |
| Airplane mode | `ConnectivityManager.setAirplaneMode` | Signature only | Read: refused | Skip: it would cut a call if the reading is wrong. Part two |
| SIM | `getActiveSubscriptionInfoList`, `setUiccApplicationsEnabled` | `READ_PHONE_STATE`, `MODIFY_PHONE_STATE` | Documented | Read for the list, as a count. Turning a SIM off is skipped: it cuts service. Part two |
| Adding an eSIM | LineageOS's screen | | Unknown with microG | No call |
| Data used | `NetworkStatsManager.querySummaryForDevice` | `READ_NETWORK_USAGE_HISTORY` | Documented | Read |
| Voicemail | LineageOS's screen | | Part two reads its entry | No call |
| Blocked numbers | `BlockedNumberContract`, insert, delete, and query | App op `WRITE_SMS` | Read | The query is a read, as a count. Insert and delete are a made-up item |
| Block unknown | `setEnhancedBlockSetting` | Signature only | Read: refused, to set or to read | The run tries the reading call only. The write is skipped. Part two |
| Wi-Fi calling | `ImsMmTelManager.setVoWiFiSettingEnabled` | `MODIFY_PHONE_STATE` | Documented | Skip: it could drop a call that is on Wi-Fi. The run reads `isVoWiFiSettingEnabled`. Part two |
| Calls, Alarms, Music | `AudioManager.setStreamVolume` | `MODIFY_AUDIO_SETTINGS` | Documented | Skip: a call could ring during the run. By hand |
| Ringtone | `RingtoneManager.setActualDefaultRingtoneUri` | `WRITE_SETTINGS` | Documented | Skip, for the same reason. By hand |
| Sound for texts | The same call, for notifications | `WRITE_SETTINGS` | Unknown: it may change every app's sound, and the line means Messages only | Skip: the open question is what the sound applies to, which a call can't answer. Part two |
| Vibrate for calls | A `Settings.System` key | `WRITE_SETTINGS` | Unknown | Change and restore |
| Quiet | `addAutomaticZenRule`, `setAutomaticZenRuleState`, from Slauncher | Policy access, granted over the cable | Documented, and read | Made-up item: a rule of the test app's own, disabled and naming `Run` as its configuration activity, is added, read, and removed by its id. It never sets a rule's state. Sitting 9 proves the rest |
| Hearing: captions | A `Settings.Secure` key | `WRITE_SECURE_SETTINGS` | Unknown without Google's Live Caption | Change and restore |
| Hearing: one-ear sound | A `Settings.System` key | `WRITE_SETTINGS` | Unknown | Change and restore |
| Hearing: hearing aids | Bluetooth pairing, or LineageOS's screen | | Unknown | No call |
| Brightness | `Settings.System.SCREEN_BRIGHTNESS` | `WRITE_SETTINGS` | Documented. Unknown while "Match the room" is on | Change and restore |
| Match the room | `Settings.System.SCREEN_BRIGHTNESS_MODE` | `WRITE_SETTINGS` | Documented | Change and restore |
| Dark screen | `UiModeManager.setNightMode`, `setCustomNightModeStart`, `setCustomNightModeEnd` | `MODIFY_DAY_NIGHT_MODE` | Read | Skip: a person would see the screen change. The run reads the mode. By hand |
| Magnifier, Press and hold | `Settings.Secure` keys | `WRITE_SECURE_SETTINGS` | Unknown | Change and restore |
| Turns off after | `Settings.System.SCREEN_OFF_TIMEOUT` | `WRITE_SETTINGS` | Documented | Change and restore |
| PIN, Fingerprint | LineageOS's screens, `SetNewPasswordActivity` and `Settings$FingerprintSettingsActivity` | | Read in its manifest: both exported | No call, by the app or by hand |
| Locks after | A `Settings.Secure` key | `WRITE_SECURE_SETTINGS` | Unknown | Change and restore |
| Medical facts, Contacts | LineageOS's emergency screen | | Part two reads its entry | No call |
| Power button help | A `Settings.Secure` key | `WRITE_SECURE_SETTINGS` | Unknown | Change and restore |
| Time zone | `AlarmManager.setTimeZone` | `SET_TIME_ZONE` | Read | Skip: the clock and every alarm follow it. By hand |
| Automatic time zone | `TimeManager.updateTimeZoneConfiguration` | `MANAGE_TIME_AND_ZONE_DETECTION` | Read. Leaving a chosen city replays the last zone the phone found | Skip. The run reads the configuration. By hand, with the time zone |
| Battery saver | `PowerManager.setPowerSaveModeEnabled` | `POWER_SAVER` | Read: it answers false while the phone is powered (`PowerManagerService.java:4624`) | Skip, and not by hand either: on the cable the call says nothing. Part two decides how to try it |
| Storage | `StorageStatsManager` | `PACKAGE_USAGE_STATS` | Documented | Read |
| Clear history | Deleting call log rows, and texts | `WRITE_CALL_LOG`, app op `WRITE_SMS` | Unknown | Call log: a made-up item, one row the test app adds and removes by its id. Texts: skip. A made-up text would show as a thread in Messages, and removing a thread can't be held to one id. Never on this phone for a real row or text |
| Clear text pictures | Deleting the pictures that came in texts | App op `WRITE_SMS` | Unknown | Skip: no made-up picture can be added without a made-up text. Never on this phone |
| Battery: health | `BatteryManager` | | Unknown | Read |
| Device info | `Build`, `TelephonyManager.getImei` | `READ_PRIVILEGED_PHONE_STATE` | Documented | Read. The detail never holds the value |
| Reset connections | `WifiManager.factoryReset`, `ConnectivityManager.factoryReset` | Signature only | Read: refused | Skip. Never on this phone, even to confirm the refusal |
| Erase everything | LineageOS's `Settings$FactoryResetActivity` | `MASTER_CLEAR` to open it | Read in its manifest | Skip. Never on this phone. The test app doesn't ask for the permission |

Three lines differ from the drawings because of what the source says: "Block unknown" can show no "Off", "Airplane
mode" can't be set by our page, and "Reset connections" can't use one call. Part two settles each.

## The test app

The test app is `apps/probe`, package `io.github.glw907.semaphone.probe`. It goes on the phone in the add-on, because
only a system copy gets the privileged permissions. It has one activity, `Run`, which only the shell can start: it is
exported with `android:permission="android.permission.DUMP"`. It draws nothing. The first phone is in daily use, so
the rule over everything below is that a run leaves the phone exactly as it found it.

`Run` works off the main thread and writes one log line for each call under the tag `semaphone-probe`:

```text
NAME RESULT DETAIL
```

- `NAME` is a fixed word for the call, such as `hotspot.config.read`.
- `RESULT` is `ok`, `refused` for a `SecurityException` or a documented refusing answer, `failed` for any other error,
  or `skipped` with the reason as the detail.
- `DETAIL` is an exception's class name, a count, or a skip's reason. It never holds a network's name, a number, an
  address, or a password. The two reading lines of a by-hand call are the one exception, by "The by-hand interface".
- The first lines report, for each permission the app asks for, whether the phone granted it.
- The last line is `done N`, where N is the count of lines before it.

### The four treatments

Every call has exactly one.

1. **Read.** The call only reads.
2. **Change and restore.** The call reads the value, writes it, and reads it again. The value it writes is the one it
   just read, so nothing changes even for a moment. If the second reading differs, it writes the first reading back.
   That last step is in a `finally`, so it runs when the write throws too. A second line, `NAME.restore`, says `ok`
   or `failed`. A key that has no value yet is skipped, because writing it would create it. Only `Settings.System` and
   `Settings.Secure` keys get this treatment in the run, since their refusal throws.
3. **Made-up item.** The call adds an item of its own with a value nobody could own, which starts with
   `semaphone-probe-` and ends in random letters. It acts on that item and removes it by the id the add returned. The
   id can come from nowhere else. Before the delete, the row is read back and must hold the made-up value. An add
   that fails means no delete is made. A made-up item that can't be removed is named in its line by id, and the
   sitting removes it over the cable.
4. **Skip.** The call isn't made. The line says `skipped` and why.

A write of the value already set shows a refusal that throws or answers false. It can't show a refusal that is
silent, or that a change takes effect. `setNightMode` refuses silently (`UiModeManagerService.java:988-993`), so the
by-hand list gives it a real change.

The made-up items:

| Item | Added with | Removed with | Left behind, the sitting removes it with |
| --- | --- | --- | --- |
| A blocked entry that is no dialable number | An insert into the blocked list | A delete of the address the insert returned | `adb shell content delete --uri content://com.android.blockednumber/blocked/ID` |
| A call log row, outgoing, zero seconds long, dated 2000-01-01 so it sorts last and marks nothing as missed | An insert into the call log | A delete where `_id` equals the id the insert returned, and nothing else in the `where` | `adb shell content delete --uri content://call_log/calls --where _id=ID` |
| A Wi-Fi network with a made-up name, never joined | `addNetwork`, then `enableNetwork(id, false)` | `removeNetwork` with that id | `adb shell cmd wifi forget-network ID` |
| A do-not-disturb rule, disabled, that names `Run` as its configuration activity | `addAutomaticZenRule` | `removeAutomaticZenRule` with the id returned | No command. The next `probe` removes it, as below |

ID is the id the item's line named. The shell holds the permission each command needs
(`packages/Shell/AndroidManifest.xml:50` and `:945`). Each is run only after the row is read with `content query` and
seen to hold the made-up value.

Android refuses a rule that names no configuration activity (`NMS:6781-6787`), so the made-up rule names `Run`. It is
added disabled, and no code in the test app sets a rule's state, so it can silence nothing while it exists. No shell
command removes one rule. So each run starts by listing the test app's rules, which are all Android gives it
(`ZenModeHelper.java:433-446`), and removing each whose name starts `semaphone-probe-`. That is the one delete not held
to an id returned in the same run, and it can reach only the test app's own made-up rules. If the test app is removed
with a rule left, Android drops the rule at the first restart after it is 72 hours old
(`ZenModeHelper.java:1875-1917`).

A delete never touches an existing call log row, message, picture, network, paired device, or blocked number.

### Never on this phone

These are never tried on the first phone, by the app or by hand: erasing the phone (`MASTER_CLEAR` and LineageOS's
reset screen), resetting connections (`WifiManager.factoryReset` and `ConnectivityManager.factoryReset`), and
clearing history, texts, or text pictures. The test app holds no code for any of them.

Left for part two's sitting, and not tried in part one at all: airplane mode, turning a SIM off, switching eSIMs,
joining a real network, pairing, forgetting, or renaming a device, a search for devices, writing the hotspot's name
or password, roaming, Wi-Fi calling, the sound for texts, the PIN, fingerprints, and the write for "Block unknown".

### By hand

Sitting 7 may ask for the ten calls below, one at a time, each after Geoff's yes. `semaphone probe PHONE --call NAME`
starts `Run` with that one name. `Run` matches it against this fixed list and refuses anything else. A plain run makes
none of them. Each call reads first and puts back what it read in a `finally`, and the tool prints the reading before
and after. When the two differ, the command in the last column puts it back.

| Name | What it does | Put back over the cable |
| --- | --- | --- |
| `wifi.switch` | `setWifiEnabled` with the state just read, so nothing changes when it works | `svc wifi enable` or `disable` |
| `bluetooth.switch` | `enable` or `disable`, whichever matches the state read | `svc bluetooth enable` or `disable` |
| `data.switch` | `setDataEnabledForReason` with the state read | `svc data enable` or `disable` |
| `volume.ring`, `volume.alarm`, `volume.music` | `setStreamVolume` with the index read, and no sound or panel | `media volume --stream N --set INDEX`, with the index printed before |
| `ringtone` | The sound's type is read first. A type that is null, or one the call doesn't accept, gives `ringtone failed` and no write, because the call would return without a word (`RingtoneManager.java:1088-1103`). Otherwise `setActualDefaultRingtoneUri` with the address read | `settings put system ringtone ADDRESS`, with the address printed before |
| `timezone` | `setTimeZone` with the zone read, then `updateTimeZoneConfiguration` with the configuration read | `cmd time_zone_detector set_auto_detection_enabled true`. The zone then comes back by itself |
| `dark` | A real change: the other of light and dark is set, then the mode read is set again | `cmd uimode night yes`, `no`, or `auto` |
| `hotspot` | A real change: `startTethering`, a wait for its answer, then `stopTethering`. Wi-Fi may leave its network and join again | `cmd wifi stop-softap` |

Only `dark` and `hotspot` change anything a person could see, and both end as they began.

Battery saver isn't on the list. `setPowerSaveModeEnabled` answers false while the phone is powered
(`PowerManagerService.java:4619-4630`), and the phone is on the cable at every sitting. A false there would say nothing
about the permission. Part two decides how to try it, and no call in part one touches it.

Each call is one small class, and all of them reach the phone through one interface that has a stand-in. The
stand-in answers, refuses, fails, and records every write. The test app stays on the phone after sitting 7, so that
sitting 8 can prove the update script. Part two's add-on leaves it out.

### The by-hand interface

`phone-commands` and `probe-writes` are built side by side, so both follow this and neither invents its own.

- A full run is `am start -n io.github.glw907.semaphone.probe/.Run`, with no extra.
- One by-hand call adds a string extra, `--es call NAME`, where NAME is one of the ten names above. `Run` then makes
  that one call and nothing else. For any other name it writes `call refused unknown-name` and `done 1`.
- A by-hand call writes three lines and then `done 3`:

```text
NAME.before ok VALUE
NAME RESULT DETAIL
NAME.after ok VALUE
```

- VALUE is one word with no space: `on` or `off` for a switch and for `hotspot`; the index for a volume; the address for
  `ringtone`; the zone's id and `auto` or `manual`, joined by a comma, for `timezone`; and `yes`, `no`, `auto`, or
  `custom` for `dark`.
- When the first reading fails, the line is `NAME.before failed DETAIL`, and the call isn't made.
- The tool prints both readings and exits 1 when they differ or when either line is missing.
- These two lines are the one exception to the rule that a line holds no value from the phone. The tool saves them only
  in the private store, and no spec, record, commit, or pull request quotes one.

Quiet has a shared interface too, since `quiet` and `quiet-commands` are built side by side. The rule's name is `Quiet`.
Its package is `io.github.glw907.semaphone.slauncher`. Its condition address is `semaphone://quiet/CHOICE/SECONDS`.
CHOICE is `hour` or `morning`, and SECONDS is the end as whole seconds of Unix time. `check` compares that number with
what `adb shell date +%s` prints, so the laptop's clock plays no part.

## The add-on

No task reads `trial/addon/` or MindTheGapps. The scripts are written new from the two Apache 2.0 files under
"Sources" and the facts in `docs/phone-software-notes.md`, "Trial add-on".

What the zip holds:

| In the zip | On the phone | Note |
| --- | --- | --- |
| `META-INF/com/google/android/update-binary` | Run by recovery | Plain shell, starting `#!/system/bin/sh`. No `awk`, no here-document, nothing from `/sbin` |
| `apps/Probe.apk` | `/product/priv-app/Probe/Probe.apk` | Signed with the release key at a sitting. The script installs whatever APKs the zip holds, so part two adds two |
| `privapp-permissions-semaphone.xml` | `/product/etc/permissions/` | Written by the builder from each APK's own permission list |
| `fonts/*.ttf` | `/product/fonts/` | The files `apps/design` already holds |
| `60-semaphone.sh` | `/system/addon.d/` | The only file on the system partition. It holds the literal line `# ADDOND_VERSION=3`, which is where LineageOS reads a script's version (`backuptool_ab.sh:20-24`) |
| `font-edit.sh` | `/product/etc/semaphone/` | The font edit, below. `semaphone.files` lists it like any other file |
| `semaphone.files` | `/product/etc/semaphone/` | The list of what was installed, with each file's SHA-256 |

`update-binary` gives each file it writes the owner root, the mode 0644, or 0755 for a folder and for a script, and the
label `u:object_r:system_file:s0`, set with `chcon`. That is the label of everything of ours under `/product` and
`/system` (`private/file_contexts:243` and `:523`). `60-semaphone.sh` copies with `cp -dp --preserve=a`, the form
LineageOS's own `copy_file` uses (`backuptool_ab.functions:10-17`), which keeps all three. `check --addon` reads each
file's label.

The script edits the build's own `/product/etc/fonts_customization.xml` in place and keeps the original beside it as
`fonts_customization.xml.semaphone-orig`. Every family whose name starts with `google-sans` or `variable-` points at our
fonts: the clock, display, and headline names at the serif, and the rest at the sans. The add-on carries no copy of that
file, so a LineageOS update that changes it gets its own file edited. "The font edit" below has the rule.

The font edit comes last. The script copies each file, checks its hash against `semaphone.files`, and only then
edits the font file. A copy that fails takes back what was copied and leaves the font file alone. So the font file
never names a font that isn't there. If it ever did, the source reads as safe: a font file that can't be opened is
skipped (`SystemFonts.java:270-279`).

The removal zip has the same script and no payload. It deletes each file in `semaphone.files`, puts the kept font file
back, and removes the addon.d script. After it, the product and system partitions hold what they held before.

`60-semaphone.sh` runs after each LineageOS update. It copies the add-on's files from the old product partition to the
new one and edits the new build's font file, in the same order.

A script stops before it writes anything when:

- `ro.lineage.version` doesn't start with `24`;
- in recovery, the product block can't be mounted for writing;
- after an update, `/postinstall/product` isn't a mount point, by "The slot";
- the free space is under twice the payload;
- the font file is missing, or `font-edit.sh` exits 1;
- `font-edit.sh` exits 3 and no kept original lies beside the font file, which means something else edited it;
- or a file's hash in the zip is wrong.

### The font edit

The edit is one file, `addon/font-edit.sh`, so that the three places that run it can't drift apart.

| Who runs it | Which copy | How |
| --- | --- | --- |
| `update-binary`, in recovery | `font-edit.sh` at the top level of the zip, unzipped to a temporary folder | `sh font-edit.sh IN OUT` |
| `60-semaphone.sh`, after an update | `/product/etc/semaphone/font-edit.sh`, the running build's copy | The same, on the new slot's font file |
| `addon ready`, on the laptop | `font-edit.sh` in the folder `--scripts` names, which is `addon` unless told otherwise | The same, with the laptop's `sh`, on the file pulled from the phone |

`sh font-edit.sh IN OUT` reads `IN` and never changes it.

| Exit | What it means |
| --- | --- |
| 0 | `OUT` is written, and every font line in the families it knows names one of our files |
| 3 | `IN` is already edited: every such font line names one of our files already. No `OUT` |
| 1 | `IN` can't be read or holds no family it knows. No `OUT`, and the reason is on standard error |

The layout it reads is LineageOS's own, `fonts/etc/fonts_customization.xml` of `android_packages_overlays_Lineage`, 489
lines, installed as `/product/etc/fonts_customization.xml`. Two of its 40 families:

```xml
    <family customizationType="new-named-family" name="variable-display-large" fallback="google-sans">
        <font style="normal" weight="400">GoogleSansFlex-Regular.ttf
            <axis tag="wght" stylevalue="400"/>
            <axis tag="opsz" stylevalue="57.0"/>
        </font>
    </family>

    <family customizationType="new-named-family" name="google-sans-clock">
        <font>GoogleSansFlex-Regular.ttf
            <axis tag="ROND" stylevalue="100"/>
        </font>
    </family>
```

Each `<family` opening tag is one line and carries the name. Each `<font` line ends with the file's name, and its
`<axis` lines follow. The attributes come in either order, and two font lines have none. All 72 font lines name
`GoogleSansFlex-Regular.ttf`. The names are `google-sans`, `google-sans-flex`, `google-sans-medium`, `google-sans-bold`,
`google-sans-clock`, `google-sans-flex-clock`, four that start `google-sans-text`, and thirty that start `variable-`:
`display`, `headline`, `title`, `label`, and `body`, each in three sizes, plain and `-emphasized`.

The edit works a line at a time, with `sed` and `grep`, since recovery has no `awk`:

- It acts from a `<family` line whose name starts `google-sans` or `variable-` to the next `</family>`. Every other line
  is copied unchanged, and so is every `<axis` and `<alias` line.
- In those families, the file name that ends each `<font` line becomes one of ours. A family whose name holds `clock`,
  or starts `variable-display` or `variable-headline`, gets `shippori_mincho.ttf`. Any other gets `zen_kaku_medium.ttf`
  on a font line whose weight is 500 or more, and `zen_kaku.ttf` on the rest. Those are the three files in
  `apps/design/src/main/res/font/`. Which names get the serif follows the notes' "Trial add-on". The weight rule is
  Claude's call.
- An install over an earlier one first puts the kept original back, then goes on as a first install. So the second
  install gives the same tree as the first.
- The laptop's `sed` and `grep` are GNU's and the phone's are toybox's, so the script keeps to what POSIX gives both.

The first phone's file may differ from this one, and the trial's notes list other names from another build. That is why
`addon ready` pulls the phone's real file and runs the edit on it on the laptop before sitting 7 writes anything.

### The slot

The first phone has two slots, and the two scripts write different ones.

| Case | The slot it writes | How it gets there | Source |
| --- | --- | --- | --- |
| `update-binary`, in recovery | The one `ro.boot.slot_suffix` names, which is the slot recovery was started from and the one the phone starts next | It mounts `/dev/block/mapper/product` plus that suffix itself, after `blockdev --setrw`, and unmounts it at the end | LineageOS's install page, quoted under "Sources": after a build is installed, recovery is restarted before an add-on, so that recovery runs from the new slot |
| `60-semaphone.sh`, after an update | The other one, which the update just wrote | It mounts nothing. LineageOS's tool has mounted that slot's product partition at `/postinstall/product`. The script reads the running build's files under `/product` and writes under `/postinstall/product` | `backuptool_ab.sh:135-143` and `:145-157` |

The tool skips its mount without a word when it can't find the block (`backuptool_ab.sh:152-155`). So `60-semaphone.sh`
checks with `mountpoint` first and stops when `/postinstall/product` isn't one.

The script holds the literal line `# ADDOND_VERSION=3`. The tool reads a script's version with a `grep` for the pattern
`^# ADDOND_VERSION=` (`:20-24`). A script without the line counts as version 1 and is removed at the next update
(`:27-41`), and only version 3 or later gets the mount (`:76-78`).

It answers the six stages of LineageOS's own `50-lineage.sh`. It does all its work at `restore`, and nothing at the
other five: it copies each file `semaphone.files` lists, checks each hash, and then runs the font edit on the new slot's
font file. It starts `#!/system/bin/sh` and doesn't read LineageOS's functions file. The tool carries the script itself
to the new slot (`:27-50`).

Sitting 7 installs from recovery started out of the running system, so the first case is the running slot. Its way back
that installs LineageOS's own build restarts recovery before any add-on, for the reason the wiki gives.

### What recovery has

Recovery's programs come from one list, `shell_and_utilities_recovery` (`shell_and_utilities/Android.bp:40-49` of
`android_system_core`): `sh.recovery`, `toolbox.recovery`, `toybox_recovery`, and `ziptool.recovery`.

| Program | The names it answers to | Source |
| --- | --- | --- |
| `sh` | `sh`, with its own `echo`, `test`, `true`, and `false` | The list above |
| toolbox | `getevent`, `getprop`, `modprobe`, `setprop`, `start`, and `stop` | `toolbox/Android.bp:64-71` of `android_system_core` |
| ziptool | `unzip` and `zipinfo` | `Android.bp:242-245` of `android_system_libziparchive` |
| toybox | The names of `toybox_symlinks`. The scripts may use these: `basename`, `blockdev`, `cat`, `chcon`, `chmod`, `chown`, `cmp`, `cp`, `cut`, `df`, `dirname`, `grep`, `ls`, `mkdir`, `mktemp`, `mount`, `mountpoint`, `mv`, `printf`, `readlink`, `rm`, `rmdir`, `sed`, `sha256sum`, `sync`, `umount`, and `wc` | `Android.bp:249-439`, and `:542` for `toybox_recovery`, of `platform/external/toybox` |

toybox there has no `awk`, `sh`, `unzip`, or `getprop` of its own. The laptop test's `PATH` holds one folder of links:
`sh`, `getprop`, `unzip`, and the toybox names in the last row, and nothing else. `getprop`, `mount`, `umount`,
`mountpoint`, `blockdev`, and `chcon` are stand-ins that record their calls. The rest link to the laptop's programs.

The update script runs under the running build's shell, not recovery's (`backuptool_postinstall.sh:1-11`). That build
has all of these and more, so recovery's list binds both scripts.

### When the update script stops

From recovery, a stop shows on recovery's screen. After an update through the Updater, nobody sees it. The wrapper
always exits 0 (`backuptool_postinstall.sh:6-11`) and each script's status is ignored (`backuptool_ab.sh:85`), so the
Updater reports success.

The owner's phone is then LineageOS as it was before the add-on: LineageOS's typefaces, and no test app. Calls,
texts, alarms, Slauncher, Quiet, and every app the owner uses work as before, because part one puts nothing the owner
uses in the add-on. Nothing on the phone says the add-on is gone. It is found by the look of the type, and by
`check --addon` the next time the phone is on the cable, which is sitting 8 for the first update.

A new Android version can't arrive that way. The Updater won't install a build with a higher SDK level
(`InstallUtils.kt:25-37`), and the property that would allow it wasn't found set anywhere in LineageOS's default
branches. So the add-on meets a version it doesn't know only when someone installs one by hand from recovery, which
is a sitting.

### Tests on the laptop

The laptop test builds a made-up partition tree in a temporary folder and runs the real scripts against it with `sh`.
Each script puts one variable, `SEMAPHONE_ROOT`, in front of every path, and it is unset on a phone. `PATH` holds only
the links of "What recovery has", so a use of `awk` fails the test.

The tests: a first install; a second install over the first gives the same tree; removal gives back the starting tree,
compared file by file; `backup` then `restore` into a fresh tree gives the installed tree with the new tree's font file
edited; a copy that fails halfway leaves the font file unedited; and each stop above leaves the tree untouched.

Three more hold the scripts to this file. With the stand-in `getprop` answering `_a` for `ro.boot.slot_suffix`,
`update-binary` writes the tree's `product_a` and never `product_b`, and `60-semaphone.sh` writes only under the tree's
`/postinstall/product` and stops when the stand-in `mountpoint` says it isn't one. The stand-in `chcon` is called with
`u:object_r:system_file:s0` for each file `update-binary` writes. And `font-edit.sh` is run on the excerpt above, for
each of its three exits.

These tests can share the scripts' misreadings of a real phone. Sitting 7 is what proves the add-on.

The builder is `semaphone addon build`. It takes the signed APKs and the fonts, writes the allowlist, checks each
permission against `addon/permission-levels.tsv`, and writes two zips with fixed file times, so the same inputs give
the same bytes. `addon-build` makes that table from `core/res/AndroidManifest.xml` at the pinned commit.

## The laptop tool's new commands

Each follows the shape `tool-skeleton` set, with tests against the stand-in `adb`.

| Command | What it does |
| --- | --- |
| `addon build --apks DIR --fonts DIR --out DIR [--scripts DIR]` | Writes `semaphone-addon.zip` and `semaphone-addon-remove.zip`, with the three scripts from `--scripts`, which is `addon` in the current folder unless told otherwise. Touches no phone |
| `addon ready PHONE [--scripts DIR]` | Reads only. It checks the LineageOS version, the slot, and the product partition's free space, pulls the phone's font file, and runs `font-edit.sh` from `--scripts` on it with the laptop's `sh`. Exit 0 from the edit passes, and 1 or 3 fails the command with the reason. It saves the pulled file's hash in the private store, and says whether the hash equals the one saved before |
| `addon send PHONE ZIP` | Runs `adb -s SERIAL sideload ZIP`. It refuses unless `adb get-state` prints `sideload`, which means Geoff has put the phone in recovery by hand |
| `addon grant PHONE` | Grants the test app its dangerous permissions, sets its app op `WRITE_SMS`, and allows its do-not-disturb access. It grants nothing to any other app |
| `addon revoke PHONE` | Takes back the two grants that outlast their use: the test app's app op `WRITE_SMS` and its do-not-disturb access. It reads `dumpsys notification --zen` first and refuses, changing nothing, while the `automaticRules` block holds a line with the test app's `pkg=`. Otherwise it runs `cmd appops set PACKAGE WRITE_SMS default` and `cmd notification disallow_dnd PACKAGE`. It does nothing to any other package. After a refusal, a `probe` removes the leftover rule and `addon revoke` is run again |
| `probe PHONE` | Clears the log, starts the test app's `Run`, waits for `done N`, and prints the lines. It saves them in the private store. Exit 1 when no `done` line comes, when N isn't the count of lines, or when a `.restore` line says `failed` |
| `probe PHONE --call NAME` | Asks for one by-hand call, by "The by-hand interface". It refuses a name that isn't on the by-hand list before it reaches the phone, starts `Run` with `--es call NAME`, prints the reading before and after, and exits 1 when they differ or a line is missing |
| `report PHONE --apk FILE` | Installs the report app after the certificate check, then sends the token it reads on its own standard input with `content write`. Built by `report`, which adds the module to `MODULES` in `cli.py` |

Each new module adds itself to `MODULES` in `cli.py`, which on `main` is `(check, copy, restore, install, update)`.

`check PHONE --addon` adds the add-on's lines: the test app's system copy is present and privileged, each file in
`semaphone.files` has its hash and the label `u:object_r:system_file:s0`, read with `ls -Z`, and the font file is the
edited one. Without the option `check` is as before.

Two changes serve Quiet, and `quiet-commands` builds both.

`install` allows Slauncher's do-not-disturb access with `cmd notification allow_dnd` when the build it installs asks for
`ACCESS_NOTIFICATION_POLICY`, so the grant arrives with the first Slauncher that has Quiet. Neither `install` nor `back`
ever runs `disallow_dnd`. Dropping an access leaves its rule on with the app unable to end it, by "Ending Quiet over the
cable". Only `addon revoke` and sitting 9's way back drop one, and both read the rules first.

`check` then has a line for that access. Its "Calls ring" line keeps every pass it has on `main`: do-not-disturb off,
and priority mode with calls from anyone, which is the fixture `dnd-calls-from-anyone`. It adds one pass: Quiet's rule
is the only rule on, and its end is ahead of the phone's clock. Every other state fails as it does today.

`check` reads the rules from the `--zen` listing it already asks for:

- It reads the `automaticRules={` block and the `manualRule=` line, and skips `deletedRules=`.
- A rule is on when it shows `enabled=TRUE` and either `conditionOverride=OVERRIDE_ACTIVATE`, or
  `conditionOverride=OVERRIDE_NONE` with `state=STATE_TRUE` or `state=STATE_UNKNOWN`. That is Android's own test
  (`ZenModeConfig.java:2646-2656`). All three fields are printed before the name.
- Quiet's rule is the one with `name=Quiet` and `pkg=io.github.glw907.semaphone.slauncher`. Its end is the number that
  ends `conditionId=semaphone://quiet/CHOICE/SECONDS`, compared with `adb shell date +%s`.
- An app chooses its rule's name, and the name is printed before `conditionId=` and `pkg=`, so a name can imitate both.
  The count of rules that are on comes from the fields before the name, which a name can't reach, and more than one
  fails the line. The policy line must also let through calls from starred contacts and repeat callers. So a forged name
  could pass another app's rule off as Quiet's, but only one that lets the same calls ring. `quiet-commands`' security
  reviewer reads this parsing.

`check` also prints two notes, each a line that starts `note` and fails nothing:

- `note quiet-on` while Quiet's rule is on. Sitting 9's way back waits for this note to go before it drops the access,
  because a passing "Calls ring" line doesn't say Quiet is off.
- `note no-favorites` when Slauncher's access is allowed and nobody is starred. It counts the rows the query below
  returns, which the shell may read (`packages/Shell/AndroidManifest.xml:43`). It asks for ids only and prints no name
  or number.

```sh
adb shell content query --uri content://com.android.contacts/contacts --projection _id --where starred=1
```

## Quiet

Quiet belongs to Slauncher, by proposed record 0006.

- **The rule.** One `AutomaticZenRule` named "Quiet", with its own `ZenPolicy`: calls from starred contacts, a second
  call from the same number within 15 minutes, and alarms come through. Texts wait. Everything still shows, so a
  silenced call still gets its ochre dot.
- **Its configuration activity.** Android refuses a rule that names neither a configuration activity nor a condition
  service (`NMS:6781-6787`). Under its strict check, an activity that isn't found or isn't enabled counts as none
  (`:6790-6817`). The rule names the page's activity. So `quiet` adds that activity, as an empty `Page`, and
  `quiet-page` fills it. The rule has no condition service, so only Slauncher changes its state
  (`ZenModeConditions.java:73-83`). It doesn't allow manual invocation, which is the default.
- **Favorites.** A favorite is a contact starred in the phone's Contacts app, and starring one there is how someone adds
  one. That is the spec's call 7, which Geoff accepted on 2026-12-31, and it closes the question `BACKLOG.md:99` left
  open. The policy's starred senders read the same star, so nothing of ours stores a list. With nobody starred, only a
  repeat caller rings, which is what `check`'s note is for.
- **The choice and the end live in the rule.** The rule's condition is the address `semaphone://quiet/CHOICE/SECONDS`.
  Slauncher keeps no file of its own for either, so the phone's record and ours can't disagree, and the end can be read
  before the first unlock. The choice is there because the end can't tell it: at 6:00, "For an hour" and "Until morning"
  both end at 7:00.
- **Turning it on.** Slauncher updates the rule's address and sets its state true with `setAutomaticZenRuleState`. "For
  an hour" ends 60 minutes from now. "Until morning" ends the next time the clock reads the hour morning starts.
- **When morning starts.** 7:00 until the owner picks another hour from a list of 5:00 to 9:30 by half hours. Ten lines
  fit without scrolling, and none needs a.m. or p.m. The list has the form of the other pages that choose one thing. We
  found no study that compares a list with a wheel for picking a time, so the range and the form are judgment. Slauncher
  keeps the hour as minutes after midnight in its `SharedPreferences`, behind the `MorningStart` interface in `phone`. A
  value the page doesn't list reads as 7:00. The receivers never read it.
- **Changing the hour while Quiet is on until morning.** The end moves to the new hour on the date it already had. If
  that time has passed, Quiet ends, and it never jumps to the next day. A new address clears the rule's state
  (`ZenModeHelper.java`, `populateZenRule`), so Slauncher updates the address, sets the state true again, and sets the
  alarm, the same steps as turning Quiet on. A failure between them leaves Quiet off, which is the safe side.
- **Ending.** An exact alarm at the end time sets the state false. It uses `USE_EXACT_ALARM`, a normal permission.
  Three more things end a rule whose time has passed: Slauncher starting, the first screen coming to the front, and
  the phone starting.
- **A restart in the night.** A restart clears every alarm, and the phone stays locked until someone unlocks it. Both
  receivers are `directBootAware`. The receiver for the phone starting answers `LOCKED_BOOT_COMPLETED` and
  `BOOT_COMPLETED`. It ends a rule past its end, or sets the alarm again, and that alarm then reaches the alarm's
  receiver while the phone is still locked. Neither reads a file of ours: the end time is in the rule, which the system
  holds, and the rest is the clock. If Slauncher has an `Application` class, it opens no file as it starts, because the
  app's ordinary storage is closed until the first unlock. Sitting 9 leaves the phone locked past the end to prove it.
- **The decisions are plain Kotlin.** `quietEnd(now, choice, morning)` and `quietIsOver(now, until)` have tests for
  midnight, 6:59, 7:00, a clock change, and a zone change. The alarm's time is an instant, so a change of zone doesn't
  move it.
- **In `phone`.** One interface, `Quiet`, with a `Flow` of the state (off, or on with a choice and an end),
  `turnOn(choice, until)`, and `turnOff()`. One real class and one stand-in.
- **The page** is an activity in Slauncher, to the two "Quiet" frames of `docs/mockups/settings-pages-2.png`. Its screen
  is `QuietScreen.kt`, so code rule 2 and gate leg 70 hold it to no `android.` import. It is the first page of the
  settings family, so its line, its gap between groups, its word on the right, and its note are built once in
  `apps/design` for part two's pages to use. "Morning starts" opens the page `morning-page` builds, to
  `docs/mockups/morning-starts.png`. The pull-down switch and "Quiet until 7:00" on the first screen both open it.
- **The switch** is a `TileService` that opens the page and changes nothing itself. The page's activity also answers
  `ACTION_QS_TILE_PREFERENCES`, so a long press on the switch opens Quiet's page. Without that, a long press opens
  LineageOS's page about the app (`CustomTile.java:392-403`), which record 0004 forbids.
- **Provisioning.** The switch joins the list as `custom(PACKAGE/CLASS)`, last, with the class in the short form
  `CustomTile.java:558-560` writes. A parenthesis means something to a shell, and the command passes through two, so the
  skill's step becomes the line below: double quotes for the laptop's shell, single quotes for the phone's.
  `settings.tsv` holds the same list under `sysui_qs_tiles`.

```sh
adb -s "$SERIAL" shell "cmd statusbar set-tiles 'wifi,bt,hotspot,cell,flashlight,airplane,battery,color_correction,custom(PACKAGE/CLASS)'"
```

### Ending Quiet over the cable

Android keeps a rule when its app loses the access, so the order matters. Sitting 9's way back is:

1. Tap "Off" on Quiet's page.
2. Run `check`, and see no `note quiet-on`.
3. Only then, `adb shell cmd notification disallow_dnd io.github.glw907.semaphone.slauncher`.

Dropping the access first removes no rule (`NMS:1199-1221`). The rule would stay on, and Slauncher's call to end it
would fail the access check (`NMS:6890-6895`). Calls from anyone but a favorite would then stay silent, with nothing on
the phone able to end it.

If Slauncher won't open, the way back is the cable:

1. `adb uninstall io.github.glw907.semaphone.slauncher`. When a package is removed and isn't being replaced
   (`NMS:2530-2531`), its rules and its access go with it (`ConditionProviders.java:227-243`,
   `ZenModeHelper.java:855-883`).
2. Run `check`: no `note quiet-on`, and "Calls ring" passes.
3. `install` puts Slauncher back and makes it the home app again. Its layout is the `Settings.Secure` key
   `semaphone_layout` (record 0002), which an uninstall doesn't touch. Until then the phone shows the home app it had
   before.

Nothing shorter exists. `cmd notification set_dnd off` doesn't end an app's rule: the shell's change counts as the
user's in SystemUI, and only another origin turns automatic rules off (`ZenModeHelper.java:1593-1625`). No shell command
sets or removes one rule. `service call notification` with a transaction number would, and the number moves between
builds, so it is no way back to write down.

The same trap was looked for wherever an access is dropped. `install` and `back` never drop one. `addon revoke` reads
the rules first. The removal zip takes the test app away with no broadcast, so a rule of the test app's would stay
listed, but that rule is disabled and never on. At sitting 7 the first removal comes before `addon grant` and `probe`,
when no rule or access exists yet.

### Why not Android's own timed do-not-disturb

It would hold the end time in the system, so nothing would depend on Slauncher running. It is closed to us in three
ways.

- The call that takes an end time is `setZenMode` with a countdown condition. It is for the system and SystemUI only
  (`NMS:6679-6680`), by `STATUS_BAR_SERVICE`, which is `signature|recents` (`core/res/AndroidManifest.xml:6094-6095`).
  A privileged app can't hold it.
- What an app may call, `setInterruptionFilter`, has no end time and becomes a rule of the app's own (`NMS:6942-6965`).
  An app's rule can't borrow the system's timer (`ZenModeConditions.java:125-138`).
- The shell holds `STATUS_BAR_SERVICE`, and its `cmd notification set_dnd` still takes no time
  (`NotificationShellCmd.java:172-193`). No cable is there when the owner starts Quiet anyway.

The manual rule's policy isn't ours to set either (`NMS:7292-7300`), so calls from favorites, repeat callers, and
alarms couldn't be made to fit it. The design stays.

### After a force stop

A force stop removes Slauncher's alarm (`AlarmManagerService.java:5145-5169`) and puts it in the stopped state
(`ActivityManagerService.java:4518`). A stopped app gets no broadcast, the phone starting included, by Android's
documented rule. It leaves that state when one of its activities is next shown (`TaskFragment.java:1515-1520`).

So after a force stop, Quiet stays on past its end until the first screen is next shown. Slauncher's check as the
first screen comes to the front then ends it. If the first screen was in front at the force stop, Android shows it
again at once. Only `am force-stop` over the cable and the button on LineageOS's page about the app force stop an
app. A crash, a kill for memory, and an install over the top all keep the alarm.

## Report a problem

It is a separate app, `apps/report`, package `io.github.glw907.semaphone.report`, by proposed record 0007. It asks for
`INTERNET` and nothing else. It is installed over the cable, and only on a phone where Geoff wants it.

- One page, to the "Report a problem" frame of `docs/mockups/settings-pages-2.png`: a line to type on, the note
  "This is public. Leave out names.", and "Send". Its screen is `ReportScreen.kt`, so code rule 2 and gate leg 70
  cover it.
- It sends one request to GitHub, `POST /repos/glw907/semaphone/issues`, with the first line as the title, the typed
  words, and two versions: LineageOS's and Slauncher's. It sends nothing else. It uses the platform's
  `HttpsURLConnection` and no library.
- The token is a fine-grained GitHub token for this repo's issues only, with an expiry of 90 days. Geoff makes it,
  and it arrives by `secret-receive`. The tool sends it with `adb shell content write --uri
  content://io.github.glw907.semaphone.report.token/token`, on standard input, so it is never on a command line.
- The provider holds a secret, so it is closed four ways. Its read permission and its write permission are both
  `android.permission.DUMP`, which the shell holds and an ordinary app can't. It answers only `openFile`, and only the
  mode `w`, which is what `content write` asks for (`Content.java:642-643`). It refuses `r`, `rw`, `wa`, and every other
  mode, and it refuses `query`, `insert`, `update`, and `delete`. So nothing reads the token back out, the shell
  included. The manifest sets `android:allowBackup="false"`, so no backup carries the token off the phone. The app keeps
  it in one private file, never shows or logs it, and sends it only to GitHub.
- With no token, or an expired one, the page says the phone needs the laptop, and keeps what was typed.
- With no connection, it says so and keeps what was typed. It doesn't queue anything.

The request, the title rule, and the failure messages are plain Kotlin with tests against a stand-in for the
connection. `docs/code-rules.md` rule 8 says the first stage has no network code, so `records` writes this app in as
the one exception.

The tool can't pass standard input today. On `main`, `Adb.run` in `tool/src/semaphone/adb.py` always passes
`stdin=subprocess.DEVNULL`, and the stand-in, `tool/tests/fake_adb.py`, logs its arguments only. So `report` changes
both:

- `Adb.run` gains an optional `stdin: bytes | None`. Given, it is passed as `input=`. Left out, the call is what it was.
- The stand-in appends what it read on standard input to the file `FAKE_ADB_STDIN` names, and only when that variable is
  set. Its log keeps its format, so every older test passes unchanged.
- `report` reads the token from its own standard input, never from an argument or the environment.

The first spec's research says a later task adds fixtures and never edits the stand-in. The spec's run rules make
`report` the one exception.

## Picture tests

Roborazzi 1.85.0 with Robolectric 4.18.1 draws a Compose preview on the laptop's Java and compares it with a saved
picture. Robolectric lists Android 17, and needs Java 21 to draw it (`DefaultSdkProvider.java:78-79`). The laptop has
only Homebrew's `openjdk@17`. So Homebrew's `openjdk@21` is the chain's start condition 6. The session with Geoff
installs it before the start, and no task installs a Java.

Only the picture tests run on 21. Every module stays on `jvmToolchain(17)`, and only the unit tests' launcher of a
module that holds pictures asks for Java 21. `apps/gradle.properties` gains two lines:

```properties
org.gradle.java.installations.auto-download=false
org.gradle.java.installations.paths=/home/linuxbrew/.linuxbrew/opt/openjdk@21/libexec
```

The first keeps the foojay plugin that `apps/settings.gradle.kts` applies from fetching a Java. The second is Homebrew's
fixed place on Linux, the same on each machine that runs the gate, so a bare `./gradlew` and the gate's legs find Java
21 with no variable set. Toolchain 17 is still met by the Java that runs Gradle.

Robolectric fetches its own Android jar for API 37 from Maven Central at the first test run, and that is allowed. It
isn't the stubs jar `system-calls` pins. Whether it draws our screens and fonts at API 37 isn't proved, and
`picture-tests` finds out. There is no fallback to API 36: it needs the same Java, and a picture drawn at another API
than the phone's proves less than it seems to. If API 37 can't be drawn, the task stops with its items unmet. It is the
chain's last task, so nothing waits behind it.

After it merges, the gate needs `openjdk@21` on every machine that runs it. Leg 70 runs every module's unit tests, the
picture modules' included, and leg 75 compares the pictures.

It saves one picture each for the first screen, More, Quiet's page, the morning page, and the report page, in light and
in dark, under each module's `src/test/snapshots/`. A gate leg runs `verifyRoborazziDebug`. A reviewer still compares a
new screen with its drawing. The saved pictures only catch a later change.

## Rows the rule files need

`records` adds these to `docs/code-rules.md`. No task edits `docs/design-rules.md`.

In "Model files":

| For | Read | Take | Leave |
| --- | --- | --- | --- |
| The add-on's scripts | `LineageOS/android_vendor_lineage` at `b160d7818d890f7737cfa8f5e64bbc8b47cd6da4`: `prebuilt/common/bin/backuptool_ab.sh`, `backuptool_ab.functions`, and `50-lineage.sh` | The stages a script is called with, where the new slot is mounted, and how the product block is found and made writable | Its handling of older script versions |
| What recovery gives a zip | `LineageOS/android_bootable_recovery` at `c0d862b4094df9890755dee23f05617d5bd37132`: `install/install.cpp:340-375` | The three arguments, and the pipe for messages | |
| A line with a state word, and a line that is one of a set | `LineageOS/android_frameworks_base` at `a13cf5bff16adc794aabde96c1855f2851fcbd4f`: `packages/SettingsLib/Spa/spa/src/com/android/settingslib/spa/widget/preference/SwitchPreference.kt` and `RadioPreferences.kt` | The role, state, and label each gives a screen reader | Material, and the switch and the round mark: ours are words |
| An alarm that survives a restart | `LineageOS/android_packages_apps_DeskClock` at `3061ca2ac906e84a4bb53cf900efca96a2c2c09d`: `src/com/android/deskclock/AlarmInitReceiver.java` | Which broadcasts to answer, and setting the alarm again from saved state | Its wake lock and its database |

No model was found for a do-not-disturb rule held by an app, a pull-down switch, or a provider that takes a file from
the shell. Those tasks read Android's reference for `AutomaticZenRule`, `TileService`, and `ContentProvider.openFile`,
and say so in `## Decisions`. Our merged code becomes the model after that.

Rule 1 gains: "`apps/probe` and `apps/report` are two more apps. `apps/probe` is the test app. It uses neither library,
and it is thrown away after part two. `apps/report` uses `design` and not `phone`, so that none of `phone`'s permissions
reach its manifest."

Rule 5 gains: "`apps/probe` and `apps/report` each keep what they read from the phone behind one interface of their own,
with a stand-in, and not in `phone`."

Rule 8 gains: "The one exception is `apps/report`, which sends a report to GitHub with the platform's own connection
class."

Rule 2 needs no new words. It covers any `*Screen.kt`, and gate leg 70 searches all of `apps` for the import, so
`QuietScreen.kt` and `ReportScreen.kt` fall under both by their names.

## Searches behind the file list

Each ran with `grep -rn` from the repo's root, and `docs/specs/` is left out of the counts.

| Search | Hits | What happens to each |
| --- | --- | --- |
| `stock Settings` | 1 | `CLAUDE.md:19`. Left alone: record 0004 stands |
| `0004` or `No stock Settings` | 1 | `docs/decisions/0004-no-stock-settings.md`. Left alone |
| `full backup` | 2 | `BACKLOG.md:25` and `:46`. `records` moves `settings app` ahead of it, by Geoff's ruling of 2026-12-31 |
| `sysui_qs_tiles` | 1 | `.claude/skills/provisioning-a-phone/references/settings.tsv:30`. `quiet-page` adds Quiet's switch |
| `set-tiles` | 2 | The same line, and `.claude/skills/provisioning-a-phone/SKILL.md:126`, the command that sets the list. `quiet-page` adds the switch there too |
| `system-stubs` | 4 | `docs/phone-software-notes.md:182`, which `system-calls` corrects. Three in `trial/`, left alone |
| `network code` | 1 | `docs/code-rules.md:23`. `records` adds the exception |
| `fonts_customization` | 2 | `docs/phone-software-notes.md:378` and `trial/phone.py:103`. Both left alone |
| `allow_dnd` | 1 | `BACKLOG.md:97`, inside #1. Left alone |
| `adds a favorite` | 1 | `BACKLOG.md:99`, which `records` replaces with the answers in calls 7 and 9 |
| `trial` in `CLAUDE.md`, `README.md`, `BACKLOG.md`, and the notes | 22 | All left for #4, in part two |

New folders: `addon/`, `apps/probe/`, and `apps/report/`. `apps/` and `tool/` are on `main` since pull requests 5 and
4.

## Proposed records

`records` writes each as a file in `docs/decisions/`, with the status `Accepted`. Each is 200 words or fewer.

### 0005. The add-on and its ways back

```markdown
# 5. The add-on and its ways back

## Status

Accepted

## Context

A privileged app must be on a system partition. Our own LineageOS build would make every update ours to build, and a
root tool makes bank apps refuse. A zip installed from recovery does neither. The plainest option is to install over
the cable only, and that gives no privileged permission.

## Decision

One zip, installed from recovery, puts its payload on the product partition and one script in `/system/addon.d`, which
carries it across a LineageOS update. It edits the build's font file and keeps the original. A second
zip removes every file the first one listed. The first payload is the test app, its allowlist, and the typefaces:
nothing the owner uses. Removal is tried before anything rests on the add-on. Geoff starts recovery by hand, and
USB debugging stays on.

## Consequences

Holding it costs a recovery step for each new add-on, and a check after each LineageOS update, because a script that
stops there says nothing (`backuptool_ab.sh:85`). Undoing it is the removal zip. If the phone won't start,
LineageOS's own build installed from recovery rewrites the product partition and keeps the owner's data.
```

### 0006. Quiet belongs to Slauncher

```markdown
# 6. Quiet belongs to Slauncher

## Status

Accepted

## Context

Quiet must always end. Android's own timed do-not-disturb would hold the end for us, and it is closed: the call that
takes an end time is for the system and SystemUI (`NotificationManagerService.java:6679-6680`), by a permission no app
of ours can hold (`core/res/AndroidManifest.xml:6094-6095`). An app's own rule ends only when the app says so
(`ZenModeConditions.java:125-138`). The plainest option is a small app of its own, and it may not run for days.

## Decision

Slauncher holds the rule, the alarm that ends it, and Quiet's page. Which choice is on and when it ends are stored in
the rule's own condition address, and the hour morning starts in Slauncher's preferences. Slauncher checks the end when
it starts, when the first screen comes to the front, and when the phone starts. The pull-down switch opens Slauncher's
page.

## Consequences

Holding it costs a settings page outside the settings app, built from shared pieces in `design`. A force stop removes
the alarm and keeps Slauncher stopped until its first screen next shows (`AlarmManagerService.java:5145-5169`,
`TaskFragment.java:1515-1520`), so Quiet can then run past its end until someone goes to the first screen. Undoing it
means moving the rule to another app, after the app that made it deletes it.
```

### 0007. "Report a problem" is its own app

```markdown
# 7. "Report a problem" is its own app

## Status

Accepted

## Context

Geoff asked for a way to file a GitHub issue from the phone during development. Filing one needs the internet and a
token, and the phone has no browser. The options were a page in Slauncher and a small separate app. The plainest
option is a page in Slauncher that sends the report itself, and that puts network code and a token in the home app,
against code rule 8.

## Decision

A separate app, `io.github.glw907.semaphone.report`, asks for `INTERNET` only. It holds a GitHub token limited to this
repo's issues with a 90-day expiry, sent over the cable on standard input. It sends the typed words and the versions
of LineageOS and Slauncher, and its page says the report is public. It is installed only where Geoff wants it.

## Consequences

Holding it costs one more app to sign and a token to renew every 90 days. Undoing it is uninstalling the app and
revoking the token. A stolen token can open and edit issues on a public repo, and nothing more.
```

## For part two

Whoever writes part two starts here. Nothing under this heading is built or accepted by this spec.

### What part two decides from sitting 7

- **Permissions and filters.** The settings app's permission list and its door's filters are chosen from the test
  app's lines. They go in with the add-on that first carries the settings app, at part two's sitting. A privileged
  permission is granted only from the system copy (`AppIdPermissionPolicy.kt:1764-1786`), and a filter keeps its
  priority only if the system copy had it (`ComponentResolver.java:493-640`). So each one added later takes a new
  add-on through recovery.
- **The door's extras and data.** Each of the door's actions is checked for the extras and data a caller may send.
  Dropping them could open a generic screen where an app asked for a specific one. The check fires each action over
  the cable with that data, with `am start -a ACTION` and the extras, and compares what opens.
- **No stopgap.** The door claims no action whose page isn't built, and no line opens a LineageOS screen until its
  page exists. The door, the main list, and the pages arrive together.
- **A dropped add-on.** Once the settings app is in the add-on, an update script that stops costs the app its
  privileged calls, and nothing says so (`backuptool_ab.sh:85`). Part two designs how the phone says it, for example
  a settings app that sees it is no longer privileged.
- **Sitting 8 first.** Part two's sitting waits for sitting 8, because the settings app is the first thing in the
  add-on that the owner would miss.
- **What the test app didn't try.** The calls marked "Part two" in the lines table, and the three permissions it left
  out: `MASTER_CLEAR`, `REBOOT`, and `CHANGE_COMPONENT_ENABLED_STATE`.
- **Slauncher** moves into the add-on at part two's sitting, under the same key, as the milestone's "Done when" says.
- **Two lines belong to later milestones.** Unless Geoff rules otherwise, "Backup" opens Seedvault and shows no date
  until `full backup`, and "Update" opens LineageOS's Updater until `cloudflare`.

### Proposed and not ruled

Geoff heard each of these without objecting. None is his ruling, and part two lists each as a call of Claude's.

- "Erase everything" sits behind a warning and the PIN.
- The ringtone line changes the sound for calls only.
- Holding "Update" brings LineageOS's Settings back.
- A city is chosen by typing its name. The page says "Lisbon time", and later asks "Still in Lisbon?"
- "Backup" opens Seedvault until `full backup`.
- The three lines that can't work as drawn are settled from the test app's lines.
- Each polish number in `docs/design-rules.md`.

### The door

The settings app has one activity that others can reach, `Door`. Its system copy carries each filter below at
priority 100. LineageOS's highest is 32. The build fails if any action here has a LineageOS filter at 100 or more in
the pinned table. Each action gets a filter of its own, so a filter that changes later can't cut the others' priority.

`Door` looks the action up in one table in plain Kotlin and opens our page.

| Action | Our page | LineageOS's activity that answers today |
| --- | --- | --- |
| `android.settings.SETTINGS`, and the launcher entry | Settings | Its front page, at priority 1 |
| `android.settings.WIFI_SETTINGS` | Wi-Fi | `Settings$WifiSettingsActivity` |
| `android.settings.BLUETOOTH_SETTINGS` | Bluetooth | `Settings$ConnectedDeviceDashboardActivity` |
| `android.settings.WIRELESS_SETTINGS`, `AIRPLANE_MODE_SETTINGS` | Mobile | `Settings$NetworkDashboardActivity` |
| `android.settings.DATA_ROAMING_SETTINGS`, `NETWORK_OPERATOR_SETTINGS` | Mobile | `Settings$MobileNetworkActivity` |
| `android.settings.DATA_USAGE_SETTINGS` | Data used | `Settings$DataUsageSummaryActivity` |
| `android.settings.TETHER_SETTINGS`, `com.android.settings.WIFI_TETHER_SETTINGS` | Hotspot | `Settings$TetherSettingsActivity`, `Settings$WifiTetherSettingsActivity` |
| `android.settings.SOUND_SETTINGS` | Sound | `Settings$SoundSettingsActivity` |
| `android.settings.ZEN_MODE_SETTINGS` | Quiet, in Slauncher | `Settings$ModesSettingsActivity` |
| `android.settings.DISPLAY_SETTINGS`, `DARK_THEME_SETTINGS`, `NIGHT_DISPLAY_SETTINGS` | Display | `Settings$DisplaySettingsActivity`, `Settings$DarkThemeSettingsActivity`, `Settings$NightDisplaySettingsActivity` |
| `android.settings.SECURITY_SETTINGS` | Lock | `Settings$SecurityDashboardActivity` |
| `android.settings.DATE_SETTINGS` | Time zone | `Settings$DateTimeSettingsActivity` |
| `android.settings.DEVICE_INFO_SETTINGS` | Device info | `Settings$MyDeviceInfoActivity` |
| `android.settings.BATTERY_SAVER_SETTINGS` | Battery | `Settings$BatterySaverSettingsActivity` |
| `android.settings.INTERNAL_STORAGE_SETTINGS` | Storage | `Settings$StorageDashboardActivity` |
| `android.settings.CAPTIONING_SETTINGS` | Hearing | `Settings$CaptioningSettingsActivity` |
| `android.settings.EMERGENCY_SETTINGS` | Emergency | `Settings$EmergencyDashboardActivity` |

Every activity in the third column is exported and asks no permission, by the parsed manifest. That parse can be
committed as a small table with the commit it came from, so a test fails when the door claims an action it lacks.

App pages stay LineageOS's on purpose: `APPLICATION_DETAILS_SETTINGS`, the app list, notifications, location, and
accessibility. Whether another app's link to one of them should land on a page of ours is for `other settings`.

When the add-on is gone, the copy of our app that remains is an ordinary app. Its priority falls to 0, and
LineageOS's front page answers the gear again. Without recovery, `pm disable-user` on our package over the cable does
the same.

### Two drafted records

Both are drafts for part two to number and propose. The first would supersede record 0004.

```markdown
# 8. LineageOS's screens we open on purpose

## Status

Proposed

## Context

Record 0004 said nobody is sent to stock Settings. The settings app now exists, and a few jobs are better left to
LineageOS: they are rare, hard to get right, or guarded by the system's own key. The other options were to build
every screen ourselves and to hide those lines. The plainest option is to open LineageOS's Settings for anything we
lack, with no list.

## Decision

This record supersedes 0004. A page of ours opens a LineageOS screen only for a job on this list: voicemail, medical
facts, emergency contacts, the PIN, fingerprints, "Another network", adding an eSIM, the last step of an erase, and
blocking unknown callers. No message of ours sends a person to Settings, and the laptop still grants a refused
permission.

## Consequences

Holding it costs a mixed look for those jobs. Undoing it means building those screens, or hiding the lines.
```

```markdown
# 9. One door, ahead of LineageOS's Settings

## Status

Proposed

## Context

Android grants an updated system app a privileged permission only if its system copy asked for it
(`AppIdPermissionPolicy.kt:1764-1786`), and keeps a filter's priority only if the system copy had that filter
(`ComponentResolver.java:493-640`). LineageOS's front page answers the gear at priority 1. The other options were
several exported pages and turning LineageOS's Settings off. The plainest option is to turn it off, and an update
that drops the add-on would then leave no settings at all.

## Decision

The settings app has one exported activity, `Door`, whose filters outrank LineageOS's. Its permissions and filters are
chosen from the test app's results, and they go in with the add-on that first carries the app. `Door` opens our page
for each action it claims, and it claims no action whose page isn't built. LineageOS's screens stay installed until
`other settings`.

## Consequences

Holding it costs a new add-on through recovery for each permission or filter added later. Undoing it is the removal
zip, after which LineageOS's front page answers the gear again.
```

### A row for the design rules

Part two may add this to "Allowed differences" in `docs/design-rules.md`:

| Difference | Reason |
| --- | --- |
| Holding "Update" is the only way to bring LineageOS's Settings back | It is for whoever repairs the phone, and the owner never needs it |

## Choices screened out

Each was weighed by the seven tests of `planning-a-system.md` and didn't earn a record.

- The cut into two specs: a plan, and the second spec can redraw it.
- The test app as its own module, its line format, and its treatments: thrown away after part two.
- The hours "Morning starts" lists: one list, and a later commit changes it.
- Roborazzi and Robolectric: named already in `docs/phone-software-notes.md`, "To add with the finished apps".
- The city list's source: part two's choice. DeskClock's 340 cities are Apache 2.0, and GeoNames' 25,000 need a credit.
- Paired backgrounds: nothing here. Milestone `look and sound` has them.
- A call screener of our own for "Block unknown": it would have to copy LineageOS's pause after an emergency call.
- Building LineageOS ourselves, and a root tool: inside record 0005's context.
- A second holder for Quiet's rule, so a force stop of Slauncher can't strand it: one more app for a case only the
  cable or LineageOS's page about the app can cause.
- `cmd notification set_dnd off` as the way to end Quiet over the cable: it doesn't end an app's rule.
- `service call notification` with a transaction number: the number moves between builds.
- A receiver in Slauncher that the shell could ask to end Quiet: one more door into the home app, and no help when
  Slauncher won't run.
- Battery saver tried over wireless debugging, off the cable: part two's choice, with the settings app's own sitting.
- A picture fallback to API 36: it needs Java 21 as well, and it isn't the phone's API.
- A copy of Java fetched by Gradle: a task would then install a Java, which the run rules refuse.

## Minutes

Semaphone has three measured tasks, all documents and scripts, which is too few to plan code from. The minutes come
from dubplate's 110 measured tasks: planned at a middle value of 85, with the actual time 1.1 times the plan at the
middle and under 2.2 times for nine in ten. Every task here is 90 or under.

The first spec gave 12 to 25 points of the weekly limit for eleven tasks of this size. Thirteen tasks here, with four
extra readers on Opus at high, come to about 15 to 33.

## Not verified

- That recovery on the first phone can mount the product partition for writing, and that it has room. Only an image
  from another phone's build was read. Sitting 7 finds out, after `addon ready` has read the phone.
- That the add-on's script runs after a real LineageOS update and the files arrive in the new slot. Sitting 8.
- Where the update scripts' output goes when an update comes through the Updater.
- What happens when the add-on is installed while an update is still finishing in the background. Sitting 7 installs
  no add-on within a day of a LineageOS update.
- That a broken font file can't stop the phone from starting. The source reads as safe, the script's order rules it
  out, and the removal zip is the way back.
- That a stopped app gets no broadcast when the phone starts. It is Android's documented rule and wasn't read in
  source.
- That Android shows the first screen again at once after a force stop of the home app. Sitting 9 sees it.
- The policy line's word for starred contacts. `check` on `main` reads `priorityCallSenders=PRIORITY_SENDERS_ANY`, and
  the starred form wasn't read in source. `quiet-commands` reads `NotificationManager.java` first.
- That `setAutomaticZenRuleState`, `getAutomaticZenRules`, and an exact alarm work before the first unlock. Only the
  receivers' side was settled. Sitting 9's locked restart proves it.
- That `adb uninstall` reaches the removal path as it reads. Sitting 9's way back runs `check` before it goes on.
- That LineageOS's own screens offer no way to turn Quiet's rule on by hand. A rule turned on that way carries an
  override, and Slauncher's false doesn't end it (`ZenModeConfig.java:2676-2688`). `check` counts such a rule as on.
- The call log provider's own check on a delete from the shell. Only the shell's permission was read.
- That recovery lets `update-binary` set a label with `chcon`. `check --addon` reads each label at sitting 7.
- That an `<axis` line does no harm on a font that lacks that axis. Sitting 7 sees the typefaces.
- That Gradle takes Homebrew's `libexec` folder as a Java 21 home. Nothing is installed there yet, and `picture-tests`
  item 4 quotes the run's own line.
- That a starred contact's call rings during Quiet before the first unlock.
- Each "Unknown" row of the table of lines. The test app answers some at sitting 7, and part two's sitting the rest.
- Which `Settings` key each "Unknown" row means. `probe-writes` names each from the pinned source.
- That Robolectric draws our screens at API 37.
- Which package draws the three buttons on the first phone.
- The entry points of LineageOS's voicemail, emergency, eSIM, backup, and update screens. Part two reads them.
