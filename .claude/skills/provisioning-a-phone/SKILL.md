---
name: provisioning-a-phone
description: Sets up a Semaphone, a Pixel 8a running LineageOS with a calm default setup and one person's apps. Use when provisioning, rebuilding, resetting, checking, or testing a Semaphone phone, when a phone has drifted from its files, or when a provisioning step or setting proves wrong and needs correcting.
---

# Provisioning a phone

The same files must produce the same phone every time. Anything you do to a phone that is not in these files is a
defect in the files. Fix the file first, then run the step from it.

**Status, 2026-12-29:** steps 2 to 6 have run once, on a Pixel 8a with LineageOS 24.0, and were corrected where they
failed. The Hotspot button was added to step 6 on 2026-12-30 and Quiet's switch on 2026-12-31, and neither has run. On
2026-12-30 the Do Not Disturb command left step 6, and no real call has been tested since. In step 7, microG, the
launcher, the wallpaper, and the mail, contacts, and calendar accounts are set up. Sending mail, the rest of step 7,
steps 8 and 9, and the photo commands are untested. The add-on joined step 7 on 2027-01-01, and neither it nor the
theme's commands have run on a phone. The laptop tool now does part of steps 2, 4, and 7. Its commands
haven't run on a phone.

| File | Holds |
| --- | --- |
| `references/gather.md` | Everything to collect before touching the phone |
| `references/person-template.toml` | The form for one person's choices and where their credentials are kept |
| `references/backup.md` | Copying everything off a phone that is already in use |
| `references/flashing.md` | Stock Android to a booted LineageOS |
| `references/settings.tsv` | Every scripted setting, one per row |
| `references/hand-steps.md` | What a person must do, and what is still waiting to be automated |
| `references/apps.md` | The default apps, the optional apps, their sources, and the launcher lists |
| `scripts/settings.sh` | Applies or checks `settings.tsv` |
| `scripts/screen.py` | Reads the phone's screen and taps controls by label |

## Rules

1. **Ask Geoff before each wipe, naming the phone by serial and owner.** `fastboot flashing unlock` and the recovery
   factory reset both erase everything. Approval for one phone or one wipe does not cover the next.
2. **Pass `-s "$SERIAL"` to every `adb` and `fastboot` command.** A second phone on the cable would otherwise get the
   command. Never provision a phone someone uses daily until the spare has passed "Prove it repeats".
   The first phone is the exception. It is the test phone (Geoff, 2026-12-30), so milestones go straight to it.
3. **Install only files listed in the build record.** "Latest" differs from one day to the next. The laptop tool's
   `update` takes the newest, so it runs only on a finished phone and never in a rebuild.
4. **Check each step before starting the next.** On a failure, stop and find the cause, in the phone's log
   and in LineageOS's source by `reading-lineageos`. Then correct the file and rerun the step. Never work around it on
   the phone alone.
5. **Keep people out of this repo.** Names, app lists by person, server addresses, serials, passwords, and build
   records go in the private store, `~/Backups/semaphone/`. The `[phone.ID]` table of `phones.toml` there
   holds a person's choices, and this skill calls that table the person's file.
6. **Collect first, then build without questions.** Once the phone is in hand, a question about a choice or a missing
   password means `references/gather.md` was incomplete. Add the item there.
7. **Automate a step before asking a person to do it.** `references/hand-steps.md` says how, and lists the few steps
   that stay with a person.
8. **Do not try to defeat Play Integrity.** No spoofed keys, no modules. If an app refuses to run, record it and tell
   Geoff.

## Build record

Start one per build, in the private store, before touching the phone. It makes the build repeatable, so fill it
in as you go:

- Date, serial, person id, commit of this repo.
- For LineageOS, each image, and each APK: file name, version, source URL, SHA-256, and for APKs the signing
  certificate SHA-256 (`apksigner verify --print-certs`; it comes with Android build-tools, not platform-tools).
- Each step below: pass or fail, with the check's output.
- Every hand step done, in order.

Keep a copy of every file the record names. A rebuild uses those copies, because a publisher can remove an old version.

## Steps

### 1. Gather

Complete `references/gather.md` with Geoff and the person. Don't continue until its "Done when" list holds.

Then get the package files and the LineageOS files. Compute each SHA-256 and compare it with the
record. On a rebuild, any mismatch stops the build.

Check: `adb devices -l` lists exactly one phone, its state is `device`, and its model is Pixel 8a. Set `SERIAL` from
that line.

### 2. Install LineageOS

If the phone is in use, complete `references/backup.md` first. The laptop tool makes most of that copy:

```bash
uv run --project tool semaphone copy PHONE
```

