# Steps not yet automated

The aim is for the person to do only what Android or a service reserves for a person. Everything else on this page is
waiting to be automated on the spare.

## How to automate a step

Use the first of these that works, then move the step out of this page and into the automated steps in `SKILL.md`:

1. A row in `settings.tsv`.
2. An `adb shell` command.
3. The app's import file or launch link.
4. Scripted taps. Dump the screen with `uiautomator dump`, find the control by its label or id, and tap its center
   with `input tap`. Never use fixed coordinates. Check the result by reading the setting back or dumping the screen
   again. Taps can break when an app or LineageOS updates, so rerun "Prove it repeats" after either changes.

To pass a secret to the phone, pipe the command to `adb -s "$SERIAL" shell` on standard input. A secret in the
arguments shows in the laptop's process list. Never save a screen dump or a screenshot that shows one.

## Scripted taps

`SERIAL=... python3 scripts/screen.py` prints the screen's controls. With labels, it taps each one in turn, then prints the
result. These points come from the first build:

- **The phone must be unlocked and awake.** Check `dumpsys window | grep isKeyguardShowing=` first. An app started behind
  the lock screen looks as if it opened. `svc power stayon usb` keeps the screen on, and `svc power stayon false` undoes it.
- **Print the screen before typing.** Text went to the wrong page when an app showed a welcome page first.
- **Wait for a list to load, then read it again.** The launcher's file list was empty the first time.
- **A loop of Next taps needs a limit.** A required field, such as the sender's name, stops it without an error.
- **Open a settings page by its activity name** when the app has no launcher entry, as with microG.
- **Mask or filter the output** when a page shows a password or mail.

To test sync, create an invented contact and event on each side, wait without pressing sync, and look on the other side.
Contacts took seconds and the calendar about a minute, so don't call it stuck early. Delete the test entries on the
server, then check that they left the phone.

## Reserved for a person

1. OEM unlocking and USB debugging on stock Android, the unlock confirmation, and the recovery menus.
2. LineageOS's setup screens, then USB debugging and **Always allow from this computer**.
3. The screen lock PIN. `locksettings set-pin` exists, but the person should type their PIN themselves.
4. The password manager sign-in, if the person has one. Without one, every password that only they know.
5. Codes sent by text or email, fingerprint enrollment, and any bank identity check.
6. Choosing and approving the test payment.
7. Turning off USB debugging at the end.

## To automate on the spare

Every route below is untested. "Source" means the command was read in LineageOS 24.0 or the app's code.

| Step | Try first |
| --- | --- |
| A call from any number rings, alarms sound, and other apps stay silent. | Leave Do Not Disturb off, because it silenced most calls on the first phone. A way to let through the apps in `allow_sound` isn't settled. `BACKLOG.md` #1, Quiet, holds the approved do-not-disturb setting |
| Phone ringtone: the unknown-caller tone | Copy the file to the phone's Ringtones folder, then a setting row or taps |
| Contacts ringtone on every contact, after contacts sync | `content update` on the contacts table's `custom_ringtone` column (source) |
| Block callers who hide their number. Let every other number ring. | Taps |
| Messages: sent sound off. Camera: shutter sound off. | Taps |
| Keyboard: suggestions, emoji key, and voice key off | Taps |
| Wallpaper: a picture, or plain black | Picture: proved 2026-12-29. Push it to Pictures, find its id in `content://media/external/images/media`, then `am start -a android.intent.action.ATTACH_DATA -t image/png -d content://media/external/images/media/ID --grant-read-uri-permission -n org.lineageos.glimpse/.SetWallpaperActivity` and taps on **Set wallpaper** > **Home and lock screen**. Do it before disabling Glimpse. Black: `cmd wallpaper set-dim-amount 1` (source, untested) |
| microG: permissions, **Google device registration**, **Cloud Messaging**, online location | Proved 2026-12-29. `pm grant` for fine, coarse, and background location, notifications, phone state, SMS, and accounts, then `cmd deviceidle whitelist +com.google.android.gms`. Open `com.google.android.gms/org.microg.gms.ui.SettingsActivity` and tap the two switches. In **Location** > **More options** > **Select online location service**, choose Positon, then turn on both **Request from online service** switches. **Self-Check** still leaves the Services Framework, storage, overlay, and work profile rows unticked |
| mLauncher: make it the home app, load its file | Proved 2026-12-29. `cmd package set-home-activity app.mlauncher/com.github.codeworkscreativehub.mlauncher.MainActivity`. Run `appops set app.mlauncher GET_USAGE_STATS allow`, tap through the welcome pages, then set it back to `default`. Push the file to Download, long-press home, and tap **Advanced** > **Backup/Restore** > **Restore** > **Downloads** > the file > **Select**. Restore clears every earlier launcher setting, but keeps the font file. So to change anything, edit the saved file and restore it again |
| Only if the person chose Proton Pass: it fills in passwords | `settings put secure autofill_service proton.android.pass.fdroid/proton.android.pass.autofill.ProtonPassAutofillService` (source) |
| DAVx⁵ account | Proved 2026-12-29. Grant contacts, calendar, and notifications with `pm grant`, and tap through the welcome pages. Start `LoginActivity` with the extras `url`, `username`, and `password`, sending the command on standard input so the password stays off the command line. Tap **Continue** > **Login** > **Finish**, then turn on the calendar under **CalDAV** and the Personal and shared books under **CardDAV**. The sign-in screen shows the password in a screen dump, so mask it |
| DAVx⁵: no 90-day limit on past events, no battery limits, permissions never removed | Proved 2026-12-29. `cmd deviceidle whitelist +at.bitfire.davdroid`, and `appops set at.bitfire.davdroid AUTO_REVOKE_PERMISSIONS_IF_UNUSED ignore`. In **Account settings**, clear **Past event time limit** and set both sync intervals to 15 minutes (they ship at 4 hours) |
| Thunderbird: account, check every 15 minutes, no new-mail notifications | Proved by taps 2026-12-29, except sending, which is untested. **Get started** > **Add an email account**, then the address and password. It finds the server itself. Enter the person's full name as they want it on messages, and ask for it first. It checks every 15 minutes by default. Then turn off **New mail notifications** under the account's **Sync & notifications** > **Notification style**. The settings import file is untried |
| Only if `photos` is `immich`: sign in, select the **Camera** album for backup, and turn backup on (it ships off). Leave cellular upload off, which is the default, so photos wait for Wi-Fi. | `pm grant` for photo access, `cmd deviceidle whitelist +app.alextran.immich` for the battery, taps for the rest |
| Only if `photos` is `immich`: Immich Cloud Photos. Sign in with the server address and the phone's API key, not with single sign-on, because Immich answers the same return link. Then make it the photo picker's source. | Taps for the sign-in, with the key sent on standard input. Then `content call --uri content://media --method set_cloud_provider --extra cloud_provider:s:codes.dreaming.cloudmedia.cloudmedia` (source). Check with `content call --uri content://media --method get_cloud_provider` |
| New contacts save to the synced Personal book | Proved 2026-12-29. The Contacts app asks the first time a contact is added. Choose the Personal book |
| Sign-ins for the other apps | With a password manager, it fills them in and the person taps to accept. Without one, the person types them. |

Leave emergency alerts on. Leave mLauncher's location and contacts permissions off. Its file picker needs the Files
app, so hide that app and never remove it.

Check for the launcher: the first screen shows the person's `first_screen` apps in order.
