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

- [x] 3.1 Add `TournamentsRoute`, `StatsRoute` and `MatchDetailsRoute`, the tab switching on the one back stack, and `TabScaffold` with the toolbar, the rail, the icons and the semantics (design 1, 2). Build the Turniere page with "Kommt bald" after the artboard TournamentsSoon, and an empty Stats page for now. Add host tests for the stack rules: switching, many switches, back from a tab, and the state after the routes are saved and restored. Verify on the Android 16 emulator:
  - every scenario of tab-navigation except "Each tab keeps its place" (task 4.2), in Deutsch, English and Español
  - the bar in portrait and the rail in landscape at 360 × 640, 411 × 914 and 640 × 360 dp, with nothing under the camera cutout
  - the accessibility tree marks each entry as a tab with its selected state and position. TalkBack itself is checked on Paul's phone in task 8.3.
  - Result 2026-12-30: `TournamentsRoute`, `StatsRoute` and `MatchDetailsRoute` with every route in `routeModule`; the stack rules in `nav/BackStack.kt` (`Tab`, `tab`, `select`, `open`, `replace`); `ui/TabScaffold.kt` with `TabScaffold`, the shared `TabHeader` and the icons `target`, `trophy` (and filled) and `bar_chart` from Material Symbols Rounded; `TournamentsScreen` after TournamentsSoon; `StatsScreen` with only its title and gear. Switching between tab pages has no transition (design 1 updated). `MatchDetailsRoute` gets its entry with the screen in task 5.2; the activity view models and the `SaveableStateHolder` per tab come with the Stats page in task 4.2, which verifies "Each tab keeps its place". `BackStackTest`: 21 host tests pass (switching, many switches, back from either tab, the selected tab under a screen, the stack saved and restored with `routeModule` through JSON, every route saved, and the match-screen and settings cases of 3.2 and 3.3); all 180 host tests of `:app` pass.
  - Emulator: AVD `Pixel_6_API_36.0` (Android 16), the debug build only. In Deutsch, English and Español, three tabs in portrait and in landscape each: "Cold start" (Spielen selected), "Switching", "Many switches" (Statistik, Turniere, Statistik, back → Spielen; the next back shows the launcher), "Bar while scrolling" (the tab items are pixel-identical before and after scrolling Play), "Rotating on Stats" (bar gone, rail with Statistik selected), "Opening a Match" (Setup and Match screen without tabs), "Same place" (task 3.3) and "Turniere" (title, gear, "Kommt bald" only). "Scrolled to the end" is verified on Play at 360 × 640 dp ("Neues Match" ends 32 dp above the bar) and on the Stats page in task 4.2; "Match details" in task 5.2, as neither page exists yet.
  - Sizes: 411 × 914 dp (the AVD), 360 × 640 dp and 640 × 360 dp. In landscape the rail takes the camera cutout's 48 dp at the left edge and nothing tappable lies under it; the page is a centred column of 560 dp beside the rail. The bar is 296 × 64 dp, 16 dp above the navigation bar; the rail is 96 dp wide with 12 dp between entries, as in the artboards.
  - Accessibility tree, read with a temporary instrumentation probe through `UiAutomation` (deleted afterwards, as `uiautomator dump` shows neither role nor position): in the bar, a 1 × 3 collection; each entry focusable, in column 0, 1 or 2, `selected` on the chosen one, with its name and Compose's role node "Tab" (the selected one is not clickable, as in `TabRow`). In the rail, Material's own 3 × 1 list with each entry in row 0, 1 or 2, the same role, name and selected state; an extra group I had added around it was removed (design 2 updated).
