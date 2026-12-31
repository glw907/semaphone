# Spec: the first two milestones

Initiative: none. No Semaphone record exists in `~/Projects/initiatives`.
Status: done 2026-12-31, approved 2026-12-30 (Geoff: "approved")
Merge rule: deviation

## Intent

Geoff, on 2026-12-30: "Now I need a good semaphone spec, documented in a way that is most effective for claude code.
This could be something as simple as a complete and organized BACKLOG file. I also need to make sure that CLAUDE.md
and other claude infastructure is set up correctly for this project. [The first phone's owner] is our test subject.
We want to build towards clear milestones that we can install on his phone along the way. The goal is to keep his
phone usable, but he understands he'll encouter bugs, and he'll report them via github."

Three things come of it. `BACKLOG.md` becomes the lasting plan, with eight milestones in order and what "done" means
for each. Claude's files for this repo are corrected, so a fresh session can build without asking. And the first two
milestones reach the first phone: its setup finished with its texts and calls restored, then Slauncher, installed by
a laptop tool that also updates apps.

This is the first spec of a series. Each later milestone gets a short spec when it is next.

The first phone is used every day. Geoff ruled that it "*can* break", so milestones go straight to it, and the Pixel 8
is kept for work that needs a wipe. Bugs arrive as plain GitHub issues.

The evidence is in `docs/specs/2026-12-30-first-milestones-research.md` (`research`). Where it and this text differ,
this text wins.

Non-goals: the settings app and the add-on; Quiet, which is backlog item #1; choosing background pictures; the full
backup, and anything else that needs a wipe; restoring picture and group messages; Cloudflare; a GitHub workflow;
LineageOS on the Pixel 8.

The work fails if calls, texts, or alarms can't be counted on, if an install reaches the first phone without a way
back that was tested first, or if a name, serial, or account reaches this public repo.

## The eight milestones

The first task writes each "Done when" into `BACKLOG.md`. Lines 3 to 8 are a first wording, which each milestone's spec
sharpens.

| # | Milestone | Done when |
| --- | --- | --- |
| 1 | `first setup` | A call from a number that isn't in contacts rings on the locked phone, each bank and payment app has been opened and its result recorded, the December 29 texts and calls are on the phone once each, and the laptop holds a first copy whose counts equal the phone's |
| 2 | `slauncher` | The laptop tool has installed signed Slauncher on the first phone from the setup file, `check` passes, `back` has returned the phone to mLauncher once, and one app from Google's store has been updated through the tool |
| 3 | `full backup` | A wiped Pixel 8 has been rebuilt from the USB drive's backup and the laptop copy, and the 12-word code is in Geoff's Proton Pass and on paper for the owner |
| 4 | `settings app` | The add-on has put the settings app, the typefaces, the gray navigation buttons, and Quiet (#1) on the first phone, with Slauncher moved into it under the same key |
| 5 | `other settings` | The owner can change every setting they need in our app, and LineageOS's own settings screens are turned off |
| 6 | `look and sound` | The first phone starts with our startup screen and uses the chosen ringtones and backgrounds |
| 7 | `cloudflare` | The first phone takes its setup and its app updates from Cloudflare without the cable, and opens a link in the link viewer |
| 8 | `web dashboard` | The dashboard is in use for the first phone. That milestone's spec says what it shows |

## Task sessions and sittings

A task session runs in the background from this spec. It has no phone, no secret, and nobody to ask. It builds and
tests against stand-ins: a made-up setup file, a stand-in for `adb`, and made-up texts. A guard refuses `adb` and
`fastboot` there.

A sitting is Geoff at the laptop with the first phone on the cable, in the session he talks to. Every step that
touches the phone, a key, or an account happens in one. That session asks before each step that changes the phone,
and no sitting wipes anything. From sitting 2 on it follows the `semaphone-build` skill. A fix that a sitting finds
is a direct change that passes the gate.

Sitting 1 needs no code and can run before the chain starts. A milestone closes at a sitting, never when a task
merges: `first setup` at sitting 5 and `slauncher` at sitting 6.

| Sitting | What happens | Merged first | It worked when | The way back | Geoff's part |
| --- | --- | --- | --- | --- | --- |
| 1 | A fresh copy of the phone is made by hand, by `references/backup.md`. The scan's terms file is drafted from the private store. With the owner, each bank and payment app is opened and the open setup steps are finished | Nothing | The copy's counts and hashes equal the phone's. Each app's result is in the private store. `test -s ~/Backups/semaphone/scan-terms.txt` exits 0 | Nothing is installed. An app that refuses stops the plan until Geoff has read what it said | Read the terms file and add what it lacks |
| 2 | The release key is made and saved in Proton Pass and the private store. Its SHA-256 and the phone's serial go into the setup file. Geoff reads the guard's pull request | `ground`, with `guard` ready to read | `claude-pass` reads the key back, and its hash equals the private store's copy | The key has signed nothing, so it can be thrown away and made again | Say "Merge" for the guard, or send it back |
| 3 | Probes on the first phone: `restore-texts --probe`, the thread-list query, `check`, `restore-texts --dry-run` over the real copy, the trial's home app crashed on purpose, followed by `back`, and `cmd uimode night auto`, then `dumpsys uimode` | `install`, `restore-texts` | The probe's rows read back byte for byte and are gone afterward, and its time for each row says how long sitting 5's restore will take. The dry run's counts equal the private store's. `check` passes. The phone is on mLauncher after the crash and after `back`. `dumpsys uimode` shows a sunrise and a sunset, which means the phone found its place | The probe deletes its own rows. `back` restores mLauncher and the dark screen, and the trial app is uninstalled | Have the phone open past its lock screen, and watch the crash probe |
| 4 | A release build is signed. `install` puts Slauncher on the first phone. A call is missed on purpose. Then `back`, and `install` again | Sitting 3 passed | `check` passes. The first screen matches `docs/mockups/slauncher-screens.png`, in light or dark by the sun. The dot shows after the missed call. A swipe up carries "More" to the top, and a swipe down brings it back. `back` lands on mLauncher, and the second `install` on Slauncher with the same layout | `back`. Slauncher stays installed, and mLauncher is the home app | Sit with the owner. Arrange the missed call. Say whether the screen looks right |
| 5 | `copy` makes a fresh laptop copy. With airplane mode on, `restore-texts` puts back the December 29 texts and calls | `copy`, and sitting 3 passed | The copy's counts equal the phone's. After the restore, each count is the earlier count plus the rows added, and a long text reads whole | On a mismatch the tool deletes the rows it added. No copy on the laptop is changed | Turn airplane mode on and off. Read a few threads with the owner |
| 6 | Geoff makes the Google account for updates, and its token arrives by `secret-receive`. apkeep is installed. `update` installs Authenticator and updates the GitHub apps, then one store app that isn't a bank's | `update`, and sitting 4 passed | Each updated app opens, the phone's record names each new version, and `check` passes. Authenticator holds one test code, its password is on paper, and `copy` brings its encrypted backup file to the laptop | An update never uninstalls. A store app can't return to its older version with its data, so the first is one the owner can lose | Make the account. Pick the first store app with the owner |

## Approaches

1. The pick: the backlog as the lasting plan, this spec for two milestones, background tasks that build against
   stand-ins, and every phone step in a sitting.
2. The plainest: a complete `BACKLOG.md` and nothing more, with each install run by hand from the provisioning
   skill. Declined, because Geoff asked for milestones "that we can install on his phone along the way". A hand-run
   install can't be repeated or checked, and nothing would keep a name out of the public history (McKinley,
   <https://mcfunley.com/choose-boring-technology>).
3. One spec for all eight milestones. Declined: the later ones rest on what the first two prove on the phone.
4. Task sessions that may run read-only `adb`. Declined: a background session can't ask before it acts, and a second
   phone may be on the cable.
5. Slauncher inside the add-on now. Declined: that needs a first trip through recovery, which is milestone 4.

Nothing here runs as a service. The tool runs on the laptop, beside the cable and the private store.

## When it goes wrong

| What goes wrong | What happens | Limit |
| --- | --- | --- |
| The setup file puts a seventh app on the first screen | The tool refuses before it touches the phone | 6 apps |
| The layout is too long | The tool refuses | 32,768 characters |
| Slauncher is sent a layout it can't read | It keeps the layout it has | |
| Slauncher crashes as the home app | Android drops it as home. mLauncher is still installed, and `back` makes it home | Probed in sitting 3 |
| A file's certificate isn't the pinned one | The tool refuses to install it | SHA-256, exact |
| A restore's counts don't add up | The tool deletes the rows it added, puts the app op back, and stops | Exact counts |
| A restore is run twice | Refused by the marker in the private store | Once a phone |
| An update fails | The tool stops. It never uninstalls or installs an older version | First failure |
| The scan finds a term, or its terms file is missing | The gate fails and prints the file, line, and term number | Exit 1, exit 2 |
| The public history already holds a term | `gate` stops with a draft pull request, and Geoff decides whether to rewrite history | |
| A task session can't read the terms file | The same stop, at `gate` | |
| A task session runs `adb` | The hook refuses it, and so does the tool | |
| A task runs long | Its goal ends at twice its minutes | At most 120 minutes planned |

Spend: about 12 to 25 points of the week's all-model limit for the eleven tasks. They run on Opus, so they use none
of Fable's. That scales a reader's estimate for eight like tasks, in `research`, "Minutes". On 2026-12-30 the week
stood at 48 percent for all models and 13 for Fable. The sittings run in the session Geoff talks to, and no figure
measures them.

## Run rules

| Cause | Rule |
| --- | --- |
| A phone | No task session runs `adb` or `fastboot`. Tests use the stand-ins of `research`, "The laptop tool" |
| Private data | No task session reads the private store. The one exception is the gate's scan, which reads its terms file. Fixtures are made up |
| A done item that needs the phone | It belongs to a sitting, and no task claims it |
| A look into LineageOS | `gh api` on the `lineage-24.0` branch. Source is read, never run, and the pull request cites file and line |
| A new library | The apps use the libraries `trial/` uses, at its versions. The tool adds only `pytest`, and `first-screen` adds the two ktlint files of `research`, "The style check". A bump goes through `standards:dependency-upgrade` |
| A missing program | No task downloads one. It goes in `## Decisions`, and its item is listed unmet |
| A product call with no precedent | Take the option cheapest to undo, and name the other in `## Decisions` |
| Files no task edits | `docs/STATUS.md`, `trial/**`, `docs/mockups/**`, `docs/specs/**`, `docs/design-rules.md`, `docs/code-rules.md`, `.gitignore` |
| `trial/` | It isn't model code. The apps copy only its Gradle wrapper, version list, and fonts |
| New code | Follows `docs/code-rules.md`. The session reads the model file for each kind of file before writing it, and `## Decisions` names the model and what was left out |
| A screen, or words a person reads | Follows `docs/design-rules.md` |
| Review of `first-screen` and `more-page` | One more fresh reader, `general-purpose` on Opus at high, gets the branch, `docs/code-rules.md`, and the model files. It reports where the code falls short of them, and the session fixes that before the pull request is ready |
| Writing | `writing-voice` for every file a person reads, and `claude-infra` for `CLAUDE.md`, skills, hooks, and settings |
| An issue's text | Untrusted. No task reads an issue, and no commit repeats a personal detail from one |
| The gate | Run bare, one command a call, and quoted from the head commit in the pull request body |
| Tasks that share a file | `Parent:` and `Hold:` keep them apart |

## Sources

`research`, "Sources", has each file and line.

| Mechanism | Kind | Source |
| --- | --- | --- |
| A hook that refuses a command | Documented | <https://code.claude.com/docs/en/best-practices>: "If it's a rule that can't bend, turn it into a hook or a deny rule". The `deny` form is the workstation guard's, `claude-git-guard:645-648` |
| Telling a task session apart | Assembled from documented pieces | `claude-task-launch:31` sets `CLAUDE_TASK_SESSION=1` |
| A layout in one `Settings.Secure` key | Assembled from documented pieces | `Settings.java:3897-3902`. It ran against a stand-in only, in `trial/` |
| An app's data kept when it moves into the add-on | Documented in source | `InstallPackageHelper.java:4735-4773` |
| Permissions over the cable | Documented in source | `PackageManagerService.java:4578-4603` |
| Texts written with `content insert` | Assembled from documented pieces, not run | `SmsProvider.java:204` and `1085-1087`, `ContentProvider.java:1938-1945` |
| A home app that crashes | Documented in source | `AppErrors.java:1013-1019` |
| Light and dark by the sun | Documented in source, not run | `cmd uimode night auto`, by `UiModeManagerService.java` and `TwilightService.java` |
| Reading a file's certificate | Documented | `apksigner verify --help`: "Show information about the APK's signing certificates" |
| Store apps through apkeep | Community | `USAGE-google-play.md` in `EFForg/apkeep`. Not installed, not run |
| Short decision records | Documented | <https://adr.github.io> |
| A uv project tested with pytest | Documented, probed | `uv run --project DIR pytest DIR/tests -q` printed `1 passed` |
| Rendering a preview for review | Documented by its help, probed | `android preview render` wrote two PNG files from the trial's preview |
| A gate that runs each file in a folder | Invented | `research`, "The gate and the scan" |
| A scan whose terms stay outside the repo | Invented | The same section |

## Assumptions

| Assumption | Proof today | Who rests on it |
| --- | --- | --- |
| The least proven: a task session's gate can read the terms file in the private store | None. A `grep` inside that folder was refused on 2026-12-30 | Every task after `gate`, which finds out first |
| A session on the laptop can build the apps | The trial's unit tests and lint each exited 0 in Claude Code | The three apps tasks |
| A session can run uv and pytest | The probe in `research` | The five tool tasks |
| The stand-in `adb` answers as the phone does | Only the trial's stand-in. Sitting 3 corrects a fixture that differs | The five tool tasks |
| The setup file keeps its three kinds of table | Its key names were read on 2026-12-30 | The five tool tasks |
| The shell may write texts once its app op is set | Source read, not run | `restore-texts`, and sitting 3 |

## Files

`research`, "Searches behind the file list", gives each search, its count, and every hit changed or dismissed. The new
folders are `apps/`, `tool/`, `scripts/`, `docs/decisions/`, `.claude/hooks/`, and `.claude/skills/semaphone-build/`.
`.gitignore` already names build output, key stores, and `phones.toml`.

## Commands against the denials log

The last 30 days' refusals name none of this spec's commands: `gradlew`, `uv`, `pytest`, `ruff`, `shellcheck`,
`check-backlog`, or `gh api`. They do hold a task session fetching a program with `curl`, a gate run sent to a file
and then searched, a `grep` inside the private store, and compound git commands the check couldn't read. So a task
fetches no program, runs the gate bare, runs one command a call, and never searches the private store.

## Calls Claude made

1. Every app's package starts with `io.github.glw907.semaphone`. It can change until sitting 4's install.
2. There are eleven tasks, two more than first sketched. Only `guard` waits for Geoff, and the apps get their own
   skeleton.
3. Outside a task session, four `adb` commands that reach no phone pass without a serial: `devices`, `version`,
   `start-server`, and `kill-server`.
4. The guard's list of what counts as a wipe is in `research`, "The guard's rules".
5. The guard refuses all of `fastboot`. So no Claude session in this repo can install LineageOS on the Pixel 8 until
   a later spec changes the hook at a merge Geoff reads.
6. The tool tasks wait for the guard's merge. The apps tasks don't.
7. Neither screen task waits for Geoff. A reviewer compares each render with the approved picture, and Geoff judges
   the real screen at sitting 4.
8. Review renders previews with Google's `android` command, which isn't open source. No gate step needs it.
9. Picture tests and ktlint become backlog items. Android Lint and two grep checks hold the look rules now.
10. Morning runs from midnight to noon.
11. The restore refuses to run unless the phone is in airplane mode, and it skips a text or call already there.
12. The December 29 copy's row counts stay in the private store, and so do each phone's install record and copies.
13. A store app is updated only when the command names it, one a run.
14. The pure-black setting leaves the provisioning files. Nothing here changes it on the first phone.
15. The provisioning skill's file for each person becomes that phone's table in the one setup file.
16. No GitHub workflow is added, since the scan's terms can't leave the laptop. Each pull request quotes the gate.
17. The chain runs on the laptop, which has the Android tools and the private store.
18. No task edits `docs/STATUS.md`. Geoff's session keeps it.
19. Do Not Disturb is stated only as what a person hears, by Geoff's redesign of the same day. `check` passes with
    it off, or on with calls from anyone.
20. Geoff limited reader calls, so the guide's two planning readers and its fresh reader didn't run. The session that
    briefed the writer checked the spec instead, and its fixes are in the restore, the gate, and sittings 1, 3, and 6.
21. `update` also installs an app the setup file names and the phone lacks, such as Authenticator, only when its
    certificate is pinned.
22. Restored texts and calls keep their number, date, words, direction, and read mark. Which SIM they came through is
    dropped, since the old phone's SIM numbers mean nothing on this one.
23. Changed after approval, on 2026-12-30. The December 29 backup gets no second copy (Geoff: "You just need the
    laptop. We don't need a second copy."), so `restore-texts` doesn't ask for one. Sitting 1 no longer tests a call, a
    text, or an alarm (Geoff: "I think we can assume that LineageOS works.").
24. Changed after approval, on 2026-12-30 (Geoff: "Yes, change Slauncher's plan to match the drawings."). Slauncher has
    a light and a dark version, on plain backgrounds, and the phone changes between them at sunrise and sunset. More
    gets its large title and wider rows, so eleven names fit where thirteen did. There is one text size, so the checks
    at double size are gone. The picture, "Approved screens", `install`, `check`, and sittings 3 and 4 follow.
25. Changed after approval, on 2026-12-31 (Geoff: "For the swipe up from the home screen, the "more" at the bottom
    should move up and become the "more" at the top of the apps screen."). "More" looks the same in both places (Geoff:
    "need to look the same so that the transition works well"), so the first screen's "More" is now in the serif. The
    swipe replaces the plain fade between the two screens. `more-page` builds it, with a goal item and 30 more minutes.
26. Changed after approval, on 2026-12-31 (Geoff: "The more seems much too prominent now. The older version looks
    better. In this case, the title should draw less attention than the actual apps."). "More" is small, gray, and in
    the sans in both places. This replaces the serif of call 25 and the large title of call 24, for this page only.
    The swipe is unchanged, and so are the goal items. The picture, "Approved screens", and "Swiping up to More" follow.
27. Changed after approval, on 2026-12-31 (Geoff: "This initial round of code sets the standard going forward, so it
    needs to be excellent."). Builders follow `docs/code-rules.md` and `docs/design-rules.md`, and the two screen tasks
    get a code reader. ktlint moves up from the backlog, which replaces its half of call 9. `first-screen` adds it,
    with a goal item, an edit to the gate, and 30 more minutes. The other goal items are unchanged.

## Backlog sweep

Run by `standards:backlog-sweep`'s scoped method. This spec closes `first setup` and `slauncher`. Both sections are
empty, and no On touch item names a path here. `check-backlog --due` printed nothing. Approving this spec approves the
verdict and the four new items of `research`, "What the first task writes".

| Item | Verdict |
| --- | --- |
| #1, Quiet | Keep, under `settings app`. Out of scope here |

## Proposed records

Approval accepts these four, and `ground` writes them as `Accepted`. Their text is in `research`, "Proposed records".
The choices that didn't pass the screen are under "Choices screened out".

| Record | Decision |
| --- | --- |
| 0001 | Package names start with `io.github.glw907.semaphone`, and one release key, used only in a sitting, signs every build that reaches a phone |
| 0002 | A layout reaches Slauncher as the text of the `Settings.Secure` key `semaphone_layout` |
| 0003 | One private `phones.toml` holds the defaults, each phone, and each app |
| 0004 | Nobody is sent to Android's stock Settings. Until our settings app exists, the laptop tool makes each change |

## Tasks

| Task | Parent | Hold | Minutes | Extra reviewers | Model |
| --- | --- | --- | --- | --- | --- |
| `ground` | none | | 85 | | Opus, medium |
| `gate` | `ground` | | 75 | | Opus, medium |
| `guard` | `ground` | | 60 | | Opus, medium |
| `tool-skeleton` | `gate` | `guard` | 90 | | Opus, medium |
| `apps-skeleton` | `gate` | | 60 | | Opus, medium |
| `first-screen` | `apps-skeleton` | | 120 | visual | Opus, medium |
| `more-page` | `first-screen` | | 120 | visual | Opus, medium |
| `copy` | `tool-skeleton` | | 75 | | Opus, medium |
| `restore-texts` | `tool-skeleton` | | 90 | | Opus, medium |
| `install` | `tool-skeleton` | `more-page` | 90 | security | Opus, medium |
| `update` | `install` | `copy`, `restore-texts` | 90 | security | Opus, medium |

The eleven tasks plan 955 minutes. The longest path runs from `ground` through the apps to `update` and plans 640.
The minutes come from dubplate's measured tasks, in `research`, "Minutes", since Semaphone has none.

`guard` changes a hook and a settings file, so its merge waits for Geoff. The five tool tasks wait behind it. The
apps tasks go on meanwhile, one at a time, so only one Gradle build runs at once.

The trial is the walking skeleton that exists: it carries one layout from a file to a drawn screen against a stand-in.
`ground` comes first because the records come before the code. `tool-skeleton` and `apps-skeleton` then rebuild the
trial's path as real code. `gate` rests on the least-proven assumption, so it launches before `guard`.

`standards:diff-reviewer` reads every task. Visual is `standards:visual-verifier`, and security is
`standards:web-auth-security-reviewer`, for the certificate checks and the token.

Outside input is LineageOS source, GitHub's release data, and whatever a phone prints. A task trusts none of it. A
value from the setup file, a copy, or a phone is quoted for the phone's shell with `shlex.quote`, because `adb shell`
joins its arguments into one line that shell reads.

`B` is `$(git merge-base origin/main HEAD)`. Every "Today" below was run on 2026-12-30 at `84507e7`. "No `tool`"
stands for ``error: Project directory `tool` does not exist``, and "no `apps`" for
`cd: apps: No such file or directory`.

| Every task | Command | Today | When it holds |
| --- | --- | --- | --- |
| The gate passes on the head | `bash scripts/gate.sh` | `No such file or directory`, exit 127 | Exit 0, with one `ok` line for each leg, quoted in the pull request body |
| The pull request's text holds no private term | `python3 scripts/scan.py --text BODY`, from `gate` on | `can't open file`, exit 2 | No output, exit 0 |
| The kept files are untouched | `git diff --name-only "$B" -- docs/STATUS.md trial docs/mockups docs/specs` | Nothing | Nothing |

### Task 1: `ground`

Name: ground
Files: `BACKLOG.md`, `CLAUDE.md`, `README.md`, `docs/decisions/**`, `.claude/skills/semaphone-build/**`, `.claude/skills/provisioning-a-phone/**`, `scripts/gate.sh`, `scripts/gate.d/10-backlog.sh`
Parent: none

The documents and Claude's files. The four records are written first. `research`, "What the first task writes",
gives each change to `BACKLOG.md`, `CLAUDE.md`, and `README.md`, and the sections of the new `semaphone-build` skill.
"Searches behind the file list" gives each provisioning line that changes: the Do Not Disturb step goes, the first
phone's exception to the spare-first rule arrives, and the private store is named. `scripts/gate.sh` starts with one
leg, by "The gate and the scan".

| # | Claim | Command | Today | When it holds |
| --- | --- | --- | --- | --- |
| 1 | Each milestone says what done means | `grep -c 'Done when' BACKLOG.md` | `0` | `8` |
| 2 | The backlog holds the four new items and is still valid | `grep -c '^- \[ \] \*\*#' BACKLOG.md`; `check-backlog` | `1`; `ok` | Four more than at `B`; `ok` |
| 3 | The four records are accepted | `grep -c '^Accepted$' docs/decisions/000[1-4]-*.md` | `No such file or directory`, exit 2 | Four lines, each ending `:1` |
| 4 | `CLAUDE.md` drops its two wrong lines | `grep -c -e 'No product code until' -e 'their permissions are granted at install\.' CLAUDE.md` | `2` | `0` |
| 5 | `CLAUDE.md` stays short | `wc -l < CLAUDE.md` | `17` | 25 or fewer |
| 6 | The Do Not Disturb step and check are gone | `grep -rn -e set_dnd -e zen_mode .claude/skills/provisioning-a-phone \| wc -l` | `2` | `0` |
| 7 | Pure black is gone | `grep -rn berry_black .claude/skills/provisioning-a-phone \| wc -l` | `1` | `0` |
| 8 | The test phone's exception is written | `grep -c 'test phone' .claude/skills/provisioning-a-phone/SKILL.md` | `0` | `2` or more |
| 9 | The private store is named | `grep -c 'ask Geoff where' .claude/skills/provisioning-a-phone/SKILL.md` | `1` | `0` |
| 10 | The two new queries are listed | `grep -c 'content://mms-sms/conversations\|content://mms/ID/addr' .claude/skills/provisioning-a-phone/references/backup.md` | `0` | `2`, each marked as not yet run |
| 11 | Reporters are told what to leave out | `grep -c '^## Report a problem' README.md` | `0` | `1` |
| 12 | The build skill exists | `test -f .claude/skills/semaphone-build/SKILL.md` | Exit 1 | Exit 0 |

### Task 2: `gate`

Name: gate
Files: `scripts/scan.py`, `scripts/check-records.sh`, `scripts/tests/**`, `scripts/gate.d/20-records.sh`, `scripts/gate.d/30-scan.sh`, `scripts/gate.d/40-scripts.sh`
Parent: ground

The scan, the record check, and their three gate legs, by `research`, "The gate and the scan". The scan's tests use a
made-up terms file and cover a term in a file, in a commit message, and in `--text`, a term that is never printed,
and a missing terms file.

If the real scan finds a term already on `main`, or the session can't read the terms file, the task stops. It opens
its pull request as a draft that gives each file, line, and term number, and lists the item unmet.

| # | Claim | Command | Today | When it holds |
| --- | --- | --- | --- | --- |
| 1 | The files and commit messages hold no private term | `python3 scripts/scan.py` | `can't open file`, exit 2 | No output, exit 0 |
| 2 | No line ever committed holds a private term | `git log -p --all \| python3 scripts/scan.py --text -` | `can't open file`, exit 2 | No output, exit 0. It runs once, here, and isn't a gate leg |
| 3 | The scan's rules are tested | `python3 -m unittest discover -s scripts/tests` | `ImportError: Start directory is not importable: 'scripts/tests'` | `OK`, with a test for each case named above |
| 4 | The records pass their check | `bash scripts/check-records.sh` | `No such file or directory`, exit 127 | Exit 0 on the four records, and exit 1 on a fixture record of 201 words |
| 5 | The gate has four legs | `ls scripts/gate.d` | `No such file or directory` | `10-backlog.sh`, `20-records.sh`, `30-scan.sh`, `40-scripts.sh` |

### Task 3: `guard`

Name: guard
Files: `.claude/hooks/**`, `.claude/settings.json`, `scripts/gate.d/50-guard.sh`
Parent: ground
Wait: Geoff reads the hook and the settings file, which decide what any session here may do to a phone.

The hook that keeps sessions off phones, by `research`, "The guard's rules". The session loads `claude-infra` and
`update-config`. The settings file holds the hook's registration and nothing else: no allow rule and no other key.
Each row of the rules table has a test, and so does each wrapped form: `bash -c`, `sudo`, and a second command after
`&&`, `;`, or `|`.

| # | Claim | Command | Today | When it holds |
| --- | --- | --- | --- | --- |
| 1 | A task session is refused `adb` | `echo '{"tool_name":"Bash","tool_input":{"command":"adb devices"}}' \| CLAUDE_TASK_SESSION=1 python3 .claude/hooks/phone-guard.py` | `can't open file`, exit 2 | JSON whose `permissionDecision` is `deny`, with a reason |
| 2 | Every rule is tested | `python3 -m unittest discover -s .claude/hooks` | `ImportError: Start directory is not importable: '.claude/hooks'` | `OK`, with a test for each row and each wrapped form |
| 3 | The hook is registered | `grep -c phone-guard .claude/settings.json` | `No such file or directory`, exit 2 | `1` |

### Task 4: `tool-skeleton`

Name: tool-skeleton
Files: `tool/**`, `scripts/gate.d/60-tool.sh`
Parent: gate
Hold: guard

The laptop tool's frame, by `research`, "The laptop tool" and "The setup file's keys": the uv project, the loader,
the `adb` wrapper with its stand-in, every command as a stub, and `check` with its first check. That check is "calls
ring", stated in `research`, "Calls ring", with its four fixtures. The session picks how `check` reads the phone's
state from LineageOS source and writes the choice in `## Decisions`.

| # | Claim | Command | Today | When it holds |
| --- | --- | --- | --- | --- |
| 1 | The tool lists its commands | `uv run --project tool semaphone --help` | No `tool`, exit 2 | It names `check`, `copy`, `restore-texts`, `install`, `back`, and `update` |
| 2 | The loader, the wrapper, and `check` are tested | `uv run --project tool pytest tool/tests -q` | No `tool`, exit 2 | All pass. Tests cover a phone's table overriding the default, an unknown phone refused, every `adb` call carrying `-s EXAMPLE0001`, a refusal under `CLAUDE_TASK_SESSION=1` with no stand-in, and the four "calls ring" fixtures |
| 3 | A command not yet built says so | `uv run --project tool semaphone copy example` | No `tool`, exit 2 | `not built yet`, exit 2 |

### Task 5: `apps-skeleton`

Name: apps-skeleton
Files: `apps/**`, `scripts/gate.d/70-apps.sh`
Parent: gate

The apps project, by `research`, "The apps project": the three modules, the colors and type of "Approved screens" in
`design`, both the light set and the dark one, and a Slauncher that shows the time on the plain background and follows
the phone's light or dark setting. The window follows the "Bars" row. The session loads the `edge-to-edge` skill, and
where it disagrees with `CLAUDE.md`, the project wins.

| # | Claim | Command | Today | When it holds |
| --- | --- | --- | --- | --- |
| 1 | The app builds | `(cd apps && ./gradlew :slauncher:assembleDebug -q)` | No `apps`, exit 1 | Exit 0 |
| 2 | The package name is the settled one | `grep -rn 'io.github.glw907.semaphone' --include=*.kts apps` | `No such file or directory`, exit 2 | The app's ID line, and a `.debug` suffix for the debug build |
| 3 | The look rules are held | `grep -rn 'Color(0x\|Scaffold(' apps/slauncher/src/main` | `No such file or directory` | No hit. `## Decisions` quotes leg 70 failing with a `Color(0x` line added to a screen, and passing with it removed |
| 4 | The unit tests run | `(cd apps && ./gradlew :slauncher:testDebugUnitTest -q)` | No `apps`, exit 1 | Exit 0, with a test of the time's text |

### Task 6: `first-screen`

Name: first-screen
Files: `apps/**`, `scripts/gate.d/70-apps.sh`
Parent: apps-skeleton

Slauncher's first screen, to the first two frames of `docs/mockups/slauncher-screens.png` and the measures of
`research`, "Approved screens". It reads the layout by record 0002 and watches it for changes. A tap on a name opens
the app, and "More" opens an empty page for now, with no movement. The dot's place is drawn, and `more-page` supplies
its state. The unit tests are those "The apps project" names for this screen.

This task first brings the skeleton up to `docs/code-rules.md`, in commits of their own:

- It adds the style check of `research`, "The style check", formats the Kotlin already there, and adds the check to
  `scripts/gate.d/70-apps.sh`. That edit only adds a check.
- It gives the clock an interface and a stand-in.
- It removes every entry of the version list that no module uses.

What this screen and More will share goes in `design`: the tappable row, the press tint, and the "More" title.

| # | Claim | Command | Today | When it holds |
| --- | --- | --- | --- | --- |
| 1 | The screen matches the picture | `(cd apps && android preview render :slauncher --fqn=io.github.glw907.semaphone.slauncher.FirstScreenKt.FirstScreenPreview --output=DIR)` | No `apps`, exit 1 | A picture that `standards:visual-verifier` passes against the first frame |
| 2 | It has a dark version | The same, with `FirstScreenNightPreview` | No `apps`, exit 1 | The verifier passes it against the second frame |
| 3 | The logic is tested | `(cd apps && ./gradlew :slauncher:testDebugUnitTest -q)` | No `apps`, exit 1 | Exit 0, with the tests named above |
| 4 | The gate checks Kotlin style | `(cd apps && ./gradlew -q ktlint)` | No `apps`, exit 1 | Exit 0. `## Decisions` quotes leg 70 failing with a line of 101 columns added, and passing with it removed |

### Task 7: `more-page`

Name: more-page
Files: `apps/slauncher/**`, `apps/design/**`, `apps/phone/**`
Parent: first-screen

The More page, to the third and fourth frames of the picture and the "More" rows of "Approved screens". This task
also adds the listener that reports a missed call or an unread text, and the dot on the first screen. The listener is
a service inside Slauncher, and the laptop tool allows it at install. The unit tests are those "The apps project" names
for this page, and one for which notification sets which app's dot.

It also builds the swipe between the two screens, by `research`, "Swiping up to More". The fifth frame shows it a third
of the way up. `docs/code-rules.md` names the model files for the swipe, the app list, and the listener.

| # | Claim | Command | Today | When it holds |
| --- | --- | --- | --- | --- |
| 1 | Eleven names fit | The render command of `first-screen`, with `MoreScreenKt.MorePreview` | No `apps`, exit 1 | The verifier passes it against the third frame |
| 2 | A long list scrolls and fades | The same, with `MoreLongPreview`, which is dark | No `apps`, exit 1 | The verifier passes it against the fourth frame |
| 3 | The logic is tested | `(cd apps && ./gradlew :slauncher:testDebugUnitTest -q)` | No `apps`, exit 1 | Exit 0, with the tests named above |
| 4 | The listener is declared | `grep -c 'NotificationListenerService' apps/slauncher/src/main/AndroidManifest.xml` | `No such file or directory`, exit 2 | `1` or more |
| 5 | "More" rises unchanged to become the title | The render command, with `MoreScreenKt.MoreRisingPreview` | No `apps`, exit 1 | The verifier passes it against the fifth frame |
| 6 | The swipe's rules are tested | `(cd apps && ./gradlew :slauncher:testDebugUnitTest -q)` | No `apps`, exit 1 | Exit 0, with the tests "Swiping up to More" names |

### Task 8: `copy`

Name: copy
Files: `tool/src/semaphone/copy.py`, `tool/tests/test_copy.py`, `tool/tests/fixtures/copy/**`, `.claude/skills/provisioning-a-phone/references/backup.md`
Parent: tool-skeleton

`copy PHONE`, by `research`, "The laptop copy". The session finds the query for calendar events in source and adds
it to `backup.md`, marked as not yet run.

| # | Claim | Command | Today | When it holds |
| --- | --- | --- | --- | --- |
| 1 | A copy is made and counted | `uv run --project tool pytest tool/tests/test_copy.py -q` | No `tool`, exit 2 | All pass. Tests cover a manifest count for every source, an earlier copy left byte for byte, a failed source named with exit 1, and output that holds no row |
| 2 | The calendar's query is listed | `grep -c -i calendar .claude/skills/provisioning-a-phone/references/backup.md` | `0` | `1` or more |

### Task 9: `restore-texts`

Name: restore-texts
Files: `tool/src/semaphone/restore.py`, `tool/tests/test_restore.py`, `tool/tests/fixtures/restore/**`
Parent: tool-skeleton

`restore-texts PHONE`, with `--dry-run` and `--probe`, by the ten steps of `research`, "Restoring texts and calls".
Every fixture is made up, in the `Row:` form `backup.md` describes. One text holds two lines and an emoji, and
another holds a comma followed by `body=`. A third holds a single quote, a double quote, a `$(...)`, and a backtick.

| # | Claim | Command | Today | When it holds |
| --- | --- | --- | --- | --- |
| 1 | The restore is tested step by step | `uv run --project tool pytest tool/tests/test_restore.py -q` | No `tool`, exit 2 | All pass. Tests cover the three hard texts parsed whole and quoted for the phone's shell, only the listed columns inserted, a `NULL` field left out, a row already on the phone skipped, each refusal of step 1, a mismatch that deletes only rows above the recorded id, the app op put back after a failure, and the marker |
| 2 | A dry run changes nothing | The same file's dry-run test | No `tool`, exit 2 | The stand-in's log holds no `insert`, `delete`, or `appops set` |

### Task 10: `install`

Name: install
Files: `tool/src/semaphone/install.py`, `tool/src/semaphone/check.py`, `tool/tests/test_install.py`, `tool/tests/test_check.py`, `tool/tests/fixtures/install/**`, `.claude/skills/semaphone-build/**`
Parent: tool-skeleton
Hold: more-page

`install PHONE` and `back PHONE`, and the rest of `check`, by `research`, "The laptop tool". The layout's text
follows record 0002. The build skill gains "Install and the way back", which a sitting follows.

| # | Claim | Command | Today | When it holds |
| --- | --- | --- | --- | --- |
| 1 | An install runs its steps in order | `uv run --project tool pytest tool/tests/test_install.py -q` | No `tool`, exit 2 | All pass. Tests cover the eight steps in the stand-in's log, a wrong certificate, a `.debug` package, and a seventh app each refused before any `adb` call, and `back` |
| 2 | `check` covers the install | `uv run --project tool pytest tool/tests/test_check.py -q` | No `tool`, exit 2 | All pass, with a failing fixture for each check |
| 3 | The skill says how | `grep -c '^## Install and the way back' .claude/skills/semaphone-build/SKILL.md` | `No such file or directory`, exit 2 | `1` |

### Task 11: `update`

Name: update
Files: `tool/src/semaphone/update.py`, `tool/tests/test_update.py`, `tool/tests/fixtures/update/**`, `.claude/skills/semaphone-build/**`, `.claude/skills/provisioning-a-phone/SKILL.md`, `.claude/skills/provisioning-a-phone/references/apps.md`, `README.md`
Parent: install
Hold: copy, restore-texts

`update PHONE`, by `research`, "Updating apps". The token never appears on a command line or in output.

This task closes the chain. The build skill gains "Updates". The provisioning skill and `apps.md` point at the tool
for each step it now does, its `cmd uimode night yes` line goes because `install` sets the mode, and `README.md` says
how the tool is run.

| # | Claim | Command | Today | When it holds |
| --- | --- | --- | --- | --- |
| 1 | Updates follow the rules | `uv run --project tool pytest tool/tests/test_update.py -q` | No `tool`, exit 2 | All pass. Tests cover GitHub apps before store apps, a certificate that differs refused, a missing app installed only when its certificate is pinned, a stop at the first failure, no `uninstall` and no `-d` in the stand-in's log, a store app updated only when named, and the new version in the record |
| 2 | No command is still a stub | `grep -rc 'not built yet' tool/src` | `No such file or directory` | Every file prints `:0` |
| 3 | The documents point at the tool | `grep -c 'uv run --project tool semaphone' README.md .claude/skills/provisioning-a-phone/SKILL.md` | `0`; `0` | `1` or more in each |
| 4 | The skill covers updates | `grep -c '^## Updates' .claude/skills/semaphone-build/SKILL.md` | `No such file or directory`, exit 2 | `1` |

## Launching the chain

Start conditions:

1. This spec is approved and on `main`, and the main checkout is on `main`, clean, and level with `origin/main`.
2. Sitting 1 has written the terms file: `test -s ~/Backups/semaphone/scan-terms.txt` exits 0.
3. The chain's tab is on the laptop, and `claude-worktree-busy` on the main checkout names no other session.
4. The usage reading is under 85 percent.

This spec waives glw907/semaphone at launch check 3. The repo has no workflow, so that check has no run to read.

Geoff opens the tab with `claude-as chain --tab docs/specs/2026-12-30-first-milestones.md` and enters this line:

```text
Start the chain for docs/specs/2026-12-30-first-milestones.md by building-from-specs "Chains": run the launch checks and the usage read, under 85 percent of the weekly usage, then arm `/loop 15m Run one chain tick for docs/specs/2026-12-30-first-milestones.md, by building-from-specs "Chains".`
```

The chain stops once, at `guard`. Sitting 2 can follow as soon as `ground` has merged.
