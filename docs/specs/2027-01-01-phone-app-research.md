# The Phone app: research

This page holds what the spec `2027-01-01-phone-app.md` rests on: what Geoff settled, what LineageOS's source says, and
what Google's pages say. It replaces the page of the same name from earlier that day, which said Geoff hadn't chosen an
approach. He has since chosen the first one.

Everything from the source was read on LineageOS's branch `lineage-24.0`. **Nothing here has been run.** Each part ends
with what is unproved and where it can be settled.

## Where to look

| Short name | Repo, in `github.com/LineageOS` |
| --- | --- |
| Telecomm, TC | `android_packages_services_Telecomm` |
| Telephony, TP | `android_packages_services_Telephony` |
| Dialer, DI | `android_packages_apps_Dialer`, LineageOS's Phone app, `com.android.dialer` |
| Base, FB | `android_frameworks_base` |
| Permission, PM | `android_packages_modules_Permission` |
| opt_telephony, OT | `android_frameworks_opt_telephony` |
| CP | `android_packages_providers_ContactsProvider` |
| BN | `android_packages_providers_BlockedNumberProvider` |

`IC` is Telecomm's `InCallController.java` and `CM` is its `CallsManager.java`. `Call.java`, `InCallService.java`,
`TelecomManager.java`, and `CallEndpoint*.java` are in Base, `telecomm/framework/java/android/telecom/`. LineageOS's
manifest also lists a `modules/Telecom`, but its top level holds only `apex` and `tests`, so TC is the code to read.

## Settled with Geoff

- Phone, Contacts, Messages, and Slauncher can each assume the others are there. They use LineageOS's stores for calls,
  texts, and people. Messages holds the default texting role.
- Phone works with any carrier, and voicemail is heard by calling the mailbox.
- Every incoming call takes the whole page, and so does a second call. After a call, you return to what you were doing.
- Each person has one entry in the list, whatever number was used. An unknown number has one entry. Each hidden call has
  its own. A missed call you have returned shows "You called", with no ochre. Voicemail is on top if the carrier says so.
- "Call" opens a page with "Find a name", Keypad, and Voicemail, then everyone. A person's page has Call, Message, Send
  a photo, and All calls, with "Edit" in the corner. All calls shows what happened, then the number and the time.
- Typing during a call is out: "Possible, but not unless the phone really takes off."
- "Decline and text" is plain words above the corner words: "I think that makes sense."
- The pages during a call: "That works."
- A call that Quiet silences leaves the screen dark, opens no page, and becomes a missed call, even while the phone is
  in use. He chose this on 2027-01-01 over showing the page silently, and over showing it only when the screen is
  already on.

## Three ways to build it

Geoff chose the first on 2027-01-01.