- [x] 3.2 Let back, "Fertig", abandoning and the Rematch return to the tab page below them (design 1, match-screen). Add host tests for every scenario of match-screen in this change. Verify they pass, and on the emulator that a Match resumed from Play still returns to Play.
  - Result 2026-12-30: no change to `MatchScreen` or `SummaryScreen` was needed: they already leave with `remove` and the Rematch with `replace`, so whatever lies below shows. Host tests in `BackStackTest` for every match-screen scenario of this change: "Back mid-Visit", "Back to Stats", "Abandon confirmed", "Abandoned after resuming from Stats", "Done", "Done after resuming from Stats", back on the summary, "Rematch started from Stats", and a repeated replace; all pass. On the emulator, a Match with Paul's first Dart (T20, 441) left with back showed Play with the "Fortsetzen" card; resuming showed 441 with T20 and Paul to throw, back again showed Play, and "Match abbrechen" confirmed returned to Play without the Match among the open ones. Resuming from Stats is checked once the Stats rows exist (task 5.1).
- [x] 3.3 Put the gear on every tab page at the same place, and let Settings return to the tab it was opened from (settings, tab-navigation "The gear on every tab"). Verify the scenarios on the emulator, and that the gear is at the same position, to the pixel, on all three tabs in a screenshot of each.
  - Result 2026-12-30: `TabHeader` is the title row of Play, Turniere and Stats; Play's own header moved there. Host tests `settingsReturnsToTheTabItWasOpenedFrom` (all three tabs) and `theGearTappedTwiceOpensSettingsOnce` pass. On the emulator: the gear on Play and back gesture → Play; the gear on Stats → Settings without tabs, back arrow → Stats with Statistik selected; the gear on Turniere → Lizenzen → back, back → Turniere selected. The 48 dp gear button is pixel-identical on all three tabs, in portrait at 411 × 914 dp (box 945,192–1071,318 px) and in landscape.
- [x] 3.4 Update the docs. In docs/design/navigation.md: which screens show the bar, back between tabs, and back to the screen a Match was opened from ("Back and leaving", "Tabs", "What exists when"). In docs/design/match-screen.md: the same in "Always". Verify each changed sentence matches a requirement of this change, written down here sentence by sentence.
  - Result 2026-12-30, each changed sentence and its requirement:
    - navigation.md, Tabs: "Only the three tab pages show the bar or the rail. The Match screen, the Setup, the summary, Settings, the licence pages and a Match's details show neither." → tab-navigation "Only the tab pages show the tabs".
    - navigation.md, Settings: "A gear at the top right of every tab page opens Settings directly, without a menu." and "Every tab has the gear at the same place in its title row …" → settings "Opening and leaving Settings", tab-navigation "The gear on every tab". "… and back returns to the tab page the gear was tapped on" → settings "Opening and leaving Settings", scenario "From Stats".
    - navigation.md, Back and leaving: "Back on Tournaments or Stats shows Play; back on Play leaves the app. Switching tabs never piles up: after any number of switches, one back leads to Play." → tab-navigation "Back between tabs".
    - navigation.md, Back and leaving: "The back gesture on the Match screen returns without a dialog to the tab page the Match was opened from: Play, or Stats …" → match-screen "Leaving and coming back".
    - navigation.md, Back and leaving: ""Fertig" and the back gesture on the summary return to the same tab page. A Rematch returns there too when it is left." → match-screen "Leaving the summary".
    - navigation.md, Back and leaving: "Abandoning a Match is in the Match screen's ⋯ menu, asks for confirmation, and then returns to the same tab page." → match-screen "Abandoning asks once".
    - navigation.md, What exists when: "Version 0.4.0 brings the tabs, the gear on every tab page, and Stats with its figures and the Match history." → tab-navigation "Three tabs", "The gear on every tab", stats-screen and match-history.
    - match-screen.md, Summary: "**Fertig** (text) returns to the tab page the Match was opened from." → match-screen "Leaving the summary".
    - match-screen.md, Always: "The Match screen and the summary show no tabs." → tab-navigation "Only the tab pages show the tabs".
    - match-screen.md, Always: "Back, "Fertig", abandoning and leaving a Rematch return to the tab page the Match was opened from: Play, or Stats." → match-screen "Leaving and coming back", "Leaving the summary", "Abandoning asks once".

## 4. The Stats page

