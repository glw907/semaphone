# Component library: what is settled before its spec

This page is for the session that writes the component library's spec. It holds the design Claude described to Geoff on
2026-12-31, his words on it, and what was read in Google's guides and in FUTO Keyboard's source. It was described to him
again on 2027-01-01, and his one change was Navigation 3 for every app. The look is in `docs/design-rules.md`.

## What Geoff asked for

On 2026-12-31, in his words:

- "We need something complete, kind of like what DaisyUI is in a web-context."
- "So that agents have a clear library of UI components to reach for, and so that we're able to update/style everthing
  at once."
- "Note that apps should be build so that style updates impact all of them at once."
- "Me and claude will be the starting duo, and then other developers as I recurit them. Kotlin with Compose will be our
  consistant standard. We'll need good examples that agents and other developers can start with as well as design rules,
  and any claude infra (skills, perhaps?) that would be helpful."
- "Since agents tend to follow patterns that they see, our library should include examples that are exemplars of
  Google's Android coding standards."
- "We also need to make sure that animations and transitions are consistant."
- "As an end-goals, we'll want a full complement of semaphone apps, so that a stock semaphone is fully clean and
  consistant."
- On 2027-01-01, when the design below was described to him with Navigation 3 for new apps only: "All apps (includign
  the ones we just built) should use Navigation 3."
- "I'm new to Android development, so I don't know the best/modern/idiomatic way to do that." Explain Android choices to
  him in plain words, and make them for him.

## The design as described

1. A working Kotlin part for each row of "Components" in the design rules, with every color, size, and time in one
   shared place. Both text sizes are built in, and so are the exact measures of the first screen and More.