`PHONE` is the phone's id in `phones.toml`, here and in every command of the tool. Run them from this repo's root. Then follow `references/flashing.md`.

Check: `adb -s "$SERIAL" shell getprop ro.product.device` prints `akita`, and `getprop ro.lineage.version` starts
with `24.0`.

### 3. First boot

By hand: finish the setup screens without adding an account, set the screen lock, connect Wi-Fi, turn on USB
debugging, and allow this computer.

Then turn on mobile data. LineageOS ships with it off (`ro.com.android.mobiledata=false`), and group texts need it:

```bash
adb -s "$SERIAL" shell svc data enable
```

Check: `adb -s "$SERIAL" shell settings get global mobile_data` prints `1`. On the first phone the key was `mobile_data1`.

### 4. Install microG, then the apps

Install microG and its companion first, because other apps look for them when they start. Then follow
`references/apps.md` for the default set and the person's additions.

```bash
adb -s "$SERIAL" install -i "$UPDATER_PACKAGE" app.apk
adb -s "$SERIAL" install-multiple -i "$UPDATER_PACKAGE" base.apk split_*.apk
```

`-i` names our updater as the installer, which is what will let it update apps silently. Leave `-i` out until the
updater exists.

Once the phone is finished, the laptop tool keeps its GitHub apps up to date, and adds one that the person's file names
and the phone lacks. The `semaphone-build` skill's "Updates" says what each app's table needs, and how an app from
Google's store is updated:

```bash
uv run --project tool semaphone update PHONE
```

`update` writes the versions to the phone's record in the private store. The build record still holds what the build
installed.

Check, during a build: compare `adb -s "$SERIAL" shell pm list packages -3 --show-versioncode` with the build record. They match with
nothing extra and nothing missing.

### 5. Remove the browser

```bash
adb -s "$SERIAL" shell pm disable-user --user 0 org.lineageos.jelly
adb -s "$SERIAL" shell pm disable-user --user 0 com.google.android.apps.pixel.nowplaying  # Song recognition. Geoff, 2026-12-29
```

Android 17 refuses `pm uninstall --user 0` for a system app ("only root can delete system app"), so the browser is
disabled instead. `pm enable` undoes it. Step 6 may disable Glimpse the same way. Keep these, whatever the launcher hides: `com.android.launcher3` (it draws the Recents screen), the package
installer (disabling it can leave the phone unable to boot), and the captive portal login (it signs in to public Wi-Fi).

Check: `pm list packages -d` lists `org.lineageos.jelly` and `com.google.android.apps.pixel.nowplaying`. Check again after the first system update.

### 6. Apply the settings

```bash
adb -s "$SERIAL" shell "cmd statusbar set-tiles 'wifi,bt,hotspot,cell,flashlight,airplane,battery,color_correction,custom(io.github.glw907.semaphone.slauncher/.QuietTile)'"
scripts/settings.sh apply "$SERIAL"
adb -s "$SERIAL" shell cmd overlay enable-exclusive --category com.android.internal.systemui.navbar.threebutton
adb -s "$SERIAL" shell cmd audio set-volume 5 0
adb -s "$SERIAL" reboot
```

Quiet's switch, the last in the list, doesn't show until step 7 installs Slauncher.

Stream 5 is notifications. A call from any number rings, alarms sound, and other apps stay silent. Leave Do Not Disturb
off: on the first phone this step had turned it on, and it silenced most calls.

Check: after the restart, `scripts/settings.sh check "$SERIAL"` exits 0, `cmd audio get-stream-volume 5` ends in `0`,
and Back, Home, and Recents show at the bottom of the screen. On
2026-12-29 the volume was back at 5 after this restart, so set it again and check it after the next one.

If the person's file says `photos = "immich"`, make Immich the gallery and let its library into the
photo picker. `references/apps.md` "Photos" says why:

```bash
adb -s "$SERIAL" shell pm disable-user --user 0 org.lineageos.glimpse
adb -s "$SERIAL" shell device_config override mediaprovider allowed_cloud_providers codes.dreaming.cloudmedia
adb -s "$SERIAL" reboot
```

Check: after the restart, `pm list packages -d` lists `org.lineageos.glimpse`, and
`device_config get mediaprovider allowed_cloud_providers` prints `codes.dreaming.cloudmedia`. Check both again after
the first system update. To undo them, run `pm enable org.lineageos.glimpse` and
`device_config clear_override mediaprovider allowed_cloud_providers`.

### 7. Finish the setup

1. If the person chose a password manager, they sign in to it first. It fills in the later sign-ins. If their file says
   `none`, skip this.