- [x] 4.1 Write `StatsViewModel`: the choice with its fallback, one read per page, the figures, the Doubles rows and the history rows, the reload by version, and the log line (design 3, 4, 7, 9). Add host tests in a new `StatsViewModelTest` for:
  - every scenario of stats-screen that needs no screen
  - the date texts of the rows, with a fixed time zone
  - a Match finished after the first load showing after the next showing
  Verify they pass.
  - Result: 25 tests in `StatsViewModelTest`, all pass (205 app host tests in all). They cover the stats-screen scenarios without a screen, a chosen Profile that is gone, the rows of match-history (own score first, opponents only, Sets, abandoned, Guests numbered and named), the row days in Europe/Berlin against UTC and with the year of last year, and the reload after a Match. `TestApp` got a fixed time zone, Guests and `confirm`/`abandon`.
  - The view model resolves the choice and the Profiles first, then reads the page, so the header shows the choice while a long read runs.
- [x] 4.2 Build the Stats page and the Profile sheet after the artboards StatsB, StatsLandscape, StatsProfileSheet and AllMatches, without the parts of stats-charts and profile-management (design, Context), with the loading indicator (design 4). Verify on the Android 16 emulator, with a test database of three Profiles, Guests, open, finished and abandoned Matches, and a Match with Sets:
  - every scenario of stats-screen, in Deutsch, English and Español
  - the scenarios "Back to Stats" and "Ended on Stats" of tab-navigation
  - at the largest font size on 360 × 640 and 640 × 360 dp, every label and number can be read in full, and no tile number is cut off
  - all eight colour themes, from one screenshot each of Paul's page
  - with 1000 generated Matches, the loading indicator appears and the tabs still respond while it is shown
  - Result: verified on Pixel 6, Android 16, with a generated database: Paul, Max, Ana, Lena, unnamed and named Guests, 14 finished, 1 abandoned and 2 open Matches, one with Sets and one with Master Out.
    - First visit opened Max (played last, ahead of Paul by name); the sheet listed Alle Matches, Max, Paul, Lena, Ana; "Alle Matches" was kept after the app was ended; an empty app showed "Alle Matches" with "Noch keine Matches"; Lena (only an open Match) showed "Noch kein Match beendet" and her row.
    - Figures, counts, records with dates, top Checkouts, Doubles, the rows and "Gast 1 gegen Gast 2" in "Alle Matches" read right in Deutsch, English and Español. A tap on an open row resumed the Match; abandoning it returned to Stats, which showed the new "Abgebrochen" row at once.
    - "Back to Stats": the page scrolled to its end was pixel-identical after Spielen and Statistik. "Ended on Stats": Match details come in 5.2, so it was checked with Settings opened from Stats: after `am kill` in the background, Settings came back, and back led to Statistik with Paul's page.
    - At font scale 2.0 on 360 × 640 and 640 × 360 dp every label and number reads whole: the key figures, the tiles and the records go onto more rows instead of breaking words, and the sheet scrolls to its last entry.
    - All eight colour themes, one screenshot each of Paul's page.
    - 1000 Matches: the read took 976–997 ms on this emulator; the header with the choice and the loading indicator showed, and a tap on Spielen during the read switched at once.
- [x] 4.3 Give the three tab pages a strip in `surface` behind the status bar, so that content scrolled under it does not cover the clock (design 2, tab-navigation "Behind the status bar"). Verify on the emulator that Spielen and Statistik, scrolled in portrait and in landscape, show nothing under the clock, and that the unscrolled pages look the same as before.
  - Result: 0.3.1 had the overlap too (`PlayScreen` pads inside the scroll). Play at 360 × 640 dp and Stats, scrolled in portrait and landscape, now go under a strip in `surface`; unscrolled, the strip has exactly the page's colour.

## 5. Match history, details and deleting

