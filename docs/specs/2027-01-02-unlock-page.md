# Spec: the unlock page

Initiative: none. No Semaphone record exists in `~/Projects/initiatives`.
Status: approved 2027-01-02 (Geoff: "I approve.")
Merge rule: deviation

## Intent

Geoff, 2027-01-02: "Can we control the unlock interface on the phone so it can be consistant with the rest of the
semaphone interface?" Of the keys he said: "We need both excellent usablity and excellent design." Of an early drawing:
"something still seems off about the design. It looks unfinished somehow". And of what we learn: "We also need to make
sure that we're codifying good usability principles in the component library as we discover them."

Goals:

- LineageOS's PIN page looks like [the drawing](../mockups/unlock-page.png), in light and dark and with
  [Larger text](../mockups/unlock-page-large.png), drawn by `docs/mockups/draw/unlock.py`.
- One command turns it on and one turns it off.
- After a LineageOS update, a command names everything of LineageOS's that we replace and that changed.

Non-goals: the pattern and password pages, other languages than US English, the lock screen itself, and how a PIN or
finger is checked, how the page moves, or who can unlock.

It is a failure if anyone is ever kept out of their phone.

`research` below is `docs/specs/2027-01-02-unlock-page-research.md`. **No phone has run any of this.** The overlay was
built on the laptop, and LineageOS's own layout code placed it there.

## What a person meets

| When | What happens | Whose |
| --- | --- | --- |
| The PIN is asked for | A plain page in our background. "Enter your PIN" in the serif at 48, centered. A line 2 thick, 36 in from each side, in `faintText`. Dots show above it | Geoff. Claude chose the line's color |
| The keys | Serif digits at 44 from 292 down, with no circles. "Undo", 0, and "Enter" in the last row. A key tints while pressed | Geoff |
| Emergency | Alone at 788, centered, in the serif at 28, in the main text color | Geoff |
| A wrong PIN | "Wrong PIN". LineageOS's keys shrink in a quick wave, which a theme can't stop | Geoff |
| Too many wrong PINs | The time left is the title, "59 seconds". The note is "Too many tries. Wait to try again." The keys do nothing, and they don't look dimmed | Claude |
| Too many tries with a finger, or a restart | The title stays, and the note says "Too many tries with a finger." or "The phone was restarted." | Claude |
| Any other message LineageOS has here | Our words, listed in `research`, "Words". None invites a finger | Claude |
| A screen reader is on | It says "Undo" and "Enter" | Claude |
| Larger text | The note grows, and the line moves down for it. The title, digits, Undo, Enter, and Emergency keep their size, and no key moves | Claude |
| An app asks for the PIN | LineageOS's own page, with our "Undo" and "Enter" on its round buttons | Comes with it |
| The panel is pulled down | It is our plain background, not a blur. A theme can't change one without the other | **For Geoff to see** |

Three things differ from the drawing. The title is 57.5 down, not 54, because the status bar is there. The note sits
about 14 lower. A failure stays in the text color and not ochre, because LineageOS's code colors it.

## Approaches

1. Leave LineageOS's page alone, with only our colors and fonts. This is the plainest. It keeps the circles and the
   filled Emergency button, so it isn't "consistant".
2. **A second overlay, which replaces that page's resources. This is the pick.** LineageOS's code still runs the page.
3. Patch SystemUI, the program that draws it. That would be redone at each LineageOS update, and SystemUI also runs
   the panel and the notifications.

## How it is built

`apps/unlock` is an overlay for `com.android.systemui`. The theme's target is `android`, and an overlay has one target.
The add-on puts it in `/product/overlay`, where LineageOS lets it replace any resource. It stays off until a command
turns it on, and then outlasts restarts. Light and dark follow the phone.

Three parts of the page come from elsewhere:

| What | Where it changes | What else changes |
| --- | --- | --- |
| The serif | The add-on's `font-edit.sh`, for three more font names | LineageOS's Settings titles, music controls, and installer get the serif |
| Emergency's color | The theme's `secondary_container` pair becomes panel with main text | A few chosen items in LineageOS lose their wisteria |
| The background | The theme's `shade_panel_fg` | The pull-down panel |

