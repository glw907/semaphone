# The unlock page: research

This page holds what the spec `2027-01-02-unlock-page.md` rests on: the value of every resource the overlay sets, what
LineageOS's source says about the page, and what was built and measured on the laptop. Tasks take their numbers from
here.

Two words mark each finding. **Read** means it was read in LineageOS's source and not run. **Run** means it was run on
the laptop on 2027-01-02. No phone or emulator was used, so nobody has seen this page on a phone.

## Where to look

| Short name | Where |
| --- | --- |
| SystemUI | `packages/SystemUI` in [`LineageOS/android_frameworks_base`](https://github.com/LineageOS/android_frameworks_base/tree/5aa1254b8fb37c11e691af6dab111d7660563fa7), at `5aa1254b8fb37c11e691af6dab111d7660563fa7` |
| Base | The rest of that repo, at the same commit |
| CrashRecovery | [`LineageOS/android_packages_modules_CrashRecovery`](https://github.com/LineageOS/android_packages_modules_CrashRecovery/tree/c4cbf2eaff7a83b3972c615adf2a657b9ac0d55d), at `c4cbf2eaff7a83b3972c615adf2a657b9ac0d55d` |
| akita | [`LineageOS/android_device_google_akita`](https://github.com/LineageOS/android_device_google_akita/tree/26fc16b9880a1fbc1d308182097aecfadc057ad0), the Pixel 8a, at `26fc16b9880a1fbc1d308182097aecfadc057ad0` |
| The built SystemUI | `priv-app/SystemUI/SystemUI.apk` on the `system_ext` partition of LineageOS's own Pixel 8a build of 2026-12-30 |

`keyguard/` below is `src/com/android/keyguard/` in SystemUI, and `bouncer/` is `src/com/android/systemui/bouncer/`.
"Bouncer" is LineageOS's word for the page that asks for a PIN.

## Settled with Geoff

- He chose the drawing, `docs/mockups/unlock-page.png`, over four rounds. He turned down the keypad near the top and the
  page with nothing between its title and its keys.
- The keys start at 292, like every Semaphone keypad.
- A line 2 thick under the dots, 36 in from each side. Claude took its color from the shared PIN page after Geoff picked
  the drawing.
- Only a theme. Nothing that checks a PIN or a finger changes.

## Which page the phone shows

LineageOS 24.0 holds two versions of this page. The older one is drawn from layout files, and an overlay can restyle it.
The newer one is written in Compose, in `compose/features`, and takes few of its sizes from resources.

**The older one runs.** Flags pick the version. **Run:** the file of flags in a LineageOS 24 build of 2026-12-20 for the
Pixel 8 (`/system/etc/aconfig_flags.pb`) has these on and read-only: `bouncer_ui_revamp`, `bouncer_ui_revamp_2`,
`notification_shade_blur`, `pin_input_field_styled_focus_state`, `revamped_bouncer_messages`,
`lockscreen_timeout_shortlink`, `lockscreen_larger_timeout_time_units`, and `lockscreen_timeout_deactivate_pin_pad`.
`scene_container` and `compose_bouncer`, which bring the newer page, aren't on. Both phones take the flags from the same
release settings (**read**), and sitting 15 sees which page shows.

The layout is `res-keyguard/layout/keyguard_pin_motion_layout.xml`, placed by `res-keyguard/xml/keyguard_pin_scene.xml`
(**read:** `keyguard/KeyguardSecurityViewFlipperController.java:135-136, 173-178`). `LOCKSCREEN_ENABLE_LANDSCAPE` is a
released flag, `src/com/android/systemui/flags/Flags.kt:179`, so it isn't the plainer `keyguard_pin_view.xml`.

If a later LineageOS turns the newer page on, most of our sizes are ignored, and its page shows with our colors.

## How an overlay gets in

- SystemUI declares no `<overlayable>`. **Read** in its source, and **run** on the built SystemUI with `aapt2 dump
  resources`. Without one, LineageOS lets an overlay that is preinstalled on the system, vendor, product, odm, or oem
  partition replace any resource: `CheckOverlayable` in `cmds/idmap2/libidmap2/ResourceMapping.cpp`. An overlay installed
  like an ordinary app would need LineageOS's own key. So ours goes in `/product/overlay` by the add-on, signed with our
  release key, as the theme does.
- The package is `com.android.systemui`. Our theme targets `android`, and one overlay package has one target, so this is
  a second package.
- It stays off until someone turns it on. `core/java/com/android/internal/content/om/OverlayConfig.java` makes an overlay
  with no configuration file changeable and off. Whether it is on is kept in the phone's data, so it outlasts a restart.
- LineageOS's own SystemUI overlays touch none of our names, so no priority command is needed.
- An overlay's value is used only when its qualifier fits at least as well as LineageOS's own:
  `libs/androidfw/AssetManager2.cpp:798-803`. So `num_pad_key_width`, which LineageOS sets in `values-sw360dp`, must be
  set there too, and each color with a night version needs both.
- Light and dark follow the phone by the ordinary `values-night` folder.
- **An overlay can replace a whole style.** The new style takes the place of the old one, with its parent and every
  attribute (`AssetManager2.cpp:1249-1340`), so each attribute the page needs is repeated in ours. An attribute we leave
  out falls back to the theme, which is why Emergency came out in capitals until `textAllCaps` was set. No overlay in
  LineageOS's own overlay repo does this. It is read in the source, and the values below were laid out by LineageOS's own
  layout code on the laptop.

## Every value the overlay sets

Package `io.github.glw907.semaphone.unlock`, in `apps/unlock`, built like `apps/theme`, with two additions:

```kotlin
androidResources {
    additionalParameters += "--no-resource-removal"
}
lint {
    disable += "MissingDefaultResource"
}
```

**Run:** without the first, `aapt2` drops the three pictures in `drawable-en` and says nothing. Its help calls the option
the one for building overlays. Without the second, `assembleRelease` stops with five errors. With both, the build
succeeds and the file holds 59 names: the 55 below and 4 of our own, which start `unlock_`. The manifest is the theme's,
with `android:targetPackage="com.android.systemui"`.

### Sizes

| Name | LineageOS | Ours | Also used by |
| --- | --- | --- | --- |
| `keyguard_pin_field_width` | 292dp | 339dp | SIM PIN pages |
| `keyguard_lock_padding` | 20dp | 0dp | Every unlock page, and two places on the lock screen |
| `secondary_message_padding` | 8dp | 0dp | Every unlock page |
| `keyguard_security_container_padding_top` | 20dp | 0dp | Every unlock page |
| `keyguard_security_view_top_margin` | 8dp | 0dp | Every unlock page |
| `num_pad_entry_row_margin_bottom` | 12dp | 0dp | SIM PIN pages |
| `keyguard_eca_top_margin` | 18dp | 72dp | Pattern, password, and SIM PIN pages |
| `keyguard_eca_bottom_margin` | 12dp | 18dp | The same |
| `num_pad_key_width`, in `values-sw360dp` | 84dp | 104dp | SIM PIN pages |
| `num_pad_key_width`, in `values-sw360dp-land` | | 84dp | The same, sideways |

Left alone: `keyguard_pin_field_height` (56dp), `num_pad_key_margin_end` (20dp), and `password_shape_size` (30dp).

On the pattern, password, and SIM PIN pages, the title moves up by about 28, Emergency gets 54 more above it, and the SIM
PIN page's keys get shorter to make room. They stay usable. A Semaphone uses a PIN, so only the SIM PIN page can be met.

### Colors

| Name | Light | Night |
| --- | --- | --- |
| `bouncer_fallback_bg` | `#DFD9D1` | `#151310` |
| `pin_bouncer_action_button_bg` | `#141F1C19` | `#14D0CDCA` |
| `unlock_text`, ours | `#1F1C19` | `#D0CDCA` |
| `unlock_note`, ours | `#47423C` | `#AEABA6` |
| `unlock_line`, ours | `#625C55` | `#918D87` |
| `unlock_press`, ours | `#141F1C19` | `#14D0CDCA` |

In `Colors.kt` these are `background`, `pressTint`, `mainText`, `secondText`, and, for the line, `faintText`.

### Styles

None has a parent except the digit's, which is `@android:style/Widget.DeviceDefault.TextView`. Every attribute is in the
`android:` namespace.

| Name | Attributes |
| --- | --- |
| `Keyguard.Bouncer.PrimaryMessage` | `textSize` 48dp, `lineHeight` 57dp, `textColor` `unlock_text`, `singleLine` true, `textAlignment` center, `gravity` center_horizontal, `ellipsize` marquee |
| `Keyguard.Bouncer.SecondaryMessage` | `textSize` 20sp, `textColor` `unlock_note`, `maxLines` 2, `textAlignment` center, `gravity` center_horizontal, `ellipsize` end. No `lines`, which would hold two lines open |
| `Keyguard.TextView.EmergencyButton` | `textSize` 28dp, `textColor` `unlock_text`, `textAllCaps` false, `letterSpacing` 0, `background` `kg_emergency_button_background`, `paddingLeft` and `paddingRight` 26dp, `stateListAnimator` `@null` |
| `Widget.TextView.NumPadKey.Digit` | `textSize` 44dp, `textColor` `unlock_text`, `singleLine` true, `gravity` center, `background` `@null`, `paddingBottom` 0dp |

The title, digits, and Emergency are in dp because titles and digits keep their size with Larger text
(`docs/design-rules.md`, "Larger text"). Lint warns of it, and that's only a warning.

### Drawables

| Name | What it is |
| --- | --- |
| `bouncer_pin_view_focused_background` | A `<layer-list>` with one `<item android:gravity="bottom\|fill_horizontal" android:height="2dp">` of `unlock_line` |
| `num_pad_key_background` and `kg_emergency_button_background` | A `<selector android:exitFadeDuration="100">`: `unlock_press` while pressed, and transparent otherwise |
| `bouncer_shape_1` to `bouncer_shape_6` | One 30 by 30 `<vector>` each, with the path `M8,15a7,7 0 1,0 14,0a7,7 0 1,0 -14,0z` |
| `pin_bouncer_delete_outline` and `pin_bouncer_delete_filled`, in `drawable-en` | "Undo" in Mincho at 28, a 72.83 by 40.54 `<vector>` |
| `pin_bouncer_confirm`, in `drawable-en` | "Enter", 74.48 by 40.54 |

Three of these have a trap, all **read**:

- The two word pictures must stay `<vector>`. `keyguard/NumPadButton.java:142` casts them, and any other kind crashes the
  page. The cast is skipped while the flag `lockscreen_timeout_deactivate_pin_pad` is on, so this is a guard.
- The key background must not be a `<shape>`. `keyguard/NumPadAnimator.java` colors a `<shape>` in code and draws the
  circle again. It leaves a `<selector>` alone, and its `mAnimator` is then null, so `NumPadKey.setEnabled` and
  `NumPadButton.setEnabled` return early and the keys don't dim during a wait.
- The PIN field's background must not be a `<selector>`. `keyguard/KeyguardPinBasedInputViewController.java:227-229`
  changes only that kind, so a `<layer-list>` keeps its line.

The word pictures are drawn by a script from `shippori_mincho.ttf`: each glyph's outline at 28, one after the other, in a
box as tall as the font's ascent and descent. They can't grow with Larger text or follow the language. They sit in
`drawable-en`, so a phone in another language keeps LineageOS's two pictures.

A screen reader doesn't read the pictures. It says `keyboardview_keycode_delete` and `keyboardview_keycode_enter`, which
are "Delete" and "Enter". The overlay makes the first "Undo".

### Words

`bouncer/shared/model/BouncerMessageStrings.kt` picks a title and a note for each case. Anything left out of this table
would show LineageOS's words, cut off at our size. The plural forms follow LineageOS's own:
`{count, plural, =1 {# second} other {# seconds}}`.

| Name | LineageOS | Ours |
| --- | --- | --- |
| `keyguard_enter_pin` | Enter PIN | Enter your PIN |
| `kg_unlock_with_pin_or_fp` | Unlock with PIN or fingerprint | Enter your PIN |
| `kg_fp_not_recognized` | Fingerprint not recognized | Enter your PIN |
| `bouncer_face_not_recognized` | Face not recognized | Enter your PIN |
| `kg_prompt_title_after_secure_lock_device` | 2-step verification | Confirm it’s you |
| `kg_wrong_pin_try_again` | Wrong PIN. Try again. | Wrong PIN |
| `kg_too_many_failed_attempts_countdown_seconds` | Try again in # seconds | # seconds |
| `kg_too_many_failed_attempts_countdown_minutes`, `_hours`, `_days`, `_years` | The same, in each unit | # minutes, and so on |
| `kg_primary_auth_locked_out_pin_shortlink` | Too many attempts with incorrect PIN, and a web address | Too many tries. Wait to try again. |
| `kg_primary_auth_duplicate_guess_pin` | Already tried that PIN. Try another. | You already tried that PIN. |
| `kg_wrong_input_try_fp_suggestion` | Or unlock with fingerprint | Nothing |
| `kg_bio_try_again_or_pin` | Try again or enter PIN | That didn’t match. |
| `kg_bio_too_many_attempts_pin` | PIN is required after too many attempts | Too many tries with a finger. |
| `kg_prompt_reason_restart_pin` | PIN is required after device restarts | The phone was restarted. |
| `kg_prompt_reason_signin_pin` | PIN is required to sign in | Your PIN is needed to sign in. |
| `kg_prompt_after_update_pin` | Device updated. Enter PIN to continue. | The phone was updated. |
| `kg_prompt_added_security_pin` | PIN required for additional security | Your PIN is needed for safety. |
| `kg_prompt_after_user_lockdown_pin` | PIN is required after lockdown | The phone was locked down. |
| `kg_prompt_pin_auth_timeout` | Added security required. PIN not used for a while. | It’s a while since you used your PIN. |
| `kg_prompt_auth_timeout` | Added security required. Device wasn’t unlocked for a while. | It’s a while since you unlocked. |
| `kg_prompt_after_dpm_lock` | For added security, device was locked by work policy | A work rule locked the phone. |
| `kg_prompt_after_adaptive_auth_lock` | Screen locked. Too many authentication attempts. | Locked after too many tries. |
| `kg_trust_agent_disabled` | Trust agent is unavailable | Unlocking by itself is off. |
| `kg_face_locked_out` | Can’t unlock with face. Too many attempts. | Too many tries with your face. |
| `keyboardview_keycode_delete` | Delete | Undo |

- `kg_primary_auth_locked_out_pin` is in the source and not in the built SystemUI, so it is left out.
- "Confirm it’s you" stands over two steps, the PIN and then a finger, so "Enter your PIN" would be wrong for the second.
- LineageOS can also pass in its own text about how a finger was placed. That shows as the note, in our type.
- The notes about a restart, a timeout, and an update show only when a finger is enrolled.
- Emergency's words come from Base, `lockscreen_emergency_call` ("Emergency") and `lockscreen_return_to_call` ("Return to
  call"). Neither changes, and both fit.

LineageOS has each string in more than 90 languages and regions. Ours replace only the default, which is US English. A
phone in another language, or in British or Canadian English, would keep LineageOS's words, and its long titles would be
cut off at 48. So the turn-on command refuses any other language. It reads `getprop persist.sys.locale`, and
`getprop ro.product.locale` when that is empty, as `readLocale` does (`core/jni/AndroidRuntime.cpp:462-510`). Only
`en-US` passes. Both empty is refused.

## Typefaces

The code sets these itself, so a style can't change them (**read**):

| Words | Family | Set in |
| --- | --- | --- |
| Title | `variable-title-large-emphasized` | `bouncer/ui/BouncerMessageView.kt:51` |
| Note | `variable-title-medium-emphasized` | The same, line 54 |
| Digits | `variable-label-small-emphasized` | `keyguard/NumPadKey.java:135-137` |
| Emergency | `variable-title-medium` | `keyguard/EmergencyButton.java:78` |

The add-on's `font-edit.sh` already points every `variable-` family at our fonts, and only the display, headline, and
clock ones at Mincho. The title, digits, and Emergency need Mincho too, so `serif_name`, on line 48, becomes:

```sh
serif_name='\n.* name="((google-sans|variable-)[^"]*clock|variable-(display|headline|title-large-emphasized"|label-small-emphasized"|title-medium"))'
```

**Run** on LineageOS's `fonts_customization.xml`: three lines of the result change, 179, 304, and 350, from
`zen_kaku_medium.ttf` to `shippori_mincho.ttf`. A second run on the script's own result exits 3, as it does today. The
install always starts from the build's own file, so the new edit goes on over an older add-on. Exit 3 doesn't prove the
three new names, so `check --addon` looks for them in the phone's font file.

The same three families turn to Mincho elsewhere in LineageOS. `title-large-emphasized` is the titles of its Settings
pages and dialogs. `title-medium` is in its music controls, its app installer, and its launcher. `label-small-emphasized`
is in a few small labels. They change whether the unlock page is on or off.

## Emergency

Its code sets two colors over whatever the style says (**read:** `keyguard/EmergencyButton.java`, `onFinishInflate`): the
words take `materialColorOnSecondaryContainer`, and the button behind them is tinted `materialColorSecondaryContainer`.
Both come from the theme that targets `android`.

Today our theme gives that pair wisteria, with words in the page's own color. Taking the button away would leave those
words on a background of the same color, and nobody could see them. So `apps/theme` changes the pair:

| Name | Today | Becomes |
| --- | --- | --- |
| `system_secondary_container_light` | `#614B73` | `#EAE4DD`, panel |
| `system_secondary_container_dark` | `#C3AED4` | `#221F1C`, panel |
| `system_on_secondary_container_light` | `#DFD9D1` | `#1F1C19`, main text |
| `system_on_secondary_container_dark` | `#151310` | `#D0CDCA`, main text |

The words then have a contrast of 12 on the page. With the unlock page off, LineageOS's button is a panel with words at
13.4 in light and 10.4 at night.

**When light and dark switch while the page shows** (**read**), Emergency keeps its old word color on the new background,
with a contrast near 1.1. `EmergencyButton.onFinishInflate` is the only place that sets its colors, and the reload that
follows a switch doesn't reach it. It still works, and opening the page again cures it. Its press tint is also close to
the page's color, so a press hardly shows.

**What it costs.** A few chosen things in LineageOS lose their wisteria and get a panel instead: the chosen keyboard in
the keyboard switcher, the chosen kind of screen recording, the chosen tab where a widget is picked, and the chosen
importance of a notification. The unfilled part of some sliders becomes panel.

The fallback keeps LineageOS's pill behind Emergency, in wisteria with words in the page's color. It needs no change to
the pair, it cures the switch fault, and it puts a filled button on a page that has none. Drawing the word into the button's picture was ruled out,
because the same button says "Return to call" during a call.

## The background

`BouncerColors.surfaceColor` gives the page its color (**read:** `bouncer/ui/BouncerColors.kt`). While LineageOS's blur is
on, it lays `shade_panel_fg` over `shade_panel_bg` over `shade_panel_scrim`, all three from Base. Otherwise, for example
in battery saver, it uses SystemUI's own `bouncer_fallback_bg`.

With `shade_panel_fg` solid, nothing under it shows, so that one color is enough. It goes in `apps/theme`, because its
target is `android`: `values/panel.xml` with `#DFD9D1` and `values-night/panel.xml` with `#151310`.

The pull-down panel uses the same function, `src/com/android/systemui/shade/ui/ShadeColors.kt:33-46, 90-96`. Today it is a tint
over a blurred picture of the page behind it. It becomes our plain background. **A theme can't change one without the
other.** Every page of ours is plain, so this looks right to us, and it is Geoff's to see.

## Where everything lands

**Run** on the laptop, with LineageOS's own layout and scene files and its own view classes at 411 by 914, holding the
values above. The Pixel 8a's status bar is 57.5 high (akita, `overlay/FrameworkResOverlayVendorAkita/res/values/dimens.xml:10`),
and LineageOS keeps the title below it.

| | Drawing | Text at 1.0 | At 1.3 | At 2.0 |
| --- | --- | --- | --- | --- |
| Title, top | 54 | 57.5 | 57.5 | 57.5 |
| Note, top | 114 | 127.6 | 127.6 | 127.6, on two lines |
| Dots, center | 218 | 223.4 | 225.7 | 252 |
| Line, top | 248 | 249.4 | 251.7 | 278 |
| Line, left and right | 36 and 375 | 36.2 and 374.9 | The same | The same |
| First row of keys, top | 292 | 292.6 | 292.6 | 292.6 |
| Each row | 104 | 104 | 104 | 104 |
| Emergency, top | 788 | 788.6 | 788.6 | 788.6 |

The keys' columns are centered at 81.7, 205.9, and 330.1. A note on two lines at 1.0 moves the line to 260.9. Sideways,
which the phone never is by default, the page works and the title is cut off.

**Run:** widths in Mincho at 48, where 375 is free: "Enter your PIN" 347, "Confirm it’s you" 364, "Wrong PIN" 260, and
"59 minutes" 248. Every note at 20 is at most 315 wide. At 1.3 the two longest go to two lines.

**Run:** contrast on the page. The line is 4.71 in light and 5.62 at night, and 3 is the least for a line. The note is
7.1 and 8.1, and the words are 12.1 and 11.7.

The shared PIN page, `apps/design/.../design/keys/PinPage.kt`, draws its line in `faintText`, 2 thick, and 32 in. This one
can't match its ends. `keyguard_pin_motion_layout.xml:107` gives the PIN field a right margin of 72dp, and
`RelativeLayout.getChildMeasureSpec` (`core/java/android/widget/RelativeLayout.java:807-809`) then caps it at 339.4 of
411.4. **Run:** asking for 347dp gave the same 339.4.

## What a theme can't do

| In the drawing, or wanted | What happens |
| --- | --- |
| A failure in ochre | The code colors the title, so it stays in the text color |
| The line 32 in, like the shared PIN page's | 36 in, because of LineageOS's margin |
| Keys that dim during a wait | They look the same and do nothing |
| Emergency right after a switch of light and dark | Almost invisible until the page is opened again |
| Undo and Enter always there | With LineageOS's auto-confirm PIN on, Enter is hidden, and Undo is hidden until a digit is typed (`KeyguardPinViewController.java:156-195`) |
| The title at 54 | 57.5, below the status bar |
| The note at 114 | About 14 lower, because a line of Mincho at 48 is 70 high |
| "Undo" and "Enter" as text | Pictures of the words, which don't grow or follow the language |
| No movement after a wrong PIN | LineageOS shrinks the keys in a quick wave, in `keyguard/KeyguardPinBasedInputView.java:284` |
| The line changing with light and dark at once | The line and the tint are read again only when the page is rebuilt. Until then the old line is fainter, with a contrast of 2.35 in light and 2.81 at night |
| Only this page's background | The pull-down panel changes too |
| Undo and Enter changed here alone | The PIN page inside an app, `CredentialPinPad.kt:88,116`, shows the same two pictures on round buttons |

## Wrong PINs

`services/core/java/com/android/server/locksettings/SoftwareRateLimiter.java:107-127` in Base (**read**). The fifth wrong
PIN brings a wait of 1 minute, the sixth 5 minutes, the seventh 15, the eighth 30, the ninth 90, the tenth 4 hours, and
it goes on to years. The same wrong PIN twice counts once, so a sitting needs five different ones. It must never go to
six. Failures add up until a right PIN, so the sitting unlocks once first. The phone remembers a wrong guess for 5
minutes (`SAVED_WRONG_GUESS_TIMEOUT`), so the five are typed inside that time.

## When it goes wrong

**Read**, except where marked.

- **The overlay is missing, or off.** LineageOS's own page shows, with our colors and typefaces.
- **LineageOS renames or removes something we replace.** That one value is skipped with a line in the log, and the rest
  still apply: `ResourceMapping::FromContainers` in `cmds/idmap2/libidmap2/ResourceMapping.cpp`. The page is then part
  ours and part LineageOS's, and it works. Nothing crashes.
- **LineageOS starts to use a better qualifier.** Its value wins over ours, with no message.
- **An update restarts into our overlay before anyone has checked it.** So `off` comes before each LineageOS update, and
  the names check, `on`, and a look come after it, on the cable.
- **A value the code can't use.** This is the one way an overlay can crash SystemUI: a picture of the wrong kind, a
  picture that can't be read, an attribute a view needs and a style of ours lacks, or a countdown string that
  `MessageFormat` can't parse. `PluralsMessageFormatter.format` has no catch, and `BouncerMessageViewBinder.kt` and
  `KeyguardAbsKeyInputViewController.onTick` call it. SystemUI also draws the status bar,
  the lock screen, and the panel, so all of them go black and come back, again and again.
- **What LineageOS then does.** After 5 crashes in 1 minute (`PackageWatchdog.java:154,157` in CrashRecovery), or 5 failed
  starts in 10 minutes (lines 167 to 169), it restarts the phone, and later stops in recovery with "Can't load Android
  system. Your data may be corrupt." and the choices "Try again" and "Factory data reset". Nothing is erased without that
  choice and a second yes. `RescueParty.isDisabled` skips these steps on a `userdebug` build, which LineageOS's are
  (**run** on the Pixel 8 build: `ro.build.type=userdebug`). Then the crashes just go on until the overlay is turned off.
- **Safe mode doesn't help.** Nothing in the overlay code looks at it.

The ways back, in order:

1. **On the cable:** `adb -s SERIAL shell cmd overlay disable io.github.glw907.semaphone.unlock`. A laptop the phone
   already trusts is let in while the phone is locked, and even before its first unlock. The trust ends 7 days after the
   laptop last connected (`DEFAULT_ADB_ALLOWED_CONNECTION_TIME`, `core/java/android/provider/Settings.java:17859`), and
   the prompt to trust it again is a SystemUI page. LineageOS has a setting,
   `trust_restrict_usb`, that at 1 turns USB off while locked and at 2 always, and it must be 0 (`services/usb/java/com/android/server/usb/UsbDeviceManager.java:2119-2132`).
   It is read with `settings --lineage get global trust_restrict_usb`. The overlay is at
   `/product/overlay/SemaphoneUnlock/SemaphoneUnlock.apk`. `cmd overlay list io.github.glw907.semaphone.unlock` prints
   `[x]` for on, `[ ]` for off, `---` for any other state, and nothing when it is missing. One value is read with
   `cmd overlay lookup com.android.systemui com.android.systemui:dimen/num_pad_key_width`.
2. **When the phone won't let the laptop in:** recovery needs no unlock. Volume Down and Power reach it, and the removal
   zip goes in from there. It takes the whole add-on away, and the data stays.
3. **If that fails too:** LineageOS's own build, by "The ways back" in the `semaphone-build` skill.

With no laptop near, there is no way to turn it off. The keys are still LineageOS's, in the usual places, so a page that
only looks wrong still takes the PIN. Emergency is on it. That is why it goes on only in a sitting, with the cable in, and
why the first restart happens on the cable.

## The names check

`scripts/unlock_names.py` reads `apps/unlock/src/main/res` and the copy of LineageOS's source, at `LINEAGE_SOURCE_DIR` or
`~/.cache/lineage-source`. Names come from `res`, `res-keyguard`, and `res-product` in SystemUI, each with its type and
qualifiers. It reports four things:

- a name that is gone, or has another type
- a name where LineageOS has a `night` or `sw360dp` version and we don't, since ours would lose. Exactly those two count,
  and `-land` doesn't
- `shade_panel_fg` gone from Base, `core/res/res/values/colors.xml`
- a file of LineageOS's that changed since we last read it, from the list below

The first three exit 1. The fourth prints `read again:` and the file's name, and exits 1 too, until someone has read the
change and run `--accept`, which writes the new hashes. A task session may do that and say so in its pull request. If the change
alters a value on this page, it stops and reports. It isn't a gate leg, because the source is outside this repo and
moves by itself, so an unrelated task would fail on it. It is run after each LineageOS update.

**Run,** as a trial script with the first two parts: `55 names, 0 wrong`. On a copy with one name changed and the night
folder gone, it found all 4 faults.

| File in SystemUI | SHA-256 starts |
| --- | --- |
| `res-keyguard/layout/keyguard_pin_motion_layout.xml` | `47e1e5e3148a` |
| `res-keyguard/xml/keyguard_pin_scene.xml` | `7812c2859129` |
| `keyguard/NumPadKey.java` | `e00872150c6f` |
| `keyguard/NumPadButton.java` | `f170bedaae1a` |
| `keyguard/EmergencyButton.java` | `82abf5adf393` |
| `keyguard/KeyguardPinBasedInputView.java` | `2687520e00f4` |
| `keyguard/KeyguardPinBasedInputViewController.java` | `d6b7eda431cb` |
| `bouncer/ui/BouncerMessageView.kt` | `c84fa34b1cbd` |

It can't see a flag, so it won't say that the newer page was turned on. Flags aren't in the source this repo copies. The
look after each update is what finds that.

## What the laptop proved about the build

**Run** in a scratch copy of `main` at `cdaecae`, with `apps/unlock` added and `apps/theme` changed as above:

- `ThemeTest` fails in two tests until it knows the new pair and the two `panel.xml` files. With those changes it passes.
- `:unlock:lintDebug`, `:unlock:assembleRelease`, and `:theme:assembleRelease` succeed. The unlock file is 20,680 bytes.
- `scripts/check_parts.py apps` passes with the new module there.
- Every name we replace is in the built SystemUI, with the same type.

In `ThemeTest`'s `forName`, `secondary_container` joins the names that give `panel`, and `on_secondary_container` gives
`mainText` ahead of the `on_` line.

## What only a phone can settle

- That the page, its typefaces, and its colors come out as the laptop laid them out.
- That LineageOS draws `<selector>` and `<vector>` replacements as the code says.
- How the pull-down panel looks when it is plain, and how the PIN page inside an app looks with our two words.
- That the phone's build is `userdebug`, and that `trust_restrict_usb` is 0.
- Whether LineageOS's auto-confirm PIN is on, and how Emergency looks after a switch of light and dark.
- Whether a thumb reaches every key and Emergency, for Geoff and for the phone's owner.

## Proposed record

### 0018. An overlay restyles the unlock page, and it starts off

```markdown
# 18. An overlay restyles the unlock page, and it starts off

## Status

Accepted

## Context

LineageOS's PIN page is the one page everyone meets many times a day, and it looks like nothing else on a Semaphone. The
page belongs to SystemUI, and if it breaks, its owner is locked out. The plainest option is to leave its layout alone and let the theme and our fonts color it.

## Decision

A second overlay, `apps/unlock`, replaces SystemUI's resources for that page and nothing else. Nothing that checks
a PIN or a finger is touched. The add-on always carries it. It stays off
until `semaphone unlock-page PHONE on`, which runs only with the phone on the cable.

## Consequences

Holding it costs a check after each LineageOS update, `scripts/unlock_names.py`, and a look at the page. A LineageOS that
turns on its newer page would ignore most of it. Three things outside the page change with it: the pull-down panel is
plain, the PIN page inside an app gets our two words, and some of LineageOS's titles are in the serif. A failure can't be
in ochre. One command on the cable undoes it.
```
