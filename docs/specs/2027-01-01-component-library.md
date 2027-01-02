# Spec: the component library

Initiative: none. No Semaphone record exists in `~/Projects/initiatives`.
Status: approved 2027-01-01 (Geoff: "approved.")
Merge rule: deviation

## Intent

Geoff, 2026-12-31: "We need something complete, kind of like what DaisyUI is in a web-context." "So that agents have a
clear library of UI components to reach for, and so that we're able to update/style everthing at once." "Since agents
tend to follow patterns that they see, our library should include examples that are exemplars of Google's Android coding
standards." "We also need to make sure that animations and transitions are consistant." On 2027-01-01: "All apps
(includign the ones we just built) should use Navigation 3." "And going forward, the theme should be part of a standard
semaphone." "We should be looking to find holes or weaknesses in the library to improve every time we use it to build
something." Asked whether our extended Zen Kaku should be the typeface of our pages and the default on every Semaphone:
"Yes". Asked, after three reviews, whether to go ahead with repairs to it and Nunito Sans as the fallback: "Yes."

The chain builds the seven things he agreed to, the theme, and the typefaces. It works in two halves with a phone
sitting between them, so that what feels wrong is fixed before the second half copies it:

1. A Kotlin part in `apps/design` for each row of "Components" in `docs/design-rules.md`, with every color, size, and
   time in one place, at both text sizes.
2. A catalog app, for developers, that shows every part, and can switch each page between both color sets and both text
   sizes.
