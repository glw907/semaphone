# Work on Semaphone

Semaphone's apps are written in Kotlin with Compose, and every screen is built from one set of shared parts. This page
takes you from a fresh clone to a change that is ready for review.

This repo is public, and so is its history. Never commit the name of a phone's owner, a serial number, an account, a
server address, or a list of somebody's apps. Make up the people in tests and pictures, and use 555 phone numbers.

## Set up

1. Install Java 17, Java 21, and the Android SDK, as [Test the apps](README.md#test-the-apps) says. The laptop tool needs
   [uv](https://docs.astral.sh/uv/) too.
2. Compare the saved pictures, to see that your setup draws as ours does:

   ```bash
   cd apps
   ./gradlew verifyRoborazziDebug
   ```

## See the parts

1. Open the pictures in `apps/catalog/src/test/snapshots/`. They show each part in its states, in the light colors and
   in the dark ones with Larger text. The Catalog app shows the same pages on an emulator or a phone.
2. Read `apps/example`. It is a small contacts app with a list, a person's page, and two questions, built as we want
   every app built.
3. Find a part by name in [docs/parts.md](docs/parts.md).

## Make a change

1. Before you draw a screen or write its words, read [docs/design-rules.md](docs/design-rules.md). Before you write
   code, read [docs/code-rules.md](docs/code-rules.md) and the model file it names for the kind of file you are writing.
2. Build the screen from the parts. If a part is missing or awkward, mend it in `apps/design`, as "Improving the parts"
   in the code rules says.
3. If a screen changed on purpose, renew its pictures with `./gradlew recordRoborazziDebug` from `apps`, and look at
   each one.
4. In the last lines of one commit message, say what you found in the parts. Write `Parts: nothing found` if that is
   true.
5. Run every check from the repo's root. It prints an `ok` line for each one and stops at the first that fails:

   ```bash
   bash scripts/gate.sh
   ```

6. Open a pull request with the output of that command in it. This repo has no checks on GitHub, so that output is how a
   reviewer knows they passed.

If you changed a part's colors, also run `bash scripts/one-color.sh`. It changes the main text color in a temporary copy
and checks that the pictures of every app change with it. It builds all the apps again, so it takes several minutes.

To report a problem without changing code, see [Report a problem](README.md#report-a-problem).
