# Semaphone status

Saved 2026-12-30. Geoff approved the first spec, `docs/specs/2026-12-30-first-milestones.md`. It covers Claude's setup
for this repo and milestones 1 and 2. Nothing in it is built yet. `BACKLOG.md` lists all eight milestones.

## Next

1. Geoff reads `~/Backups/semaphone/scan-terms.txt`, the private list of names that must stay out of this repo, and adds
   what it lacks. Claude drafted it on 2026-12-30.
2. Start the chain. Open its tab with `claude-as chain --tab docs/specs/2026-12-30-first-milestones.md`, or enter this
   line in a session in the main checkout:

   ```text
   Start the chain for docs/specs/2026-12-30-first-milestones.md by building-from-specs "Chains": run the launch checks and the usage read, under 85 percent of the weekly usage, then arm `/loop 15m Run one chain tick for docs/specs/2026-12-30-first-milestones.md, by building-from-specs "Chains".`
   ```

   It stops once, at the `guard` task, for Geoff to say "Merge".
3. Sitting 1 in the spec needs no code, so it can happen at any time with the first phone on the cable. To start it:
   "Read docs/STATUS.md and run sitting 1 of the spec."

## The phones

- **First phone (Pixel 8a, LineageOS 24.0):** used every day, and the test phone for each milestone. Setup is unfinished.
  Its texts and calls aren't restored, and its bank and payment apps haven't been opened. Do Not Disturb is off since
  2026-12-30, because the setup script had left it silencing most calls. A real call hasn't been tested since.
- **Its December 29 backup:** the only full copy, on the laptop. Sitting 1 makes a second one on another disk.
- **Pixel 8:** expected January 2 to 6, 2027. When it arrives, connect it to Wi-Fi with no SIM and no accounts, then run
  `python3 trial/phone.py ready SERIAL` at once, while it can still be returned. After that it waits for milestone 3.
  The spec's guard refuses `fastboot` until a later spec allows it.

## What exists

- Approved pictures of Slauncher's two screens, `docs/mockups/slauncher-screens.png`.
- `trial/`: throwaway versions of the home screen, the settings app, and `phone.py`. None has run on a phone.
- An add-on package that has passed its checks on the laptop only. `trial/addon/` isn't in Git, and a copy is in the
  private store under `trial-addon-2026-12-30`.
- The provisioning skill. The spec's first task corrects what it says about mLauncher, pure black, and Do Not Disturb.

## Open, for later milestones

- How each phone gets its part of the setup file from Cloudflare, and an access key limited to that bucket (milestone 7).
- Quiet's morning hour, and how someone adds a favorite (milestone 4, `BACKLOG.md` #1).
- `flashing.md` covers only the Pixel 8a.

The first phone's status and the earlier design notes are in the private store, under `private-notes`.
