# Semaphone status

Saved 2026-12-31. The first spec, `docs/specs/2026-12-30-first-milestones.md`, is done: all 11 tasks are merged. Slauncher
and the laptop tool are built and tested on the laptop. Neither has run on a phone. `BACKLOG.md` lists all eight milestones.

## Next

The spec's sittings, in order, with the phone on the cable. `semaphone-build` says how to run one.

1. Sitting 1's rest needs the phone's owner: signing in to the bank and travel apps not yet tried, and to music, and
   sending from Mail. Earlier results are in the private store, under `private-notes`.
2. Sitting 2 makes the release key. Nothing blocks it.
3. Sitting 3 runs the probes, sitting 4 installs Slauncher, and sitting 5 restores the old texts and calls.
4. Sitting 6 updates apps. First, Geoff chooses how the Google token is made: `apkeep` makes it only from a one-use code
   on its command line, then prints it (PR #11, "For Geoff").

## The phones

- **First phone (Pixel 8a, LineageOS 24.0):** used every day, and the test phone for each milestone. Setup is unfinished.
  Its old texts and calls aren't restored. Calls and new texts work. Do Not Disturb is off since 2026-12-30, because the
  setup script had left it silencing most calls.
- **Its December 29 backup:** the only copy of the old texts, on the laptop. Geoff wants no second copy (2026-12-30).
- **Pixel 8:** expected January 2 to 6, 2027. When it arrives, connect it to Wi-Fi with no SIM and no accounts, then run
  `python3 trial/phone.py ready SERIAL` at once, while it can still be returned. After that it waits for milestone 3.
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
- Part one of the settings app is proposed in `docs/specs/2026-12-31-settings-app.md` and waits for Geoff's approval. It
  proposes Quiet's morning hour and how someone adds a favorite (milestone 4, `BACKLOG.md` #1).
- `flashing.md` covers only the Pixel 8a.

The first phone's status and the earlier design notes are in the private store, under `private-notes`.

- The chain of `docs/specs/2026-12-30-first-milestones.md` is done: all 11 tasks merged by 2026-12-31.