These come with the add-on, whether the unlock page is on or off.

## When it goes wrong

| What goes wrong | What happens | Limit |
| --- | --- | --- |
| The overlay is missing or off | LineageOS's own page, readable in our colors | 0 steps to recover |
| An update renames something we replace | LineageOS skips that one value. The page works and looks partly like theirs | `scripts/unlock_names.py` names it |
| A LineageOS update restarts into an overlay nobody has checked | Any row of this table could follow | `off` before each update. After it, on the cable: the names check, `on`, and a look |
| An update turns on LineageOS's newer version of this page | Most of ours is ignored, and theirs shows. The names check can't see this | A look at the page after each update |
| A value LineageOS's code can't use | SystemUI crashes, and the screen goes black again and again. A wrong kind of picture, a missing attribute, or a badly formed countdown string does this, and the tests refuse all three | 5 crashes in 1 minute count as a loop |
| The screen can't be used, and the phone trusts the laptop | `semaphone unlock-page PHONE off`. It works while the phone is locked | 1 command. The phone forgets a laptop 7 days after it last connected |
| Light and dark switch while the page shows | Emergency keeps its old color and almost disappears. It still works, and opening the page again cures it | Until the page is next opened |
| The laptop isn't let in | Recovery needs no unlock. The add-on's removal zip goes in there, and then, if needed, LineageOS's own build. Data stays | 2 zips |
| No laptop is near | Nothing turns it off. The keys are LineageOS's own, in the usual places | Never turned on without the cable |
| Recovery offers "Factory data reset" | Nobody chooses it | 0 wipes |
| The gate runs out of memory | One more run, then the session reports #23's trigger | 15 minutes |

At the component library's 1.1 to 2.6 points a task, both tasks use 2 to 5 points of the weekly limit, and none of
Fable's.

## Sitting

It wipes nothing. It is never within a day of a LineageOS update.

| Sitting | What happens | Merged first | It worked when | Geoff's part |
| --- | --- | --- | --- | --- |
| 15, on the first phone, on the cable throughout | 1. Run `scripts/unlock_names.py`. 2. Build and send the add-on by `semaphone-build`, "The add-on". 3. Look at LineageOS's page with ours still off, and record whether it unlocks without Enter. 4. `unlock-page PHONE on`, restart, and unlock. 5. Switch light and dark, once with the PIN page open, and look at Emergency. Try Larger text. 6. Unlock once with the right PIN. Then type five different wrong PINs of full length within five minutes, never a sixth. Wait, then type the right PIN slowly. 7. Open Emergency and go back without calling. 8. Open the panel, an app's PIN page, and a screen reader. 9. `off`, then `on`. 10. Geoff and the phone's owner each unlock it several times with one hand | Both tasks, and sitting 10 has passed | `check PHONE --addon` passes, the page matches the drawing, both reach every key and Emergency, and Geoff accepts the panel | Starts recovery, gives a yes for each step, and types the PINs |

**The way back,** in order: `unlock-page PHONE off`, the removal zip, LineageOS's own build.

## Run rules

The run rules of `docs/specs/2027-01-01-component-library.md` hold here.

| Cause | Rule |
| --- | --- |
| A phone | No task session runs `adb` |
| A value, a name, or a word | It comes from `research`. A session that needs more reads LineageOS's source and never guesses |
| LineageOS's layout files | No copy goes in this repo |
| Files no task edits | `docs/STATUS.md`, `trial/**`, `docs/specs/**`, `docs/mockups/**`, `CLAUDE.md`, `BACKLOG.md`, and Google's skills |

## Sources

All of LineageOS's source was read at `5aa1254b8`, and none of it was run on a phone.

