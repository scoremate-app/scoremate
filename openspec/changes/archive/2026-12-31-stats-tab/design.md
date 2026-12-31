# Design

## Context

- **Navigation today:** one Navigation 3 back stack (`rememberNavBackStack`) in `App.kt`, starting with `PlayRoute`. Every screen is an entry; each entry has its own view model store and saveable state. Routes hold only ids, so Android can end the app and the stack comes back (android-app). `MatchRoute` and `SummaryRoute` are always pushed on top of Play, and "back" and "Fertig" remove the top entry.
- **Rotation:** `MainActivity` handles orientation, size and locale changes itself (`configChanges` in the manifest), so rotating does not recreate the activity.
- **Core:** `Match.figures` (`MatchFigures`, per Player) and `ProfileFigures.of(List<PlayedMatch>)` exist since match-figures. `FigureRecord` holds `matchId` and `at`, and `ProfileFigures.doubles` is already ordered. The replay knows each Dart's Leg, Visit and remaining score (`DartRecord`, internal). Nothing in the core writes dates.
- **Store:** schema version 2. `MatchStore.finishedMatchesOf(profileId)` reads one query for the Matches, one for their Sides and one `intentsOf` per Match, and rebuilds them with `Match.restore`. The load test (`store/src/androidDeviceTest/.../LoadTest.kt`) measured a median of 842.9 ms for 1000 finished Matches on API 26. Settings are key/value rows (`settings` table).
- **Summary:** `Summary.rows(language)` in `MatchViewModel.kt` builds the table rows, and the private `FiguresTable` in `SummaryScreen.kt` lays them out.
- **Components:** material3 1.5.0 (through CMP 1.13.0) has `HorizontalFloatingToolbar`, `WideNavigationRail` and `LoadingIndicator`. All three are in the jar the app already uses, and the Expressive APIs need `@OptIn(ExperimentalMaterial3ExpressiveApi::class)`, as elsewhere in the app.
- **Sketches:** StatsB, StatsLandscape, StatsProfileSheet, AllMatches, MatchDetails and TournamentsSoon (canvas version 1798635704-2984, read 2026-12-30). The ⋯ beside the name in StatsB and StatsLandscape belongs to profile-management and is not built here. The same holds for "Entwicklung", the rings and the heatmap, which belong to stats-charts.

## Goals / Non-Goals

**Goals:**

- One back stack, so "back goes where you came from" falls out of the stack and needs no special case.
- The Stats page never blocks the main thread, and with Paul's real data it is ready faster than he can notice. The time is measured on his phone.
- Every text with a number or a date comes from the core, as before.

**Non-Goals:**

- Separate back stacks per tab. Tab pages are the only screens with the bar, so a sub-screen can never be left by switching tabs.
- Paging the Match history: 1000 Matches load within the limit (stats-screen, "Ready in time"), and the list is lazy.
- Live updates while a Match is being played: Stats reloads when it is shown again.

## Decisions

### 1. Tabs on the one back stack

The stack always starts with `PlayRoute`. A tap on Turniere or Statistik cuts the stack back to `[PlayRoute]` and adds `TournamentsRoute` or `StatsRoute`. A tap on Spielen cuts it back to `[PlayRoute]`. Back on a tab route removes it, so it leads to Play. Back on Play leaves the app, as before. Screens opened from a tab page are pushed on top of it: Match, Setup, Settings and `MatchDetailsRoute(matchId)`.

- **Back goes where it came from.** Back, "Fertig" and abandoning remove the top entry, and the Rematch replaces it. A Match resumed from Stats therefore returns to Stats without a single new branch (match-screen). The only change to the existing code is that `onLeave` and `onDone` stop assuming Play is below.
- **Tab state.** Cutting the stack would drop the tab page's entry and, with it, its scroll position and view model. So the three tab pages get their view models from the activity (created in `App`, outside `NavDisplay`), and their content sits in a `SaveableStateHolder` keyed by tab. Switching away and back keeps the scroll position and the chosen Profile (tab-navigation, "Each tab keeps its place"). After the app is ended, the routes come back from the saved stack, and the Stats choice comes from the settings (decision 7).
- **Which screens show the bar.** The bar is drawn by `TabScaffold`, which only the three tab pages use. Every other screen draws no bar, so there is no "hide the bar here" flag to forget.
- **Switching shows the page at once.** The three tab entries carry a marker in their metadata. When both the scene left and the scene shown are tab pages, `NavDisplay` uses no transition, also for back from a tab to Play. Every other change of the stack keeps the default slide (tab-navigation, "Three tabs").
- **The rules in code.** `nav/BackStack.kt` holds `Tab`, the selected tab of a stack, `select`, `open` and `replace`, as plain functions on a `MutableList<NavKey>`. The host tests use the same calls as `App` (task 3.1).

