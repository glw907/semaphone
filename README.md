# Semaphone

Semaphone is a calm phone for friends and family. It is a Pixel running [LineageOS](https://lineageos.org) with a plain
home screen of a few named apps, a short settings app, and no browser, app store, or social media. One person sets up and
looks after the phones, so nobody else has to manage theirs.

It isn't ready to use. `trial` holds throwaway apps that test the risky parts on a real phone first.

- `docs/phone-software-notes.md`: the decisions so far, and what is still unproven.
- `docs/STATUS.md`: where the work stands.
- `.claude/skills/provisioning-a-phone/`: how a phone is set up today, by hand and by script.
- `tool/`: the laptop tool that installs, checks, copies, and updates a phone.
- `apps/slauncher/`: Slauncher, the home screen.
- `apps/dialer/`: our Phone app.
- `apps/report/`: the app that reports a problem as a public GitHub issue.
- `apps/design/`: the shared parts that every screen is drawn with, such as a list page. `docs/parts.md` lists them.
- `apps/phone/`: the calls that Slauncher makes to LineageOS, such as the one that reads the battery.
- `apps/theme/`: our colors for LineageOS's own screens. The add-on, in `addon/`, puts them on a phone.
- `apps/catalog/`: an app that shows each part in its states.
- `apps/example/`: a small contacts app with made-up people, to copy from when you build an app.
- `apps/probe/`: a test app that shows which system calls work on a phone.
- `addon/`: the add-on, which puts Semaphone's parts into LineageOS and survives its updates.
- `trial/`: the throwaway home screen and settings app.
- `docs/apps.md`: the apps seen working on a Semaphone.

To change the code, start with [CONTRIBUTING.md](CONTRIBUTING.md).

## Run the laptop tool

`tool` holds a command-line program that sets up and looks after a phone over a USB cable. You need
[uv](https://docs.astral.sh/uv/) and `adb`. `install` and `update` also need `apksigner` and `aapt2` from the Android SDK
build tools, and Java. An app from Google's store also needs
[apkeep](https://github.com/EFForg/apkeep). Run it from this folder, where `PHONE` is a phone's id in your setup file:

```bash
uv run --project tool semaphone --help
uv run --project tool semaphone check PHONE
```

| Command | What it does |
| --- | --- |
| `check` | Checks the phone's setup and changes nothing |
| `copy` | Copies what is on the phone to the laptop |
| `restore-texts` | Puts old texts and calls back on the phone |
| `install` | Installs the home screen, Slauncher, and makes it the home app. With `--phone-app FILE`, installs our Phone app too |
| `back` | Goes back to LineageOS's launcher, and to its Phone app on a phone that uses ours |
| `update` | Updates the phone's apps from GitHub, then one app from Google's store if you name it |

The setup file is `~/Backups/semaphone/phones.toml`, or the one you name with `--config`.
`tool/tests/fixtures/update/setup.toml` is a made-up example. A phone's serial and apps are private, so keep the real
file out of this repo.

A phone keeps LineageOS's Phone app until its own table in the setup file turns ours on. On a phone with two lines,
`call_line` picks the one to call on, and without it our Phone app uses the first:

```toml
[phone.example]
our_phone = true
call_line = 2
```

1. In LineageOS's Phone app, open **Settings**, then **Voicemail**, and turn off **Visual voicemail**. No command can do
   this, and `install` reminds you. Skip it if the carrier offers none.
2. Run `uv run --project tool semaphone install PHONE SLAUNCHER_FILE --phone-app PHONE_FILE`. It refuses, and changes
   nothing, unless LineageOS's Phone app is there to take a call when ours fails.
3. Run `uv run --project tool semaphone check PHONE`.

To return to LineageOS's Phone app, run `back` while `our_phone = true` is still there, then delete that line. `back`
leaves the phone role alone on a phone without it. It also brings back LineageOS's launcher, so run `install` again, with
no `--phone-app`, to keep Slauncher. If LineageOS's Phone app can't take the role, `back` gives it to ours again, changes
nothing else, and says why.

Run neither `install` nor `back` during a call, because each one stops our Phone app.

## Test the apps

You need Java 17, the Android SDK with platform 37, and `ANDROID_HOME` set to the SDK's folder. The picture tests also
need Java 21, from Homebrew's `openjdk@21`. Gradle looks for it in the folder that `apps/gradle.properties` names, and
never downloads one.

A picture test draws a whole screen on the computer and compares it with a saved picture. The saved pictures are in
each app's `src/test/snapshots/`. To compare them all:

```bash
cd apps
./gradlew verifyRoborazziDebug
```

When a screen no longer matches, the test fails and saves a picture of the difference in that app's
`build/outputs/roborazzi/`. If you meant to change the screen, renew the pictures:

```bash
./gradlew recordRoborazziDebug
```

Look at each picture that changed before you commit it.

## Build the trial apps

You need the same Java 17 and Android SDK as in [Test the apps](#test-the-apps).

```bash
cd trial
./gradlew assembleDebug
```

## Report a problem

Open a [GitHub issue](https://github.com/glw907/semaphone/issues/new). Say what you did, what happened, and what you
expected to happen.

Anyone can read an issue. Leave out names, phone numbers, and the words of any message, and check that a screenshot
doesn't show them.

## Credits

[Olauncher](https://github.com/tanujnotes/Olauncher) inspired the look and feel of Semaphone's home screen: a few app
names in plain text, and nothing else asking for attention. Semaphone's code is its own.

## License

Semaphone is under the [MIT License](LICENSE). Two parts that came from elsewhere keep their own licenses:

- The typefaces, Shippori Mincho and Zen Kaku Gothic New, are under the SIL Open Font License. Their license files are
  in `licenses/`.
- Google's Android skills in `.claude/skills/` are under the Apache License 2.0. Each folder holds its license.
