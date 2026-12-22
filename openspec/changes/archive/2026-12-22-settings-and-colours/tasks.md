# Tasks

## 1. Licences in the build (first)

- [x] 1.1 Apply Licensee 1.14.1 to `:androidApp` with `allow("Apache-2.0")` and the asset (design 8), before anything else in this change. Verify with Gradle 9.8.1 and AGP 9.4.1:
  - `./gradlew check` passes from a clean build and runs `licenseeAndroidDebug` and `licenseeAndroidRelease`
  - `./gradlew :androidApp:assembleDebug :androidApp:bundleRelease` passes, and both files contain `app/cash/licensee/artifacts.json`
  - with another licence allowed instead, for a trial, `check` fails and names Apache-2.0; undo that change afterwards
  - `checkReleasePermissions` and `checkNoProprietaryDependencies` pass, and no module of Licensee is on the app's runtime classpath

  **If any of this fails: stop, report it, and ask Paul before switching to AboutLibraries.**
- [x] 1.2 Add the licence texts and the list of entries kept by hand (design 9). Add host tests: every file in `font/` has an entry and a text, and the GPL text equals `LICENSE`. Verify they pass, and that the font test fails and names the file when a font file is copied in for a trial.
- [x] 1.3 Add `checkLicenceTexts` to `check` (design 9). Verify it passes, and that it fails and names `Apache-2.0` when that text is renamed for a trial.
- [x] 1.4 Add the licence check to the list "CI checks on the release variant" in `docs/release.md`, with what to do when it fails: check whether the licence fits GPL-3.0-or-later, then add `allow` and its text. Verify the text names the task that really runs.

## 2. Eight variants and their rules

- [x] 2.1 Add the eight schemes and the dot colour (design 5). Add a test that compares all eight with `docs/design/tokens.json`. Verify it passes and that the app still looks the same in indigo and dark.
- [x] 2.2 Add the named roles and the contrast test with every line of the table in proposal.md (design 5 and 6). Verify:
  - it passes, and the lowest values match the table
  - with today's roles put in for a trial (`secondary-container` for a chosen option, `primary-container` for the avatar in the chosen Profile's row, `primary` of the light variant for the dot, `primary` for "Starten") it fails each time and names variant, colours and contrast
- [x] 2.3 Use the roles: chosen options in `ChoiceChip` and `ConnectedGroup`, the chosen Profile's row with its avatar in the player sheet, the Keypad's ring keys (same colours as today), "Starten" on the "Wie zuletzt" card, the dots on the board. Verify on the emulator against the artboards "Neues Match", Play dark and Match light, that the Setup's own avatars look as before, and that no screen names a colour of its own (`grep` for `Color(0x` outside `theme/` finds nothing).
- [x] 2.4 Update `docs/design/README.md`. Verify that it says:
  - Dart dots always have the light tone of the chosen colour, with a black ring
  - "Starten" on the "Wie zuletzt" card has inverted colours
  - chosen options are `secondary`, in chips, connected groups and for the chosen Profile in the player sheet, whose avatar has the two colours the other way round; the Keypad's ring keys stay `primary`
  - the contrast limits, and that a test checks them
  - the names Indigo, Grün, Bernstein and Schiefer, and the brightness System, Dark or Light with Dark as default

## 3. Remembering and switching the look

- [x] 3.1 Add colour and brightness to `SettingsStore` (design 1). Add JVM tests for every scenario of "The look is remembered". Extend `MigrationTest`: after the migration from version 1 nothing is chosen; a version 2 database with Keypad remembered and an open Match keeps both. Verify they pass, and that `1.db`, `2.db` and `1.sqm` are unchanged.
- [x] 3.2 Add `LookSettings` to `AppGraph` and let `ScoreMateTheme` follow it (design 2 and 4). Add host tests: the scenarios of "A choice applies at once", with a store that saves slowly and one that fails, and reading that fails. Verify they pass.
- [x] 3.3 Add `uiMode` to `configChanges`, and let system bar icons and window background follow the look (design 3 and 4). Verify on the emulator, switching the phone with `adb shell cmd uimode night yes|no`:
  - the scenarios of "Brightness follows the choice", with the abandon dialog, the player sheet, the ⋯ menu and a running Moment open
  - the scenarios of "System bars can be read" in portrait and landscape, with three-button and with gesture navigation

## 4. Start

