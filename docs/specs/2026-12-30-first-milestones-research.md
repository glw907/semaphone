# Research for the first milestones

This file holds the evidence behind `2026-12-30-first-milestones.md`: the sources, the probes and what they printed,
the settled detail a task needs, the four proposed decision records, and the choices that were screened out. The spec
points here by section name. Everything was read or run on 2026-12-30, on the laptop. Nothing here ran on a phone.

"Source" below means the `lineage-24.0` branch of LineageOS on GitHub. A task session can read it with `gh api`. This
call ran in Claude Code and printed `138817`, the file's size:

```bash
gh api "repos/LineageOS/android_frameworks_base/contents/services/core/java/com/android/server/notification/ZenModeHelper.java" --jq '.size'
```

## Sources

Each line number was read against a copy of the file on 2026-12-30, except the rows marked "not re-read".

| Claim | Source | Read how |
| --- | --- | --- |
| A write to the text store passes only when the caller's `WRITE_SMS` app op allows it | `packages/providers/TelephonyProvider/src/com/android/providers/telephony/SmsProvider.java:204`, `setAppOps(AppOpsManager.OP_READ_SMS, AppOpsManager.OP_WRITE_SMS);` | Line read |
| A refused insert raises no error. It returns the table's address with `0` on the end | `frameworks/base/core/java/android/content/ContentProvider.java:451`, `return rejectInsert(uri, initialValues);`, and `rejectInsert` at 1938 to 1945 | Lines read |
| A text inserted with no thread id is filed in a thread by its number | `SmsProvider.java:1085-1087`, `Threads.getOrCreateThreadId(getContext(), address)` | Lines read |
| The shell's `WRITE_SMS` op defaults to ignore | The settled design's source read | Not re-read |
| Writes to the call list sit behind their own op, `OP_WRITE_CALL_LOG` | `packages/providers/ContactsProvider/src/com/android/providers/contacts/CallLogProvider.java:361` | Line read. Whether the shell holds that op is not re-read |
| A home app that isn't a system app loses its place as home when it crashes | `frameworks/base/services/core/java/com/android/server/am/AppErrors.java:1013-1019`, `proc.clearPackagePreferredForHomeActivities();` | Lines read |
| A system copy of an app signed with another key deletes the installed copy and its data. The same key with a higher version keeps the data | `frameworks/base/services/core/java/com/android/server/pm/InstallPackageHelper.java:4735-4756` and `4757-4773` | Lines read |
| Permissions are granted by default only when the system's build changes, so an app installed over the cable on a phone in use gets none that way | `frameworks/base/services/core/java/com/android/server/pm/PackageManagerService.java:4578-4603` | Lines read |
| An ordinary app may read a `Settings.Secure` key that Android doesn't define | `frameworks/base/core/java/android/provider/Settings.java:3897-3902`, "a key string that is not defined in any of the Settings.* classes will still be regarded as readable", and the server's matching check at `frameworks/base/packages/SettingsProvider/src/com/android/providers/settings/SettingsProvider.java:2573` | Lines read |
| A settings value holds at most 32,768 characters | `docs/phone-software-notes.md:207` | Not re-read in source |
| `cmd notification allow_listener` lets an app read notifications | `trial/phone.py:84` uses it. It has run only against a stand-in | Not re-read in source |
| `cmd role add-role-holder --user 0 android.app.role.HOME` makes an app the home app | `trial/phone.py:83`. It has run only against a stand-in | Not re-read in source |
| apkeep needs the account's email and a token that is made once from a browser sign-in. It can keep both in a file named with `-i`, off the command line. Split files are a best effort with `-o split_apk=true`. The default phone profile is `px_9a` | `USAGE-google-play.md` in `EFForg/apkeep` on GitHub: "If you prefer not to provide your credentials on the command line, you can specify them in a config file named `apkeep.ini`" | File read with `gh api`. apkeep isn't installed on the laptop, so nothing ran |
| A hook refuses a tool call by printing `hookSpecificOutput.permissionDecision` as `"deny"` with a reason | The workstation's guard, `claude-git-guard`, lines 54 and 645 to 648, registered under `PreToolUse` in the workstation's settings | Lines read |
| "If it's a rule that can't bend, turn it into a hook or a deny rule" | <https://code.claude.com/docs/en/best-practices>, as the `claude-infra` skill quotes it | Quoted from the skill |
| A task session carries `CLAUDE_TASK_SESSION=1` | `claude-task-launch:31`, in its `--settings` value | Line read |

## Probes

Each command ran in Claude Code on the laptop on 2026-12-30.