1. **Our own app on the public calling interface**, by Google's
   [guide](https://developer.android.com/develop/connectivity/telecom/dialer-app), with LineageOS's Phone app kept
   behind it as the backup.
2. **The same, with a list of voicemails to play.** In the US this works only on T-Mobile. It can be added later.
3. **A changed copy of LineageOS's Phone app.** It builds only with the whole system's build tools, and its screens are
   written the old way.

## The handover to LineageOS's Phone app

**It covers a crash and not a hang.** Telecom binds LineageOS's Phone app when ours dies, returns nothing, or can't be
reached (IC:264-305, 526-537). Google's guide says the same of an app that returns nothing. Nothing in Telecom times out
if ours only hangs (IC:411-417), so the phone would ring with no answer button.

The system does time a service that hangs while it starts or binds: 20 seconds in the foreground and 200 in the background
(Base `ActivityManagerConstants.java:320-325`, `ActiveServices.java:8278-8329`). We found nothing that catches a hang
after binding. The spec's watchdog turns a hang into a death, which Telecom does handle.

**LineageOS's Phone app must stay enabled.** Emergency calls and the handover use it and show its screens
(`DefaultDialerCache.java:110-114`). Google's guide says: "The preloaded dialer will ALWAYS be used when the user places
an emergency call". Our keypad may still dial an emergency number (`NewOutgoingCallIntentBroadcaster.java:200-210`).

**Telecom lets our service open a page from the background** (`BIND_ALLOW_BACKGROUND_ACTIVITY_STARTS`, IC:412-414).

**LineageOS's page doesn't always open by itself after the handover.** For a ringing call its notice carries a full-screen
intent, which opens the page on a locked phone. On an unlocked one we expect a pop-up with its two answers, and haven't
read that part. For an answered call it posts a quiet ongoing notice and opens nothing (Dialer
`StatusBarNotifier.java:284-351`). `TelecomManager.showInCallScreen` opens the page whenever there is a call and it isn't
showing (`TelecomServiceImpl.java:1809`, IC:2052, Dialer `InCallPresenter.java:1053-1064`). The holder of the phone role
may call it. The caller must outlive `:call`, and a process nothing uses may be frozen after 10 seconds (Base
`config_defaultFreezerDebounceTimeout`). Our own dead page can't ask, because a crash finishes it
(Base `AppErrors.java:998`).

**A crash before Telecom connects isn't reported to it.** The system reports a death only for a service that had
connected. It starts ours again after about a second, and after a second crash within 2 minutes the next try may be 30
minutes off. That wait rests on the process counting as foreground, which we didn't confirm. A service that returns null from
`onBind` is different: Telecom drops it, posts a notice that it isn't responding, and connects LineageOS's app (IC:279-291,
445-450, 525-537).

These two were read on 2027-01-01 at Telecomm `d75099ec2`, Dialer `2ef6b575d`, and Base `5aa1254b8`.

*Unproved:* all of it by running: the handover after a kill, LineageOS's page after an answered call, a start that fails, the handover after our own process ends itself, how long it
takes, and whether the call goes on meanwhile. The spec's `skeleton` task and sitting 12 settle these.

## The emulator

- It is installed only on the desktop, by Geoff's ruling in `docs/phone-software-notes.md`, "Emulator, 2026-12-30": "only
  on the HP, because it has more RAM."
- It runs Google's own system image and not LineageOS. The same file says the emulator and the picture tests
  "prove nothing about LineageOS". It proves only the calling code the two share, so a phone repeats each proof.
- `.claude/hooks/phone-guard.py` refuses `adb` to any task session, so no task can run a proof. A sitting does.
- `adb emu gsm call` makes a fake incoming call. `cmd phone emergency-number-test-mode` makes a made-up number count as
  an emergency number (TP `TelephonyShellCommand.java:99`), so no test dials a real one.

## Voicemail in LineageOS's Phone app

Its visual voicemail switch is the key `is_enabled` in that app's private preferences (DI
`java/com/android/voicemail/impl/settings/VisualVoicemailSettingsUtil.java:36-44`). We found no command that sets it over
the cable. It is turned off by hand in that app's own settings, before the role moves. An owner whose carrier has no
visual voicemail has nothing to turn off.

## Reading the ear sensor while it rings

LineageOS's Phone app keeps an incoming page black while the sensor is covered (DI `AnswerProximitySensor.java`, in
`java/com/android/incallui/answerproximitysensor/`). It does so only if the screen was off when the call arrived, never
for a waiting call, and only until the first uncovered reading. Ours copies those three limits and none of the code.

*Unproved:* how our page behaves in a real pocket. Only a phone with a sensor settles it.

## During a call, from the source

### The Quiet mark
**Yes, with READ_CONTACTS, which the role grants.** Without it, Telecom strips the mark, name, and photo (IC:3324-3347). Read it from `call.details.extras`.

**It is there at the first `onCallAdded`.** Telecom sets it at CM:1190-1200, then calls `addCall` in the same method. If filtering times out, the mark can be absent or false, and the ringer asks again (`Ringer.java:773-783`). So only `true` may mean silenced.

*Unproved:* seeing it run. Emulator: Quiet on, one fake call, log the extras in `onCallAdded`.

### Each case

**Two lines.** The call arrives in `STATE_SELECT_PHONE_ACCOUNT`, with the lines in `details.intentExtras` under `EXTRA_SUGGESTED_PHONE_ACCOUNTS`. Answer with `phoneAccountSelected(handle, setDefault)`, or `disconnect()` to cancel (Call.java:98, 276-300, 2103; CM:4649-4665).
*If it's missed:* it never dials. A flag decides whether Telecom drops it after a timeout or leaves it waiting (CM:2870).