- [x] 5.1 Build the history rows on the Stats page and in "Alle Matches" (match-history, rows). Add host tests for the scenarios "On Paul's page", "Lost on Max's page", "In Alle Matches", "Named Guest" and "Abandoned at 1 : 2". Verify they pass, and on the emulator that a tap on an open row resumes the Match.
  - Result: five new tests in `StatsViewModelTest`, one per scenario ("On Paul's page" with a 3 : 1 in 101 First to 3 Legs, "Lost on Max's page", "In Alle Matches", "Named Guest" with "Onkel Udo", "Abandoned at 1 : 2" with Paul's 60,60), all pass. On the emulator a tap on "Offen · Paul gegen Max · Leg 2 · Legs 0 : 1" on Paul's page opened the Match screen as it was left, and back led to Statistik.
- [x] 5.2 Move `FiguresTable` and `Summary.rows` into a shared place, and build the Match details after the artboard MatchDetails: head, table, Legs and Visits (design 6). Verify:
  - every scenario of match-history about the details, on the Android 16 emulator, in Deutsch, English and Español
  - the summary looks the same as before, in a screenshot compared with one taken before the move, in portrait and in landscape
  - the details at 640 × 360 dp in landscape, scenario "Match details in landscape" of android-app
  - a tap on a record and on a top Checkout opens the right Match
  - Result: `Figure`, `FigureValue`, `FigureRow`, `figureRows` and `FiguresTable` are in `app/.../figures/`; the summary and the details use them. New `MatchDetailsViewModel` and `MatchDetailsScreen`, with 7 host tests in `MatchDetailsViewModelTest` (head, Checkout Visit and Bust, same figures as the summary, Leg not finished, Sets, open Match not deletable, Match gone). Core's `Match.legs` was already there from 1.3.
    - Details on Pixel 6, Android 16: head, table, Legs and Visits as in the artboard; the first Leg open, a tap opens and closes; "Set 1" … over the Legs of the Sets Match; the abandoned Match shows "Abgebrochen 1 : 0" and its last Leg "Gast 1 beginnt" without a winner; a Bust shows "0" in `error` and the score from before. Back led to Stats at the same scroll position. Deutsch, English ("Paul vs Max", "Paul starts · Max in 15 darts", "441 left", "Sun, Dec 6, 2026") and Español ("Paul contra Max", "Empieza Paul · Max en 15 dardos", "Quedan 441", "dom, 6 dic 2026") read right.
    - Summary before and after the move: pixel-identical below the status bar in portrait, in landscape, and in landscape scrolled.
    - 640 × 360 dp landscape: back arrow and ⋯ stay at the top while the head, the table and all five Legs scroll.
    - "Bester Match-Avg. 88,37 · 6. Dez." and the top Checkout "141 · 6. Dez." opened Paul's 3 : 2 against Max on 6 Dec (88,37 and 141 in its table); "Best Leg 6 Darts · 27. Dez." opened the Sets Match of 27 Dec with its 6-Dart Leg.
- [x] 5.3 Build deleting with the snackbar (design 5). Add host tests for "Delete", "Figures of the opponent", "Undo", "Last Match deleted", a second deletion while the snackbar is shown, and leaving the page writing the deletion. Verify they pass. Verify on the emulator that a deletion followed by `adb shell am kill` while the snackbar is shown keeps the Match, and that TalkBack's longer timeout still lets "Rückgängig" be reached.
  - Result: 9 new tests in `StatsViewModelTest` ("Delete", "Figures of the opponent", "Undo", the snackbar gone writing it, "Last Match deleted", a second deletion writing the first, leaving writing it, leaving without a deletion, a failed write showing the Match again), all pass (226 app host tests in all).
    - Emulator, Paul's page: deleting the 6 Dec Match showed 11 Matches and 710 Darts at once with "Match gelöscht · Rückgängig"; "Rückgängig" brought back 12 Matches and 793 Darts. After the snackbar's time, and after switching to Spielen, the deletion stayed after a restart.
    - Deleted, then Home and `adb shell am kill` 1.2 s later: after the next start the Match was still there (12 Matches).
    - TalkBack: the snackbar stayed about 12 s instead of about 4 s, and a tap on "Rückgängig" 8.2 s after deleting brought the Match back. Taps sent with adb bypass TalkBack's own gestures, so the double tap itself could not be sent from here.

## 6. Words

- [x] 6.1 List the new Spanish texts for Paul (design 11). The task stays open until Paul has reviewed them and any corrections are in `values-es/strings.xml`.
  - 2026-12-30: Paul approved the Spanish of design 11 before implementation, with one change in English: `remaining` is "%1$s left". Done once the strings in the three files match design 11.
  - Result 2026-12-31: all 26 keys of design 11 match word for word in `values`, `values-de` and `values-es` (checked by a script against the table, plurals with `one` and `other`). Paul confirmed on 2026-12-31 that his approval at the proposal covers this task.

## 7. Docs

- [x] 7.1 Remove from docs/domain-decisions.md (Statistics, History, Profiles and data) the points that the specs of this change now hold. Keep what profile-management, export, import, stats-charts and stats-filters still need. Verify each removed point is found in a spec of this change, written down here point by point.
  - Result 2026-12-31, each removed point and where it is now:
    - Stats shows "–" for a figure without a value, never 0 → stats-screen, "Figures without a value"
    - what a Profile's statistics show (Matches played and won, Legs won, both averages, Checkout rate with Checkouts and attempts, Highest Checkout, Best Leg, 100+, 140+, 180, Bed and Breakfast) → stats-screen, "The key figures", "The counts" and "Checkout"; Legs played → profile-statistics, "Matches and Legs"
    - the win rate as "7 von 12" → stats-screen, "The key figures"
    - the records, each with its Match and date → stats-screen, "Checkout" (each with its date, a tap opens its Match)
    - the top Checkouts, each with its date → stats-screen, "Checkout"
    - the Checkout rate per Double → stats-screen, "Doubles"
    - figures, records and the Match history come first → done by this change; the sentence now says only that charts and filters follow
    - a Guest's typed name shows in the Match history, "Gast 1", "Gast 2" without a name → match-history, "Guests in the rows"; no Profile and never suggested again → match-setup (main spec), "Guests"
    - Statistics and the Match history need no change to the stored data; Matches from before 0.4.0 count at once → match-storage, "Saved data survives app updates" (scenario "From 0.3.1 to 0.4.0"); the load test with 1000 Matches on API 26 → stats-screen, "Ready in time"
    - a deletion is written only once the snackbar is gone, nothing deleted if the app ends before; deleting the last Match makes "Wie zuletzt" show the one before → match-history, "A deletion is written only after the snackbar"
    - the Profile last selected on Stats is kept → stats-screen, "Which page Stats opens on"; match-storage, "The choice on Stats is remembered"
    - the update check for 0.4.0 → match-storage, scenario "From 0.3.1 to 0.4.0" (and tasks 9.2 and 9.3)
    - every finished Match Dart by Dart, each Leg and Visit → match-history, "The Legs in the details" and "The Visits of a Leg"
    - the history ordered by last played, newest first → match-history, "Which Matches and in which order"
    - what a row shows, the average at the right, "Offen" resumes, "Abgebrochen" with its score → match-history, "A finished Match's row", "An open Match's row" and "An abandoned Match's row"
    - the details: the summary's figures table, the Legs by Set with Starter and winner, the Visits with points, Rest and Darts; an abandoned Match's figures count nowhere → match-history, "The figures in the details", "The Legs in the details", "The Visits of a Leg", "An abandoned Match's row"; profile-statistics (main spec), "Only finished Matches count"
    - deleting from the ⋯ menu, not an open Match, no question, snackbar with Undo, gone for every Profile → match-history, "Deleting a Match" and "Undo brings the Match back"; match-storage, "Deleting a Match"
  - Kept, because later changes still need them: Solo Matches, a Side's combined figures, Trebleless Visits, the filters and all time first (stats-filters); the progression, the heatmap, "Entwicklung" and the chart style (stats-charts); Hold and Break not shown for now; every Profile point (profile-management); export, import, the cache fallback and the time zones (export, import). Rewritten to what is left: "Profile management needs no change to the stored data", "Deleting a Profile is written only once its snackbar is gone, as a Match deletion is", and "A finished Match's details also show its Standings, once a Match can have more than two Sides" (Standings need three or more Sides, GLOSSARY).
  - Kept unchanged on purpose: "Bed and Breakfast is labelled "Idiot" / "Idioten"". The plural is in match-screen and stats-screen, but no spec has the singular yet.
  - The first paragraph links stats-screen, match-history, tab-navigation and date-formatting in this change; the links move to `openspec/specs/` at archive. design.md now points to match-history and match-storage instead of two removed points.

## 8. Integration

- [x] 8.1 Verify from a clean build:
  - `./gradlew check :androidApp:assembleDebug` passes
  - `checkReleasePermissions` still allows only the app's own permission
  - `git diff v0.3.1 -- store/src/commonMain/sqldelight` shows only new queries, no table, index or `.sqm` file
  - `checkNoProprietaryDependencies` and the Licences list name the same runtime modules as on `v0.3.1`
  - Result 2026-12-31: after `clean`, `./gradlew check :androidApp:assembleDebug --no-build-cache --rerun-tasks` passes, 188 tasks executed, none from the cache; 1336 tests, none failing or skipped. `checkReleasePermissions` prints "Release manifest requests only de.scoremate.app.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION." The schema diff is 63 added lines in `Match.sq` and `Profile.sq`, nothing removed: the queries `finishedOf` and `sidesOfFinished` (match-figures), `matchesOfProfile`, `sidesOfProfileMatches`, `allMatches`, `allSides`, `deleteIntentsOf`, `deleteSidesOf`, `deleteMatch` and `byLastMatch`; no table, index or `.sqm` file. `checkNoProprietaryDependencies` prints the same list as `v0.3.1` built in a separate worktree (171 modules of `releaseRuntimeClasspath`, none from `com.google.android.gms`, `com.google.firebase` or `com.google.mlkit`), and Licensee's `artifacts.json`, which the Licences page reads, holds the same 169 artifacts with the same versions and licences.
- [x] 8.2 Run `openspec validate stats-tab --strict` and verify it passes.
  - Result 2026-12-31: "Change 'stats-tab' is valid".
- [x] 8.3 On Paul's phone, only the debug version is touched; **the Play version stays installed as it is.** Copy the debug database off first. Install the new debug build over the old debug build with `adb install -r`. Verified when Paul confirms:
  - Matches from the debug version appear in Stats and in the Match history
  - TalkBack reads the tabs as "Tab, 2 of 3" with their selected state, and each row of the figures table as one item
  - a Match deleted with Undo comes back, and one deleted without Undo is gone after a restart
  - the Play version is still there, unchanged
  - Result 2026-12-31 on Paul's Pixel 11 Pro: the debug database was copied off first (3 Matches, 1 Profile, 158 intents, `integrity_check` ok) to `~/code/scoremate/phone-backups/2026-12-31-debug-0.3.1/`, outside the repository. `adb install -r` replaced the debug build (0.3.1, code 13, first installed 2026-12-19) with the current one; the first install time stayed, the database stayed. Paul confirmed:
    - Stats and the Match history show the Matches of the debug version correctly, and the details of 30 Dec. show every Leg; back keeps the scroll position
    - a Match deleted with Undo came back; one deleted without Undo was gone after a restart of the app, and the other 3 Matches stayed
    - the Play version is unchanged, 0.3.1, code 13, last updated 2026-12-22 16:44 (also read with `dumpsys package` before and after the install)
    - TalkBack: the accessibility tree shows "Statistik" as selected. **Not checked:** what TalkBack actually says for the tabs ("Tab, 2 of 3") and for a row of the figures table; nobody listened to the speech. Paul decided to tick the task with this left unchecked.

## 9. Release 0.4.0

- [x] 9.1 Set `versionCode = 14` and `versionName = "0.4.0"`, and write the release note of design 10 (approved by Paul on 2026-12-30) into `androidApp/src/main/play/release-notes/de-DE/default.txt`. Verify `./gradlew :androidApp:printVersionName` prints 0.4.0 and the note is at most 500 characters.
  - Result 2026-12-31: `androidApp/build.gradle.kts` has `versionCode = 14` and `versionName = "0.4.0"`; `./gradlew -q :androidApp:printVersionName` prints `0.4.0`. The note in `de-DE/default.txt` is the text of design 10 word for word (checked by a script), 390 characters, 391 with the closing line break (`wc -m`). `./gradlew check` passes. No tag set.
- [x] 9.2 Prepare the update check in 0.3.1 from Play, as docs/release.md describes: a setup that differs from the default, and a Match left open in the middle of a Visit. Write here the score, the Darts of the Visit, whose turn it is, and the finished Matches the Profile has. Paul's Play data is never cleared, and the app is never uninstalled.
  - Prepared 2026-12-31 by Paul, read with adb and screenshots only (no tap, no write by Claude) at 16:13 and 16:17 on Paul's Pixel 11 Pro. `dumpsys package de.scoremate.app`: 0.3.1, versionCode 13, installer `com.android.vending`, first install 2026-12-18 15:29, last update 2026-12-22 16:44.
  - Setup that differs from the default: "Like last time" shows PartyPaul vs Amelie, 501, First to 1 Leg, Double Out, Starter by Bull-off.
  - Open Match, opened by Paul with "Continue" without throwing: PartyPaul vs Guest 1, Leg 1, Legs 0 : 0. PartyPaul 241, to throw, in the middle of a Visit: one Dart Single 20 (Visit total 20), two Darts open. Guest 1 155. It is the same Match as in the update check to 0.3.1 (score, Dart and turn as recorded there); its setup and Guest 1's last Visit are not on the screen, so not read again.
  - A second open Match PartyPaul vs Guest 1, Leg 1, Legs 0 : 0, listed below it on Play, not opened.
  - Look as seen: green and light, Board input, the app in English. The choices behind it (Hell or System, English or System) are not on these screens, so not read.
  - Finished Matches: in 0.3.1 not readable (no list of finished Matches, and the release database cannot be read without touching it); Paul named none for certain. After the update, count them on Stats. The Match against Amelie is no longer open, so it was finished or abandoned.
- [x] 9.3 When 0.4.0 is on Play and installed as an update, do the update check (match-storage, "From 0.3.1 to 0.4.0"). Verified when Paul confirms:
  - the open Match is unchanged, is marked "Offen" on Stats, is played to its end, and then counts in the figures
  - the summary of that Match shows the figures table on the phone in portrait and in landscape, with the right figures for its Darts
  - the older finished Matches appear on Stats and in the Match history, and their details show their Legs
  - the Profiles, the remembered setup, the colour, the brightness, the language and the input method are unchanged
  - Play shows the tab bar, and Turniere shows "Kommt bald"
  - Result 2026-12-31: Play installed 0.4.0 (code 14) as an update at 16:44:50, first install still 2026-12-18 15:29 (`dumpsys package`). Paul reported "bei 9.3 passt alles: offenes Match, Statistik, Einstellungen". Read by Claude with adb only, without changing anything, at 16:50:
    - the open Match is unchanged: PartyPaul 241, to throw, one Dart Single 20 in the Visit, Guest 1 155, Legs 0 : 0; "Alle Matches" marks it and the second open Match "Open"
    - **not checked:** playing the open Match to its end, its counting in the figures, and its summary with the figures table in portrait and landscape. At 16:50 it was still open in the middle of the Visit, so it had not been finished.
    - the finished Matches from before the update are on Stats: PartyPaul vs Guest 1, Fri, Dec 18, 0 : 3, 501, First to 3 Legs, and PartyPaul vs Amelie, Wed, Dec 30, 1 : 0, 501, First to 1 Leg (two finished Matches; 9.2 could not read them in 0.3.1). Amelie is a Profile. Their details with the Legs: confirmed by Paul.
    - the Profiles, the remembered setup, the colour, the brightness, the language and the input method: confirmed by Paul ("Einstellungen")
    - the tab bar shows Play, Tournaments and Stats (accessibility tree); "Kommt bald" on Tournaments: confirmed by Paul
- [x] 9.4 Measure the Stats page on Paul's phone (design 9): the `ScoreMate.Stats` log line of the Play build for Paul's page and for "Alle Matches", opened five times each, and the load test with `ANDROID_SERIAL` set to the phone, after asking Paul. Write every time here with the number of Matches. **If a median is over 1 second,** stop and ask Paul.
  - Measured 2026-12-31 on Paul's Pixel 11 Pro, Android 17 (API 37), Play build 0.4.0 (code 14). Each page opened from a cold start of the app (`am force-stop`, launch, tap on Stats), read with `adb logcat -s ScoreMate.Stats`:
    - PartyPaul's page, 4 Matches: 7, 6, 16, 7, 5 ms, **median 7 ms**
    - "Alle Matches", 4 Matches: 6, 6, 5, 7, 9 ms, **median 6 ms**
    - To open these pages, the choice in the sheet was changed and then set back to Amelie, on whom Stats had opened before. The remembered choice is therefore now Amelie, stored; before, it was either Amelie or no choice, which cannot be told apart from outside.
  - Load test, asked and allowed by Paul the same day: `ANDROID_SERIAL=68290DLKX0043N ./gradlew :store:connectedAndroidDeviceTest -Pandroid.testInstrumentationRunnerArguments.class=scoremate.store.LoadTest`. Same data as on the emulator: 1000 Matches, 183,149 Darts (91,588 by Paul), 92,265 with a position. Battery saver off, thermal status 0, battery 21 % and charging, 26.8 °C. The test APK was uninstalled afterwards; `de.scoremate.app` and `.debug` stayed.
    - Paul's page: 1107.0, 1056.8, 1065.2, 1039.1, 1077.5 ms, **median 1065.2 ms, over 1 second** (test failed)
    - "Alle Matches": 829.7, 800.0, 804.4, 825.0, 806.5 ms, **median 806.5 ms** (passed)
    - The figures alone: 1809.5, 1094.9, 1057.1, 1048.1, 1041.3 ms, **median 1057.1 ms, over 1 second** (test failed)
  - **Stopped here, as the task says: Paul decides.** The spec's limit names the emulator, which passed (2.4); on the phone two medians are 5 to 7 % over.
  - Paul's decision 2026-12-31: accepted, because the limit of stats-screen, "Ready in time", names the emulator, and it passed there. Paul's guess for the phone: the load test runs in the store's debug test APK, not in an optimised release build, so the real app may be faster; not measured. Follow-up for stats-charts: measure Paul's page with 1000 Matches on the phone again. If Stats later becomes noticeably slow, the cache of each Match's figures (schema 3) comes as a change of its own.
- [x] 9.5 Record the result in the update check table of docs/release.md, with both version numbers, what passed and what was not checked. Add the phone's times to the "Ready in time" note in design 9.
  - Result 2026-12-31: docs/release.md has the row "0.3.1 (13) → 0.4.0 (14)" and its details, with the points not checked (the open Match played to its end, its counting and its summary; the total number of Darts; what TalkBack says). Design 9 has the paragraph "Ready in time on the phone" with every time of 9.4 and Paul's decision.

## Workflow follow-up

- Archive the change once group 9 is done. `tab-navigation`, `stats-screen`, `match-history` and `date-formatting` then become main specs. Point their links in the first paragraph of docs/domain-decisions.md to `openspec/specs/`.
- After archive, bring the canvas in line: StatsB and StatsLandscape without the parts that came later, and the dates in the new format.
- Next (Paul's new order, 2026-12-31): the proposal for stats-charts, the charts and their animations, as release 0.4.1. After it come profile-management with export, then import.
