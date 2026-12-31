# Semaphone status

Saved 2026-12-30. There is no spec yet. A hands-on trial on a Pixel 8 comes first, and the spec is written from what works.

## Done

- The look: warm dark colors, Shippori Mincho with Zen Kaku Gothic New, wisteria and ochre accents. The mockups in
  `mockups/` are approved for color and type only.
- Trial versions of the home screen and the settings app. Both build, and Google's `android` command has drawn their main
  screens at two text sizes. Neither has run on a phone or an emulator.
- The development tools in `phone-software-notes.md` "In place on the laptop".
- An add-on package that installs both apps and the typefaces on LineageOS. It passes its checks on the laptop only.
- `trial/phone.py`, which sets up and checks the phone. It has run only against a stand-in for `adb`.
- The provisioning skill's steps 2 to 6 have run once, on a Pixel 8a. Step 7 is partly done.

## Next

Geoff plans to restore the first phone's backup soon (2026-12-30). When he asks for it, start with the private store's
`private-notes/first-phone-status-2026-12-29.md`. The restore is untested, and that backup is the only full copy.

1. On the HP, pull the dotfiles and run `stow android`, which turns off Google's usage reporting. Then clone this repo,
   install the emulator as `phone-software-notes.md` says, and look at both apps' screens.
2. When the Pixel 8 arrives (expected January 2 to 6, 2027), connect it to Wi-Fi with no SIM and no accounts, then run `python3 trial/phone.py ready SERIAL`
   at once, while it can still be returned.
3. Ask Geoff before the wipe. Then install LineageOS by its own Pixel 8 page,
   <https://wiki.lineageos.org/devices/shiba/install/>, and the add-on. Prove the list in `phone-software-notes.md`.
4. Bring Geoff the questions at the end of that file's "Findings of the second design read", one at a time, and draw the
   missing mockups for his approval. Also bring him a first set of background pictures, by "Backgrounds" in that file.
5. Write the spec through `building-from-specs`. The brainstorm is finished except for step 4, and both of its Fable reads
   are used. The spec writer is Opus at high.

To pick up: "Read docs/STATUS.md and continue from Next."

## Open

- How each phone gets its part of the setup file from Cloudflare. The first copy of the private data is in a private bucket
  there, uploaded 2026-12-30 and checked against the originals. Nothing reads it yet.
- An access key limited to that bucket. The laptop tool needs one, and Geoff has to create it.
- The provisioning skill still describes mLauncher and pure black. Both change with the spec.
- `flashing.md` covers only the Pixel 8a.
- The add-on in `trial/addon/` isn't in Git. A copy is in the private store, under `trial-addon-2026-12-30`.

The first phone's status and the earlier design notes are in the private store, under `private-notes`.
