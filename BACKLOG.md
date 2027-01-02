# BACKLOG

> Project issue tracker, grouped by when work happens. `/log-issue` files an item and
> `standards:backlog-sweep` checks it against the code. Closed items are in `BACKLOG-ARCHIVE.md`.
>
> Every open item ends with one `Placement:` line that matches its section: `now`, `milestone
> <name>`, `on touch <path>`, `trigger <event>`, or `unplaced`. File a new item under `## Unplaced`
> unless its placement is plain, and number it past the highest id here and in the archive. Close
> an item by moving it to the top of `BACKLOG-ARCHIVE.md`.

## Now

- [ ] **#32** Run one Gradle build at a time across worktrees `#bug` `#claude` *(2027-01-02)*
  The gate's `./gradlew` calls in `scripts/gate.d/70-apps.sh` and `75-pictures.sh` take no lock, and neither does a
  build a session starts by hand. Each build can start a Gradle and a Kotlin process with a 2 GB heap each, plus test
  workers. Sessions in several worktrees share one 9.5 GB limit on the laptop, and one command's limit is 5.1 GB. On
  the night of 2027-01-01 the kernel stopped 30 commands that way, most of them builds. Until this is fixed, gates fail
  for no fault in the code. Put every build behind one machine-wide lock. Also try compiling Kotlin inside Gradle's
  process (`kotlin.compiler.execution.strategy=in-process`), since some kills hit one command's limit, which a lock
  doesn't help. #23 holds the earlier sightings. The workstation no longer shows a desktop notice for these kills, so
  look for them with `journalctl -k -b | grep 'Memory cgroup out of memory'`.
  Placement: now.

## Milestones