*Alternative:* the Navigation 3 recipe with one back stack per tab. It is needed when a tab keeps its own deeper screens while another tab is shown. That cannot happen here: no sub-screen shows the bar. It was rejected because it would add a second kind of back handling.

### 2. The bar and the rail

`TabScaffold(selected, onSelect, content)`:

- **Portrait:** a `Box` with the page and a `HorizontalFloatingToolbar` at the bottom centre, above the navigation bar inset.
  - The toolbar holds three tab items. Each item is the icon on a 56 × 32 dp pill (`secondary-container` when selected) with the name below, at least 48 dp high, as in StatsB.
  - Pages get a bottom content padding of the toolbar's height, plus `space-4` above and below it, plus the inset.
  - The toolbar has no scroll behaviour, so it stays where it is (tab-navigation).
- **Landscape:** a `Row` with a collapsed `WideNavigationRail` and the page. It switches when the window is wider than it is high, the same rule as the Match screen's first layout. The page keeps its 560 dp column (`Controls.kt`, android-app).
- **Status bar:** both forms draw a strip in `surface` of the top `safeDrawing` inset over the page, so that content scrolled under the status bar does not cover the clock (Android's edge-to-edge guidance: protect the system bars). Over an unscrolled page it is surface on surface and so not seen. Paul found the overlap on the scrolled Play page in 3.4; 0.3.1 had it too.
- **Screen readers:** the item row gets `selectableGroup()` and `collectionInfo(rowCount = 1, columnCount = 3)`. Each item gets `selectable(selected, role = Role.Tab)` and its `collectionItemInfo`. TalkBack then reads "Tab, 2 of 3" and whether it is selected, as Compose's own `TabRow` does. `WideNavigationRail` and `WideNavigationRailItem` already give the rail these semantics themselves, as a list of three with each entry in its row, so the rail gets nothing added (found on the emulator in task 3.1: an added 1 × 3 group would have wrapped Material's own 3 × 1 list).
- **Icons:** Material Symbols Rounded `target`, `trophy` and `bar_chart`, as in the canvas tab bar, with the filled variant for the selected tab (docs/design/README.md, Foundations). Drawn as vector drawables like the existing `ic_*.xml`. Only `trophy` has a filled form of its own; `target` and `bar_chart` are the same in both variants in the official set, so their selected state shows by the pill and the bold name.

*Alternative:* `ShortNavigationBar`, the component Material 3 meant for navigation. It was rejected by Paul's design decision (docs/design/navigation.md: a floating bar like Google Photos), which accepts the extra semantics work.

### 3. One read per page, reused for figures and rows

New store reads, each rebuilding Matches with `Match.restore` and one `intentsOf` per Match, like `finishedMatchesOf` (match-figures design 6):

- `matchesOf(profileId)`: every Match of the Profile, in any phase, ordered by `last_played_at DESC, started_at DESC`, each with the Profile's Player.
- `allMatches()`: every Match, in the same order.
- `ProfileStore.byLastMatch()`, next to the other reads of Profiles: Profiles with the time of their last Match. They are ordered with `ORDER BY last IS NULL, last DESC, name_key`, because Android 8's SQLite (3.18) does not know `NULLS LAST`.
- `delete(matchId)`: deletes `intents`, `match_sides` and `matches` in one transaction, only `WHERE phase IN ('finished', 'abandoned')`, and returns whether a row went.

No index and no table: the subquery on `match_sides` scans at most a few thousand rows, and the schema stays at version 2.

`StatsViewModel` reads a Profile's Matches once. It passes the finished ones to `ProfileFigures.of`, and builds every row from the same Matches: `state` for the result, `figures.player(id).threeDartAverage` for the average. `Match.figures` is lazy and kept per Match, so each Match is replayed once.

The load test gets two more cases with the same 1000 Matches:

- `matchesOf` with `ProfileFigures.of` and, for every Match, `state` and the Profile's figures
- `allMatches` with every `state`

Each is a median of five runs against 1 second (stats-screen, "Ready in time").

### 4. When Stats reloads

`MatchStore` gets a `version: StateFlow<Long>`, raised by `start`, `append` and `delete`. `StatsViewModel` remembers the version its content was built from.

- When the Stats page is shown and the version differs, or the choice changes, it reloads in `graph.io`. The old content stays until the new content is ready (stats-screen, "Loading in the background").
- During a Match, nothing reloads, because Stats is not shown. A Dart costs nothing extra.

