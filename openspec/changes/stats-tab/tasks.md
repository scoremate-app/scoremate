# Tasks

## 1. Core: dates, Legs played and the Legs of a Match

- [x] 1.1 Add `CalendarDay` and `formatDay` with the three styles and the name table (design 8). Add common tests for every scenario of date-formatting, plus every weekday and every month in all three languages, compared character by character with the table in the spec. Verify `./gradlew :core:allTests` passes on JVM, Android host, JS and Wasm.
  - Result 2026-12-30: `DateFormatting.kt` with `CalendarDay(year, month, day)`, whose weekday the core works out (design 8 updated), `DateStyle` and `formatDay`. `DateFormattingTest`: 10 tests (every scenario, all 7 weekdays and 12 months in each language, impossible days refused) pass on JVM, Android host, JS and Wasm; iOS is skipped on Linux.
- [x] 1.2 Add Legs played to `ProfileFigures` (profile-statistics, "Matches and Legs"). Add a common test for the scenario "Legs played" and one with Sets. Verify they pass, and that the scenario "Win rate counts" is unchanged.
  - Result 2026-12-30: `ProfileFigures.legsPlayed`, the sum of every Player's Legs won in the counted Matches. New tests `legsPlayed` (3 : 1 and 2 : 3 give 5 of 9), `legsPlayedInAllSetsTogether` (2 : 0, 0 : 2, 2 : 1 in Sets give 4 of 7) and `noLegsPlayedWithoutAFinishedMatch`; all 26 tests of `ProfileFiguresTest` pass on the JVM, `winRateCounts` unchanged.
- [x] 1.3 Add `Match.legs` with `LegLog` and `VisitLog`, built from the same Visits as `MatchFigures` (design 6). Add common tests for a Bust, a Checkout, Darts before Double In, a Match with Sets and an abandoned Match. Add a test over every golden case: each Leg's winner and `winnerDarts` agree with Legs won and Best Leg of `PlayerFigures`. Verify `./gradlew :core:allTests` passes.
  - Result 2026-12-30: `MatchLegs.kt` with `LegLog`, `VisitLog` and `legsOf`, built from `visitsOf(recordDarts(...))`, now `internal` in `MatchFigures.kt`; `Match.legs` is lazy like `figures`. A Leg that has just begun without a Dart is left out. `MatchLegsTest`: 10 tests (Checkout, Bust, Darts before Double In, both Sides in order, Sets, no Sets, abandoned with an open Leg, Leg without a Dart, Undo, and every golden case agreeing with Legs won, Best Leg, points and Darts). `./gradlew :core:allTests` passes on JVM (264 tests), Android host, JS and Wasm (263 each), none failing; `scripts/check-no-float.sh` OK with 17 files.

## 2. Store: reading, deleting and the Stats choice

- [x] 2.1 Add `matchesOf`, `allMatches` and `profilesByLastMatch` with their queries, and `MatchStore.version` (design 3, 4). Add JVM tests in `MatchStoreTest` for the scenarios "All Matches of a Profile", "Every Match of the device" and "Profiles by their last Match". Verify:
  - they pass with `./gradlew :store:jvmTest`
  - the order is the same on the JVM's SQLite as on Android 8's, by running the `profilesByLastMatch` test in a device test on API 26 as well
  - `databases` still holds only `1.db` and `2.db`, and `verifySqlDelightMigration` passes
  - Result 2026-12-30: the queries `matchesOfProfile`, `sidesOfProfileMatches`, `allMatches` and `allSides` in `Match.sq`, `byLastMatch` in `Profile.sq`; `MatchStore.matchesOf`, `allMatches` and `version`, and `ProfileStore.byLastMatch` (next to the other Profile reads, design 3 updated). New JVM tests `paulsMatchesInEveryPhase`, `everyMatchOfTheDevice`, `readingEveryMatchChangesNothing`, `profilesByTheirLastMatch` and `theVersionRisesWithEveryWrite` pass with `./gradlew :store:jvmTest` (34 in `MatchStoreTest`). `DeviceStoreTest.profilesByTheirLastMatch` gives the same order on the AVD `Pixel_6_API_26` (Android 8.0.0). `verifySqlDelightMigration` passes, and `databases` holds only `1.db` and `2.db`.
- [x] 2.2 Add `MatchStore.delete` (design 3). Add JVM tests for "Deleted Match" and "Open Match refused". Also test that the Match's Sides and intents are gone, the Profiles stay, a failed write deletes nothing, and `rememberedSetup` then gives the Match started before. Verify they pass.
  - Result 2026-12-30: `MatchStore.delete` checks the phase and deletes intents, Sides and the Match in one transaction, returning whether it deleted. 7 new tests in `MatchStoreTest` pass: `deletedMatch` (gone from every list, Sides and intents gone, both Profiles stay, version raised), `anAbandonedMatchCanBeDeleted`, `openMatchRefused`, `awaitingConfirmationIsOpenToo`, `deletingAMissingMatchDoesNothing`, `aFailedDeleteDeletesNothing` (a trigger refuses the last delete; intents and Sides are rolled back) and `deletingTheLastMatchRemembersTheOneBefore`. The local log for a failed write belongs to the app (task 5.3).
