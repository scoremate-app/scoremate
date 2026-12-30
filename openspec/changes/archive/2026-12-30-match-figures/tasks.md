# Tasks

## 1. Figures of a Match in the core

- [x] 1.1 Add `OutRule.isFinishableWithOneDart` (design 2). Add a common test that compares each Out Rule's list with all 62 Darts of the board. Verify the test passes, and that it fails and names the score when 25 is added to the Master Out list for a trial; undo that afterwards.
- [x] 1.2 Let the replay write a `DartRecord` for every effective Dart, and add `Match.figures` with `PlayerFigures` (design 1). Add common tests for every scenario of match-statistics in this change. Verify:
  - all of them pass with `./gradlew :core:jvmTest`
  - a test runs every golden case and checks that `PlayerFigures`' 3-Dart Average equals `PlayerTally`'s for both Players
  - `MatchState` and `PlayerTally` are unchanged (`git diff` on `MatchState.kt` is empty)
- [x] 1.3 Add percentages and whole numbers to `NumberFormatting.kt` (design 4), with common tests for every scenario of number-formatting in this change. Verify the tests pass, and that the German and Spanish texts contain U+00A0 and no plain space before "%".
- [x] 1.4 Add the optional figure lines to `Golden.kt` and its header comment (design 5). Write new golden cases for both coverage lists of rules-parity, each expected line worked out by hand before the first run, with a comment line naming what the case covers. Verify:
  - `./gradlew :core:allTests` passes on JVM, Android host, JS and Wasm, and the 23 older cases are unchanged (`git diff` shows only added cases)
  - one character changed in an expected figure line makes the run fail and name the case and the line; undo that afterwards
  - every item of both lists is covered, written down here case by case
  - Result 2026-12-22: 8 new cases, all expected lines written by hand before the first run, all passed on it. `allTests` green on JVM, Android host, JS and Wasm (iOS is skipped on Linux); `git diff --numstat` of `GoldenCases.kt`: 176 added, 0 removed. "3,13_%" changed to "3,12_%" failed with `golden case 'figures-checkout-rate-halfway', line 32`, expected and actual shown; undone.
  - First 9 Average: Bust within the first nine Darts → `figures-first-nine-bust`; Darts before the In Rule → `figures-first-nine-double-in-short-leg` (A, Leg 1); a Leg ended before the third Visit → the same case (B in Leg 1, A in Leg 2).
  - Checkouts: an attempt after a Dart that left a finishable score → `figures-checkout-attempts-double-out` (S10 at 50 leaves 40); a busting attempt → the same case (S20 at 20) and `figures-first-nine-bust` (T20 at 36); an undone Dart that would have been an attempt → `figures-checkout-attempts-double-out` (D10); Master Out → `figures-attempts-master-out`; Straight Out → `figures-attempts-straight-out`; a rate exactly halfway → `figures-checkout-rate-halfway` (1 / 32 = 3.125 %); attempts and hits per Double with the Bullseye → `figures-checkout-attempts-double-out`.
  - Counts and Best Leg: Best Leg with a Bust in the won Leg → `figures-counts-and-best-leg` (A); 180, 140+ and a 100+ that is a Checkout → the same case (A 180, B 140, A's Checkout 121); a busted Visit that would have been a 180 → the same case (B); Bed and Breakfast in another order and before the In Rule → `figures-bed-and-breakfast`.
  - While writing the tests, the scenario "Bust within the first nine Darts" of match-statistics (60, a Bust, 45) turned out unplayable: after 60 and a Bust on the second Dart at most 41 can be left. It now reads 45, a Bust, 30 in a 101 Match (First 9 Average 25).

## 2. Figures of a Profile in the core

- [x] 2.1 Add `ProfileFigures.of` with `PlayedMatch` (design 3). Add common tests for every scenario of profile-statistics except "Ready in time without a cache". Verify they pass, and also:
  - the result is the same when the Matches are passed in reversed order
  - two Matches finished in the same millisecond are ordered by id
  - the best Match Average record is decided on exact values: of two Matches with exact averages of 30.3846… (395 points in 13 Visits) and 30.375 (243 in 8), both "30,38" when rounded, the record is the first (the values 61.404 and 61.403 first named here need far longer Matches)

## 3. Reading a Profile's Matches, and the load test

- [x] 3.1 Add the queries and `MatchStore.finishedMatchesOf` (design 6), with JVM tests in `MatchStoreTest` for the scenarios of match-storage in this change. Verify:
  - the tests pass with `./gradlew :store:jvmTest`
  - in `MigrationTest`, a finished Match in the version-2 data of 0.3.1 is returned and gives the figures its Darts give
  - no new `.db` file exists in `store/src/commonMain/sqldelight/databases` and `verifyMigrations` still passes
  - Result 2026-12-22: `:store:jvmTest` and `:store:verifySqlDelightMigration` pass; `databases` holds only `1.db` and `2.db`. The recorded version-2 data (`version-2.sql`) has no finished Match, only an open one, and is never regenerated; so the check uses the finished Match of the version-1 data, migrated to schema 2, which 0.3.1 still uses (`finishedMatchOfVersion1CountsForItsProfile`: 202 points in 6 Darts, 2 Checkouts from 3 attempts under Master Out, Highest Checkout 101, Best Leg 2).
- [x] 3.2 Set up `androidDeviceTest` in `store` with the AndroidX Test runner and JUnit extension (design 7), and one trivial device test. Verify:
  - it passes with `./gradlew :store:connectedAndroidDeviceTest` on the Android 8.0 emulator (API 26)
  - `checkNoProprietaryDependencies` and the Licences list name the same runtime modules as on `v0.3.1`
  - Result 2026-12-22: AndroidX Test runner 1.7.0 and JUnit extension 1.3.0 (the newest stable on Google's Maven), test-only. `DeviceStoreTest` passed on the AVD `Pixel_6_API_26` (Android 8.0.0, Google APIs x86_64). Without a window the emulator crashed on boot (exit 139, twice); with a window it runs. The output of `checkNoProprietaryDependencies` (346 lines) and Licensee's `androidRelease/artifacts.json` are byte for byte the same as in a worktree of `v0.3.1`.
- [x] 3.3 Write the generator and the load test (design 7). Run it on the Android 8.0 emulator. Verify the median of the five runs is at most 1 second, and write all five times, the emulator image and the number of Darts generated here. **If the median is over 1 second,** find where the time goes, fix what needs no schema change and measure again; if it is still over, stop here and ask Paul before going on.
  - Emulator: AVD Pixel_6_API_26, Android 8.0.0 (API 26), Google APIs x86_64 image, "Android SDK built for x86_64". 1000 Matches, 183,149 Darts in all (91,588 by Paul), 92,265 with a position.
  - First run: 4071.3, 3985.9, 3961.4, 3962.6, 3953.1 ms, median 3962.6 ms. About 1.9 s went to reading the one large intents query and 1.9 s to rebuilding with `apply` per intent (design 6).
  - Fixed without a schema change: intents read with `intentsOf` per Match, Matches rebuilt with the new `Match.restore` (tested in `RestoreTest`), `intentsOfFinished` removed.
  - Second run: **975.1, 854.1, 842.4, 839.8, 842.9 ms, median 842.9 ms.**

## 4. The summary's table

- [x] 4.1 Replace `SummaryPlayer` with the figures and build the summary's rows in `MatchViewModel` (design 8). Add host tests in `MatchViewModelTest`. Verify they pass for:
  - the nine rows in the order of match-screen, "Rows of the figures table"
  - a count row left out when it is 0 for both Players, and kept when one Player has 1
  - "–" for each absent figure, and "0,00 %" with "0 / 4" for attempts without a Checkout
  - German, English and Spanish texts of one Match
  - Result 2026-12-23: `Summary` holds the names and `PlayerFigures` per Player; `Summary.rows(language)` builds the rows, as the language comes from the screen. Five tests in `MatchViewModelTest` (a played Match through the view model, all rows, Checkout rate and missing figures, a count row nobody has, the same Match in three languages) pass with the other 26.
- [x] 4.2 Lay out the table in `SummaryScreen` for portrait and landscape, with the strings in three languages and one semantics node per row (design 8), after the artboards SummaryTable and SummaryTableLandscape. Verify on the Android 16 emulator:
  - every scenario of match-screen in this change, in Deutsch, English and Español
  - at 640 × 360 dp in landscape, "Revanche" and "Fertig" are visible without scrolling and every row can be reached in the table
  - at 360 dp width with the largest font size in portrait, every row can be reached and read in full, and both buttons stay visible
  - TalkBack reads each row as one item, as in "TalkBack on the average row"
  - the Match-won Moment still shrinks into the result badge, in portrait and in landscape
  - rotating on the summary keeps the scroll position and loses nothing
  - Result 2026-12-23 on the AVD Pixel_6_API_36.0 (Android 16), with a test database of two Matches one Dart from 3 : 0 (all nine rows) and two 101 Matches: in portrait, a finished Match showed 128,83 / 26,00, 60,00 % with 3 / 5, 140,00, 81, 11 Darts, 3 / 3 / 3 and Idioten 0 / 11, the same in English (128.83, 60.00%, 11 darts, "Bed and breakfast") and Spanish; a 101 Match without counts showed no count row. At 640 × 360 dp in landscape both buttons stay visible and the table scrolls to Idioten. At 360 dp and font size 200 % every row reads in full and both buttons stay. The Moment shrinks into the badge in portrait and in landscape (Keypad, as the board is too small at 640 × 360 dp, as before). Portrait → landscape → portrait keeps the scroll position.
  - TalkBack: the accessibility tree has one node per row, without children, read as "3-Dart-Average, Paul 128,83, Max 26,00"; TalkBack itself could not be steered by adb, so listening to it is left for 6.2 on Paul's phone.
  - Found on the emulator and fixed: at the largest font the names broke mid-word ("Checkou t") and "11 Darts" was cut. The middle column now grows to the longest word of a name; when a value would get less than 56 dp, the names go above the two values (design 8). "11 Darts" may take two lines; numbers never break.
- [x] 4.3 List the new Spanish texts for Paul (design 8). The task stays open until Paul has reviewed them and any corrections are in `values-es/strings.xml`.
  - Result 2026-12-30: Paul approved the six texts as listed (% de checkout, Promedio primeros 9, Checkout más alto, Mejor leg, Bed and Breakfast, dardo/dardos); no corrections.

## 5. Docs

- [x] 5.1 Remove from docs/domain-decisions.md (Statistics) the points that the specs of this change now hold: Checkout attempts, Checkout rate and per Double, Darts before the In Rule, "–" for missing values, figures over all Darts together, only finished Matches count, and the data for "Entwicklung", top Checkouts and the heatmap. Keep what stats-tab, stats-charts and stats-filters still need (what the page shows, filters, chart style), and add a link to profile-statistics in the file's first paragraph. Verify each removed point is found in a spec of this change, written down here point by point.
  - Result 2026-12-23, each removed point and where it is now:
    - one-Dart finishable scores per Out Rule → match-statistics, "Scores one Dart can finish"
    - a busting Dart is an attempt; a set-up Dart at 50 counts → match-statistics, "Checkout attempts" (scenarios "Busting attempt", "Set-up Dart at 50")
    - the remaining score right before the Dart decides, also within a Visit → match-statistics, "Checkout attempts"; Undo → "Figures of any Match"
    - Checkouts are Checkout Darts, so the rate never exceeds 100 % → match-statistics, "Checkout rate per Player"; two decimals for the language → number-formatting, "Percentages"; with "5 / 13" beside it → match-screen, "The figures table"
    - Checkout rate per Double: the Double the remaining score requires, Double Out only, sorted by attempts, none without an attempt → match-statistics, "Checkout rate per Double" and "Order of the Doubles"
    - Darts before the In Rule as Darts without points → match-statistics (main spec), "Which Darts count toward the 3-Dart Average", and "First 9 Average per Player"
    - "–" for a figure without a value → match-statistics, "Absent figures"; profile-statistics, "Absent Profile figures"; in the summary match-screen, "The figures table". Kept for stats-tab: "Stats shows a figure without a value as "–", as the summary does."
    - Best Leg counts the Side's Darts → match-statistics, "Best Leg per Player" (also removed, though not on the list above)
    - only finished Matches, an open one once finished, never an Abandoned one, Guests count → profile-statistics, "Only finished Matches count"
    - figures over all Darts together, not as a mean → profile-statistics, "Figures over all Darts together"
    - "Entwicklung": one point per Match, last 20, oldest first, no Checkout rate without an attempt → profile-statistics, "Progression data". Kept for stats-charts and stats-filters: the line joins its neighbours, weeks or months come with the filter.
    - top Checkouts: the 5 highest, the newer first between equal ones → profile-statistics, "Top Checkouts"
    - heatmap: the last 300 Darts with a position from finished Matches, Misses included → profile-statistics, "Heatmap data"
    - the summary shows the same figures for its Match → match-screen, "Summary" (also removed, not on the list)
  - The first paragraph links profile-statistics in this change; the link moves to `openspec/specs/` at archive. design.md decision 2 now points to the spec scenario instead of the removed point.

## 6. Integration

- [x] 6.1 Verify from a clean build:
  - `./gradlew check :androidApp:assembleDebug` passes
  - `checkReleasePermissions` still allows only the app's own permission
  - `git diff v0.3.1 -- store/src/commonMain/sqldelight` shows only new queries in `Match.sq`, no table, index or `.sqm` file
  - `git diff v0.3.1 -- androidApp` is empty
  - Result 2026-12-23: after `clean`, `./gradlew check :androidApp:assembleDebug --no-build-cache --rerun-tasks` passes, 188 tasks executed, none from the cache. `checkReleasePermissions` prints "Release manifest requests only de.scoremate.app.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION." The schema diff is 17 added lines in `Match.sq`, the queries `finishedOf` and `sidesOfFinished` with their comment, nothing removed, no other file. `git diff v0.3.1 -- androidApp` is empty.
- [x] 6.2 On Paul's phone, only the debug version is touched; **0.3.1 from Play stays installed as it is.** Install the new debug build over the old debug build with `adb install -r`. Verified when Paul confirms:
  - a Match left open in the debug version before the install can be finished, and its summary shows the table with the right figures for its Darts
  - the table in portrait and in landscape, in the phone's language
  - the Play version is still there, unchanged
  - Result 2026-12-30 on Paul's Pixel 11 Pro: the debug database was copied off first. `adb install -r` took the debug build from 0.3.0 (code 12) to the current one (code 13). The open Match (501, First to 3 Legs, Double Out, 23 intents) showed the same before and after, rebuilt with `Match.restore`: Leg 2, Legs 0 : 1, PartyPaul 321 to throw, Gast 1 321, last Visit T20 T20 T20 = 180. The Play version stayed 0.3.1 (code 13), last updated 2026-12-22. Paul confirmed the rest without playing the Match to its end.

## Workflow follow-up

- The change has no release of its own: version 0.4.0, the release note and the update check from 0.3.1 belong to stats-tab.
- Archive the change once 6.2 is done; `profile-statistics` then becomes a main spec. Point the link in the first paragraph of docs/domain-decisions.md to `openspec/specs/profile-statistics/spec.md`.
- After archive, bring the canvas in line: the older summary artboards show only the averages.
- Next: the proposal for stats-tab.