2. Work through the "To automate" table in `references/hand-steps.md` from top to bottom. On the spare, find the route
   that works and record it. Where none does yet, read the step to the person and wait for them to confirm it.
3. The person signs in to each app, using the accounts gathered in step 1.
4. Install Slauncher, by "Install and the way back" in the `semaphone-build` skill. It becomes the home app, and the
   phone changes between light and dark with the sun:

   ```bash
   uv run --project tool semaphone install PHONE signed.apk
   uv run --project tool semaphone check PHONE
   ```

   `check` exits 0 when calls ring, Slauncher is the home app with its permissions and layout, and the versions match the
   phone's record.
5. Install the add-on, by steps 2 to 4 of "Sitting 7, in order" in the `semaphone-build` skill. It puts our fonts and the
   theme on the phone, and Geoff starts recovery for it. **Not yet run on a phone:** the install, and every command
   below. The theme stays off until the first command, and the second puts it above LineageOS's own colors:

   ```bash
   adb -s "$SERIAL" shell cmd overlay enable io.github.glw907.semaphone.theme
   adb -s "$SERIAL" shell cmd overlay set-priority io.github.glw907.semaphone.theme highest
   uv run --project tool semaphone check PHONE --addon
   ```

   `check` exits 0 when the add-on's files are in place and the phone reads our two background colors. When it says a
   color isn't ours, run all three again. This turns the theme off:

   ```bash
   adb -s "$SERIAL" shell cmd overlay disable io.github.glw907.semaphone.theme
   ```
6. If the phone was in use, put its old texts and calls back. Turn on airplane mode first. `--probe` tries it with made-up
   rows, and `--dry-run` prints the counts and changes nothing. Then run it without either:

   ```bash
   uv run --project tool semaphone restore-texts PHONE --texts FILE --calls FILE --dry-run
   ```

### 8. Test the phone

Run every row that applies. Record what happened, not what should have.

| Test | Pass |
| --- | --- |
| Call from a number in contacts | Rings with the contacts tone. The call pop-up shows while another app is open. |
| Call from a number not in contacts | Rings with the other tone |
| Text, WhatsApp, Discord, and Fluxer messages | Arrive with no sound, buzz, or pop-up, and wait in the pull-down list |
| Alarm set for two minutes ahead | Rings |
| Lock screen with messages waiting | Shows the time and no notifications |
| Mail, contacts, calendar | A change on the phone reaches the server, and a change on the server reaches the phone |
| A contact with a ringtone, after a contacts sync | Keeps its ringtone |
| Link tapped in a text and in an email | Opens in the link viewer |
| Every app on the person's list | Opens, signs in, and does its main job |
| Photos, if set to `immich` | A new photo reaches the server over Wi-Fi without opening Immich. The camera's thumbnail opens that photo in Immich, both unlocked and, after the PIN, from the lock screen. In Messages and in one other app, the photo picker shows a photo that is only on the server, and it attaches and sends. The picker still shows it after a restart |
| Photos, if set to `phone only` | The camera's thumbnail opens the photo in Glimpse, and Glimpse is in the longer menu |
| Auxio, if on the list | It lists every song copied to the phone, with covers, and a song plays after a restart in airplane mode |
| Tempus, if on the list | A downloaded album and playlist still open and play after a restart, first in airplane mode, then on mobile data with the music server out of reach. If the server has more than one library, switching between them changes what is shown. If Tempus fails the offline half, test DSub2000 (`paroj/DSub2000`) the same way |
| Bank and payment apps | Sign in, and approve a real payment or transfer that Geoff chooses and makes |
| Restart the phone | `scripts/settings.sh check` still exits 0 |

### 9. Finish

Turn off USB debugging by hand, last, because every check above needs it. On the first phone, leave it on while that is
the test phone, because each milestone is installed over the cable. Close the build record.

## Prove it repeats

Run this on the spare before provisioning anyone's phone, and again after any change to these files that affects a
build. The first phone doesn't wait for this, because it is the test phone (rule 2).

1. Finish a build and save `adb shell pm list packages --show-versioncode` and `scripts/settings.sh check` output.
2. Ask Geoff before the wipe. Then factory reset the phone.
3. Rebuild in a fresh session that has only this skill, the person's file, and the build record. Use the saved
   packages.
4. Compare with the output from step 1.

It passes when both outputs match, every row in step 8 passes, and nobody did anything the files don't say. If the
fresh session had to ask how to do a step, the test failed. Correct the file and run it again.

## Keep the files true

When a step is proved, change its status in the same session: `source` becomes `proved` in `settings.tsv`, and the
status line at the top of this file changes to say what has been run and when. When a step is wrong, replace it with
what worked. Don't leave the old version beside it.