- [x] 4.1 Hold the first frame until the look is read, and add the 12 start themes (design 3). Verify with a screen recording of cold starts (`adb shell am force-stop` before each):
  - on Android 16 in each of the eight variants, and with System on a light and a dark phone: the right background from the second start on, and no frame in another look
  - on Android 8: at most a short dark window, then the chosen look
  - on the first start ever: indigo and dark, also on a phone set to light
- [x] 4.2 Verify in the release build:
  - the 12 theme names are unchanged in the bundle's resources
  - a cold start in light has the right start picture
  - the cold start is not noticeably slower than in 0.2.0: compare the median of ten runs of `adb shell am start -W` on the same device and write both numbers here

  Result on 2026-12-20, release builds on the Android 16 emulator, 20 cold starts each (two alternating rounds of ten): median **317 ms** for 0.2.0 and **329 ms** for this change (rounds: 313 and 317 against 339 and 317.5). The difference is smaller than the spread within a round.

## 5. Settings and Licences

- [x] 5.1 Add the gear to Play and the Settings screen after the artboards, with the strings in three languages (design 7 and 11). Verify on the emulator:
  - the scenarios of "Opening and leaving Settings", "What Settings holds" and "Settings in every window"
  - TalkBack reads the gear, every colour and brightness with its state, and the two rows
  - the gear scrolls with the title, also in landscape
- [x] 5.2 Add the Licences page and the licence text page (design 7 to 9), with `kotlinx-serialization-json`. Add tests for reading the report: grouping, counting, unknown fields, and a report that cannot be read. Verify:
  - the tests pass, and `check` still passes with the new library in the list
  - the groups and the number of modules on the page match `artifacts.json` of the same build
  - in flight mode every text opens, and "Quellcode" opens the browser; without a browser nothing happens
- [x] 5.3 Verify "Settings survives rotation and the app being ended" on all three pages with "Don't keep activities" and with `adb shell am kill`.
- [x] 5.4 Update `docs/design/navigation.md`: the gear opens Settings directly, what Settings holds, and that Settings moves into the menu of the Space switcher later. Verify that "What exists when" for step 3 no longer speaks of a menu.
- [x] 5.5 List all new Spanish texts for Paul. The task stays open until Paul has reviewed them and any corrections are in `values-es/strings.xml`.

## 6. Existing screens

- [x] 6.1 Fix "Legs 0" (design 10). Verify on the emulator at 411 × 914 dp with font scale 2.0 and 1.0:
  - both scenarios of "Large text fits the portrait cards"
  - board and cards have the same size at both scales, and at 1.0 the cards look as before
  - the compact row and the landscape cards show "Legs 0" in full too, also with Sets
- [x] 6.2 Take screenshots of every existing screen in all eight variants, with a script on the emulator. Verify each one for readable text, visible borders between areas, and no leftover dark or indigo colour:
  - Play with several open Matches, the Bull-off dialog
  - Setup with "Mehr" and Sets, and the player sheet with a chosen Profile
  - Match in portrait and landscape, with the board and with the Keypad: dots of the current and of the last Visit on black, cream, red and green, Checkout route, Bust, ⋯ menu, both dialogs, compact row, notice
  - the Moments Bust, 180, Leg won and Match won
  - the summary in portrait and landscape
- [x] 6.3 Look at the system bars in the light variants while the player sheet, a dialog and a menu are open (design 4). Verify that their icons can be read.
- [x] 6.4 Paul looks at the screenshots and names what should change. Verified when Paul approves them.

  Result on 2026-12-20: approved, with two changes, which are tasks 6.5 and 6.6.
- [x] 6.5 Put the ⋯ menu in the Match and the menu "Mehr" in the Setup on `surface-container-highest` (design 5), and add the rule to `docs/design/README.md`. Verify on the emulator in all eight variants that both menus have that colour and stand out from what is around them.
- [x] 6.6 Show the total of the Visit and the Dart slots in full at every font size (design 10). Verify on the emulator with the board and with the Keypad, in portrait (411 × 914 dp), in the compact layout (360 × 640 dp) and in landscape with a wide and with a 148 dp card:
  - both scenarios of "Large text fits the Visit", also at font scales between 1.0 and 2.0
  - at 1.0 the same pictures as before the change

  Result on 2026-12-20: "180", "T20", "Bullseye", "Miss" and "100" in full at font scales 1.0, 1.3, 1.6 and 2.0 in all eight combinations.