| Command | What it printed |
| --- | --- |
| `cd trial && ./gradlew :home:testDebugUnitTest --offline -q` | Nothing, exit 0, in 9.6 seconds |
| `cd trial && ./gradlew :home:lintDebug --offline -q` | Exit 0 in 17.5 seconds. It wrote the HTML and SARIF reports |
| `cd trial && android preview render :home --fqn=com.semaphone.home.HomeScreenKt.HomePreview --output=DIR` | Two PNG files under `DIR/com/semaphone/home/HomeScreenKt/`, in 7.3 seconds |
| `uv run pytest -q` in a made-up project with `pytest` in its `dev` group | `1 passed in 0.00s`, with CPython 3.14.11 |
| `uv run --project DIR pytest DIR/tests -q`, run from another folder | `1 passed in 0.00s` |
| `python3 -m unittest discover -s DIR` on one made-up test | `Ran 1 test in 0.000s` and `OK` |
| `uv --version`, `ruff --version`, `shellcheck --version`, `python3 --version` | `uv 0.14.0`, `ruff 0.17.8`, `0.12.0`, `Python 3.15.3` |
| `ls ~/Android/build-tools` | `36.0.0` and `37.0.0` |
| `keytool -genkeypair -help` | Lists `-keyalg`, `-keysize`, `-validity <days>`, `-keystore`, `-storetype`, `-dname`, `-alias` |
| `apksigner verify --help` | `--print-certs  Show information about the APK's signing certificates` |
| `apksigner sign --help` | Lists `--ks`, `--ks-key-alias`, and `--ks-pass`, which takes `stdin` |
| `check-backlog` | `ok`, exit 0 |
| `check-backlog --due` | Nothing, exit 0 |
| `gh repo view glw907/semaphone --json visibility,defaultBranchRef,hasIssuesEnabled` | Public, `main`, issues on |
| `gh workflow list --repo glw907/semaphone` | Nothing: the repo has no workflow |
| `test -e ~/Backups/semaphone/scan-terms.txt` | Exit 1: the terms file isn't written yet |
| `claude -p "/usage"` | `Current week (all models): 48% used`, day 5 of 7. `Current week (Fable): 13% used` |
| `task-report --since 2026-12-15 --repo dubplate` | 127 merged tasks. Planned minutes: middle value 85. Actual over planned: middle value 1.1, nine in ten under 2.3 |

`keytool` and `apksigner` aren't on the path. `keytool` is in `$JAVA_HOME/bin`, and `apksigner` in
`~/Android/build-tools/37.0.0/` needs `PATH="$JAVA_HOME/bin:$PATH"`, or it stops with `exec: java: not found`.
`JAVA_HOME` and `ANDROID_HOME` are set in the shell a session gets, so Gradle needs no `local.properties`.

The trial's screen file imports nothing that starts with `android.`: its 28 imports are Compose and the trial's own
look module. Every raw color is in the look module, and the app's four files hold none. So the two grep checks in the apps' gate leg pass on code shaped
like the trial's.

## Approved screens

The picture is `docs/mockups/slauncher-screens.png`. These are its measures. Text sizes are in sp, and everything else
is in dp on a screen 411 wide and 914 tall. Slauncher keeps this one text size whatever Android's text size is. (Since 2026-12-31,
`docs/design-rules.md`, "Larger text", adds one larger size.)

| Part | Measure |
| --- | --- |
| Background | One plain color, `#DFD9D1` in light and `#151310` in dark. It covers the phone's own wallpaper |
| Light colors | Main text `#1F1C19`, second text `#47423C`, ochre `#6A4F13` |
| Dark colors | Main text `#D0CDCA`, second text `#AEABA6`, ochre `#D3B178` |
| Light or dark | Slauncher follows the phone's setting. It has no switch and works out no times |
| Type | Shippori Mincho for the time and app names. Zen Kaku Gothic New for the rest, "More" included. Both files are in `trial/look/src/main/res/font/` |
| Left edge | Left 32 is where the visible edge of the first letter or digit falls, on every line in the serif and on "More" |
| Bars | Status bar hidden. Navigation bar see-through, with contrast enforcement off. Its buttons are dark in light and light in dark. Bottom padding comes from the real inset |
| Time | No AM or PM. Serif 144, left 32, top 72, letter spacing -0.02em. The colon is raised 0.125em, to sit level with the digits. It shrinks to fit the width |
| Date | Sans 25, line height 35, left 32, top 228. Two lines: `Wednesday afternoon`, then `December 30` |
| Part of the day | Morning until noon, afternoon until 5 PM, evening until 9 PM, night until midnight |
| Battery | Sans 20, right 32, top 16 |
| First screen's apps | Serif 48 in rows of 72, left 32. At most six. One line each, cut with an ellipsis |
| "More" on the first screen | Sans 28 on a line of 57, second text color, the same as More's title. It is centered in a row of 60, after a gap of 12. The row's bottom edge sits 56 above the bottom |
| Missed mark | An ochre dot 10 across, 14 after the name, on the app with a missed call or text. No count |
| More: title | "More", sans 28 on a line of 57, second text color, left 32, top 54. No line under it. It draws less attention than the names, by Geoff's ruling |
| More: list | From 155 to 860. Serif 38 in rows of 64, one column, A to Z. Eleven names fit |
| More: short list | It starts at 155, under the title |
| More: long list | It scrolls under the fixed title. Names fade over 56 at an end only when more names lie past it. The faded box starts at 135 |
| More: what it lists | Every app that isn't on the first screen and isn't hidden |
| More: leaving | Back, Home, and a swipe down all return to the first screen |
| Touch | A row can be tapped across its whole width. It gets a faint tint when pressed, with no ripple, and acts when the finger lifts |
| Movement | The first screen and More change places by "Swiping up to More", below. Lists stop at the end without stretching |
| Opening an app | On a plain color with no logo, by `ActivityOptions.setSplashScreenStyle`. An app may not follow it, and that fails no check |
| Not tappable | The time and the date |