- When the choice changes, the old page is hidden at once, and the header shows the new choice: another Profile's figures under the new name would be wrong. Only a reload of the same choice keeps the old content.

The loading indicator is `LoadingIndicator`, centred under the header. It shows only when loading takes longer than 300 ms, so a quick load does not flash (confirmed by Paul on 2026-12-30). The tabs and the header stay usable.

### 4a. The page without stats-charts, and large text (found in task 4.2)

- **Checkout rate.** Until the ring of stats-charts comes, the rate stands where the ring will be: the percentage in `headline`, with Checkouts / attempts under it. A screen reader reads both as one: "Checkout-Quote, 27,59 %, 24 von 87".
- **Records.** The day of each record sits under its value, at the right, as the spec asks for each record's date and the artboard has no place for it.
- **Large text.** The key figures, the count tiles, and the records beside the rate give each part at least the width of its number and of its longest word, measured with the current font. When that does not fit, fewer go side by side (four tiles become 2 + 2), instead of a cut number or a word broken in two. A number may shrink to 80 % before that happens, which keeps "7 von 12" on the row of three on a 411 dp phone.
- **Open rows.** A tap on an open row already resumes the Match here; 5.1 keeps its tests. Finished and abandoned rows, records and top Checkouts get their tap with the details in 5.2.

### 5. Deleting with Undo

`PendingDeletion` lives in `AppGraph`, so for the whole process, with `pending: StateFlow<String?>`. Every list and the figures leave out the pending Match.

- **"Match löschen"** in the details sets it and removes the details from the stack. Any earlier pending deletion is written first (match-history).
- **The snackbar** is shown by `StatsViewModel` through a `SnackbarHostState` it owns, so it survives rotation. It uses `SnackbarDuration.Short`: Material 3's `SnackbarHost` lengthens the time when an accessibility service asks for it.
- **The outcome:** `ActionPerformed` clears the pending deletion. `Dismissed` (timeout or swipe) writes it with `MatchStore.delete`. So does leaving the Stats page: switching tabs, or opening a screen from it, through the same navigation call that changes the stack.
- **Process end:** only the store's `delete` writes anything. If Android ends the app before, the pending id is lost and the Match stays.
- **A failed write:** `delete` that throws or deletes nothing is written to the local log, and the Match shows again, because the pending id is cleared either way.

"Wie zuletzt" needs no change: `rememberedSetup` already reads the newest Match that is still stored.

*Alternative:* a "deleted" flag in the database, cleared by Undo. It was rejected: it needs a schema change, and a Match flagged but never cleared would stay hidden after a crash, against the rule that at worst something stays.

### 6. The Legs of a Match, from the core

The details need each Leg's Starter, winner and Visits. The replay already has them as internal `DartRecord`s. The core gets a public `Match.legs: List<LegLog>`, lazy like `figures`:

- `LegLog(setNumber: Int?, legNumber, starter: SideId, winner: SideId?, winnerDarts: Int?, visits)`
- `VisitLog(side, playerId, darts: List<Dart>, points, remainingAfter, busted)`

It is built from the same `visitsOf(recordDarts(...))` that `MatchFigures` uses, so the details always agree with the figures and the score. Common tests cover a Bust, a Checkout, Darts before Double In, a Match with Sets and an abandoned Match. A test over every golden case checks that each Leg's winner and `winnerDarts` agree with `PlayerFigures`' Legs won and Best Leg.

The details screen shows the head and reuses the summary's table. `FiguresTable` and `Summary.rows` move into `app/.../figures/` and are shared, so the details and the summary cannot drift. Below them come the Legs, with the open Legs kept in `rememberSaveable`; the first Leg is open at the start. Darts are written with the existing `DartText.kt`.

### 6a. Details and deleting in practice (found in tasks 5.2 and 5.3)

- **The kept read.** `StatsViewModel` keeps the Matches it read for the page. A deletion and its Undo leave the pending Match out of that read and compute the page again, without reading the database, so the page changes at once. A deletion the page writes itself does not count as a change that needs a new read.
- **Every way off Statistik** writes a pending deletion: another tab, back, the gear, an open row and opening details. Tapping Statistik again does not.
- **The snackbar's words** come from the resources in the Stats page, so they follow the language shown; the view model passes only a marker with an action and `SnackbarDuration.Short`. "Rückgängig" uses the snackbar's action colour (`inversePrimary`); `primary` was hard to read on the snackbar.
- **The Visits.** Both columns show the points at the left and "Rest" at the right, as in the artboard; the right column puts only its Darts at the right edge.
- **The result in the head** is the score in `headline`, without the `tertiary-container` shape of the summary, as in the artboard MatchDetails (spec corrected with Paul on 2026-12-31).
- **The abandoned head** shows "Abgebrochen" in `title` before the score in `headline`, on one line while it fits.
- **The open Legs** are saved by their place in the list, so a rotation keeps them.

