# Semaphone status

Saved 2027-01-02. Two specs are built: `docs/specs/2026-12-30-first-milestones.md` and
`docs/specs/2026-12-31-settings-app.md`, part one of the settings app, whose 13 tasks are merged. Slauncher is on the
first phone. Nothing from part one has run on a phone. `BACKLOG.md` lists all eleven milestones.

## Next

The component library comes next: `docs/specs/2027-01-01-component-library.md`, approved 2027-01-01. A chain builds its
25 tasks, and sittings 10 and 11 follow the last one. The chain is running.

Until the theme is built, the first phone keeps its colors as they are (Geoff, 2027-01-01), against `settings.tsv`.

The code in `apps/` still has the older look. Our Phone app follows the library. Its spec,
`docs/specs/2027-01-01-phone-app.md`, was approved 2027-01-01, and a second chain is building it.
Sittings 12 to 14 follow its last task. Sitting 12 runs first, because it proves that LineageOS's Phone app takes a call
over when ours dies, and the app goes on no phone until it passes.

The unlock page follows the library too. Its spec, `docs/specs/2027-01-02-unlock-page.md`, was approved 2027-01-02. Its
two tasks can't start until the library's `close` has merged, and sitting 15 follows them and sitting 10. LineageOS
updates go in only with Geoff there, on the cable. Start it with `claude-as chain` and this prompt:

```text
Start the chain for docs/specs/2027-01-02-unlock-page.md by building-from-specs "Chains": run the launch checks and the usage read, under 85 percent of the weekly usage, then arm `/loop 15m Run one chain tick for docs/specs/2027-01-02-unlock-page.md, by building-from-specs "Chains".`
```

Part one's sittings are 7 to 9, in that spec's "Task sessions and sittings", and they come after the first spec's.
Sitting 7 tries the add-on and the test app, 8 follows a LineageOS update, and 9 tries Quiet. Part two is a second spec,
written after sitting 7. At sitting 9, if `check` prints `note quiet-on` after "Off", choose an hour and then "Off".
The all-clear is no such note and `check` exiting 0 or 1.

The first spec's sittings, in order, with the phone on the cable. `semaphone-build` says how to run one.

1. Sitting 1's rest needs the phone's owner: signing in to the bank and travel apps not yet tried, and to music, and
   sending from Mail. Earlier results are in the private store, under `private-notes`.
2. Sittings 2 and 3 are done (2026-12-31).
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

- `trial/`: throwaway versions, none run on a phone. `trial/addon/` isn't in Git. The private store has a copy.
- Slauncher, Quiet, "Report a problem", and the test app in `apps/`, the laptop tool in `tool/`, and `addon/`.

## Open, for later milestones

- How each phone gets its part of the setup file from Cloudflare, and an access key limited to that bucket (milestone 10).
- `flashing.md` covers only the Pixel 8a.
- The first phone's status and the earlier design notes are in the private store, under `private-notes`.