2. A catalog app, for developers only, that shows every part in both color sets and at both text sizes.
3. One small example app to copy, with a list, a page of choices, question pages, and tests, written by Google's guides.
4. A Claude skill in `.claude/skills/` for building a screen, and a starting guide for developers, `CONTRIBUTING.md`.
5. Checks in the gate that refuse a screen with its own colors, sizes, type, or components.
6. Slauncher's first screen and More, Quiet, and "Report a problem" rebuilt from the library.
7. A FUTO Keyboard theme, light and dark (#27), and the fade between apps (#28).

Claude's calls, for Geoff to check:

- How Navigation 3 fits the apps we have is in "Navigation 3" below.
- An app outside this repo would need a published copy of the library. That waits until someone needs it.
- Fable at high effort writes the spec, because it settles an architecture decision.

The apps the library must serve are Phone, Messages, Contacts, Settings, Clock, Calendar, Notes, Calculator, Photos,
Music, and Camera. There is no Recorder (Geoff, 2026-12-31: "we don't need Recorder. That should be hidden/off.").

## Navigation 3

Geoff's ruling covers Slauncher, Quiet, and "Report a problem". The test app in `apps/probe` has no pages. The rest of
this section is Claude's, for the spec to settle:

- One shared part in `apps/design` holds Navigation 3's `NavDisplay` with our fade for forward, Back, and the preview of
  Back. Each app passes it its pages, so the movement between pages is set in one place.
- Slauncher keeps two activities, each with its own stack. The home activity holds one page, the first screen with More,
  because More follows the finger and a change of page can't. Quiet's activity holds Quiet and "Morning starts", and
  `MorningActivity` goes. Quiet is also opened from the pull-down panel and from LineageOS's page for the rule, and Back
  must then return to what was there before. The home activity is `singleTask`, so a page inside it would go back to the
  first screen instead.
- "Report a problem" holds one page. It must go on dropping what the app that opened it sent along
  (`withoutLaunchExtras` in `ReportActivity.kt`).

Read in Google's pages on 2027-01-01:

- `navigation3-runtime` and `navigation3-ui` are at 1.2.2, the newest stable version. 1.3.0 is an alpha.
- A page's key is a `@Serializable` class that implements `NavKey`, which needs Kotlin's serialization plugin.
  `rememberNavBackStack` keeps the stack when the phone turns dark and after Android ends the app
  ([saving](https://developer.android.com/guide/navigation/navigation-3/save-state)).
- `rememberViewModelStoreNavEntryDecorator`, in `lifecycle-viewmodel-navigation3`, gives each page its own `ViewModel`.
  Its newest stable version is 2.11.1. It also has a 2.10.0, the version our other lifecycle library is at.
- `NavDisplay` takes a movement each for forward, Back, and the preview of Back
  ([animation](https://developer.android.com/guide/navigation/navigation-3/animate-destinations)).
- Google's pages don't say what Back does with one page left, and say nothing of an app with two activities. A test has
  to show both.

## Google's guides

- [Custom design systems in Compose](https://developer.android.com/develop/ui/compose/designsystems/custom) is the
  documented way to do this without Material.
- [Now in Android](https://github.com/android/nowinandroid) is Google's sample. Its `core/designsystem` module, its
  catalog app, and its `lint` module match parts 1, 2, and 5.
- The [component API
  guidelines](https://github.com/androidx/androidx/blob/androidx-main/compose/docs/compose-component-api-guidelines.md)
  and the [Compose API
  guidelines](https://github.com/androidx/androidx/blob/androidx-main/compose/docs/compose-api-guidelines.md) say how a
  part's parameters are named and ordered.
- The [architecture recommendations](https://developer.android.com/topic/architecture/recommendations) cover the
  example app.
- Compose's Styles API is marked `@Experimental`. Don't build on it.

## What the spec has to cover in code

- Letters line up by their ink on every page. Compose can give each character its own spacing and raise
  (an annotated string), a letter's exact outline (`Paint.getTextBounds`), and the place of the camera hole.
- `PressTint.kt` and `TapRow.kt` have no shortest time yet, and the rules ask for at least 100 ms.
- The word More follows the finger and runs in reverse on Back.

## FUTO Keyboard

Read in the source of 0.1.30, and not run. Backlog item #27 has the summary. The package is
`org.futo.inputmethod.latin`. Themes are ZIP files that hold TOML. `DynamicSystem` is the built-in theme that follows
light and dark, and `keyBorders` is a separate setting. Trying either needs a phone.

## The last round of design refinement

It is done (2027-01-01), and its results are in `docs/design-rules.md` and the drawings. Every page is now measured by
its ink. One thing is open: a few people who have never seen it trying `docs/mockups/draw/` in a browser. Claude
suggested this and Geoff hasn't answered.

These wait for a phone: letters on the keypad, the preview of where Back goes, the tap area of Answer and Decline, how
pale letters look at night, and how the movement of More feels.

## The reader calls

Geoff allowed two reader calls for this brainstorm and said "Make no other reader call." Both are used. The first one's
report is in `docs/specs/2027-01-01-phone-app-research.md`. The second read this design on 2027-01-01. The readers of a
finished draft, by `building-from-specs`, are separate.

## What the spec's session checked

The session that wrote `2027-01-01-component-library.md` ran every check below on 2027-01-01, at commit `73967a3`. The
probes ran in a scratch copy of `apps/` under Robolectric for Android 37, with no phone, and the copy is deleted. Each
output is quoted as printed. The reader of the design ran nothing, so this section says what held and what didn't.

### The reader's eleven points

| Point | Settled as | What a check showed |
| --- | --- | --- |
| 1. Slauncher's activities | Two activities, each with a separate stack. `QuietActivity` keeps its name, gets a `taskAffinity` that differs from the package's, rereads Quiet in `onResume`, and resets its stack in `onNewIntent`. `MorningActivity` goes | The manifest has no `taskAffinity` (`grep -c` prints `0`). `QuietTile.kt:33` adds `FLAG_ACTIVITY_NEW_TASK`, and `SlauncherActivity.kt:88` doesn't. See "Slauncher's two activities" |
| 2. The shared part | `PageStack` in `design` wraps `NavDisplay` and sets the fade three times | Found wrong in one place. With one page, `NavDisplay` never calls `onBack`, so the part can't take Back there through it. It carries a second Back handler, on only at one page. Probes 1 and 6 |
| 3. Report's ViewModel | Stays with the activity, under `withoutLaunchExtras`, and is passed into the page | Probe 3: the planted words reach no node with the guard, and one node without it |
| 4. The gate's refusal | A new leg with a list of allowed names. A file that can't pass yet is named in its module's `parts-exempt.txt` | Changed in one place. A list of covered modules would leave a module unchecked until its rebuild. Every app module is covered from the start, and the exemption file only shrinks. See "The gate's check" |
| 5. Larger text | As the reader said | Probe 9: a test sets Android's text size and Compose reads it |
| 6. A working part | As the reader said | Found wrong in one place. A color changed by one step in 255 changes no saved picture's result, so the check changes a role plainly, and a unit test holds the hex values. Probe 7 |
| 7. Ink | As the reader said | Probe 2: ink is read from a saved picture to about 0.4 dp. The first screen's clock sits 2 dp above the rule today |
| 8. The table of parts | "The parts", below | Found wrong in one place. The music, camera, photo, and calculator pages are drawn. All but the camera's live picture are made from parts in the table |
| 9. The lock screen | Out, in the spec's non-goals | Nothing to run |
| 10. The example app | A list, a page of choices, two question pages, and tests | Nothing to run |
| 11. The order | Changed in two places. Tokens come before ink, because a part's pictures need Larger text, and ink in saved pictures was proved today. The gate's check comes before the catalog, so the catalog is checked from its first commit | Probes 1 and 2 removed the two guesses the reader named as least proved. What is least proved now is in the spec's "Assumptions" |

### Probes

| # | Probe | Output | What it shows |
| --- | --- | --- | --- |
| 1 | Navigation 3 1.2.2, Back at one and two pages | `PROBE one page: enabledBefore=false onBack=0 outer=0 stack=[a] finishing=true`, `PROBE one page, handler outside: enabledBefore=true onBack=0 outer=1 stack=[a] finishing=false`, `PROBE two pages: enabledBefore=true onBack=1 outer=0 stack=[a] finishing=false`, `PROBE empty: java.lang.IllegalArgumentException: NavDisplay backstack cannot be empty` | At one page `NavDisplay` takes no Back, and the activity finishes unless a handler outside it is on. At two pages `NavDisplay` wins over an outer handler. An empty stack throws |
| 2 | Ink read from the saved pictures, which are 1078 by 2399 pixels at 2.6229 pixels a dp | `first-screen-light rows 90-225: left=32.41 right=271.84 top=100.65 bottom=208.93`, `rows 800-860: left=32.03 … bottom=841.06`, `more-light rows 40-110: … bottom=94.93` | A plain JVM test reads a picture's ink to one pixel, 0.38 dp. The clock's foot is at 208.93 and the rule says 211. A word with a tail measures low, so a baseline check uses words without tails |
| 3 | Report started with an extra | With the guard, `nodes with the planted words=0`. With the guard removed, `=1` | The test fails for the right reason. It reads `isFinishing`, because the scenario's state stays `RESUMED` |
| 4 | What Navigation 3 pulls in | `navigation3-ui 1.2.2` brings `navigationevent-compose 1.1.1`, which lifts Compose's `runtime` and `ui` to `1.11.0-rc01`, above the 1.10.6 of BOM 2026.03.01. BOM 2026.12.00 and 2026.11.01 fail `checkDebugAarMetadata`, asking for compile SDK 37.1. With BOM 2026.09.00 (Compose 1.12.1) the tests, Lint, the build, and all ten saved pictures pass unchanged | The BOM moves to 2026.09.00 first, so no release candidate ships. It is the newest that builds against SDK 37.0 |
| 5 | A saved stack and a ViewModel for each page, across `recreate()` | `PROBE stack before: [QuietKey, MorningKey] models=2`, `PROBE stack after: [QuietKey, MorningKey] models=2` | `rememberNavBackStack` with `@Serializable` keys, the serialization plugin 2.3.20, and `lifecycle-viewmodel-navigation3` 2.10.0 keep both |
| 6 | A remembered one-page list with both entry decorators | `PROBE plain: first=1 models=1 finishing=false` | A one-page app needs no saved stack, its page still gets a ViewModel, and the outer handler takes Back |
| 7 | One changed color | Main text changed to `0xFF8A1C19` in the light set: `Execution failed for task ':report:testDebugUnitTest'` and `Execution failed for task ':slauncher:testDebugUnitTest'`, exit 1. Changed by one step, to `0xFF1F1C1A`: exit 0 | The picture check sees a plain change in every app and misses a one-step change |
| 8 | A part's tap, spoken words, and Back, in `ComponentActivity` | `PROBE part: taps=1 spoken=1 finishing=true` | `createAndroidComposeRule<ComponentActivity>()` works once `src/debug/AndroidManifest.xml` declares that activity, so the catalog needs no `ui-test-manifest` |
| 9 | Android's text size in a test | `PROBE text size: fontScale=1.3`, after `RuntimeEnvironment.setFontScale(1.3f)` | `Page` can be tested reading it |
| 10 | A lazy list with `rememberSnapFlingBehavior(state, SnapPosition.Start)` and entries of 60, 86, and 120 dp | `PROBE list: swipe=0.3 first=3 offset=0`, `swipe=0.55 first=12 offset=0`, `swipe=0.8 first=27 offset=0` | A list settles with an entry's top at the list's top, whatever the heights. Probe 16 tried hiding a half entry |
| 11 | The fade with a stopped test clock, in steps of 16 ms | Both pages are drawn from 48 ms to 208 ms after the tap, forward and on Back | A test can hold that both pages are drawn 100 ms after the new one first appears, and one page by 200 ms after |
| 12 | The options for opening another app | `android:activity.animEnterRes=2130771968, android:activity.animExitRes=2130771969, … android:activity.animType=1` | Only that the options hold the request. LineageOS ignores it between apps, as "The fade between apps" shows, so nothing builds on this probe |
| 13 | Every module's Lint and build today | `./gradlew -q lintDebug assembleDebug` exits 0 | The gate can run both for every module at once (#19) |
| 14 | Kotlin lines over 100 columns | `grep -rn --include='*.kt' '.\{101,\}' apps/*/src \| wc -l` prints `18`: 17 comments in `apps/probe` and one in `MoreRules.kt` | #11 says "No comment is over it now". That is out of date |
| 15 | The allowed-names check, as a prototype, on today's apps | `56 lines in 7 files`: one line in `ReportScreen.kt`, and in Slauncher `BothScreens.kt` 11, `FirstScreen.kt` 11, `MoreRules.kt` 2, `MoreScreen.kt` 8, `MoreSwipe.kt` 22, `SlauncherActivity.kt` 1. `probe` and `phone` pass, and so do `QuietScreen.kt` and `MorningScreen.kt` | The first exemption lists are six files for Slauncher and one for Report |
| 16 | A list that hides half entries at both ends, in a space of 650 dp, with entries of 60, 72, 86, 102, 120, and 142 dp in five mixes, swiped slowly and fast, with an entry added, and at its end | `mixed slow top=2+0 whole=2..7/40 foot=1456 inked=0..1455`, `mixed end top=34+0 whole=34..40/41 foot=1614 inked=0..1613`, and the like in all 40 readings | At rest the list starts on a whole entry, and no ink lies past its last whole entry, at its end too. "How a list hides a half entry" gives the way |

### How a list hides a half entry

Probe 16 used three pieces, each from Compose's documented API, and `lists` starts from them:

- `rememberSnapFlingBehavior(state, SnapPosition.Start)` settles an entry's top at the list's top.
- `drawWithContent` clips the list, from the top of the first entry whose top is in view to the foot of the last whole
  one, both read from `state.layoutInfo`.
- The end needs room after the last entry, or the list stops there with a half entry at its top. The room is a
  `derivedStateOf`. It is 0 until the last entry is laid out, and then it is the list's height less the height of the
  most last entries that fit whole. It is the bottom `contentPadding`.

The clip applies only while `state.isScrollInProgress` is false. An entry that doesn't fit fades out in 150 ms when the
list stops, and back in when it moves, as `design-rules.md`, "Page layout", says. Nobody has tried that pairing yet.

A throwaway app on the first phone (2027-01-01) scrolled three lists of 60 entries, each in its own way: entries that
appear whole at once, entries that fade in once whole, and ordinary scrolling. Each drew over 270 frames with
`Janky frames: 0 (0.00%)`. The 99th percentile was 14, 13, and 10 ms.

### The gate's check

`scripts/check_parts.py apps` reads every `.kt` file under `apps/<module>/src/main` for each module but `design`. It
reads `import` lines and full names in the code. These pass:

- `androidx.compose.runtime.`
- `androidx.compose.ui.Modifier`
- `androidx.compose.ui.focus.`
- `androidx.compose.ui.tooling.preview.`
- `androidx.compose.ui.graphics.ImageBitmap` and `androidx.compose.ui.graphics.asImageBitmap`, which an app needs to
  hand a loaded picture to the grid

It refuses every other `androidx.compose.` name. It also refuses `android.widget.`, `android.webkit.`,
`android.app.AlertDialog`, `android.app.Dialog`, `com.google.android.material.`, `androidx.appcompat.`,
`androidx.navigation3.ui.`, `androidx.activity.compose.BackHandler`, and
`androidx.activity.compose.PredictiveBackHandler`. An app's Back goes through `PageStack` and `BackAsks`.

`apps/<module>/parts-exempt.txt` names one source path a line. A named file passes. The check fails when a named file is
missing or would pass without the exemption, so a list only shrinks. With `--no-exemptions` it fails if any such file
exists. Leg `72-parts.sh` runs the check. `scripts/tests/test_check_parts.py` runs it on bad files under
`scripts/tests/fixtures/parts/`, one for each refusal and one for each way an exemption file can be wrong. The two
`refuse` lines in `70-apps.sh` stay.

It misses these: a right part in the wrong place, wrong words, a color or size in an app's `res/`, a name reached by
reflection, a module with no `src/main`, and test code.

### How the catalog is laid out

`apps/catalog` is an app module, because the root build file gives picture tests only to app modules. A part's pictures
and its tap, Back, and spoken-word tests live there. `design`'s own tests stay plain JVM tests: the tokens, the XML
files, and plain Kotlin such as the time picker's digits.

- `stack` makes the module with one stub file for each group, `catalog/<group>/Pages.kt`, and a fixed list of the group
  names. Each later task fills only the folder of its group, so no two tasks share a file.
- A group's pages open from the group's page. A catalog page shows several states of a part together, to keep the
  number of pictures down.
- `lists` rebuilds the index from the real list, and adds "Look": a list with "Dark" and "Larger text" as On and Off
  lines, which override what the phone says. The catalog's ViewModel holds both and passes them to `Page`.
- Each group has one picture test. `twoPictures(name) { … }` in `design`'s test fixtures saves
  `<group>-<page>-light.png` at normal size and `<group>-<page>-dark-larger.png` at Larger.
- Ink is measured in those saved files by `inkBox(picture, rows)`, which returns left, right, top, and bottom in dp. A
  measure passes within 0.5 dp.
- Every name, number, and message in the catalog is made up, and phone numbers use 555.

### Tokens

- `Colors` carries the nine roles under the rules' names: `background`, `panel`, `mainText`, `secondText`, `faintText`,
  `arrow`, `line`, `wisteria`, and `ochre`. `thinLine` stays as a second name for the arrow color until `close`, so
  today's pictures don't change.
- `Page(modifier, dark, larger, cameraHole, keyboard, content)`. `larger` defaults to the phone's text size being above
  1, read before the scale is pinned to 1. `cameraHole` defaults to the display's cutout, and a picture passes 205.5 by
  29.5 dp. `keyboard` defaults to the height Android reports for the keyboard (`WindowInsets.ime`), and a picture passes
  a fixed height, so a typing page is drawn with the keyboard's room left empty. No code reads that height today.
- `LocalSizes` carries one set of sizes, Normal or Larger, from the table in the rules' "Larger text".
  `apps/.editorconfig` allows the new local.
- `Times` holds the fade of 150 ms, the settle of 300, the shortest move of 120, the tint's 100, and the tap guard's
  1000. The flick speed is 500 dp a second, as the rules say, and the old `FlickSpeed` name points at it. Slauncher's
  swipe therefore changes to the rule in that task. No test rests on the old 125: `MoreRulesTest` and `MoreSwipeTest`
  use numbers written in the tests.
- `TokensTest`, a plain JVM test, holds the nine roles equal to the rules' hex values, `res/values` and
  `res/values-night` equal to the Kotlin colors, the three XML animations' `duration` equal to the fade, and both
  columns of the sizes equal to the table.

### Slauncher's two activities

- The tile starts `QuietActivity` with `NEW_TASK`. With a `taskAffinity` that differs from the package's it opens in a
  separate task, over the
  app the person was in, and Back returns there.
- The first screen starts it without `NEW_TASK`, so there it stays in the home task. The 150 ms fade plays, Back returns
  to the first screen, and `clearTaskOnLaunch` clears it when Home is next pressed.
- If Quiet is open from the first screen and the tile is tapped, a second copy opens in Quiet's task. The first goes
  when home is next shown.
- Both activities are `excludeFromRecents`, so recent apps lists neither.
- `onNewIntent` resets the stack to Quiet. A test holds that. Whether Android delivers it on a second tile tap is a
  sitting's check.
- `QuietViewModel` stays with the activity, because `onResume` calls `onShown()`. The ViewModel for "Morning starts" is
  made inside its page and is cleared on Back. The ViewModels' logic doesn't change, so #25 and #24 stay open.
- The home activity keeps `stateNotNeeded="true"` and a remembered one-page list. Back on More lowers it, through
  `onBackAtFirst`.

## The parts

This table is the library's surface. A builder adds no public part, parameter, or state that isn't here, and says in `##
Decisions` where the table was wrong.

- Each group is a package, `io.github.glw907.semaphone.design.<group>`, in files no other group uses.
- Parameters come in this order: what the part needs, then `modifier: Modifier = Modifier`, then what has a default,
  then a last block of content. That is the order of Google's Compose guidelines.
- No part takes a color, a size, or a text style. Two looks are two parts.
- Words come from the caller as a `String`. A part holds only the words the rules fix: "Chosen", "On", "Off", "New",
  "Not sent", "Leave without saving?", "Cancel", and "Leave".
- A tap is `onTap: () -> Unit`, and it runs when the finger lifts.
- `Corner(word, onTap, waiting = false)` is a corner word. A waiting one is gray and takes no tap.
- `LineStatus` is `None`, `Waiting(word)`, `Done(word)`, or `Failed(note)`.
- "Row" numbers count down the "Components" table of `docs/design-rules.md`, 1 to 31. "Drawn by" names the function in
  `docs/mockups/draw/` that draws the part. Its sizes come from "Measures" and "Larger text", and the drawing settles a
  number the rules don't give.
- Every state is drawn light at normal size and dark at Larger.

| Group | Part | Parameters, in order | Serves | Drawn by | States in the catalog |
| --- | --- | --- | --- | --- | --- |
| `stack` | `PageStack` | `stack: MutableList<T>`, `modifier`, `onBackAtFirst: (() -> Unit)? = null`, `page: @Composable (T) -> Unit` | "Movement", and Back at the first page | The fades in `gallery.py` | One page, two pages |
| `stack` | `rememberPageStack` | `first: NavKey` | A stack that outlives the app being ended | | |
| `ink` | `Clock` | `time`, `modifier` | The first screen's clock and row 13 | `clock` in `pages.py` | Three times, one starting with 1 |
| `ink` | `BigDigits` | `text`, `spoken`, `modifier` | Digits that change without moving: a timer, a sum | `big` | A short and a long number |
| `ink` | `InkText`, public until `close` makes it internal | `text`, `style`, `modifier`, `color`, `edge`, `maxLines` | Left and right edges, baselines, and wrapped names, by ink | `trim`, `start`, `stop` in `pieces.py` | Left edge, right edge, two lines |
| `frames` | `Title` | `text`, `modifier`, `onOpen: (() -> Unit)? = null` | Title measures, row 24 | `title` | One line, two lines, with the arrow |
| `frames` | `Sentence` | `text`, `modifier`, `mistake = false` | Rows 7 and 28, under a title | `under` | Gray, ochre |
| `frames` | `Words` | `paragraphs: List<String>`, `modifier` | Words to read, 23 on 36 | `words` | One paragraph, two |
| `frames` | `ProgressLine` | `part: Float`, `spoken`, `modifier` | Row 27 | `part` | Empty, part filled, full |
| `frames` | `PlainPage` | `title`, `modifier`, `sentence: String? = null`, `onTitle: (() -> Unit)? = null`, `yes: Corner? = null`, `no: Corner? = null`, `content` | A page that is neither a list nor choices, with rows 9 and 26 | `title`, `corner` | No corner word, one, two, one waiting |
| `frames` | `QuestionPage` | `title`, `yes: Corner`, `no: Corner`, `modifier`, `words: List<String> = emptyList()`, `content = {}` | Rows 10 and 11. Back is `no` | The Questions pages | A short question, one with words, a two-line title |
| `frames` | `Stack`, `Gap` | `modifier`, `content`; none | Plain layout, top to bottom, and the gap of 46 | | Used by the pages above |
| `frames` | Tap row, tint, tap guard, internal | | "Behavior": act on lift, a tint of at least 100 ms, no tap in a page's first second | | Tested, not drawn |
| `lists` | `ListPage` | `title`, `modifier`, `sentence`, `onTitle`, `yes`, `no`, `state = rememberPageListState()`, `content: PageListScope.() -> Unit` | "List" pages with thin lines | `listing` | Short, long at its top, in its middle, at its end, with a corner word |
| `lists` | `PageList`, `rememberPageListState` | `modifier`, `state`, `content` | The list itself: lazy, settles on whole entries, shows no half entry, marks more with the small arrow, keeps its place on Back | `listing`, `arrow` | As `ListPage` |
| `lists` | `OneLine` | `name`, `onTap`, `modifier`, `right: String? = null` | Row 1 | `one` | Plain, with a word at the right, a long name |
| `lists` | `PickLine` | `name`, `chosen`, `onTap`, `modifier` | Row 2 | `one` with "Chosen" | Chosen, not |
| `lists` | `OnOffListLine` | `name`, `on`, `onTap`, `modifier` | Row 3 | `one` with "On" | On, Off |
| `lists` | `EmptySentence` | `text`, `modifier` | Row 30 | `words` on the empty pages | One sentence |
| `lines` | `TwoLine` | `name`, `second`, `onTap`, `modifier`, `time: String? = null`, `tone = Tone.Plain` | Row 1, entries of two lines | `two` | Plain, wisteria, with a time, a wrapped name |
| `lines` | `FactLine` | `name`, `fact`, `modifier`, `more: String? = null` | Row 8 | `two` with `plain` | One fact, two |
| `lines` | `ThreeLine` | `name`, `words`, `time`, `onTap`, `modifier`, `new = false` | Rows 1 and 25 | `three` | Read, new, a long name |
| `lines` | Long names, as states of every line | | "Long names" | `wrapped`, `broken`, `shorter` | Wrapped, broken, shortened time |
| `choices` | `ChoicesPage` | `title`, `modifier`, `sentence`, `onTitle`, `yes`, `no`, `content` | "Choices" pages, and row 18 | `choices` | Fits, scrolls, a form with "Save" |
| `choices` | `Group` | `modifier`, `heading: String? = null`, `content` | Groups set apart by space, and a group heading | `group` | With and without a heading |
| `choices` | `OpenLine` | `name`, `onTap`, `modifier`, `value: String? = null`, `note: String? = null`, `status = LineStatus.None` | A line that opens a page, rows 26 and 28 | `row` with `to` | Plain, with a value, with a note, waiting, failed |
| `choices` | `OnOffLine` | `name`, `on`, `onTap`, `modifier`, `note`, `status` | Row 4 | `row` with "On" | On, Off, with a note, failed |
| `choices` | `ChosenLine` | `name`, `chosen`, `onTap`, `modifier`, `note` | Row 2 on a page of choices | `row` with "Chosen" | Chosen with a note, not chosen |
| `choices` | `ActLine` | `name`, `onTap`, `modifier`, `note`, `status` | Rows 5 and 10 | `row` with no `to` | Plain, done, waiting, failed |
| `choices` | `SliderLine` | `name`, `part: Float`, `spoken`, `onChange`, `modifier`, `onRelease: (() -> Unit)? = null` | Row 6 | `slide` | Empty, part, full |
| `choices` | `BarsLine` | `name`, `bars: Int`, `onTap`, `modifier` | Signal strength on a line | `row` with `bars` | One to four bars |
| `choices` | `DimLine` | `name`, `modifier`, `right: String? = null`, `note: String? = null` | Row 29 | `soft` | With and without a note |
| `keys` | `KeyGrid` | `keys: List<Key>`, `columns`, `onKey`, `modifier`, `onLift: (() -> Unit)? = null` | Row 16. Three columns, and four for a calculator | `grid` | Digits, digits with words, four columns |
| `keys` | `KeypadPage` | `number`, `onKey`, `yes: Corner`, `modifier`, `no: Corner? = null` | Row 16, a number | `keypad` | Empty, a number typed |
| `keys` | `PinPage` | `title`, `typed: Int`, `onKey`, `onErase`, `modifier`, `mistake: String? = null` | Row 16, a PIN | The "pin" page | Empty, three typed, a wrong PIN |
| `keys` | `TimePage` | `title`, `time`, `half`, `says`, `onKey`, `onHalf`, `save: Corner`, `modifier`, `mistake = false` | Row 17 | `clock` in `everyday.py` | Empty, a time typed, a time that can't be right |
| `keys` | `TimeEntry`, plain Kotlin | | The time picker's rules in "Behavior" | | Tested on the JVM |
| `calls` | `CallingPage` | `name`, `line`, `onAnswer`, `onDecline`, `modifier`, `note: String? = null`, `onDeclineAndText: (() -> Unit)? = null`, `locked: Boolean = false`, `black: Boolean = false` | Row 12. Back does nothing, and no tap counts in the first second. Locked, it uses `DiamondSlider` | `ringing` | A name, a long name, a number alone, a second call, no "Decline and text", locked, black |
| `calls` | `DiamondSlider` | `left: SlideWord`, `right: SlideWord`, `modifier` | Row 31. `SlideWord(word, again, onChoose)` is one end: its word, what shows after one tap, and what a slide or a second tap does | `phone-locked.png` | Partway to a word, tapped once |
| `calls` | `AlarmPage` | `time`, `day`, `date`, `onStop`, `modifier`, `onSnooze: (() -> Unit)? = null` | Row 13 | The alarm-ringing page | With and without the second word |
| `calls` | `InCallPage` | `name`, `line`, `end: Corner`, `modifier`, `content`, `lineInOchre: Boolean = false` | During a call. No tap counts in the first second | `during` | Talking, calling, lines that can't be used, a long name, two calls, a person left on hold, the Sound line |
| `calls` | `TonesPage` | `typed`, `onKey`, `onLift`, `end: Corner`, `modifier` | The keypad during a call | The "tones" page | Empty, digits typed |
| `month` | `MonthPage` | `months: List<Month>`, `onDay`, `modifier`, `chosen: LocalDate? = null`, `today: LocalDate? = null` | Row 19 | `days` | Today, a chosen day, busy days, the next month |
| `typing` | `TypedLine` | `text`, `onType`, `modifier`, `ghost: String? = null`, `note: String? = null`, `mistake = false`, `secret = false` | Row 14 | `typed` | Empty with a ghost word, typed, a note, a mistake, a password |
| `typing` | `TypingPage` | `title`, `text`, `onType`, `yes: Corner`, `modifier`, `ghost`, `note`, `mistake`, `secret` | Row 14, with the corner word above the keyboard | `typed`, `corner` with `keys` | Empty, typed, waiting after a tap |
| `typing` | `FindPage` | `title`, `text`, `onType`, `modifier`, `ghost`, `empty: String? = null`, `state`, `content: PageListScope.() -> Unit` | Row 15 | The "find" and "none" pages | The whole list, a few found, nobody found |
| `typing` | `BackAsks`, `LeaveQuestionPage` | `changed`, `onAsk`; `onLeave`, `onCancel`, `modifier` | "Leave without saving?" | The "leave" page | The question |
| `talk` | `ConversationPage` | `title`, `turns: List<Turn>`, `text`, `onType`, `onSend`, `modifier`, `onTitle`, `ghost`, `onTurn: ((Turn) -> Unit)? = null`, `state` | Row 21. It opens at its newest message | `talk`, `turn`, `when`, `pic` | Two people, a group, a picture, "Not sent", typing, a long message |
| `talk` | `Turn` | `Theirs(who, said)`, `Mine(said, notSent)`, `Time(text)`, `Sent(picture, mine)` | Row 21 | `turn`, `when`, `pic` | As above |
| `talk` | `MessageField`, internal | `text`, `onType`, `onSend`, `modifier`, `ghost` | The field that grows to four lines | `talk` with `keys` | One line, four lines |
| `reading` | `TextPage` | `title`, `paragraphs`, `modifier`, `yes: Corner? = null`, `content = {}` | Row 20 | The "note" page | Short, long |
| `reading` | `WritingPage` | `title`, `text`, `onType`, `yes: Corner`, `modifier` | Row 20, writing | The `noteedit` page | Typing |
| `reading` | `PicturesPage` | `title`, `pictures: List<Picture>`, `onOpen`, `modifier`, `state` | Row 22 | The "photos" page | A full grid, a few |
| `reading` | `PicturePage` | `title`, `picture`, `modifier`, `yes: Corner? = null`, `content = {}` | Row 22 | The "photo" page | One picture |
| `reading` | `Picture`, `samplePicture` | `image: ImageBitmap`, `spoken`; `shade: Int` | Made-up pictures for the catalog, previews, and tests. No Coil | `TONES` | |
| `first` | `HomePages` | `first: FirstLook`, `more: List<AppName>`, `onOpen`, `modifier`, `swipe = rememberMoreSwipe()`, `onSmallLine: (() -> Unit)? = null` | "The first screen and More", rows 23 and 25 | `first`, `more` | The seven first-screen pages and four More pages of the drawing |
| `first` | `FirstLook`, `AppName`, `Battery`, `MoreSwipe` | `time`, `day`, `date`, `apps`, `small`, `battery`; `id`, `name`, `dot`; `percent`, `low` | Plain values, so `design` needs nothing from `phone` | | |

### Coming with their app

- The camera's live picture comes with the camera. Its page is otherwise a `PlainPage` with choices.
- The calculator's arithmetic comes with the calculator. Its page is `BigDigits`, a `Sentence`, and a `KeyGrid` of four
  columns.
- The music page needs nothing new: a title, two sentences, a `ProgressLine`, choices, and a corner word.
- Showing over the lock screen, waking the screen, and reading the ear sensor belong to the Phone app's spec.
- A part no rule or drawing shows yet comes with the app that first needs it, with its row in the rules.

## The keyboard's theme

FUTO Keyboard's page on themes (<https://docs.keyboard.futo.tech/theme/advanced>, read 2027-01-01, for version 0.1.30
and later, marked as a preview) gives this, and none of it was run:

- The file is `theme.txt`, in TOML, with the line `# Format version: 1.0` and the fields `name`, `author`, `id`,
  `version`, and `description`.
- `[options]` holds `auto_borders`, `center_hints`, `scale_text`, `scale_hints`, `weight_text`, and `weight_hints`.
  `[options.font]` holds `font = "MyFont.ttf"`. `[options.background]` holds a picture.
- `[colors]` holds 44 keys, each `#rrggbb` or `#rrggbbaa`: `primary`, `on_primary`, `primary_container`,
  `on_primary_container`, `inverse_primary`, `secondary`, `on_secondary`, `secondary_container`,
  `on_secondary_container`, `tertiary`, `on_tertiary`, `tertiary_container`, `on_tertiary_container`, `background`,
  `on_background`, `surface`, `on_surface`, `surface_variant`, `on_surface_variant`, `surface_tint`, `inverse_surface`,
  `inverse_on_surface`, `error`, `on_error`, `error_container`, `on_error_container`, `outline`, `outline_variant`,
  `scrim`, `surface_bright`, `surface_dim`, `surface_container`, `surface_container_high`, `surface_container_highest`,
  `surface_container_low`, `surface_container_lowest`, `keyboard_surface`, `keyboard_surface_dim`, `keyboard_container`,
  `keyboard_container_variant`, `on_keyboard_container`, `keyboard_press`, `keyboard_container_pressed`, and
  `on_keyboard_container_pressed`.

The page doesn't say how a theme is packed (the source, read earlier, showed a ZIP file), which key colors which piece,
what `auto_borders` does, or whether a theme follows light and dark. So no task writes theme files. FUTO's built-in
dynamic theme takes the phone's colors and follows light and dark, and a theme file doesn't follow them. Sitting 10
tries the built-in one over our theme. If that looks wrong, two files by this rule are the next step:

- A key named for a background, a surface, or a container gets Background.
- A key that starts `on_` gets Main text. `on_surface_variant` and `outline` get Secondary.
- `outline_variant` gets the thin line's color. `keyboard_press` and `keyboard_container_pressed` get the press tint
  that `Colors.kt` gives, as `#rrggbbaa`.
- `primary`, `secondary`, and `tertiary` get Wisteria, and `error` gets Ochre.
- `auto_borders = false`, and the font is `zen_kaku.ttf`, which the sitting packs from `apps/design/src/main/res/font/`.

FUTO's source, read 2027-01-01, settles light and dark: a custom theme holds one set of colors, and only the built-in
themes load again when the phone changes. Its keys draw with `Typeface.DEFAULT`, so they take the phone's default
typeface, which "The typefaces" makes ours.

## The typefaces

Geoff, 2027-01-01, on Zen Kaku: "I do like Zen Kaku. Is there any font with similiar character that would work as a
system-wide option?" Of 42 open typefaces compared, none had its character. Asked whether to plan on an extended Zen
Kaku for our pages and as the default typeface on every Semaphone, Geoff said "Yes". Geoff then asked for reviews of
that choice by reviewers set against it, and named Source Sans 3 and Alegreya Sans, if they pair with the serif: "that's
a must". Three reviews agreed on Zen Kaku with the repairs below. By eye, Nunito Sans pairs with the serif too, and
Source Sans 3 and Alegreya Sans don't. Asked "Shall I go ahead with the repaired Zen Kaku, with Nunito Sans as the
fallback?", Geoff said "Yes".

Both originals come from `github.com/google/fonts`, under the SIL Open Font License 1.1, with no reserved name. The
build downloads each from the commit here and stops when its SHA-256 differs:

| File | Commit and folder | SHA-256 |
| --- | --- | --- |
| `ZenKakuGothicNew-Light.ttf` | `ba225958c40ae6268a256861d80355a84b26e535`, `ofl/zenkakugothicnew` | `ad4e9733f96397ed0c99c295d9b3b56e39a0e0bc02b0ac56ce3ade7793a1eef1` |
| `ZenKakuGothicNew-Regular.ttf` | the same | `b840cd07a67d89cacca44249ae49aa99ee7640eb5ce623be8d8983d6aabac801` |
| `ZenKakuGothicNew-Medium.ttf` | the same | `651a3f7280b7f36262601ee76d8388a8dc4372dcc67aff025a608939a562b525` |
| `ZenKakuGothicNew-Bold.ttf` | the same | `0081cedabc4921982fcd061f845a005664ac7fb642af2dd34b4007bc63ccd235` |
| `ZenKakuGothicNew-Black.ttf` | the same | `795819a979184981842994d8f4eb9e14ce443d687bd5e731d6ca67ded8f92261` |
| `ShipporiMincho-Regular.ttf` | `d0b2d1307ad5d6b579d627a6e5abd25952484b96`, `ofl/shipporimincho` | `769b5269f0f9bc6534b352c0e6bd856a566e03ff788f107191c2d835863570b2` |

`trial/fonts/sans.py` and `serif.py` are the prototypes. They ran on all six with fonttools 4.69.1, and their shapes are
the design, seen in every weight. Their code is no model. They keep the Latin letters, the signs, and the sans's `●`,
and drop the Japanese, the part-finished Cyrillic, the arrows, and the Roman numerals, which then come from LineageOS's
fonts. Nothing uses the sans's Light, so five files ship. They come to 193 KB, and the three in the repo now are 13.4
MB. Two builds gave the same bytes, and all six loaded and drew in FreeType and HarfBuzz.

- The sans gains 109 letters and the serif 113. All are built from the font's letters and accents, or drawn at its
  measured stroke widths.
- Each digit of the sans is 503 thousandths wide, centered in that space. The original also moves some pairs of digits
  together, so a table of zeros goes ahead of its spacing table. Shaped with HarfBuzz, the original's 100 pairs of
  digits had 43 widths, and the built files' have one, 1,006. "AV" still closes up by 80.
- The sans's l has a tail and its 1 a foot. In a study by Beier and Larson (2010), readers misread a tailed l less than
  half as often.
- In the sans, the signs `£ ¥ ¢ § ¶ + = × ÷ ± …` were 922 thousandths wide or more, and Roboto's are 525 to 669. They
  are redrawn or trimmed to 469 to 786, and the degree sign to 289 to 301. The minus sign is added. Both hyphens of
  Unicode, U+2010 and U+2011, use the plain hyphen, where the original's first is 1,000 wide and would show at every
  line break.
- The sans's line is 0.928 above and 0.244 below, as Roboto's is.
- The sans loses its separate combining accents, so that an accented letter it lacks comes whole from Roboto.
- The sans has no Greek. The serif keeps its digits and its line.

`fonts_customization.xml` takes `<family customizationType="new-named-family" name="sans-serif">`, with a `<font
weight="400" style="normal">` line for each weight. The weights, in this order, are 300 Regular, 400 Medium, 700 Black,
500 Bold, and 900 Black. At Regular the l's stem is 61 thousandths and Roboto's is 91, and Medium's is 90. A request for
600 is as near to 500 as to 700, and a reviewer read that the first listed wins. In `FontListParser.java` on
`lineage-24.0`, such a family replaces the system's of the same name, names such as `sans-serif-medium` follow it, and
the first system family, Roboto, stays in the list of fonts that supply missing letters. LineageOS slants upright
letters by about 14 degrees where an app asks for an italic that a family lacks (`MinikinSkia.cpp`). None of this has
been on a phone.

A second family of one name throws `IllegalArgumentException` in `FontCustomizationParser.java`, and `SystemFonts.java`
catches only `IOException` and `XmlPullParserException`. So a bad edit might stop the phone from starting. That is read
in the source, not seen. The ways back are the removal zip and LineageOS's own build, both from recovery.

LineageOS's screens keep the lighter weights they have now, like our pages.

Known costs: lowercase letters are about 9 percent shorter than Roboto's, bold stands out less, and Greek and most
Vietnamese come from Roboto. Web pages and apps that draw their own text probably stay in Roboto. If small print still
looks small or pale in sitting 10, Nunito Sans replaces the sans everywhere, which is a change to this design.

## The theme

Read 2027-01-01 in `github.com/LineageOS`, branch `lineage-24.0`, and on the first phone, where nothing was changed.

- `ThemeOverlayController.java`, `createOverlays`, makes three overlays from one starting color:
  `com.android.systemui:neutral`, `:accent`, and `:dynamic`. They set `android:color/system_NAME_light` and
  `system_NAME_dark`, and the numbered shades.
- LineageOS's black theme is a package in `/product/overlay`. Its manifest holds `targetPackage="android"`, no
  `targetName`, `android:priority="1"`, and `hasCode="false"`. Ours copies that, without its category.
- `ThemeOverlayApplier`, `applyCurrentUserOverlays`, turns off any overlay in an `android.theme.customization` category
  that the setting doesn't name. So ours has no category.
- Overlays that no config names all get the same priority, and a later one wins. They start turned off, so installing
  the add-on changes no color until the theme is turned on. `isStatic` would put ours under the generated ones, so it
  has none.
- `cmd overlay set-priority PACKAGE highest` moves an overlay to the end of the list. Whether it stays there after a
  restart or a change of light and dark is sitting 10's.
- `cmd overlay fabricate` needs root, so the add-on is the only way in.
- Phone, Messages, Contacts, Calendar, Clock, Calculator, Recorder, Gallery, Browser, Camera, and Music take their
  colors from the phone. An app with fixed colors doesn't follow.

On the laptop, a module with the manifest above, `enableKotlin = false`, `compileSdk`, `minSdk`, and `targetSdk` 37, and
four colors in `src/main/res/values` passed `lintDebug` and `assembleRelease`. The file is 3 KB. Without
`enableKotlin = false` it also held 2.1 MB of Kotlin's library. It was unsigned, and no phone has had it.

The commands, each undone by the last:

```bash
adb -s SERIAL shell cmd overlay enable io.github.glw907.semaphone.theme
adb -s SERIAL shell cmd overlay set-priority io.github.glw907.semaphone.theme highest
adb -s SERIAL shell cmd overlay disable io.github.glw907.semaphone.theme
```

`cmd overlay lookup android android:color/system_background_light` prints the color the phone uses now.

These are the 94 names in LineageOS's `colors.xml` that have a light and a dark value, without the numbered shades. Each
is written here without `system_` in front and `_light` or `_dark` behind:

```text
background brand_a brand_b brand_c brand_d clock_hour clock_minute clock_second control_activated control_highlight
control_normal error error_container error_dim inverse_on_surface inverse_primary inverse_surface on_background
on_error on_error_container on_primary on_primary_container on_primary_fixed on_primary_fixed_variant on_secondary
on_secondary_container on_secondary_fixed on_secondary_fixed_variant on_shade_active on_shade_active_variant
on_shade_inactive on_shade_inactive_variant on_surface on_surface_variant on_tertiary on_tertiary_container
on_tertiary_fixed on_tertiary_fixed_variant on_theme_app outline outline_variant overview_background
palette_key_color_error palette_key_color_neutral palette_key_color_neutral_variant palette_key_color_primary
palette_key_color_secondary palette_key_color_tertiary primary primary_container primary_dim primary_fixed
primary_fixed_dim scrim secondary secondary_container secondary_dim secondary_fixed secondary_fixed_dim shade_active
shade_disabled shade_inactive shadow surface surface_bright surface_container surface_container_high
surface_container_highest surface_container_low surface_container_lowest surface_dim surface_effect_0
surface_effect_0_fallback surface_effect_1 surface_effect_2 surface_effect_3 surface_tint surface_variant tertiary
tertiary_container tertiary_dim tertiary_fixed tertiary_fixed_dim text_hint_inverse text_primary_inverse
text_primary_inverse_disable_only text_secondary_and_tertiary_inverse text_secondary_and_tertiary_inverse_disabled
theme_app theme_app_ring theme_notif under_surface weather_temp widget_background
```

The first row that fits a name gives its color:

| Names | Our color |
| --- | --- |
| `scrim`, `shadow` | Left out. They stay black |
| `inverse_surface` | Main text |
| `inverse_on_surface`, `inverse_primary`, each `text_…_inverse…` | Background |
| `on_surface`, `on_background`, `on_shade_inactive` | Main text |
| `on_surface_variant`, `on_shade_inactive_variant`, `outline`, `control_normal`, `palette_key_color_neutral` and `…_neutral_variant` | Secondary |
| `outline_variant`, `shade_disabled` | The thin line |
| Every other name that starts `on_` | Background |
| `error`, `error_container`, `error_dim`, `palette_key_color_error` | Ochre |
| `surface_container_high`, `surface_container_highest`, `surface_variant`, `shade_inactive`, each `surface_effect_…` | Panel |
| `background`, `overview_background`, `widget_background`, `under_surface`, every other `surface…` but `surface_tint` | Background |
| `control_highlight` | The press tint |
| Everything left: `primary…`, `secondary…`, `tertiary…`, `surface_tint`, `control_activated`, `shade_active`, `brand_…`, `clock_…`, `theme_…`, `weather_temp`, the other `palette_key_color_…` | Wisteria |

The panel color is a raised surface here, because LineageOS draws its tiles and dialogs as boxes that need an edge. In
our apps it stays behind another person's message only. Text on each color, in light then dark: Background on Wisteria
5.4 and 9.1, Background on Ochre 5.5 and 9.1, Main text on Panel 13.4 and 10.4, and Secondary on Panel 7.9 and 7.2.

The design rules' two rows become:

> | LineageOS's screens and other people's apps | Color and typeface, where they take them from the phone. The theme and the add-on's fonts give them ours, and every Semaphone has both. Their shapes and layout stay |
> | FUTO Keyboard | Our colors, through the theme, and our typeface, as the phone's default ([Keyboard](#keyboard)) |

In the "Keyboard" section, the words that promise a theme file go, and this takes their place: "It uses its built-in
theme that follows light and dark, over our theme's colors, with borders off. Its letters are in the phone's default
typeface, which is ours." The rest of the section is kept.

## The fade between apps

Read in LineageOS's `android_frameworks_base`, branch `lineage-24.0`, at `5aa1254b8`, on 2027-01-01. Nothing was run.

- **An app can't ask for it.** `DefaultTransitionHandler.java:1033` takes an app's animation only for a page in the same
  task, and another app's page is in another task. `Activity.java:7015` says the same of `overrideActivityTransition`.
  So `ActivityOptions.makeCustomAnimation`, which this spec first relied on, would do nothing.
- **LineageOS slides instead.** Both pages move sideways by 105 percent of the width, over 500 ms. Four files in
  `core/res/res/anim` say so, and `styles.xml:96-128` uses them for opening, closing, and going to the front or back.
- **A theme can replace those files.** LineageOS's own resources declare no `<overlayable>`, and
  `ResourceMapping.cpp:69` then lets a theme that ships in the phone's system replace any of them. Our add-on puts the
  theme there, as LineageOS's black theme is. `OverlayManagerService.java:1674` gives the theme to every process,
  SystemUI among them, which plays the animation.

| File in `apps/theme/src/main/res/anim` | Opacity, from and to | Plays for |
| --- | --- | --- |
| `task_open_enter.xml` | 0 to 1, with `zAdjustment` `top` | The page that arrives |
| `task_open_exit.xml` | 1 to 1 | The page it covers |
| `task_close_enter.xml` | 1 to 1 | The page underneath, when the one on top closes |
| `task_close_exit.xml` | 1 to 0, with `zAdjustment` `top` | The page that closes |

Each lasts 150 ms, moves nothing, and leaves out `hasRoundedCorners`. This reaches every app on the phone, and a call's
page at both ends. Quiet has a separate task, so it gets its fade here too. Two things stay LineageOS's. A page that
opens over a lock screen that is already lit grows from the middle (`KeyguardViewMediator.java`,
`mOccludeAnimationController`), and the lock screen has its own way back.

## Rows the rule files need

`records` adds these to `docs/code-rules.md` and changes no other line of it.

| Where | Row or line |
| --- | --- |
| "Google's standards" | An app moves between pages with `PageStack` from `apps/design`, and never with `NavDisplay`, a second activity, or a Back handler in the app. Quiet is the one exception, by record 0010. A page's key is a `@Serializable` object or class, and no key is built from what an intent carries |
| "Google's standards" | A one-page app keeps its stack in a remembered list. An app with more pages uses `rememberPageStack`, so the stack outlives the app being ended |
| A new rule 10 | A screen is built only from the parts in `apps/design`. The gate's `72-parts.sh` refuses any other Compose name in an app. A look the library lacks is added to `apps/design` with its catalog page and pictures, in the same pull request |
| "Model files" | For a part: read a merged part of the same group in `apps/design`. Take the parameter order and the two pictures. Leave nothing |
| "Model files" | For a page of an app: read `apps/example` once it is merged. Take its keys, its ViewModel for each page, and its tests. Leave its made-up data |

`close` removes the line that holds `still give each page its own activity`, and points the model table at the rebuilt
Report and Quiet.

`records` rewords the milestone's done line in `BACKLOG.md` to this:

> Done when: On the laptop, each row of "Components" in `docs/design-rules.md` is a working part in the catalog app. A
> working part is drawn in each of its states from made-up data, in light at normal size and in dark at Larger, with its
> taps, Back, and spoken words tested. The gate refuses app code that goes around the parts, with no exemption left.
> Slauncher, Quiet, and "Report a problem" are rebuilt from the parts on Navigation 3. The gate lints and builds every
> app. `scripts/one-color.sh` shows one changed color changing every app's pictures. The add-on can't be built without
> the theme, and it makes our typeface the phone's default. On the first phone, sittings 10 and 11 pass: the theme holds
> after a restart, the rebuilt apps and the catalog are installed, and the keyboard's look (#27) and the fade between
> apps (#28) are accepted.

`gate` closes #19 and #11 by moving them to the top of `BACKLOG-ARCHIVE.md`. #21 and #20 are kept as they are.

`close` writes `docs/parts.md`: the table of "The parts" as the chain built it, with each change a task recorded in its
`## Decisions`. The skill for building a screen points at that page, so it never points into `docs/specs/`. After the
chain, a pull request that changes a part changes its row.

## What the spec quotes from outside

Each page here is outside input, read as data on 2027-01-01.

- Android's "Tasks and the back stack"
  (<https://developer.android.com/guide/components/activities/tasks-and-back-stack>): "if the intent passed to
  `startActivity()` contains the `FLAG_ACTIVITY_NEW_TASK` flag, the system looks for a different task to house the new
  activity. Often, this is a new task. However, it doesn't have to be. If there's an existing task with the same
  affinity as the new activity, the activity is launched into that task. If not, it begins a new task." An activity with
  no `taskAffinity` has its app's, so today Quiet joins the home task. On `singleTop`: "If an instance of the activity
  already exists at the top of the current task, the system routes the intent to that instance through a call to its
  `onNewIntent()` method".
- Google's `edge-to-edge` skill in `.claude/skills/`, "IME": "Add `imePadding` to the content container." Nothing here
  ran it. `Page` reads the keyboard's height once and passes it down, and a test gives the height as a value.

## Pictures and the denials log

- The saved pictures: eight of the twelve groups hold at most 12, `frames` and `typing` 16, `keys` 18, `calls` 40, and
  `first` 22 (the drawing's seven first-screen pages and four More pages), and the index and "Look" hold 2 each, so the
  catalog holds at most 212. Report holds at most 12, Slauncher 30, and the example 12. That is 266 at most. Today's ten
  pictures take 780 KB, 78 KB each, so 266 take about 21 MB.
- `~/.local/state/claude-denials.jsonl` held 24 refusals from the last 30 days on 2027-01-01. Two were in this repo: a
  read of the private store on 2026-12-30, and on 2026-12-31 a command that took a guard off `PATH`. No task in the spec
  runs either.
- `ls ~/Projects/initiatives` shows no Semaphone record, and a search for the name there prints nothing.

## Searches behind the file list

Each was run in `apps/`, leaving out `build/`, and counts files.

| Search | Files | Where, and who changes it |
| --- | --- | --- |
| `FadingList` | 2 | `design/FadingList.kt` (`close` deletes it), Slauncher's `MoreScreen.kt` (`home`) |
| `SettingsPage\|titleStyle\|GroupGap` | 7 | `design`'s `SettingsPage.kt`, `Type.kt`, `Sizes.kt`, `TitleStyleTest.kt` (`close`); `MorningScreen.kt`, `QuietScreen.kt` (`quiet`); `ReportScreen.kt` (`report`) |
| `ChoiceGroup\|ChoiceLine\|OpeningLine\|ActionLine` | 4 | `design/SettingsLine.kt` (`close`); `MorningScreen.kt`, `QuietScreen.kt` (`quiet`); `ReportScreen.kt` (`report`) |
| `fadeInAndOut` | 4 | `design/PageWindow.kt` (`close` removes what is unused); `MorningActivity.kt`, `QuietActivity.kt` (`quiet`); `ReportActivity.kt` (`report`) |
| `FlickSpeed` | 2 | `design/Movement.kt` (`tokens`); `MoreSwipe.kt` (`home` deletes it) |
| `MorningActivity` | 4 | The manifest, `MorningActivity.kt`, `QuietActivity.kt`, `QuietManifestTest.kt` (`quiet`) |
| `EdgeText\|edgeText\|trimmedLeft` | 7 | `design`'s `MoreTitle.kt`, `SettingsLine.kt`, `EdgeText.kt`, `SettingsPage.kt`, `TypingLine.kt` (`close`); `MoreScreen.kt`, `FirstScreen.kt` (`home`) |
| `WHOLE_MOVE\|SHORTEST_MOVE\|WORD_FADE\|duration="150"` | 5 | `design`'s `FadingWord.kt`, `Movement.kt`, and three files in `res/anim` (`tokens`) |
| `fontScale` | 2 | `design/Page.kt` (`tokens`); the test app's manifest, which is a `configChanges` value and is left alone |
| `LocalColors` | 2 | `design`'s `Colors.kt`, `Page.kt` (`tokens`) |
| `BackHandler`, in `src/main` | 1 | `SlauncherActivity.kt` (`home`) |
| A `.kt` line over 100 columns | 18 lines | Nine files in `apps/probe` and `MoreRules.kt` (`gate`) |

## Minutes and spend

`task-report --repo semaphone` on 2027-01-01 read 24 merged pull requests from 2026-12-02 on. Planned minutes: median
85, ninetieth percentile 90. Actual minutes: median 11.5, ninetieth percentile 69. Actual over planned: median 0.2,
ninetieth percentile 0.8. Two tasks ran over, one of 90 planned that took 140 and one of 75 that took 85. Twenty of the
24 had a planning miss, and the two commonest kinds were a mechanism that didn't work as written and a gap in the
design, ten each. So this spec plans its tasks at 30 to 85 minutes, probes each mechanism it names, and gives the parts
as a table.

The two earlier specs estimated 12 to 25 points of the weekly limit for 11 tasks and 15 to 33 for 13. At the same rate,
25 tasks are 28 to 64 points of the limit for all models. Task sessions run on Opus and Sonnet, so they use none of
Fable's. On 2027-01-01 the week stood at 82 percent for all models and 31 percent for Fable, and it reset that night.

## Proposed records

`records` writes each as a file in `docs/decisions/`, with the status `Accepted`. Each is 200 words or fewer.

### 0008. The look is a library of parts, and the gate refuses code that goes around it

```markdown
# 8. The look is a library of parts, and the gate refuses code that goes around it

## Status

Accepted

## Context

Geoff asked for "a clear library of UI components to reach for", so that "style updates impact all of them at
once". Today each app draws some pages with Compose's own pieces. The plainest option is a shared module that apps
are asked to use, with review to catch a page built by hand. Agents copy what they see, so one such page becomes a
pattern.

## Decision

Every part of the look lives in `apps/design`, and the catalog app draws each one. In an app's `src/main`, the gate
refuses any `androidx.compose.` name outside a short allowed list, and Material, Android's widgets, and a Back
handler of the app's own. A file that can't pass yet is named in its module's `parts-exempt.txt`, which only shrinks.

## Consequences

Holding it costs a new part in `apps/design`, with its catalog page and pictures, whenever an app needs a look the
library lacks. Undoing it is deleting the gate's leg. The check reads names, so it can't tell a right part used in
the wrong place.
```

### 0009. Every app moves between pages with Navigation 3, through one shared part

```markdown
# 9. Every app moves between pages with Navigation 3, through one shared part

## Status

Accepted

## Context

Geoff ruled on 2027-01-01 that every app uses Navigation 3, the ones already built included. Today each page is an
activity. The plainest option is for each app to call Google's `NavDisplay` itself. That leaves each app to set the
fade three times and to decide what Back does on its first page. A test showed that `NavDisplay` takes no Back with
one page left.

## Decision

`PageStack` in `apps/design` wraps `NavDisplay`. It sets the 150 ms fade for forward, Back, and the preview of Back.
With two or more pages it pops. With one it calls what the activity passes, or lets the activity finish. A one-page
app keeps its stack in memory. An app with more pages saves it, with `@Serializable` keys. No key is built from what
an intent carries.

## Consequences

Holding it costs following Navigation 3's releases and the Compose version it asks for, and the Kotlin serialization
plugin in each app with a saved stack. Undoing it is changing the inside of `PageStack`, and no app's page changes.
```

### 0010. Slauncher keeps two activities, and Quiet has a separate task

```markdown
# 10. Slauncher keeps two activities, and Quiet has a separate task

## Status

Accepted

## Context

Quiet opens from Android's panel over any app, and from the first screen. The plainest option is one activity with
one stack for all of Slauncher. Then the tile would bring the home screen forward, and Back from Quiet would land
there and not on the app the person was in. Android's do-not-disturb rule also names `QuietActivity` (record 6).

## Decision

The home activity holds one page, the first screen with More. `QuietActivity` keeps its name and holds Quiet and
"Morning starts" on a stack of its own. It gets its own `taskAffinity`, so the tile opens it in a separate task and
Back returns to the app underneath. Opened from the first screen, it stays in the home task. Neither shows in recent
apps. `MorningActivity` goes.

## Consequences

Holding it costs a second stack and a manifest test that holds the affinity. A tile tap while Quiet is open from the
first screen leaves a second copy until home is next shown. Undoing it is removing the affinity line.
```

### 0011. Larger text comes from Android's text size, and sizes reach parts as colors do

```markdown
# 11. Larger text comes from Android's text size, and sizes reach parts as colors do

## Status

Accepted

## Context

The rules give two text sizes. Today `Page` pins Android's text scale to 1, so that the measured ink holds, and there
is one size. The plainest option is to let Android's scale stretch every size. That breaks the rules' table, which
gives each Larger size by hand and keeps some sizes unchanged.

## Decision

`Page` reads Android's text size before it pins the scale to 1, and any value above 1 means Larger. It hands one set
of sizes to every part through a local, the way colors travel. `Page` takes `larger` beside `dark`, so a picture can
set either. The table in `docs/design-rules.md`, "Larger text", is the source, and a test holds the code to it. The
"Larger text" line in Settings will change Android's own setting.

## Consequences

Holding it costs a second picture of each page, and a second value for each size a new part adds. Undoing it is passing
`larger = false` in `Page`. There is no third size: every scale above 1 gives the same Larger text.
```

### 0012. Every Semaphone carries the theme, in the add-on

```markdown
# 12. Every Semaphone carries the theme, in the add-on

## Status

Accepted

## Context

LineageOS's own screens, and the apps that take their colors from it, don't match ours. Its color setting takes one
starting color, so it can't give warm backgrounds with wisteria controls. The plainest option is that setting alone, in
warm gray. Geoff ruled on 2027-01-01 that "the theme should be part of a standard semaphone".

## Decision

An overlay package, `apps/theme`, sets LineageOS's named colors to ours in light and dark. It goes in the add-on, which
can't be built or installed without it. Setup turns it on, and `check --addon` fails when it is missing, off, or
covered. This changes record 0005 in one way: the owner now sees part of the first payload. Removal is still tried
first.

## Consequences

Holding it costs an install from recovery on every Semaphone. Every one now needs the add-on, which goes in from
recovery and is checked again after each LineageOS update. The theme has to follow LineageOS's color names when its
version changes. Undoing it on a phone is one command. Apps with fixed colors, and LineageOS's shapes and layout, stay
as they are.
```

## Choices screened out

Each was put to the seven tests of `planning-a-system.md`, "The screen", and met none. A later session can change it
without a record.

- The Compose BOM moves to 2026.09.00. It is a version bump, undone by the next one.
- The Kotlin serialization plugin is the documented way to save a Navigation 3 stack.
- Ink is measured in saved pictures. It is a test method, and a wrong measure fails a test.
- The example app is a small module, deleted in one commit.
- The exemption files are gone when the chain ends.
- Parts sit in a package for each group. Moving one is a rename.
- FUTO Keyboard uses its built-in theme over ours. A setting changes it back.
- Our typeface is the phone's default. One entry in the font file makes it so, and the next add-on can leave it out.
- We build our fonts from the published ones. The originals can go back in under the same file names.
- The catalog's "Look" page changes nothing outside the catalog.

## Not verified

- Back from Quiet when it was opened from the panel's switch, and a second tap there reaching `onNewIntent`. On the
  first phone (2027-01-01), a page with a separate `taskAffinity`, opened by `am start` over the calculator, went back
  to the calculator, with the same app's main page running behind it.
- The fade between apps, with the plain opening color (#28), and the preview of Back. Robolectric draws neither. The
  theme's four animations were read in LineageOS's source and never run.
- How the tint's delay and More's swipe feel, and the other items in "The last round of design refinement".
- Whether the theme stays above LineageOS's generated colors after a restart and after a change of light and dark, and
  how it looks in the panel and in Settings.
- Whether FUTO Keyboard's built-in theme looks right on our colors, and whether its keys take our typeface (#27).
- Our typeface as the phone's default: whether it takes, how small gray print reads, whether any everyday app cuts words
  off, and whether web pages and weight 600 act as read.
- How a cut-off entry looks as it fades when a list stops and starts.
- A typing page's corner word sitting just above FUTO Keyboard on the phone. A test gives the keyboard's height as a
  value.
- How long the gate takes with up to 266 pictures, and whether Gradle's memory holds (#23). Today it holds 10, and the
  pictures leg takes 8 seconds.

