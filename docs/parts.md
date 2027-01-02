# The parts

Every screen in Semaphone is built from the parts on this page. They are in `apps/design`, and an app draws with nothing
else. The Catalog app, in `apps/catalog`, shows each one in its states, and `apps/example` is a whole app built from them.

To find a part, decide what the page does by "Components" in `design-rules.md`, then look here for the part that does it.
If none fits, follow "Improving the parts" in `code-rules.md`. A change to a part changes its row here too.

## How the parts are called

- Each group is a package, `io.github.glw907.semaphone.design.` and the group's name.
- Parameters come in this order: what the part needs, `modifier`, what has a default, then a block of content.
  A part that holds other parts can have its content last with no default.
- No part takes a color, a size, or a text style. Two looks are two parts.
- Words are a `String` from the app. A part brings words itself only where every app says the same thing, such as
  "Chosen", "On", "New", or "Leave without saving?".
- A tap is `() -> Unit`, and it runs when the finger lifts. Two parts act at the touch instead: `TonesPage`, and a
  `KeyGrid` that is given `onLift`.

In the tables, a parameter with no type is a `String`, a tap, a `Modifier`, or a block of content. `= null` marks one
that can be left out.

## The page around a screen

These are in the package `io.github.glw907.semaphone.design` itself.

| Part | Parameters, in order | Use it for |
| --- | --- | --- |
| `Page` | `modifier`, then values that it reads from the phone, and `content` | Once in each activity, around everything. It gives the parts their colors and sizes, for light or dark and for Larger text |
| `PreviewPage` | `dark: Boolean`, `modifier`, `larger = false`, `keyboard = 0.dp`, `content: @Composable BoxScope.() -> Unit` | A `@Preview` of a screen. For a page that is typed on, pass `DrawnKeyboard` as `keyboard` |
| `ComponentActivity.setUpBars` | None | In `onCreate`, to hide the status bar and let the page show behind LineageOS's buttons |
| `Activity.fadeInAndOut` | None | In `onCreate`, for the fade when the app opens and closes |

## stack

| Part | Parameters, in order | Use it for | In the catalog |
| --- | --- | --- | --- |
| `PageStack` | `stack: MutableList<T>`, `modifier`, `onBackAtFirst = null`, `page: @Composable (T) -> Unit` | Moving between pages, with the fade and Back | One page, two pages |
| `rememberPageStack` | `first: NavKey`, `vararg above: NavKey` | The stack of an app with several pages. It outlives the app being ended | |

## frames

| Part | Parameters, in order | Use it for | In the catalog |
| --- | --- | --- | --- |
| `PlainPage` | `title`, `modifier`, `sentence = null`, `onTitle = null`, `yes: Corner? = null`, `no: Corner? = null`, `content` | A page that is neither a list nor choices | No corner word, one, two, one waiting |
| `QuestionPage` | `title`, `yes: Corner`, `no: Corner`, `modifier`, `words = emptyList()`, `warning = null`, `content = {}` | Asking before something is done. Back does what `no` does | A short question, one with words, a two-line title |
| `Corner` | `word`, `onTap`, `waiting = false` | A word in a bottom corner. A waiting one is gray and takes no tap | With the pages |
| `Title` | `text`, `modifier`, `onOpen = null` | A title outside the page parts. With `onOpen` it has an arrow | One line, two lines, with the arrow |
| `Sentence` | `text`, `modifier`, `mistake = false` | Gray words under a title, or ochre ones for a mistake | Gray, ochre |
| `Words` | `paragraphs: List<String>`, `modifier`, `warning = null` | Words to read. `warning` is a last paragraph in ochre, for a loss that can't be undone | One paragraph, two |
| `ProgressLine` | `part: Float`, `spoken`, `modifier` | Waiting with a known end | Empty, part filled, full |
| `Stack` | `modifier`, `content` | Parts one under another | With the pages |
| `Gap` | None | The space between two things that differ | With the pages |

