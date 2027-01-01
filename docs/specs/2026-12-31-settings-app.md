# Spec: the settings app, part one

Initiative: none. No Semaphone record exists in `~/Projects/initiatives`.
Status: done 2026-12-31, approved 2026-12-31 (Geoff: "Yes, I approve the plan for part one.")
Merge rule: deviation

## Intent

Geoff, on the settings app: "The lightphone III is probably a good strating point for creating the complete list of
items we'll need to control, and possible screen organization." On its look: "Words only." On method: "As always, good
scientificly grounded UI/UX is the default." On the calls nobody has run: "We can assume that will work, and build
the test app when we get to that section of the work." On development: "there should be some way to submit a GitHub
issue from the phone." And on this round of code: "This initial round of code sets the standard going forward, so it
needs to be excellent."

The pages he approved are drawn in `docs/mockups/settings-pages-1.png` and `settings-pages-2.png` ("This looks much
better.", then "Perfect."). On when morning starts: "7:00 can be the default, but a use should be able to change that."

This spec is part one of milestone `settings app`. A phone proves the add-on before anything is built on it. Part one
builds:

- the add-on, carrying only the test app, its permission allowlist, and our typefaces, with its update script and
  its removal;
- the test app (#7), which makes the calls a settings page would need and reports which ones the phone refuses,
  and changes or deletes nothing of the owner's;
- the laptop commands a sitting uses to install, remove, and check the add-on, and to check Quiet;
- Quiet (#1) with its morning hour, "Report a problem", and picture tests (#2), none of which needs the add-on.

The evidence is in `docs/specs/2026-12-31-settings-app-research.md` (`research`). Where it and this text differ, this
text wins.

Non-goals: the settings app itself, with its main list, its door, and every page but Quiet's two; the city chooser (#6);
retiring `trial/` (#4); gray navigation buttons; and Slauncher in the add-on. All of those are part two. Also out:
turning LineageOS's screens off, which is milestone `other settings`; pictures and sounds; Cloudflare; the web page.

The work fails if:

- the first phone can't make a call, send a text, or sound an alarm after a sitting;
- the test app changes or deletes anything of the owner's;
- anything rests on the add-on before its removal was tried on the phone;
- Quiet is still on a minute after its end, except after a force stop, where it ends when the first screen next
  shows;
- a name, serial, or token reaches this public repo.

## Why two parts

Nothing in `trial/` has run on a phone. The add-on is the least proven piece of this milestone, and laptop tests on
a made-up partition tree can share the scripts' misreadings. So the first add-on carries as little as proves the
mechanism: the test app, its allowlist, and the typefaces. Slauncher stays out: it asks for no privileged
permission, so nothing in the source makes it a system copy yet (`research`, "The cut").

Backlog item #7 says a refused call "changes the page that needs it before that page is built." The test app's
answers come from sitting 7, and a chain can't run a sitting. So part two is a second spec, written after sitting 7.
It takes the settings app, its door, its main list, and every page together. It chooses the app's permissions and
the door's filters from the test app's lines. The add-on then goes in again at part two's sitting, with the settings
app and Slauncher in it. A privileged permission is granted only when the add-on installs an app fresh, so that
choice is made once, with evidence.

Until then the gear opens LineageOS's Settings as it does today, "Settings" isn't listed under More, and nothing of
ours opens a LineageOS screen. Record 0004 stays in force, unchanged. `research`, "For part two", keeps the door's
table, the two records drafted for it, and the checks part two owes. The milestone closes with part two.

## Task sessions and sittings

A task session has no phone, no secret, and nobody to ask, as in the first spec. A sitting is Geoff at the laptop with
the first phone on the cable. Its session follows the `semaphone-build` skill and asks before each step that changes
the phone. No sitting wipes anything. Sittings 1 to 6 belong to the first spec.

| Sitting | What happens | Merged first | It worked when | The way back | Geoff's part |
| --- | --- | --- | --- | --- | --- |
| 7 | First the release key is proved recoverable: its backup is read from Proton Pass into a scratch file, `keytool -list -v` opens it with the saved password, its certificate's SHA-256 must equal `release_cert_sha256`, and the scratch file is deleted. The first spec's sitting 2 proved only the backup's bytes. Then `copy` makes a fresh laptop copy. `addon ready` reads the phone and saves its font file's hash. The test app's release build is signed, and `addon build` makes the two zips. Geoff starts recovery, and `addon send` installs the add-on. After the restart, `check --addon`. At once, recovery again and the removal zip, then `check` and `addon ready`. Then the add-on goes in again, with `addon grant` and `probe`. Then the by-hand calls, one yes each. Last, `addon revoke` takes back the test app's `WRITE_SMS` and its do-not-disturb access, once the phone lists no rule of the test app's | `phone-commands`, `probe-writes`, and sittings 1 to 6 | The key's fingerprint matches. `check --addon` passes both times the add-on is in, and the typefaces are ours across the phone. With it out, `check` passes as it did before, and the font file's hash equals the one saved first. `probe` ends with `done N` and no `restore failed` line, and its lines are in the private store. Each by-hand reading is the same after as before. After `addon revoke`, `check` passes | In order: the removal zip; LineageOS's own build installed from recovery, which rewrites the product partition and keeps the owner's data. After that build, recovery is restarted before any add-on. A wipe is last, and only with Geoff's yes: it leaves only what call 2 lists. A made-up item left behind is removed by its command in `research`, "The four treatments". A rule of the test app's is never on, so one left behind silences nothing | Start recovery three times, and accept its warning about the signature each time. Say yes to each step |
| 8 | The first LineageOS update after sitting 7 is installed from the phone's Updater as usual. Then `check --addon` | Sitting 7 passed | `check --addon` passes: the test app's system copy, the allowlist, each file's hash, and the edited font file | The add-on is installed again from recovery, and the script's fault is fixed as a direct change | Install the update, then plug the phone in |
| 9 | `install` puts the newest Slauncher on and allows its do-not-disturb access. The provisioning step adds Quiet's switch to the pull-down panel. Before Quiet is tried, `check` must print no note that nobody is starred. With the owner: Quiet for an hour, once with a restart that leaves the phone locked until its end has passed, and once with Slauncher force stopped over the cable while another app is in front. On Quiet's page, "Morning starts" is set to another hour while Quiet is on until morning, then set back. "Until morning" is read from the log the next day. `report` installs the report app, and its token arrives by `secret-receive`. One report is sent | Every task. It doesn't need the add-on | Each Quiet ended within a minute of its time, and the one across the restart ended while the phone was still locked. After the force stop it ended when the first screen was next shown. Quiet's end followed the changed hour both ways. `check` passed while Quiet was on. A long press on the switch opened Quiet's page. The report is an issue on GitHub. The gate on `main` shows the picture leg | Tap "Off". `check` must print no note that Quiet is on (`note quiet-on`), and only then `cmd notification disallow_dnd` on Slauncher. Dropping the access first would leave the rule on (`NMS:1199-1221`) with Slauncher unable to end it (`NMS:6895`). If Slauncher won't open: `adb uninstall` it, which removes its rules and its access (`ConditionProviders.java:227-243`), then `check`, then `install`. Its layout is a `Settings.Secure` key and stays. No other cable command ends an app's rule (`research`, "Ending Quiet over the cable"). The provisioning step sets the switches back. The report app is uninstalled and its token revoked | Make the token. Close the test issue |

Sitting 7 closes #7. Sitting 9 closes #1 and #2. Sitting 7 can run as soon as its two tasks merge, while the chain
builds the rest.

At sitting 7 the removal zip is tried before the test app runs and before anything else rests on the add-on. No
add-on goes in within a day of a LineageOS update.

These are never tried on the first phone, by the test app or by hand: erasing the phone (`MASTER_CLEAR`), resetting
connections, and clearing history, texts, or text pictures. Only the ten calls below may be tried by hand. Each
writes back the value it just read, except dark screen and the hotspot, which make a real change and then undo it.

| By-hand call | Put back over the cable, if the reading differs afterward |
| --- | --- |
| The Wi-Fi switch | `svc wifi enable` or `disable` |
| The Bluetooth switch | `svc bluetooth enable` or `disable` |
| The mobile data switch | `svc data enable` or `disable` |
| Battery saver isn't on the list | Its call answers false while the phone is powered, as it is on the cable (`PowerManagerService.java:4624`). Part two decides how to try it |
| The volumes for calls, alarms, and music, three calls | `media volume --stream N --set INDEX`, with the index printed before |
| The ringtone. The sound's type is read first. A type that is null, or one the call doesn't accept, is reported as `failed` with no write, because the call would return silently (`RingtoneManager.java:1088-1103`) | `settings put system ringtone ADDRESS`, with the address printed before |
| The time zone, with "Automatic" | `cmd time_zone_detector set_auto_detection_enabled true` |
| Dark screen | `cmd uimode night yes`, `no`, or `auto` |
| The hotspot, on and then off | `cmd wifi stop-softap` |

If the update script stops after a LineageOS update, nothing on the phone says so
(`backuptool_postinstall.sh:6-11`). Part two must design how the phone says so, since the settings app will be in
the add-on by then.

## Approaches

1. The pick: prove the add-on with a payload nobody would miss, build beside it what needs no add-on, and write the
   settings app's spec from what the phone said.
2. The plainest: keep LineageOS's Settings and build nothing. Declined. It holds 302 entry points where the owner needs
   about 40 lines, and Geoff ruled the look and the words.
3. One spec with the door and the main list, which this spec's first draft was. Declined: twelve tasks would merge
   before a phone tried the add-on, and the door's filters and permissions would be fixed before the test app ran.
4. Android's own timed do-not-disturb for Quiet, so nothing depends on Slauncher running. Declined: the call that
   takes an end time is closed to apps and to the shell (`research`, "Why not Android's own timed do-not-disturb").
5. Our own LineageOS build. Declined: every monthly update would be ours to build.

Nothing here runs as a service.

## When it goes wrong

| What goes wrong | What happens | Limit |
| --- | --- | --- |
| The add-on meets a LineageOS it doesn't know, a full partition, or a font file it can't read | The script stops before it writes anything, and says why on recovery's screen | Version 24. Free space of twice the payload |
| A file fails to copy | The script takes back what it copied. The font file is edited last, so it never names a font that isn't there | |
| The phone doesn't start after the add-on | The ways back of sitting 7, in order | One try each, then Geoff decides |
| The update script stops, or an update drops the add-on | Nothing says so. The typefaces go back and the test app is gone. Everything the owner uses still works | Found at sitting 8, by `check --addon` |
| The test app's call is refused | Its line says `refused`. Part two changes that page | |
| The test app's write throws, or a value differs afterward | The restore runs in a `finally`. A `NAME.restore failed` line makes `probe` exit 1, and the sitting puts the value back over the cable | One restore line for each write |
| A made-up item can't be removed | Its line names it by id, and the sitting removes it with its command in `research`, "The four treatments". The rule has no command: it is off, and the next `probe` removes it | Four kinds of item |
| A by-hand call leaves a switch changed | The tool prints the reading before and after and exits 1. The command of `research`, "By hand", puts it back | One call for each yes |
| Slauncher is force stopped while Quiet is on | Its alarm is gone and it gets no broadcast. Quiet stays on until the first screen next shows | Only the cable and LineageOS's page about the app can force stop it |
| Quiet's alarm is late, or the phone restarts | Slauncher ends a rule whose time has passed when it starts, when the first screen shows, and when the phone starts | Within a minute of the end, at sitting 9 |
| Quiet is on and `check` runs | Quiet's rule, alone and with its end ahead, is added to the passes `check` already has: do-not-disturb off, and calls from anyone | |
| Quiet is on and Slauncher won't open | Its alarm still ends Quiet when its receiver runs. If it doesn't, sitting 9's way back: uninstalling Slauncher removes its rule | It takes the cable |
| Nobody is starred | Only a repeat caller rings during Quiet. `check` prints a note, with no name or number | Sitting 9 confirms a star first |
| An app loses its do-not-disturb access while its rule is on | The rule stays on and the app can't end it. So `install` and `back` never drop an access, and `addon revoke` and sitting 9's way back read the rules first | |
| A new Android version arrives | The Updater refuses a build with a higher SDK level (`util/InstallUtils.kt:25-37` of the Updater). It takes a hand install from recovery, which is a sitting | |
| The report's token leaks | It can open and edit issues on this public repo, and nothing else. Geoff revokes it | 90 days |
| The report has no token or no connection | The page says so and keeps the words | |
| The stubs jar isn't in the cache | `system-calls` fetches nothing and stops with its items unmet | Start condition 5 |
| Robolectric can't draw our screens at API 37 | `picture-tests` stops with #2 open. Nothing waits behind it | One try |
| Java 21 is missing | `picture-tests` stops with its items unmet and installs nothing | Start condition 6 |
| Three tasks build at once | Each has its own worktree, and Gradle locks the cache they share | Two of the three use Gradle |
| A task runs long | Its goal ends at twice its minutes | At most 90 minutes planned |

Spend: about 15 to 33 points of the week's all-model limit for the thirteen tasks and their extra readers, scaled from
the first spec's figure in `research`, "Minutes". They run on Opus, so they use none of Fable's. On 2026-12-31 the week
stood at 56 percent for all models and 17 for Fable.

## Run rules

The first spec's run rules hold here: a phone, private data, a look into LineageOS, a missing program, a product call
with no precedent, writing, an issue's text, the gate, and tasks that share a file. These are added or changed.

| Cause | Rule |
| --- | --- |
| New code | Follows `docs/code-rules.md`. The session reads the model file for each kind of file before writing it, and `## Decisions` names the model and what was left out. Where the table has no model, it names the Android reference page it read |
| A screen, or words a person reads | Follows `docs/design-rules.md`. A part that part two's pages will share is built once in `apps/design` |
| Review of `addon-scripts`, `quiet`, `quiet-page`, and `morning-page`, each of which sets a pattern | One more fresh reader, `general-purpose` on Opus at high, gets the branch, `docs/code-rules.md`, and the model files. It reports where the code falls short of them, and the session fixes that before the pull request is ready |
| The owner's data | No code in the test app clears, resets, or deletes by a query. A delete names one id that an add in the same call returned. The one exception is a rule the test app left in an earlier run, which it removes when the rule's package is its own and its name starts `semaphone-probe-`. A session that can't hold a call to that marks it skipped and says why |
| Code from other projects | Semaphone is under the MIT license. No session reads GPL or AGPL source as a model: not Olauncher, mLauncher, Kvaesitso, or MindTheGapps, and not `trial/addon/`, which followed MindTheGapps. Apache 2.0, MIT, and BSD sources are fine |
| Files no task edits | `docs/STATUS.md`, `trial/**`, `docs/mockups/**`, `docs/specs/**`, `.gitignore`, `CLAUDE.md`, `docs/design-rules.md`, and record 0004. Only `records` edits `docs/code-rules.md`, and only with the rows of `research`, "Rows the rule files need" |
| A new library | Only `picture-tests` adds any: Roborazzi 1.85.0 and Robolectric 4.18.1, for tests. Robolectric's Android jar comes from Maven Central. A bump goes through `standards:dependency-upgrade` |
| Java | No task installs one, and Gradle downloads none. Every module stays on toolchain 17. Only the unit tests' launcher of a module that holds pictures runs on Java 21, from Homebrew's `openjdk@21` |
| The stand-in `adb` | `report` alone edits `tool/src/semaphone/adb.py` and `tool/tests/fake_adb.py`, so that standard input is passed and recorded. The first spec's research says later tasks never edit the stand-in, and this is the one exception |
| Do-not-disturb access | No command and no sitting drops an app's access while the phone lists a rule of that app's that is on. `install` and `back` never drop one |
| A secret | No task holds a token or a key. Tests use made-up values, and no test prints one |
| Tasks at once | The first spec ran its apps tasks one at a time. Here up to three tasks run at once, each in its own worktree, and `Hold:` keeps apart any two that share a file |

## Sources

`research`, "Sources", has each file and line.

| Mechanism | Kind | Source |
| --- | --- | --- |
| A zip that recovery runs | Documented in source, not run | `install/install.cpp:340-375` of LineageOS's recovery |
| A script that carries files across an update | Documented in source, not run | `backuptool_ab.sh:8-24` and `:67-92` |
| Which slot each script writes | Documented in source, not run | After an update, the other slot, mounted under `/postinstall`: `backuptool_ab.sh:135-156`. In recovery, the slot `ro.boot.slot_suffix` names: LineageOS's install page has recovery restarted before an add-on |
| Editing the build's font file in place, as the last step | Invented. The trial found the file and its names, and nothing ran on a phone | `docs/phone-software-notes.md`, "Trial add-on" |
| A first payload nobody would miss, removed before anything rests on it | Invented | Sitting 7 |
| An allowlist written from an APK's own permissions | Documented in source | `AppIdPermissionPolicy.kt:1570-1616` and `:1764-1786` |
| A test app that reports each call in the log | Invented | `research`, "The test app" |
| A write of the value just read, restored in a `finally` | Invented. It proves only a refusal that throws | `research`, "The four treatments" |
| A delete held to an item the test just added | The usual shape of a test fixture | The same section |
| Do-not-disturb as an app's own rule | Documented | Android's reference for `AutomaticZenRule` and `ZenPolicy` |
| A rule that keeps its end time, checked at each start | Assembled from documented pieces | `ZenModeConditions.java:125-138`, `AlarmManagerService.java:5145-5169`, `TaskFragment.java:1515-1520` |
| Uninstalling an app to end its rule | Documented in source, not run | `ConditionProviders.java:227-243`, `ZenModeHelper.java:855-883` |
| A pull-down switch whose long press opens our page | Documented in source | `CustomTile.java:392-403` |
| A token sent on standard input | Assembled from documented pieces, not run | `Content.java:129-131` and `:635-650` |
| Picture tests without an emulator | Community | Roborazzi's README. Robolectric lists Android 17 and needs Java 21 for it: `DefaultSdkProvider.java:78-79` |
| Scripts tested on a made-up partition tree | Invented | `research`, "Tests on the laptop" |

## Assumptions

| Assumption | Proof today | Who rests on it |
| --- | --- | --- |
| The least proven: recovery on the first phone can mount the product partition for writing, the script's edits survive a LineageOS update, and the removal zip undoes them | None on a phone. Source read, and the trial's notes | `addon-scripts`, `addon-build`, `phone-commands`, and sittings 7 and 8. Nothing else here rests on it, and all of part two does |
| The first chain leaves `apps/` and `tool/` in the shape its spec gives | All eleven tasks are merged. The files this spec names were checked at `fc99c42`, and the tests pass there | Every task but `records` and `addon-scripts` |
| The system stubs jar compiles hidden calls outside `trial/` | The trial's jar is cached, and its hash equals the pinned one | `system-calls`, `probe`, `probe-writes` |
| A privileged app that isn't signed with the system's key can make the calls in `research`, "Every line" | Source read for some, nothing for others | `probe` reports it. Part two rests on it |
| A refused write to a `Settings` key throws | Android's reference. Not every call does: `setNightMode` returns silently (`UiModeManagerService.java:988-993`) | `probe-writes`. Only `Settings` keys get that treatment in the run |
| A font file that names a missing font doesn't stop the phone | Source read, `SystemFonts.java:270-279`. The script's order rules the case out | `addon-scripts` |
| After a force stop Slauncher stays stopped until its first screen next shows | Source read for the alarm, the stopped state, and its end. That a stopped app gets no broadcast is Android's documented rule | `quiet`, and sitting 9 |
| Before the first unlock, a `directBootAware` receiver runs, its alarm fires, and it can end its rule | Android's documented direct boot. Not read in source | `quiet`. Sitting 9's restart tries it |
| The shell's `content delete` can remove one call log row | The shell holds `WRITE_CALL_LOG`. The provider's own check wasn't read | Only a leftover row at sitting 7 |
| A sitting session may run `adb sideload` | The guard's patterns were read: it refuses a restart into recovery, not a sideload | `phone-commands` |

## Files

`research`, "Searches behind the file list", gives each search, its count, and what happens to each hit. The new
folders are `addon/`, `apps/probe/`, and `apps/report/`.

## Commands against the denials log

No task fetches a program. `system-calls` copies the stubs jar from the trial's cache after checking its hash. The
log's 23 refusals name no command a task here runs (`research`, "Probes").

## Calls Claude made

Geoff ruled the pages, the words, and the split between phone and web. Each line below is Claude's, and several are
proposals he heard without objecting. He ruled line 2, and accepted line 7 and gave line 9's first sentence on
2026-12-31: "Those look good, and 7:00 can be the default, but a use should be able to change that."

1. The milestone is cut in two at the first proof on a phone, and this spec doesn't close it.
2. This milestone comes before `full backup`, which the backlog has the other way round. Sitting 7's last way back
   is a wipe, and all that would survive one is the fresh `copy`: texts, calls, contacts, calendar events, photos,
   recordings, the app list, and Aegis's backup file. No other app's data is in it. Geoff was told this and ruled
   "yes" (2026-12-31), so this line is his. His reason: "We already have the ability to manually back up the phone to
   the laptop anytime we want". `records` reorders the backlog.
3. The first add-on carries the test app, its allowlist, and the typefaces. Slauncher and the settings app wait for
   part two's sitting.
4. The owner sees the typefaces change across the phone at sitting 7.
5. The test app never asks for `MASTER_CLEAR`, `REBOOT`, or `CHANGE_COMPONENT_ENABLED_STATE`.
6. The test app's four treatments, its by-hand list, and what is never tried on the first phone.
7. Quiet belongs to Slauncher. Only a favorite's call and a repeat caller ring, and texts wait. A favorite is a
   contact starred in the phone's Contacts app, and starring one there is how someone adds one. With nobody starred,
   only a repeat caller rings.
8. After a force stop, Quiet can run past its end until the first screen next shows. That is accepted, in place of a
   second app to guard it.
9. Morning starts at 7:00 until the owner changes it. Claude's part: the page lists 5:00 to 9:30 by half hours, and a
   change while Quiet is on until morning moves its end on that same morning. If the new hour has passed, Quiet ends.
10. "Report a problem" is its own app, listed under More where it is installed. Its token lasts 90 days. It is the one
    exception to code rule 8, which allows no network code.
11. `records` adds rows to `docs/code-rules.md`, which the first spec lets no task edit.
12. The add-on's scripts are written new. Nobody reads `trial/addon/`.
13. USB debugging stays on for the first phone, as a way back.
14. No screen task waits for Geoff. A reviewer compares each render with the drawing, and he sees the real screens
    at sitting 9.
15. Left for part two as proposed, not ruled: which LineageOS screens we open on purpose, the door, and the list in
    `research`, "Proposed and not ruled".

## Backlog sweep

Run by `standards:backlog-sweep`'s scoped method. This spec closes no milestone. `check-backlog --due` printed
nothing, and no On touch item names a path here.

| Item | Verdict |
| --- | --- |
| #7, the test app | Built here. Closes at sitting 7 |
| #1, Quiet | Built here. Closes at sitting 9 |
| #2, picture tests | Built here. Closes at sitting 9 |
| #6, the city chooser | Keep, for part two |
| #4, retiring `trial/` | Keep, for part two, which puts Slauncher and the settings app in the add-on |
| #5, picture and group messages | Keep, unplaced. Out of scope |

## Proposed records

Approval accepts these three, and `records` writes them as `Accepted`. Their text is in `research`, "Proposed
records", with the choices that didn't pass the screen. Two more are drafted there for part two and aren't proposed
here.

| Record | Decision |
| --- | --- |
| 0005 | One zip from recovery installs the add-on on the product partition and a second removes it. The first payload is nothing the owner uses, removal is tried first, and Geoff starts recovery by hand |
| 0006 | Quiet's rule, its alarm, and its page belong to Slauncher, because Android's own timed do-not-disturb is closed to apps |
| 0007 | "Report a problem" is a separate app with internet access and no other permission |

## Tasks

| Task | Parent | Hold | Minutes | Extra reviewers | Model |
| --- | --- | --- | --- | --- | --- |
| `records` | none | | 60 | | Opus, medium |
| `addon-scripts` | `records` | | 90 | security, model | Opus, medium |
| `addon-build` | `addon-scripts` | | 80 | security | Opus, medium |
| `phone-commands` | `addon-build` | | 85 | security | Opus, medium |
| `quiet-commands` | `phone-commands` | | 50 | security | Opus, medium |
| `system-calls` | `records` | | 75 | | Opus, medium |
| `probe` | `system-calls` | | 80 | security | Opus, medium |
| `probe-writes` | `probe` | | 85 | security | Opus, medium |
| `quiet` | `records` | | 90 | model | Opus, medium |
| `quiet-page` | `quiet` | | 85 | visual, model | Opus, medium |
| `morning-page` | `quiet-page` | | 70 | visual, model | Opus, medium |
| `report` | `morning-page` | `phone-commands`, `system-calls` | 90 | security, visual | Opus, medium |
| `picture-tests` | `report` | `probe-writes` | 75 | | Opus, medium |

The thirteen tasks plan 1,015 minutes. Three lines run side by side after `records`: the add-on, the test app, and
Quiet. Sitting 7 waits for the first two. The add-on line is its longest path, at 315 minutes: `records`,
`addon-scripts`, `addon-build`, `phone-commands`. The test app's line ends at 300. The longest path by parents runs from
`records` through Quiet to `picture-tests` and plans 470. With `report`'s hold on `phone-commands` counted, the chain
ends at 480. The minutes come from dubplate's measured tasks, in `research`, "Minutes".

No task changes a hook, a settings file, or the merge or launch script, so no merge waits for Geoff. No two tasks
that can run side by side share a file. `picture-tests` touches every app, so it holds for both other lines and runs
last, and its failure strands nothing.

`standards:diff-reviewer` reads every task. Visual is `standards:visual-verifier`. Security is
`standards:web-auth-security-reviewer`, for scripts that run as root, exported activities, code that writes to the
phone, and the token. Model is the extra reader of the run rules.

Outside input is LineageOS source, a zip's contents, whatever a phone prints, and what a person types into a report.
A task trusts none of it. A value sent to the phone's shell is quoted with `shlex.quote`.

`B` is `$(git merge-base origin/main HEAD)`. Every "Today" below was run on 2026-12-31 in this spec's worktree at
`4d7a644`, before it had `apps/` or `tool/`, except the gate's and the backlog order's, run at `fc99c42`. There the
tool's 160 tests and the unit tests of `slauncher`, `phone`, and `design` pass. So on `main` those commands already
exit 0, and an item holds only when the tests it names exist and pass. "No `tool`" stands for
``error: Project directory `tool` does not exist``, "no `apps`" for `cd: apps: No such file or directory`, and "no
file" for `No such file or directory`.

| Every task | Command | Today | When it holds |
| --- | --- | --- | --- |
| The gate passes on the head | `bash scripts/gate.sh` | Seven `ok` lines, exit 0 | Exit 0, with one `ok` line for each leg, quoted in the pull request body |
| The pull request's text holds no private term | `python3 scripts/scan.py --text FILE`, where the file holds the body | No output, exit 0, for a file that says `hello` | No output, exit 0 |
| The kept files are untouched | `git diff --name-only "$B" -- docs/STATUS.md trial docs/mockups docs/specs CLAUDE.md docs/design-rules.md docs/decisions/0004-no-stock-settings.md` | Nothing | Nothing |

### Task 1: `records`

Name: records
Files: `docs/decisions/**`, `BACKLOG.md`, `docs/code-rules.md`
Parent: none

The three records are written first, from `research`, "Proposed records". Record 0004 isn't touched.
`docs/code-rules.md` gains the model rows, rule 8's exception, and the places rules 1 and 5 give `apps/probe` and
`apps/report`, all from "Rows the rule files need". Nothing else in it changes. `BACKLOG.md` puts `settings app` ahead
of `full backup`, in its numbered list and its sections, and says what each of this milestone's two parts builds. The
open questions of item #1, when morning is and how someone adds a favorite, give way to the answers in calls 9 and 7.

| # | Claim | Command | Today | When it holds |
| --- | --- | --- | --- | --- |
| 1 | The three records are accepted | `grep -c '^Accepted$' docs/decisions/000[5-7]-*.md` | No file, exit 2 | Three lines, each ending `:1` |
| 2 | Record 0004 still stands | `sed -n 5p docs/decisions/0004-no-stock-settings.md` | `Accepted` | `Accepted` |
| 3 | The records keep their form | `bash scripts/check-records.sh` | No output, exit 0, with four records | The same, with seven |
| 4 | The code rules gain the models, the exception, and the two apps' places | `grep -c -e backuptool_ab.sh -e apps/report -e apps/probe docs/code-rules.md` | `0` | `3` or more |
| 5 | The backlog's order changes and it is still valid | `grep -n '^### \(full backup\|settings app\)' BACKLOG.md`; `check-backlog` | `46:### full backup`, `48:### settings app`; `ok` | `settings app` on the lower line number; `ok` |
| 6 | The favorites question is closed | `grep -c 'how someone adds a favorite' BACKLOG.md`; `grep -c 'starred in the phone' BACKLOG.md` | `1`; `0` | `0`; `1` |

### Task 2: `addon-scripts`

Name: addon-scripts
Files: `addon/**`, `scripts/gate.d/80-addon.sh`
Parent: records

The add-on's three scripts, by `research`, "The add-on": `addon/update-binary`, which recovery runs to install or
remove; `addon/60-semaphone.sh`, which LineageOS runs after each update and which holds the literal line
`# ADDOND_VERSION=3`; and `addon/font-edit.sh`, which both call and `addon ready` runs on the laptop, by "The font
edit". They are plain `sh`, written new from the two model files `records` added to `docs/code-rules.md`. No session
opens `trial/addon/`. The two scripts write different slots, by "The slot".

The script installs whatever APKs the zip holds, so part two's add-on needs no new script. It copies each file,
checks its hash, and edits the font file last. A copy that fails takes back what was copied.

The tests in `addon/tests` are Python's `unittest`. They build a made-up partition tree in a temporary folder and run
the real scripts with a `PATH` that holds only the programs of "What recovery has". Gate leg 80 runs `shellcheck`
and the tests.

| # | Claim | Command | Today | When it holds |
| --- | --- | --- | --- | --- |
| 1 | Install, removal, and update are tested on a made-up tree | `python3 -m unittest discover -s addon/tests` | `ImportError: Start directory is not importable`, exit 1 | `OK`. Tests cover a first install, a second install that gives the same tree, a removal that gives back the starting tree file by file, `backup` then `restore` into a fresh tree, and the new tree's font file edited. The stand-in `chcon` is given `u:object_r:system_file:s0` for each file `update-binary` writes |
| 2 | Each stop leaves the tree untouched | The same command | The same | Tests cover a wrong LineageOS version, too little space, a missing font file, a font file already edited, a wrong hash, and a partition that won't mount |
| 3 | The font file never names a font that isn't there | The same command | The same | A test fails one copy halfway. The font file is unedited, and no copied file is left |
| 4 | The scripts are clean `sh` | `shellcheck --shell=sh addon/update-binary addon/60-semaphone.sh addon/font-edit.sh` | Three `does not exist` lines, exit 2 | No output, exit 0 |
| 5 | They use nothing recovery lacks | The first command | The same | A test adds `awk` to a copy of a script and expects that run to fail. Another fails on a here-document or a path under `/sbin` |
| 6 | The gate runs them | `test -x scripts/gate.d/80-addon.sh` | Exit 1 | Exit 0, and the gate prints `ok 80-addon` |
| 7 | Each case writes its own slot | The first command; `grep -c '^# ADDOND_VERSION=3$' addon/60-semaphone.sh` | The same; no file, exit 2 | With the stand-in `getprop` answering `_a`, tests cover `update-binary` writing the tree's `product_a` and never `product_b`, and `60-semaphone.sh` writing only under the tree's `/postinstall/product` and stopping when that isn't a mount point; `1` |
| 8 | The font edit is one file with one interface | The first command | The same | Tests run `font-edit.sh IN OUT` on the excerpt of "The font edit": every font line names one of our files, every other line is unchanged, a second run on its own output exits 3, and a file with no family it knows exits 1 with no `OUT` |

### Task 3: `addon-build`

Name: addon-build
Files: `tool/src/semaphone/addon.py`, `tool/src/semaphone/cli.py`, `tool/tests/test_addon.py`, `tool/tests/fixtures/addon/**`, `addon/permission-levels.tsv`
Parent: addon-scripts

`semaphone addon build`, by `research`, "The add-on". It takes signed APKs and the fonts and writes the add-on zip and
the removal zip. It writes the allowlist from each APK's own permission list: a privileged permission gets a line,
and a permission only the system's key can hold stops the build. At a sitting it reads an APK with `aapt2` from the
Android SDK. The tests pass a stand-in for that one step, so no task needs `aapt2`.

`addon/permission-levels.tsv` holds each permission's level, made from LineageOS's `core/res/AndroidManifest.xml` at
the commit `research` names. Its first line records that commit.

| # | Claim | Command | Today | When it holds |
| --- | --- | --- | --- | --- |
| 1 | The builder is tested | `uv run --project tool pytest tool/tests/test_addon.py -q` | No `tool`, exit 2 | All pass. Tests cover the zip's file list, the allowlist's lines for each app, the same bytes from the same inputs, a removal zip with no payload, and a zip that the scripts of `addon/` install on the made-up tree |
| 2 | A permission no app of ours can hold stops the build | The same file's refusal tests | No `tool`, exit 2 | A signature-only permission, a permission the table lacks, and an unsigned APK are each refused before a zip is written |
| 3 | The levels table names its source | `head -1 addon/permission-levels.tsv` | No file, exit 1 | A line that holds `a13cf5bff16adc794aabde96c1855f2851fcbd4f` |

### Task 4: `phone-commands`

Name: phone-commands
Files: `tool/src/semaphone/**`, `tool/tests/**`, `.claude/skills/semaphone-build/**`
Parent: addon-build

The laptop's side of sitting 7, by `research`, "The laptop tool's new commands": `addon ready`, `addon send`,
`addon grant`, `addon revoke`, `probe`, `probe --call`, and `check --addon`. Each is tested against the stand-in
`adb`, with made-up replies, and each new module adds itself to `MODULES` in `cli.py`. `addon send` refuses unless
the phone says it is waiting for a sideload, and no command restarts a phone. `addon revoke` refuses while the phone
lists a rule of the test app's.

`probe --call` follows "The by-hand interface", which the test app follows too. It takes only a name from "By hand",
refuses any other before it reaches the phone, and starts `Run` with `--es call NAME`. The two lines it reads back
carry a reading, so they are saved only in the private store.

The `semaphone-build` skill gains "The add-on", which a sitting follows: sitting 7's steps in order with the removal
tried at once; what Geoff does by hand in recovery; the ways back in order; the by-hand calls, each with one yes and
its put-back command; what is never tried on the first phone; no add-on within a day of a LineageOS update; and
`check --addon` after each update.

| # | Claim | Command | Today | When it holds |
| --- | --- | --- | --- | --- |
| 1 | The commands are tested | `uv run --project tool pytest tool/tests -q` | No `tool`, exit 2 | All pass. Tests cover `addon send` refused outside sideload, `addon ready` reporting a wrong version and a full partition and writing nothing to the phone, and each grant in the stand-in's log with none for another package |
| 2 | `probe` fails loudly | The same command | No `tool`, exit 2 | Tests cover exit 1 with no `done` line, with a count that differs from the lines, and with a `restore failed` line |
| 3 | A by-hand call is held to the list | The same command | No `tool`, exit 2 | Tests cover a name off the list refused before any `adb` call, `--es call NAME` in the stand-in's log, the readings of `NAME.before` and `NAME.after` printed, and exit 1 when they differ or a line is missing |
| 4 | `check` covers the add-on | `uv run --project tool pytest tool/tests/test_check.py -q` | No `tool`, exit 2 | All pass, with a failing fixture for each new line, and `check` without `--addon` printing what it printed before |
| 5 | `addon revoke` waits for the rule to go | The first command | No `tool`, exit 2 | Tests cover a zen listing that holds a rule of the test app's, with a refusal and no `disallow_dnd` or `appops` call in the log, and a listing without one, with both calls and none for another package |
| 6 | No command restarts a phone | The first command | No `tool`, exit 2 | A test runs every new command against the stand-in and finds no `reboot` in its log |
| 7 | The skill says how | `grep -c '^## The add-on' .claude/skills/semaphone-build/SKILL.md` | `0` | `1` |

### Task 5: `quiet-commands`

Name: quiet-commands
Files: `tool/src/semaphone/check.py`, `tool/src/semaphone/install.py`, `tool/tests/test_check.py`, `tool/tests/test_install.py`, `tool/tests/fixtures/**`
Parent: phone-commands

The two changes that serve Quiet, by `research`, "The laptop tool's new commands". Sitting 7 doesn't need them.

`install` allows Slauncher's do-not-disturb access when the build it installs asks for it. So the grant arrives at
sitting 9 with the first Slauncher that has Quiet, and never earlier.

`check` gains a line for that access. Its "Calls ring" line keeps the passes it has, which are do-not-disturb off
and calls from anyone, and adds one: Quiet's rule is the only rule on, and its end is ahead of the phone's clock.
With Quiet allowed and nobody starred, `check` prints a note that holds no name or number and fails nothing.

| # | Claim | Command | Today | When it holds |
| --- | --- | --- | --- | --- |
| 1 | `check` passes for Quiet and for nothing new | `uv run --project tool pytest tool/tests/test_check.py -q` | No `tool`, exit 2 | All pass. `dnd-calls-from-anyone` still passes. New fixtures cover a pass with only Quiet's rule on and its end ahead, and a failure with its end behind, with a second rule on, with another app's rule on alone, and with the access missing. A fixture with Quiet's rule on prints `note quiet-on`, and one with it off doesn't. A rule turned on by an override counts as on |
| 2 | The note about favorites gives nothing away | The same command | No `tool`, exit 2 | Tests cover the note printed with no starred contact, absent with one, the same exit status either way, a query that asks for `_id` only, a line that reads `note no-favorites`, and no name or number in the output |
| 3 | `install` grants Quiet's access only when asked | `uv run --project tool pytest tool/tests/test_install.py -q` | No `tool`, exit 2 | Tests cover `allow_dnd` in the log for a build that asks for policy access, absent for one that doesn't, and no `disallow_dnd` from `install` or `back` |

### Task 6: `system-calls`

Name: system-calls
Files: `apps/system-stubs.sh`, `apps/probe/**`, `apps/settings.gradle.kts`, `apps/build.gradle.kts`, `apps/gradle/**`, `docs/phone-software-notes.md`
Parent: records

What an app needs to call the system. `apps/system-stubs.sh` puts Android's system definitions in
`~/.cache/semaphone/android-system-stubs-37.0/`, by copying the trial's cached jar after checking its SHA-256, which is
`49bdde3f7e0a312578f3dc4f327b344ee244a01e39dfedf853373ec135233188`. It never downloads. One Gradle piece puts that
jar ahead of the public SDK for a module that asks.

With no jar in either cache, the script prints the jar's address and hash and exits 1. The session then fetches
nothing. It lists its items unmet and says in `## Decisions` that `bash trial/system-stubs.sh`, run outside a task
session, fills the cache.

`apps/probe` starts as a skeleton: its manifest, with the 35 permissions of `research`, "The test app's permissions",
and one hidden call that compiles. The notes' line about `trial/system-stubs.sh` is corrected.

| # | Claim | Command | Today | When it holds |
| --- | --- | --- | --- | --- |
| 1 | The stubs arrive from the cache | `bash apps/system-stubs.sh` | No file, exit 127 | Exit 0, and it prints the jar's path |
| 2 | With no cache it stops and fetches nothing | `H=$(mktemp -d); HOME=$H bash apps/system-stubs.sh; echo $?; find "$H" -type f \| wc -l` | No file, then `127`, then `0` | The address and the hash, then `1`, then `0` |
| 3 | A hidden call compiles | `(cd apps && ./gradlew -q :probe:compileDebugKotlin)` | No `apps`, exit 1 | Exit 0 |
| 4 | The manifest is the research table's | `(cd apps && ./gradlew -q :probe:testDebugUnitTest)` | No `apps`, exit 1 | A test parses the manifest and finds the table's 35 names. It fails on `MASTER_CLEAR`, `REBOOT`, `CHANGE_COMPONENT_ENABLED_STATE`, or `INTERNET` |

### Task 7: `probe`

Name: probe
Files: `apps/probe/**`
Parent: system-calls

The test app's runner and every call that only reads, by `research`, "The test app". This task writes nothing to the
phone. It builds the runner, the line format, the one interface every call goes through with its stand-in, each read,
and a `skipped` line for every other call of "Every line".

The first phone is in daily use, so these rules bind this task and the next.

- Every call has exactly one treatment: read; change and restore; act only on a made-up item that the test app just
  added; or skip.
- A read reports a count or a state. No line holds a name, a number, an address, or a password.
- The run never makes a skipped call. Anything a person would notice or that could cut a call is a skip: Wi-Fi,
  Bluetooth, mobile data, airplane mode, turning a SIM off, the hotspot, roaming, Wi-Fi calling, the time zone, the
  volumes, the ringtone, dark screen, battery saver, a search for devices, a PIN or fingerprint change, and
  everything under Reset.
- The app holds no code that erases the phone, resets connections, or clears history, texts, or pictures.

The activity that starts a run is exported and guarded by `android.permission.DUMP`, so only the shell can start it.

| # | Claim | Command | Today | When it holds |
| --- | --- | --- | --- | --- |
| 1 | The run is tested against stand-ins | `(cd apps && ./gradlew -q :probe:testDebugUnitTest)` | No `apps`, exit 1 | Exit 0. Tests cover a line for each call when it answers, refuses, and fails, a line for each permission's grant, the `done N` line, and no detail that holds a name, a number, or an address |
| 2 | This task's run writes nothing | The same command | No `apps`, exit 1 | A test runs the whole list against a stand-in that records every write, add, and delete, and finds none |
| 3 | Each skip above has its line | The same command | No `apps`, exit 1 | A test names each skip in the rule above and finds a `skipped` line with a reason, and no call made |
| 4 | Only the shell can start it | The same command | No `apps`, exit 1 | A test parses the manifest: one exported component, guarded by `DUMP` |

### Task 8: `probe-writes`

Name: probe-writes
Files: `apps/probe/**`
Parent: probe

The calls that write, by `research`, "The four treatments", "Never on this phone", and "By hand". They are a task of
their own so that the code which can change the phone is reviewed alone.

- **Change and restore**, for the `Settings.System` and `Settings.Secure` keys of "Every line". The value written is
  the one just read. The restore sits in a `finally`, so it also runs when the call throws, and a `NAME.restore` line
  says `ok` or `failed`. A key with no value yet is skipped.
- **A made-up item**, for the blocked list, the call log, a Wi-Fi network, and a do-not-disturb rule. The delete
  takes only the id its own add returned, after the row is read back and holds the made-up value. A delete never
  touches an existing row, message, picture, network, paired device, or blocked number. Where a made-up item can't
  be added safely, the call stays skipped and its line says why. That is the case for texts, text pictures, and
  paired devices. The made-up rule names `Run` as its configuration activity, which Android requires
  (`NMS:6781-6787`). It is made disabled and is never turned on.
- **By hand**, for the ten names of "By hand", by "The by-hand interface". The run never makes one. `Run` makes one
  only when the shell names it in the extra `call`. It prints the reading before and after, puts back what it read
  in a `finally`, and refuses a name that isn't on the list.

The session names each `Settings` key from the pinned source and marks a key it can't find as skipped.

| # | Claim | Command | Today | When it holds |
| --- | --- | --- | --- | --- |
| 1 | Each delete is held to a made-up id | `(cd apps && ./gradlew -q :probe:testDebugUnitTest)` | No `apps`, exit 1 | For each made-up item, a stand-in store starts with rows of its own. The test fails on a delete with any id but the one the add returned, on a delete by any other `where`, and unless every starting row is there at the end |
| 2 | No add means no delete | The same command | No `apps`, exit 1 | Tests cover an add that fails and a row read back without the made-up value. Neither makes a delete, and the second names the id in its line |
| 3 | The restore runs after a failure | The same command | No `apps`, exit 1 | Tests cover a write that throws, with the restore still made; a value that differs afterward, with the first reading written back; and a restore that fails, with the line `NAME.restore failed` |
| 4 | The run changes no value | The same command | No `apps`, exit 1 | A test finds each value written equal to the one read, and no write for a key with no value |
| 5 | A by-hand call needs its name | The same command | No `apps`, exit 1 | Tests cover a full run that makes no by-hand call, each of the ten names making its own call between a `NAME.before` and a `NAME.after` line and putting back what it read, any other name refused with no call, and `ringtone` reporting `failed` with no write for a null type and for `text/plain` |
| 6 | No call erases, resets, or clears | The same command; `grep -rni -e factoryreset -e master_clear apps/probe/src/main` | No `apps`, exit 1; no file, exit 2 | A test runs the full list and each by-hand name against a stand-in that records every call, and finds no erase, no reset, no clear, and no delete without an id; no output, exit 1 |
| 7 | The made-up rule can silence nothing | The same command | No `apps`, exit 1 | A test reads the rule the stand-in was given: `Run` is its configuration activity, it isn't enabled, and no call sets its state. Another starts with a rule left by an earlier run and finds it removed, and a rule with another package or another name left alone |

### Task 9: `quiet`

Name: quiet
Files: `apps/slauncher/**`, `apps/phone/**`
Parent: records

Quiet's engine, by `research`, "Quiet", and proposed record 0006. `phone` gains the `Quiet` interface with its real
class and its stand-in. Slauncher gains the alarm's receiver, the receiver for the phone starting, and the check it runs
when it starts and when the first screen shows. The rule's own condition address holds which choice is on and the end,
as Unix time. The hour morning starts is an argument, and it is 7:00 until `morning-page`.

Android refuses a rule that names no configuration activity (`NMS:6781-6787`). So the rule names Quiet's page, and
this task adds that activity as an empty `Page` for `quiet-page` to fill.

Both receivers are `directBootAware`, and their check reads only the rule and the clock. So a restart in the night
still ends Quiet on time while the phone is locked.

The table has no model for an app's do-not-disturb rule. The session reads Android's reference for `AutomaticZenRule`,
`ZenPolicy`, and `setAutomaticZenRuleState`, and the DeskClock receiver `records` added for the alarm.

| # | Claim | Command | Today | When it holds |
| --- | --- | --- | --- | --- |
| 1 | The times are tested | `(cd apps && ./gradlew -q :slauncher:testDebugUnitTest :phone:testDebugUnitTest)` | No `apps`, exit 1 | Exit 0. Tests cover "For an hour", "Until morning" at 6:59, 7:00, and midnight and with an hour other than 7:00, a clock change, and a zone change |
| 2 | A lost alarm doesn't strand Quiet | The same command | No `apps`, exit 1 | Tests cover a rule past its end turned off at Slauncher's start, at the first screen's return, and at the phone's start, and a rule with time left given its alarm again |
| 3 | The policy is the one described | The same command | No `apps`, exit 1 | A test reads the policy: starred callers, repeat callers, and alarms pass, and texts don't |
| 4 | The manifest asks for what it needs | The same command | No `apps`, exit 1 | A test parses the manifest: `USE_EXACT_ALARM`; the alarm's receiver and the receiver for the phone starting, both `directBootAware`; the second answering `BOOT_COMPLETED` and `LOCKED_BOOT_COMPLETED`; and the page's activity, declared and enabled |
| 5 | Android will accept the rule | The same command | No `apps`, exit 1 | A test reads the rule the stand-in was given: its configuration activity is the page's activity, and its address names the choice and ends in the end time as Unix seconds |
| 6 | The check works before the first unlock | The same command; `grep -rlE 'SharedPreferences\|DataStore\|openFileInput\|getFilesDir' --include='Quiet*.kt' apps/slauncher/src/main apps/phone/src/main` | No `apps`, exit 1; no file, exit 2 | A test runs each receiver's check with only the `Quiet` stand-in and a clock, and a rule past its end is turned off; no output, exit 1 |

### Task 10: `quiet-page`

Name: quiet-page
Files: `apps/slauncher/**`, `apps/design/**`, `.claude/skills/provisioning-a-phone/**`
Parent: quiet

Quiet's page, to the two "Quiet" frames of `docs/mockups/settings-pages-2.png`: "Off", "For an hour", and "Until
morning" with its note, then "Morning starts" with "7:00" and its arrow. One line is always chosen. "Morning starts"
opens nothing until `morning-page` merges, and no sitting comes between. The page is `QuietScreen.kt`, so code rule 2
and gate leg 70 cover it.

This is the first page of the settings family, and part two's pages copy it. The line, the gap between groups, the
word on the right, and the note go in `apps/design`, built once, by the "Page layout" measures of
`docs/design-rules.md`.

The first screen shows "Quiet until 7:00" under the date while Quiet is on, and a tap there opens the page (Geoff:
"Yes, open the Quiet page instead."). A pull-down switch, a `TileService`, opens it too and changes nothing itself.
The page's activity also answers `ACTION_QS_TILE_PREFERENCES`. Without that, a long press on the switch opens
LineageOS's page about the app (`CustomTile.java:392-403`), which record 0004 forbids. The provisioning skill's
`set-tiles` step and its `settings.tsv` gain the switch, named `custom(PACKAGE/CLASS)` and quoted for both shells,
as `research`, "Quiet", shows.

| # | Claim | Command | Today | When it holds |
| --- | --- | --- | --- | --- |
| 1 | The page matches the picture with Quiet off | `(cd apps && android preview render :slauncher --fqn=io.github.glw907.semaphone.slauncher.QuietScreenKt.QuietOffPreview --output=DIR)` | No `apps`, exit 1 | A picture that `standards:visual-verifier` passes against "Quiet is off" |
| 2 | And with Quiet on | The same, with `QuietOnPreview` | No `apps`, exit 1 | The verifier passes it against "Quiet is on" |
| 3 | It has a dark version | The same, with `QuietNightPreview` | No `apps`, exit 1 | The verifier passes its colors against the table in `docs/design-rules.md` |
| 4 | The logic is tested | `(cd apps && ./gradlew -q :slauncher:testDebugUnitTest :design:testDebugUnitTest)` | No `apps`, exit 1 | Exit 0. Tests cover each choice's call to `Quiet`, the first screen's line for on and off, and a screen reader's label for a chosen line and for one that isn't |
| 5 | The switch and its long press are declared | The same command | No `apps`, exit 1 | A test parses the manifest: a tile service guarded by `BIND_QUICK_SETTINGS_TILE`, and the page's activity answering `ACTION_QS_TILE_PREFERENCES` |
| 6 | The shared parts live in `design` | `grep -rl 'fun SettingsLine' apps/design/src/main apps/slauncher/src/main` | No file, exit 2 | One file, under `apps/design` |
| 7 | Provisioning sets the switch, quoted for both shells | `grep -c 'custom(' .claude/skills/provisioning-a-phone/references/settings.tsv`; `grep -c "set-tiles '.*custom(.*'\"" .claude/skills/provisioning-a-phone/SKILL.md` | `0`; `0` | `1`; `1` |

### Task 11: `morning-page`

Name: morning-page
Files: `apps/slauncher/**`, `apps/phone/**`, `apps/design/**`
Parent: quiet-page

The page "Morning starts" on Quiet's page opens, to `docs/mockups/morning-starts.png`, by call 9 and `research`,
"Quiet". A tap chooses an hour, and the page stays open. The page is `MorningScreen.kt`, built from the shared parts
`quiet-page` made.

`phone` gains the `MorningStart` interface, with its real class and its stand-in, in the form of `LayoutSetting.kt`. The
real class keeps minutes after midnight in Android's `SharedPreferences`. No receiver reads it, because the rule holds
the end.

| # | Claim | Command | Today | When it holds |
| --- | --- | --- | --- | --- |
| 1 | The page matches the picture | The render command of `quiet-page`, with `MorningScreenKt.MorningPreview` | No file on `main` | The verifier passes it against "Morning starts" |
| 2 | It has a dark version | The same, with `MorningScreenKt.MorningNightPreview` | No file on `main` | The verifier passes it against "Morning starts, at night" |
| 3 | The hour is kept | `(cd apps && ./gradlew -q :slauncher:testDebugUnitTest :phone:testDebugUnitTest)` | Exit 0, without these tests | Exit 0. Tests cover 7:00 with nothing saved, a saved hour read back by a new instance, 7:00 for a value the page doesn't list, and a change sent to a reader already listening |
| 4 | Quiet's end follows the hour | The same command | As above | Tests cover, with Quiet on until morning, a later hour, an earlier one still ahead, and one already past, which ends Quiet. The end stays on the same date, and its alarm moves with it. "For an hour" keeps its end, and with Quiet off only the hour is saved |
| 5 | Both screens show the hour | The same command | As above | Tests cover "Ends 8:00" and "8:00" on Quiet's page, and "Quiet until 8:00" on the first screen |
| 6 | The check before the first unlock still reads no file | The second command of `quiet`'s item 6 | No file, exit 2 | No output, exit 1 |

### Task 12: `report`

Name: report
Files: `apps/report/**`, `apps/settings.gradle.kts`, `tool/src/semaphone/report.py`, `tool/src/semaphone/cli.py`, `tool/src/semaphone/adb.py`, `tool/tests/test_report.py`, `tool/tests/fake_adb.py`, `.claude/skills/semaphone-build/**`
Parent: morning-page
Hold: phone-commands, system-calls

"Report a problem", by `research`, "Report a problem", and proposed record 0007. The app has one page, to the "Report a
problem" frame of `docs/mockups/settings-pages-2.png`, with the note "This is public. Leave out names." It sends one
request with the platform's own connection class and no library. The page is `ReportScreen.kt`.

The provider that takes the token holds a secret. `DUMP` guards its reading and its writing, and it refuses every
call but `openFile` and every mode but `w`. The app turns backup off, and never shows, logs, or sends the token
anywhere but GitHub.

`semaphone report PHONE --apk FILE` installs the app and passes the token from its own standard input to the phone.
The module adds itself to `MODULES` in `cli.py`. `Adb.run` gains an optional standard input, and the stand-in records
it, by the run rule. The skill gains "The report app": Geoff makes a fine-grained token for this repo's issues with a
90-day expiry.

| # | Claim | Command | Today | When it holds |
| --- | --- | --- | --- | --- |
| 1 | The page matches the picture | The render command of `quiet-page`, with `:report` and `io.github.glw907.semaphone.report.ReportScreenKt.ReportPreview` | No `apps`, exit 1 | The verifier passes it against the frame |
| 2 | The request is tested | `(cd apps && ./gradlew -q :report:testDebugUnitTest)` | No `apps`, exit 1 | Exit 0. Tests cover the title from the first line, the two versions and nothing else added, and the words kept after no token, an expired token, and no connection |
| 3 | It asks for the internet only, and guards the token | The same command | No `apps`, exit 1 | A test parses the manifest: `INTERNET` and no other permission, `allowBackup` false, and one provider with `DUMP` as its read permission and its write permission. Others cover a write refused from a caller without `DUMP`, `openFile` refused for the modes `r`, `rw`, and `wa`, and `query`, `insert`, `update`, and `delete` each refused |
| 4 | The token stays off the command line | `uv run --project tool pytest tool/tests -q` | No `tool`, exit 2 | All pass, the older tests included. Tests cover the token absent from every argument and every output line in the stand-in's log, and present in the standard input it recorded |

### Task 13: `picture-tests`

Name: picture-tests
Files: `apps/**`, `scripts/gate.d/75-pictures.sh`, `README.md`, `docs/phone-software-notes.md`
Parent: report
Hold: probe-writes

Picture tests, backlog item #2, by `research`, "Picture tests". Roborazzi and Robolectric join the version list for
tests only. One picture each is saved for the first screen, More, Quiet's page, the morning page, and the report page,
in light and in dark. Gate leg 75 compares them.

Robolectric draws API 37 only on Java 21 (`DefaultSdkProvider.java:78-79`), which start condition 6 provides and
the run rule on Java limits. If it can't draw our screens at API 37, the task stops with its items unmet and pins no
older API.

`README.md` names the add-on, the test app, and the report app, and says how the picture tests are run and renewed.
The notes' "To add with the finished apps" drops the lines now done.

| # | Claim | Command | Today | When it holds |
| --- | --- | --- | --- | --- |
| 1 | The pictures are saved | `ls apps/*/src/test/snapshots/*.png \| wc -l` | `0` | `10` |
| 2 | The gate compares them | `(cd apps && ./gradlew -q verifyRoborazziDebug)` | No `apps`, exit 1 | Exit 0, and the gate prints `ok 75-pictures`. `## Decisions` quotes the leg failing with one color changed, and passing with it put back |
| 3 | The documents name the new parts | `grep -c verifyRoborazzi README.md`; `grep -c -e apps/report -e addon/ README.md` | `0`; `0` | `1` or more; `2` or more |
| 4 | Java 21 is found and never fetched | `grep -c 'auto-download=false' apps/gradle.properties`; `grep -c 'jvmToolchain(17)' apps/slauncher/build.gradle.kts` | No file, exit 2, for both | `1`; `1`. `## Decisions` quotes the picture run's own line naming Java 21 |

## Launching the chain

Start conditions:

1. This spec is approved and on `main`, and the main checkout is on `main`, clean, and level with `origin/main`.
2. The first spec's chain has finished, with all eleven of its tasks merged.
3. `claude-worktree-busy` on the main checkout names no session but `first-milestones-chain`, which runs the first
   spec's sittings there (Geoff, 2026-12-31: "I'm just doing the sitting work now, so you might be able to start in
   paralell."). While that session is open, the chain doesn't pull, commit, or change a file in the main checkout. It
   commits a record from a worktree of its own and pushes to `main`. A step that needs the main checkout, the closeout
   included, waits until that session replies to a message. No task runs `adb` or `fastboot` against a phone.
4. The usage reading is under 85 percent.
5. `sha256sum ~/.cache/semaphone-trial/android-system-stubs-37.0/android.jar` prints the hash `system-calls` names.
   It did on 2026-12-31.
6. `"$(brew --prefix openjdk@21)/bin/java" -version` prints a version that starts `21`. It did on 2026-12-31, after
   the session with Geoff installed it. No task installs it.

Sittings 1 to 6 needn't have passed for the chain to start. Sitting 7 needs them.

This spec waives glw907/semaphone at launch check 3. The repo has no workflow, so that check has no run to read.

Geoff opens the tab with `claude-as chain --tab docs/specs/2026-12-31-settings-app.md` and enters this line:

```text
Start the chain for docs/specs/2026-12-31-settings-app.md by building-from-specs "Chains": run the launch checks and the usage read, under 85 percent of the weekly usage, then arm `/loop 15m Run one chain tick for docs/specs/2026-12-31-settings-app.md, by building-from-specs "Chains".`
```

The chain never stops for Geoff.