The nine default names under More are Authenticator, Calculator, Calendar, Clock, Contacts, Maps, Notes, Photos, and
Recorder. "Settings" joins them at milestone 4. The other names in the picture are stand-ins.

The navigation buttons are Android's own, and their shapes in the picture are approximate. Gray ones belong to
milestone 4. Background pictures, a light and a dark one for each, wait for milestone 6.

### Swiping up to More

Geoff asked for this movement on 2026-12-31. The numbers are Claude's, from the drawing he was shown.

"More" is drawn once, above both screens, and never changes size, typeface, or color. One number says how far up it is:
0 on the first screen and 1 on More. Everything else follows from that number.

| Part | Rule |
| --- | --- |
| "More" | It travels straight up between its two places, about 745 |
| The rest of the first screen | It moves up with "More" and fades out, gone by 0.6 |
| The list | It comes up under "More" at its usual distance. It fades in from 0.05 and is solid at 0.45. It never shows below 860 |
| Dragging | A swipe up that starts anywhere on the first screen moves "More" with the finger, one for one |
| Letting go | A flick finishes in its direction. Otherwise the page changes once "More" has gone a quarter of the way, and falls back before that |
| A tap | A tap on "More", Back, or Home runs the same movement |
| Time | 300 ms for the whole way and less for a part of it, never under 120 ms. It starts fast and slows to a stop |
| Going back | With the list at its top, a swipe down brings "More" back down. A list that is partway down scrolls first, and the next swipe goes back |
| Animations off | A tap changes the screen at once. A drag still follows the finger and finishes at once |
| Screen reader | "More" is a button on the first screen and a heading on More |

`MoreRisingPreview` draws the number at one third. The unit tests cover the place of "More" at 0, a half, and 1, both
fades at their limits, where a slow release lands on each side of a quarter, and a flick each way.

