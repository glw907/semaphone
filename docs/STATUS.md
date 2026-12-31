# Semaphone status

Saved 2026-12-31. The first spec, `docs/specs/2026-12-30-first-milestones.md`, is done: all 11 tasks are merged. Slauncher
and the laptop tool are built and tested on the laptop. Neither has run on a phone. `BACKLOG.md` lists all eight milestones.

## Next

Part one of the settings app is approved (Geoff, 2026-12-31) and no task of it has started. It comes before `full
backup`. Launch prompt, for a new session in the main checkout:

```text
Start the chain for docs/specs/2026-12-31-settings-app.md by building-from-specs "Chains": run the launch checks and the usage read, under 85 percent of the weekly usage, then arm `/loop 15m Run one chain tick for docs/specs/2026-12-31-settings-app.md, by building-from-specs "Chains".`
```

The first spec's sittings, in order, with the phone on the cable. `semaphone-build` says how to run one.

1. Sitting 1's rest needs the phone's owner: signing in to the bank and travel apps not yet tried, and to music, and
   sending from Mail. Earlier results are in the private store, under `private-notes`.
2. Sitting 2 is done (2026-12-31): the release key is in Proton Pass and the private store. 
3. Sitting 3 ran the probes (2026-12-31). The restore probe, the thread query, the dry run, `back`, and sunrise and
   sunset passed. Two expectations didn't hold. `check` fails until Slauncher is installed, and a crashed home app
   installed over the cable leaves the home button asking which home app to use, not opening mLauncher.
   mLauncher has since come off the first phone, so LineageOS's launcher is its home until sitting 4.
4. Sitting 4 is nearly done (2026-12-31). Slauncher is on the first phone, `check` passes, and Geoff approved the
   first screen. Left: `back` and `install` again, and with real calls, that no cleared dot flashes and that a voicemail
   sets one. Sitting 5 restores the old
   texts and calls, about an hour and a half in airplane mode.
5. Sitting 6 updates apps. First, Geoff chooses how the Google token is made: `apkeep` makes it only from a one-use code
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

- Approved pictures of Slauncher's two screens, `docs/mockups/slauncher-screens.png`.
- `trial/`: throwaway versions of the home screen, the settings app, and `phone.py`. None has run on a phone.
- An add-on package that has passed its checks on the laptop only. `trial/addon/` isn't in Git, and a copy is in the
  private store under `trial-addon-2026-12-30`.
- The provisioning skill.
- Slauncher in `apps/` and the laptop tool in `tool/`.

## Open, for later milestones

- How each phone gets its part of the setup file from Cloudflare, and an access key limited to that bucket (milestone 7).
- `flashing.md` covers only the Pixel 8a.

The first phone's status and the earlier design notes are in the private store, under `private-notes`.
