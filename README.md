# Semaphone

Semaphone is a calm phone for friends and family. It is a Pixel running [LineageOS](https://lineageos.org) with a plain
home screen of a few named apps, a short settings app, and no browser, app store, or social media. One person sets up and
looks after the phones, so nobody else has to manage theirs.

It isn't ready to use. The design isn't written yet, and `trial` holds throwaway apps that test the risky parts on a real
phone first.

- `docs/phone-software-notes.md`: the decisions so far, and what is still unproven.
- `docs/STATUS.md`: where the work stands.
- `.claude/skills/provisioning-a-phone/`: how a phone is set up today, by hand and by script.
- `tool/`: the laptop tool that installs, checks, copies, and updates a phone.
- `trial/`: the throwaway home screen and settings app.
- `docs/apps.md`: the apps seen working on a Semaphone.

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
| `install` | Installs the home screen, Slauncher, and makes it the home app |
| `back` | Makes the earlier home app, mLauncher, the home app again |
| `update` | Updates the phone's apps from GitHub, then one app from Google's store if you name it |

The setup file is `~/Backups/semaphone/phones.toml`, or the one you name with `--config`.
`tool/tests/fixtures/update/setup.toml` is a made-up example. A phone's serial and apps are private, so keep the real
file out of this repo.

## Build the trial apps

You need Java 17, the Android SDK with platform 37, and `ANDROID_HOME` set to the SDK's folder.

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