- [x] 6.7 Let the name on the landscape card break only between words, shrink, and end in "…" when one word is too long (design 10). Add tests for the choice of size and lines. Verify on the emulator on the 148 dp card with the total 180, with the board and with the Keypad, for "Max", "Paul", "Maximilian" and "Anna Lena":
  - at font scale 2.0 the scenarios of "Large text fits the Visit" about the name
  - at 1.0 the same pictures as before the change, except "Maximilian", which broke into "Maximil" / "ian"

  Result on 2026-12-20: at 2.0 "Max", "Paul" and "Maximilian" in full on one line, "Anna Lena" on two; "Karl-Heinz" breaks after the hyphen, "Maximilianowitsch" ends in "…". At 1.0 only "Maximilian" beside a total looks different.

## 7. Integration

- [x] 7.1 Verify from a clean build:
  - `./gradlew check :androidApp:assembleDebug` passes
  - `checkReleasePermissions` still allows only the app's own permission
  - `git diff v0.2.0 -- core/src` is empty
- [x] 7.2 On the emulator, install a debug build of the tag `v0.2.0`, create a Profile and leave a Match open in the middle of a Visit. Install the new debug build over it with `adb install -r`. Verify that Profile, setup and Match are unchanged, the board is shown, and the app is indigo and dark.
- [x] 7.3 On Paul's phone, only the debug version is touched; **0.2.0 from Play stays installed as it is.** In the debug version with the Keypad, Paul chooses the Keypad and leaves a Match open. Then install the new debug build over it with `adb install -r`. Verified when Paul confirms:
  - the Match is unchanged and opens with the Keypad
  - all four colours in both brightnesses, also outside in bright light, and System when the phone changes
  - the start without a flash, and Licences with its texts
  - the Play version is still there, unchanged

## 8. Release 0.3.0

- [x] 8.1 Read the highest used version code in the Play Console, then set `versionCode = 12` and `versionName = "0.3.0"`. Write the German release note: Keypad, colours with light and dark, Settings with licences, and the fix for the largest font size, at most 500 characters. Verify:
  - no version code of 12 or higher is used yet; otherwise ask Paul
  - `./gradlew -q :androidApp:printVersionName` prints `0.3.0`, and `:androidApp:bundleRelease` passes, signed with the upload key `6D:4A:…`
  - the note has at most 500 characters (`wc -m`)
- [x] 8.2 **Before the tag,** Paul prepares the update check in 0.2.0 from Play ([release.md](../../../docs/release.md#update-check)): a Profile, a setup that differs from the default, and a Match open in the middle of a Visit. Verify that `adb shell dumpsys package de.scoremate.app` shows 0.2.0, and that score, Darts, turn and setup are written down here.

  Prepared on 2026-12-20 with 0.2.0 (version code 11) installed from Play, read with `dumpsys`; the values are Paul's:
  - Players: PartyPaul (Profile) against Guest 1
  - Setup: 501, First to 3 Legs, Straight In, Double Out, Starter by Bull-off. Only the Bull-off and the Players differ from the default, so the remembered setup is recognised by these.
  - Score: PartyPaul 116, Guest 1 141, Legs 0 : 0
  - Open Visit: PartyPaul to throw, with 20 and 5 thrown and the third Dart missing
  - Last Visit of Guest 1: T20, T20, T20
- [x] 8.3 Only after 8.2: Paul starts the release with the tag `v0.3.0`, following [release.md](../../../docs/release.md#releasing-a-version). Verify that the workflow is green, the Play Console shows 0.3.0 with version code 12 in the internal track, and nothing but the known de-DE listing change is waiting.
- [x] 8.4 Paul updates from Play, **without uninstalling and without clearing data.** Verified when Paul confirms on the release build:
  - the Match from 8.2 has the same score, Darts and turn, and can be continued and finished
  - the Profiles and the remembered setup are still there
  - the app opens in indigo and dark, with the board
  - Keypad, colours, a start in light, Licences and the four Moments work (R8 may remove something the debug build has)
- [x] 8.5 Record the result of 8.4 with both version numbers in `docs/release.md` and replace the note "Still open". Verify that it says "not checked" for anything that could not be checked.

  Result: recorded in [release.md](../../../docs/release.md#update-check) for the update from 0.2.0 (11) to 0.3.0 (12) on 2026-12-20, 20:02. Every point of 8.4 passed, including the turn and finishing the Match.

## Workflow follow-up

- Archive the change once 8.5 is done; `settings`, `colour-themes` and `licences` then become main specs.
- After archive, bring the canvas in line with the docs: the older artboards still show dots in `primary`, "SetupPlayer" shows the chosen Profile in `secondary-container`, and the Licences artboard shows 169 modules.
- Next: step 4, the tab bar with Stats.