## lists

A page of things of one kind, with thin lines between them.

| Part | Parameters, in order | Use it for | In the catalog |
| --- | --- | --- | --- |
| `ListPage` | `title`, `modifier`, `sentence = null`, `onTitle = null`, `yes: Corner? = null`, `no: Corner? = null`, `state = rememberPageListState()`, `content` | The whole page. Its content is `entry { }` for one line and `entries(items, key) { }` for many | Short, long at its top, middle, and end, with a corner word |
| `PageList` | `modifier`, `state = rememberPageListState()`, `content` | The list alone, inside a `PlainPage`. It rests on whole entries and marks more with an arrow | As `ListPage` |
| `rememberPageListState` | `firstEntry = 0` | Keeping a list's place, or opening it at an entry | |
| `OneLine` | `name`, `onTap`, `modifier`, `right = null` | A line that opens something | Plain, with a word at the right, a long name |
| `PickLine` | `name`, `chosen: Boolean`, `onTap`, `modifier` | Picking one of several | Chosen, not chosen |
| `OnOffListLine` | `name`, `on: Boolean`, `onTap`, `modifier` | Picking any number | On, off |
| `EmptySentence` | `text`, `modifier` | A page with nothing on it yet | One sentence |

## lines

Entries of two and three lines, for a `ListPage`.

| Part | Parameters, in order | Use it for | In the catalog |
| --- | --- | --- | --- |
| `TwoLine` | `name`, `second`, `onTap`, `modifier`, `time = null`, `tone = Tone.Plain` | A name with something under it, such as a call. `Tone` is `Plain`, `Wisteria` for on, or `Ochre` for missed or new | Each tone, with a time, long names |
| `ThreeLine` | `name`, `words`, `time`, `onTap`, `modifier`, `new = false` | A name and the start of what they wrote | Read, new, a long name |
| `FactLine` | `name`, `fact`, `modifier`, `more = null` | A fact that can't be tapped | One fact, two |

## choices

A page of things that differ, with space between them and no lines.

| Part | Parameters, in order | Use it for | In the catalog |
| --- | --- | --- | --- |
| `ChoicesPage` | `title`, `modifier`, `sentence = null`, `onTitle = null`, `yes: Corner? = null`, `no: Corner? = null`, `content` | The whole page, or a form with "Save" in its corner. It scrolls to the first line that failed | Fits, scrolls, a form |
| `Group` | `modifier`, `heading = null`, `content` | Lines that belong together | With a heading, without one |
| `OpenLine` | `name`, `onTap`, `modifier`, `value = null`, `note = null`, `status = LineStatus.None` | A line that opens a page. It has an arrow | Plain, with a value, with a note, waiting, failed |
| `ActLine` | `name`, `onTap`, `modifier`, `note = null`, `status = LineStatus.None` | Doing something right here, or opening a question | Plain, done, waiting, failed |
| `OnOffLine` | `name`, `on: Boolean`, `onTap`, `modifier`, `note = null`, `status = LineStatus.None` | Turning something on or off | On, off, with a note, failed |
| `ChosenLine` | `name`, `chosen: Boolean`, `onTap`, `modifier`, `note = null` | Picking one of a few | Chosen, not chosen |
| `SliderLine` | `name`, `part: Float`, `spoken`, `onChange: (Float) -> Unit`, `modifier`, `onRelease = null` | Setting an amount, from 0 to 1 | Empty, part filled, full |
| `BarsLine` | `name`, `bars: Int`, `onTap`, `modifier` | A network and how strong it is | One to four bars |
| `DimLine` | `name`, `modifier`, `right = null`, `note = null` | What can't be used now, and why | With a note, without one |

`LineStatus` says what became of the last tap. It is `None`, `Waiting(word)`, `Done(word)`, or `Failed(note)`.

## typing