**Keypad tones.** `playDtmfTone(digit)`, then `stopDtmfTone()` on finger up, cancel, and leaving the page (Call.java:2042-2075). Telecom plays the sound the person hears, so ours must not.
*If the stop is missed:* the tone runs on.

**Dialed pauses.** A comma needs nothing. A semicolon calls `onPostDialWait(call, remaining)`; answer with `postDialContinue(true or false)` (Call.java:1546-1555, 2095; Telephony `TelephonyConnection.java:1177-1186`).
*If it's missed:* the extension or PIN is never sent, and nothing says so.

**Why a call failed.** At `STATE_DISCONNECTED`, read `details.disconnectCause`. `getLabel` and `getDescription` are for the person; `getReason` is for logs (Base `DisconnectCause.java:256-280`). `onCallRemoved` can follow at once (CM:4988-4996), so copy the cause and hold the page ourselves. LineageOS holds it 0.2 to 5 seconds by cause (Dialer `CallList.java:57-59, 541-568`).
*If it's missed:* the page vanishes unexplained.

**Hidden number.** `getHandle()` is null unless the number may be shown (Telecomm `ParcelableCallUtils.java:249-252`). Use `getHandlePresentation()`: restricted, unknown, payphone, or unavailable (TelecomManager.java:1140-1160).
*If it's missed:* a null crash, which hands the call to LineageOS's app.

**Second call** (Telecomm `CallSequencingController.java:181-196, 269-480`).
- **Answer:** `answer(STATE_AUDIO_ONLY)`. Telecom holds the first call itself. If one is already held, answering **drops the held call**.
- **If the line can't hold:** answering may end the live call. `EXTRA_ANSWERING_DROPS_FG_CALL` in the extras warns of this (1202-1216).
- **Hold and swap:** `hold()` and `unhold()`, when `CAPABILITY_HOLD` is present. To swap, call only `unhold()` on the held call.
- **Failure is silent,** so draw only what `onStateChanged` reports.
- **A second ringing call,** or one arriving while ours is dialing, normally goes straight to missed (CM:1242-1261).
- **When the live call ends:** if our person ended it, Telecom brings back a held call on the same service. **If the other person hung up, the held call normally stays held** (`CallsManagerCallSequencingAdapter.java:204-259`).

*If it's missed:* someone waits in silence.

**Real-time text.** `onRttRequest(call, id)`, then `respondToRttRequest(id, false)` (Call.java:1630, 2225). Only the connected app is asked (IC:2169-2215).
*If it's missed:* the asker waits; sound continues.

**Video as sound.** `answer(VideoProfile.STATE_AUDIO_ONLY)` is sent on as a voice answer (opt_telephony `ImsPhoneCallTracker.java:2274-2319`). A request during a call needs a callback registered on `call.videoCall`: `onSessionModifyRequestReceived`, refused with `sendSessionModifyResponse` carrying an audio-only profile (InCallService.java:968, 1026).
*If it's missed:* the asker waits; sound continues.

*Unproved:* whether the carrier can hold; what an incoming text call does on answer; how the carrier treats video. The emulator can settle selection, pauses, causes, and hidden numbers. The rest needs a phone with a real line.

### Lock screen, first unlock, and the ear

**Lock screen.** LineageOS's page uses `FLAG_SHOW_WHEN_LOCKED` and `FLAG_TURN_SCREEN_ON` (Dialer `InCallActivity.java:254-270`). It also posts a call notification with a full-screen intent (`StatusBarNotifier.java:881-889`). Ours can use `setShowWhenLocked(true)` and `setTurnScreenOn(true)`. Turning the screen on works only for a fresh page, so LineageOS recreates its page for a second call (590-605).

**Before first unlock.** Telecom finds only services marked `directBootAware` (Base `ComputerEngine.java:2797-2810`). Unmarked, ours isn't found and LineageOS's app, which is marked (Dialer `AndroidManifest.xml:537-574`), takes the call. Marked, ours gets the call but can't reach contacts, call history, or its ordinary storage.

