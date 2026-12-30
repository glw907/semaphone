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

1. On the HP, pull the dotfiles and run `stow android`, which turns off Google's usage reporting. Then clone this repo,
   install the emulator as `phone-software-notes.md` says, and look at both apps' screens.
2. When the Pixel 8 arrives, connect it to Wi-Fi with no SIM and no accounts, then run `python3 trial/phone.py ready SERIAL`
   at once, while it can still be returned.
3. Ask Geoff before the wipe. Then install LineageOS and the add-on, and prove the list in `phone-software-notes.md`.
4. Write the spec through `building-from-specs`.

## Open

- How each phone gets its part of the setup file from Cloudflare. The first copy of the private data is in a private bucket
  there, uploaded 2026-12-30 and checked against the originals. Nothing reads it yet.
- An access key limited to that bucket. The laptop tool needs one, and Geoff has to create it.
- The provisioning skill still describes mLauncher and pure black. Both change with the spec.
- `flashing.md` covers only the Pixel 8a.

The first phone's status and the earlier design notes are in the private store, under `private-notes`.
