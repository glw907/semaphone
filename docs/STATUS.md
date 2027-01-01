# Semaphone status

Saved 2027-01-01. Two specs are built: `docs/specs/2026-12-30-first-milestones.md` and
`docs/specs/2026-12-31-settings-app.md`, part one of the settings app, whose 13 tasks are merged. Slauncher is on the
first phone. Nothing from part one has run on a phone. `BACKLOG.md` lists all nine milestones.

## Next

The component library comes next, and needs no phone. Geoff wants a last round of design refinement first. Start it with
`claude-as brainstorm` and this prompt:

```text
Read docs/STATUS.md, docs/design-rules.md, and docs/specs/2027-01-01-component-library-research.md. Run the last round of design refinement with me (standards:design-refinement), then describe the component library to me again and settle it. One Fable reader call is left, for just before you brief the spec writer. Its limits are in the research page, "The reader call that is left". Make no other reader call. Then have the spec written for my approval.
```

The code in `apps/` still has the older look. Our Phone app follows the library (#29).

Part one's sittings are 7 to 9, in that spec's "Task sessions and sittings", and they come after the first spec's.
Sitting 7 tries the add-on and the test app, 8 follows a LineageOS update, and 9 tries Quiet. Part two is a second spec,
written after sitting 7. At sitting 9, if `check` prints `note quiet-on` after "Off", choose an hour and then "Off".
The all-clear is no such note and `check` exiting 0 or 1.

The first spec's sittings, in order, with the phone on the cable. `semaphone-build` says how to run one.

1. Sitting 1's rest needs the phone's owner: signing in to the bank and travel apps not yet tried, and to music, and
   sending from Mail. Earlier results are in the private store, under `private-notes`.
2. Sittings 2 and 3 are done (2026-12-31). A crashed home app installed over the cable leaves the home button asking
   which home app to use.
3. Sitting 4 is nearly done (2026-12-31). Slauncher is on the first phone, `check` passes, and Geoff approved the
   first screen. Left: `back` and `install` again, and with real calls, that no cleared dot flashes and that a voicemail
   sets one. Sitting 5 restores the old texts and calls, about an hour and a half in airplane mode.
4. Sitting 6 updates apps. First, Geoff chooses how the Google token is made: `apkeep` makes it only from a one-use code
   on its command line, then prints it (PR #11, "For Geoff").

While in development, the first phone stays awake on USB, so it doesn't lock. Before it goes back to daily use, run
`adb -s "$SERIAL" shell settings put global stay_on_while_plugged_in 0`.

## The phones

- **First phone (Pixel 8a, LineageOS 24.0):** used every day, and the test phone for each milestone. Setup is unfinished.
  Its old texts and calls aren't restored. Calls and new texts work. Do Not Disturb is off since 2026-12-30, because the
  setup script had left it silencing most calls.
- **Its December 29 backup:** the only copy of the old texts, on the laptop. Geoff wants no second copy (2026-12-30).
- **Pixel 8:** expected January 2 to 6, 2027. When it arrives, connect it to Wi-Fi with no SIM and no accounts, then run
  `python3 trial/phone.py ready SERIAL` at once, while it can still be returned. After that it waits for `full backup`.
  The spec's guard refuses `fastboot` until a later spec allows it. `ready` may wrongly fail its unlock check, because it
  reads a property that LineageOS doesn't set. Check that the OEM unlocking switch turns on by looking at it.

## What exists

- `trial/`: throwaway versions of the home screen, the settings app, and `phone.py`. None has run on a phone.
- An add-on package that has passed its checks on the laptop only. `trial/addon/` isn't in Git, and a copy is in the
  private store under `trial-addon-2026-12-30`.
- Slauncher, Quiet, "Report a problem", and the test app in `apps/`, the laptop tool in `tool/`, and `addon/`.

## Open, for later milestones

- How each phone gets its part of the setup file from Cloudflare, and an access key limited to that bucket (milestone 8).
- `flashing.md` covers only the Pixel 8a.
- The first phone's status and the earlier design notes are in the private store, under `private-notes`.
