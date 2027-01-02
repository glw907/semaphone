# Semaphone

- This repo is public. No name of a phone's owner, serial, account, server address, or person's app list goes in any
  commit, because the history stays public. That data goes in the private store, `~/Backups/semaphone/`, with a copy
  in a private Cloudflare bucket. An app's name may be public if nothing says whose phone it's on, and `docs/apps.md`
  lists the apps seen working.
- Semaphone is built for the current LineageOS only, which is 24.0. Stock Android doesn't matter here. Before you say what
  a phone does, can do, or looks like, or plan a change to it, read LineageOS's source or the phone itself. The source is
  on this computer, in `~/.cache/lineage-source`, one folder for each repo. The `reading-lineageos` skill updates it and
  says where things are, and an agent without skills searches the folder. In chat, say LineageOS, never Android, for the
  phone's software. It has its own apps, themes, and settings, and plain `settings get` misses those settings: use
  `settings --lineage get`.
- Read `docs/STATUS.md` first, then `docs/phone-software-notes.md`, which holds Geoff's rulings on the software.
- `trial/` is throwaway. Nothing in it is model code.
- Before any screen or wording, read `docs/design-rules.md`. Before any code, read `docs/code-rules.md` and the model
  file it names. Every part of Semaphone follows both.
- Everything built from the shared parts in `apps/design` also improves them. Look for what is missing, wrong, or awkward
  in the parts, and mend it there, never around it in the app. `docs/code-rules.md`, "Improving the parts", says how.
- Product code is built from an approved spec in `docs/specs/`. `BACKLOG.md` holds the milestones and what done means.
- `docs/decisions/` holds the accepted decisions. The `semaphone-build` skill holds the gate, sittings, signing, and commits.
- Ask Geoff before each wipe, naming the phone by serial and owner. Ask in chat, and never write the answer here.
  A task session never reaches a phone. Phone steps happen in a sitting, by `semaphone-build`.
- Provisioning follows the `provisioning-a-phone` skill. Fix the file first, then run the step from it.
- Phone apps are Kotlin with Compose. Laptop scripts are Python while the target is unclear, then Go.
- `trial/addon/` is ignored by Git and exists only on the laptop.
- Google's Android skills are in `.claude/skills/`, unchanged. Where one disagrees with this project, this project wins:
  - Never send a person to Android's stock Settings page, even after a refused permission. Permissions are
    granted at install only when the add-on installs an app fresh. Over the cable, the laptop tool grants each one.
  - Screens use our `Page`, colors, and type, not Material's `Scaffold` or theme.
  - Add no library because a skill suggests it (Hilt, Coil). Skip its formal report unless Geoff asks for one.
