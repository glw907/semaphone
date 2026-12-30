# Semaphone

- This repo is public. No name of a phone's owner, serial, account, server address, or person's app list goes in any
  commit, because the history stays public. That data goes in the private store, `~/Backups/semaphone/`, with a copy
  in a private Cloudflare bucket.
- Read `docs/STATUS.md` first, then `docs/phone-software-notes.md`, which holds Geoff's rulings on the software.
- `trial/` is throwaway. Nothing in it is model code.
- No product code until Geoff approves the spec.
- Ask Geoff before each wipe, naming the phone by serial and owner. Ask in chat, and never write the answer here.
- Provisioning follows the `provisioning-a-phone` skill. Fix the file first, then run the step from it.
- Phone apps are Kotlin with Compose. Laptop scripts are Python while the target is unclear, then Go.
- `trial/addon/` is ignored by Git and exists only on the laptop.
