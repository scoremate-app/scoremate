# Tasks

## 1. Review gate and docs

- [x] 1.1 Paul approves the Setup sketch: the artboards "Neues Match (Einrichtung)" and "Neues Match · Spieler wählen" in the design canvas. Verified when Paul says it is approved, or after his changes to the artboards are folded into the `match-setup` spec. Group 7.2 does not start before this.
- [x] 1.2 Update [docs/design/navigation.md](../../../docs/design/navigation.md): Play shows the newest open Match as the "Fortsetzen" card and the other open Matches below it as a compact list, newest first. Update [docs/design/match-screen.md](../../../docs/design/match-screen.md): the app stays in portrait until change (c). Verify both read consistently with the `play-screen` and `android-app` specs.

## 2. Build setup

- [x] 2.0 Set the Gradle wrapper to 9.8.1 with `distributionSha256Sum`, checked against the checksum Gradle publishes for `gradle-9.8.1-bin.zip`, and the wrapper JAR checked against Gradle's published wrapper checksums. Verify `./gradlew --version` shows 9.8.1 and `./gradlew :core:check` passes.
- [x] 2.1 Add AGP 9.4.1, Compose Multiplatform 1.13.0, the Compose compiler plugin, SQLDelight 2.4.1 and the libraries of design 1 to `gradle/libs.versions.toml`. Declare the plugins in the root `build.gradle.kts` and add `google()` to the repositories. Verify `./gradlew help` succeeds.
- [x] 2.2 Give `core` its Android target with `com.android.kotlin.multiplatform.library` (namespace `scoremate.core`, minSdk 26, compileSdk 36, host tests on) (design 2). Verify `./gradlew :core:check` runs the common tests and golden cases as Android host tests too, and that `scripts/check-no-float.sh` still passes.
- [x] 2.3 Create the empty modules `store` (android + jvm, SQLDelight), `app` (android, Compose Multiplatform) and `androidApp` (`com.android.application`, `de.scoremate.app`, `.debug` suffix, versionCode 10, versionName `0.1.0`, a `MainActivity` showing a placeholder text) and include them in `settings.gradle.kts`. Verify `./gradlew :androidApp:assembleDebug` produces an APK that starts on the emulator `Pixel_6_API_36.0`.

## 3. Core additions

- [x] 3.1 Add `MatchState.lastVisit` and `currentVisitPoints` in `Replay` (design 3). Add common tests for every scenario of "The state shows the last finished Visit" and "The state shows the points of the current Visit". Verify they pass on JVM, JS, Wasm and Android.
- [x] 3.2 Add `Match.rematch()` and `RejectionReason.MatchNotFinished` (design 3). Add common tests for every scenario of "Rematch setup". Verify they pass.
- [x] 3.3 Add `ProfileNames` (`tidy`, `check`, `key`, counting code points) (design 3). Add common tests for every scenario of the `profile-names` spec. Verify they pass on JVM, JS, Wasm and Android.
- [x] 3.4 Extend the golden format with `rematch`, `| last …`, `| visit …` and a table of name cases. Update every existing expected text in one go and add the cases the `rules-parity` delta lists. Verify all golden cases pass on every local target, and that `scripts/check-no-float.sh` passes.

## 4. Storage

- [x] 4.1 Write the schema of design 4 as SQLDelight `.sq` files, with `verifyMigrations` and the schema output directory set, and generate `1.db`. Verify `./gradlew :store:verifySqlDelightMigration` (or the equivalent task) passes.
- [x] 4.2 Implement `ProfileStore`: create with `ProfileNames.check`, list with the most recently played first, find by key. Add JVM tests with the in-memory JDBC driver for "Profiles are kept with unique names", including a duplicate in another case that is refused by the `UNIQUE` key. Verify they pass.
- [x] 4.3 Implement `MatchStore`:
  - start a Match in one transaction, with new Profiles and Guests
  - append an intent together with `phase` and `last_played_at`
  - load a Match by replaying its intents
  - list the open Matches newest first
  - give the remembered setup

  Add JVM tests for every scenario of the `match-storage` spec except backup. Add a test that replays stored Matches, including positions, Undos and an abandoned one, and compares the cached `phase`. Verify they pass.

## 5. Theme, font, strings

- [x] 5.1 Add `ScoreMateTheme` with the indigo-dark colours, the type scale and `ScoreMateTokens` from `docs/design/tokens.json`. Add Google Sans Flex from the official Google Fonts repository with its `OFL.txt`, and the Material Symbols Rounded icons the screens need (design 8). Verify a preview screen on the emulator shows the font, tabular figures and the colours of the indigo-dark tokens.
- [x] 5.2 Set up `strings.xml` for English (default), German and Spanish, with a JVM test that fails and names any key missing in one language (design 9). Verify the test passes, and that it fails when one Spanish key is deleted.
- [x] 5.3 Map the phone's language to the core's `Language` (de, es, else en). Add a test for de, es, fr and en. Verify it passes.

