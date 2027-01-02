# Semaphone phone software: design notes, 2026-12-29

Brainstorm notes for Slauncher, the settings app, and the styling. Nothing here is built or approved as a spec, and
nothing has been tried on a phone. "Geoff" marks his words or his choice. Everything else is a proposal.
Earlier notes are kept privately. Where they differ, this file is newer.

## Shape

- Slauncher is the only launcher Semaphone puts on a phone, and mLauncher comes off (Geoff, 2026-12-31). LineageOS's
  built-in launcher can't be uninstalled. It also draws the recent apps screen, and it is the way back.
- **The calm rule (Geoff, 2026-12-31):** "Any access to anything outside the Semaphone expereince during the normal
  course of using the phone represents a failure. But we're not trying to lock people phones. They should be able to
  whatever they want with a cable and command line access, including removing semaphone." Android's Settings counts as
  outside, and so does any other part of the system with real distraction in it. Disabling a system app over the cable
  is therefore enough.
- **No Recorder (Geoff, 2026-12-31):** "we don't need Recorder. That should be hidden/off."
- **More fits one screen (Geoff, 2026-12-31):** the number of apps on the first phone is the example of a normal
  number, and its More page fits one screen without scrolling.
- **Spacing (Geoff, 2026-12-31):** "We should have spacing rythm standards for the phone." More's names are 30, and
  the rule is in `design-rules.md`, "Line spacing".
- **A voicemail sets the dot (Geoff, 2026-12-31):** "add the voicemail dot for now." It sits beside Phone and goes
  when Android drops its voicemail notice.
- **No vibration (Geoff, 2026-12-31):** "Vibration should be off by default on the phone."
- **Upright only (Geoff, 2026-12-31):** "The phone should be locked in the vertical position with no option to change."
  No screen of ours offers rotation, and apps that ask for landscape stay upright too.
- **Geoff:** the software should "provision the phone, form the backbone if the user experience, manage a controlled
  group of settings, and handle updates."