| Mechanism | Kind | Source |
| --- | --- | --- |
| An overlay on the product partition replaces any resource when its target lists none | Documented in LineageOS's source | `ResourceMapping.cpp`, `CheckOverlayable`. The built SystemUI lists none (run) |
| A missing name is skipped | Documented in LineageOS's source | `ResourceMapping::FromContainers` |
| An overlay starts off | Documented in LineageOS's source | `OverlayConfig.java` |
| An overlay replaces a whole style | Documented in LineageOS's source, with no example in LineageOS's own overlays | `AssetManager2.cpp:1249-1340` |
| The older version of the page runs | Documented | The flags in a LineageOS 24 build (run) |
| The three font names | Assembled from documented pieces | `BouncerMessageView.kt:51`, `NumPadKey.java:135-137`, `EmergencyButton.java:78` |
| Undo and Enter as pictures of words | Invented | `NumPadButton.java:142` casts them to a `<vector>` unless a flag is on, so they stay one |
| The names check | Invented | A trial found `55 names, 0 wrong`, and all 4 faults put in a copy (run) |
| The ways back | Documented | `UsbDeviceManager.java:2119-2132`, and `semaphone-build`, "The ways back" |

## Assumptions

| Assumption | Proof | Rests on it |
| --- | --- | --- |
| LineageOS applies our four styles | Read in the source. **The least proven.** Sitting 15. The fallback is to drop the style, which leaves LineageOS's sizes and its filled Emergency button. That button also cures the light and dark fault | `overlay` |
| The page lands where the drawing has it | Run on the laptop: each key and Emergency within 1 | `overlay` |
| The phone's build is `userdebug`, so crashes lead to no reset prompt | Run on the Pixel 8's build. `on` checks the phone's | `addon` |
| The theme and add-on install and work | None yet. Sittings 7 to 10 | Sitting 15 |

## Files

Each search ran on 2027-01-02 on `main` at `cdaecae`, outside `docs/specs`.

| Search | Hits | What becomes of them |
| --- | --- | --- |
| `git grep -l SemaphoneUnlock` | 0 | `addon` brings it |
| `git grep -l SemaphoneTheme` | 14: the two add-on scripts and their 3 tests, `addon.py`, its test and 5 fixtures, the build skill, and `docs/phone-software-notes.md` | `addon` adds the second overlay beside each |
| `git grep -lE '_pack_theme\|theme_is_there\|colors_are_ours' -- tool` | 3 | `addon` edits `addon.py`, `addon_phone.py`, and their tests |
| `grep -n 'secondary_container' apps/theme/src/main/res/values/colors.xml` | 4 | `overlay` changes all four |
| `grep -n 'shapes and layout stay' docs/design-rules.md` | 1 | `overlay` adds the exception |

The denials log has two entries for this repo, and no command here is like either.

## Calls Claude made

Each is Geoff's to change.

1. Every row marked "Claude" in "What a person meets", with the words in `research`.
2. The three side effects in "How it is built". Without the color change, Emergency would be invisible or keep its
   filled button.
3. The line has the color and thickness of our shared PIN page's. It is 4 shorter at each end, because a margin in
   LineageOS's layout fixes its width. The drawing Geoff picked had slightly fainter grays, and it is redrawn.
4. The add-on always carries the overlay, and only `unlock-page PHONE on` turns it on. Setup never does.
5. `on` refuses a phone that isn't in US English, or that blocks USB while locked.
6. `off` comes before each LineageOS update. The names check is run after it and isn't part of the gate, because
   LineageOS's source is outside this repo.
7. The milestone `unlock page`, after `phone app`. Done when: sitting 15 has passed, and the first phone is unlocked
   each day with our page.

## Backlog sweep

`check-backlog --due` printed nothing on 2027-01-02. The planning session adds the milestone.

| Item | Verdict |
| --- | --- |
| #22, when `addon_phone.py` is touched | Keep. The change isn't this work |
| #14, holding the phone upright | Keep. LineageOS's unlock page is upright by default |
| #18, AndroidX apps in the add-on | Keep |
| #23, Gradle's memory | Keep. Named in "When it goes wrong" |

## Proposed record

0018: an overlay restyles the unlock page, and it starts off. `overlay` writes it as `Accepted`, from `research`.