| Part | Parameters, in order | Use it for | In the catalog |
| --- | --- | --- | --- |
| `TypingPage` | `title`, `text`, `onType: (String) -> Unit`, `yes: Corner`, `modifier`, `ghost = null`, `note = null`, `mistake = false`, `secret = false` | Typing one name or password, with the corner word above the keyboard | Empty, typed, waiting, a mistake, a secret |
| `FindPage` | `title`, `text`, `onType: (String) -> Unit`, `modifier`, `ghost = null`, `empty = null`, `state = rememberPageListState()`, `content` | Finding in a long list | The whole list, a few found, nobody found |
| `TypedLine` | `text`, `onType: (String) -> Unit`, `modifier`, `ghost = null`, `note = null`, `mistake = false`, `secret = false` | A typed line on another page, such as a form | Empty, typed, a note, a mistake, a password |
| `BackAsks` | `changed: Boolean`, `onAsk` | Asking before Back loses what was typed | A name that was changed |
| `LeaveQuestionPage` | `onLeave`, `onCancel`, `modifier` | That question | The question |

## keys

| Part | Parameters, in order | Use it for | In the catalog |
| --- | --- | --- | --- |
| `KeypadPage` | `number`, `onKey: (Char) -> Unit`, `yes: Corner`, `modifier`, `no: Corner? = null` | Typing a phone number | Empty, a number typed |
| `PinPage` | `title`, `typed: Int`, `onKey: (Char) -> Unit`, `onErase`, `modifier`, `mistake = null` | Typing a PIN | Empty, three typed, a wrong PIN |
| `TimePage` | `title`, `time`, `half: String?`, `says`, `next: Set<Char>`, `onKey: (Char) -> Unit`, `onErase: (() -> Unit)?`, `onHalf`, `save: Corner?`, `modifier`, `mistake = false` | Picking a time | Empty, typed, a time that can't be right |
| `TimeEntry` | `start: LocalTime?`, `is24Hour: Boolean` | What is typed on a `TimePage`. It has most of what that page asks for | Empty, typed, a mistake |
| `movedEnd` | `start: LocalDateTime`, `end: LocalDateTime`, `newStart: LocalDateTime` | The end of an event whose start moved | Tested, not drawn |
| `mistakeInEnd` | `start: LocalDateTime`, `end: LocalDateTime` | What is wrong with an event's end, or null | An end before the start |
| `KeyGrid` | `keys: List<Key>`, `columns: Int`, `onKey: (Key) -> Unit`, `modifier`, `onLift = null` | Any other keys, such as a calculator's. `Key.Blank` leaves a place empty | Digits, digits with words, four columns |
| `Key` | `face`, `spoken = face`, `isOn = true` | One key of a grid | |

## calls

| Part | Parameters, in order | Use it for | In the catalog |
| --- | --- | --- | --- |
| `CallingPage` | `name`, `line`, `onAnswer`, `onDecline`, `modifier`, `note = null`, `onDeclineAndText = null`, `locked = false`, `black = false` | A call coming in. Back does nothing, and no tap counts in the first second | A name, a long name, a number alone, a second call, no "Decline and text", locked, black |
| `DiamondSlider` | `left: SlideWord`, `right: SlideWord`, `modifier` | Answering a locked phone. `CallingPage` has it already | Partway to a word, tapped once |
| `SlideWord` | `word`, `again`, `onChoose` | One end of the slider: its word, and what it says after one tap | |
| `InCallPage` | `name`, `line`, `end: Corner`, `modifier`, `lineInOchre = false`, `content` | During a call | Talking, calling, lines that can't be used, a long name, two calls, a person on hold, the Sound line |
| `TonesPage` | `typed`, `onKey: (Char) -> Unit`, `onLift`, `end: Corner`, `modifier` | The keypad during a call | Empty, digits typed |
| `AlarmPage` | `time`, `day`, `date`, `onStop`, `modifier`, `onSnooze = null` | An alarm ringing | With "Snooze for 10 minutes", without it |