**At the ear.** Hold `PROXIMITY_SCREEN_OFF_WAKE_LOCK` from dialing to the end, never while ringing. Let go for speaker, headset, or Bluetooth. Release with `RELEASE_FLAG_WAIT_FOR_NO_PROXIMITY` (Dialer `ProximitySensor.java:60-330`). It needs only WAKE_LOCK.

*Unproved:* whether opening the page directly is enough on a locked phone, without the full-screen intent. Test both on a locked emulator, then restart and call before unlocking. The ear sensor needs a phone.

### Audio routes
**Current** (InCallService.java):
- `onAvailableCallEndpointsChanged` (788), `onCallEndpointChanged` (762), `getCurrentCallEndpoint` (700)
- `requestCallEndpointChange` (686), using only an endpoint from the list
- `setMuted` (637) and `onMuteStateChanged` (796)

Types are earpiece, Bluetooth, wired headset, speaker, and streaming (CallEndpoint.java:48-63). Telecom supplies Bluetooth names, possibly blank, so BLUETOOTH_CONNECT isn't needed. A change fails after 2 seconds, and a newer request cancels an older one (Telecomm `CallEndpointController.java:46, 90-127`). The list may be empty at first (IC:2868).

**Deprecated:** `setAudioRoute`, `requestBluetoothAudio`, `getCallAudioState`, `onCallAudioStateChanged`, `getAudioState`, `onAudioStateChanged`, `getPhone`, `onPhoneCreated`, `onPhoneDestroyed`.

*Unproved:* Bluetooth switching. Needs a phone and a headset.

### Ringing and silencing
**Telecom rings and vibrates; the app must not** (`Ringer.java:344-600`). Leave out the `IN_CALL_SERVICE_RINGING` metadata, which would hand us the job (IC:3262-3306). Vibration follows the phone's own setting.

A volume key silences the ringer and never reaches our page. The power key silences it, then the screen goes off (Base `PhoneWindowManager.java:5255-5303, 1222-1235`). Both arrive as `onSilenceRinger()` (IC:2102-2117; InCallService.java:845). The call is still ringing, so keep the page. Our page can silence with `TelecomManager.silenceRinger()`, allowed for the default dialer (Telecomm `TelecomServiceImpl.java:3847-3856`).

LineageOS has settings that make volume or Home answer, and power end a call. Volume-answer and power-ends are off by default; I didn't confirm Home's default.

*Unproved:* the callback arriving. Emulator: press each key while ringing.

### Permissions for a live call
**Nothing in a live call needs the privileged add-on.**

**To hold the role** (Permission `roles.xml:230-306`): a page for DIAL, one for DIAL with `tel:`, and an in-call service guarded by `BIND_INCALL_SERVICE`, with `IN_CALL_SERVICE_UI` true and no car-mode mark.

| Permission | Level | How we get it |
|---|---|---|
| READ_CONTACTS, READ_PHONE_STATE, CALL_PHONE, ANSWER_PHONE_CALLS, POST_NOTIFICATIONS | dangerous | Role grants; still declare |
| WAKE_LOCK | normal | Declare |
| USE_FULL_SCREEN_INTENT | normal, appop | Declare; confirm with `canUseFullScreenIntent()` |
| FOREGROUND_SERVICE, FOREGROUND_SERVICE_PHONE_CALL | normal | Declare, only if we run a foreground service; the role meets its other condition |
| BIND_INCALL_SERVICE | signature, privileged | Our service demands it; we don't hold it |
| BLUETOOTH_CONNECT, VIBRATE, MODIFY_PHONE_STATE, TURN_SCREEN_ON | various | Not needed |

Levels are from Base `core/res/AndroidManifest.xml`.

*Unproved:* the grants on a real install. Emulator: give the role, then list what was granted.

## Outside a call, from the source

### Call history

**Telecom writes every row.** Our app reads them and may mark or delete them.

| Need | Column |
|---|---|
| Kind | `TYPE`: 1 in, 2 out, 3 missed, 5 declined, 6 blocked, 7 answered elsewhere |
| Number | `NUMBER`, empty if hidden |
| Hidden or unknown | `NUMBER_PRESENTATION`: 2 hidden, 3 unknown, 4 payphone, 5 unavailable |
| SIM | `PHONE_ACCOUNT_COMPONENT_NAME` and `PHONE_ACCOUNT_ID`, null for emergency calls |
| Why | `MISSED_REASON` (bit flags), `BLOCK_REASON` |
| Marks | `NEW`, `IS_READ` |

