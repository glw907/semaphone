# Apps

Versions belong in the build record, not here. Package names marked * were not confirmed, so check them with
`aapt2 dump packagename` or `pm list packages` and correct this table. The "Signs in" column is an assumption for
FMD until it has been opened.

Two lists: every phone gets the default apps, and a person's file names the optional ones they want.

## Default apps, on every Semaphone

The default phone is self-contained (Geoff, 2026-12-30): everything on it works with no account, no server of ours, and
no computer. An app that needs one of those is optional.

| App | Package | Source |
| --- | --- | --- |
| microG Services | `com.google.android.gms` | GitHub `microg/GmsCore`, `com.google.android.gms-*.apk`. Not the `-hw` or `-user` file |
| microG Companion | `com.android.vending` | Same release, `com.android.vending-*.apk`. Not the `-hw` or `-user` file |
| mLauncher | `app.mlauncher` | GitHub `CodeWorksCreativeHub/mLauncher`, the `-Signed.apk` file |
| Calculator | `com.android.calculator2` | LineageOS |
| Maps (Vela) | `app.vela` | GitHub `PimpinPumpkin/Vela`, `vela-maps-arm64.apk` |
| Updater, link viewer | not built yet | This repo |
| Phone | `com.android.dialer` | LineageOS |
| Messages | `com.android.messaging` | LineageOS |
| Contacts | `com.android.contacts` | LineageOS |
| Clock (alarm, stopwatch, timer) | `com.android.deskclock` | LineageOS |
| Camera | `org.lineageos.aperture` | LineageOS |
| Calendar (Etar) | `ws.xsoh.etar` | LineageOS. It can keep a calendar on the phone only |
| Notes (Fossify Notes) | `org.fossify.notes` | GitHub `FossifyOrg/Notes`, `notes-*-foss-release.apk`. It has no internet permission |
| Photos (Glimpse) | `org.lineageos.glimpse` | LineageOS. Immich replaces it when `photos` is `immich` |
| Recorder | `org.lineageos.recorder` | LineageOS |
| FUTO Keyboard | `org.futo.inputmethod.latin` | GitHub `futo-org/android-keyboard`, with the English-244 voice model. On trial |
| Authenticator (Aegis) | `com.beemdevelopment.aegis` | GitHub `beemdevelopment/Aegis`, `aegis-v*.apk`. It has no internet permission. Left out when the person's file names a password manager. Certificate SHA-256, read from the publisher's source and not yet from a file: `C6:DB:80:A8:E1:4E:52:30:C1:DE:84:15:EF:82:0D:13:DC:90:1D:8F:E3:3C:F3:AC:B5:7B:68:62:D8:58:A8:23` |
| Slauncher | `io.github.glw907.semaphone.slauncher`, not built yet | This repo. The laptop tool installs it over the cable and makes it the home app. mLauncher stays installed as the way back |
| Our settings app | not built yet | This repo |

## Optional apps, chosen by each person

"Signs in" means `gather.md` needs an account entry for it. Apps that show who someone banks with or what
they own, such as bank and airline apps, are listed in the private data and never here.

| App | Signs in | Package | Source |
| --- | --- | --- | --- |
| Discord | yes | `com.discord` | Google catalog |
| WhatsApp | yes | `com.whatsapp` * | <https://www.whatsapp.com/android> |
| DAVx⁵ | yes | `at.bitfire.davdroid` | GitHub `bitfireAT/davx5-ose` |
| Fluxer | yes | `com.fluxer` | GitHub `fluxerapp/flutter_client`, `app-arm64-v8a-stablefcm-release.apk` |
| Immich | yes | `app.alextran.immich` | GitHub `immich-app/immich` |
| Immich Cloud Photos (Immich in the photo picker) | yes | `codes.dreaming.cloudmedia` | GitHub `Dreaming-Codes/immich-cloud-media`, `ImmichCloudMedia-v*.apk`. Goes with Immich whenever `photos` is `immich` |
| Thunderbird | yes | `net.thunderbird.android` | GitHub `thunderbird/thunderbird-android`. Pick a release named Thunderbird, because the repo also publishes K-9 builds |
| Auxio (music kept on the phone) | no | `org.oxycblt.auxio` | GitHub `OxygenCobalt/Auxio`, `Auxio_v*.apk`. "Music on the phone" below has its setup |
| Tempus (music from an OpenSubsonic server) | yes | `com.eddyizm.degoogled.tempus` | GitHub `eddyizm/tempus`, the `app-degoogled-release.apk` file. After signing in, turn on **Download only on Wi-Fi**, **Sync starred tracks for offline use**, and **Sync starred albums for offline use** |
| FMD | yes | `de.nulide.findmydevice` | F-Droid |
| Proton Pass | yes | `proton.android.pass.fdroid` | F-Droid |

