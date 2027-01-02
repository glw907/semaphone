# Code rules

These rules hold for all code in `apps/` and `tool/`. Read them, and the model for each file you are about to write,
before you write it. The first screens set the pattern that every later one copies, so they have to be excellent. Geoff,
2026-12-31: "This initial round of code sets the standard going forward."

He asked for rules that can be checked and for real code to copy the shape of, because Claude Code "doesn't do well with
abstract standards." A rule marked "build" fails the gate when it is broken. A reviewer holds the rest.

## Structure of the apps

1. Two apps, Slauncher and settings, share two libraries. `design` holds the look, and `phone` holds every call to
   Android or LineageOS. `apps/probe` and `apps/report` are two more apps. `apps/probe` is the test app. It uses neither
   library, and it is thrown away after part two. `apps/report` uses `design` and not `phone`, so that none of `phone`'s
   permissions reach its manifest.
2. A screen draws what it is given and reports taps. A `*Screen.kt` file never imports `android.` (build).
3. Colors, sizes, and type come only from `design` (build, for raw colors and stock Material parts).
4. A piece that two screens share is built once, in `design`. `design-rules.md` lists them under
   "Components".
5. Each thing read from the phone is one interface in `phone`, with one real class and one stand-in for tests. The clock,
   the battery, the app list, and each setting are examples. `apps/probe` and `apps/report` each keep what they read
   from the phone behind one interface of their own, with a stand-in, and not in `phone`.
6. A value that changes is a `Flow`. It sends the current value at once, then each change, and it stops listening when
   nobody is reading.
7. Decisions live in plain Kotlin that a test can call without a phone. Each has a test for its ordinary case and its
   edges.
8. The first stage has no database, network code, or dependency-injection framework. The one exception is
   `apps/report`, which sends a report to GitHub with the platform's own connection class.
9. The version list names only what a module uses.
10. A screen is built only from the parts in `apps/design`. The gate's `72-parts.sh` refuses any other Compose name in
    an app. A look the library lacks is added to `apps/design` with its catalog page and pictures, in the same pull
    request.

### Google's standards

Claude and new developers copy the code they see, so every example here has to be good Android code (Geoff, 2026-12-31:
"our library should include examples that are exemplars of Google's Android coding standards."). Check a new part of
`design`, and a new screen, against these pages:

