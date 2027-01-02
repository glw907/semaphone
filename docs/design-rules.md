# Design rules

Semaphone should be calm, beautiful, and easy to use, and a person who has learned one page should be able to use any
other. Read this file before you draw a screen, write a word on one, or review either. It is for Claude and for any
developer who joins the project.

Two rulings from Geoff, both 2026-12-31, set the aim:

- "as we establish UI/UX conventions, they need to become standard across all parts of Semaphone to the greatest extent
  possible."
- "We need to make sure everthing is logical and consistant, so that once a person learns the Semaphone UI/UX idiom,
  it's easy for them to use any part of the phone."

An aim can't be checked, so each section below holds rules that a page either meets or fails. To design a page:

1. Find the closest page in the pictures under [Pages already drawn](#pages-already-drawn).
2. Decide whether it is a list or a set of choices ([Page layout](#page-layout)).
3. Take every part from [Components](#components).
4. Run the [page check](#page-check).
5. If nothing here fits, follow [When a rule doesn't fit](#when-a-rule-doesnt-fit).

`phone-software-notes.md` holds the rulings and studies behind the older rules. Where the two disagree, this file wins.
Geoff approved the pages on 2026-12-31. Exact sizes come from those pages and are our judgment, except where a study is
linked. None of the pages has been tried on a phone. [What the research says](#what-the-research-says) lists the studies
the look was checked against.

## Where they apply

| Part | What it follows |
| --- | --- |
| Slauncher, the settings app, and every later app of ours | Everything here |
| An app someone else builds for Semaphone | Everything here, and it passes the same checks |
| FUTO Keyboard | Our colors, through the theme, and our typeface, as the phone's default ([Keyboard](#keyboard)) |
| The startup screen | Color and type |
| The owner's web page | Color, typefaces, words, failure, and access. It follows the light or dark of the device it is open on. Its spec sets its sizes |
| The laptop tool | Words and failure |
| LineageOS's screens and other people's apps | Color and typeface, where they take them from the phone, and the fade between apps. The theme and the add-on's fonts give them ours, and every Semaphone has both. Their shapes and layout stay |

- A new screen uses a pattern that is already here. A new pattern is added here first, with its reason, and then every
  screen it fits uses it.
- In the apps, a piece that two screens share is built once, in `apps/design`. A second copy in an app is a defect.
- Our apps are built together from that one copy, so that one change of style reaches all of them (Geoff, 2026-12-31).
  An app never sets a color, a text size, or a spacing for itself.
- One thing has one name on the phone, on the web page, and in the laptop tool.

## What a person learns once

These hold on every page. A page that breaks one teaches the person something false about the others.

| What they see | What it always means |
| --- | --- |
| Thin lines down the page | Every line here does the same kind of thing |
| Space between groups | These lines do different things, and the ones close together belong together |
| A small arrow in the right margin of a line, or beside a title | Tapping opens another page |
| A line of choices with no arrow | Tapping changes it or does it right here |
| A gray sentence under the title | How things stand now. Nothing to tap |
| A serif word at the bottom right | The page's one main action, or "yes" |
| A serif word at the bottom left | "No", or taking back what you just did |
| Wisteria (purple) | This is on, or this is the one chosen |
| Ochre (yellow-brown) | This needs you |
| A small arrow at the top or bottom of the right margin | There is more that way |
| A pale panel | Someone else said this |
| The title | The words you tapped, or the person, thing, or question this page is about |

One full page shows at a time. Nothing slides up over part of a page, and no strip, banner, or bar stays on top of one
(Geoff, 2026-12-31: "our interface should be more modal than mulititasking").

## Page check

Answer each question for a new or changed page. Any "no" is a defect, or a rule to change.

1. Beside its two nearest neighbors in the pictures, does it look like the same phone? Judge it there, never alone.
2. Do its lines all do the same thing, with thin lines and no gaps, or different things, with gaps and no thin lines?
3. Does the first line sit at the same height as on the other pages?
4. Is there at most one main action, in the corner, in the main color?
5. Does every line that opens a page on a page of choices have an arrow, and no other line?
6. Is everything in wisteria on or chosen, and everything in ochre in need of attention?
7. Does each page that a tap opens carry the tapped words as its title, or the person, thing, or question it is about?
8. Is anything that can't be undone the last line, with a question page behind it?
9. Does Back return to the same place, with typed words kept or asked about?
10. Is the page drawn empty, with one entry, with too many to fit, and with the longest name likely?
11. Is it drawn when it is waiting, when it fails, and when it can't be used?
12. Does it work at night, with animations off, and read aloud?
13. Does it hold at both text sizes ([Larger text](#larger-text))?
14. Does `draw.sh` print `clean` for both ([Draw a page](#draw-a-page))?

## Color

| Use | Dark | Light |
| --- | --- | --- |
| Background | `#151310` | `#DFD9D1` |
| Panels | `#221F1C` | `#EAE4DD` |
| Main text | `#D0CDCA` | `#1F1C19` |
| Secondary text | `#AEABA6` | `#47423C` |
| Times and ghost words | `#918D87` | `#625C55` |
| Arrows, the line under typed words, and the line under More's title | `#6B6660` | `#7E7870` |
| Thin lines between entries, and slider tracks | The arrow color at 45 percent | The same |
| Wisteria: on, or chosen | `#C3AED4` | `#614B73` |
| Ochre: needs attention | `#D3B178` | `#6A4F13` |

- Wisteria marks a state, never an action. A word in the corner is never colored.
- Ochre marks a missed call, something new, a low battery, a failure, a loss that can't be undone, a person left on
  hold, or the diamond that answers a locked phone.
- Color never carries the meaning alone. A word or symbol always goes with it.
- A panel goes behind another person's message and nowhere else. Panels behind groups were tried and turned down (Geoff,
  2026-12-31: "That looks "appy" which is somethign we should avoid.").
- Every part has a light and a dark version. The phone is light from 7:00 and dark from 20:00, and the owner can change
  both times (Geoff, 2026-12-31).

## Typefaces

| Typeface | Use |
| --- | --- |
| Shippori Mincho (serif) | The time, app names on Slauncher, page titles, the corner word, keypad digits, and the time marks in a conversation |
| Zen Kaku Gothic New (sans) | Everything else in our apps. It is also the phone's default typeface, so the keyboard and other people's apps use it where they name none (Geoff, 2027-01-01) |

Both are our builds of the published fonts. Each gains the accented letters it lacks, such as ł, ğ, and ř, drawn from
its strokes and accents. In the sans, every digit has the same width, and a line is as tall as Roboto's, so text fits in
other people's apps. Its l has a small tail and its 1 a small foot, so that l, I, and 1 can't be confused. Its signs,
such as £ and +, lose the wide space they had for Japanese. Other people's apps and the keyboard get the next weight up,
because the sans is lighter than Roboto and their small print would look pale. Our pages keep Regular and Medium. Greek,
most Vietnamese, and rarer letters come from LineageOS's fonts.

There is no italic. Our apps never use one, and LineageOS slants the regular letters where another app asks for it. An
italic set can be added later without changing anything else.

The apps use these sizes, in sp, and no others, except when [Larger text](#larger-text) is on. A new size is added here
first, with its reason.

| Size | Serif | Sans |
| --- | --- | --- |
| 144 | The clock on the first screen, and the time on a ringing alarm | |
| 60 | A caller's name, or 48 when it doesn't fit | |
| 48 | Page titles, or 40 for a long one, and app names on the first screen | |
| 44 | Keypad digits | |
| 34 | The corner word, and app names on More | |
| 30 | The word More, on both of its screens | |
| 28 | | Names on lines, and a typed name or password |
| 25 | | The day on the first screen and on a ringing alarm |
| 23 | | Words to read: messages, notes, and explanations. Also "Decline and text" on a ringing page |
| 20 | Time marks in a conversation | Second lines, words on the right, times, notes, group headings, and the small line and battery on the first screen |

- Names on lines are weight 500. In a list of facts they are 400, because nothing there can be tapped. "Decline and
  text" is 400, so that "Decline" and "Answer" come first (Geoff, 2027-01-01: "I think that makes sense."). Everything
  else is 400, except a word in wisteria or ochre, which is 500.
- Typed words are the size of what they become: 28 for a name, 23 for a message.
- A title is 48 when it fits on one line at that size, and 40 when it doesn't. A number being dialed is 40 from its
  first digit, so that it doesn't shrink as it grows.

### Larger text

A line in Display, "Larger text", turns on one larger size (Geoff, 2026-12-31, choosing "Add one larger size" over "Keep
one size"). It replaces his ruling of 2026-12-30, "We can just have a single size like the light phone." There is no
third size and no slider.

Titles, app names, the clock, keypad digits, and corner words are already large, and they keep their size. Everything
else grows by about a fifth:

| | Normal | Larger |
| --- | --- | --- |
| Names on lines, and a typed name or password | 28 on 36 | 34 on 42 |
| The day on the first screen and on a ringing alarm | 25 | 30 |
| Words to read | 23 on 36 | 27.5 on 42 |
| Words in a conversation | 23 on 34 | 27.5 on 39 |
| Second lines, words on the right, times, and headings | 20 on 30 | 24 on 34 |
| Notes | 20 on 28 | 24 on 33 |
| Height of a line with one, two, or three rows of words | 60, 86, 120 | 72, 102, 142 |
| Widest message panel | 292 | 312 |

- Gaps between groups stay at 46, and margins stay at 32.
- A name too long for its line keeps the larger size and wraps ([Long names](#long-names)). Shrinking it would work
  against the person who chose Larger text.
- A second line that is too long drops the words it needs least: "last" from "last today at 2:10 PM", or the day of the
  week from "Wednesday, January 20".
- A page keeps its shape and its words. A list shows fewer lines, and choices that no longer fit scroll.
- Text inside other people's apps grows too, through Android's text size (Geoff, 2027-01-01).

## Page layout

Sizes are for a screen 411 wide and 914 tall, with text in sp and the rest in dp. All margins are 32.

### List or choices

Ask of every page: **do all its lines do the same thing?** They all open a page, all pick an answer, all turn on and
off, or all state a fact.

| | List: yes | Choices: no |
| --- | --- | --- |
| Separated by | A thin line between entries, none after the last | Space: 46 between groups, none inside one |
| Height of a line | 60, or 86 with a second line, or 120 with a third | 60, and a note adds its height below |
| Arrow on the right | Never, because its lines all act alike | On each line that opens a page, and on no other |
| Group heading | Never | Only where a group needs a name, in gray sans 20 |
| Examples | Phone, Contacts, the settings list, a person, Ringtone | Sound, Wi-Fi, Quiet, editing a person, during a call |

A list may start with a line or two that open something else, such as Keypad above the names in Call. A list of facts,
such as Device info, goes nowhere when tapped.

In a list, what a tap does has to be plain from the title and the lines themselves. Older adults in [one
study](https://ira.lib.polyu.edu.hk/bitstream/10397/105044/1/Li_Older_Adults_Use.pdf) couldn't always tell text they
could tap from text they couldn't. Watch for it on lists of facts.

Never put lines and gaps on one page. Lines looked right on pages of one kind and wrong on mixed ones, because a line
says "the next one is like this one". Closeness makes things
[look grouped](https://uva.theopenscholar.com/michael-kubovy/publications/lawfulness-grouping-proximity-0), which was
tested with patterns of dots, not lists.

A 60 line is about 9.3 mm high, over Android's 48 and under what touch research asks for. The W3C's [summary of that
research](https://www.w3.org/WAI/GL/mobile-a11y-tf/wiki/Summary_of_Research_on_Touch/Pointer_Target_Size) gives 10 mm as
a minimum and lists studies that favor 20 mm or more for some people. The line's full width can be tapped, which helps,
and Larger text makes it 72.

### Measures

| Part | Measure |
| --- | --- |
| Title | Left 32, top 54, on a line of 57. Its first letter's visible edge meets the margin. No line under it |
| First line | Its middle is at 170 on every page. It is lower only under a gray sentence or a title on two lines, and during a call, where it is at 334 |
| Gray sentence under the title | Sans 20, its top at 114. The choices under it start at 186 |
| End of a list | 742 above a corner word, 862 without one, 592 above the keyboard |
| List under a typed line | Its top at 208 |
| Arrow beside a title | In the right margin, level with the title's middle. The whole title line can be tapped |
| Corner word | On a line of 60 with its middle at 812, ending at the right margin. It can be tapped across its half of the page and no further, even when it is alone. On a locked ringing page the two words are at 750, above the line at 812 |
| Corner word while typing | Just above the keyboard, whose top is at 600 |
| Arrow on a line | 8 by 14, in the right margin, so that all words end at one edge |
| Arrow for more | 14 by 8, in the right margin, at the top and bottom of the list |
| Word on the right | Sans 20, on the name's baseline, ending at the right margin |
| Note | Sans 20 on 28, close under the name it explains |
| Slider | On the name's line, 158 wide, with a track of 5 and a filled part of 7 |
| How far along something is | A line 2 thick from margin to margin, the done part in the main color. Thinner than a slider, because a finger can't move it |
| Other person's message | Panel up to 292 wide, rounded by 12, hung 14 to the left so that its words meet the margin |
| Your message | Up to 300 wide, against the right margin, with no panel |
| Keypad | Three columns with 104 a row, starting at 292 on every page, by [Where a thumb reaches](#where-a-thumb-reaches). The calculator has four columns. Words on it, such as Undo, are serif 28 |
| Chosen day | A wisteria circle 46 wide, with a line of 1.5. Today is underlined |
| Small line on the first screen | Sans 20 in the main color, ending at the right margin on More's baseline. See [The first screen and More](#the-first-screen-and-more) |

- At rest, a list shows whole entries. It settles on one, and nothing at either end is half shown or faded.
- While a list moves, it scrolls as people expect: entries slide past both edges, cut off where the list ends. Once it
  stops, an entry that doesn't fit fades out in 150 ms, and it fades back in when the list moves again.
- A list keeps its place when Back returns to it. A conversation opens at its newest message.
- Slauncher's two screens have measures of their own, in [The first screen and More](#the-first-screen-and-more).

### Long names

Nobody can shorten a friend's name, so each place has one way to show a long one:

- **On a line:** it wraps to a second line, which adds 36 to the height, or 42 with Larger text. Anything longer ends in
  three dots.
- **For a caller:** 60 on one line, then 48 on up to two lines. A phone number with no name is 48.
- **In a title:** 48 on one line, then 40 on one line, then 40 on up to three lines, then three dots.
- The word at the right never wraps or shrinks. The name gives up the room.
- The page a line opens always shows the whole name, in its title or under it.

### What goes at the right of a line

The right side of a line of choices holds only what a tap changes or opens.

| What it is | Where it goes | Example |
| --- | --- | --- |
| A state you change by tapping | At the right, with no arrow | On, Off, Chosen |
| The result of a tap that does something once | At the right, with no arrow, until you leave the page | Copied, Sent |
| A value picked from a list | At the right, with an arrow | Ringtone, "Chime" |
| A value somebody typed | In a note under the name, with an arrow | Name, "Elizabeth Montgomery-Hale" |
| A fact about the whole page | One gray sentence under the title | "62 percent, in good health" |
| A fact about one line | A note under that line | "Turns off when nothing is connected." |

### Order in an entry

The most important words come first and look strongest, and time comes last (Geoff, 2026-12-31: "Time should be the
least critical bit of info."). In Messages that is the name, then the words, then the time in lighter gray. Words too
long for their line end at a whole word with three dots.

### Where actions go

- The page's main action is one serif word in the bottom right corner: Call, Write, Add, Edit, Save, Send, Join, End.
  The thumb reaches it with one hand.
- A question has two words, no at the left and yes at the right.
- The bottom left corner holds only Cancel, Keep, Decline, or Undo. Cancel appears only on a question page, where it
  means "no". Stopping something is a line of its own, such as "Stop the timer".
- A corner word shows only when it can do something. "Send" appears with the first letter, and "Call" with the first
  digit.
- "Save" on a form always shows. Tapped too soon, it puts an ochre note on the line that needs something and scrolls to
  it.
- While its work is going on, the corner word is a gray word, such as "Sending…". If the work fails, the word comes
  back, with an ochre note on the page.
- Anything rare, or that destroys something, is the last line of the page. On a page of choices it has an
  arrow. It opens a question page.
- There is no menu bar, title-bar button, or floating button.

One-handed taps while walking were [slowest at the top of the screen](https://arxiv.org/pdf/2512.16472) (0.97 seconds,
against 0.86 at the bottom and 0.68 in the middle). Another study points the other way. [Older adults rarely looked at
buttons at the bottom](https://ira.lib.polyu.edu.hk/bitstream/10397/105044/1/Li_Older_Adults_Use.pdf), and its authors
advise putting important buttons at the top. We chose the bottom for a phone used with one thumb, and that is a
judgment.

Watch whether people find the corner word. If they miss it, the first fix is a longer word, such as "Write a message".

## Where a thumb reaches

Before you place anything that people tap often, or one key after another, check it against these numbers. They are in
millimeters up from the foot of the phone, for a right thumb that doesn't shift its grip. A left thumb swaps the outer
columns. They come from [a study that measured how far fingers reach](https://www.medien.informatik.uni-muenchen.de/pubdb/publications/pub/le2018fingersrange/le2018fingersrange.pdf)
on a phone 152 tall and 76 wide. Ours is 152 by 73. We read them off its chart, so allow a millimeter or two.

| Column | Lowest | Highest |
| --- | --- | --- |
| Left | 27 | 105 |
| Middle | 23 | 123 |
| Right | 36 | 125 |

- The keypad starts at 292 on every page. Its rows are then 94, 77, 61, and 45 up, and every key has 9 or more to spare.
  At 230, the 1 had 2 to spare. A low keypad, starting at 364, put the last key of the bottom row out of reach.
- Leave as much to spare as the page allows. The chart is the average of 16 people aged 19 to 30, and a small hand
  reaches less.
- Keep an action that is rare and serious, such as Emergency, well clear of the keys.
- The corner words are lower than the chart's range, about 21 up. They are tapped once, at the end, so a shift of grip
  costs little there. The calculator's fifth row is about 29 up, so its right key is out of range too.

The reach is evidence. We found no study of a keypad's height, so 292 is our judgment from it. Geoff asked whether a
high keypad was good "from a usablity stadpoint" and had it moved everywhere (2027-01-02). Try it one-handed on the
phone.

## The first screen and More

Geoff calls the first screen "*the* fundamental design statement of the phone" (2027-01-01), and asked for the same
"level of design and polish" on More. Build both from these numbers. `mockups/draw/pages.py` draws them, and
`mockups/draw/check.js` measures them.

Every edge here is an edge of ink, where a letter's shape starts, and never the edge of its text box. A letter in a
typeface has a little blank space beside it, which grows with its size. Without a correction, the clock would start
farther right than the date below it.

| Part of the first screen | Measure, in dp |
| --- | --- |
| Left edge of the clock, the day, the app names, and More | 32. Round shapes reach past it: 0.75 for the clock's 0, 3, 6, 8, and 9, and about 0.4 for a letter such as C |
| Right edge of the battery and the small line | 32 from the screen's edge |
| Battery | Sans 20 in gray, with its digits centered on the camera hole. In code, read the hole's place from Android |
| Clock | Serif 144 on baseline 211 |
| Day and date | Sans 25 in gray on baselines 265 and 301. Larger text: 30, on 269 and 311 |
| App names | Serif 48 on baselines 553, 625, 697, and 769 |
| More and the small line | Baseline 841, one more even step of 72 |
| Dot after an app's name | 10 wide, 14 after the name, its center 12 above the baseline |
| Dot after the small line | 8 wide, 8 after the words, inside the margin, centered on the height of the letter beside it |

- The clock's colon is raised 18.9, so that it centers on the digits, with 13.5 of space on each side. Each pair of
  digits is moved by the amounts in `DIGITS` in `pages.py`, so that the space between them looks even. The hour and the
  colon stay still when the minutes change.
- At least 24 stays clear between More and the small line. A long name is cut at a whole word with three dots, and its
  time always shows, as in "Dinner with… at 6:30 PM".
- The time and the date never move or change for anything else.

| Part of More | Measure, in dp |
| --- | --- |
| Title | "More" in serif 30, baseline 85, in gray |
| Line under the title | 1 thick, exactly as wide as the word, 12 below its baseline |
| App names | Serif 34 in the main color. The last one stands on 841, and the rest go up from it in steps of 72 |
| Eleven or twelve apps | The steps close up so that all fit, to about 59 |
| More than twelve | The page scrolls by whole entries, with the small arrow at the right margin |

The word is the same on both screens: one typeface, one size, one left edge. Moving between them goes like this:

1. The finger pushes the word up, and the word follows it exactly.
2. The word turns from the main color to gray on the way. The line under it draws out from its left end over the last
   70 of the climb.
3. Nothing else moves. The first screen's parts fade as the word passes them, and the app names appear behind it.
4. Let go past a quarter of the way, or flick faster than 500 dp a second, and it finishes. Otherwise it returns. It
   settles within 300 ms, fast and then slowing.
5. A tap on More, and Back, run the same movement without the finger.

There is no blur, bounce, or vibration. These numbers replace the ones in
`specs/2026-12-30-first-milestones-research.md`, "Approved screens" and "Swiping up to More", where they differ.

## Line spacing

**A line is at least 1.5 times as high as its text size (Geoff, 2026-12-31).** This holds from one entry to the next,
and for words that run on. The first screen is 48 in 72, More is 34 in 72 and never closer than 51, a list is 28
in 60, and reading text is 23 in 36.

The lines inside one entry sit closer, so that they read as one thing: 28 on 36, 23 on 32, and 20 on 30. Words in a
conversation are 23 on 34, and a note is 20 on 28. When a list won't fit, let it scroll. Never close the lines
any further.

[Web guidance](https://www.w3.org/WAI/WCAG22/Understanding/visual-presentation.html) asks 1.5 for running text, which a
list of names isn't. The rest is from the screens Geoff approved.

## Components

Find the need in the first column. If the need isn't here, the component doesn't exist yet.

| Need | Use | Picture |
| --- | --- | --- |
| Go somewhere, or pick from things of one kind | List line | [Lists](mockups/design-lists.png) |
| Pick one of several | List line, with "Chosen" in wisteria under or beside the one | [Lists](mockups/design-lists.png) |
| Pick any number of one kind | List lines, each with "On" in wisteria or "Off" in gray | [Clock](mockups/design-clock.png) |
| Turn something on or off | Choice line with "On" or "Off". No switch | [Choices](mockups/design-choices.png) |
| Do something once, right here | Choice line with no arrow. "Copied" or "Sent" shows at its right until you leave | [Conversations](mockups/design-conversations-and-the-rest.png) |
| Set an amount | Slider on a choice line | [Choices](mockups/design-choices.png) |
| Show a fact | Gray sentence under the title, or a note under the line it is about | [Choices](mockups/design-choices.png) |
| Show several facts | List lines, with the fact under its name in regular weight | [Lists](mockups/design-lists.png) |
| The page's main action | Corner word | [Lists](mockups/design-lists.png) |
| A rare or destructive action | The last line, then a question page | [Choices](mockups/design-choices.png) |
| Ask before doing something | Question page, with the question as its title and two corner words | [Questions](mockups/design-questions.png) |
| A call coming in | Question page with the name at 60. Locked, a diamond on a line under the two words | [Ringing](mockups/phone-locked.png) |
| An alarm ringing | Question page with the first screen's clock, and the day and date under it | [Clock](mockups/design-clock.png) |
| Type a name or password | Typed line under the title, which shows before anyone types, and a corner word above the keyboard | [Typing](mockups/design-typing.png) |
| Find in a long list | Typed line at the top of the list, in Call, Write, and Contacts | [Typing](mockups/design-typing.png) |
| Enter a number, a PIN, or a sum | Keypad. A PIN page has a line where the PIN goes, 2 thick, so that the page isn't blank before anyone types | [Typing](mockups/design-typing.png), [Clock](mockups/design-clock.png) |
| Pick a time | Keypad under the time, with one word, AM or PM, that turns to the other when tapped | [Clock](mockups/design-clock.png) |
| Fill in several things | Page of choices. A new thing has "Save" in the corner. Changes to an old one take effect line by line. A mistake gets an ochre note on its line | [Calendar and Notes](mockups/design-calendar-and-notes.png) |
| Pick or look at a day | Month page, which scrolls through the months | [Calendar and Notes](mockups/design-calendar-and-notes.png) |
| Read or write something long | Page of text, 23 on 36 | [Calendar and Notes](mockups/design-calendar-and-notes.png) |
| Messages back and forth | Conversation | [Conversations](mockups/design-conversations-and-the-rest.png) |
| Pictures | Grid of three across, to the edges, then a page for each photo | [Pictures](mockups/design-pictures.png) |
| Show what is still running, or soon to start | The small line at the bottom right of the first screen, one thing at a time | [The first screen](mockups/design-the-first-screen.png) |
| Go from a conversation to its person | Arrow beside the title | [Conversations](mockups/design-conversations-and-the-rest.png) |
| Say that something is new | "New" in ochre before the time, or the ochre dot on the first screen, 10 wide after an app's name and 8 wide after the small line | [Lists](mockups/design-lists.png) |
| Wait, with no known end | Gray word on the line that was tapped, such as "Joining…" | [Waiting](mockups/design-waiting.png) |
| Wait, with a known end | Words and one thin line that fills. "Stop the download" is a line under it | [Waiting](mockups/design-waiting.png) |
| Say that something failed | Ochre note under the line that was tapped | [Waiting](mockups/design-waiting.png) |
| Show what can't be used now | Lighter line, with a note that says why | [Waiting](mockups/design-waiting.png) |
| Show that a page is empty | One sentence, such as "No texts yet." | [Conversations](mockups/design-conversations-and-the-rest.png) |
| Choose between two words where a touch in a pocket could act | Diamond slider. Today only a ringing page on a locked phone needs it | [Ringing](mockups/phone-locked.png) |

Semaphone doesn't use these. Reach for the replacement instead.

| Common elsewhere | Here |
| --- | --- |
| Switch, checkbox, radio button | A word |
| Tabs, bottom bar, drawer, breadcrumbs | A list, and Back |
| Dropdown, pop-up menu, dialog, sheet | A page |
| Toast, banner, tooltip, badge with a number | A note or a word on the line it is about |
| Spinner, gray placeholder shapes | A gray word |
| Card, panel behind a group, shadow, filled button | Space, or a thin line |
| Floating action button | The corner word |
| Carousel | A grid, then one page each |
| Icon beside a name, picture of a person | The name |
| Table with columns | A list of two-line entries |

## Pages already drawn

Each picture shows every page of its kind. Everyone in them is made up.

| Picture | Pages |
| --- | --- |
| [The first screen](mockups/design-the-first-screen.png) | Slauncher's first screen and More |
| [Lists](mockups/design-lists.png) | Phone, Messages, Contacts, Settings, a person, and the one-answer settings |
| [Choices](mockups/design-choices.png) | The mixed settings pages, editing a person, and a group. Its page during a call is replaced by the one below |
| [Questions](mockups/design-questions.png) | Forget, delete, and erase. Its call pages are replaced by the ones below |
| [Ringing](mockups/phone-locked.png), and with [Larger text](mockups/phone-locked-large.png) | A call coming in, on a locked phone and an unlocked one |
| [During a call](mockups/phone-calls.png), and with [Larger text](mockups/phone-calls-large.png) | One call, two calls, a person left on hold, and headphones |
| [A second call, and the sound](mockups/phone-second-and-sound.png) | A second call that would end the first, and where the sound goes |
| [Typing](mockups/design-typing.png) | Passwords, names, messages, finding, and the keypad |
| [Conversations and the rest](mockups/design-conversations-and-the-rest.png) | Conversations, a voicemail call, and empty pages |
| [Clock](mockups/design-clock.png) | Alarms, picking a time, a timer, and an alarm ringing |
| [Calendar and Notes](mockups/design-calendar-and-notes.png) | A month, an event, a form, and long text |
| [Pictures, music, and sums](mockups/design-pictures.png) | Photos, the camera, music, and the calculator |
| [Waiting](mockups/design-waiting.png) | Waiting, failing, and lines that can't be used |
| [At night](mockups/design-at-night.png) | Newer pages in the dark colors |
| [Larger text](mockups/design-larger-text.png) | Seven pages with Larger text on |

These replace the older `settings-pages-1.png`, `settings-pages-2.png`, `morning-starts.png`, and `time-zone.png`, which
stay because earlier specs cite them.

### Draw a page

Draw a new page before building it. The pages are in `docs/mockups/draw/`, in `pages.py` and `everyday.py`, made from
the parts in `pieces.py`.

1. Add the page to one of those two files, and its name to a group in `gallery.py`.
2. Run `bash docs/mockups/draw/draw.sh`. It measures every page at both text sizes. It prints what breaks a margin, a
   text size, the contrast, or a tap area, and where pieces overlap, a fact sits at the right, or a wrong word is in the
   left corner. It prints `clean` for each size when nothing does.
3. Open `docs/mockups/draw/design.html` in a browser. The first phone on it works when you tap it.
4. Run `bash docs/mockups/draw/draw.sh pictures` to save the pictures.

The script can't judge meaning. The page check does that.

## Words

- States are words, such as On, Off, and Automatic. There are no switches (Geoff, 2026-12-30: "Words only.").
- A word that shows something is on, connected, or chosen is wisteria in the medium weight. "Off" stays gray in the
  regular weight.
- One answer of several says "Chosen". One of several that can each be on says "On". "Connected" is only for a network
  or device in use.
- Each word for removing means one thing. Delete is for something you made, such as a note or a person. Forget is for a
  network or device. Clear is for history, or a sum. Erase is for the whole phone. Unblock is for a number. Undo takes
  back the last digit.
- A name is the plain word its owner would look for. "Time zone" is one, because someone with a wrong clock looks for
  that.
- Sentences are short, plain, and in one voice.
- A symbol appears only where it is clearer than a word, such as Wi-Fi strength.
- The corner word is one verb. Adding is always "Add". The screen reader says more, such as "Write a message".
- A question page asks with the thing's name: "Forget Home?", "Delete Sam?". "Yes" is the verb itself, such as "Delete",
  never "OK". "No" is "Cancel", unless a plainer word says what stays true, such as "Keep" or "Decline".
- Times are written out: "Today at 2:31 PM", "Yesterday at 3:00 PM", "Tuesday at 6:15 PM" within the past week, and then
  "Saturday, December 26". Past years add the year. A phone set to 24 hours says "Today at 14:31". Never write "10
  minutes ago", which is wrong as soon as it is read.
- A call is a sentence: "You called today at 1:15 PM", "Missed twice, last today at 2:10 PM".

## Behavior

Geoff, 2026-12-30: "you can use whatever 'invisible polish' is possible in an Android context."

### Touch

- The whole width of a line can be tapped, and so can the full height of a slider's line.
- A pressed line gets a faint tint, with no ripple, and keeps it for at least 100 ms so that a quick tap shows. [One
  thesis](https://theses.gla.ac.uk/7075) puts good visual feedback at 30 to 85 ms.
- The tint is at once on a page that doesn't scroll. In a list, it comes after Android's short wait, which tells a tap
  from the start of a scroll. Compose does this by itself.
- A line acts when the finger lifts, and does nothing if the finger slides off first.
- A volume slider plays its sound when released. Brightness changes during the drag.
- A choice takes effect when it is tapped. Typed words take effect only at the corner word.
- Back never loses typed words. A message, a note, or a report is kept as it was. A form or a typed name asks "Leave
  without saving?", with "Cancel" and "Leave". When nothing was typed, nothing is asked.
- The message field grows to four lines as you type, and then scrolls inside itself. The conversation above gives up the
  room.
- A page that opens by itself, such as a call or an alarm, ignores taps for its first second, and so does the page that
  follows "Answer". A finger already on its way down can't answer or end a call.

### Calls, alarms, and the first screen

- Back and Home during a call leave the page, and the call goes on. Back does nothing while a call or an alarm is
  ringing, because neither answer is meant. Home leaves it ringing.
- The first screen says one thing at a time about what is still going on, in the small line at the bottom right. In
  order of importance, it is a call, a reminder, a timer, Quiet, or a city chosen by hand. When that ends, or the
  reminder is opened, the next takes its place (Geoff, 2027-01-01).
- The line gives an end or a name, such as "Timer until 5:15 PM" or "In a call with Anna", and never a number that
  ticks. Tapping it opens that thing's page.
- A city chosen by hand reads "Lisbon time" there, and tapping it opens Time zone. It is a setting left on, like Quiet,
  so it comes last (Geoff, 2027-01-01). Under the date it looked like part of the date, and above the clock it was the
  first thing read.
- Music never shows there. Opening Music goes straight to the song that is playing, and opening Clock goes straight to
  a running timer.
- A reminder makes the same sound as a text. Its line, such as "Dentist at 9:30 AM", carries the ochre dot and goes when
  it is opened or when the event ends. Its words stay in the main color.
- The keypad during a call sounds each digit from the touch to the lift. Its corner word is "End", and Back returns to
  the call.
- On an unlocked phone, one tap on "Answer" or "Decline" acts. On a locked one, a diamond slides to the word, or the
  word is tapped twice, because a tap can happen in a pocket. With a screen reader on, the unlocked page always shows.
- A locked page is black and ignores touch while the sensor by the earpiece is covered.
- A call that Quiet silences leaves the screen dark and opens no page, even while the phone is in use. It shows
  afterward as missed (Geoff, 2027-01-01).
- During a call, Speaker, Mute, and Keypad come first, in the middle of the screen, and then Hold and Add a call (Geoff,
  2027-01-01: "That works."). They keep their places with a long name and with two calls. With headphones there, Speaker
  becomes "Sound", which opens a page of places.
- When the other person hangs up and someone is on hold, the page returns to the held person, with "On hold" in ochre.
  Nobody is reconnected without a tap.

### When ochre ends

Geoff approved these on 2027-01-01.

- A missed call is ochre until Phone has been opened and left. "New" is ochre until that conversation is opened.
- A failure or a low battery is ochre until it is dealt with.
- After that the words stay, in gray.

### Picking a day or a time

- The chosen day is circled, as on a paper calendar, and today is underlined, so neither depends on color (Geoff,
  2027-01-01).
- The first digit tapped replaces the time shown, and digits fill in from the right. Digits that can't come next are
  lighter and do nothing. "Save" shows only for a whole time.
- Words under the time say the same thing another way, such as "In the morning".
- Moving the start of an event moves its end by the same length. A time that can't be right is refused on its own page,
  with an ochre note such as "That's before it starts."

### Movement

Everything that moves does one of these. Anything else is a defect.

| What happens | Movement |
| --- | --- |
| A finger presses | The tint |
| A tap changes anything: a page, Back, a word, a note | One fade of 150 ms, in place |
| A finger pushes something: a list, More, or the diamond on a locked ringing page | It follows the finger, then settles within 300 ms, fast and then slowing |
| A new message arrives in an open conversation | The conversation moves up within 300 ms |
| The keyboard opens or closes | Android's movement, with the corner word riding on top of it |
| Animations are off in LineageOS | Everything changes at once |

- Slauncher's "More" moves up and becomes the title of the page it opens (Geoff, 2026-12-31).
  [The first screen and More](#the-first-screen-and-more) has the steps.
- Moving between apps, both ways, uses the same 150 ms fade. Our theme sets it, because an app can't ask for it.
- A call fades in over the app in use the same way, and fades out when it ends. On a dark screen, the page is already
  there when it lights up. On a lit lock screen, LineageOS's movement plays.
- Scrolling stops at the end without stretching (`LocalOverscrollFactory` set to null).
- Nothing moves to draw attention, and nothing loops.
- Compose reads the animation setting (`WindowRecomposer.android.kt`).

### Opening

- An app opens on its plain background color with no logo. Slauncher asks for this when it opens an app
  (`ActivityOptions.setSplashScreenStyle`).
- A page draws once, with its values already in place. Nothing pops in or moves a line.

### Letters and digits

- Every word at a margin lines up by the visible edge of its letter: titles, names, notes, and second lines at the left,
  and corner words and words on the right at the right. The typefaces leave different space before a "W" than before a
  "B". `mockups/draw/ink.py` holds the space beside each letter, and `mockups/draw/check.js` measures the result.
- The serif's digits have different widths, and it has no equal-width set. A serif number that changes while on screen
  gets a fixed space for each digit. The sans's digits all have the same width.
- The colon in the time sits low beside the digits. Raise it to their middle, about an eighth of the text size.

### When something fails

- The line that was tapped says what happened. Nothing pops up over the page.
- A line that can't change goes back to its true state and says why in a note.
- Say what happened, then what to do: "Couldn't join Home. Check the password."
- A failure that may be noticed later, such as a text that wasn't sent, stays on its line in ochre until
  it is dealt with.

### Keyboard

FUTO Keyboard is someone else's app, dressed to match (Geoff, 2026-12-31: "we'll need FUTO styled so that it works well
with the phone."). It uses its built-in theme that follows light and dark, over our theme's colors, with borders off. Its
letters are in the phone's default typeface, which is ours.

- Keys are letters on the page's background, with no boxes. Letters are sans 25 in the main color, and the other keys
  are in secondary text.
- It has a light and a dark version, made from the colors in this file.
- There is no row of suggestions, emoji, or tools above the keys. The voice key stays.

To prove on the phone: that keys without boxes are as easy to hit, and that the keyboard changes between light and dark
with the rest of the phone. In its source, an added theme doesn't follow the phone's light and dark by itself.

## Access

Most of these come from the Android section of `ehmo/platform-design-skills` (MIT), keeping only what the build or a
picture test can check:

- Anything a person taps is at least 48 by 48 dp.
- Every text has at least 4.5 to 1 contrast.
- **Two text sizes:** the normal one, and [Larger text](#larger-text). Every page is drawn and checked at both.
- At either size, only the words of a message in a list and a name over its two lines are cut off. An app whose name
  doesn't fit gets a shorter one in the setup file (Geoff, 2026-12-31).
- A screen reader reads each line as one item: its name, its state, and what a tap does. A photo is read by its date,
  such as "Photo, Sunday at 2:10 PM".
- Status bar symbols match light or dark. Nothing sits under the camera or the navigation buttons.
- Holding or swiping is never the only way to do something.

**To prove on the phone:** the 28 names and 60 lines, Larger text, the plain opening color with other apps, no dropped
frames at 120 Hz, and the tint's delay.

## What the research says

The look was checked against studies of seeing, reading, and tapping on 2026-12-31. Few studies test a phone that tries
to be used less, so the fit to Semaphone is our judgment.

| Our choice | Evidence |
| --- | --- |
| Words in place of icons | Older adults [had more trouble with icons, and labels helped](https://www.cs.ubc.ca/labs/edapt/papers/leung2011.pdf) |
| Light by day | Dark text on light [reads better at every age tested](https://docserv.uni-duesseldorf.de/servlets/DerivateServlet/Derivate-31413) |
| No suggestions above the keys | In [37,000 people's typing](https://userinterfaces.aalto.fi/typing37k), suggestions went with slower typing and autocorrection with faster. Autocorrection stays on |
| "On" and "Off" in place of a switch | Words were [read right 93 percent of the time, and a drawn switch 98](https://doi.org/10.1177/00187208261504219). We accept the small loss |
| 20 as the smallest text | On a Pixel 8a it is larger than the [smallest size read at full speed](https://pmc.ncbi.nlm.nih.gov/articles/PMC4961000) by the average healthy eye at 81. Larger text is for eyes that need more |
| Every keypad starts at 292 | A thumb [reaches all its keys there](https://www.medien.informatik.uni-muenchen.de/pubdb/publications/pub/le2018fingersrange/le2018fingersrange.pdf) without a new grip. The height itself is our judgment |
| A plain corner word | The weakest point. Plain controls [can be missed](https://www.nngroup.com/articles/flat-ui-less-attention-cause-uncertainty/), and Google's tests of its own design found [bolder buttons faster](https://design.google/library/expressive-material-design-google-research). Watch someone new use it |
| A list moves under the finger like any other, and hides a cut-off entry only at rest | Our judgment. We found no study of entries that appear whole. Pages that take over scrolling [left testers at least mildly disoriented](https://www.nngroup.com/articles/scrolljacking-101/). A cut-off entry [tells people there is more](https://www.nngroup.com/articles/principle-closure/), and at rest our arrow does that |
| Question pages before deleting | They are for [rare, serious steps](https://www.nngroup.com/articles/confirmation-dialog/), so nothing ordinary gets one |

Still open until there is code or a phone: letters on the keypad, Android's
[preview of where Back goes](https://developer.android.com/guide/navigation/predictive-back-gesture), and whether Answer
and Decline should use the whole bottom corner as their tap area.

## Allowed differences

| Difference | Reason |
| --- | --- |
| Slauncher's "More" is small and gray with a line under it, though it is a title | Geoff, 2026-12-31: "the title should draw less attention than the actual apps." The line marks it as a title, because the app names below are in the same typeface. Every other title is larger than its page's lines and has no line under it |
| App names are in the serif, and every other list is in the sans | Geoff approved both pictures |
| Slauncher's lists have no thin lines | The large serif names stand apart without them |
| "More" moves, though other titles don't | Geoff asked for it, and it shows where the page came from |
| Photos reach the edges of the screen | A picture needs no margin |
| The camera and the calculator have no title | The picture or the number needs the room, and says what the page is |
| On a locked ringing page, the corner words are above the line and not at the bottom | A tap can happen in a pocket, so the line takes the slide |
| During a call, the first line is at 334 | The thumb [reaches the middle third soonest](https://arxiv.org/html/2512.16472) |
| Android's cut, copy, and paste bar appears over selected words | Android draws it, and people already know it (Geoff, 2027-01-01) |

## When a rule doesn't fit

New apps will bring cases these rules don't cover. Geoff expects the rules to improve as that happens.

1. Look for a page already drawn that has the same problem, even in another app.
2. If a rule gives a poor page, draw the page both ways, and put each beside its neighbors.
3. If the rule is wrong, change the rule here. Then change every page it touches, in the same piece of work. One page is
   never excused alone unless Allowed differences says why.
4. A new component gets a row in Components, a drawing, and its reason. First check that two existing ones can't do it.
5. Geoff decides what it looks like. Until he has, write "proposed" beside the rule. Quote his ruling with its date.
6. When he turns something down, add a row below, so that nobody offers it again.
7. When the work teaches something about ease of use, write it here as a rule with its evidence, and build it into the
   part. "Improving the parts" in `docs/code-rules.md` says how.

Settle a question of use with a study or a common habit, never with what one person's phone holds. Say which parts are
evidence and which are judgment. Where beauty and ease of use pull apart, ease of use wins (Geoff, 2026-12-31:
"Ulimately usablity should trump beauty, but it would be ideal to have both.").

| Turned down on 2027-01-02 | Why |
| --- | --- |
| A keypad near the top of the page, to match the page beside it | Hard to reach with one thumb |
| A PIN page with nothing between its title and its keys | "It looks unfinished somehow" |

| Turned down on 2026-12-31 | Why |
| --- | --- |
| A row of actions along the bottom | It felt "tacked on" |
| A main action in wisteria, as the last line of the page | It looked wrong, and purple means "on" |
| Main actions beside the title | Hard to reach with one hand |
| Panels behind groups of lines | "appy" |
| Day headings in Messages | Light texters get a heading for every entry |
| Undo in place of a question page | It needs a message that stays over the page |
| Lists that fade at the end | Half-faded words look broken, and an arrow is clearer |
| Thin lines on pages of mixed choices | They tie together things that differ |

| Turned down on 2027-01-01 | Why |
| --- | --- |
| Several bold lines under the date for what is going on | It "looks messy and conflicts with the quiet asetic of the phone" |
| The small line in the serif, in a group of its own | "functional but ugly" |
| The small line close after the word More | It reads as "More Timer until 5:15 PM with an accidental space" |
| The reminder's dot past the right margin | It looked as if it were slipping off |
| More's title set like the app names, with nothing to mark it | "a little too much like one of the apps" |
| More's title at 20 | "Now it's tiny on the apps screen." |
| A More that changes size on its way up | It is one word in two places, so it stays one size |
| A line running from More's title to the right margin | It draws more attention than the apps |

## What the apps don't match yet

The code in `apps/` was built to the older rules. The component library, which is the next milestone in `BACKLOG.md`,
brings it level. Until then, follow this file and not the code for anything in this table.

| In the code | In these rules |
| --- | --- |
| Settings names are 34 on lines of 64, with gaps of 44 | 28 on lines of 60, with gaps of 46, or a list with thin lines |
| One text size | Two, with a "Larger text" line in Display |
| A long list fades over 56 at its end | Whole entries and an arrow |
| No corner word, question page, slider, keypad, conversation, or list entry of two or three lines | All of them |
| Quiet and Report a problem are drawn the older way | As in the pictures |
| The first screen and More have their older sizes, spacing, and movement | [The first screen and More](#the-first-screen-and-more) |
| Opening an app uses Android's movement | The 150 ms fade |