- `NEW` is 1 on every row, so "new missed" means type 3 and `NEW`=1.
- **Merge:** look up each distinct number ("Matching and formatting") and group by the contact's lookup key. With no contact, group by same number. Give each row without an allowed number its own entry. Don't group by `CACHED_NAME`, which is fixed at call time.
- **Returned:** no column says so. It is returned if the entry has a type 2 row dated after its latest type 3 row. A call canceled before it reaches the network isn't logged.
- Each SIM keeps 500 rows.

Source: TC `CallLogManager.java:150-183, 211-288`; `util/CallLogUtils.java:274-347, 538-567`; FB `CallLog.java:538-670`, `config.xml:7828`.

Unproved: whether hanging up while it rings is always logged. Emulator: hang up at each stage and read the rows.

### Matching and formatting

**Use `PhoneLookup.CONTENT_FILTER_URI`.** It tries the full international number and a suffix match, then a looser match. It then drops every result that `PhoneNumberUtils.areSamePhoneNumber` rejects. So +1 and plain ten-digit forms match, but seven digits alone do not match a stored ten-digit number.

- **Two numbers with no contact:** compare the text first, then call `areSamePhoneNumber(a, b, networkCountry)`. It returns false for anything it can't parse, even identical text.
- **Avoid** the history's own number filter for one person's page. It uses the looser comparison and could mix area codes.
- **Display:** `formatNumber(number, country)`. **Speech:** `createTtsSpan`.

Source: CP `ContactsProvider2.java:7857-7943`, `ContactsDatabaseHelper.java:4710-4843`, `PhoneLookupWithStarPrefix.java:162-187`, `CallLogProvider.java:532-545`; FB `PhoneNumberUtils.java:1659, 2261, 2939-2966`.

Unproved: the country used with no SIM or while roaming. Emulator: save one contact in three forms and look up each.

### Missed-call notice

**Telecom posts it itself**, on channel `TelecomMissedCalls`. **When the list opens, read the new rows into memory, then call `TelecomManager.cancelMissedCallsNotification()`.** That one call sets `NEW`=0 and `IS_READ`=1 on missed rows and removes the notice. Holding the role is enough. The copy in memory keeps the ochre until Phone is left.

- Swiping the notice away clears the marks too. Tapping it removes only the notice, so the home dot goes while the rows stay new.
- After a restart, Telecom posts again for rows still new and unread.
- If we declare the receiver, Telecom stops both posting and marking.
- **The tap may miss our app.** It opens a general "view calls" request. LineageOS's Phone app answers that, and the role makes us preferred only for the keypad requests. If we don't declare it, theirs opens. If we do, a chooser may appear.

Source: TC `ui/MissedCallNotifierImpl.java:170-256, 395-480, 570-592, 651-760`, `TelecomServiceImpl.java:1840-1852`; DI `AndroidManifest.xml:373-380`; PM `roles.xml:290-313`.

Emulator: miss a fake call, tap the notice with our filter declared, then restart.

### Voicemail

**The signal arrives from the carrier's calling service, usually with a count, or by text, usually without one.** `com.android.phone` posts the notice on channel `voiceMail` and removes it when the network says none are waiting.

- **What we can read:** waiting or not, through `TelephonyCallback.MessageWaitingIndicatorListener` with `READ_PHONE_STATE`, which the role grants. The count comes only from a hidden call (-1 means "some"), or from the voicemail receiver, and declaring that stops LineageOS's own notice.
- **Calling the mailbox:** `placeCall` with a `voicemail:` address and the SIM. The number comes from the SIM, then the saved setting, then the carrier file, then our own number if the carrier says so. `getVoiceMailNumber` returns it. If it is empty, show a sentence and no button.

Source: TP `NotificationMgr.java:229-440, 505-587`, `PhoneInterfaceManager.java:4172-4190`; OT `GsmCdmaPhone.java:1728-1786`, `NotificationChannelController.java:44`; FB `TelephonyCallback.java:924-942`, `TelephonyManager.java:6077-6096`.

