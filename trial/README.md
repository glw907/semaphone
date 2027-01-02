# Trial code, to be thrown away

This tests the risky parts of Semaphone's phone software on the Pixel 8 before the spec is written. Nothing here is
model code, and none of it goes into the finished apps. The results go in `../docs/phone-software-notes.md`.

- `look`: the colors and typefaces from the approved mockups.
- `home`: the home screen.
- `settings`: the settings app. Most of it works only once it is installed as a system app.
- `addon`: builds the zip that installs both apps and the typefaces on LineageOS.
- `phone.py`: sets up and checks the phone over the cable. It never erases or flashes anything.
- `fonts`: builds our two typefaces from the published ones.
- `layout.txt`: the home screen's apps, in order.

## Build and test

Build the apps with `./gradlew assembleDebug`, then:

```bash
python3 addon/build.py
python3 addon/build.py --fonts-everywhere
python3 addon/test.py
python3 addon/test.py semaphone-trial-fonts-everywhere.zip
```

The zips land in `addon/out`. `semaphone-trial.zip` changes the typefaces on LineageOS's screens.
`semaphone-trial-fonts-everywhere.zip` also changes them in other apps that use the phone's default font. The test needs the
files unpacked from the December 20 Pixel 8 build in `~/.cache/semaphone-trial/shiba-20261220`.

## On the phone

1. When the phone arrives, run `python3 phone.py ready SERIAL`. It must pass while the phone can still be returned.
2. Ask Geoff before the wipe, naming the phone. Then install LineageOS and sideload the add-on.
3. Run `python3 phone.py setup SERIAL`.
4. Run `python3 phone.py check SERIAL` after every restart and every LineageOS update.