## Tasks

| Task | Parent | Minutes | Extra reviewers | Model |
| --- | --- | --- | --- | --- |
| `overlay` | none | 80 |  | Opus, medium |
| `addon` | `overlay` | 80 | `standards:web-auth-security-reviewer` | Opus, medium |

`standards:diff-reviewer` reads both. The goal's time clause is twice a task's minutes. The build skill has no close
checklist, so `addon` carries none. The only outside input is what a phone prints, and it is trusted only to match a
fixed pattern.

`B` is `$(git merge-base origin/main HEAD)`. Every "Today" was run on 2027-01-02 at `cdaecae`, unless marked.

| Every task | Command | Today | When it holds |
| --- | --- | --- | --- |
| The gate passes | `bash scripts/gate.sh` | Not run | Exit 0, with one `ok` line for each leg, quoted in the pull request body |
| The pull request's text holds no private term | `python3 scripts/scan.py --text FILE` | No output, exit 0, on this spec | The same |
| The kept files are untouched | `git diff --name-only "$B" -- docs/STATUS.md trial docs/specs docs/mockups CLAUDE.md BACKLOG.md` | Nothing | Nothing |

### Task 1: `overlay`

Name: overlay
Files: `apps/unlock/**`, `apps/settings.gradle.kts`, `apps/theme/**`, `apps/design/build.gradle.kts`, `apps/design/src/test/**/theme/**`, `scripts/unlock*`, `scripts/tests/test_unlock_names.py`, `tool/fonts/**`, `tool/tests/test_unlock_words.py`, `docs/decisions/0018-*`, `docs/design-rules.md`
Parent: none

Build the overlay from `research`, "Every value the overlay sets". `ThemeTest` learns the new pair and the two new
files, and loses no check.

`docs/design-rules.md` gains three allowed differences: this page's layout is ours, its title is centered because
LineageOS centers the dots and Emergency, and a failure here is in the text color, not ochre. It gains the drawing under "Pages already drawn", and one rule: a PIN page's
title says what to do or what went wrong, a note says why, and neither moves a key. The keypad's height, the line, and
the space around Emergency are already rules.

| # | Claim | Command | Today | When it holds |
| --- | --- | --- | --- | --- |
| 1 | The record is there | `ls docs/decisions/0018-*.md && bash scripts/check-records.sh` | No such file, exit 2 | One path, exit 0 |
| 2 | Each value is right, and none can crash the page | `(cd apps && ./gradlew -q :design:testDebugUnitTest --tests '*.UnlockTest')` | "No tests found", exit 1 | Exit 0. Each color is the one in `Colors`, light and night. Each word picture is a `<vector>`, the key background a `<selector>`, and the line a `<layer-list>`. Each style has every attribute `research` lists. Every string equals the one in `research`, the five countdown strings format with a `count` of 1 and 2, and every `pathData` parses |
| 3 | The theme's new colors are ours | `(cd apps && ./gradlew -q :design:testDebugUnitTest --tests '*.ThemeTest')` | Exit 0, on the old pair | Exit 0, on the new pair and `shade_panel_fg` |
| 4 | The release file keeps its pictures | `(cd apps && ./gradlew -q :unlock:assembleRelease) && "$ANDROID_HOME"/build-tools/37.0.0/aapt2 dump resources apps/unlock/build/outputs/apk/release/unlock-release-unsigned.apk \| grep -c drawable/pin_bouncer_` | "project 'unlock' not found", exit 1 | `3` |
| 5 | Each name we replace is in LineageOS | `python3 scripts/unlock_names.py` | No such file, exit 2 | Exit 0, with `55 names, 0 wrong` |
| 6 | That check finds each fault | `python3 -m unittest discover -s scripts/tests -p test_unlock_names.py` | `Ran 0 tests`, exit 5 | Exit 0, on made-up files: a name gone, a type changed, a better qualifier, `shade_panel_fg` gone, a changed file, no source. A session may read a changed file, run `--accept`, and say so in the pull request. If the change alters a value in `research`, it stops and reports |
| 7 | The words are drawn from our font, and every title fits | `uv run --locked --project tool pytest tool/tests -q -k unlock_words` | `389 deselected`, exit 5 | Exit 0. The pictures match a fresh drawing, and each title is under 375 wide at 48 |
| 8 | The rules carry the page | `grep -c unlock-page.png docs/design-rules.md` | `0` | 1 or more. The reviewer reads the three differences and the rule |