## month

| Part | Parameters, in order | Use it for | In the catalog |
| --- | --- | --- | --- |
| `MonthPage` | `months: List<Month>`, `onDay: (LocalDate) -> Unit`, `modifier`, `chosen: LocalDate? = null`, `today: LocalDate? = null` | Picking or looking at a day | Today, a chosen day, both, the next month |
| `Month` | `month: YearMonth`, `busy = emptySet()` | One month, and its days with something on them | |

## talk

| Part | Parameters, in order | Use it for | In the catalog |
| --- | --- | --- | --- |
| `ConversationPage` | `title`, `turns: List<Turn>`, `text`, `onType: (String) -> Unit`, `onSend`, `modifier`, `onTitle = null`, `ghost = null`, `onTurn: ((Turn) -> Unit)? = null`, `state = rememberLazyListState()` | Messages back and forth. It opens at the newest | Two people, a group, a picture, "Not sent", typing, a long message, a short talk |

A `Turn` is one thing in a conversation: `Theirs(who, said)`, `Mine(said, notSent = false)`, `Time(text)`, or
`Sent(picture, mine, who = null)`. `who` is null between two people.

## reading

| Part | Parameters, in order | Use it for | In the catalog |
| --- | --- | --- | --- |
| `TextPage` | `title`, `paragraphs: List<String>`, `modifier`, `yes: Corner? = null`, `content = {}` | Reading something long | Short, long |
| `WritingPage` | `title`, `text`, `onType: (String) -> Unit`, `yes: Corner`, `modifier` | Writing something long | Typing |
| `PicturesPage` | `title`, `pictures: List<Picture>`, `onOpen: (Picture) -> Unit`, `modifier`, `state = rememberLazyGridState()` | Many pictures, three across | A full grid, a few |
| `PicturePage` | `title`, `picture: Picture`, `modifier`, `yes: Corner? = null`, `content = {}` | One picture | One picture |
| `Picture` | `image: ImageBitmap`, `spoken` | A picture, and what a screen reader says for it | |
| `samplePicture` | `shade: Int` | A made-up picture for a test or a preview | |

## ink

| Part | Parameters, in order | Use it for | In the catalog |
| --- | --- | --- | --- |
| `Clock` | `time`, `modifier` | The time, as large as on the first screen | Three times, one starting with 1 |
| `BigDigits` | `text`, `spoken`, `modifier` | Digits that change without moving, such as a timer or a sum | A short number, a long one |

## first

Only Slauncher needs these.

| Part | Parameters, in order | Use it for | In the catalog |
| --- | --- | --- | --- |
| `HomePages` | `first: FirstLook`, `more: List<AppName>`, `onOpen: (String) -> Unit`, `modifier`, `swipe = rememberMoreSwipe()`, `onSmallLine = null` | The first screen and More, with the swipe between them | The first screen in eight states, More in three |
| `FirstLook` | `time`, `day`, `date`, `apps: List<AppName>`, `small: SmallLine?`, `battery: Battery?` | What the first screen shows | |
| `AppName` | `id`, `name`, `dot = false` | One app, with a dot for something new | |
| `SmallLine` | `name`, `end = ""`, `dot = false` | The line for what is running or soon to start. `end` is the part that is never cut short | |
| `Battery` | `percent: Int`, `low = false` | The battery | |
| `rememberMoreSwipe` | None | A `MoreSwipe`, which tells whether More is open and can open or close it | |

## Waiting for their app

- The camera's live picture comes with the camera. Its page is otherwise a `PlainPage` with choices.
- The calculator's arithmetic comes with the calculator. Its page is `BigDigits`, a `Sentence`, and a `KeyGrid` of four
  columns.
- The music page needs nothing new. It is a title, two sentences, a `ProgressLine`, choices, and a corner word.