- [x] 2.3 Add `statsChoice` and `setStatsChoice` to `SettingsStore` (design 7). Add tests in `SettingsStoreTest` for "Restart", an unknown value and a stored id of a Profile that does not exist. Verify they pass.
  - Result 2026-12-30: `StatsChoice` (`AllMatches`, `OfProfile`) with the key `stats_choice` and the values `all` or `profile:<id>`. 6 new tests in `SettingsStoreTest` pass: no choice at first, "Alle Matches" after reopening the file, a Profile remembered, a Profile that no longer exists, unknown values (`everyone`, empty, `profile`), and no other setting changed. `verifySqlDelightMigration` passes; `databases` holds only `1.db` and `2.db`.
- [x] 2.4 Extend `LoadTest` with the two page cases (design 3, stats-screen "Ready in time") and run it on the Android 8.0 emulator (AVD `Pixel_6_API_26`). Verify both medians are at most 1 second, and write all five times of each case here. **If a median is over 1 second,** find where the time goes and fix what needs no schema change. If it is still over, stop and ask Paul.
  - Emulator: AVD `Pixel_6_API_26`, Android 8.0.0 (API 26), "Android SDK built for x86_64". Same data in every case: 1000 Matches, 183,149 Darts in all (91,588 by Paul), 92,265 with a position. The three cases share `measure()`, which writes the Matches once per case and reads five times without a warm-up.
  - Paul's page (`matchesOf`, `ProfileFigures.of`, and each row's state and average): 822.2, 807.1, 808.7, 808.2, 803.5 ms, **median 808.2 ms**.
  - "Alle Matches" (`allMatches` and every state): 706.3, 685.9, 691.2, 684.7, 685.6 ms, **median 685.9 ms**.
  - The figures alone (the case of match-figures): 988.7, 827.7, 817.9, 844.6, 836.2 ms, median 836.2 ms (842.9 ms in match-figures).
  - All 5 device tests passed (`DeviceStoreTest` 2, `LoadTest` 3).

## 3. Tabs and navigation

- [ ] 3.1 Add `TournamentsRoute`, `StatsRoute` and `MatchDetailsRoute`, the tab switching on the one back stack, and `TabScaffold` with the toolbar, the rail, the icons and the semantics (design 1, 2). Build the Turniere page with "Kommt bald" after the artboard TournamentsSoon, and an empty Stats page for now. Add host tests for the stack rules: switching, many switches, back from a tab, and the state after the routes are saved and restored. Verify on the Android 16 emulator:
  - every scenario of tab-navigation except "Each tab keeps its place" (task 4.2), in Deutsch, English and Español
  - the bar in portrait and the rail in landscape at 360 × 640, 411 × 914 and 640 × 360 dp, with nothing under the camera cutout
  - the accessibility tree marks each entry as a tab with its selected state and position. TalkBack itself is checked on Paul's phone in task 8.3.
- [ ] 3.2 Let back, "Fertig", abandoning and the Rematch return to the tab page below them (design 1, match-screen). Add host tests for every scenario of match-screen in this change. Verify they pass, and on the emulator that a Match resumed from Play still returns to Play.
- [ ] 3.3 Put the gear on every tab page at the same place, and let Settings return to the tab it was opened from (settings, tab-navigation "The gear on every tab"). Verify the scenarios on the emulator, and that the gear is at the same position, to the pixel, on all three tabs in a screenshot of each.
- [ ] 3.4 Update the docs. In docs/design/navigation.md: which screens show the bar, back between tabs, and back to the screen a Match was opened from ("Back and leaving", "Tabs", "What exists when"). In docs/design/match-screen.md: the same in "Always". Verify each changed sentence matches a requirement of this change, written down here sentence by sentence.

## 4. The Stats page

- [ ] 4.1 Write `StatsViewModel`: the choice with its fallback, one read per page, the figures, the Doubles rows and the history rows, the reload by version, and the log line (design 3, 4, 7, 9). Add host tests in a new `StatsViewModelTest` for:
  - every scenario of stats-screen that needs no screen
  - the date texts of the rows, with a fixed time zone
  - a Match finished after the first load showing after the next showing
  Verify they pass.
- [ ] 4.2 Build the Stats page and the Profile sheet after the artboards StatsB, StatsLandscape, StatsProfileSheet and AllMatches, without the parts of stats-charts and profile-management (design, Context), with the loading indicator (design 4). Verify on the Android 16 emulator, with a test database of three Profiles, Guests, open, finished and abandoned Matches, and a Match with Sets:
  - every scenario of stats-screen, in Deutsch, English and Español
  - the scenarios "Back to Stats" and "Ended on Stats" of tab-navigation
  - at the largest font size on 360 × 640 and 640 × 360 dp, every label and number can be read in full, and no tile number is cut off
  - all eight colour themes, from one screenshot each of Paul's page
  - with 1000 generated Matches, the loading indicator appears and the tabs still respond while it is shown