3. A small example app to copy.
4. A skill for building a screen, and `CONTRIBUTING.md`.
5. A gate check that refuses app code that goes around the parts.
6. Slauncher's first screen and More, Quiet, and "Report a problem" rebuilt from the parts, on Navigation 3.
7. The fade between apps (#28), and FUTO Keyboard's look (#27), which comes from the theme below. Both are tried at a
   sitting.
8. A theme that gives LineageOS's own screens, and the apps that take their colors from it, our colors in light and
   dark. Every Semaphone has it: the add-on can't be built or installed without it, setup turns it on, and `check
   --addon` fails when it is missing, off, or covered.
9. Our builds of Zen Kaku and Shippori Mincho, with the accented letters they lack. Zen Kaku is also the phone's default
   typeface, so the keyboard and other people's apps use it where they name none.

The evidence is in `docs/specs/2027-01-01-component-library-research.md` (`research`). Where it and this text differ,
this text wins. Its section "The parts" is the table every parts task builds from.

Non-goals: the Phone app and every other new app; showing over the lock screen, waking the screen, and reading the
ear sensor, which belong to the Phone app's spec; real telephony, alarms, messages, or photos behind any part;
the camera's live picture and the calculator's arithmetic; the settings app's "Larger text" line; the Quiet view models'
logic (#25, #24); a move to SDK 37.1; a published copy of the library; a laptop tool command for the catalog; the shapes
and layout of LineageOS's screens, and apps with fixed colors; theme files written for FUTO Keyboard, unless sitting 10
shows that it needs them; an italic.

The work fails if:

- App code that draws with colors, sizes, type, or layout from outside the parts can pass the gate.
- A color or size changed in `apps/design` leaves some app's saved pictures unchanged.
- A state in "The parts" has no picture, or a behavior there has no test.
- Back does the wrong thing at an app's first page, or shows the first screen after Quiet was opened from the pull-down
  panel.
- "Report a problem" keeps words that the app that opened it sent along.
- A Semaphone can be set up without the theme, and nothing says so.
- A task needs a phone or a person to finish.

### Android words used here

- An activity is one window of an app that LineageOS can start. A task is the pile of activities that Back walks
  through, and its affinity is the name LineageOS uses to pick the pile.
- Navigation 3 is Google's library for moving between pages inside one activity. It keeps the pages as a list, the
  stack.
- The BOM is Google's list of Compose versions that work together.
- Robolectric runs Android code on the laptop, and Roborazzi saves what a page draws there as a picture.
- A ViewModel holds a page's state while the page is rebuilt.
- An overlay is a package with no code that replaces another package's colors. LineageOS's black theme is one.

## Task sessions and sittings

A task session has no phone, no secret, and nobody to ask, as in the earlier specs. A sitting is Geoff at the laptop
with the first phone on the cable. Its session follows the `semaphone-build` skill and asks before each step that
changes the phone. No sitting wipes anything. Sittings 1 to 9 belong to the earlier specs.

| Sitting | What happens | Merged first | It worked when | The way back | Geoff's part |
| --- | --- | --- | --- | --- | --- |
| 10 | First the add-on with the theme, by `semaphone-build`, "The add-on". If sitting 7 hasn't run, it runs here, whole. The theme is turned on by `provisioning-a-phone`, and looked at in the panel, Settings, Phone, and Messages. The phone is restarted, light and dark are changed by hand, and `check --addon` runs after each. Then Slauncher's release build is signed and installed, and the report app after it, by "Signing a release", "Install and the way back", and "The report app". The catalog's debug build goes on over the cable, and More lists it while it is there. In order: Quiet from the panel's switch with another app in front, then Back. Quiet from the first screen, then Back. "Morning starts" open, then the panel's switch again. Recent apps. A slow Back swipe on "Morning starts", for its preview. An app opened from the first screen and one from More, and the way back from each, for the fade. In the catalog, each group there so far with "Dark" and "Larger text" turned on its "Look" page, and by hand: a list stopping and starting, the tint, and the pull of More. The phone's text size set larger over the cable, with its old value printed first, then Slauncher and the report app looked at, then the value put back. FUTO Keyboard on its built-in theme that follows light and dark, borders off, and its letters in our typeface. In the apps used every day, small gray print, a £ price, a + phone number, a hyphenated line, and words cut off. A web page beside an app. The report page with the keyboard open. Last, the catalog is uninstalled | The first half: every task before `keys` | `check --addon` passes after the restart and after each change of light and dark. Back from Quiet shows the app that was in front when Quiet came from the panel, and the first screen when it came from there. The second tap on the switch shows Quiet. Recent apps lists neither Slauncher nor Quiet. An app opens with the 150 ms fade on its plain color. "Send" sits just above the keyboard. `check` passes. Geoff accepts the theme, the keyboard, the default typeface, and the things tried by hand, or names what is wrong | `back`, by "Install and the way back", or `install` with the build from before. The theme goes off with the one command beside the one that turned it on, and the removal zip takes it away. The default typeface goes back to Roboto with an add-on built without that one family. The report app's earlier build is installed again. The catalog is uninstalled. The text size goes back to its printed value. The keyboard goes back to the theme it had. A fix is a direct change to `main` | Plug the phone in, start recovery, give a yes for each step, try each thing by hand, and say what feels wrong |
| 11 | The catalog's debug build goes on again. In each group of the second half, with "Dark" and "Larger text" turned on its "Look" page, by hand: the first second of a ringing page, Answer and Decline unlocked, the slide and the second tap locked, the keypad's letters, the months, a conversation with the keyboard open, and the grid of pictures. Slauncher and the report app are signed and installed again. Last, the catalog is uninstalled | Every task | `check` passes, and Geoff accepts each group or names what is wrong | As sitting 10 | Plug the phone in, give a yes for each step, and try each thing by hand |

Sitting 10 closes #27 and #28, and sitting 11 closes the milestone. `keys` is the first task of the second half. It may
be built before sitting 10, but its merge waits for Geoff until the sitting has passed, and no later task starts before
that merge. If the theme fails at sitting 10 and the cause isn't found there, it is turned off and the failure is filed,
and the second half goes on.

Sittings 7 to 9 haven't run. Sitting 10 comes after sitting 9's Quiet checks or in the same sitting, and doesn't repeat
them. If sitting 9 runs after the first half, it tries the rebuilt Quiet.

## Approaches

1. The plainest: Material 3's parts with our values in its theme, `NavDisplay` called in each activity, and review to
   keep screens alike. It fails two stated requirements. The project's rule is "Screens use our `Page`, colors, and
   type, not Material's `Scaffold` or theme", and Geoff asked that "style updates impact all of them at once". Review
   can't hold either when agents write the screens.
2. Chosen: a design system built here, which Google documents as the way to work without Material (`research`, "Google's
   guides"). The parts live in `apps/design`, a catalog app shows them, and the gate refuses other Compose names in app
   code. Google's sample, Now in Android, has the same three pieces. Ours differs in one: the refusal is a Python script
   with a list of allowed names, where the sample has an Android Lint module. A Lint module is a Gradle module with its
   own API and tests, and a list of names needs neither.
3. A published library in a separate repo. Nothing outside this repo needs it yet.
4. One activity for all of Slauncher. Quiet is also opened from the pull-down panel, and Back must return to the app
   under the panel. The home activity is `singleTask`, so a page inside it would go back to the first screen.
5. For the theme, LineageOS's color setting alone. It takes one starting color for backgrounds and controls together, so
   it can't give warm backgrounds with wisteria controls. An overlay can, and LineageOS's own black theme is built the
   same way. Only an add-on or root can put one on the phone, and we have the add-on.

## When it goes wrong

| What goes wrong | What happens | Limit |
| --- | --- | --- |
| A stack is empty | `NavDisplay` throws. `PageStack` never removes the last page | At least 1 page |
| Back at an app's first page | A handler inside `PageStack` calls what the activity passed. With nothing passed, LineageOS finishes the activity | One handler, on only at 1 page |
| LineageOS ends the app while "Morning starts" is open | The saved stack brings both pages back. Slauncher's home and the report app start again at their one page | 2 pages in Quiet's stack |
| An app opens the report page with words attached | They are dropped before any page is made | 0 extras kept |
| Quiet is open from the first screen and the panel's switch is tapped | A second copy opens in Quiet's separate task. The first goes when home next shows | At most 2 copies |
| A part needs a Compose name the list lacks | The gate fails. The look moves into `apps/design` in the same pull request. A name is added to the list only with its reason in `## Decisions` | 6 allowed names today |
| An exemption file names a file that would pass | The check fails, so a list only shrinks | 7 files at the start, 0 at `close` |
| A saved picture changes that a task didn't mean to change | The pictures leg fails. The session looks at the difference and renews only pictures under the task's `Files:`, by `README.md`, "Test the apps" | A group holds at most 12 pictures, or the number in its Done row |
| A color changes by one step in 255 | No picture test sees it. `TokensTest` holds each hex value | 1 step |
| Ink sits off its measure | The group's picture test fails | 0.5 dp. A picture's pixel is 0.38 dp |
| The phone's text size is above 1 | Every page uses the Larger sizes. At 1 or below it uses the normal ones | 2 sets of sizes |
| A list can't hide a half entry at its foot | `lists` stops with that item unmet, by `building-from-specs`, "In place of a question". Every later task waits | One try |
| FUTO Keyboard's built-in theme looks wrong on our colors | Sitting 10 leaves it as it was, and #27 stays open with what was seen. Theme files are then the next step, by `research`, "The keyboard's theme" | 1 try |
| LineageOS puts its generated colors back over ours, after a restart or a change of light and dark | `check --addon` fails and names the color it read. The theme is put on top again with one command. If it doesn't last, the theme is turned off and the cause is looked for | 2 colors read, one in each set |
| An everyday app cuts off words, or is hard to read, in our default typeface | The one family comes out of `font-edit.sh` and out of its test for an edited file, and the add-on goes in again. If small print looks small or pale, Geoff is asked to change to Nunito Sans | 1 family |
| The phone doesn't start after the add-on | The removal zip, then LineageOS's own build, both from recovery (`semaphone-build`, "The ways back") | Nothing of the owner's |
| A letter isn't in our typeface | It comes from Roboto, which LineageOS keeps behind the default | Greek, most Vietnamese, and rarer letters |
| A LineageOS update removes the add-on | `check --addon` fails, as it does today for the test app and the fonts. LineageOS shows its generated colors until the add-on goes in again | 1 run after each update |
| An update adds or drops a color name | A name we lack keeps LineageOS's color. `system-colors.txt` is compared with the new source when LineageOS's version changes | 94 names today |
| LineageOS's black theme is on | It covers our dark colors. `settings.tsv` turns it off, and `check --addon` fails while it covers ours | 1 setting |
| The saved pictures grow | At most 266 files, about 21 MB at today's 78 KB each. A changed color rewrites them all | 266 pictures |
| The gate runs long, or Gradle runs out of memory | The session runs the gate once more. A second memory failure is #23's trigger, and the session reports it | 15 minutes for the whole gate. 2,048 MB for Gradle |
| Four tasks build at once | Each has a separate worktree, and Gradle locks the cache they share | 4 sessions |
| The catalog is left on the phone | Sittings 10 and 11 uninstall it before they end | 0 left |
| A task runs long | Its goal ends at twice its minutes | At most 85 minutes planned |

Spend: about 28 to 64 points of the week's all-model limit for the 25 tasks and their extra readers, scaled from the two
earlier specs (`research`, "Minutes and spend"). The sessions run on Opus and Sonnet, so they use none of Fable's. On
2027-01-01 the week stood at 82 percent for all models and 31 percent for Fable, and it reset that night. The chain
starts after the reset.

## Run rules

The earlier specs' run rules hold here: a phone, private data, a missing program, a product call with no precedent,
writing, an issue's text, the gate, code from other projects, and tasks that share a file. These are added or changed.

| Cause | Rule |
| --- | --- |
| The parts table | A builder adds no public part, parameter, or state that `research`, "The parts", lacks. Where the table is wrong, the session builds the better answer and says so in `## Decisions` |
| What using the parts teaches | Every task that builds from parts an earlier task made, `report`, `home`, `quiet`, and `example` first of all, follows `docs/code-rules.md`, "Improving the parts". A small fix goes in the part, by "The parts table", when no task building beside it lists that part's files. Anything else is listed under `## Findings outside the task`, naming the part and the page that needed it, and the closeout files it in the backlog, tagged `#parts`. Until then the page uses the nearest part as it is. One commit carries the `Parts:` line, which the gate asks for, and the review brief names that section |
| A part | It takes no color, size, or text style. Its sizes come from "Measures" and "Larger text" in `docs/design-rules.md`, and the drawing named in the task settles a number the rules don't give. Its words for a screen reader follow "Access" |
| Made-up data | Every name, number, and message in the catalog, the example, a preview, and a test is made up. Phone numbers use 555. No part reads a contact, a call, a message, or a file |
| Pictures | A task saves pictures only under the paths of its `Files:` line. The session opens each picture it saves. The visual reader compares them with the drawing the task names |
| Review of `stack`, `frames`, and `example`, each of which sets a pattern | One more fresh reader, `general-purpose` on Opus at high, gets the branch, `docs/code-rules.md`, and the model files. It reports where the code falls short, and the session fixes that before the pull request is ready |
| A page's key | It is a `@Serializable` object or class. No key is built from what an intent carries |
| Files no task edits | `docs/STATUS.md`, `trial/**`, `docs/specs/**`, `CLAUDE.md`, and Google's skills in `.claude/skills/`. Only `fonts` edits `docs/mockups/**`. Only `theme` and `close` edit `docs/design-rules.md`, and `theme` only what `research`, "The theme", words. Only `records` and `close` edit `docs/code-rules.md`. Only `records` writes in `docs/decisions/` |
| A new library | Only `stack` adds any to the apps: `navigation3-runtime` and `navigation3-ui` 1.2.2, `lifecycle-viewmodel-navigation3` 2.10.0, Kotlin's serialization plugin at Kotlin's version, and `ui-test-junit4` for tests. `stack` moves the Compose BOM to 2026.09.00 through `standards:dependency-upgrade`. `fonts` adds `fonttools`, `freetype-py`, and `uharfbuzz` to the laptop tool's development group. No task adds Material, Hilt, Coil, or the Styles API |
| A page that gives something back | `PageStack` carries no results. A page that lets a person choose saves the choice where the app keeps it, and the page below reads it again, as "Morning starts" and Quiet do |
| An app opened at a deeper page | The activity builds the whole stack from fixed keys, picked by the intent's action, so Back walks up as if the person had gone there by hand. Nothing the intent carries becomes a key |
| Screen and language | The parts are drawn for a phone 411 dp wide, upright, in English, read left to right. Each app's activities are fixed upright in the manifest. Another width, a phone on its side, or another language needs a decision first |
| LineageOS's names | A color name or a command of LineageOS's comes from `research`, "The theme", which read branch `lineage-24.0`. A session doesn't guess one |
| Tasks at once | Up to four, each in a separate worktree. `Parent:` and `Hold:` keep apart any two that share a file |

## Sources

| Mechanism | Kind | Source |
| --- | --- | --- |
| A stack of pages in one activity, with a ViewModel for each page | Documented | `research`, "Navigation 3". Probes 5 and 6: `PROBE stack after: [QuietKey, MorningKey] models=2` |
| Back at one page through a handler inside `PageStack` | Assembled from documented pieces | Probe 1: `PROBE one page: enabledBefore=false onBack=0`, and with a handler outside, `outer=1 … finishing=false` |
| One fade for forward, Back, and the preview of Back | Documented | Google's page on animating destinations, in `research`, "Navigation 3". Probe 11: both pages are drawn from 48 ms to 208 ms. The preview on a phone is sitting 10's |
| Quiet in a separate task | Documented | Android's "Tasks and the back stack": "If there's an existing task with the same affinity as the new activity, the activity is launched into that task. If not, it begins a new task." On the phone, a stand-in page with its own affinity went back to the calculator (`research`, "Not verified"). The panel's real switch is sitting 10's |
| The allowed-names check with shrinking exemptions | Invented | Probe 15, a prototype on today's apps: `56 lines in 7 files` |
| Two pictures of each catalog page, one light at normal size and one dark at Larger | Documented | Roborazzi, in use today: ten saved pictures pass in the gate |
| Ink measured in a saved picture | Invented | Probe 2: `first-screen-light rows 90-225: left=32.41 right=271.84 top=100.65 bottom=208.93` |
| Larger text read from the phone's text size before the scale is pinned | Assembled from documented pieces | `Page.kt` pins `fontScale = 1f` today. Probe 9: `PROBE text size: fontScale=1.3` |
| A list that settles on whole entries | Documented | Compose's `rememberSnapFlingBehavior`. Probe 10: `swipe=0.55 first=12 offset=0` |
| A list that shows no half entry at either end | Assembled from documented pieces | Probe 16: `mixed end top=34+0 whole=34..40/41 foot=1614 inked=0..1613` |
| A page that leaves the keyboard's room | Assembled from documented pieces | The `edge-to-edge` skill, "IME": "Add `imePadding` to the content container." No probe. Tests pass the height as a value, and the phone is sitting 10's |
| The fade between apps | Documented in LineageOS's source | The theme replaces the four animations LineageOS plays between apps. `research`, "The fade between apps". None has been on a phone |
| A theme that replaces LineageOS's colors one by one | Documented in LineageOS's source, and used by its black theme | `research`, "The theme". A package with four colors built on the laptop. None has been on a phone |
| The theme stays on top | Assembled from documented pieces | `cmd overlay set-priority PACKAGE highest`, read in LineageOS's source. Whether it lasts through a restart is sitting 10's |
| The keyboard takes its colors from the theme | Documented by FUTO | `research`, "The keyboard's theme". Nothing was run |
| A family named `sans-serif` in the phone's font file replaces the default | Documented in LineageOS's source | `research`, "The typefaces". Not tried on a phone. Sitting 10 does |
| Letters added to a published font, and digits of one width | Assembled from documented pieces | `trial/fonts/`, run on all six files: 109 letters in the sans, 113 in the serif, and one width for 100 pairs of digits |
| One changed color changes every app's pictures | Invented | Probe 7: `Execution failed for task ':report:testDebugUnitTest'` and the same for `:slauncher` |
| A part's taps, spoken words, and Back tested on the laptop | Documented | Compose's test rule. Probe 8: `PROBE part: taps=1 spoken=1 finishing=true` |

## Assumptions

These hold up more than one task.

| Assumption | Proof today | Who rests on it |
| --- | --- | --- |
| A list can hide a half entry at either end, whatever its entries' heights | Probe 16, at rest. In motion the list scrolls as usual. The fade between the two is sitting 10's | `lists`, then every group that holds a list |
| A part can be drawn and tested in the catalog under Robolectric | Probe 8, and today's ten pictures | Every parts task |
| A measure can be read from a saved picture within 0.5 dp | Probe 2 | Every parts task |
| A page drawn at Larger text needs only the second set of sizes | Probe 9 for reading the setting. No part has been drawn at Larger yet | `tokens` and every parts task |
| `PageStack` serves a one-page app and a saved stack alike | Probes 1, 5, and 6 | `stack`, `report`, `home`, `quiet`, `example` |
| The allowed names are enough to write an app's page | Probe 15: `QuietScreen.kt` and `MorningScreen.kt` pass today | `report`, `home`, `quiet`, `example` |
| A page can sit above the keyboard from a height passed in | None on a phone | `typing`, `talk`, `reading` |
| Our overlay stays above LineageOS's three generated ones | None on a phone. The source puts an overlay set to `highest` last, and a later one wins | `theme-addon`, and #27 |
| Our family replaces LineageOS's default typeface | None on a phone. `FontListParser.java` puts a family of the same name in its place | `fonts-addon`, and #27 |
| The gate stays within 15 minutes and Gradle's memory with up to 266 pictures | The pictures leg took 8 seconds today with ten pictures | Every task after `lists` |

## Files

`research`, "Searches behind the file list", gives each search, its count, and which task changes each hit. New folders
are `apps/catalog`, `apps/example`, `apps/theme`, `tool/fonts`, and one package for each group under `apps/design`. Each
parts task owns its group's package, its catalog folder, and its pictures, so no two tasks that run side by side share a
file.

## Commands against the denials log

The log held 24 refusals in the last 30 days, two of them in this repo: one read the private store, and one took a guard
off `PATH`. No task here does either. Tasks run the gate, Gradle in `apps/`, `python3` on the repo's scripts, `git
diff`, `grep`, `ls`, `wc`, `check-backlog`, and `bash scripts/one-color.sh`, which deletes only the temporary folder it
made. No task fetches a program. Gradle and `uv` download only the
libraries of the run rules, and `fonts` downloads the font files that `research` pins by SHA-256.

## Calls Claude made

1. `PageStack` carries a second Back handler, on only at one page, because `NavDisplay` takes no Back there.
2. Slauncher's home and the report app keep a remembered one-page list, and Quiet, the catalog, and the example keep a
   saved stack.
3. The Compose BOM moves to 2026.09.00, because Navigation 3 1.2.2 otherwise pulls in a release candidate of Compose,
   and the newer versions of the BOM need SDK 37.1.
4. The gate's refusal is a Python script and a list of allowed names, with no Lint module.
5. Every app module is checked from the first day, and a file that can't pass yet is named in an exemption list that can
   only shrink.
6. App code may not use a Back handler or `androidx.navigation3.ui`, and may use `ImageBitmap`, so that an app can hand
   a loaded picture to the grid.
7. #19 and #11 are folded into `gate`.
8. The catalog is an app module that holds every part's pictures and behavior tests, and `design` keeps only plain
   tests.
9. The catalog has a "Look" page that turns on "Dark" and "Larger text" whatever the phone says.
10. Larger text means the phone's text size setting above 1, so the settings app's line will write that setting, and
    other apps follow it too.
11. Quiet opened from the first screen stays in the home task, and only Quiet opened from the panel gets the task of its
    own.
12. `TokensTest` holds a copy of the rules' values, so a changed color is changed in the rules, the Kotlin, the XML, and
    the test together.
13. "One changed color" is `scripts/one-color.sh`, run by `close` and by hand, and no gate leg, because it draws every
    picture again.
14. Each page is saved as two pictures, not four: light at normal size, and dark at Larger. Together they show both
    color sets and both sizes. The other two mixes are seen in the catalog by hand. Up to 266 pictures go into the repo.
15. FUTO Keyboard gets no theme files of ours. Its built-in theme takes LineageOS's colors, which the theme makes ours,
    and follows light and dark. A theme file wouldn't follow them. Its letters take the phone's default typeface.
16. `Page` takes the keyboard's height as a value, and a picture leaves the keyboard's room empty.
17. The catalog is on the phone only during sittings 10 and 11.
18. The gate's check comes before the catalog, and tokens before ink. The parts run side by side in lines that keep
    sessions at once to four.
19. `stack`, `frames`, and `example` get the extra reader.
20. `close` removes "What the apps don't match yet" from the design rules and writes `docs/parts.md`, the parts table as
    built, for the skill to point at.
21. The music, photo, and calculator pages need no new part, and the camera's live picture and the calculator's
    arithmetic come with their apps.
22. `records` runs on Sonnet, and every other task on Opus.
23. The first half holds every part that an app of today uses. The second holds the parts whose apps don't exist yet,
    which are the likeliest to change when those apps come.
24. The theme is a module, `apps/theme`, with no code. It is signed with the release key like our apps, and goes in the
    add-on as an ordinary file beside the fonts.
25. The theme carries none of LineageOS's theme categories, because LineageOS turns off any overlay in one that its
    setting doesn't name.
26. The theme sets 92 of LineageOS's 94 named colors, all but the two that stay black, and leaves LineageOS's numbered
    shades to its color setting, which is warm gray. An app that uses a numbered shade gets a near match.
27. There is no italic. Our pages never use one, LineageOS slants the regular letters for other apps, and a set can be
    added later without changing anything else.
28. Other apps and the keyboard get the sans one weight up. LineageOS's screens and our pages keep the lighter ones.
29. The built fonts are committed, and a test reads them. The build script runs by hand, because it downloads.
30. The default `serif` stays LineageOS's, because few apps ask for it.

## Backlog sweep

The milestone is `component library`. The spec's session read each item against the code, and `check-backlog --due`
printed nothing.

| Item | Verdict |
| --- | --- |
| The milestone's done line | Reword, by `records`, to the text in `research`, "Rows the rule files need": a laptop half and a sittings half |
| #27, the keyboard's look | Comes from `theme`, `theme-addon`, and `fonts-addon`. Closes at sitting 10 |
| #28, the fade between apps | Built by `home`. Closes at sitting 10 |
| #19, lint and build every app in the gate | Fold into `gate` |
| #11, a Kotlin line over 100 columns | Fold into `gate`. Its "No comment is over it now" is out of date: 18 lines are |
| #21, Quiet's state off the main thread | Keep. `home` touches `apps/phone` only to open an app with the fade |
| #20, saved Wi-Fi networks counted twice | Keep. `gate` only wraps comments again in `apps/probe` |
| #23, Gradle's memory | Keep. Named in "When it goes wrong" |
| #25 and #24, Quiet's logic | Keep. Out of scope |

## Proposed records

Approval accepts these five, and `records` writes them as `Accepted`. Their text is in `research`, "Proposed records",
with the choices that didn't pass the screen in "Choices screened out".

| Record | Decision |
| --- | --- |
| 0008 | The look is a library of parts, and the gate refuses code that goes around it |
| 0009 | Every app moves between pages with Navigation 3, through one shared part |
| 0010 | Slauncher keeps two activities, and Quiet has a separate task |
| 0011 | Larger text comes from the phone's text size, and sizes reach parts as colors do |
| 0012 | Every Semaphone carries the theme, in the add-on |

## Tasks

| Task | Half | Parent | Hold | Minutes | Extra reviewers | Model |
| --- | --- | --- | --- | --- | --- | --- |
| `records` | first | none |  | 30 |  | Sonnet, medium |
| `gate` | first | `records` |  | 85 |  | Opus, medium |
| `fonts` | first | `records` |  | 80 | visual | Opus, medium |
| `fonts-addon` | first | `fonts` |  | 65 | security | Opus, medium |
| `stack` | first | `gate` | `fonts` | 85 | model | Opus, medium |
| `tokens` | first | `stack` |  | 85 | visual | Opus, medium |
| `theme` | first | `tokens` |  | 60 |  | Opus, medium |
| `theme-addon` | first | `theme` | `fonts-addon` | 80 | security | Opus, medium |
| `ink` | first | `tokens` |  | 85 | visual | Opus, medium |
| `frames` | first | `ink` |  | 80 | visual, model | Opus, medium |
| `lists` | first | `frames` |  | 85 | visual | Opus, medium |
| `choices` | first | `frames` |  | 85 | visual | Opus, medium |
| `typing` | first | `lists` |  | 75 | visual | Opus, medium |
| `report` | first | `typing` |  | 45 | visual, security | Opus, medium |
| `first-screen` | first | `lists` |  | 85 | visual | Opus, medium |
| `home` | first | `first-screen` | `quiet`, `theme` | 70 | visual, security | Opus, medium |
| `quiet` | first | `lists` | `choices` | 70 | visual, security | Opus, medium |
| `example` | first | `choices` | `lists`, `theme` | 75 | visual, model | Opus, medium |
| `keys` | second | `frames` |  | 75 | visual | Opus, medium |
| `calls` | second | `keys` |  | 85 | visual | Opus, medium |
| `month` | second | `keys` |  | 60 | visual | Opus, medium |
| `lines` | second | `keys` |  | 70 | visual | Opus, medium |
| `talk` | second | `keys` | `reading` | 80 | visual | Opus, medium |
| `reading` | second | `keys` |  | 65 | visual | Opus, medium |
| `close` | second | `calls` | `month`, `lines`, `talk`, `reading` | 85 |  | Opus, medium |

The 25 tasks plan 1,845 minutes. The foundations run in series, with `fonts` and `fonts-addon` beside them, and reach
`lists` at 535. Side by side with them, `theme` and `theme-addon` end at 425. `choices` and `keys` start beside `lists`.
`first-screen` to `home`, `quiet`, `example`, and `typing` to `report` then run together, and the first half ends with
`home` at 690. Sitting 10 comes there. Once `keys` merges, `calls`, `month`, `lines`, and `reading` start together,
`talk` follows `reading`, and `close` ends the longest path at 920. Code needs only some of this order: `report` needs
`typing`, `home` needs `first-screen`, `quiet` and `example` need `choices`, `calls` needs `keys`, and `talk` needs the
picture from `reading`. The rest keeps apart tasks that share a file, and keeps the second half behind the sitting.
Geoff approved this order on 2027-01-01 in place of the first one ("yes"). The minutes come from `task-report`, in
`research`, "Minutes and spend". The goal's time clause is twice those minutes.

No task changes a hook, a settings file, or the merge or launch script, so only `keys` waits for Geoff, for sitting 10.
No two tasks that can run side by side share a file. The build skill has no close checklist, so `close` carries none.

`standards:diff-reviewer` reads every task. Visual is `standards:visual-verifier`, which compares the saved pictures
with the drawing the task names. Security is `standards:web-auth-security-reviewer`, for an activity another app can
start, what an intent carries, the report's token, and the scripts that run as
root in recovery. Model is the extra reader of the run rules.

Outside input is Google's pages, a library's source, what an intent carries to the report page or to Quiet,
and what a person types. A task trusts none of it.

A parts task builds its group from `research`, "The parts": the parts, their parameters in that order, and their states.
Its catalog pages show every state. Its picture test saves two pictures of each page with `twoPictures`, and measures
ink in them with `inkBox`. Its other tests hold each part's taps, its Back, and its spoken words.

`B` is `$(git merge-base origin/main HEAD)`. Every "Today" below was run on 2027-01-01 on `main` at `73967a3`, and the
two theme tasks' at `78fe405`, and the two font tasks' at `5aedcef`. "No project" stands for `project 'catalog' not
found in root project 'Semaphone'`, or the same for `example`, with exit 1. "No tests" stands for `No tests found for
given includes`, with exit 1. "No file" stands for `No such file or directory`. A count of pictures holds when it is
even and in the range given. A test command holds when it exits 0 and the pull request body lists a test for each thing
its row names.

| Every task | Command | Today | When it holds |
| --- | --- | --- | --- |
| The gate passes on the head | `bash scripts/gate.sh` | Nine `ok` lines, exit 0 | Exit 0, with one `ok` line for each leg, quoted in the pull request body |
| The pull request's text holds no private term | `python3 scripts/scan.py --text FILE`, where the file holds the body | No output, exit 0 | No output, exit 0 |
| The kept files are untouched | `git diff --name-only "$B" -- docs/STATUS.md trial docs/specs CLAUDE.md` | Nothing | Nothing |
| The drawings are untouched, in every task but `fonts` | `git diff --name-only "$B" -- docs/mockups` | Nothing | Nothing |
| The design rules are untouched, in every task but `theme` and `close` | `git diff --name-only "$B" -- docs/design-rules.md` | Nothing | Nothing |

### Task 1: `records`

Name: records
Files: `docs/decisions/**`, `BACKLOG.md`, `docs/code-rules.md`
Parent: none

The five records are written first, from `research`, "Proposed records". `docs/code-rules.md` gains the rows of "Rows
the rule files need", and no other line of it changes. The milestone's done line in `BACKLOG.md` takes the wording given
there.

| # | Claim | Command | Today | When it holds |
| --- | --- | --- | --- | --- |
| 1 | The five records are accepted | `grep -c '^Accepted$' docs/decisions/0008-*.md docs/decisions/0009-*.md docs/decisions/0010-*.md docs/decisions/0011-*.md docs/decisions/0012-*.md` | No file, exit 2 | Five lines, each ending `:1` |
| 2 | The records keep their form | `bash scripts/check-records.sh` | No output, exit 0, with seven records | The same, with twelve |
| 3 | The done line has its two halves, and the backlog is valid | `grep -c 'On the laptop' BACKLOG.md`; `check-backlog` | `0`; `ok` | `1`; `ok` |
| 4 | The code rules name the shared part | `grep -c 'PageStack' docs/code-rules.md` | `0` | `2` or more |

### Task 2: `gate`

Name: gate
Files: `scripts/check_parts.py`, `scripts/gate.d/72-parts.sh`, `scripts/gate.d/70-apps.sh`, `scripts/tests/**`, `apps/*/parts-exempt.txt`, `apps/probe/src/**`, `apps/slauncher/src/main/kotlin/io/github/glw907/semaphone/slauncher/MoreRules.kt`, `BACKLOG.md`, `BACKLOG-ARCHIVE.md`
Parent: records

The check is built as `research`, "The gate's check", describes it: the allowed names, the refused ones, the exemption
files, and what it misses, which the script's opening comment repeats. An allowed name reached
through an alias passes, and a refused one fails however it is written. `scripts/scan.py` and its test are the model. A
bad file under `scripts/tests/fixtures/parts/` proves each refusal. The first exemption lists are Slauncher's six files
and the report app's one, from probe 15.

`70-apps.sh` then lints and builds every module, which closes #19. It also refuses a Kotlin line over 100 columns, which
closes #11, and the 18 long comment lines are wrapped again with their words unchanged. Both items move to the top of
`BACKLOG-ARCHIVE.md`.

| # | Claim | Command | Today | When it holds |
| --- | --- | --- | --- | --- |
| 1 | A bad file proves each refusal | `python3 -m unittest discover -s scripts/tests -p 'test_check_parts.py'` | `Ran 0 tests`, `NO TESTS RAN`, exit 5 | `OK`, exit 0, with a test for each refused family of names, and for a refused name imported under an alias, written in full in the code, and covered by a `*` import. A test for each way an exemption file can be wrong |
| 2 | Today's apps pass with their exemptions | `python3 scripts/check_parts.py apps` | Can't open the file, exit 2 | No output, exit 0 |
| 3 | The leg runs it | `bash scripts/gate.d/72-parts.sh` | No file, exit 127 | Exit 0 |
| 4 | The exemptions are the seven files | `wc -l apps/slauncher/parts-exempt.txt apps/report/parts-exempt.txt` | No file, `0 total` | `6`, `1`, and `7 total` |
| 5 | The gate lints and builds every app | `grep -c 'lintDebug assembleDebug' scripts/gate.d/70-apps.sh`; `(cd apps && ./gradlew -q lintDebug assembleDebug)` | `0`; exit 0 | `1`; exit 0 |
| 6 | No Kotlin line is over 100 columns, and the leg looks for one | `grep -rn --include='*.kt' '.\{101,\}' apps/*/src \| wc -l`; `grep -c '101,' scripts/gate.d/70-apps.sh` | `18`; `0` | `0`; `1` or more |
| 7 | #19 and #11 are closed | `grep -c -e '\*\*#19\*\*' -e '\*\*#11\*\*' BACKLOG.md`; `check-backlog` | `2`; `ok` | `0`, with both in `BACKLOG-ARCHIVE.md`; `ok` |

### Task 3: `fonts`

Name: fonts
Files: `tool/fonts/**`, `tool/tests/test_fonts.py`, `tool/pyproject.toml`, `tool/uv.lock`, `apps/design/src/main/res/font/**`, `apps/slauncher/src/test/snapshots/**`, `apps/report/src/test/snapshots/**`, `docs/mockups/**`
Parent: records

`tool/fonts/build.py` makes the five files from the originals that `research`, "The typefaces", pins. It downloads them
into a temporary folder, stops on a wrong SHA-256, and with `--check` compares its result with the committed files. The
letter shapes, signs, widths, and line are the prototypes' in `trial/fonts/`, and the code is written again by
`docs/code-rules.md`. The files are `zen_kaku`, `zen_kaku_medium`, `zen_kaku_bold`, `zen_kaku_black`, and
`shippori_mincho`, and their copyright lines stay.

The apps' saved pictures are renewed, and no app code changes. Most of the sans's text moves up by about a tenth of its
size. Notes and the battery move about 4.6 dp, and "Send" on the report page about 8.4 dp, because their lines are
shorter too. The arrow on a settings line stays, about 3 dp low. Quiet's note is 2.4 dp too long and ends in an
ellipsis. `choices` builds both right, `quiet` uses its parts, and no build goes on a phone before `quiet` merges. Lint
warns that the bold and black files are unused. Leave that, because `fonts-addon` packs them for the phone.

The drawings read the same font files. `ink.py` is measured again from them, and the two `@font-face` rules for the sans
in `pieces.py` get `ascent-override:116%`, `descent-override:28.8%`, and `line-gap-override:0%`, so only two pages move,
both at normal size. On "Quiet, off" the note wraps onto a second line and "Morning starts" drops 28. On "Clear
history?" the first paragraph takes a third line and the second drops 36. The PIN page's dots go from
`margin-left:-1.6px` to `-2.5px` in `everyday.py`. Then the pictures are saved again.

| # | Claim | Command | Today | When it holds |
| --- | --- | --- | --- | --- |
| 1 | The built fonts are right | `uv run --locked --project tool pytest -q tool/tests/test_fonts.py` | No file, exit 4 | Exit 0, with a test for each: the added letters, one width for the sans's digits and for each pair of them, its line, the signs' widths, hyphens U+2010 and U+2011, no separate accents in the sans, "AV" still closer than its widths, and every glyph of every file drawn in FreeType and shaped in HarfBuzz |
| 2 | The script makes the committed files | `uv run --locked --project tool python tool/fonts/build.py --check` | No file, exit 2 | Exit 0 |
| 3 | There are five, and small | `ls apps/design/src/main/res/font \| wc -l`; `du -cb apps/design/src/main/res/font/*.ttf \| tail -1` | `3`; `13365708` | `5`; under `300000` |
| 4 | The apps match their new pictures | `(cd apps && ./gradlew -q :slauncher:testDebugUnitTest :report:testDebugUnitTest)` | Exit 0 | Exit 0, and the visual reader finds no change but the ones listed above, the spacing, the l, and the digits |
| 5 | The drawings still fit | `bash docs/mockups/draw/draw.sh` | `normal text: clean` and `large text: clean`, exit 0 | The same |

### Task 4: `fonts-addon`

Name: fonts-addon
Files: `addon/**`, `tool/src/semaphone/addon.py`, `tool/src/semaphone/addon_phone.py`, `tool/tests/test_addon.py`, `tool/tests/test_addon_phone.py`, `tool/tests/test_check.py`, `tool/tests/fixtures/check/**`
Parent: fonts

`font-edit.sh` also adds the `sans-serif` family, with the weights, files, and order that `research` gives. The families
it edits today keep their files. It keeps to what toybox and GNU share. The family goes on new lines just before
`</fonts-modification>`, and a file without that closing tag on a line by itself exits 1. The exits are these:

- 3 means that every known font line names our fonts, and our whole `sans-serif` family is there, once and unchanged.
- 1, with its reason, covers known font lines that all name our fonts without that family, because an earlier add-on
  edited the file. It also covers any other `family`, `family-list`, or `alias` named `sans-serif`, because a second one
  might stop the phone from starting.

An upgrade still works, because both phone scripts start from the original they kept. The lists in `update-binary`,
`60-semaphone.sh`, and `addon.py` grow to five, with the tests, their fixtures, and the names in `font-edit.sh`.
`PAYLOAD_KILOBYTES` stays, and its comment is corrected.

| # | Claim | Command | Today | When it holds |
| --- | --- | --- | --- | --- |
| 1 | The edit adds the default family | `python3 -m unittest discover -s addon/tests -p 'test_font_edit.py'` | `OK`, with nothing on `sans-serif` | `OK`, with a test for each: the family and its five weights are added once, a second run exits 3, and a file an earlier add-on edited, one with any other `sans-serif`, one with ours changed, and one without the closing tag each exit 1 |
| 2 | An upgrade and the way out work | `python3 -m unittest discover -s addon/tests` | `OK`, with three fonts | `OK`, with a test that a phone with the three-font add-on takes the five-font one, and that removal gives back LineageOS's file byte for byte |
| 3 | The tool packs and checks five | `uv run --locked --project tool pytest -q tool/tests` | Exit 0, with three fonts | Exit 0, and `check --addon` fails when any one of the five is missing |

### Task 5: `stack`

Name: stack
Files: `apps/gradle/libs.versions.toml`, `apps/settings.gradle.kts`, `apps/build.gradle.kts`, `apps/design/build.gradle.kts`, `apps/design/src/**/design/stack/**`, `apps/catalog/**`
Parent: gate
Hold: fonts

First the BOM moves, then the libraries of the run rules are added, as probes 4 and 5 did. `PageStack` and
`rememberPageStack` are built as "The parts" gives them. `PageStack` sets the 150 ms fade for forward, Back, and the
preview of Back. At one page a handler inside `PageStack` calls `onBackAtFirst`. With nothing passed, LineageOS
finishes the activity.

The catalog module follows `research`, "How the catalog is laid out": an index of the group names, one stub file for
`tokens` and one for each group, and a debug manifest for the test activity. Its index uses today's `SettingsPage` until
`lists` rebuilds it. No app's saved picture changes.

| # | Claim | Command | Today | When it holds |
| --- | --- | --- | --- | --- |
| 1 | Back, the fade, and the saved stack hold | `(cd apps && ./gradlew -q :catalog:testDebugUnitTest --tests '*PageStackTest')` | No project | Exit 0. At one page with nothing passed, Back finishes the activity. With `onBackAtFirst`, Back calls it once and the activity stays. At two pages Back leaves one. Both pages are drawn 100 ms after the new one first appears and one page 200 ms after, forward and on Back. A saved stack of two pages is the same after `recreate()`. The last page is never removed |
| 2 | The catalog lints and builds | `(cd apps && ./gradlew -q :catalog:lintDebug :catalog:assembleDebug)` | No project | Exit 0 |
| 3 | Navigation 3 is in, at its stable version | `(cd apps && ./gradlew -q :design:dependencies --configuration debugRuntimeClasspath \| grep -c 'navigation3-ui:1.2.2')` | `0` | `1` or more |
| 4 | No release candidate ships | `(cd apps && ./gradlew -q :slauncher:dependencies --configuration debugRuntimeClasspath \| sed 's/[^ ]* -> //' \| grep -c -e '-rc[0-9]')` | `0` | `0` |
| 5 | The apps' pictures are unchanged | `git diff --stat "$B" -- apps/slauncher/src/test/snapshots apps/report/src/test/snapshots` | Nothing | Nothing |
| 6 | The index is drawn, light and dark | `ls apps/catalog/src/test/snapshots/index-*.png \| wc -l` | `0` | `2` |

### Task 6: `tokens`

Name: tokens
Files: `apps/design/src/main/kotlin/io/github/glw907/semaphone/design/*.kt`, `apps/design/src/main/kotlin/io/github/glw907/semaphone/design/stack/PageStack.kt`, `apps/design/build.gradle.kts`, `apps/design/src/test/kotlin/io/github/glw907/semaphone/design/*.kt`, `apps/design/src/main/res/**`, `apps/design/src/testFixtures/**`, `apps/.editorconfig`, `apps/catalog/src/**/catalog/tokens/**`, `apps/catalog/src/test/snapshots/tokens-*.png`
Parent: stack

Built as `research`, "Tokens", gives it: the nine color roles, `Page` with `larger`, `cameraHole`, and `keyboard`,
`LocalSizes`, `Times`, and the flick speed of 500. `PictureTest` gains `twoPictures`. The old parts keep their look, so
no app's picture changes. The catalog's pages show each text color and each pair of sizes as lines of words. The
drawings are `docs/mockups/design-larger-text.png` and `design-at-night.png`. `PageStack` takes its fade from `Times`.
The build file names the XML files that `TokensTest` reads as inputs of the test.

| # | Claim | Command | Today | When it holds |
| --- | --- | --- | --- | --- |
| 1 | The tokens equal the rules | `(cd apps && ./gradlew -q :design:testDebugUnitTest --tests '*TokensTest')` | No tests | Exit 0. The nine roles of both sets equal the values in "Color". `res/values` and `res/values-night` equal the Kotlin colors. The three XML animations' `duration` equals the fade. Both columns of sizes equal the table in "Larger text" |
| 2 | The flick speed is the rule's | `grep -c '125.dp' apps/design/src/main/kotlin/io/github/glw907/semaphone/design/Movement.kt` | `1` | `0` |
| 3 | `Page` reads the phone | `(cd apps && ./gradlew -q :catalog:testDebugUnitTest --tests '*.tokens.*')` | No project | Exit 0. `Page` gives Larger at a text size of 1.3 and the normal sizes at 1. A page given a camera hole and a keyboard height hands both to what it holds, and its foot sits above the keyboard |
| 4 | The new local is allowed | `grep -c 'LocalSizes' apps/.editorconfig` | `0` | `1` |
| 5 | Two pictures of each page | `ls apps/catalog/src/test/snapshots/tokens-*.png \| wc -l` | `0` | 2 to 12 |
| 6 | The apps' pictures are unchanged | `git diff --stat "$B" -- apps/slauncher/src/test/snapshots apps/report/src/test/snapshots` | Nothing | Nothing |

### Task 7: `theme`

Name: theme
Files: `apps/theme/**`, `apps/settings.gradle.kts`, `apps/design/src/test/kotlin/io/github/glw907/semaphone/design/theme/**`, `apps/design/build.gradle.kts`, `docs/design-rules.md`
Parent: tokens

The overlay package, built as `research`, "The theme", gives it: no Kotlin, no category, the 94 names in
`apps/theme/system-colors.txt`, and a light and a dark value for each by the mapping there. The test sits in `design`,
beside the colors it compares with, and the build file names the theme's files as an input, so a changed theme runs the
test again. The design rules' rows on LineageOS's screens and on FUTO Keyboard, and the "Keyboard" section, take the
wording in `research`.

| # | Claim | Command | Today | When it holds |
| --- | --- | --- | --- | --- |
| 1 | The theme uses only our colors, and covers every name | `(cd apps && ./gradlew -q :design:testDebugUnitTest --tests '*ThemeTest')` | No tests | Exit 0. Each name in the list is set for light and dark, or is one of the two left out. No other name is set. Each value is the role the mapping gives, equal to that set's color in `Colors.kt`. Each `on_` color stands at 4.5 to 1 or more on the color it is named for |
| 2 | The package lints and builds | `(cd apps && ./gradlew -q :theme:lintDebug :theme:assembleRelease)` | `project 'theme' not found in root project 'Semaphone'`, exit 1 | Exit 0 |
| 3 | It is an overlay that LineageOS's theme engine leaves alone | `grep -c 'targetPackage="android"' apps/theme/src/main/AndroidManifest.xml`; `grep -c -e 'category' -e 'isStatic' apps/theme/src/main/AndroidManifest.xml` | No file, exit 2 | `1`; `0` |
| 4 | Only the worded lines of the design rules changed | `git diff "$B" -- docs/design-rules.md` | Nothing | The two rows and the "Keyboard" section, as `research` words them, and no other line |

### Task 8: `theme-addon`

Name: theme-addon
Files: `addon/**`, `tool/src/semaphone/addon.py`, `tool/src/semaphone/addon_phone.py`, `tool/src/semaphone/cli.py`, `tool/tests/**`, `.claude/skills/semaphone-build/SKILL.md`, `.claude/skills/provisioning-a-phone/**`, `docs/phone-software-notes.md`
Parent: theme
Hold: fonts-addon

The theme becomes a required file of the add-on, at `/product/overlay/SemaphoneTheme/SemaphoneTheme.apk`. `addon build`
takes it with `--theme FILE` and refuses a file that is missing, unsigned, or another package. Both phone scripts
require it and accept that one path. `check --addon` gains a check that the file is there, and one that
`system_background_light` and `system_background_dark` read as our two backgrounds on the phone.

`provisioning-a-phone` gains the add-on as a step of the standard setup, then the commands that turn the theme on, put
it on top, and turn it off, from `research`, "The theme". They are marked as not yet run. `semaphone-build` gets the
build and signing of the theme in sitting 7's third step, and the commands that turn it on and put it on top before the
check in its fifth and seventh steps, because that check fails while the theme is off.

| # | Claim | Command | Today | When it holds |
| --- | --- | --- | --- | --- |
| 1 | The tool refuses an add-on without the theme, and a phone without it fails the check | `uv run --project tool pytest -q tool/tests/test_addon.py tool/tests/test_addon_phone.py` | Exit 0, with no test of a theme | Exit 0. `addon build` refuses with no theme, an unsigned one, and another package, and builds with a right one. `check --addon` fails for a theme that is missing, off, or covered by another color, and passes for one on top. The tool's two colors equal the theme's XML |
| 2 | The phone scripts refuse a zip without the theme | `bash scripts/gate.d/80-addon.sh` | Exit 0, with no test of a theme | Exit 0. An install with the theme puts it at its path. One without it stops before anything is written. Another file under `/product/overlay` is refused. The update script carries the theme over, and the removal zip takes it away |
| 3 | Standard setup turns the theme on | `grep -rl 'cmd overlay enable io.github.glw907.semaphone.theme' .claude/skills/provisioning-a-phone \| wc -l` | `0` | `1` or more |
| 4 | The add-on's guide builds with it | `grep -c -e '--theme' .claude/skills/semaphone-build/SKILL.md` | `0` | `1` or more |

### Task 9: `ink`

Name: ink
Files: `apps/design/src/**/design/ink/**`, `apps/catalog/src/**/catalog/ink/**`, `apps/catalog/src/test/snapshots/ink-*.png`
Parent: tokens

The group `ink`: text placed by the visible edge of its letters, at the left and the right, by its baseline, and over
two lines, then `Clock` with its spacing for each pair of characters, and `BigDigits` with a fixed space for each digit.
The rules are "Measures", "The first screen and More", "Long names", and "Letters and digits". `inkBox`, in the test
fixtures, reads a saved picture. `EdgeText.kt` stays until `close`. The drawings are
`docs/mockups/design-the-first-screen.png` and `design-clock.png`.

| # | Claim | Command | Today | When it holds |
| --- | --- | --- | --- | --- |
| 1 | The spacing and the measuring are right | `(cd apps && ./gradlew -q :design:testDebugUnitTest --tests '*.ink.*')` | No tests | Exit 0. The clock's spacing for each pair. `inkBox` on pixels the test made |
| 2 | Ink sits at its measures | `(cd apps && ./gradlew -q :catalog:testDebugUnitTest --tests '*.ink.*')` | No project | Exit 0. In the saved pictures, at both sizes and within 0.5 dp of the rules: the clock's left edge, its foot from where the test places it, a word's right edge, a two-line name's baselines. A changed digit moves no other digit. The spoken words of `Clock` and `BigDigits` |
| 3 | Two pictures of each page | `ls apps/catalog/src/test/snapshots/ink-*.png \| wc -l` | `0` | 2 to 12 |

### Task 10: `frames`

Name: frames
Files: `apps/design/src/**/design/frames/**`, `apps/catalog/src/**/catalog/frames/**`, `apps/catalog/src/test/snapshots/frames-*.png`
Parent: ink

The group `frames`: the title, the sentence under it, words to read, the progress line, the plain page, the question
page, corner words, the plain layout parts, and the internal tap row, tint, tap guard, and small arrow for more. The
rules are "Measures", "Where actions go", and "Touch". Every later group copies this one's shape. The drawings are
`docs/mockups/design-questions.png` and `design-waiting.png`.

| # | Claim | Command | Today | When it holds |
| --- | --- | --- | --- | --- |
| 1 | The frames behave and measure right | `(cd apps && ./gradlew -q :catalog:testDebugUnitTest --tests '*.frames.*')` | No project | Exit 0. A tap acts when the finger lifts, and not when it slides off. The tint stays at least 100 ms. Back on a question page is its `no`. A waiting corner word takes no tap. Each part's spoken words. The title's and the corner words' ink within 0.5 dp of "Measures", at both sizes |
| 2 | Two pictures of each page | `ls apps/catalog/src/test/snapshots/frames-*.png \| wc -l` | `0` | 2 to 16 |

### Task 11: `lists`

Name: lists
Files: `apps/design/src/**/design/lists/**`, `apps/catalog/src/**/catalog/lists/**`, `apps/catalog/src/test/snapshots/lists-*.png`, `apps/catalog/src/main/kotlin/io/github/glw907/semaphone/catalog/*.kt`, `apps/catalog/src/test/kotlin/io/github/glw907/semaphone/catalog/*.kt`, `apps/catalog/src/test/snapshots/index-*.png`, `apps/catalog/src/test/snapshots/look-*.png`
Parent: frames

The group `lists`: the list page, the list itself, and its one-line entries. The list is lazy. It settles with an
entry's top at the list's top and shows no half entry at either end, built as `research`, "How a list hides a half
entry", gives it. While it moves, it hides nothing. It marks more with the small arrow, and it keeps its place on Back.
The rules are "List or choices" and "Measures". The catalog's index is then rebuilt from the real list, and "Look" is
added. The drawing is `docs/mockups/design-lists.png`.

| # | Claim | Command | Today | When it holds |
| --- | --- | --- | --- | --- |
| 1 | The list behaves and measures right | `(cd apps && ./gradlew -q :catalog:testDebugUnitTest --tests '*.lists.*')` | No project | Exit 0. Three swipes of different lengths each settle with an entry's top at the list's top. In the pictures of a long list at its top, middle, and end, no ink lies between the last whole entry and the list's foot. The arrow shows only when more lies that way. The list is at the same entry after going forward and Back. Each line is at least 48 dp tall, acts on lift, and speaks its name, its state, and what a tap does. Each line's ink within 0.5 dp of "Measures" |
| 2 | Two pictures of each page | `ls apps/catalog/src/test/snapshots/lists-*.png \| wc -l` | `0` | 2 to 12 |
| 3 | The index and "Look" are drawn at both sizes | `ls apps/catalog/src/test/snapshots/index-*.png \| wc -l`; `ls apps/catalog/src/test/snapshots/look-*.png \| wc -l` | `0`; `0` | `2`; `2` |

### Task 12: `choices`

Name: choices
Files: `apps/design/src/**/design/choices/**`, `apps/catalog/src/**/catalog/choices/**`, `apps/catalog/src/test/snapshots/choices-*.png`
Parent: frames

The group `choices`: the page of choices, groups and their headings, and the seven lines, with waiting, done, and failed
as `LineStatus`. The rules are "List or choices", "What goes at the right of a line", and "When something fails". The
drawings are `docs/mockups/design-choices.png` and `design-waiting.png`. A note wraps onto as many lines as it needs,
and each line after the first adds 28, or 33 with Larger text. The middle of the arrow is level with the middle of the
value beside it, as in the drawing. A page of choices too long for the screen scrolls, with the small arrow for more.

| # | Claim | Command | Today | When it holds |
| --- | --- | --- | --- | --- |
| 1 | The lines behave and measure right | `(cd apps && ./gradlew -q :catalog:testDebugUnitTest --tests '*.choices.*')` | No project | Exit 0. Each line acts on lift. A waiting line takes no tap. A failed line shows its note. The slider follows a drag anywhere in its line's height, calls `onChange` during it, and calls `onRelease` once at its end. Each line is at least 48 dp tall and speaks its name, its state, and what a tap does. Names, values, and notes within 0.5 dp of "Measures". A note too long for one line shows whole on two, and its line grows by 28. The arrow's middle is within 0.5 dp of 34 from the top of a line of 60 |
| 2 | Two pictures of each page | `ls apps/catalog/src/test/snapshots/choices-*.png \| wc -l` | `0` | 2 to 12 |

### Task 13: `typing`

Name: typing
Files: `apps/design/src/**/design/typing/**`, `apps/catalog/src/**/catalog/typing/**`, `apps/catalog/src/test/snapshots/typing-*.png`
Parent: lists

The group `typing`: the typed line, the typing page with its corner word above the keyboard, the page that finds a name,
and "Leave without saving?". A picture gives the keyboard's height as a value and leaves its room empty. The rules are
"Where actions go" and "Touch". The drawings are `docs/mockups/design-typing.png` and "Leaving with changes" in
`design-questions.png`.

| # | Claim | Command | Today | When it holds |
| --- | --- | --- | --- | --- |
| 1 | Typing behaves and measures right | `(cd apps && ./gradlew -q :catalog:testDebugUnitTest --tests '*.typing.*')` | No project | Exit 0. The corner word shows with the first letter and goes with the last. Its ink sits above the given keyboard height by the drawing's gap, within 0.5 dp, at both sizes. Typed words are the same after `recreate()`. Back with changed words calls `onAsk`, and with none it doesn't. "Cancel" returns with the words kept. A secret line shows and speaks no letter. The finding page narrows as letters are typed and shows its sentence when nobody is found. Each part's spoken words |
| 2 | Two pictures of each page | `ls apps/catalog/src/test/snapshots/typing-*.png \| wc -l` | `0` | 2 to 16 |

### Task 14: `report`

Name: report
Files: `apps/report/**`
Parent: typing

"Report a problem" becomes one typing page in a `PageStack` over a remembered one-page list. Its ViewModel stays with
the activity, where `withoutLaunchExtras` guards it. No key comes from an intent. `LaunchTest` still tests the guard
alone. The new `ReportLaunchTest` starts the activity, as probe 3 did. The gate fails while an exemption file names a
file that passes, so the report app's file goes. The drawing is "Report a problem" and "Waiting after a tap" in
`docs/mockups/design-typing.png`.

| # | Claim | Command | Today | When it holds |
| --- | --- | --- | --- | --- |
| 1 | Sent words never reach the page, and Back leaves | `(cd apps && ./gradlew -q :report:testDebugUnitTest --tests '*ReportLaunchTest')` | No tests | Exit 0. Started with an extra that holds words, the page has no node with them. Back at the one page finishes the activity |
| 2 | The screen uses only the parts | `grep -c 'foundation' apps/report/src/main/kotlin/io/github/glw907/semaphone/report/ReportScreen.kt` | `1` | `0` |
| 3 | The activity uses the shared stack | `grep -c 'PageStack' apps/report/src/main/kotlin/io/github/glw907/semaphone/report/ReportActivity.kt` | `0` | `1` or more |
| 4 | The page is drawn twice in each state | `ls apps/report/src/test/snapshots \| wc -l` | `2` | 4 to 12 |

### Task 15: `first-screen`

Name: first-screen
Files: `apps/design/src/**/design/first/**`, `apps/catalog/src/**/catalog/first/**`, `apps/catalog/src/test/snapshots/first-*.png`
Parent: lists

The group `first`: the first screen and More as one part, `HomePages`, with its plain values and its swipe. More follows
the finger, settles within 300 ms, and runs in reverse on Back. The battery sits level with the camera hole that `Page`
gives. Slauncher's copies stay until `home`, and their tests' cases are written again here. The rule is "The first
screen and More". The drawing is `docs/mockups/design-the-first-screen.png`.

| # | Claim | Command | Today | When it holds |
| --- | --- | --- | --- | --- |
| 1 | The two pages behave and measure right | `(cd apps && ./gradlew -q :catalog:testDebugUnitTest --tests '*.first.*')` | No project | Exit 0. More follows a drag, and settles within 300 ms. A flick faster than 500 dp a second opens it, and a slower short one returns. The swipe's close runs the opening in reverse. A tap on an app calls `onOpen` with its id, and a tap on the small line calls `onSmallLine`. The clock's left edge and foot, the date, and More's names within 0.5 dp of the rule's measures, at both sizes. The battery's digits are centered on the height of the given camera hole, and its right edge is 32 from the screen's edge. Each page's spoken words |
| 2 | Two pictures of each drawn page | `ls apps/catalog/src/test/snapshots/first-*.png \| wc -l` | `0` | 2 to 22 |

### Task 16: `home`

Name: home
Files: `apps/slauncher/**`, `apps/theme/src/main/res/anim/**`, `apps/design/src/test/kotlin/io/github/glw907/semaphone/design/theme/**`
Parent: first-screen
Hold: quiet, theme

Slauncher's home activity becomes a `PageStack` over a remembered one-page list that holds `HomePages`. Back on the
first screen does nothing, and Back on More lowers it through `onBackAtFirst`. `stateNotNeeded` stays true. The four old
files go, with their tests and Slauncher's exemption file. The drawing is `docs/mockups/design-the-first-screen.png`.

Moving between apps uses the 150 ms fade, both ways, which is #28. An app can't ask for it, so the theme carries it:
`apps/theme` gains LineageOS's four animations between apps, with the values in `research`, "The fade between apps".
`ThemeTest` lets the theme hold those four files beside its colors, and checks them. `Apps.kt` in `apps/phone` keeps
its plain opening color and doesn't change.

| # | Claim | Command | Today | When it holds |
| --- | --- | --- | --- | --- |
| 1 | Home uses only the parts | `grep -rl -e 'androidx.compose.foundation' -e 'androidx.activity.compose.BackHandler' apps/slauncher/src/main \| wc -l` | `5` | `0` |
| 2 | The old files are gone | `ls apps/slauncher/src/main/kotlin/io/github/glw907/semaphone/slauncher/{BothScreens,MoreScreen,MoreSwipe,MoreRules}.kt` | Four paths | No file, four times |
| 3 | Back is right at home | `(cd apps && ./gradlew -q :slauncher:testDebugUnitTest --tests '*HomeStackTest')` | No tests | Exit 0. Back on the first screen changes nothing and the activity stays. Back on More returns to the first screen |
| 4 | The theme holds the fade between apps | `(cd apps && ./gradlew -q :design:testDebugUnitTest --tests '*ThemeTest')` | Fails once the four files are there | Exit 0. The theme holds its colors and the four files, and nothing else. Each lasts as long as `Times` gives the fade, changes only opacity, and has the values in `research` |
| 5 | Home keeps no saved state | `grep -c 'stateNotNeeded="true"' apps/slauncher/src/main/AndroidManifest.xml` | `1` | `1` |
| 6 | The first screen and More are drawn twice in each state | `ls apps/slauncher/src/test/snapshots/{first-screen,more}-*.png` | Four paths | 4 to 18 paths: a `-light` and a `-dark-larger` for each state, and no other |

### Task 17: `quiet`

Name: quiet
Files: `apps/slauncher/**`
Parent: lists
Hold: choices

Built as `research`, "Slauncher's two activities", and record 0010 give it. `QuietActivity` keeps its name and holds
Quiet and "Morning starts" in a saved stack. It gets a `taskAffinity` that differs from the package's, rereads Quiet in
`onResume`, and resets its stack in `onNewIntent`. `MorningActivity` goes. Quiet is a page of choices, and "Morning
starts" is a list with one line chosen. The view models' logic doesn't change. The drawings are "Quiet, off" and "Quiet,
on" in `docs/mockups/design-choices.png`, and "Morning starts" in `design-lists.png`.

| # | Claim | Command | Today | When it holds |
| --- | --- | --- | --- | --- |
| 1 | Quiet has a separate task | `grep -c 'taskAffinity' apps/slauncher/src/main/AndroidManifest.xml` | `0` | `1` |
| 2 | The second activity is gone | `grep -rl 'MorningActivity' apps/slauncher/src \| wc -l` | `4` | `0` |
| 3 | Back and the stack are right | `(cd apps && ./gradlew -q :slauncher:testDebugUnitTest --tests '*QuietStackTest')` | No tests | Exit 0. Back at Quiet finishes the activity. Back at "Morning starts" returns to Quiet. `onNewIntent` leaves the stack at Quiet alone. Both pages are there after `recreate()`. `onResume` reads Quiet again |
| 4 | The manifest's promises hold | `(cd apps && ./gradlew -q :slauncher:testDebugUnitTest --tests '*QuietManifestTest')` | Exit 0 | Exit 0, with a new test that Quiet's affinity differs from the package's, and every test of today still in it, less the line for `MorningActivity` |
| 5 | Quiet's pages are drawn twice in each state | `ls apps/slauncher/src/test/snapshots/{quiet,morning}-*.png` | Four paths | 4 to 12 paths: a `-light` and a `-dark-larger` for each state, and no other. Quiet's note shows whole, and the arrow beside a time is level with it |

### Task 18: `example`

Name: example
Files: `apps/example/**`, `apps/settings.gradle.kts`
Parent: choices
Hold: lists, theme

The app to copy: a list, a page of choices it opens, and two question pages. It has `@Serializable` keys, a saved stack,
a ViewModel for each page, made-up data behind an interface, and tests. Its data loads slowly, can fail, and can be
saved, so the app shows waiting, "When something fails", and a saved choice that the page below reads again. It follows
Google's architecture recommendations (`research`, "Google's guides") and `docs/code-rules.md`, with no Hilt. Nothing
installs it on a phone. The drawings are `docs/mockups/design-lists.png`, `design-choices.png`, and
`design-questions.png`.

| # | Claim | Command | Today | When it holds |
| --- | --- | --- | --- | --- |
| 1 | The example's tests pass | `(cd apps && ./gradlew -q :example:testDebugUnitTest)` | No project | Exit 0. Each ViewModel, with a load that is slow, one that fails and is tried again, and a choice that is saved. Back from each page. The stack after `recreate()`. Each page's spoken words |
| 2 | The module is in the build | `grep -c ':example' apps/settings.gradle.kts` | `0` | `1` |
| 3 | Each page is drawn twice in each state | `ls apps/example/src/test/snapshots/*.png \| wc -l` | `0` | 8 to 20 |

### Task 19: `keys`

Name: keys
Files: `apps/design/src/**/design/keys/**`, `apps/catalog/src/**/catalog/keys/**`, `apps/catalog/src/test/snapshots/keys-*.png`
Parent: frames
Wait: sitting 10 has passed, or Geoff has said to go on without it

The group `keys`: the grid of keys, the keypad page, the PIN page, and the time page, with the time's rules as plain
Kotlin from "Picking a day or a time". `TimePage` also takes `onErase` and the digits that can come next, and its `save`
may be null. Before the merge, the branch takes in `main`, and the gate passes again on the new head. The drawings are
the keypad in `docs/mockups/design-typing.png`, picking a time in `design-clock.png`, and a wrong PIN in
`design-waiting.png`.

| # | Claim | Command | Today | When it holds |
| --- | --- | --- | --- | --- |
| 1 | The time's rules hold | `(cd apps && ./gradlew -q :design:testDebugUnitTest --tests '*.keys.*')` | No tests | Exit 0, with a test for each rule of "Picking a day or a time" that concerns a time |
| 2 | The keys behave and measure right | `(cd apps && ./gradlew -q :catalog:testDebugUnitTest --tests '*.keys.*')` | No project | Exit 0. Each key acts once, on lift, and is at least 48 dp each way. With `onLift` passed, a key acts at the touch, and `onLift` follows once at the lift or a cancel. The PIN page shows and speaks how many digits are typed and never a digit. A time that can't be right turns the sentence ochre and stops "Save". "Save" shows only for a whole time. A digit that can't come next is lighter and does nothing. Each page's spoken words. Digits' ink within 0.5 dp of the drawing's grid |
| 3 | Two pictures of each page | `ls apps/catalog/src/test/snapshots/keys-*.png \| wc -l` | `0` | 2 to 18 |

### Task 20: `calls`

Name: calls
Files: `apps/design/src/**/design/calls/**`, `apps/catalog/src/**/catalog/calls/**`, `apps/catalog/src/test/snapshots/calls-*.png`
Parent: keys

The group `calls`: the ringing page, the alarm page, the page during a call, its keypad, and the diamond slider. They
get their look and behavior from made-up data. Nothing here places a call, rings, shows over the lock screen, or wakes
the screen. The rule is "Calls, alarms, and the first screen". The drawings are `docs/mockups/phone-locked.png` and
`phone-locked-large.png` for ringing, `phone-calls.png` and `phone-calls-large.png` for a call, a second call in
`phone-second-and-sound.png`, the keypad during a call in `design-typing.png`, and the ringing alarm in
`design-clock.png`. The `phone-` drawings replace the call pages in `design-questions.png` and `design-choices.png`.
Their measures are in `docs/specs/2027-01-01-phone-app-research.md`, "Measures from the drawings".

| # | Claim | Command | Today | When it holds |
| --- | --- | --- | --- | --- |
| 1 | The pages behave and measure right | `(cd apps && ./gradlew -q :catalog:testDebugUnitTest --tests '*.calls.*')` | No project | Exit 0. Back does nothing on the ringing page and the alarm page. Neither takes a tap in its first second, nor does the page that follows "Answer", and each takes one after. The keypad calls `onKey` at each touch, and `onLift` once at the lift, at a cancel, and on leaving the page. Locked, a slide let go past 93 percent acts, a shorter one goes back, and a slide that starts off the diamond does nothing. `DiamondSlider` does the same on a page of its own. One tap on a word shows "Tap again to answer" or "Tap again to decline" for 4 seconds, and a second tap on that word acts. With a screen reader on, the locked form shows the unlocked one. Black takes no touch, and the first second starts again when it lifts. "Decline and text" is absent when nothing is passed for it. During a call the first choice's middle is at 334 with a short name, a long name, and two calls. A long name wraps, and a number alone shows as the name. Each page's spoken words. Names and corner words within 0.5 dp of "Measures" |
| 2 | Two pictures of each page | `ls apps/catalog/src/test/snapshots/calls-*.png \| wc -l` | `0` | 2 to 40 |

### Task 21: `month`

Name: month
Files: `apps/design/src/**/design/month/**`, `apps/catalog/src/**/catalog/month/**`, `apps/catalog/src/test/snapshots/month-*.png`
Parent: keys

The group `month`: the page of months, from made-up dates. The rule is "Picking a day or a time". The drawing is
`docs/mockups/design-calendar-and-notes.png`.

| # | Claim | Command | Today | When it holds |
| --- | --- | --- | --- | --- |
| 1 | A month's days fall on the right weekdays | `(cd apps && ./gradlew -q :design:testDebugUnitTest --tests '*.month.*')` | No tests | Exit 0, with a February of 28 days, one of 29, and a month of six weeks |
| 2 | The page behaves and measures right | `(cd apps && ./gradlew -q :catalog:testDebugUnitTest --tests '*.month.*')` | No project | Exit 0. A tap on a day calls `onDay` with its date. Today and the chosen day are marked and spoken. Each day is at least 48 dp each way. The weeks settle as a list's entries do. Digits' ink within 0.5 dp of the drawing's columns |
| 3 | Two pictures of each page | `ls apps/catalog/src/test/snapshots/month-*.png \| wc -l` | `0` | 2 to 12 |

### Task 22: `lines`

Name: lines
Files: `apps/design/src/**/design/lines/**`, `apps/catalog/src/**/catalog/lines/**`, `apps/catalog/src/test/snapshots/lines-*.png`
Parent: keys

The group `lines`: list entries of two and three lines, the line of facts, and every long-name state. The rules are
"Long names", "Order in an entry", and "What goes at the right of a line". The drawing is
`docs/mockups/design-lists.png`.

| # | Claim | Command | Today | When it holds |
| --- | --- | --- | --- | --- |
| 1 | The entries behave and measure right | `(cd apps && ./gradlew -q :catalog:testDebugUnitTest --tests '*.lines.*')` | No project | Exit 0. A long name wraps to two lines, then breaks, and a time beside it shortens, each as "Long names" says. A new message speaks "New". Each entry acts on lift and speaks as one item. Names, second lines, and times within 0.5 dp of "Measures", at both sizes |
| 2 | Two pictures of each page | `ls apps/catalog/src/test/snapshots/lines-*.png \| wc -l` | `0` | 2 to 12 |

### Task 23: `talk`

Name: talk
Files: `apps/design/src/**/design/talk/**`, `apps/catalog/src/**/catalog/talk/**`, `apps/catalog/src/test/snapshots/talk-*.png`
Parent: keys
Hold: reading

The group `talk`: the conversation page, its turns, and the message field. It is the one place the rules allow panels.
The rules are "Touch" and "Movement". The drawings are `docs/mockups/design-conversations-and-the-rest.png` and "A text
that wasn't sent" in `design-waiting.png`.

| # | Claim | Command | Today | When it holds |
| --- | --- | --- | --- | --- |
| 1 | A conversation behaves and measures right | `(cd apps && ./gradlew -q :catalog:testDebugUnitTest --tests '*.talk.*')` | No project | Exit 0. The page opens at its newest message. The field grows to four lines and then scrolls inside itself. "Send" shows with the first letter. A tap on a turn marked "Not sent" calls `onTurn`. Typed words are the same after `recreate()`. A new turn leaves the newest message in view. Each turn speaks who said it and what |
| 2 | Two pictures of each page | `ls apps/catalog/src/test/snapshots/talk-*.png \| wc -l` | `0` | 2 to 12 |

### Task 24: `reading`

Name: reading
Files: `apps/design/src/**/design/reading/**`, `apps/catalog/src/**/catalog/reading/**`, `apps/catalog/src/test/snapshots/reading-*.png`
Parent: keys

The group `reading`: a page of text, the page for writing one, the grid of pictures, and one picture. The catalog's
pictures come from `samplePicture`, and none from a file. The drawings are the note pages in
`docs/mockups/design-calendar-and-notes.png`, and `design-pictures.png`.

| # | Claim | Command | Today | When it holds |
| --- | --- | --- | --- | --- |
| 1 | The pages behave and measure right | `(cd apps && ./gradlew -q :catalog:testDebugUnitTest --tests '*.reading.*')` | No project | Exit 0. A tap on a picture calls `onOpen` with it. Each cell is at least 48 dp each way and speaks its `spoken` words. The grid settles on whole rows. Written words are the same after `recreate()`. The title's and the words' ink within 0.5 dp of "Measures" |
| 2 | Two pictures of each page | `ls apps/catalog/src/test/snapshots/reading-*.png \| wc -l` | `0` | 2 to 12 |

### Task 25: `close`

Name: close
Files: `.claude/skills/building-a-screen/**`, `CONTRIBUTING.md`, `README.md`, `docs/parts.md`, `apps/**`, `docs/design-rules.md`, `docs/code-rules.md`, `scripts/one-color.sh`
Parent: calls
Hold: month, lines, talk, reading

What nothing uses is deleted: the old flat parts, `thinLine`, and the old flick-speed name. The raw sizes and styles
become internal to `design`, and the catalog's first pages move to the new frames. The catalog's `ink` and `tokens`
pages show the same things through public parts. `scripts/one-color.sh` copies `apps/` to a temporary folder, changes
Main text plainly in both sets, runs the picture check there with `--continue`, and fails unless every module with saved
pictures fails it.

`docs/parts.md` is the parts table as built. The skill stays under 400 words and points at it, the two rule files, the
catalog, and the example, repeating none of them. Its last step sends the builder to "Improving the parts" in the code
rules. `CONTRIBUTING.md` is a short start for a new developer, and `README.md` lists the new modules. The design rules
lose only "What the apps don't match yet", and the blank line before it stays. The code rules lose the line about one
activity a page, and their model table points at the rebuilt report page and Quiet.

| # | Claim | Command | Today | When it holds |
| --- | --- | --- | --- | --- |
| 1 | One changed color changes every app's pictures | `bash scripts/one-color.sh` | No file, exit 127 | Exit 0, with a line each for `catalog`, `example`, `report`, and `slauncher` |
| 2 | No exemption is left | `python3 scripts/check_parts.py apps --no-exemptions` | Can't open the file, exit 2 | No output, exit 0 |
| 3 | The rules' list of mismatches is gone | `sed -n '/^## What the apps/,$p' docs/design-rules.md \| grep -c '^\| [A-Z]'` | `8` | `0` |
| 4 | Nothing else in the design rules changed | `diff <(git show "$B":docs/design-rules.md \| sed '/^## What the apps/,$d') <(sed '/^## What the apps/,$d' docs/design-rules.md)` | Nothing, exit 0 | Nothing, exit 0 |
| 5 | The code rules no longer warn | `grep -c 'still give each page its own activity' docs/code-rules.md` | `1` | `0` |
| 6 | The guides are there | `ls CONTRIBUTING.md .claude/skills/building-a-screen/SKILL.md docs/parts.md` | No file, exit 2 | Three paths, exit 0 |
| 7 | The skill is short | `wc -w < .claude/skills/building-a-screen/SKILL.md` | No file, exit 1 | Under 400 |
| 8 | The skill ends by improving the parts | `grep -c 'Improving the parts' .claude/skills/building-a-screen/SKILL.md` | No file, exit 2 | `1` |
| 9 | The raw sizes are internal | `grep -c '^val ' apps/design/src/main/kotlin/io/github/glw907/semaphone/design/Sizes.kt` | `18` | `0`, or no file |
| 10 | The old parts are gone | `grep -rl -e 'SettingsPage' -e 'FadingList' -e 'ChoiceLine' -e 'TypingLine' -e 'EdgeText' apps/*/src \| wc -l` | `12` | `0` |

## Launching the chain

Start conditions:

1. This spec is approved and on `main`, and the main checkout is on `main`, clean, and level with `origin/main`.
2. `claude-worktree-busy` on the main checkout names no session. On 2027-01-01 it named only this spec's two uncommitted
   pages.
3. The usage reading is under 85 percent, which it is once the week has reset.
4. `"$(brew --prefix openjdk@21)/bin/java" -version` prints a version that starts `21`. It printed `21.0.13.1` on
   2027-01-01. No task installs it.
5. No other chain is building in `apps/`. `git worktree list` showed only the main checkout on 2027-01-01.

Sittings 7 to 9 needn't have passed for the chain to start. Sitting 10 must pass before `keys` merges.

This spec waives glw907/semaphone at launch check 3. The repo has no workflow, so that check has no run to read.

Geoff opens the tab with `claude-as chain --tab docs/specs/2027-01-01-component-library.md` and enters this line:

```text
Start the chain for docs/specs/2027-01-01-component-library.md by building-from-specs "Chains": run the launch checks
and the usage read, under 85 percent of the weekly usage, then arm `/loop 15m Run one chain tick for
docs/specs/2027-01-01-component-library.md, by building-from-specs "Chains".`
```

The chain stops for Geoff only at `keys`, until sitting 10 has passed.