- **Geoff:** stay on official LineageOS, with our own screens. Apps sit in fixed places set by provisioning.
- Slauncher (Geoff's name) is a small new launcher, written fresh. `code-rules.md`, "Olauncher", says why it takes no
  Olauncher code. It shows the time, date, battery, a fixed set of apps, and "More", and it has no settings.
- The settings app is separate and opens from the quick settings gear. `settings-map.md` lists what is on the phone, what
  is on the web page, and what has no screen. It replaces the eight lines first planned here.
- Every settings line is words only, with no switches, and page titles are in the serif (Geoff, 2026-12-30).
- On a settings line, a word that shows something is on, connected, or chosen is wisteria in the medium weight. "Off"
  stays gray in the regular weight (Geoff, 2026-12-30).
- The main settings list shows a word only when something is on or needs attention, and it has no arrows, because every
  line there opens a page. On the pages inside, a small faint arrow marks each line that opens a page. A line without
  one changes when tapped (Geoff, 2026-12-30).
- **Geoff:** "we want to follow good scientific principles about UI/UX design." Look for published studies before
  settling a layout, and say which parts rest on evidence and which on judgment (2026-12-30).
- Settings also shows under "More" and opens the same app (Geoff, 2026-12-30).
- **Geoff:** "during development, there should be some way to submit a GitHub issue from the phone" (2026-12-30).
  "It should simply create a github issue." Proposed: "Report a problem" under "This phone", shown only when the setup
  file turns it on. It creates an issue in this repo from the typed words and the software versions.
- One LineageOS add-on package installs both apps and the styling. One private TOML file holds the setup for
  every phone, with a section for the shared defaults and one for each phone.
- **Geoff, order of work:** the phone setup and laptop tool first, then the configuration on Cloudflare, then the web
  dashboard.
- **Geoff, the web page:** "the web page is for the phone's owner" (2026-12-30). Owners enter their accounts there,
  because "I don't know a user's account info." [settings-map.md](settings-map.md) lists what else it holds.
- **Geoff, missed calls and texts:** "a small mark beside the name, calls and texts only". It is an ochre dot with no
  count, shown only on Slauncher's screen.

## Look

- **Geoff:** "clean, minimal, and typography forward", and as consistent across the parts "as Android will easily
  allow".
- **Typefaces (Geoff):** Shippori Mincho for the time, app names, and page titles. Zen Kaku Gothic New for the date,
  battery, and everything else, in medium weight for small gray lines.
- **"More" is the one title that isn't in the serif.** It is small and gray in the sans, on the first screen and on the
  page it opens. Geoff, 2026-12-31: "In this case, the title should draw less attention than the actual apps."
- **Colors (Geoff chose warm, with wisteria for everyday and ochre for attention).** The screen is light by day and
  dark at night. On 2026-12-30 he replaced dark as the default: "We can switch to light as default, and changing by
  time of day." He left the shades to the research: "Go with whatever the science says. Same with the dark mode."

  The shades are in `design-rules.md`, "Color".

  - Main text and background are about 76 lightness steps apart (CIELAB) in both. In a
    [tablet study](https://www.mdpi.com/2076-3417/11/18/8679), comfort stopped rising at about 75 steps in very bright
    light, and fell past about 50 indoors. The study had 24 people aged 20 to 25 and measured comfort, not reading
    speed. The exact shades are our judgment.
  - Light is the default because younger and older adults both
    [read better with dark text on light](https://www.nngroup.com/articles/dark-mode/). The evidence for dark at night
    is mixed. People in dim light found it more comfortable, but small text was harder to read. Our text is large.
  - **Set hours replace the sun (Geoff, 2026-12-31):** "light mode should follow a set schedule regardless of
    sunrise/sunset. Light 7:00, and then dark as part of winding down in the evening, starting at 8:00pm." "Those
    should be the defaults, and the user should be able to change them." Backlog #15. The entry below no longer holds.
  - **The sun sets the hours (Geoff, 2026-12-30):** "the light/dark mode should consider sunrise/sunset based on
    location." This replaces the proposed 9:00 PM and 7:00 AM.
    - LineageOS does this itself with `MODE_NIGHT_AUTO`. It works out sunrise and sunset on the phone from its last known
      location (`TwilightService.java`), and applies the change once the screen is off (`UiModeManagerService.java`).
      With no location yet, the phone keeps the mode it last had.
    - Far north, this keeps the phone dark through most of a winter day and light late into a summer evening.
    - `cmd uimode night auto` sets it over the cable, so it doesn't have to wait for the settings app. The settings app
      needs `MODIFY_DAY_NIGHT_MODE` to change it. Neither has run on a phone.
    - "Morning starts" on Quiet's page now sets only when Quiet ends.
  - Proposed: "Dark screen" under Display offers Never, At night, and Always. "At night" is the set hours.
  - **Place (Geoff, 2026-12-30):** "sunrise/sunset are obviously different in different places", and the phone "will need
    to be able to set location." The phone finds its place itself, and the times follow it when it travels. That needs
    Location on, which setup does.
  - **A place by hand (Geoff, 2026-12-30):** the phone picks its place by default, "but a traveling user needs to be able
    to override it."
    - A chosen city sets the clock too (Geoff: "Probably yes. As always, good scientifically grounded UI/UX is the
      default."). One choice covers the time zone, sunrise, and sunset.
    - Proposed, drawn in `docs/mockups/time-zone.png`: a line "Time zone" under "This phone" reads "Automatic" or the
      chosen city. The owner types a city's name and picks it from a list kept on the phone, so it needs no signal. The
      name is "Time zone" because someone with a wrong clock looks for that.
    - The danger is forgetting to go back, because alarms would ring at the wrong hour. Two things guard against it:
      - The small line at the bottom right of the first screen says "Lisbon time" while a city is chosen, after a call, a
        reminder, a timer, and Quiet (Geoff, 2027-01-01). People slip when
        [the system doesn't show what state it's in](https://www.nngroup.com/articles/modes/).
      - When a new location shows the phone in another time zone, it asks once, "Still in Lisbon?", with "Use the time
        here" and "Keep Lisbon time". Chung and Byrne's 2008 study found that a cue just before the forgotten step
        worked and a steady cue shown earlier did not. We have that from search summaries, not the paper. It tested a
        lab task, so applying it here is our judgment. With no location the phone can't ask, and only the first line
        guards.
    - For a chosen city, the settings app turns the automatic time zone off, sets the city's zone, works out sunrise and
      sunset, and sets them each day with `MODE_NIGHT_CUSTOM`. `MODE_NIGHT_AUTO` takes no place from outside.
      `SET_TIME_ZONE` and `MANAGE_TIME_AND_ZONE_DETECTION` are both open to a privileged app. None of this has run on a
      phone.
  - Slauncher has both versions from the start, on plain backgrounds. `install` sets the phone to follow the sun.

- Color never carries the meaning alone. A word or symbol always goes with it.
- The approved mockups are `mockups/slauncher-and-settings.png` and, for the date in sans-serif,
  `mockups/slauncher-date.png`. Judge them for color and type only. Sizes and spacing are rough.

## Settings page layout

Moved to `design-rules.md`, "Page layout".

## Invisible polish

Moved to `design-rules.md`, "Behavior".

## Feel (proposed, Geoff said "Note all of this")

- **Startup screen:** the word "Semaphone" in the serif on warm charcoal, almost still. Geoff approves a mockup.
- **Sounds:** a small set of soft acoustic ringtones, one of them for unknown callers, and an alarm. Geoff picks by ear.
- **Movement:** our screens fade quickly. Nothing slides or bounces, except "More" as it rises to become a title.
- **Shape and space:** wide margins and thin lines, with no boxes or shadows. Tighten LineageOS's rounded corners if an
  overlay can.
- **Icons:** words first. A symbol only where it is clearer, such as Wi-Fi strength.
- **Wording:** short, plain, and one voice, as in "Couldn't join Home. Check the password."
- **Backgrounds (Geoff, 2026-12-30):** include a well-curated collection of "Zen" pictures for people who don't want
  black. His example is the first phone's: one plant in sharp focus against a soft purple blur. Charcoal is the default,
  and the Pixel 8 trial phone uses it. "All of our backgrounds should harmonize well with our accent colors."
  Harmonize, not match: "it doesn't need to *match*."
  - **Pairs (Geoff, 2026-12-30):** "we'll need paired backgrounds", one for light and one for dark. One picture can make
    both: faded 75 percent toward `#151310` for dark, and 80 percent toward `#DFD9D1` for light. On the first phone's
    picture, all text then keeps a contrast of at least 4.5. Plain charcoal pairs with plain soft gray.
  - **Finding them:** "We may need to find pictures where this works well" (Geoff). Pictures and sounds get
    a sitting of their own (Geoff, 2026-12-30), in the `look and sound` milestone. Look for one subject against a smooth
    blur, and check the text on both versions of each picture.
  - **Dimming (Geoff chose it for the first phone):** Slauncher dims the whole picture evenly toward `#151310`, 75 percent
    on that one. A dim that is stronger at the top was shown and passed over.
  - **Settings (Geoff):** plain, whatever the home screen shows: charcoal in dark, soft gray in light.

  Proposed rules for choosing pictures:
  - Each picture has one quiet subject, few colors, empty space behind the words, and no people, text, or logos.
  - Its main color sits beside wisteria and ochre: purple, blue-gray, soft green, or a warm neutral. Once dimmed, no part of
    it is more vivid than either accent.
  - A picture may be adjusted to fit: soften its color, even out a bright area behind the words, or nudge its hue. Don't
    move the hue all the way to an accent. On the example, half the distance to
    wisteria kept the violet, and most of the distance turned it plum.
  - It is dimmed until gray, wisteria, and ochre each reach 4.5 to 1 against the brightest part behind the words. At
    30 percent the example's gray date reaches only 1.7 to 1.
  - A build check measures contrast and vividness for every picture. Geoff then approves each one from a mockup that shows
    both accents on it.
  - The repo is public, so each picture needs a license that allows sharing, recorded beside it.
- **Lock screen:** the time and date on charcoal, or a dimmed picture if the person wants one.
- **Set per person in their file:** how long a press counts as a hold, and extra dimming at night.
- **Left alone:** touch vibration stays off. LineageOS's layouts and the insides of other apps are not restyled.
- `design-rules.md` holds each of these that is settled as an exact rule.

## Code rules

Moved to `code-rules.md`, with the model files.

## To prove on the test phone

Our apps running as system apps; the gear opening our page; our Wi-Fi and Bluetooth screens; hiding the front page of
LineageOS's Settings; warm backgrounds with wisteria controls on LineageOS's screens; both typefaces; the startup screen.

## Accessibility rules

Moved to `design-rules.md`, "Access".

## Tools

**Geoff, 2026-12-30:** "Semaphone never needs to run on Android, so we can make the tooling LineageOS-specifc."

What that settles:

- Both apps accept one version only, the Android 17 (API 37) that LineageOS 24.0 is built on. No code checks for another
  version. The trial apps are set this way.
- Look things up in the `lineage-24.0` source first and Google's documentation second.
- Finished means it worked on a phone running LineageOS. Google's emulator and the picture tests run Google's Android,
  so they catch early mistakes and prove nothing about LineageOS.

### In place on the laptop

- Java 17, adb, fastboot, the Android 17 SDK, and build-tools 37.
- **Google's `android` command** (1.1), which draws our screens without a phone. From `trial/`:

  ```bash
  android preview render :home --fqn=com.semaphone.home.HomeScreenKt.HomePreview --output=DIR
  ```

  It isn't open source, so no build, test, or phone step may need it. Usage reporting is off by Geoff's ruling: "But turn
  off the Google telemetry." The switch is `--no-metrics` in `~/.androidrc`, which `sdkmanager` also reads. On a new
  computer, put that file in place before running either one. The command doesn't replace adb, which still changes
  settings, runs shell commands, reads logs, and sideloads.
- **Android's system definitions**, so that a system call is checked when the app is built. They are
  `37.0/system/android.jar` from Google's `platform/prebuilts/sdk` at tag `android-17.0.0_r1`, the tag `lineage-24.0` names
  in its manifest. `trial/system-stubs.sh` downloads the file for the trial. `apps/system-stubs.sh` copies that download to
  `~/.cache/semaphone/` after checking its hash, and never downloads. On a new computer, run the trial's script first. A
  module in `apps/` asks for the file with `extra["systemStubs"] = true`, and `apps/build.gradle.kts` does the rest. The
  file must come first on Kotlin's compile path. With `compileOnly` alone the public class wins and the build fails.
  LineageOS's SetupWizard uses the same order for its `framework.jar`.
- **Four skills from `android/skills`** (Google, Apache-2.0), in `.claude/skills/` for this project only. `CLAUDE.md` says
  where our rules overrule them, and `.claude/vendored-skills.json` records the commit. `testing-setup` was left out. It
  adds Hilt, which code rule 6 bars, and a second picture-test tool.

### To add with the finished apps

- **Hooks**, for rules that can't bend: format after each edit, keep Claude from finishing while a check fails, and block
  edits to the signing key and the approved test pictures. Google's and Anthropic's guides both ask for this.
- **A `verify` skill** that builds the apps, opens them, taps by label, and looks at the screen.
- **A Semaphone skill** holding these rules and the model files, and a reviewer that compares new code with them.
- **A check of each system call against the LineageOS build we install.** `dexdump` prints whether an app may make a
  call. In the December 20 `shiba` build, `BluetoothDevice.removeBond()` reads `SDK`, which is allowed.
- **Compose behavior tests** on Robolectric, with the `v2` test rule Google now recommends.

### Limits to remember

- LineageOS's Updater and SetupWizard compile against files from a full LineageOS build, so neither builds alone as our
  apps do. LineageOS's apps have fewer automatic checks than we plan.
- LineageOS's AI policy (`ai-coding-assistants.md` in `LineageOS/charter`) covers code sent to LineageOS, not our apps.
  Read it before sending them anything.
- No skill or plugin for writing LineageOS apps turned up. What the community shares is mostly for porting LineageOS to
  new phones.

### Not now

- `Meet-Miyani/compose-skill` and `chrisbanes/skills`. Reconsider either if the rules and model files aren't enough.
- `kotlin-lsp`. Its server is alpha, and people report trouble with Android projects. If tried, use the HP.
- LineageOS's `generatebp` plugin, which its apps use for building inside the full LineageOS source. Ours install from an
  add-on.
- LineageOS's developer kit, `android_lineage-sdk`. The two LineageOS settings we change are set over adb.
- Material Design skills (they call for wallpaper-based colors and stock Material parts), `AThevon/genjutsu` (its README
  records no Android run), and phone-control servers.

## Languages

**Geoff, 2026-12-29:** "Python for quick throwawy work, and then Go when we have a clear target." So Python for trials
and Go for the laptop tool. Both phone apps are Kotlin with Compose.

## Findings of the second design read, 2026-12-29

"Checked" means this session confirmed it in the `lineage-24.0` source. The rest is the reader's report.

- **Don't disable LineageOS's Settings front page.** If an update dropped our add-on, the gear would open nothing. Give
  our page a higher intent filter priority instead. Android honors it for a privileged system app, and LineageOS's
  page answers again if ours is gone (checked, `ComponentResolver.java`, `adjustPriority`).
- **LineageOS updates go in only with Geoff there, and the phone on the cable** (approved with the unlock page's spec,
  2027-01-02). Nothing on the phone enforces it yet.
- **An update can drop the add-on without a word.** The restore step runs only for the same major version (`V=24`), and
  mounts the product partition only for a script marked `# ADDOND_VERSION=3` (checked, `backuptool_ab.sh`). An update
  sideloaded in recovery skips it. The drift check must test that the add-on is present.
- **The add-on needs a hand step.** Recovery warns about the signature. `flashing.md` says to stop on that warning,
  which is right for LineageOS and wrong for our add-on.
- **Name how the layout reaches Slauncher.** adb can't write into a finished app's private data. The trial tries a
  `Settings.Secure` key, `semaphone_layout`, which any app can read and which holds at most 32,768 characters.
- **System calls need Android's system stubs or reflection to compile.** "Tools" above names the stubs. The
  trial and `apps/probe` build with them.
- **Mark each setting fixed or starting value.** The drift check ignores a starting value the person may change, such as
  brightness.
- **New contacts would ring as unknown.** Setting their tone was the updater's daily job, and stage 1 has no updater.
- **Ask for every permission from the start.** Each later addition means another trip through recovery. A privileged
  permission missing from the allowlist can stop the phone from starting, so the build must check for it.
- **Use one private signing key** for test and finished builds, never in the project or its build service.
- **Clean the existing docs and skill of personal details** before the project is public.

Add to the list to prove: an update through the phone's updater from the previous weekly build; two crashes in a row
with Slauncher still the home screen; the missed-call and text mark; joining Wi-Fi, a wrong password, and forgetting a
network; ringtones from the add-on.

Questions for Geoff: whether stage 1 covers everything the setup skill does today or only our software and settings;
how someone reaches what the eight lines leave out, such as roaming and screen lock (mobile data is in the pull-down panel); which tone the
ringtone line changes; whether alarms sound; and approval of the mockups not drawn yet.

## The default phone, 2026-12-30

- **Geoff:** "By default the phone should be self-contained." Every default app works with no account, no server of ours,
  and no computer. Updates still need the internet.
- **Geoff approved this list as the default for every phone.** A person's list adds to it. Packages and sources are in the
  provisioning skill's `apps.md`.

| Where | What's there |
| --- | --- |
| First screen | Phone, Messages, Camera, More |
| Under "More" | Calculator, Calendar, Clock, Contacts, Maps, Notes, Photos, Settings |
| Pull-down panel | Wi-Fi, Bluetooth, Hotspot, Mobile data, Flashlight, Airplane mode, Battery, Color correction, and the gear |
| Out of sight | Slauncher, FUTO Keyboard, updater, link viewer, microG |

- **Optional:** music (it takes a first-screen place), weather, mail, chat, syncing, a password manager, and find-my-phone.
- microG stays, with no account, so that an app added later works.
- **Geoff, 2027-01-01:** "No app stores, no browser, no social media." This holds for every phone, for good, and app stores
  include Aurora Store and F-Droid. The laptop downloads each app and installs it over the cable.
- Setup downloads the person's region in Maps, which then works offline, and sets the hotspot's name and password from the
  private setup file.
- Notes is Fossify Notes. Its manifest has no internet permission (read 2026-12-30). It hasn't been downloaded.
- **To prove on the Pixel 8:** what a tap and a long press on Wi-Fi, Bluetooth, and Hotspot each open. Choosing a network or
  device should happen on our screens. Also Maps offline, and each default app with no account.
- **No ways to customize (Geoff, 2026-12-30):** "I just want to remove the distraction that customization provides". This is
  about calm, not security. Resets, safe mode, and installing a file are left alone, and there are no codes.
  - Turn off LineageOS's Settings screens one by one, except its front page and those our settings app opens. 326 of its 429
    screens can be opened by other apps (`AndroidManifest.xml`, lineage-24.0). An app holding
    `CHANGE_COMPONENT_ENABLED_STATE`, which a privileged system app can, may turn one off. Our page answers in place of the
    front page.
  - Leave out the pull-down panel's edit button, the wallpaper picker, and the options behind a long press, wherever
    LineageOS allows it.
  - Geoff's way in: a long press on "Phone update" in our settings app turns the screens back on and opens
    LineageOS's full Settings. They turn off again at the next restart (proposed).
  - To prove on the Pixel 8: which of these can be removed, that calls, Wi-Fi sign-in, and permission prompts still work with
    the screens off, and that the screens stay off after an update.
- **Backup: a USB drive is the default (Geoff, 2026-12-30).** Each phone comes with a USB-C drive. LineageOS's included app,
  Seedvault, makes an encrypted copy that a 12-word recovery code opens. Read in its lineage-24.0 source, not yet run:
  - Plugging in the drive chosen at setup starts a backup by itself when the last one is over a day old
    (`UsbIntentReceiver.kt`).
  - It covers contacts kept on the phone, texts, and the data of apps that allow backup. Fossify Notes allows it.
  - It doesn't cover the calendar (`allowBackup="false"` in CalendarProvider) or pictures inside texts
    (`TelephonyBackupAgent.java`).
  - Its photo and file backup is marked beta: "Do not rely on it for important data." Leave it off.
  - So our software copies photos, videos, recordings, and the calendar to the same drive (proposed).
  - Our settings app gets a "Backup" line that shows the last backup's date and opens Seedvault (proposed). It would be the
    ninth line.
  - **It must rebuild the phone (Geoff, 2026-12-30):** "we could create a new semaphone with the backup that is set up exactly
    as theirs was." Proposed way:
    - The drive also carries the phone's setup file, encrypted: its apps, their places and names, its background, and its
      settings. Our software writes it at each backup.
    - To rebuild, the laptop tool installs LineageOS and our software and applies that setup file. Then Seedvault restores
      its part, our software copies back the photos, recordings, and calendar, and the setup file is applied again, because a
      restore may change settings.
    - LineageOS's own backup of its settings includes saved Wi-Fi networks (`SettingsBackupAgent.java`), and Seedvault keeps a
      copy of each app that was added.
    - Outside the backup: the screen lock, Bluetooth pairings, the SIM or eSIM, pictures inside texts, and the sign-ins of
      apps that refuse backup. The person does these by hand, from a short list the laptop tool prints for that phone. Our
      software could save the pictures inside texts too.
    - The test: back up a phone, rebuild it on a wiped or second phone, and compare the two with the "Prove it repeats" steps.
  - Photos, videos, and recordings are copied as ordinary files, so any computer opens them without the recovery code. Geoff
    left the choice to "whatever is easiest" (2026-12-30). Whoever finds the drive can see them, so setup tells the person.
  - To prove on the Pixel 8: a backup, then that rebuild, after a wipe that Geoff has approved.

## Keyboard and trial phone, 2026-12-30

- **Keyboard: FUTO Keyboard, to try on the Pixel 8.** Geoff asked for "excellent voice-to-text" and said it "seems like a
  good option". Voice typing runs on the phone. Start with the English-244 voice model
  (`voice-input-english-244.bin`, 264 MB, from dl.keyboard.futo.org) and time it. English-74 is 82 MB and English-39 is
  44 MB. Fallback: Gboard,
  whose offline voice typing without Google's services is unproven.
- This reverses the hand step that turns the keyboard's voice key off (`hand-steps.md`). Change that row once the
  keyboard is proved.
- Its license (FUTO Source First 1.1) allows free, non-commercial sharing and is not open source. Keep the app out of our
  repo, include its license with each copy, and leave its payment screens alone.
- Version 0.1.30 is saved with the private backups. Its checksum matches GitHub's. Its signing certificate's SHA-256 is
  `743fad5864abc426500b2dc2c47c8ad324cbcd16033f8016994841356374f995`, not yet compared with one published by FUTO.
- To prove: whether its settings, colors, and voice model can be loaded from the laptop. The source has a settings
  exporter (`SettingsExporter.kt`), which has not been tried.
- **Trial phone: Pixel 8 (`shiba`), ordered.** The December 20 build is saved so that a real update can be tested.
  The Pixel 11 is not on LineageOS's build list as of this date. The newest Pixels there are the 10 series.
  LineageOS added kernel code for the 11 on December 17 (`android_kernel_google_gs-6.12_devices`), so support may be coming.
- **Order of work:** the trial on a real phone comes before the spec. Trial code is thrown away.
- **Trial apps:** `../trial` holds a throwaway home screen and settings app. Both build. Neither has run on a phone. The
  settings screen still lacks the mockup's hotspot switch, the status lines under Hotspot and Phone update, and the "More
  networks" row. Its sliders sit farther below their names than in the mockup.

## Other systems considered, 2026-12-30

Recommendation: stay on LineageOS. Geoff asked about crDroid and GrapheneOS and has not ruled on this comparison.

| System | For | Against |
| --- | --- | --- |
| crDroid 13.2 | Built on LineageOS, with the same add-on scripts and microG support. It has Pixel 11 builds | Adds many settings, and code that fakes the phone's identity for Play Integrity, which our rules bar. Its first Android 17 builds for the 8, 8a, and 11 were listed December 28 |
| GrapheneOS | Strongest security, a locked bootloader, and Pixel 8 to 11 support (the 11 is experimental) | Its official build has no place for our system apps or styling. Building our own needs 32 GB of memory, over 190 GB of disk, our signing keys, and a rebuild for every update |
| CalyxOS 8 | Android 17, microG, a locked bootloader, updates about monthly, and support dates of October 2030 for the Pixel 8 and May 2031 for the 8a | The same barrier to our add-on: a changed system fails its startup check. It adds Chromium, F-Droid, and Aurora Store. It paused for about a year and came back July 1, 2026. Read from calyxos.org |
| Plain Android (AOSP) | Barer than LineageOS | No ready-made build for daily use that we found. We would build and update it ourselves |
| Ubuntu Touch | Not Android, so far barer | Doesn't list the Pixel 8 or 8a, and the bank, music, and mail apps are Android apps |

Geoff, 2026-12-30: "no browser or social media is a core requirement." A browser doesn't separate these systems. LineageOS
ships one too (Jelly), which our setup disables. GrapheneOS's browser, Vanadium, also supplies the engine other apps use to
show web pages. Every system here needs such an engine, and it stays when the browser goes.

Look at CalyxOS first, then GrapheneOS, if a locked bootloader becomes a requirement. Look at GrapheneOS again if the trial shows that LineageOS drops our add-on on updates or that a needed bank app won't run.

## Trial add-on, 2026-12-30

`../trial/addon` builds one zip that installs both trial apps and the typefaces. It passes 13 checks on the laptop, which
use the recovery shell and the update scripts from the December 20 Pixel 8 build. Mounting, SELinux labels, and `getprop`
are stand-ins there, so none of this is proved on a phone.

What that build showed, for the finished add-on to follow:

- **Everything goes on the product partition.** It is ext4 with about 1.1 GB free. The system partition has about 91 MB
  free and gets only the update script, in `/system/addon.d`.
- **The build writes the permission lists from the apps themselves.** `build.py` reads each APK's permissions and checks
  them against LineageOS's list. A permission the app can't hold stops the build. This build enforces the allowlist, so a
  missing entry could keep the phone from starting.
- **The typefaces replace LineageOS's by name.** On this phone LineageOS's screens ask for `google-sans-flex`,
  `google-sans-flex-medium`, and `google-sans-flex-clock`. The add-on points every name that starts with `google-sans` or
  `variable-` at our fonts, inside LineageOS's `fonts_customization.xml`. No font overlay app is needed. Screen titles and
  body text share a name, so those names get the sans-serif. Clock, display, and headline names get the serif.
- **The default typeface is ours too** (Geoff, 2027-01-01). A family named `sans-serif` in `fonts_customization.xml`
  replaces LineageOS's, and Roboto stays behind it for the letters ours lacks (`FontListParser.java`, `lineage-24.0`).
  The default `serif` stays LineageOS's. Each weight is the next one up: an app that asks for 400 gets Medium. Web pages
  and apps that draw their own text probably stay in Roboto. A second family of the same name, or a broken font file,
  might stop the phone from starting (`FontCustomizationParser.java`, `SystemFonts.java`), so the script refuses the
  first and a test loads every file. None of it has run on a phone.
- **Recovery has no `awk` and no `/sbin`,** and a here-document failed there because it needs a temporary file. The
  scripts are plain shell and start with `#!/system/bin/sh`.
- **The color setting takes one starting color** for both backgrounds and controls (`ThemeOverlayController.java`,
  `createOverlays`). Warm backgrounds with wisteria controls therefore need a color overlay. The trial zip has none. The
  finished add-on requires one, the theme, at `/product/overlay/SemaphoneTheme/SemaphoneTheme.apk`. Files there get the
  label `system_file`, like the add-on's others (`private/file_contexts`, `lineage-24.0`).
- **The phone can say which color it uses.** `cmd overlay lookup android android:color/system_background_light` prints it
  as `#ffdfd9d1`, or as `@NUMBER -> #ffdfd9d1` when the color names another (`OverlayManagerShellCommand.java`,
  `TypedValue.java`, `lineage-24.0`). `check --addon` reads two colors this way. It hasn't run on a phone.
- **The startup screen has two files,** `bootanimation.zip` and `bootanimation-dark.zip` in `/product/media`. Replace both.

`../trial/phone.py` asks whether the bootloader can be unlocked, sets the phone up after the add-on is installed, sends the
layout, and checks the result. It has run only against a stand-in for `adb`.

## Emulator, 2026-12-30

**Geoff:** the emulator goes "only on the HP, because it has more RAM." Don't install it on the laptop.

On the HP, install Google's Android Emulator and the plain Android 17 image (`system-images;android-37.0;default;x86_64`)
in `~/Android`. Use it for the look of our screens, large text, missed-call marks, crashes, and picture tests. It runs
plain Android, so the add-on, LineageOS's screens, radios, and voice typing speed still need the Pixel 8. LineageOS has its
own emulator version, but we found no ready-made copy, and building it takes about 64 GB of memory and 400 GB of disk.

## Where things live, 2026-12-30

**Geoff:** "we'll use a public repo for the code, Cloudflare for the config and private data."

This replaces the earlier plan for a private repo. No name, serial, account, address, or person's app list may be in any
commit, the first one included, because a public repo keeps its history.

Geoff, later that day: "any of the apps can reach the public repo." An app's name may be public, and `docs/apps.md`
lists the apps seen working. Which person has which app stays private.

The earlier design notes, the first phone's status page, and the bank, airline, and other personal apps moved to the
private store on 2026-12-30. `trial/addon/` stays out of the repo, because its installer follows MindTheGapps, whose
license is GPL-2.0. The finished one must be written from Android's and LineageOS's documentation and source.
The FUTO keyboard and its English-244 voice model are saved in the private store and don't go in the repo either.