## 5. Match history, details and deleting

- [ ] 5.1 Build the history rows on the Stats page and in "Alle Matches" (match-history, rows). Add host tests for the scenarios "On Paul's page", "Lost on Max's page", "In Alle Matches", "Named Guest" and "Abandoned at 1 : 2". Verify they pass, and on the emulator that a tap on an open row resumes the Match.
- [ ] 5.2 Move `FiguresTable` and `Summary.rows` into a shared place, and build the Match details after the artboard MatchDetails: head, table, Legs and Visits (design 6). Verify:
  - every scenario of match-history about the details, on the Android 16 emulator, in Deutsch, English and Español
  - the summary looks the same as before, in a screenshot compared with one taken before the move, in portrait and in landscape
  - the details at 640 × 360 dp in landscape, scenario "Match details in landscape" of android-app
  - a tap on a record and on a top Checkout opens the right Match
- [ ] 5.3 Build deleting with the snackbar (design 5). Add host tests for "Delete", "Figures of the opponent", "Undo", "Last Match deleted", a second deletion while the snackbar is shown, and leaving the page writing the deletion. Verify they pass. Verify on the emulator that a deletion followed by `adb shell am kill` while the snackbar is shown keeps the Match, and that TalkBack's longer timeout still lets "Rückgängig" be reached.

## 6. Words

- [ ] 6.1 List the new Spanish texts for Paul (design 11). The task stays open until Paul has reviewed them and any corrections are in `values-es/strings.xml`.
  - 2026-12-30: Paul approved the Spanish of design 11 before implementation, with one change in English: `remaining` is "%1$s left". Done once the strings in the three files match design 11.

## 7. Docs

- [ ] 7.1 Remove from docs/domain-decisions.md (Statistics, History, Profiles and data) the points that the specs of this change now hold. Keep what profile-management, export, import, stats-charts and stats-filters still need. Verify each removed point is found in a spec of this change, written down here point by point.

## 8. Integration

- [ ] 8.1 Verify from a clean build:
  - `./gradlew check :androidApp:assembleDebug` passes
  - `checkReleasePermissions` still allows only the app's own permission
  - `git diff v0.3.1 -- store/src/commonMain/sqldelight` shows only new queries, no table, index or `.sqm` file
  - `checkNoProprietaryDependencies` and the Licences list name the same runtime modules as on `v0.3.1`
- [ ] 8.2 Run `openspec validate stats-tab --strict` and verify it passes.
- [ ] 8.3 On Paul's phone, only the debug version is touched; **the Play version stays installed as it is.** Copy the debug database off first. Install the new debug build over the old debug build with `adb install -r`. Verified when Paul confirms:
  - Matches from the debug version appear in Stats and in the Match history
  - TalkBack reads the tabs as "Tab, 2 of 3" with their selected state, and each row of the figures table as one item
  - a Match deleted with Undo comes back, and one deleted without Undo is gone after a restart
  - the Play version is still there, unchanged

## 9. Release 0.4.0

- [ ] 9.1 Set `versionCode = 14` and `versionName = "0.4.0"`, and write the release note of design 10 (approved by Paul on 2026-12-30) into `androidApp/src/main/play/release-notes/de-DE/default.txt`. Verify `./gradlew :androidApp:printVersionName` prints 0.4.0 and the note is at most 500 characters.
- [ ] 9.2 Prepare the update check in 0.3.1 from Play, as docs/release.md describes: a setup that differs from the default, and a Match left open in the middle of a Visit. Write here the score, the Darts of the Visit, whose turn it is, and the finished Matches the Profile has. Paul's Play data is never cleared, and the app is never uninstalled.
- [ ] 9.3 When 0.4.0 is on Play and installed as an update, do the update check (match-storage, "From 0.3.1 to 0.4.0"). Verified when Paul confirms:
  - the open Match is unchanged, is marked "Offen" on Stats, is played to its end, and then counts in the figures
  - the summary of that Match shows the figures table on the phone in portrait and in landscape, with the right figures for its Darts
  - the older finished Matches appear on Stats and in the Match history, and their details show their Legs
  - the Profiles, the remembered setup, the colour, the brightness, the language and the input method are unchanged
  - Play shows the tab bar, and Turniere shows "Kommt bald"
- [ ] 9.4 Measure the Stats page on Paul's phone (design 9): the `ScoreMate.Stats` log line of the Play build for Paul's page and for "Alle Matches", opened five times each, and the load test with `ANDROID_SERIAL` set to the phone, after asking Paul. Write every time here with the number of Matches. **If a median is over 1 second,** stop and ask Paul.
- [ ] 9.5 Record the result in the update check table of docs/release.md, with both version numbers, what passed and what was not checked. Add the phone's times to the "Ready in time" note in design 9.

## Workflow follow-up

- Archive the change once group 9 is done. `tab-navigation`, `stats-screen`, `match-history` and `date-formatting` then become main specs.
- After archive, bring the canvas in line: StatsB and StatsLandscape without the parts that came later, and the dates in the new format.
- Next: the proposal for profile-management.
