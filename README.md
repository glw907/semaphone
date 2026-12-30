# Semaphone

Semaphone is a calm phone for friends and family. It is a Pixel running [LineageOS](https://lineageos.org) with a plain
home screen of a few named apps, a short settings app, and no browser, app store, or social media. One person sets up and
looks after the phones, so nobody else has to manage theirs.

It isn't ready to use. The design isn't written yet, and `trial` holds throwaway apps that test the risky parts on a real
phone first.

- `docs/phone-software-notes.md`: the decisions so far, and what is still unproven.
- `docs/STATUS.md`: where the work stands.
- `.claude/skills/provisioning-a-phone/`: how a phone is set up today, by hand and by script.
- `trial/`: the throwaway home screen and settings app.

## Build the trial apps

You need Java 17, the Android SDK with platform 37, and `ANDROID_HOME` set to the SDK's folder.

```bash
cd trial
./gradlew assembleDebug
```

## License

Semaphone is licensed under the [GNU General Public License, version 3](LICENSE). The typefaces, Shippori Mincho and Zen
Kaku Gothic New, are under the SIL Open Font License. Their license files are in `licenses/`.
