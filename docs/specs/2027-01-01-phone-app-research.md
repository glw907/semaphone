# Our Phone app: what is settled before its spec

Phone is built after the component library (#29). This page keeps what was decided and read on 2026-12-31, so that its
spec doesn't start over. The pages are drawn in `docs/mockups/`, and `docs/design-rules.md` has their rules.

## Settled with Geoff

- Phone, Contacts, Messages, and Slauncher can each assume the others are there.
- They use LineageOS's stores for calls, texts, and people. Messages holds the default texting role.
- Phone works with any carrier.
- Every incoming call takes the whole page, and so does a second call. After a call, you return to what you were doing.
- A new text makes a sound or a buzz and puts the ochre dot beside Messages. Nothing covers the screen.

## Three ways to build it

1. Our own app on Android's public calling interface, by
   [Android's guide](https://developer.android.com/develop/connectivity/telecom/dialer-app), with LineageOS's Phone app
   kept behind it. Claude recommends this. Geoff hasn't chosen yet.
2. The same, with a list of voicemails to play. In the US this works only on T-Mobile, and it can be added later.
3. A changed copy of LineageOS's Phone app. It builds only with Android's whole build system, and its screens are
   written the old way.

## How the lists work

- Each person or group has one entry in Phone and one in Messages, whatever number was used. An unknown number has one
  entry. Hidden numbers get an entry for each call.
- A missed call you have returned shows "You called", with no ochre. A new voicemail is on top if the carrier says so.
- "Call" opens a page titled Call, with "Find a name", Keypad, and Voicemail, then everyone. "Write" opens the same
  names.
- A person's page has Call, Message, Send a photo, and All calls, with "Edit" in the corner. All calls shows what
  happened, then the number and the time.

## What the source says

One reader went through LineageOS 24.0's source. Nothing was run. "IC" is Telecom's `InCallController.java`.

1. **The fallback covers a crash and not a hang.** LineageOS's Phone app takes over when ours dies, returns nothing, or
   can't be reached (IC:264-305, 526-537). Nothing times out if ours only hangs (IC:411-417), so the phone rings with no
   answer button. Our service must be very small. The setup file needs a switch for the role on each phone, which
   `install`, `check`, and `back` handle (`cmd role add-role-holder`). Slauncher opens LineageOS's app when ours fails.
2. **LineageOS's Phone app must stay enabled.** Emergency calls and the fallback use it and show its screens
   (`DefaultDialerCache.java:110-114`), and #13 would turn system apps off. `check` should fail without it. Our keypad
   may still dial an emergency number (`NewOutgoingCallIntentBroadcaster.java:200-210`).
3. **Quiet needs a rule.** Telecom marks a silenced call with `EXTRA_IS_SUPPRESSED_BY_DO_NOT_DISTURB`
   (`Ringer.java:774-776`). Such a call must show no page and not wake the screen. Whether an app may read the mark is
   unverified. Telecom does the ringing unless we set `IN_CALL_SERVICE_RINGING` (IC:3262-3306).
4. **These cases can strand a call, so the spec names each one:** choosing a line with two SIMs, the keypad during a
   call with its pauses, why a call failed, a hidden number, a second call (answer, hold, and swap, with no merge),
   refusing real-time text, answering video as sound, and the page over the lock screen. Turning the screen off at the
   ear is our job. Word buttons on a locked phone can be pressed in a pocket.
5. **Voicemail dots.** Missed-call and voicemail notices keep coming if we declare no receiver, so `MissedMarks.kt`
   needs no change. Whether every carrier sends the plain "message waiting" signal is unverified.
6. **Settle every permission at the start.** Each later addition to the add-on is another trip through recovery.
7. **Nothing else can be reused.** The other open Phone apps we found are GPL. Telecom's `testapps/` is Apache 2.0, a
   small model to follow, and the base for a fake phone line in debug builds.

Telecom opens our page from the background (`BIND_ALLOW_BACKGROUND_ACTIVITY_STARTS`, IC:412-414). The dialer role's
conditions are in `roles.xml:231-306`.

## Testing

- **Laptop:** decisions in plain Kotlin with stand-ins, drawn screens, and a test of the manifest against
  `roles.xml:244-262`.
- **Desktop emulator:** fake calls, two calls, the role, a forced stop during a call, and the emergency handover with
  `cmd phone emergency-number-test-mode`. Never use a real network for that. The forced stop and the handover are tested
  before any real call.
- **Phone:** ringing locked and unlocked, a call before the first unlock, the screen at the ear, speaker and Bluetooth,
  Quiet, and `back`. Let the phone lock first, because in development it stays awake on USB.

## Questions for Geoff, one at a time

1. Is LineageOS's screen acceptable for an emergency call, after a crash, and before the first unlock?
2. What should the ringing page say on a locked phone, and what gesture answers it?
3. Is calling the mailbox enough for now?
4. Does any owner need real-time text?

Claude decides an app name that doesn't collide with the `phone` module and the shape of the list of recent calls.
