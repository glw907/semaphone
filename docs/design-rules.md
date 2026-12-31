# Design rules

These rules hold for every part of Semaphone that a person sees. Read them before you draw a screen, write a word on
one, or review either. Geoff, 2026-12-31: "as we establish UI/UX conventions, they need to become standard across all
parts of Semaphone to the greatest extent possible."

`phone-software-notes.md` holds the rulings and studies behind them. Where the two disagree, this file wins. Anything
marked proposed is Claude's until Geoff rules on it.

## Where they apply

| Part | What it follows |
| --- | --- |
| Slauncher, the settings app, and any later app of ours | Everything here |
| The startup screen | Color and type |
| The owner's web page | Color, typefaces, words, failure, and access. It follows the light or dark of the device it is open on. Its sizes are set in its own spec |
| The laptop tool | Words and failure |
| LineageOS's own screens and other people's apps | Nothing here. They aren't restyled |

- A new screen uses a pattern that is already here. A new pattern is added here first, with its reason, and then every
  screen it fits uses it.
- In the apps, a piece that two screens share is built once, in `apps/design`: the page, the title, a line that can be
  tapped, the fading end of a list, the times of each movement. A second copy in an app is a defect.
- One thing has one name on the phone, on the web page, and in the laptop tool.

## Color

| Use | Dark | Light |
| --- | --- | --- |
| Background | `#151310` | `#DFD9D1` |
| Panels (light one proposed) | `#221F1C` | `#EAE4DD` |
| Main text | `#D0CDCA` | `#1F1C19` |
| Secondary text | `#AEABA6` | `#47423C` |
| Thin lines, slider tracks, and arrows | `#6B6660` | `#7E7870` |
| Wisteria: switches that are on, sliders, the selected item | `#C3AED4` | `#614B73` |
| Ochre: low battery, update ready, missed call or text | `#D3B178` | `#6A4F13` |

- Wisteria is for everyday and ochre for attention.
- Color never carries the meaning alone. A word or symbol always goes with it.
- Every part has a light and a dark version. The phone changes between them at sunset and sunrise.

## Typefaces

| Typeface | Use |
| --- | --- |
| Shippori Mincho (serif) | The time, app names on Slauncher, and page titles |
| Zen Kaku Gothic New (sans) | Everything else |

The apps use these sizes, in sp, and no others without a reason written here: sans 20, 23, 25, 28, and 34, and serif 30,
48, and 144. A title too wide at 48 is 40.

## Page layout

This is the layout of every settings page.

Geoff approved this layout for every settings page on 2026-12-30: "This looks much better", then "Yes" to four
refinements. Sizes are for a screen 411 wide and 914 tall, with text in sp and the rest in dp. Every page is drawn in
`docs/mockups/settings-pages-1.png`, `settings-pages-2.png`, and `morning-starts.png`. Names, numbers, and ringtones
there are made up.

| Part | Rule |
| --- | --- |
| Title | Serif 48 on a line of 57, left 32, top 54, with no line under it. A title too wide for the page is 40 |
| List | Starts at 155, with margins of 32 |
| Line | 64 high (10.2 mm), with the name in sans 34 |
| Gap | 44 under the title and between groups. No other gap size |
| Word on the right | Sans 23, on the name's baseline, ending at the right margin. Medium weight in wisteria or ochre |
| Arrow | 8 by 14 in the thin line color, out in the right margin, so that all words end at one edge |
| Slider | On the name's line, 158 wide. The track is 5 thick and the filled part 7 |
| Note | Sans 20, one line, close under the name it explains |
| Line on its own | Only on purpose, as Reset is, so that nobody taps it by accident |