For an app from GitHub, `uv run --project tool semaphone update PHONE` installs the newest version on a finished phone.
A store app is updated the same way, only when the command names it: `update PHONE APP`. The tool installs all of a store
app's files together. F-Droid and WhatsApp's site are still by hand. The `semaphone-build` skill's "Updates" has the steps.

During a build, Google catalog apps can arrive as several files. Install all of them together with `install-multiple`. For the spare
test, copy them from the phone while it still runs stock Android:

```bash
adb -s "$SERIAL" shell pm path "$PACKAGE"
```

Pull every path it prints. A missing split can crash the app later, not at install.

## Photos

The person's file sets `photos`.

- **`immich`:** Immich is the gallery, and it backs up the camera's photos. LineageOS's gallery, Glimpse, must be
  disabled. The camera first asks for an app that handles `android.provider.action.REVIEW`. Glimpse does and Immich
  doesn't, so while Glimpse is enabled the camera's thumbnail opens Glimpse. With no app to answer, the camera falls
  back to `VIEW`, which Immich handles. (Read in the lineage-24.0 camera source and the Immich v4.0.1 manifest.)
  Immich Cloud Photos goes on too. It puts the Immich library in Android's photo picker, the screen other apps show to
  attach a photo. Immich can't do that itself. Android accepts only apps on an approved list there, and LineageOS sets
  that list back to Google Photos at every start. `SKILL.md` step 6 therefore uses `device_config override`, which
  should win over the reset. If this app fails, backup and the gallery still work.
- **`phone only`, the default:** Glimpse stays enabled and shows in the longer menu, so there is a way to look at photos.

## Music on the phone

Auxio plays the files on the phone. It has no account, needs no server, and can't reach the internet. Tempus shows
nothing until it signs in to a server, even when the files are on the phone.

1. Copy the music into `/sdcard/Music/Library` with `adb push`.
2. Have the phone read the songs' tags. Files copied over the cable are listed without a title, artist, or album until
   this runs:

   ```bash
   adb -s "$SERIAL" shell 'content call --uri content://media --method scan_volume --arg external_primary'
   ```

3. Let Auxio read music and show its player:

   ```bash
   adb -s "$SERIAL" shell pm grant org.oxycblt.auxio android.permission.READ_MEDIA_AUDIO
   adb -s "$SERIAL" shell pm grant org.oxycblt.auxio android.permission.POST_NOTIFICATIONS
   ```

