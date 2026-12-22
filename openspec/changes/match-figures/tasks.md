# Tasks

## 1. Figures of a Match in the core

- [ ] 1.1 Add `OutRule.isFinishableWithOneDart` (design 2). Add a common test that compares each Out Rule's list with all 62 Darts of the board. Verify the test passes, and that it fails and names the score when 25 is added to the Master Out list for a trial; undo that afterwards.
- [ ] 1.2 Let the replay write a `DartRecord` for every effective Dart, and add `Match.figures` with `PlayerFigures` (design 1). Add common tests for every scenario of match-statistics in this change. Verify:
  - all of them pass with `./gradlew :core:jvmTest`
  - a test runs every golden case and checks that `PlayerFigures`' 3-Dart Average equals `PlayerTally`'s for both Players
  - `MatchState` and `PlayerTally` are unchanged (`git diff` on `MatchState.kt` is empty)
- [ ] 1.3 Add percentages and whole numbers to `NumberFormatting.kt` (design 4), with common tests for every scenario of number-formatting in this change. Verify the tests pass, and that the German and Spanish texts contain U+00A0 and no plain space before "%".
- [ ] 1.4 Add the optional figure lines to `Golden.kt` and its header comment (design 5). Write new golden cases for both coverage lists of rules-parity, each expected line worked out by hand before the first run, with a comment line naming what the case covers. Verify:
  - `./gradlew :core:allTests` passes on JVM, Android host, JS and Wasm, and the 23 older cases are unchanged (`git diff` shows only added cases)
  - one character changed in an expected figure line makes the run fail and name the case and the line; undo that afterwards
  - every item of both lists is covered, written down here case by case

## 2. Figures of a Profile in the core

- [ ] 2.1 Add `ProfileFigures.of` with `PlayedMatch` (design 3). Add common tests for every scenario of profile-statistics except "Ready in time without a cache". Verify they pass, and also:
  - the result is the same when the Matches are passed in reversed order
  - two Matches finished in the same millisecond are ordered by id
  - the best Match Average record is decided on exact values: of two Matches with exact averages of 61.404 and 61.403, both "61,40" when rounded, the record is the first

## 3. Reading a Profile's Matches, and the load test

- [ ] 3.1 Add the three queries and `MatchStore.finishedMatchesOf` (design 6), with JVM tests in `MatchStoreTest` for the scenarios of match-storage in this change. Verify:
  - the tests pass with `./gradlew :store:jvmTest`
  - in `MigrationTest`, a finished Match in the version-2 data of 0.3.1 is returned and gives the figures its Darts give
  - no new `.db` file exists in `store/src/commonMain/sqldelight/databases` and `verifyMigrations` still passes
- [ ] 3.2 Set up `androidDeviceTest` in `store` with the AndroidX Test runner and JUnit extension (design 7), and one trivial device test. Verify:
  - it passes with `./gradlew :store:connectedAndroidDeviceTest` on the Android 8.0 emulator (API 26)
  - `checkNoProprietaryDependencies` and the Licences list name the same runtime modules as on `v0.3.1`
- [ ] 3.3 Write the generator and the load test (design 7). Run it on the Android 8.0 emulator. Verify the median of the five runs is at most 1 second, and write all five times, the emulator image and the number of Darts generated here. **If the median is over 1 second,** find where the time goes, fix what needs no schema change and measure again; if it is still over, stop here and ask Paul before going on.

## 4. The summary's table

- [ ] 4.1 Replace `SummaryPlayer` with the figures and build the summary's rows in `MatchViewModel` (design 8). Add host tests in `MatchViewModelTest`. Verify they pass for:
  - the nine rows in the order of match-screen, "Rows of the figures table"
  - a count row left out when it is 0 for both Players, and kept when one Player has 1
  - "–" for each absent figure, and "0,00 %" with "0 / 4" for attempts without a Checkout
  - German, English and Spanish texts of one Match
- [ ] 4.2 Lay out the table in `SummaryScreen` for portrait and landscape, with the strings in three languages and one semantics node per row (design 8), after the artboards SummaryTable and SummaryTableLandscape. Verify on the Android 16 emulator:
  - every scenario of match-screen in this change, in Deutsch, English and Español
  - at 640 × 360 dp in landscape, "Revanche" and "Fertig" are visible without scrolling and every row can be reached in the table
  - at 360 dp width with the largest font size in portrait, every row can be reached and read in full, and both buttons stay visible
  - TalkBack reads each row as one item, as in "TalkBack on the average row"
  - the Match-won Moment still shrinks into the result badge, in portrait and in landscape
  - rotating on the summary keeps the scroll position and loses nothing
- [ ] 4.3 List the new Spanish texts for Paul (design 8). The task stays open until Paul has reviewed them and any corrections are in `values-es/strings.xml`.

## 5. Docs

- [ ] 5.1 Remove from docs/domain-decisions.md (Statistics) the points that the specs of this change now hold: Checkout attempts, Checkout rate and per Double, Darts before the In Rule, "–" for missing values, figures over all Darts together, only finished Matches count, and the data for "Entwicklung", top Checkouts and the heatmap. Keep what stats-tab, stats-charts and stats-filters still need (what the page shows, filters, chart style), and add a link to profile-statistics in the file's first paragraph. Verify each removed point is found in a spec of this change, written down here point by point.

## 6. Integration

- [ ] 6.1 Verify from a clean build:
  - `./gradlew check :androidApp:assembleDebug` passes
  - `checkReleasePermissions` still allows only the app's own permission
  - `git diff v0.3.1 -- store/src/commonMain/sqldelight` shows only new queries in `Match.sq`, no table, index or `.sqm` file
  - `git diff v0.3.1 -- androidApp` is empty
- [ ] 6.2 On Paul's phone, only the debug version is touched; **0.3.1 from Play stays installed as it is.** Install the new debug build over the old debug build with `adb install -r`. Verified when Paul confirms:
  - a Match left open in the debug version before the install can be finished, and its summary shows the table with the right figures for its Darts
  - the table in portrait and in landscape, in the phone's language
  - the Play version is still there, unchanged

## Workflow follow-up

- The change has no release of its own: version 0.4.0, the release note and the update check from 0.3.1 belong to stats-tab.
- Archive the change once 6.2 is done; `profile-statistics` then becomes a main spec.
- After archive, bring the canvas in line: the older summary artboards show only the averages.
- Next: the proposal for stats-tab.