Unproved: all carrier behavior. Only a phone with its real SIM settles it: leave a message, check the signal, listen, and check that it clears.

### Placing a call

**Use `TelecomManager.placeCall(tel:, extras)`**, naming the SIM when there are two.

- **Emergency number:** from the role holder it is called at once, even with the call permission refused. From other apps, LineageOS opens its own Phone app with the number filled in.
- **Short codes** go through `placeCall` like any number.
- **Carrier codes** also go through `placeCall`. From us, even call-forwarding codes run without a warning. From other apps they open LineageOS's Phone app.
- **Keypad-only codes** are ours to handle, because LineageOS does it inside its Phone app:
  - `**04…#` and `**05…#` (SIM PIN): `handleMmi`.
  - `*#*#…#*#*`: `sendDialerSpecialCode`; holding the role is enough.
  - `*#07#`: opens a LineageOS Settings page.
  - `*#06#` (phone's identifier): needs more than the role ("Permissions for lists and placing").
- **A `tel:` link** sent as "dial" opens our app. Fill the keypad and never call. An app holding the call permission can call directly without us.

Source: TC `TelecomServiceImpl.java:1867-1905, 2324-2468`, `NewOutgoingCallIntentBroadcaster.java:194-246`, `UserCallIntentProcessor.java:121-128`; DI `SpecialCharSequenceMgr.java:102-158, 276-349, 400-414`; TP `PhoneInterfaceManager.java:4215-4234`.

Unproved: how carrier-code replies look over our page. Emulator: emergency test mode. Phone: one harmless balance code.

### Blocked numbers

**The store is `BlockedNumberContract`.** The role holder may read, add, and remove numbers. So may LineageOS's Phone app, an app allowed `WRITE_SMS`, and carrier apps. Only the phone's main user can block. Blocking all unknown callers needs a signature permission.

Blocking leaves old history alone. Later calls are rejected and logged as type 6 with a reason, with no notice. Matching is by exact text or full international number, so add the number with its country code. Blocking pauses for a while after an emergency call.

Source: BN `BlockedNumberProvider.java:163-192, 430-467, 640-735`; TC `BlockCheckerFilter.java:207-210`, `CallsManager.java:1280-1299`.

Emulator: block a number, fake a call from it, and read the row.

### Permissions for lists and placing

| Permission | Protection level | How we get it |
|---|---|---|
| `READ_CALL_LOG`, `WRITE_CALL_LOG` | dangerous, hard-restricted | role |
| `READ_CONTACTS`, `READ_PHONE_STATE`, `CALL_PHONE`, `POST_NOTIFICATIONS` | dangerous | role |
| `READ_VOICEMAIL` (only to play messages) | signature, privileged, role | role |
| `MODIFY_PHONE_STATE` | signature, privileged, role | not needed; the calls above accept the role holder |
| `READ_BLOCKED_NUMBERS`, `WRITE_BLOCKED_NUMBERS` | signature | not needed; same |
| `READ_PHONE_NUMBERS` | dangerous | not in the role; not needed |
| `READ_PRIVILEGED_PHONE_STATE` | signature, privileged, role | add-on, only for `*#06#` |

The manifest must still declare each one the role grants. **The role also requires two keypad activities and the in-call service**, so an app that only lists calls can't hold the role. The home-screen dot still needs notification access, which the role doesn't give.

Source: PM `roles.xml:20-37, 230-314`; FB core `AndroidManifest.xml:914, 1568-1684, 2052, 2221, 3433-3446, 8671-8691`; `TelephonyPermissions.java:296-304`.

Emulator: take the role on a fresh install and list what was granted.

### The role over the cable

- **Give:** `cmd role add-role-holder android.app.role.DIALER <package>`
- **Take back:** `cmd role remove-role-holder` with the same arguments. LineageOS's Phone app becomes the holder again.
- **Check:** `cmd role get-role-holders android.app.role.DIALER`

| Event | Role |
|---|---|
| App update | kept, if the new version still has the required parts |
| Required part missing or turned off, app off or uninstalled | goes back to LineageOS's Phone app |
| Restart | kept |
| Clearing data | kept; permissions given by cable are lost, those given by the role stay |
| Restored backup | not in LineageOS's system backup; set it after the restore |

Give the role first, then grant over the cable only what is missing. That backup does carry preferred apps, which might bring back an old keypad choice.

Source: PM `RoleShellCommand.java:71-205`, `RoleControllerServiceImpl.java:149-330`, `RoleService.java:231-303, 360-380`; FB `AppIdPermissionPolicy.kt:287-335`, `PackageManagerService.java:3646-3661`, `SystemBackupAgent.java:56-74`.

Unproved: all rows by running. Emulator: do each event, then run the check command.

## What isn't worth reusing

The other open Phone apps we found are GPL, so nobody opens their code while writing ours. Telecom's `testapps/`, in TC,
is Apache 2.0. It is a small model to follow, and the base for a fake phone line in debug builds.

## The evidence for the pages

Each page below was opened on 2027-01-01.

| What it says | Source | What it supports |
| --- | --- | --- |
| Google's Phone app offers "Horizontal swipe or Single tap", to prevent answering by accident "while taking the phone out of one's pocket" | [9to5Google, August 2025](https://9to5google.com/2025/08/21/google-phone-material-3-expressive-redesign/) | A sideways slide on a locked phone |
| Locked: swipe right to answer, left to decline. Unlocked: press "Answer" or "Dismiss" | [Google's help page](https://support.google.com/phoneapp/answer/2811745?hl=en) | A slide when locked, a tap when unlocked, and the two sides |
| Google is leaving the old vertical swipe "because it's prone to register accidental inputs when people pull their phone out of their pocket" | [Android Police, 2025](https://www.androidpolice.com/google-phone-app-material-3-expressive-update-rolling-out/) | A slide to the side and not up |
| "If your iPhone is locked, drag the slider" | [Apple's guide](https://support.apple.com/guide/iphone/answer-or-decline-incoming-calls-iph3c9947bf/ios) | A slide when locked, a tap when unlocked |
| Gestures: "their implicit nature makes them difficult for most users to uncover" | [GhostUI, 2026](https://arxiv.org/abs/2601.19258) | A drawn line and diamond, and words that also work by tapping |
| 24 people walking, one thumb: 0.68 seconds to reach the middle, 0.86 the bottom, and 0.97 the top | [A 2025 study](https://arxiv.org/html/2512.16472) | The most used lines in the middle third |
| Google's own 46 studies, more than 18,000 people: a larger send button was found about four times faster, and removing labels hurt | [Google Design](https://design.google/library/expressive-material-design-google-research) | Large words in place of icons |
| Google's page during a call keeps keypad, mute, and speaker above "End", with hold, record, and add call under "More" | [9to5Google, 2022](https://9to5google.com/2022/09/28/google-phone-in-call-redesign/), and the same three [in 2023](https://9to5google.com/2023/03/01/google-phone-calling-screen/) | Speaker, Mute, and Keypad first, then Hold and Add a call |

Where the evidence stops:

- We found no study that compares ways to answer a call.
- We found no count of what people use during a call. The order copies Google's, and its reasons aren't published.
- Nobody has tested the diamond or the two taps, and no study covers them.
- Google's design research is about its own product and has no outside review that we found.
- Google's reason for dropping the upward swipe reaches us through news pages, with no numbers.

## Measures from the drawings

Positions are the vertical middle of a line on our 411 by 866 dp page, unless a row says "top". The drawings are in
`docs/mockups/`: `phone-locked.png` and `phone-locked-large.png`, `phone-calls.png` and `phone-calls-large.png`, and
`phone-second-and-sound.png`.

| Page | Measure |
| --- | --- |
| Ringing, locked | The line is at 812, from 32 to 379 across. It is 2.2 thick in the middle and 0.8 at the ends, with gaps of 10 each side of the diamond that move with it |
| | The diamond is 23 across at 205.5, its sides curved in by 0.4 and its points eased by 1.2. It travels 162 each way, and its touch area is 72 |
| | "Decline" and "Answer" are at 750. The word it moves away from fades to 30 percent |
| | "Tap again to answer" has its top at 688, or 686 with Larger text. "Decline and text" has its top at 618, or 606 |
| Ringing, unlocked | "Decline" and "Answer" are corner words at 812 |
| Every ringing page | The name is 60, or 48 when long. "Decline and text" is sans 23, or 27.5 with Larger text, at weight 400 |
| During a call | The name is 48, on two lines when long. The gray line's top is at 114, and a second line of name moves it down by 50 |
| | The first choice is at 334, with 46 between the two groups. They keep their places with a long name and with two calls |
| | With headphones, the Sound line's note moves its group up by 24, or 29 with Larger text, so that the later lines stay |

## What the library must give

The Phone app needs these from `apps/design`, in the library's groups `keys` and `calls`:

- `CallingPage` with a locked form and a black form, the slide, the second tap, and the first second counted again when
  the black lifts. With a screen reader on, the locked form shows the unlocked one. "Decline and text" is left out when
  nothing is passed for it.
- `InCallPage` with its first choice at 334, and an ochre gray line for a person left on hold.
- `TonesPage` and `KeyGrid` with a touch and a lift, so that a tone lasts as long as the finger.
- `HomePages` needs no change: `FirstLook.small` already carries "In a call with Anna".

The Phone app itself holds which form to show, the sensor, the calls, the sound places, showing over the lock screen, and
waking the screen.

## Proposed records

`skeleton` writes each of these in `docs/decisions/` as `Accepted`, before any code.

### 0013. Phone is our own app, with LineageOS's behind it

- **Context:** Geoff wants calm pages for calls. Nobody may be left unable to answer, place, or end one.
- **Decision:** `apps/dialer` holds the phone role through the public calling interface. LineageOS's Phone app stays
  enabled and takes over when ours dies. The plainest option was to keep LineageOS's app alone, which can't look like the
  rest. Geoff chose this over a voicemail list and over a changed copy.
- **Consequences:** Holding it costs a second Phone app on each phone that nothing may disable, and LineageOS's pages
  sometimes showing. Undoing it takes `back`, which returns the role in one command.

### 0014. A watchdog ends our own calls process

- **Context:** Telecom replaces a Phone app that dies and never one that hangs.
- **Decision:** A thread in the calls process kills that process when its main thread stalls for 3 seconds, or when a
  call has shown no page after 4, unless Quiet silenced it. The plainest option was to trust a small service not to
  hang, which leaves a phone ringing with no way to answer.
- **Consequences:** Holding it costs a false kill now and then, which shows LineageOS's page in the middle of a call.
  Undoing it takes deleting one class.

### 0015. Calls have their own activity and process

- **Context:** A call's pages show over the lock screen, and the lists must not. A slow list must not delay a call.
- **Decision:** `CallActivity` and the in-call service run in the process `:call`, apart from `PhoneActivity`. It is the
  second exception to one activity for each app, after Quiet. The plainest option was one activity in one process, which
  would put the lists over the lock screen and let their faults reach a call.
- **Consequences:** Holding it costs a second process, and the two halves share nothing in memory. Undoing it takes a
  manifest line for the process, and a rewrite of how pages open for the activity.

### 0016. A locked ringing page takes a slide or two taps

- **Context:** A tap can happen in a pocket. Gestures with no visible cue are hard to find.
- **Decision:** On a locked phone, a diamond slides along a line to "Answer" or "Decline", or a word is tapped twice.
  Unlocked, one tap acts. The plainest option was one tap everywhere, which LineageOS and Google both avoid on a locked
  phone.
- **Consequences:** Holding it costs a control used nowhere else, and no study has tested it. Undoing it takes passing
  `locked = false` in one place.

### 0017. The setup file decides who holds the phone role

- **Context:** Each phone moves to our Phone app when its owner is ready, and must be able to go back.
- **Decision:** `our_phone = true` in a phone's table turns it on. `install` gives the role, `check` compares it, and
  `back` returns it. With no line, the phone keeps LineageOS's. The plainest option was a command typed once, which
  leaves no record of which phones have moved.
- **Consequences:** Holding it costs one key and three code paths with tests. Undoing it takes removing the line and
  running `back`.

## Questions this page used to ask

Geoff or Claude has answered all four. LineageOS's page may show for an emergency call, after a crash of ours, and
before the first unlock (Claude). A locked phone shows the diamond and its line. Calling the mailbox is enough (Geoff).
Typing during a call is refused (Geoff ruled the feature out, and Claude chose the refusal).
