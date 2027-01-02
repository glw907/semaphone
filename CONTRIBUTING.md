# Work on Semaphone

Semaphone's apps are written in Kotlin with Compose. Every screen is built from one set of shared parts, such as a list
page or a line with a switch, and those parts are in `apps/design`. This page takes you from a fresh clone to a change
that is ready for review.

This repo is public, and so is its history. Never commit the name of a phone's owner, a serial number, an account, a
server address, or a list of somebody's apps. Make up the people in tests and pictures, and use 555 phone numbers.

## Set up

1. Install Java 17, Java 21, and the Android SDK with platform 37, then set `ANDROID_HOME`. [Test the
   apps](README.md#test-the-apps) says how Gradle finds Java 21.
2. From the repo's root, download the definitions of Android's calls for system apps. The public SDK leaves them out,
   and `apps/probe` doesn't compile without them:

   ```bash
   bash trial/system-stubs.sh
   ```

3. Draw every screen on your computer and compare it with its saved picture, to see that your setup draws as ours does:

   ```bash
   cd apps
   ./gradlew verifyRoborazziDebug
   ```

## See the parts

1. Open the pictures in `apps/catalog/src/test/snapshots/`. They show each part in its states, once in the light colors
   and once in the dark ones at the larger text size.
2. Read `apps/example`. It is a small contacts app with a list, a person's page, and two questions, built as we want
   every app built.
3. Find a part by name in [docs/parts.md](docs/parts.md).

## Make a change

1. Before you draw a screen or write its words, read [docs/design-rules.md](docs/design-rules.md). Before you write
   code, read [docs/code-rules.md](docs/code-rules.md) and the file that it names as the model for that kind of code.
2. Build the screen from the parts. When a part is missing or awkward to use, mend the part in `apps/design`, so that
   every app gets the mend.
3. If a screen changed on purpose, run `./gradlew recordRoborazziDebug` from `apps` to save its new pictures, and look
   at each one.
4. End one commit message with a line that starts `Parts:` and says what was missing, wrong, or awkward in the parts.
   Write `Parts: nothing found` if that is true. Any other trailer, such as `Co-Authored-By:`, goes on the next line,
   with no blank line between.
5. Run the checks for the apps from the repo's root. Each one exits 0 when it passes:

   ```bash
   bash scripts/gate.d/70-apps.sh
   bash scripts/gate.d/72-parts.sh
   bash scripts/gate.d/74-parts-note.sh
   bash scripts/gate.d/75-pictures.sh
   ```

   If you changed the parts' colors, also run `bash scripts/one-color.sh`. It changes the main text color in a temporary
   copy and checks that the pictures of every app change with it. It takes a few minutes.
6. Open a pull request and say which checks you ran. We run the rest before a merge with `bash scripts/gate.sh`, which
   needs private files that are only on our laptop.

To report a problem without changing code, see [Report a problem](README.md#report-a-problem).