4. Open Auxio. Under **Music sources**, choose **System**, then **Save**. With **File picker**, version 4.1.5 doesn't
   keep the album covers (Auxio issue #1519).

After adding music later, run step 2 again and refresh the library in Auxio.

## Launcher lists

**First screen, in order:** Phone, Messages, Camera. A person's music app goes between Messages and Camera. Auxio or Tempus, whichever the person has, is shown as "Music" (Geoff, 2026-12-29). The person's
file can replace the list.

**Hidden:** every first-screen app, LineageOS's Settings (Geoff, 2026-12-29), and microG and its companion, the updater, the link viewer, DAVx⁵, FMD, Immich Cloud Photos, and LineageOS's
Files, Twelve, AudioFX, Seedvault, Camelot, SIM toolkit, and Recorder (Geoff, 2026-12-31). Glimpse is disabled or shown, as "Photos" says.

**Longer menu:** everything else. An app missing from `HIDDEN_APPS` shows here by itself. On the default phone that is
Calculator, Calendar, Clock, Contacts, Maps, Notes, and Photos (Geoff, 2026-12-30), and Authenticator unless
the person has a password manager. Settings joins them once our
settings app is built, and opens that app. Show Glimpse as "Photos".

## mLauncher file

Don't install mLauncher or load this file. Slauncher is the only launcher (Geoff, 2026-12-31). Backlog #12 takes these
steps out.

One flat JSON object. Its keys are the names in mLauncher's `PrefsKeys.kt`. Values not listed keep their defaults.

| Keys | Value |
| --- | --- |
| `APP_SIZE_TEXT`, `TEXT_PADDING_SIZE` | `40`, `14`. Sizes 18 and 28 were too small (Geoff, 2026-12-29). Both also apply to the longer menu |
| `CLOCK_SIZE_TEXT`, `DATE_SIZE_TEXT`, `BATTERY_SIZE_TEXT` | `72`, `34`, `20` |
| `LAUNCHER_FONT` | `"Custom"`, after loading Shippori Mincho (Google Fonts) by hand: **Features** > **Font Family** > **Custom**, then force-stop the launcher. Geoff asked for a classic, "gently zen" serif, and found the default font too heavy at size 40 (2026-12-29) |
| `STATUS_BAR` | `false`: no status bar on the home screen or app list (Geoff, 2026-12-29) |
| `HOME_ALIGNMENT_BOTTOM` | `false`, which centers the first-screen apps vertically (Geoff, 2026-12-29) |
| `PACKAGE_ALIAS`, with the real package name | A different name for an app, such as `"Music"` for the music app, `"Mail"` for Thunderbird, and `"Maps"` for Vela (Geoff, 2026-12-29) |
| `HOME_APPS_NUM` | The number of first-screen apps |
| `HOME_PAGES_NUM` | `1` |
| `HIDE_SEARCH_VIEW`, `HOME_LOCKED`, `SHOW_BATTERY` | `true` |
| `SHOW_WEATHER`, `GPS_LOCATION`, `SHOW_FLOATING`, `HAPTIC_FEEDBACK`, `SHOW_BATTERY_ICON`, `SHOW_PRIVATE_SPACES`, `AUTO_SHOW_KEYBOARD`, `SETTINGS_LOCKED` | `false` |
| `SWIPE_LEFT_ACTION`, `SWIPE_RIGHT_ACTION`, `LONG_SWIPE_LEFT_ACTION`, `LONG_SWIPE_RIGHT_ACTION`, `DOUBLE_TAP_ACTION` | `"Disabled"` |
| `APP_THEME` | `"Dark"` |
| `DRAWER_ALIGNMENT` | `"Left"` |
| `HOME_BUTTON_FLAGS` | `"0000000"` |
| `CONTEXT_MENU_FLAGS` | `"0011010"` (hide, rename, app info) |
| `APP_OPACITY` | `70` with a wallpaper. It is transparency: `100` shows the wallpaper undimmed, `0` hides it |
| `FIRST_OPEN`, `FIRST_SETTINGS_OPEN`, `SHOW_BACKGROUND` | `false` |
| `BACKGROUND_COLOR`, `APP_COLOR`, `CLOCK_COLOR`, `DATE_COLOR`, `BATTERY_COLOR` | Integers: black background, soft off-white text |
| `HIDDEN_APPS` | Array of package names |
| `APP_NAME_0`, `APP_PACKAGE_0`, `APP_ACTIVITY_0`, `APP_USER_0`, and so on up to `_3` | The first-screen apps |

`SHOW_WEATHER` is on by default and sends the phone's location to a weather service, so check it is off. A
color is a signed 32-bit integer: black is `-16777216` and the off-white is `-1513759`. `APP_USER` is `UserHandle{0}`.
A file with these keys restored correctly on 2026-12-29.

`<package>_ALIAS` is the key that `PACKAGE_ALIAS` stands for, such as `com.eddyizm.degoogled.tempus_ALIAS`. A first-screen
app takes its name from `APP_NAME_n` too, so set both. mLauncher has no setting for the space above and below the longer
menu. Olauncher has more space there, but no custom font option or settings file was found in its code (2026-12-29).