### Task 2: `addon`

Name: addon
Files: `addon/**`, `tool/src/semaphone/addon.py`, `tool/src/semaphone/addon_phone.py`, `tool/src/semaphone/unlock_page.py`, `tool/src/semaphone/cli.py`, `tool/tests/**`, `.claude/skills/semaphone-build/SKILL.md`, `docs/phone-software-notes.md`
Parent: overlay

`addon build` needs `--unlock FILE`, as it needs `--theme`. The new command is `semaphone unlock-page PHONE on|off`.
`off` checks nothing first, so nothing can stop it. The skill's "The add-on" gains the build, the command, sitting 15,
`off` before each update, and the names check, `on`, and a look after it.

| # | Claim | Command | Today | When it holds |
| --- | --- | --- | --- | --- |
| 1 | Installing, updating, and removing carry both overlays, and the serif reaches the page | `python3 -m unittest discover -s addon/tests -k unlock` | `Ran 0 tests`, exit 5 | Exit 0. The three font names in `research` turn to Mincho, and no other line changes |
| 2 | The build refuses a bad file | `uv run --locked --project tool pytest tool/tests/test_addon.py -q -k unlock` | All deselected, exit 5 | Exit 0. It refuses none, another package, an unsigned file, and one without `pin_bouncer_confirm` |
| 3 | `on` and `off` do only what they should | `uv run --locked --project tool pytest tool/tests -q -k unlock_page` | `389 deselected`, exit 5 | Exit 0. `on` refuses a missing overlay, a theme that is off or has the old pair, a build that isn't `userdebug`, a `trust_restrict_usb` that isn't 0, and a language other than `en-US`, read from `persist.sys.locale`, or from `ro.product.locale` when that is empty. It reads back `num_pad_key_width` as `104.0dip`, turns the overlay off again if that fails, and says to restart on the cable. `off` runs with none of those checks |
| 4 | `check --addon` knows the overlay | `uv run --locked --project tool pytest tool/tests/test_addon_phone.py -q -k unlock` | All deselected, exit 5 | Exit 0. It fails when the file is missing, when the overlay is on and doesn't answer, or when the phone's font file lacks one of the three Mincho names. It passes when the overlay is off |
| 5 | The command is there | `uv run --project tool semaphone unlock-page --help` | "invalid choice", exit 2 | Exit 0 |
| 6 | The skill has the steps | `grep -c unlock-page .claude/skills/semaphone-build/SKILL.md` | `0` | 3 or more |

## Launching the chain

Start conditions:

1. This spec is approved and on `main`, with its research and both drawings.
2. The component library's `close` has merged. Its last tasks edit the theme, `apps/settings.gradle.kts`, and the design
   rules.
3. The main checkout is on `main`, clean, and level with `origin/main`, and `claude-worktree-busy` names no session.
4. Usage is under 85 percent. On 2027-01-02 it was 14.

The Phone chain may still be running. Its `setup` and `close` share `tool/tests/**` and the build skill with `addon`, so
whichever merges second takes in `main` first.

This spec waives glw907/semaphone at launch check 3. The repo has no workflow, so that check has no run to read.

Geoff opens the tab with `claude-as chain --tab docs/specs/2027-01-02-unlock-page.md` and enters this line:

```text
Start the chain for docs/specs/2027-01-02-unlock-page.md by building-from-specs "Chains": run the launch checks
and the usage read, under 85 percent of the weekly usage, then arm `/loop 15m Run one chain tick for
docs/specs/2027-01-02-unlock-page.md, by building-from-specs "Chains".`
```