## 6. Board input

- [x] 6.1 Implement `BoardLayout`: stylised ring edges, the 27 dp minimum, and wire angles from `Board.BOUNDARIES` (design 6). Add tests for "Wide rings on a small phone" and "Same segments as the rules". Verify they pass.
- [x] 6.2 Implement tap conversion with the intended-Dart check and the one-unit nudge (design 6). Add the exhaustive pixel test for `R` = 150, 184 and 240, plus tests for the scenarios of "A tap gives the Dart of the tapped area" and "A tap outside the scoring area is a Miss". Verify they pass, including the bound on nudge steps.
- [x] 6.3 Draw the board composable from `BoardLayout` in real board colours, with the dots of the current Visit and the dimmed dots of the last Visit taken from `effectiveThrows` (design 3). Add the haptic tick, and log a `PositionMismatch`. Verify on the emulator that taps land where drawn and that the dots follow the `board-input` scenarios.

## 7. Screens

- [x] 7.1 Add `AppGraph`, the Navigation 3 back stack with `@Serializable` routes saved through `rememberNavBackStack`, and `MainActivity` wiring (design 7). Verify that the app opens on an empty Play screen showing only "Neues Match", and that the back gesture on Play leaves the app.
- [x] 7.2 Build the Setup screen and the player sheet after the approved artboards: Players, Start score with "Mehr", Legs and Sets, In and Out, Starter, Starten. Add the Bull-off picker. Add view-model tests (JVM, real store with the JDBC driver) for every scenario of the `match-setup` spec. Verify they pass, and that the screen matches the artboards on the emulator.
- [x] 7.3 Build the Match screen in portrait: score cards, Visit row, Undo, route pill, board, ⋯ menu with the abandon dialog, the Match-winning Checkout dialog, back to Play, and the screen kept on. Do saving before showing through the input channel (design 5). Add view-model tests for every scenario of the `match-screen` spec up to "The screen stays on", including "Save fails" from `match-storage` with a store that throws. Verify they pass.
- [x] 7.4 Build the summary and Rematch: result shape, winner, format, 3-Dart Averages through the core's formatting, the "Revanche" caption, and "Fertig" and back to Play. Add view-model tests for "Summary", "Leaving the summary" and "Rematch". Verify they pass.
- [x] 7.5 Build Play: the "Fortsetzen" card, the compact list of other open Matches, "Wie zuletzt" (draw or Bull-off) and "Neues Match". Add view-model tests for every scenario of the `play-screen` spec. Verify they pass.
- [ ] 7.6 Write the Spanish texts and the Miss label, and list them for Paul's review. Verified when Paul has reviewed them and his corrections are in `values-es/strings.xml`.

## 8. Android shell

- [x] 8.1 Set up the manifest: portrait lock, no permissions, `allowBackup`, and the backup rules of design 10 (`xml/`, `xml-v28/`, `data_extraction_rules.xml`). Add the placeholder adaptive launcher icon with a monochrome layer and the app name "ScoreMate". Verify `aapt2 dump badging` (or `apkanalyzer`) shows no `uses-permission` except androidx.core's own `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`, the portrait orientation, `de.scoremate.app.debug` and versionCode 10, and that lint passes.
- [x] 8.2 Add the dependency check task, which fails on Google Play Services, Firebase or ML Kit groups in `androidApp`'s runtime classpath. Verify it passes, and that it fails when such a dependency is added temporarily.

## 9. CI and integration

- [ ] 9.1 Add the steps `./gradlew :androidApp:assembleDebug` and the dependency check to `.github/workflows/ci.yml` (design 11). Verify locally that `./gradlew check :androidApp:assembleDebug` passes from a clean build, and that CI is green after Paul pushes.
- [ ] 9.2 Play a full Match on the emulator and on Paul's phone through `adb install`, following the scenarios of `play-screen`, `match-setup`, `match-screen` and `android-app`:
  - a draw and a Bull-off
  - a Bust and Undo across a Leg
  - leaving and resuming
  - force-stopping the app mid-Visit and resuming
  - with the developer option "Don't keep activities" (or `adb shell am kill` while in the background): leaving the app on the Match screen and on the summary and returning lands on the same screen (`android-app`, "The screen stack survives the app being ended")
  - abandoning a second open Match
  - the Match-winning dialog and Rematch
  - rotating the phone
  - the phone language set to German, English, Spanish and French

  Verified when Paul confirms on his phone.
- [ ] 9.3 Verify that the iOS workflow is still green with the Android plugin applied to `core`, after Paul's push. If its runner lacks the Android SDK, add `android-actions/setup-android` there.

## Workflow follow-up

- After archive, shorten the Rematch and Profile-name entries in `docs/domain-decisions.md` to pointers to the specs.
- After archive, update the canvas's Home artboard to the decided Play layout ("Fortsetzen" card plus list of open Matches).
- Next change: release signing, CI secrets and the Play internal test track.
