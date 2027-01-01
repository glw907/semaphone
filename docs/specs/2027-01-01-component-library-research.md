# Component library: what is settled before its spec

This page is for the session that writes the component library's spec. It holds the design Claude described to Geoff on
2026-12-31, his words on it, and what was read in Google's guides and in FUTO Keyboard's source. Geoff hasn't confirmed
the design yet, so describe it to him again before the spec is written. The look is in `docs/design-rules.md`.

## What Geoff asked for

All on 2026-12-31, in his words:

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

- New apps use one activity with Navigation 3 (`navigation3-runtime` 1.2.2). Current apps keep one activity a page.
- An app outside this repo would need a published copy of the library. That waits until someone needs it.
- Fable at high effort writes the spec, because it settles an architecture decision.

The apps the library must serve are Phone, Messages, Contacts, Settings, Clock, Calendar, Notes, Calculator, Photos,
Music, and Camera. There is no Recorder (Geoff, 2026-12-31: "we don't need Recorder. That should be hidden/off.").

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

- Letters line up by their ink on the first screen and More. Compose can give each character its own spacing and raise
  (an annotated string), a letter's exact outline (`Paint.getTextBounds`), and the place of the camera hole.
- `PressTint.kt` and `TapRow.kt` have no shortest time yet, and the rules ask for at least 100 ms.
- The word More follows the finger and runs in reverse on Back.

## FUTO Keyboard

Read in the source of 0.1.30, and not run. Backlog item #27 has the summary. The package is
`org.futo.inputmethod.latin`. Themes are ZIP files that hold TOML. `DynamicSystem` is the built-in theme that follows
light and dark, and `keyBorders` is a separate setting. Trying either needs a phone.

## For the last round of design refinement

Geoff wants this round before the library: "we can do a final round of design refinement and then start building our
library" (2027-01-01). The first screen and More are done, so leave them alone unless he raises them. Worth looking at:

- Whether other pages meet the same test of ink, for titles, corner words, arrows, and dots. Only the first screen and
  More have been measured that way. `docs/mockups/draw/check.js` has the measuring code.
- Whether names, notes, and arrows look as settled at the larger size as at the normal one.
- Where the city note goes ("Lisbon time"). `docs/phone-software-notes.md` puts it under the date, and the first screen
  now has one small line, at the bottom right. The rules give that line an order, and the city isn't in it.
- A few people who have never seen it trying `docs/mockups/draw/` in a browser. Claude suggested this and Geoff hasn't
  answered.

These wait for a phone: letters on the keypad, the preview of where Back goes, the tap area of Answer and Decline, how
pale letters look at night, and how the movement of More feels.

## The reader call that is left

Geoff allowed two reader calls for this brainstorm: "before you recommend an approach, and before you brief the spec
writer. Each time, use the Agent tool with subagent_type general-purpose, model fable, and effort high, and a brief that
says to edit, create, and commit nothing." He added "Make no other reader call." The first is used, and its report is in
`docs/specs/2027-01-01-phone-app-research.md`. Fable stood at 26 percent of the week when it was checked on 2026-12-31,
under the 85 percent at which he wants Opus instead.
