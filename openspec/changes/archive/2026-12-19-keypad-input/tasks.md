# Tasks

## 1. Database version 2

- [x] 1.1 Freeze data of schema version 1 **before any change in `store`** (design 2). Let the store code as released in 0.2.0 write the two Profiles, the finished Match and the Match open after two Darts, and keep the rows as `version-1.sql` in the JVM test resources. Verify:
  - `git diff v0.2.0 -- store/src/commonMain` is empty when the data is written
  - a test fills a copy of `1.db` with the script and loads both Matches, the Profiles and the remembered setup with the expected values written out in the test
  - the script holds a Bust, an Undo, a Guest with a name, and board Darts with positions
- [x] 1.2 Add `1.sqm` with the `settings` table and create `2.db` with `generateCommonMainScoreMateDatabaseSchema`. Extend the test of 1.1 to the whole of design 2: migrate, compare every row, load, play on with the Keypad to the end, close and reopen. Verify:
  - the test and `verifyCommonMainScoreMateDatabaseMigration` pass, and `1.db` is unchanged
  - the test fails when `1.sqm` is changed for a trial so that it alters one row of `intents`; undo that change afterwards
- [x] 1.3 Add `SettingsStore` with the input method (design 1). Add JVM tests: Board without a row and with an unknown value, the last choice wins, and it is still there after closing and reopening the database. Verify they pass.

## 2. Input method and ring in the view model

- [x] 2.1 Turn `Input.Tap` into `Input.Throw` for both inputs, load the input method together with the Match, and add `switchInput()` (design 3). Add view-model tests for every scenario of "Switching between Board and Keypad input", "The input method is remembered" and "No dot on the board", and for a choice that cannot be saved. Verify they pass, and that no state with the board is sent out first when the Keypad is remembered.
- [x] 2.2 Add the ring with its way back to Single (design 3). Add view-model tests for every scenario of "A key enters a Dart" and "The ring falls back to Single" except "Rotating", with a store that saves slowly for "After a Treble", and for "Choosing a ring during a Moment" and "Dart not saved". Verify they pass.

## 3. Layout and Keypad

- [x] 3.1 Give `matchLayoutFor` the input method and add the key sizes as a pure function (design 5). Add JVM tests:
  - every row of the size table in design 5, with layout and key height, and a usable size of 427 × 850 dp for a large phone: large cards and 64 dp keys
  - every size from 1 × 1 to 1400 × 1400 dp at densities 1, 2.625 and 3.5: a layout with a Keypad always leaves keys of 48 to 64 dp that fit completely
  - the results for the board are the same as before

  Verify they pass.
- [x] 3.2 Move `detectTaps` out of `DartBoard` so that the keys can use it (design 4). Verify that the existing board tests pass, and on the emulator that a tap, a swipe and the back gesture over the board behave as before.
- [x] 3.3 Build the Keypad in portrait after the artboard "Match · Keypad input · Hochformat" and the notice, with the strings in three languages (design 5 to 7). Verify on the emulator:
  - it matches the artboard at 411 × 914 dp, with large cards
  - at 360 × 640 and 360 × 740 dp (`adb shell wm size` and `wm density`) the layout is the one in the table of design 5, with the system bars the emulator really shows there
  - in split screen the notice appears, ⋯ can be used, and the Match is unchanged afterwards
  - with the largest font size no label is cut off
  - TalkBack reads every key and which ring is chosen, and can enter a Dart
- [x] 3.4 Build the Keypad in landscape after the artboard "Match · Keypad input · Querformat". Verify on the emulator at 914 × 412 and 640 × 360 dp:
  - the whole Keypad is visible, nothing covers a key, and Undo does not move when the input is switched
  - the scenarios of "A swipe over the Keypad enters no Dart": no new row is in the `intents` table
  - "Rotating" keeps the chosen ring
- [x] 3.5 Add the menu entry, and disable the Keypad while the Match-winning dialog is open (design 6). Verify on the emulator in both orientations:
  - switching mid-Visit, and that the choice is still there after `adb shell am force-stop`
  - "Confirming with the Keypad"
  - Bust, 180 and Leg won over the Keypad, with a tap through the 180 shape
- [x] 3.6 Update the docs. Verify they match the deltas of this change:
  - `docs/design/match-screen.md`: the place of ⋯ in portrait, Single after Undo and after switching, the key sizes, the small windows, and that the choice is remembered
  - `docs/design/moments.md`: Moments over the Keypad, and that choosing a ring ends them
  - `docs/design/README.md`: "Zahlenfeld" in the German UI, "Keypad" in code, specs and glossary

## 4. Texts

- [x] 4.1 List the new Spanish texts for Paul (design 7). Two are already corrected by Paul on 2026-12-19: "Cambiar al teclado numérico" and "Ventana demasiado pequeña para el teclado numérico". The task stays open until Paul has reviewed all of them and any further corrections are in `values-es/strings.xml`.

## 5. Integration

- [x] 5.1 Verify that `./gradlew check :androidApp:assembleDebug` passes from a clean build, `checkReleasePermissions` still allows only the app's own permission, and `git diff v0.2.0 -- core/src` is empty.
- [x] 5.2 Check the migration on Android (design 2). On the emulator, install a debug build of the tag `v0.2.0`, create two Profiles, finish one Match and leave another open after two Darts. Install the new debug build over it with `adb install -r`. Verify:
  - `PRAGMA user_version` was 1 before and is 2 afterwards
  - the rows of the four old tables are the same before and after
  - Profiles, the remembered setup and the open Match are there in the app, and the Match can be finished with the Keypad
- [x] 5.3 Prepare Paul's phone, which has only 0.2.0 from Play and no debug version. Install a debug build of the tag `v0.2.0` on it, built on the same computer as the new one so that both have the same debug key. In it, Paul creates a Profile, begins a Match, leaves it open in the middle of a Visit, and notes the score and the Darts. Verify:
  - `adb shell dumpsys package de.scoremate.app.debug` shows the version of 0.2.0
  - the Play version `de.scoremate.app` is still installed beside it, with its data unchanged
- [x] 5.4 Only after 5.3: install the new debug build over it with `adb install -r`, without uninstalling, and Paul plays a Match with the Keypad. Verified when Paul confirms:
  - the Profile and the Match from 5.3 are still there, with the same score and Darts, and the Match can be played on and finished
  - large cards and a comfortable key size in portrait on the Pixel 11 Pro
  - landscape, and switching in the middle of a Visit
  - one light tick per Dart and none for a ring, and no quick tap lost
  - the Play version is still there, unchanged

## Workflow follow-up

- Archive the change once 5.4 is confirmed; `keypad-input` then becomes a main spec.
- After archive, change the Purpose of `openspec/specs/match-screen/spec.md` so that it names Board and Keypad input.
- Next change: Settings and colour themes, using the same `settings` table. It also carries the release of v0.3.0 with version numbers, release note and the "Update check" in `docs/release.md`.
- Fix in the same change, as decided by Paul on 2026-12-19: at the largest font size, "Legs 0" is cut off on the large cards in portrait (`PortraitCard` in `Scores.kt`). The fault is already in 0.2.0. It was seen on the emulator at font scale 2.0.