| For | Google's page |
| --- | --- |
| Kotlin | [Kotlin style guide](https://developer.android.com/kotlin/style-guide) |
| A part in `design` | [Compose component API guidelines](https://github.com/androidx/androidx/blob/androidx-main/compose/docs/compose-component-api-guidelines.md) |
| Any Compose function | [Compose API guidelines](https://github.com/androidx/androidx/blob/androidx-main/compose/docs/compose-api-guidelines.md) |
| A screen, its state, and its data | [Architecture recommendations](https://developer.android.com/topic/architecture/recommendations) |
| Colors, type, and sizes | [Custom design systems in Compose](https://developer.android.com/develop/ui/compose/designsystems/custom) |

- A part in `design` does one thing. It takes a `modifier`, is given its state, and reports taps. It has a doc comment
  with a sample, and a preview in light and dark. Two looks are two parts, never one part with a style setting.
- A screen has one `ViewModel` with one state value, read with `collectAsStateWithLifecycle`. The inner function draws
  that state and knows nothing of the `ViewModel`.
- Tests use stand-ins we write, not a mocking library.
- Our apps pass dependencies by hand, which Google accepts for simple apps, so there is no Hilt.
- Every app moves between its pages with Navigation 3 (Geoff, 2027-01-01).
- An app moves between pages with `PageStack` from `apps/design`, and never with `NavDisplay`, a second activity, or a
  Back handler in the app. Two apps have a second activity: Quiet's, by record 0010, and `CallActivity`, which shows a
  call over the lock screen from a process of its own, by record 0015. A page's key is a `@Serializable` object or class,
  and no key is built from what an intent carries.
- A one-page app keeps its stack in a remembered list. An app with more pages uses `rememberPageStack`, so the stack
  outlives the app being ended.

## Style

- Kotlin follows Android's published style: 4 spaces, lines of at most 100 columns. ktlint 2 checks it, with the
  Compose rules of `mrmans0n/compose-rules` (build). Fix what it finds. Don't silence a rule without its reason beside it.
- A comment says why, or states a contract the code can't show.
- A name says what a thing is in the words of the screen: `Battery`, `missedCall`. No `Manager`, `Helper`, or `Utils`.
- A function that can fail says how. Nothing catches every exception, and nothing prints an error and carries on.
- Python in `tool/` follows the `standards:python-conventions` skill.

## Model files

Take the shape, and write the code for this project. Read each at the commit named under the table.

| For | Read | Take | Leave |
| --- | --- | --- | --- |
| Anything watched in `phone` | nowinandroid: `core/data/.../util/TimeZoneMonitor.kt` and `ConnectivityManagerNetworkMonitor.kt` | An interface and one class. `callbackFlow` registers, sends the current value, and unregisters in `awaitClose` | Hilt, and its tracing calls |
| A stand-in for tests | nowinandroid: `core/testing/.../util/TestNetworkMonitor.kt` and `repository/TestUserDataRepository.kt` | A small class with the same interface that a test can push values into | Mocking libraries |
| A screen's state and its test | nowinandroid: `feature/settings/impl/.../SettingsViewModel.kt` and `SettingsViewModelTest.kt` | One state value made from flows, and a test that reads like the feature | Hilt |
| A screen file | nowinandroid: `feature/foryou/impl/.../ForYouScreen.kt` | A thin outer function that collects state, an inner one that only draws, and previews | Its 606 lines, Material, and analytics |
| The swipe to More | androidx: `compose/foundation/foundation/samples/.../AnchoredDraggableSample.kt`, the `LayoutDependentAnchors` and `Progress` samples | Anchors set from the measured size, and one progress number that drives the drawing | Its looks. It doesn't cover a scrolling list |
| Listing and opening apps | Trebuchet: `model/ModelLauncherCallbacks.kt`, and `loadAllApps` in `model/LoaderTask.java` | Which `LauncherApps` calls and callbacks to use | Its shape: the task queue, work profiles, shortcuts, and install progress |
| Missed calls and texts | Trebuchet: `notification/NotificationListener.java` | Which listener calls to use, reading the current notifications again on connect, and which ones earn a dot | Its shape: the static instance and the message handlers |
| Switches and sliders on LineageOS | `LineageOS/android_frameworks_base`, `lineage-24.0`, `packages/SettingsLib/Spa` | How each reports itself to a screen reader | Material |
| Installing updates, later | `GrapheneOS/AppStore`, `core/InstallTask.kt` | Not read yet. Read it before relying on it | |
| The add-on's scripts | `LineageOS/android_vendor_lineage` at `b160d7818d890f7737cfa8f5e64bbc8b47cd6da4`: `prebuilt/common/bin/backuptool_ab.sh`, `backuptool_ab.functions`, and `50-lineage.sh` | The stages a script is called with, where the new slot is mounted, and how the product block is found and made writable | Its handling of older script versions |
| What recovery gives a zip | `LineageOS/android_bootable_recovery` at `c0d862b4094df9890755dee23f05617d5bd37132`: `install/install.cpp:340-375` | The three arguments, and the pipe for messages | |
| A line with a state word, and a line that is one of a set | `LineageOS/android_frameworks_base` at `a13cf5bff16adc794aabde96c1855f2851fcbd4f`: `packages/SettingsLib/Spa/spa/src/com/android/settingslib/spa/widget/preference/SwitchPreference.kt` and `RadioPreferences.kt` | The role, state, and label each gives a screen reader | Material, and the switch and the round mark: ours are words |
| An alarm that survives a restart | `LineageOS/android_packages_apps_DeskClock` at `3061ca2ac906e84a4bb53cf900efca96a2c2c09d`: `src/com/android/deskclock/AlarmInitReceiver.java` | Which broadcasts to answer, and setting the alarm again from saved state | Its wake lock and its database |
| A part | A merged part of the same group in `apps/design` | The parameter order and the two pictures | Nothing |
| One page of an app | `apps/report`: `ReportScreen.kt` and its tests | An outer function that collects state, an inner one that only draws, its previews, and its pictures | Nothing |
| A page whose lines change something on the phone | `apps/slauncher`: `QuietScreen.kt` and `QuietViewModel.kt` | A state that is null until everything is read, so the page draws once, and a fresh read for each tap | Its separate activity, which only Quiet needs |
| An app with several pages | `apps/example` | Its keys, its ViewModel for each page, and its tests | Its made-up data |

- nowinandroid is `android/nowinandroid` at `2982e63cb691ad49cd009aab43dc206fee6699c2`.
- androidx is `androidx/androidx` at `35c039a510f61d107b3d6d3abc110e730960613d`.
- Trebuchet is LineageOS's launcher, `LineageOS/android_packages_apps_Trebuchet` at
  `893f247c0e6768ec09288eb95c7b700af1cbf98b`. Its paths start at `src/com/android/launcher3/`. That is the newest branch
  on GitHub, for LineageOS 22.2.

`gh api "repos/OWNER/REPO/contents/PATH?ref=COMMIT" -H "Accept: application/vnd.github.raw"` prints one file. Read it, and
never run it. Our own merged code becomes the model once a file of that kind is in `apps/`.

## Code from other projects

Semaphone is under the MIT license, by Geoff's choice on 2026-12-31. That holds only while no code under the GPL gets in.

- Don't copy or adapt code under the GPL or AGPL, and don't write our version with it open. Olauncher, mLauncher, and
  Kvaesitso are GPL 3, and MindTheGapps is GPL 2.
- Code under Apache 2.0 or MIT can carry over. The file names its source and license at the top, and the license text
  goes in `licenses/`. The model files above are Apache 2.0, except GrapheneOS's, which is MIT.
- A new library is under Apache 2.0, MIT, or BSD.

## Olauncher

Olauncher inspired the look and feel, and the README credits it. Slauncher takes none of its code. Geoff, 2026-12-31: "we
need to be unafraid to re-write any parts of olauncher that are poorly coded."

- Its app list, `getAppsList` in `helper/Utils.kt`, shows why. One function reads preferences, asks Android, renames,
  filters, and sorts, and each failure is caught, printed, and ignored.

## Improving the parts

Geoff, 2027-01-01: "we should be looking to find holes or weaknesses in the library to improve every time we use it to
build something", "as opposed to just building around it", and "that should be ongoing request for everthing we build, so
that the componenet library improves and evolves over time." So each piece of work that uses `apps/design` does this:

1. Before planning a page, read the open backlog items tagged `#parts`. Mend the ones this work would meet.
2. While building, note each place where a part is missing, wrong, or awkward to use.
3. Mend the part in `apps/design`, in the same piece of work, and check every app that uses it. A new part, or a new look
   for an old one, also follows "When a rule doesn't fit" in `docs/design-rules.md`.
4. When the mend is too big for the work in hand, or another session is changing that part, log it in the backlog,
   tagged `#parts`, with the part and the page that needed it. Until it is mended, the page uses the nearest part as it
   is. It never gets a private copy or a workaround.
5. When the work teaches something about ease of use, build it into the part, so that every app gets it. Geoff,
   2027-01-02: "We also need to make sure that we're codifying good usability principles in the component library as we
   discover them." Write it in three places:
   - In `docs/design-rules.md`, as a rule with its number, and a link to the study or the word "judgment".
   - In the part, as its only way to work. A page that can't pass a keypad height can't pass a wrong one. The comment on
     the value gives the reason in a line.
   - In a test, where a machine can check it. `aThumbReachesEveryKey` in `KeysMeasuresTest.kt` is the model.
6. Say what was found, mended, and logged in one commit's message, on a line that starts `Parts:`. It goes directly
   above `Co-Authored-By:`, with no blank line between, or Git doesn't see it. Write `Parts: nothing found` when that is
   true. The gate refuses a change to an app without that line. A pull request repeats it under `## Decisions`.

The reviewer looks for a workaround in the app that the `Parts:` line doesn't mention, and reports it as a gap.

## In a pull request

`## Decisions` names the model each new kind of Kotlin file followed and what it left out. The reviewer reads the new
files beside those models.
