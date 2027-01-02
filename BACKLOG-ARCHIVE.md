# Backlog archive

> Closed items from `BACKLOG.md`, newest first. A closed item moves here from the backlog.

- [x] **#19** Lint and build the test app in the gate `#improvement` `#tool` *(2026-12-31 → 2027-01-01)*
  `scripts/gate.d/70-apps.sh` runs the test app's unit tests but lints and assembles only Slauncher, so a Lint or build
  fault in the test app can merge. Found by PR #13.
  Done: in the task `gate` of `docs/specs/2027-01-01-component-library.md`.
- [x] **#11** Make the gate fail on a Kotlin comment over 100 columns `#improvement` `#slauncher` *(2026-12-31 → 2027-01-01)*
  `ktlint` passes such a comment, though `docs/code-rules.md` sets the limit, so a long one can merge unseen. No comment
  is over it now. Found by PR #8.
  Done: in the task `gate` of `docs/specs/2027-01-01-component-library.md`.
- [x] **#8** Drop the README line that says the design isn't written `#improvement` `#docs` *(2026-12-31 → 2026-12-31)*
  The first spec is built, so the line misleads a reader. Found by PR #1.
  Done: in the task `picture-tests` of `docs/specs/2026-12-31-settings-app.md`.
- [x] **#3** Add ktlint with compose-rules to the gate `#improvement` `#slauncher` *(2026-12-30 → 2026-12-31)*
  The task `first-screen` of `docs/specs/2026-12-30-first-milestones.md` builds it, by that spec's call 27.
  Done: PR #8, in `scripts/gate.d/70-apps.sh`.