### 7. The remembered choice on Stats

`SettingsStore` gets `statsChoice()` and `setStatsChoice()` with the key `stats_choice` and the values `all` or `profile:<id>`. Any other value, or an id that is not among the Profiles, counts as no choice. Then Stats falls back to the first entry of `ProfileStore.byLastMatch()`, or to "Alle Matches" without Profiles. A failed write behaves like the look: the choice holds until the app ends and is logged (settings, "A choice applies at once").

### 8. Dates: the platform gives the day, the core writes it

The core gets `CalendarDay(year, month, day)`, which works out its own weekday (so the platform cannot pass a wrong one), and `formatDay(day, today, style, language)` with three styles:

- `WithWeekday`: the year only when it is not the current year
- `WithWeekdayAndYear`
- `DayAndMonth`: the year only when it is not the current year

The weekday and month names are a table in the core, written from the CLDR data (date-formatting). The patterns are:

| Style | de | en | es |
|---|---|---|---|
| WithWeekday | `E, d. MMM` | `E, MMM d` | `E, d MMM` |
| WithWeekdayAndYear | `E, d. MMM y` | `E, MMM d, y` | `E, d MMM y` |
| DayAndMonth | `d. MMM` | `MMM d` | `d MMM` |

Source: (2) the Unicode CLDR skeletons `MMMEd`, `yMMMEd` and `MMMd`, read on 2026-12-30 through `DateTimeFormatterBuilder.getLocalizedDateTimePattern` in JDK 25 (CLDR 47). The names above are the same output ([CLDR date/time patterns](https://cldr.unicode.org/translation/date-time/date-time-patterns)).

The app turns an epoch time into a `CalendarDay` with `java.time` in `androidMain`, available from API 26, using `ZoneId.systemDefault()` at that instant. The same is done for today. This is the one place where the device's time zone counts, the same rule the export will use (docs/domain-decisions.md).

*Alternative:* `java.time`'s own localised formatting. It was rejected because Android 8 ships much older CLDR data than Android 17, and some abbreviations changed between versions (German "Sep." became "Sept."). The same Match would show different text on two phones, and the later browser client would differ again. A table of 3 × 19 names is cheap and exact.

### 9. Measuring on Paul's phone

Two measurements, neither of which touches the Play app's data:

- **The load test on the phone:** `ANDROID_SERIAL=<phone> ./gradlew :store:connectedAndroidDeviceTest --tests '*LoadTest*'`. It installs only the store's test APK (`scoremate.store.test`), which has its own database with the 1000 generated Matches. Gradle uninstalls it afterwards. `de.scoremate.app` and `.debug` are not touched.
- **The real page with Paul's own Matches:** `StatsViewModel` writes one line to the local log after each load, `stats ready in <ms> ms, <n> Matches`. It uses a new `logInfo` next to `logWarning`, with the tag `ScoreMate.Stats`, and measures from the start of the read to the content being ready, with `TimeSource.Monotonic`. During the update check the line is read with `adb logcat -s ScoreMate.Stats` from the Play build. Logging stays local (match-storage, nothing leaves the device).

The phone's results are written into the tasks. A median above 1 second on the phone is not a failure of the spec, which names the emulator. If that happens, the work stops and Paul decides, as the match-figures design says for a cache.

**Ready in time on the phone (task 9.4, 2026-12-31).** Pixel 11 Pro, Android 17. The real pages of the Play build 0.4.0, each opened five times from a cold start: PartyPaul's page with 4 Matches, median 7 ms; "Alle Matches" with 4 Matches, median 6 ms. The load test with 1000 Matches: Paul's page median 1065.2 ms, "Alle Matches" 806.5 ms, the figures alone 1057.1 ms, so two medians over 1 second. On the emulator all three passed (task 2.4). Paul accepted this, because the spec's limit names the emulator. His guess is that the debug test APK, which is not an optimised release build, makes the difference; that is not measured. stats-charts measures Paul's page with 1000 Matches on the phone again. If Stats later becomes noticeably slow, the cache (schema 3) comes as a change of its own.

### 10. The release

- `versionCode = 14` and `versionName = "0.4.0"` in `androidApp/build.gradle.kts`.
- **Release note**, approved by Paul on 2026-12-30 (de-DE, 390 characters):

  > Statistik: Unten wechselst du jetzt zwischen Spielen, Turniere und Statistik. In der Statistik siehst du für jedes Profil Average, First 9, Siege, Checkout-Quote, Rekorde und Top-Checkouts, darunter alle Matches. Tippe ein Match an, um jedes Leg Dart für Dart zu sehen, oder lösche es über ⋯. Nach einem Match zeigt die Zusammenfassung jetzt alle Zahlen als Tabelle. Turniere kommen später.

- The update check follows docs/release.md and adds the points of match-storage, "From 0.3.1 to 0.4.0", and Paul's wishes (tasks group 9).

### 11. New strings

Paul approved the Spanish on 2026-12-30, and asked for "%1$s left" in English instead of "Left %1$s". "Match" is "partida" in Spanish (feminine), as since android-portrait-app.

| Key | Deutsch | English | Español |
|---|---|---|---|
| `tab_tournaments` | Turniere | Tournaments | Torneos |
| `tab_stats` | Statistik | Stats | Estadísticas |
| `coming_soon` | Kommt bald | Coming soon | Próximamente |
| `all_matches` | Alle Matches | All matches | Todas las partidas |
| `stats_of` (sheet title) | Statistik von | Stats for | Estadísticas de |
| `change_profile` | Profil wechseln, gewählt: %1$s | Change profile, selected: %1$s | Cambiar perfil, elegido: %1$s |
| `won_of` | %1$d von %2$d | %1$d of %2$d | %1$d de %2$d |
| `wins_label` | Siege | Wins | Victorias |
| `matches_count` (plural) | %1$d Match / %1$d Matches | %1$d match / %1$d matches | %1$d partida / %1$d partidas |
| `legs_won_of` | Legs %1$d von %2$d | Legs %1$d of %2$d | Legs %1$d de %2$d |
| `highest_short` | Höchster | Highest | Más alto |
| `best_match_average` | Bester Match-Avg. | Best match avg. | Mejor promedio |
| `top_checkouts` | Top-Checkouts | Top checkouts | Mejores checkouts |
| `doubles_title` | Quote pro Doppel | Rate per double | % por doble |
| `matches_title` | Matches | Matches | Partidas |
| `no_finished_match` | Noch kein Match beendet | No finished match yet | Aún no hay partidas terminadas |
| `no_matches` | Noch keine Matches | No matches yet | Aún no hay partidas |
| `open` | Offen | Open | Abierta |
| `abandoned` | Abgebrochen | Abandoned | Abandonada |
| `against` | gegen %1$s | vs %1$s | contra %1$s |
| `leg_starts` | %1$s beginnt | %1$s starts | Empieza %1$s |
| `leg_won_in` | %1$s in %2$s | %1$s in %2$s | %1$s en %2$s |
| `remaining` | Rest %1$s | %1$s left | Quedan %1$s |
| `delete_match` | Match löschen | Delete match | Eliminar partida |
| `match_deleted` | Match gelöscht | Match deleted | Partida eliminada |
| `loading` | Wird geladen | Loading | Cargando |

Existing strings are reused: `play_title`, `versus`, `leg_number`, `set_number`, `legs_score`, `sets_score`, `undo` ("Rückgängig"), `more`, `back`, `settings`, `darts_count` and the figure labels. In `leg_won_in` the second value is `darts_count`.

## Risks / Trade-offs

- [The Stats page is slow on Paul's phone with many Matches in a year] → The emulator limit holds with a margin. The phone measurement (decision 9) shows the real time. The cache stays the settled fallback.
- [A tab page's view model lives for the whole activity and holds every Match of a Profile in memory] → 1000 Matches are about 180,000 Darts, a few MB. That is acceptable, and the page reads them only while it is shown.
- [`HorizontalFloatingToolbar` with tab semantics reads differently from a real tab row in TalkBack] → A task checks TalkBack on Paul's phone, and the semantics follow `TabRow`'s own.
- [Deleting while the snackbar is shown and the app is killed leaves the Match] → This is wanted (match-history, "A deletion is written only after the snackbar"): at worst something stays.
- [Dates near midnight on a phone that travelled show the device's present time zone] → This was accepted in docs/domain-decisions.md until a schema 3 stores each Match's time zone.
- [The core's date table differs from what Android itself shows elsewhere on the phone] → It follows the current CLDR exactly, and the same text appears on every phone. Only very old phones show other abbreviations in their own apps.

## Migration Plan

Nothing stored changes; schema version 2 stays. One settings key is added and is simply absent on an updated device. Matches from 0.1.0 to 0.3.1 are replayed like new ones, so they appear in Stats at once. The update check from 0.3.1 to 0.4.0 (tasks group 9) proves it on Paul's phone. Removing the change in a later version would leave one unused settings row.