Compose documents the parts: [anchored
dragging](https://developer.android.com/develop/ui/compose/touch-input/pointer-input/migrate-swipeable) between two
places, and [nested scrolling](https://developer.android.com/develop/ui/compose/touch-input/pointer-input/nested-scroll)
for a list inside a page that also drags. No page was found that joins the two, so the builder proves that part.

## Calls ring

The rule is stated as what a person hears, and no way of reaching it is settled here. A call from any number rings,
alarms sound, and other apps stay silent. Backlog item #1, "Quiet", holds the approved design for a do-not-disturb
setting, and it belongs to milestone `settings app`.

| The phone's state, as a made-up fixture | `check` |
| --- | --- |
| Do Not Disturb off, ring volume above 0 | Passes |
| Do Not Disturb on, calls let through from anyone | Passes |
| Do Not Disturb on, calls let through from starred contacts only | Fails |
| Ring volume 0 | Fails |

The `tool-skeleton` task picks how `check` reads this, from source, and writes its choice in the pull request's `## Decisions`. Its
fixtures follow the output format the source prints. Sitting 3 runs `check` on the phone and corrects a fixture that
differs.

## Restoring texts and calls

The December 29 copy is in the private store, and its row counts stay there, out of this repo. The copy has no table
of who each picture or group message (MMS) was with, and no list of threads. So the restore covers plain texts and
calls. The MMS files stay on the laptop.

The steps, from the sources above:

1. Refuse to start when the private store holds this phone's restore marker, or when the phone isn't in airplane mode.
   A text that arrived during the run would sit above the recorded `_id`, and step 8 would delete it.
2. Read the copy, never write inside it. A text's row parses by field name. Its body runs from `, body=` to
   `, service_center=`, so a body may hold commas and line breaks.
3. Record the highest `_id` in the phone's text store and in its call list, and count both.
4. Leave out a text whose number, date, and body are already on the phone, and a call whose number, date, and
   length are. That keeps a row from landing twice.
5. Set the shell's `WRITE_SMS` op to allow.
6. Insert each remaining text with these columns only: `address`, `date`, `date_sent`, `body`, `type`, `read`, `seen`.
   The phone files it in a thread by its number.
7. Insert each remaining call with these columns only: `number`, `presentation`, `date`, `duration`, `type`, `new`,
   `is_read`.
8. Count again. Each count must equal the first count plus the rows inserted. On a mismatch, delete every row above
   the recorded `_id`, and stop with the two numbers.
9. Put the op back to its default, whether or not the run passed.
10. Write the marker.

In both, a field that reads `NULL` in the copy is left out, because `content query` prints an empty field that way and
an insert would store the word. Every value is quoted with `shlex.quote`: `adb shell` hands the phone's shell one
line, and many of the saved texts hold a quote mark, a `$`, or a backtick. `sub_id` and the other SIM columns are left
out, because the saved ones belong to the old setup.

`--dry-run` stops after step 4, changes nothing, and prints the counts. `--probe` runs the steps with three made-up texts and one
made-up call, reads them back, compares them byte for byte, deletes them, and prints the time for each row. One of its
texts holds two lines and an emoji, and another holds quote marks, a `$(...)`, and a backtick.

Two more queries join `references/backup.md` and the laptop copy: `content://mms/ID/addr` for each message, and
`content://mms-sms/conversations?simple=true`. Neither has run. Sitting 3 proves the second.

## Updating apps

The order is fixed: apps from GitHub first, then apps that only Google's store has.

For every app, the tool compares the new file's certificate with the one pinned in the setup file, or with the
installed copy's when no pin is there. An app the setup file names and the phone lacks is installed the same way, and
only when its certificate is pinned. It never uninstalls, never installs an older version over a newer one, and
stops at the first failure. It writes each installed version to the phone's record in the private store.

Google's store goes through apkeep, with a Google account that exists only for this. Geoff creates the account. The
token arrives by `secret-receive` in a sitting and lives in apkeep's settings file in the private store, named to apkeep
with `-i`. A store app is updated only when the command names it, one app a run. The first one tried is not a bank's
app. A bank or payment app is updated with its owner there, since a bad update has no way back that keeps its data.
A split app goes on with `install-multiple`.

Authenticator is Aegis: package `com.beemdevelopment.aegis`, GitHub `beemdevelopment/Aegis`, version 3.4.3, file
`aegis-v3.4.3.apk`, with no internet permission. Its release certificate's SHA-256 is
`C6:DB:80:A8:E1:4E:52:30:C1:DE:84:15:EF:82:0D:13:DC:90:1D:8F:E3:3C:F3:AC:B5:7B:68:62:D8:58:A8:23`. These come from a
source read, not a run. It is a default app unless the phone's table names a password manager.

## The guard's rules

One `PreToolUse` hook reads each Bash command. "Refused" means it prints a `deny` decision with the reason.

| Command | In a task session (`CLAUDE_TASK_SESSION=1`) | In any other session |
| --- | --- | --- |
| `adb devices`, `adb version`, `adb start-server`, `adb kill-server` | Refused | Allowed. None of them reaches a phone |
| Any other `adb` command without `-s SERIAL` | Refused | Refused |
| `adb -s SERIAL ...` | Refused | Allowed, unless a row below refuses it |
| `fastboot`, any form | Refused | Refused |
| An `adb` command that can wipe: `reboot bootloader`, `reboot recovery`, `reboot fastboot`, `reboot sideload`, or one holding `wipe`, `factory`, `MASTER_CLEAR`, `flashing`, or `format` | Refused | Refused |
| A command with no `adb` or `fastboot` word | Allowed | Allowed |

The hook looks at the first word of each command in the line, so `grep fastboot notes.md` passes. It reads a command
inside `bash -c`, after `sudo`, and after `&&`, `;`, or `|` the same way. The hook is
`.claude/hooks/phone-guard.py`, registered for the Bash tool under `PreToolUse` in `.claude/settings.json`. Its tests
sit beside it and use only Python's standard library.

## The setup file's keys

`~/Backups/semaphone/phones.toml` exists today with a `[default]` table, a `[phone.ID]` table, and an `[app.NAME]`
table for each app. The tool reads these keys and leaves every other key alone.

| Key | Where | Exists today |
| --- | --- | --- |
| `first_screen`, a list of app names, six at most | `[default]`, and `[phone.ID]` to override | Yes |
| `apps`, a list of app names | `[default]` and `[phone.ID]` | Yes |
| `names`, shown names by app | `[phone.ID]` | Yes |
| `password_manager` | `[phone.ID]` | Yes |
| `package`, `source`, and `version_code` or `version` | `[app.NAME]` | Yes |
| `serial` | `[phone.ID]` | No. Sitting 2 adds it |
| `release_cert_sha256` | `[default]` | No. Sitting 2 adds it |
| `cert_sha256`, an app's pinned certificate | `[app.NAME]` | No. Sitting 6 adds Aegis's |

## Searches behind the file list

Each search ran from the repo's root on 2026-12-30.

| Search | Hits | What changes | Dismissed |
| --- | --- | --- | --- |
| `grep -rn 'set_dnd\|zen_mode\|Do Not Disturb' .claude/skills/provisioning-a-phone` | 6 | `SKILL.md:127` is removed. `SKILL.md:131` and `:134` state the behavior and drop the `zen_mode` read. `hand-steps.md:53` states the behavior and points at #1 | `settings.tsv:30` still holds: no Do Not Disturb tile. `person-template.toml:25` waits for #1 |
| `grep -rn 'mLauncher\|mlauncher' .claude/skills/provisioning-a-phone` | 8 | `apps.md:32` says how Slauncher is installed and that mLauncher stays as the way back | `hand-steps.md:61`, `:71`, `gather.md:55`, `apps.md:18`, `:87`, `:89`, `:119` describe mLauncher itself, which stays installed |
| `grep -rn 'berry_black' .claude/skills/provisioning-a-phone` | 1 | `settings.tsv:32` is removed | |
| `grep -rn 'spare' .claude/skills/provisioning-a-phone` | 9 | `SKILL.md:32` and `:187` gain the first phone's exception | `SKILL.md:156`, `hand-steps.md:4`, `:47`, `backup.md:12`, `apps.md:52` are about the spare itself. `apps.md:108` and `settings.tsv:31` match inside other words |
| `grep -rn 'USB debugging' .claude/skills/provisioning-a-phone` | 6 | `SKILL.md:183` says it stays on while the phone is the test phone | `flashing.md:16`, `:39`, `hand-steps.md:39`, `:40`, `:45` say how to turn it on |
| `grep -rn "person-template\|people directory\|person's file" .claude/skills/provisioning-a-phone` | 11 | `SKILL.md:37`, `person-template.toml:1`, and `gather.md:6` name the private store and the `[phone.ID]` table | `SKILL.md:18`, `:138`, `:192`, `apps.md:7`, `:63`, `gather.md:55`, `:56`, `:61` read correctly once the person's file is that table |
| `grep -rn 'content://' .claude/skills/provisioning-a-phone` | 6 | `backup.md:16-18` gains the two queries | The others are steps that stay |
| `grep -n 'No product code\|granted at install\|Ask Geoff before each wipe' CLAUDE.md` | 3 | Lines 8 and 14 to 15 are rewritten. Line 9 gains the task-session rule | |
| `ls docs/decisions docs/specs scripts tool apps .claude/hooks .claude/settings.json .github` | 0 before this spec | All are new, except `.github`, which stays absent | |

`docs/STATUS.md:39-40` also name mLauncher, pure black, and the Pixel 8a. No task edits that file: the session Geoff
talks to keeps it.

## The gate and the scan

`scripts/gate.sh` runs every file in `scripts/gate.d/` in name order, stops at the first one that fails, and prints
one `ok NAME` line for each that passes. Each task adds its own file, so no two tasks edit one.

| File | Task | What it runs |
| --- | --- | --- |
| `10-backlog.sh` | `ground` | `check-backlog` |
| `20-records.sh` | `gate` | `scripts/check-records.sh` |
| `30-scan.sh` | `gate` | `python3 scripts/scan.py` |
| `40-scripts.sh` | `gate` | `shellcheck` on each shell script, `ruff check scripts`, and `python3 -m unittest discover -s scripts/tests` |
| `50-guard.sh` | `guard` | `ruff check .claude/hooks` and `python3 -m unittest discover -s .claude/hooks` |
| `60-tool.sh` | `tool-skeleton` | `ruff check tool` and `uv run --project tool pytest tool/tests -q` |
| `70-apps.sh` | `apps-skeleton` | In `apps/`: the unit tests, Android Lint, and `assembleDebug`. Then two grep checks, which fail on `Color(0x`, `Scaffold(`, or `MaterialTheme` under `apps/slauncher/src/main`, and on an `import android.` line in a file named `*Screen.kt` |

`scripts/check-records.sh` follows dubplate's script of the same name. For each file in `docs/decisions/` it checks
the four headings in order, a status of `Proposed`, `Accepted`, or `Superseded by` a number, 200 words or fewer by
`wc -w`, and the three phrases "The plainest option", "Holding it costs", and "Undoing it".

`scripts/scan.py` uses only Python's standard library.

| Part | Rule |
| --- | --- |
| Terms | `~/Backups/semaphone/scan-terms.txt`, or the file named by `--terms`. One term a line. A line that starts with `#` is a comment |
| Match | Any case, anywhere in a line |
| What it reads | Every file Git tracks, and every commit message that `git log` shows from the current commit back |
| `--text FILE` | It reads that file and nothing else, or standard input for `-`. This is for a pull request's body and an issue comment before it is posted |
| A hit | `FILE:LINE: term N`, where N is the term's line number in the terms file. A commit message's hit names the commit. The term itself is never printed |
| Exit | 0 with no hit, 1 with a hit, 2 when the terms file is missing or empty |

The terms never enter the repo, not even hashed, since a short name or a serial is quickly guessed from its hash.
The scan's tests use a made-up terms file.

## The laptop tool

`tool/` is a uv project named `semaphone` that needs Python 3.13 or later. It has no library at run time. `pytest` is
in its `dev` group. The command is `uv run --project tool semaphone`.

| File in `tool/src/semaphone/` | Task | What it holds |
| --- | --- | --- |
| `cli.py` | `tool-skeleton` | The command line. It asks each module below to add its own commands, so a later task edits only its module |
| `config.py` | `tool-skeleton` | The setup file's loader. `--config PATH`, or `~/Backups/semaphone/phones.toml` |
| `adb.py` | `tool-skeleton` | The only place that runs `adb`. Every call is `adb -s SERIAL`, with the serial from the setup file |
| `check.py` | `tool-skeleton`, then `install` | `check PHONE` |
| `copy.py` | `copy` | `copy PHONE` |
| `restore.py` | `restore-texts` | `restore-texts PHONE` |
| `install.py` | `install` | `install PHONE` and `back PHONE` |
| `update.py` | `update` | `update PHONE` |

`adb.py` refuses to run when `CLAUDE_TASK_SESSION=1`, unless `SEMAPHONE_ADB` names another program. The tests set
that to a stand-in, `tool/tests/fake_adb.py`. The stand-in answers each command from a replies file in the test's own
fixture folder and writes each call it gets to a log. A later task adds fixtures and never edits the stand-in.

Until its task merges, a command prints `not built yet` and exits 2. `tool/tests/fixtures/setup.toml` is a made-up
setup file with one phone, `[phone.example]`, whose serial is `EXAMPLE0001`. It can't be named `phones.toml`, which
`.gitignore` leaves out of Git. Made-up phone numbers use 555. `tool/.gitignore` names `.venv/` and
`.pytest_cache/`.

Two more programs have stand-ins of the same kind: `SEMAPHONE_APKSIGNER` for `apksigner`, and `SEMAPHONE_APKEEP` for
apkeep. `update` asks GitHub for an app's newest release through one function, which its tests replace, so no test
reaches the network.

`check` prints one line for each check, `ok` or `FAIL` with the reason, and exits 1 when any fails. The skeleton
builds the first check, that calls ring. `install` adds the rest: Slauncher is the home app, the listener is allowed,
the layout on the phone equals the one built from the setup file, each permission Slauncher asks for is granted, and
each installed version equals the phone's record, and `cmd uimode night` reads `auto`.

`install` runs these in order and stops at the first that fails:

1. Refuse a setup file whose first screen has more than six apps, or whose layout is longer than 32,768 characters.
2. Read the file's certificate with `apksigner verify --print-certs` and compare its SHA-256 with
   `release_cert_sha256`. Refuse a file whose package ends in `.debug`.
3. `adb install -r`, which keeps the app's data.
4. Grant each permission Slauncher asks for.
5. Write the layout with `settings put secure semaphone_layout`.
6. Allow the listener, then make Slauncher the home app.
7. Set light and dark to follow the sun with `cmd uimode night auto`. LineageOS works out sunrise and sunset on the
   phone, from the phone's own location. With no location yet, the phone keeps the mode it has.
8. Write the installed version to the phone's record, `records/PHONE.toml` in the private store.

`back` makes mLauncher the home app again with the command in `references/hand-steps.md`, sets the dark screen
mLauncher was set up with (`cmd uimode night yes`), and leaves Slauncher installed.

## The apps project

`apps/` is one Gradle project. Its wrapper, its version list, and the three font files are copied from `trial/`. No
Kotlin is copied: the trial isn't model code. `docs/code-rules.md` names the code to learn from instead.

| Module | What it holds |
| --- | --- |
| `design` | The colors, sizes, type, and the `Page` every screen sits in. The only place a raw color appears |
| `phone` | Every call to Android or LineageOS: the installed apps, the layout key, the battery, the clock, and the missed-call and text marks |
| `slauncher` | The app. Its ID is `io.github.glw907.semaphone.slauncher`, and its debug build adds `.debug`. A screen draws what it is given and reports taps |

Each screen has previews that review renders with Google's `android preview render`, 411 wide and 914 tall. No gate
step needs that command. The previews are `FirstScreenPreview` and `FirstScreenNightPreview` in `FirstScreen.kt`, and
`MorePreview`, `MoreLongPreview`, and `MoreRisingPreview` in `MoreScreen.kt`, all in the package
`io.github.glw907.semaphone.slauncher`. They use the names, times, and light or dark of the picture's five frames. A
dark preview asks `design` for its dark colors, because a `*Screen.kt` file can't import `android.`. Measuring a
letter's visible edge belongs in `design` too.

The first screen's logic is tested without a phone: the time with no AM or PM, the date's two lines, the part of the
day at each boundary, and a layout of seven apps refused. More's logic is tested the same way: the list is A to Z,
it leaves out the first screen's apps and the hidden ones, and the fade at an end shows only when names lie past it.

### The style check

Proved on 2026-12-31 on a copy of the skeleton's branch. The check took under three seconds, its formatter fixed all but
two findings, and the formatted code still built and passed its tests and Lint. `apps/build.gradle.kts` gains:

```kotlin
val ktlint: Configuration by configurations.creating

dependencies {
    ktlint("io.github.ktlint.core:ktlint-cli:2.0.0:all") { isTransitive = false }
    ktlint("io.nlopez.compose.rules:ktlint:0.7.0") { isTransitive = false }
}

tasks.register<JavaExec>("ktlint") {
    group = "verification"
    description = "Checks the Kotlin style of the apps and their libraries."
    classpath = ktlint
    mainClass = "io.github.ktlint.core.Main"
    args("**/src/**/*.kt", "**.kts", "!**/build/**")
}
```

The `:all` file carries everything it needs. Without it, Gradle can't choose between versions of its parts. The two
versions belong in the version list. `apps/.editorconfig` holds:

```ini
root = true

[*.{kt,kts}]
ktlint_code_style = android_studio
max_line_length = 100
indent_size = 4
ktlint_function_naming_ignore_when_annotated_with = Composable
compose_allowed_composition_locals = LocalColors
```

`./gradlew ktlint --args='-F "**/src/**/*.kt" "*.kts" "**/*.kts"'` formats. The two findings left are `Page` and
`FirstScreen`, which each need a `modifier` parameter.

## The laptop copy

`copy PHONE` writes a new folder named by date and time under `copies/PHONE/` in the private store. It never changes
or deletes an earlier copy.

| What | How | Proved |
| --- | --- | --- |
| Texts, picture messages and their parts, calls, contacts | The queries in `references/backup.md`, steps 4 and 5 | Ran on 2026-12-29, on stock Android |
| Who each picture message was with | `content://mms/ID/addr` for each message | Not run |
| The thread list | `content://mms-sms/conversations?simple=true` | Not run. Sitting 3 proves it |
| Calendar events | A query the task finds in source and adds to `backup.md`, marked as not run | Not run |
| Photos and recordings | `adb pull -a` on the folders of `backup.md`, step 2 | Ran on 2026-12-29 |
| The app list | `pm list packages` with each version | Not run by the tool |
| Aegis's encrypted backup file | Pulled when it is there | Not run |

Each copy ends with `manifest.toml`: every source, its row or file count, and the tool's version. The command prints
the counts and never a row. A source that fails is named in the manifest and makes the command exit 1, after the
other sources finish.

## What the first task writes

`BACKLOG.md` keeps its milestone list and gains a `Done when:` line under each of the eight, with the words of the
spec's milestone table. Four items are filed by `standards:log-issue`:

| Item | Placement |
| --- | --- |
| Add picture tests to the gate, once pictures at API 37 are proved | Milestone `settings app` |
| Add ktlint with compose-rules to the gate | Milestone `settings app` |
| Retire `trial/` once the add-on installs the real apps | Milestone `settings app` |
| Decide whether picture and group messages are restored | Unplaced |

`CLAUDE.md` stays at 25 lines or fewer. Three lines change.

| Line today | What it says after |
| --- | --- |
| 8, "No product code until Geoff approves the spec." | Product code is built from an approved spec in `docs/specs/`, and `BACKLOG.md` holds the milestones |
| 9, the wipe line | The same, and: a task session never reaches a phone. Phone steps happen in a sitting, by `semaphone-build` |
| 14 to 15, "Our apps are system apps, and their permissions are granted at install." | Permissions are granted at install only when the add-on installs an app fresh. Over the cable, the laptop tool grants each one |

It also gains one line that points at `docs/decisions/` and the `semaphone-build` skill.

`README.md` gains `## Report a problem`: open a plain GitHub issue, say what happened and what was expected, and
leave out names, phone numbers, and the words of any message.

`.claude/skills/semaphone-build/SKILL.md` has these sections: the gate; task sessions and phones; sittings; signing a
release; and commits. "Signing a release" owns the `keytool` and `apksigner` commands, with the `PATH` note from
"Probes". "Commits" says that a fix never repeats a personal detail from an issue, in its code, its commit, or its
pull request, and that a pull request's body and an issue comment pass `scripts/scan.py --text` before they are
posted. `install` adds "Install and the way back", and `update` adds "Updates".

The provisioning skill's changes are the rows of "Searches behind the file list". The first phone's exception reads:
the spare-first rule doesn't apply to the first phone, which is the test phone by Geoff's ruling of 2026-12-30, and
USB debugging stays on there while it is the test phone.

## Proposed records

Approval accepts these. The first task writes each to `docs/decisions/` with the status `Accepted`.

### 0001. Package names and the signing key

```markdown
# 1. Package names and the signing key

## Status

Proposed

## Context

Android ties an app's data to its package name and its signing certificate. Milestone 4 moves Slauncher into the
add-on, and a system copy signed with another key deletes the installed copy and its data
(`InstallPackageHelper.java:4735-4756`). The options were a prefix under a domain, the trial's `com.semaphone`, and
`io.github.glw907.semaphone`. The plainest option is a domain the project owns, but it owns none.

## Decision

Every app's package starts with `io.github.glw907.semaphone`. Slauncher is `.slauncher`. One release key, RSA 4096 and
valid 30 years or more, signs every build that reaches a phone. It is kept in Geoff's Proton Pass, with a copy in the
private store, and never in this repo or a build service. Only a sitting signs. A task session builds the `.debug`
variant, which is a different package. The laptop tool refuses a file whose certificate isn't the SHA-256 pinned in
the setup file.

## Consequences

Holding it costs a signing step in a sitting for each release. Undoing it means a new name or key, which every phone
treats as a new app: its data and its place as home are lost.
```

### 0002. How a layout reaches Slauncher

```markdown
# 2. How a layout reaches Slauncher

## Status

Proposed

## Context

Slauncher has to learn which apps sit on the first screen, what each is called, and which are hidden. The laptop sends
this over the cable now, and the settings app will send it later. The options were a file in the app's storage, a
receiver inside Slauncher, and one `Settings.Secure` key. The plainest option is a file the app reads, but adb can't
write a release app's own storage, and shared storage needs a permission.

## Decision

The layout is the text of the `Settings.Secure` key `semaphone_layout`, one instruction a line: `home PACKAGE NAME`,
`name PACKAGE NAME`, or `hide PACKAGE`. It holds one to six `home` lines. The tool writes it with `settings put
secure`. Slauncher reads it and watches it, and a text that doesn't parse changes nothing. An ordinary app may read a
key Android doesn't define (`Settings.java:3897-3902`).

## Consequences

Holding it costs a limit of 32,768 characters, and any app on the phone can read the names. Undoing it means changing
Slauncher's reader and the tool's writer together. No data is lost, since the setup file holds the truth.
```

### 0003. The setup file's shape

```markdown
# 3. The setup file's shape

## Status

Proposed

## Context

Each phone's serial, apps, shown names, and first screen have to live where this public repo never sees them. The
options were one file for each phone, as `person-template.toml` has it, a database, and one file for all phones.
The plainest option is one file for each person, but then every shared default is copied into each.

## Decision

One TOML file, `phones.toml` in the private store `~/Backups/semaphone/`, holds a `[default]` table, a `[phone.ID]`
table for each phone, and an `[app.NAME]` table for each app. A phone's table overrides `[default]` key by key. The
tool takes a phone's serial and the release certificate's SHA-256 only from this file. It reads the keys it knows
and leaves the rest alone. This repo holds only a stand-in with made-up values, and `.gitignore` names `phones.toml`.

## Consequences

Holding it costs one file that names every phone, so a leak touches all of them. Undoing it means a script that
splits the file and a change to the tool's loader. Milestone `cloudflare` moves each phone's part off the laptop and
will supersede this record.
```

### 0004. No stock Settings

```markdown
# 4. No stock Settings

## Status

Proposed

## Context

Android's own Settings app is the usual place for a permission, a default app, or a sound. Geoff ruled that nobody
using a Semaphone is sent there, even after a refused permission. The options were a link to the stock page when our
own screen is missing, a note to ask for help, and doing the step from the laptop.
The plainest option is the link, and the ruling forbids it.

## Decision

No screen, message, or document of ours sends a person to stock Settings. Until our settings app exists at milestone
`settings app`, the laptop tool makes each change over the cable: the home app, the notification listener, and each
permission. An app installed over the cable gets no permission by default (`PackageManagerService.java:4578-4603`),
so the tool grants what the app needs and `check` confirms it. "Settings" isn't listed under More until then.

## Consequences

Holding it costs a trip to the laptop for any change before milestone `settings app`. Undoing it means adding links
back, which is a small change to the code and a reversal of Geoff's ruling.
```

## Choices screened out

Each choice got the seven tests of `planning-a-system.md`, "The screen". The settled design keeps the records to the
four above, the choices that are hard to reverse.

- Python for the laptop tool: already a line in `CLAUDE.md`, with Go named as its later form.
- A uv project with no library at run time: one `pyproject.toml` undoes it.
- One gate script that runs each file in `scripts/gate.d/`: one commit undoes it.
- The scan's terms kept outside the repo and never hashed: the scan leg itself holds this.
- The guard's rule list: it lives in the hook and its tests, and changes only at a merge Geoff reads.
- apkeep for Google's store: an outside tool, held behind one module and a stand-in, so one file replaces it.
- Aegis as Authenticator: a default named in the setup file, changed by one line.
- A stub for every command in the tool's skeleton: one commit undoes it.
- Two shared libraries, `design` and `phone`: already Geoff's ruling in `phone-software-notes.md`, and the apps' gate
  leg holds it with two grep checks.
- Picture tests with Roborazzi: not taken. Pictures at API 37 are unproved, so it becomes a backlog item.
- ktlint with compose-rules: first left for the backlog, then taken by `first-screen` on 2026-12-31 (call 27).
- A custom Android Lint check for raw colors: a grep in the gate leg does the job today.
- The emulator: it lives only on the HP, so no gate step may need it.
- How texts are restored: it runs once, in a sitting, and no later code builds on it.
- Where the laptop copy's folders sit in the private store: each copy's manifest names what it holds.
- The Gradle, Kotlin, and Compose versions: taken from the trial, and bumped through `standards:dependency-upgrade`.

## Minutes

Semaphone has no measured task yet, so the minutes come from dubplate's: 127 merged tasks since 2026-12-15, planned at
a middle value of 85 minutes, with the actual time 1.1 times the plan at the middle and under 2.3 times for nine in
ten. Dubplate's spec of 2026-12-29 gave 9 to 18 points of the weekly limit for eight tasks of this size. Scaled to
eleven tasks, that is 12 to 25 points.

The gate's waits are short. The trial's unit tests took 9.6 seconds and its lint 17.5, both from Gradle's cache.

## Not verified

- Anything on a phone. Every phone step waits for a sitting.
- Whether a task session's gate can read the terms file in the private store. On 2026-12-30 the permission check
  refused a `grep` inside that folder.
- That the public history holds none of the terms. The terms file doesn't exist yet.
- The shell's default for `WRITE_SMS`, and whether the shell may write the call list.
- That `settings get global airplane_mode_on` reads airplane mode, which the restore's first step needs.
- `cmd notification allow_listener` and the home role command, in source.
- The 32,768-character limit, in source.
- The `conversations?simple=true` query, and a query for calendar events, which `backup.md` doesn't list.
- That apkeep can be installed on the laptop by one of the software tiers.
- `cmd uimode night auto`, and whether the phone finds its place for sunrise and sunset. Both are read in source, and
  sitting 3 tries them.