- Closeness makes things [look grouped](https://uva.theopenscholar.com/michael-kubovy/publications/lawfulness-grouping-proximity-0).
  That was tested with patterns of dots, not lists. The exact sizes are our judgment.
- Lines pass the [10 mm minimum](https://www.w3.org/WAI/GL/mobile-a11y-tf/wiki/Summary_of_Research_on_Touch/Pointer_Target_Size)
  for tapping, and fall short of the 11.4 mm suggested for older adults.
- **One text size (Geoff, 2026-12-30):** "We can just have a single size like the light phone." Nobody can change it on
  the phone, on the web page, or at setup, so no screen needs a larger layout. Text inside other apps stays at Android's
  normal size.
- Proposed: a list too long for the screen, such as nearby networks, scrolls under the title. It fades over 56 at an
  end only when more lies past it, as Slauncher's More page does.

Slauncher shares the margins, the title's place, the start of the list, and the 64 rows of its More page.
A longer list on More closes its lines up to as little as 48, then starts at 135, so that a usual number of apps fits
one screen. Past that it scrolls (Geoff, 2026-12-31). The 48 line is under the 10 mm that other lines pass. Its own
measures are in `specs/2026-12-30-first-milestones-research.md`, "Approved screens".

## Line spacing

**A line is at least 1.5 times as high as its text size (Geoff, 2026-12-31).** It holds on every screen, for one name
in each line. The first screen is 48 in 72, More is 30 in 48 at its closest, and a settings line is 34 in 64. When a
list won't fit, lower the text size or let it scroll. Never close the lines past the rule.

The number comes from the screens Geoff approved and our judgment. [Web guidance](https://www.w3.org/WAI/WCAG22/Understanding/visual-presentation.html)
asks 1.5 for running text, which a list of names isn't.

## Words

- States are words, such as On, Off, and Automatic. There are no switches (Geoff, 2026-12-30: "Words only.").
- A word that shows something is on, connected, or chosen is wisteria in the medium weight. "Off" stays gray in the
  regular weight.
- A name is the plain word its owner would look for. "Time zone" is one, because someone with a wrong clock looks for
  that.
- Sentences are short, plain, and in one voice.
- A symbol appears only where it is clearer than a word, such as Wi-Fi strength.

## Behavior

Geoff, 2026-12-30: "you can use whatever 'invisible polish' is possible in an Android context." The numbers are
proposed.

### Touch

- The whole width of a line can be tapped, and so can the full height of a slider's line.
- A pressed line gets a faint tint within 85 ms, with no ripple.
  [One thesis](https://theses.gla.ac.uk/7075) puts good visual feedback at 30 to 85 ms.
- A line acts when the finger lifts, and does nothing if the finger slides off first.
- A volume slider plays its sound when released. Brightness changes during the drag.

### Movement

- Slauncher's "More" moves up and becomes the title of the page it opens (Geoff, 2026-12-31). It looks the same in both
  places. The rules are in the first milestones' research, "Swiping up to More".
- Every other page changes with one fade of 150 ms, and Back does the same. A changed word, such as Off to On, fades
  in place.
- With animations turned off in LineageOS, nothing fades. Compose reads that setting (`WindowRecomposer.android.kt`).
- Scrolling stops at the end without stretching (`LocalOverscrollFactory` set to null).
- Going back returns to the same place in the list.

### Opening

- An app opens on its own background color with no logo. Slauncher asks for this when it opens an app
  (`ActivityOptions.setSplashScreenStyle`).
- A page draws once, with its values already in place. Nothing pops in or moves a line.

### Letters and digits

- Titles and names line up by the visible edge of their first letter. The typefaces leave different space before a "W"
  than before a "B".
- Digits in both typefaces have different widths, and neither has an equal-width set. A number that changes while
  on screen gets a fixed space for each digit.
- The colon in the time sits low beside the digits. Raise it to their middle, about an eighth of the text size.

### When something fails

- A line that can't change goes back to its true state and says why in a note.
- Say what happened, then what to do: "Couldn't join Home. Check the password."

## Access

Taken from the Android section of `ehmo/platform-design-skills` (MIT), keeping only what the build or a picture test can
check:

- Anything a person taps is at least 48 by 48 dp.
- Small text has at least 4.5 to 1 contrast and large text at least 3 to 1. The colors here are well past both.
- Nothing is cut off at the one text size. An app whose name doesn't fit gets a shorter one in the setup file (Geoff,
  2026-12-31).
- A screen reader reads each line as one item: its name, its state, and what a tap does.
- Status bar symbols match light or dark. Nothing sits under the camera or the navigation buttons.
- Holding or swiping is never the only way to do something.

**To prove on the phone:** the plain opening color with other apps, no dropped frames at 120 Hz, and the tint's delay.

## Allowed differences

| Difference | Reason |
| --- | --- |
| Slauncher's "More" is small, gray, and in the sans, though it is a title | Geoff, 2026-12-31: "the title should draw less attention than the actual apps." |
| App names are in the serif, and settings lines in the sans | Geoff approved both pictures |
| "More" moves, though nothing else does | Geoff asked for it, and it shows where the page came from |