The end goal is a full set of Semaphone apps (Geoff, 2026-12-31: "a full complement of semaphone apps, so that a stock
semaphone is fully clean and consistant"). That means Phone, Messages, Contacts, Settings, Clock, Calendar, Notes,
Calculator, Photos, Music, and Camera.

The milestones are in the order they run (Geoff, 2026-12-30, with `settings app` moved ahead of `full backup` and
`component library` put ahead of both on 2026-12-31, and `phone app` after it on 2027-01-01). Each one is installed on
the first phone, and each gets a short spec when it is next. A milestone's spec sweeps its items at design.

1. `first setup`: the phone's setup finished, its texts and calls restored, and a first copy on the laptop.
   Done when: A call from a number that isn't in contacts rings on the locked phone, each bank and payment app has
   been opened and its result recorded, the December 29 texts and calls are on the phone once each, and the laptop
   holds a first copy whose counts equal the phone's.
2. `slauncher`: the laptop tool and setup file, Slauncher, and app updates over the cable.
   Done when: The laptop tool has installed signed Slauncher on the first phone from the setup file, `check` passes,
   `back` has returned the phone to its earlier home once, and one app from Google's store has been updated through
   the tool.
3. `component library`: every part of the Semaphone look, built once in `apps/design`, with an app that shows them all.
   It comes before the rest of `settings app`, which is built from it (Geoff, 2026-12-31: "our next project can be to
   build this, in order to easy the ongoing development of the rest of the tools").
   Done when: On the laptop, each row of "Components" in `docs/design-rules.md` is a working part in the catalog app. A
   working part is drawn in each of its states from made-up data, in light at normal size and in dark at Larger, with its
   taps, Back, and spoken words tested. The gate refuses app code that goes around the parts, with no exemption left.
   Slauncher, Quiet, and "Report a problem" are rebuilt from the parts on Navigation 3. The gate lints and builds every
   app. `scripts/one-color.sh` shows one changed color changing every app's pictures. The add-on can't be built without
   the theme, and it makes our typeface the phone's default. On the first phone, sittings 10 and 11 pass: the theme holds
   after a restart, the rebuilt apps and the catalog are installed, and the keyboard's look (#27) and the fade between
   apps (#28) are accepted.
4. `phone app`: our own Phone app, with LineageOS's behind it. Its spec is `docs/specs/2027-01-01-phone-app.md`.
   Done when: Sitting 14 has passed, and the first phone takes and places its daily calls with ours.
5. `unlock page`: LineageOS's PIN page in the Semaphone look. Its spec is `docs/specs/2027-01-02-unlock-page.md`.
   Done when: Sitting 15 has passed, and the first phone is unlocked each day with our page.
6. `settings app`: the settings app, typefaces, quieter navigation buttons, and Quiet, through the add-on.
   Done when: The add-on has put the settings app, the typefaces, the gray navigation buttons, and Quiet (#1) on the
   first phone, with Slauncher moved into it under the same key.
   Part one builds the add-on, carrying only the test app (#7) and the typefaces, and the laptop commands that install,
   remove, and check it. It also builds Quiet (#1), "Report a problem", and picture tests (#2). Its spec is
   `docs/specs/2026-12-31-settings-app.md`. Part two is a second spec, written once a phone has run the test app. It
   builds the settings app with its main list and its other pages, the city chooser (#6), and the gray navigation
   buttons, moves Slauncher into the add-on, and retires `trial/` (#4). The milestone closes with part two.
7. `full backup`: the phone's backup to a USB drive, with a rebuild proved on the Pixel 8.
   Done when: A wiped Pixel 8 has been rebuilt from the USB drive's backup and the laptop copy, and the 12-word code
   is in Geoff's Proton Pass and on paper for the owner.
8. `other settings`: the settings still missing, with LineageOS's own screens turned off.
   Done when: The owner can change every setting they need in our app, and LineageOS's own settings screens are turned
   off.
9. `look and sound`: the startup screen, ringtones, and backgrounds.
   Done when: The first phone starts with our startup screen and uses the chosen ringtones and backgrounds.
10. `cloudflare`: the setup file on Cloudflare, the updater, and the link viewer.
   Done when: The first phone takes its setup and its app updates from Cloudflare without the cable, and opens a link
   in the link viewer.
11. `web dashboard`: the web dashboard.
   Done when: The dashboard is in use for the first phone. That milestone's spec says what it shows.

### first setup

### slauncher

### component library

- [ ] **#27** Dress FUTO Keyboard in the Semaphone look, light and dark `#feature` `#design` *(2026-12-31)*
  Geoff, 2026-12-31: "we'll need FUTO styled so that it works well with the phone." The look is in
  `docs/design-rules.md`, "Keyboard", and the drawing is `docs/mockups/design-typing.png`. Read in its source (0.1.30)
  and not run:
  - An added theme file doesn't follow light and dark. Its built-in "dynamic" theme does, takes its colors from the
    phone, and draws its letters in the phone's default typeface. Both become ours, so use that one, with borders off.
    Two theme files are the fallback.
  - Its settings export holds the theme, the settings, and the voice model, so one file may set up a phone with one tap.
  - Its license allows free, noncommercial sharing, so the app stays out of this repo. A theme file we write is ours.
  Done needs a phone. The theme file itself doesn't, and it is made from the colors in `apps/design`.
  Placement: milestone component library.
- [ ] **#28** Fade between apps the way pages fade `#improvement` `#design` *(2026-12-31)*
  Slauncher opens an app with Android's movement (`Apps.kt` in `apps/phone`), against "Movement" in
  `docs/design-rules.md`. An app can't ask for the fade, so the theme sets it for every app
  (`docs/specs/2027-01-01-component-library-research.md`, "The fade between apps"). Not tried on a phone.
  Placement: milestone component library.

### phone app

- [ ] **#16** Make the call screens text only `#feature` `#apps` *(2026-12-31)*
  Geoff, 2026-12-31: the stock ringing banner looks garish over the home screen, and "Dialer screen should be text only
  if possible." No setting does this. It takes our own call screen, which means being the default Phone app, so it needs
  a brainstorm and a spec, with emergency calls and ringing checked first.
  Its spec's tasks `ringing` and `during` do it.
  Placement: milestone phone app.

### unlock page

### settings app

- [ ] **#31** Give the PIN page an Enter key and a wait `#improvement` `#parts` *(2027-01-02)*
  `PinPage` in `apps/design` has digits and Undo, and no way to say that the PIN is finished, though PINs differ in
  length. It also can't show a wait after too many tries: it passes `AllDigits` to its keys, so none can go lighter, and
  its one sentence is a mistake. Left alone, "Erase everything" can't ask for a PIN. Start from the unlock page, which
  has Enter beside the 0, across from Undo. Only the catalog uses the page so far. Found while drawing the unlock page.
  Placement: milestone settings app.
- [ ] **#25** Let Quiet's page clear a Quiet that was turned off from Android's panel `#bug` `#settings` *(2026-12-31)*
  "Off" already shows as chosen, and `QuietViewModel.choose` ignores a tap on the chosen line, so `check` keeps
  printing `note quiet-on`. Choosing an hour and then "Off" clears it. Read in the code, not tried on a phone. Found by
  PR #22.
  Placement: milestone settings app.
- [ ] **#24** Say why Quiet stayed off when it lacks do-not-disturb access `#bug` `#settings` *(2026-12-31)*
  `PhoneQuiet.turnOn` in `apps/phone` does nothing and reports nothing without the access, so the page stays on "Off"
  with no reason, though `docs/design-rules.md` asks for a note. The laptop tool grants the access. Found by PR #17.
  Placement: milestone settings app.
- [ ] **#18** Let `semaphone addon build` take an app that uses AndroidX `#improvement` `#laptop-tool` *(2026-12-31)*
  AndroidX makes an app declare and ask for its own `PACKAGE.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`. The table in
  `addon/permission-levels.tsv` holds only LineageOS's permissions, so `privileged_permissions` in
  `tool/src/semaphone/addon.py` refuses the app, as its spec says to. A debug build of Slauncher was refused this way.
  Left alone, part two can't put Slauncher or the settings app in the add-on. Found by task `addon-build`.
  Placement: milestone settings app.
- [ ] **#7** Try every call the settings app needs in a small test app first `#improvement` `#settings` *(2026-12-31)*
  The design assumes these calls work, and the test app is built when this milestone starts (Geoff, 2026-12-31: "We can
  assume that will work, and build the test app when we get to that section of the work."). Until then they have only
  been read in LineageOS 24.0's source, so a page could be built on a call the phone refuses.
  - It makes each call once and records the answer: hotspot, saved Wi-Fi passwords, Bluetooth, mobile data, SIM, time
    zone, light and dark, brightness, blocked numbers, and Quiet's rule.
  - It goes in through the add-on, on the first phone, in a sitting. A fresh laptop copy and a tested way to remove it
    come first.
  - A refused call changes the page that needs it before that page is built.
  Placement: milestone settings app.
- [ ] **#6** Let a traveler choose a city that sets the clock, sunrise, and sunset `#feature` `#settings` *(2026-12-31)*
  The phone finds its place by itself, and a traveler can override it (Geoff, 2026-12-30). Without this, a phone with
  only Wi-Fi may keep home time. The design is in `docs/phone-software-notes.md`, "A place by hand", and the drawing is
  `docs/mockups/time-zone.png`.
  - Read in LineageOS 24.0's source and not run: a system app may set the time zone (`SET_TIME_ZONE`) and turn automatic
    detection off and on (`MANAGE_TIME_AND_ZONE_DETECTION`). Turning it back on restores the last zone it found.
  - Test on a phone: a chosen city changes the clock, an alarm rings at the new local time, and light and dark follow
    the city's sun. Automatic then brings the right zone back. The first screen names the city while one is chosen, and
    the question after a move appears once.
  - Open for the spec: where the offline list of cities comes from.
  Placement: milestone settings app.
- [ ] **#4** Retire `trial/` once the add-on installs the real apps `#improvement` `#add-on` *(2026-12-30)*
  `trial/` is throwaway code. Once this milestone's add-on puts Slauncher and the settings app on the first phone,
  nothing needs it. Left in place, a session could copy it as model code. Also remove what `CLAUDE.md`, `README.md`, and
  `docs/phone-software-notes.md` say about it.
  Placement: milestone settings app.
- [ ] **#2** Add picture tests to the gate, once pictures at API 37 are proved `#improvement` `#slauncher` *(2026-12-30)*
  Until then only a reviewer compares each screen with its approved picture, so a later change could spoil one unseen.
  The planned tools are Roborazzi and Robolectric (`docs/phone-software-notes.md`, "To add with the finished apps").
  Prove first that they can draw our screens at API 37.
  Placement: milestone settings app.
- [ ] **#1** Add Quiet, a do-not-disturb setting that always ends by itself `#feature` `#settings` *(2026-12-30)*
  Approved by Geoff, 2026-12-30. Android's own Do Not Disturb stays off in everyday use, so anyone's call rings.
  - Start: a "Quiet" button in the pull-down panel offers "For an hour" and "Until morning". There is no choice without
    an end and no nightly schedule.
  - Gets through: calls from favorites (starred contacts), a second call from the same number within 15 minutes, and
    alarms. A silenced call still gets the ochre dot.
  - Shows: the first screen says "Quiet until 7:00 AM" at the bottom right, with the real end time. Tapping it opens
    Quiet's page instead of ending Quiet (Geoff, 2026-12-31), so a stray touch at night can't end it unnoticed.
  - Page: Off, For an hour, and Until morning, with one always chosen. The chosen line says when Quiet ends, and tapping
    Off ends it early. Drawn in `docs/mockups/settings-pages-2.png`.
  - Mechanism, read in LineageOS 24.0's source and not run: an app that targets API 35 or later can't change the global
    policy, so the app holds an `AutomaticZenRule` with its own `ZenPolicy`. It needs policy access, which
    `cmd notification allow_dnd PACKAGE` grants. When two rules are on, the stricter one wins.
  - Prove first: Quiet still ends on time after a restart and after the app is stopped.
  - Morning starts at 7:00 until the owner picks another hour, from 5:00 to 9:30 by half hours. A change while Quiet is
    on until morning moves its end on that same morning, and ends Quiet if the new hour has passed. Geoff, 2026-12-31:
    "7:00 can be the default, but a use should be able to change that."
  - A favorite is a contact starred in the phone's Contacts app, and starring one there is how someone adds one. With
    nobody starred, only a repeat caller rings (accepted by Geoff, 2026-12-31).
  Placement: milestone settings app.

### full backup

### other settings

- [ ] **#13** Brainstorm the remaining ways to distraction, and how to close them `#feature` `#settings` *(2026-12-31)*
  By Geoff's calm rule (`docs/phone-software-notes.md`), reaching anything outside Semaphone in normal use is a failure,
  while the cable may change or remove anything. The session lists every route and decides how each is closed. A known
  gap: a Slauncher installed over the cable that crashes leaves a home chooser, where its owner can pick LineageOS's
  launcher for good (seen in sitting 3). Geoff asked for the session. LineageOS's Phone app must stay on, because it
  takes a call when ours fails.
  Placement: milestone other settings.

### look and sound

### cloudflare

### web dashboard

## On touch

Each item fires when a task changes the path it names, or when the event it names happens.

- [ ] **#23** Find what grows Gradle's background process until the kernel stops it `#bug` `#slauncher` *(2026-12-31)*
  One gate run failed at a 5.3 GB memory limit, after 125 builds over three hours. A fresh process passed, and nothing
  was traced. Found by PR #24. It happened again on 2027-01-02, and the kernel's log says why: every Claude session on
  the laptop shares one memory limit, and other sessions' gates were running too.
  Placement: trigger the gate failing on memory again.
- [ ] **#22** Read the phone's do-not-disturb listing in one place `#improvement` `#tool` *(2026-12-31)*
  `_names_rule` in `tool/src/semaphone/addon_phone.py` and `_rules_on` in `check.py` each match it with their own
  pattern, so a change in the listing has to be fixed twice. Found by PR #22.
  Placement: on touch `tool/src/semaphone/addon_phone.py`.
- [ ] **#21** Read Quiet's state off the main thread `#improvement` `#slauncher` *(2026-12-31)*
  `PhoneQuiet.state` in `apps/phone` reads the rule on the main thread. `flowOn(Dispatchers.IO)`, as `PhoneApps` uses,
  would move it. `QuietViewModel.choose` relies on that thread to keep two quick taps in order, so change both together.
  Found by PR #17.
  Placement: on touch `apps/phone/`.
- [ ] **#20** Count each saved Wi-Fi network once in the test app `#bug` `#settings` *(2026-12-31)*
  `wifiSaved` in `apps/probe` returns the size of `privilegedConfiguredNetworks`, which lists some networks twice, so
  `wifi.saved.read` reads high. Count distinct ids. Found by PR #18.
  Placement: on touch `apps/probe/`.
- [ ] **#10** Give the `adb` wrapper a method that returns bytes `#improvement` `#tool` *(2026-12-31)*
  `tool/src/semaphone/adb.py` returns only text, so `copy` turns it back into bytes to save a file. Found by PR #6.
  Placement: on touch `tool/src/semaphone/adb.py`.
- [ ] **#9** Keep `apkeep.ini` and `*.p12` out of Git `#improvement` `#tool` *(2026-12-31)*
  `.gitignore` covers neither. `apkeep.ini` holds the update account's token and this repo is public, so a copy made
  inside it could be committed. Found by PRs #1 and #11.
  Placement: on touch `.gitignore`.

## Unplaced

Swept first. Each sweep places these items or drops them.

- [ ] **#29** Build our Messages and Contacts apps `#feature` `#apps` *(2026-12-31)*
  Geoff approved their pages on 2026-12-31 (`docs/design-rules.md`, "Pages already drawn"). They use LineageOS's stores
  for texts and people, and work with any carrier. Phone has its own milestone, and until these two exist it opens
  LineageOS's versions. Each needs a spec.
  Placement: unplaced.
- [ ] **#26** Quote the ringtone's put-back command in the settings app research `#bug` `#docs` *(2026-12-31)*
  `docs/specs/2026-12-31-settings-app-research.md` gives it unquoted, and the phone's shell would cut an address that
  holds `&`. `semaphone-build` has the quoted form. Found by PR #21.
  Placement: unplaced.
- [ ] **#17** Consider a list of voicemails to play `#feature` `#apps` *(2026-12-31)*
  Geoff, 2026-12-31: "consider voicemail management." A voicemail sets the Phone app's dot since bd99806, not yet tried
  with a real message. A missed call's own dot clears once the call list is seen. The Phone app's first version calls
  the mailbox and has no list, which in the US works only on T-Mobile. This covers that list, and whether the dot does
  enough.
  Placement: unplaced.
- [ ] **#15** Turn light and dark at set hours, which the owner can change `#feature` `#settings` *(2026-12-31)*
  Geoff ruled that light mode follows a set schedule, not sunrise and sunset: light from 7:00 and dark from 20:00, as
  part of winding down. Those are the defaults, and the owner can change them. Today `install` sets `night auto`,
  `check` reads it, and both change. The docs already say the set hours.
  Item #6, the traveler's city, then only needs to set the clock.
  Placement: unplaced.

- [ ] **#14** Have the tool lock the phone upright `#feature` `#tool` *(2026-12-31)*
  Geoff ruled that a phone stays upright with no option to change. The first phone was locked by hand in sitting 4 with
  `cmd window user-rotation lock 0` and `cmd window fixed-to-user-rotation enabled`. `install` doesn't run them,
  `check` doesn't read them, and `back` doesn't undo them, so a new or rebuilt phone rotates. Whether both hold after a
  restart hasn't been tried.
  Placement: unplaced.

- [ ] **#12** Take mLauncher out of the provisioning steps `#improvement` `#provisioning` *(2026-12-31)*
  `provisioning-a-phone` (`apps.md`, `hand-steps.md`, `gather.md`) still installs mLauncher and builds its file, against
  Geoff's ruling that Slauncher is the only launcher. A phone built from those steps would get a second one. Found in
  sitting 3.
  Placement: unplaced.

- [ ] **#5** Decide whether picture and group messages are restored `#feature` `#backup` *(2026-12-30)*
  The first restore covers plain texts and calls only. The December 29 copy has no table of who each picture or group
  message was with, so the messages stay on the laptop and off the phone. Geoff decides whether they are worth restoring.
  Placement: unplaced.
- [ ] **#30** Draw a smaller diamond slider when a page needs one `#feature` `#design` *(2027-01-01)*
  Geoff, 2027-01-01: "I expect a smaller version of that slider could be used in some context." `DiamondSlider` comes
  with the component library's `calls` task, in one size, the width of the page. No page needs a smaller one yet. Its
  diamond has to keep a touch area a thumb can hit.
  Placement: unplaced.

## Won't do
