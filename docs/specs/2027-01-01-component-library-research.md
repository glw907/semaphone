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
- The [component API guidelines](https://github.com/androidx/androidx/blob/androidx-main/compose/docs/compose-component-api-guidelines.md)
  and the [Compose API guidelines](https://github.com/androidx/androidx/blob/androidx-main/compose/docs/compose-api-guidelines.md)
  say how a part's parameters are named and ordered.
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
