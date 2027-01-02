---
name: building-a-screen
description: Gives the order of work for a screen in one of Semaphone's apps, from picking its parts to its saved pictures. Use before adding or changing any page, line, or word that a person sees in apps/, before planning a new app's pages, and when a screen needs a look that no shared part has.
---

# Building a screen

Follow these steps in order. The files they name hold the rules, and this page repeats none of them.

1. Read `docs/design-rules.md`, then its "Page check". Open the drawing of the closest page under "Pages already drawn".
2. Read `docs/code-rules.md` and each model file it names for what you are about to write.
3. Read the open items tagged `#parts` in `BACKLOG.md`.
4. Pick each part from `docs/parts.md`. Open its pictures in `apps/catalog/src/test/snapshots/`, whose names start with
   the part's group, and read its doc comment in `apps/design`.
5. Copy the shape of the nearest page in `apps/example`: its key, its ViewModel, its screen file, and its tests.
6. Write the screen, its previews, and its picture tests. Draw every state that the page check asks about.
7. Check the imports from the repo's root. This must print nothing:

   ```bash
   python3 scripts/check_parts.py apps --no-exemptions
   ```

8. Record the pictures from `apps/` with `./gradlew recordRoborazziDebug`. Open each new or changed one beside the
   catalog's picture of the same part, and answer the page check for it.
9. Run `bash scripts/gate.sh` from the root. It must exit 0.
10. Follow "Improving the parts" in `docs/code-rules.md` for everything that was missing, wrong, or awkward. A change to a
    part also changes its row in `docs/parts.md`.
