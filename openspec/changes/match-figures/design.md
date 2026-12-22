# Design

## Context

- **Core today:** `Match` holds the setup and the intent log; `state` replays the effective Darts through a private `Replay` class (`Replay.kt`). The only figure is `PlayerTally` (points and Darts, so the 3-Dart Average), built in `toState`. `Ratio` is an exact fraction in lowest terms, with `roundedHundredths()`; `NumberFormatting.kt` writes a `Ratio` with two decimals for `Language` DE, EN and ES.
- **Times:** every intent carries `at`, epoch milliseconds from the client. The core keeps it and never checks it.
- **Golden cases:** 23 cases in `GoldenCases.kt`, rendered by `Golden.kt` and compared line by line. Each Side has one line: remaining score, Legs, Sets, in, and the 3-Dart Average in three languages. `commonTest` runs on JVM, Android, JS, Wasm and iOS, so every common test checks parity, not only the golden cases.
- **Store:** schema version 2. `match_sides` maps each Side to a `player_id`; for a Profile `player_id` equals `profile_id`. `matches.phase` is cached from the core and has an index `(phase, last_played_at)`. Loading one Match takes three queries (`byId`, `sidesOf`, `intentsOf`). There is no Android device test anywhere in the project yet; the store's tests run on the JVM with the SQLite JDBC driver.
- **Summary:** `MatchViewModel` builds `Summary` with `SummaryPlayer(name, threeDartAverage)`; `SummaryScreen` shows the averages in one row, and the whole page scrolls, buttons included.
- **Sketches:** [SummaryTable](https://claude.ai/artifact/8C6vLFEGRV7pPunFS4Wks6#artboard-SummaryTable) and [SummaryTableLandscape](https://claude.ai/artifact/8C6vLFEGRV7pPunFS4Wks6#artboard-SummaryTableLandscape). The design rules for the summary are in docs/design/match-screen.md (Summary).

## Goals / Non-Goals

**Goals:**

- One place that knows the rules: every figure comes out of the same replay that decides scores and Busts, so a figure can never disagree with the score.
- Integer arithmetic only (ADR-0003); every rounded number is formatted by the core.
- The figures of a Profile are a pure function of its Matches, so the server can later compute them the same way.

**Non-Goals:**

- Caching figures (only if the load test fails; see decision 7).
- Dates as text: the core gives times in epoch milliseconds; stats-tab shows them as dates.
- Anything about Sides with more than one Player beyond what the rules already say: the setup still allows only 1v1.

## Decisions

### 1. The replay writes a record of every Dart

`Replay` already knows, for each Dart, the remaining score before it, whether the Side is in, the points the Dart scored, and whether its Visit busted or checked out. It gets one more output: a list of `DartRecord`s in order, one per effective Dart, with the Player, the Leg (counted through the whole Match), the Visit's number for that Player in that Leg, the remaining score before the Dart, the points scored, whether it was a Checkout attempt, how the Visit ended (open, three Darts, Bust, Checkout), its input position and its time. A new `MatchFigures` folds these records into `PlayerFigures` for each Player. `Match.figures` is lazy, next to `state`, so the Match screen pays nothing until the summary asks.

`PlayerFigures` holds whole numbers only (points and Darts for both averages, Checkouts and attempts, Visit counts, Highest Checkout, Best Leg, Legs won, attempts and hits per Double), and offers the derived figures as `Ratio?`. A Visit is "ended" for the counts when its record says three Darts, Bust or Checkout.

`MatchState` and `PlayerTally` stay as they are; the 3-Dart Average of `PlayerFigures` must equal `PlayerTally`'s, which a test checks for every golden case.

*Alternatives:*

- *A second pass over the Darts in a new file:* simpler to read, but it would have to repeat the In Rule, the Bust rules and the Leg ends, and the two could drift. Rejected.
- *Figures in `MatchState`:* the state is replayed after every Dart on the Match screen; the figures are needed only on the summary and on Stats. Rejected.

### 2. Which Dart is a Checkout attempt

`OutRule` gets `isFinishableWithOneDart(remaining)`, written from the three lists in the spec (match-statistics, "Scores one Dart can finish"). A test compares each list with all 62 Darts of the board: a score is in the list exactly when some Dart reaches 0 with it and meets the Out Rule. Under Double Out, the Double an attempt counts for is `remaining / 2` for 2 to 40, and the Bullseye for 50.

Sources: (1) the PDC publishes no single formula, but its analyses count Checkout attempts as darts at a double and break them down by the Double aimed at ([best double hitters on every segment](https://www.pdc.tv/node/18549), [three darts at a double](https://www.pdc.tv/node/17923)); (2) DartCounter counts Checkout attempts automatically from the remaining score ([DartCounter statistics](https://dartcounter.net/darts-manual/dartcounter-statistics)). A set-up Dart at 50 therefore counts, as Paul accepted (match-statistics, "Set-up Dart at 50").

### 3. A Profile's figures are a function of its Matches

`ProfileFigures.of(matches: List<PlayedMatch>)`, with `PlayedMatch(id, match, playerId)`. The core itself keeps only finished Matches, so the rule "only finished Matches count" is tested in the core, not left to the store. It adds the whole numbers of each Match's `PlayerFigures` (decision 1), and derives the averages and rates from the sums, which makes "never the mean of Matches" hold by construction.

- **Finish time:** the `at` of the Match's `ConfirmCheckout`. Matches with the same finish time are ordered by id, so the result never depends on the order the store passes them in.
- **Records and top Checkouts:** each Checkout Visit is kept with its points, Match id and the `at` of its Checkout Dart; Best Leg with the `at` of the Leg's winning Dart; the best Match Average with the finish time. Ties go to the later one (spec). The Match Average record compares exact `Ratio`s by cross-multiplication, never by rounded text.
- **Progression:** the last 20 Matches by finish time, oldest first; each point holds that Match's three figures as `Ratio?`.
- **Heatmap:** the positions of the effective Board and Camera Darts of the Profile's Player, newest first, cut at 300.

### 4. Percentages

`Ratio.formatPercent(language)` multiplies the numerator by 100 and goes through the existing `roundedHundredths()`, then appends the sign: `"\u00A0%"` for DE and ES, `"%"` for EN. `Language` gets a `percentSuffix` next to `decimalSeparator`.

Source: (2) Unicode CLDR percent patterns: `#,##0 %` with U+00A0 for de and es, `#,##0%` for en. Checked on 2026-12-22 with the JDK's CLDR data: `NumberFormat.getPercentInstance` gives `37,50<U+00A0>%` for de and es, `37.50%` for en ([CLDR: number and currency patterns](https://cldr.unicode.org/translation/number-currency-formats/number-and-currency-patterns)). The no-break space keeps "%" from wrapping onto a line of its own in the narrow table.

### 5. Golden cases get optional figure lines

After the Side lines, a case may add one line per Player:

```
a figures | f9 de 50,67 en 50.67 es 50,67 | co 3/8 de 37,50 % en 37.50% es 37,50 % | hc 121 | bl 14 | legs 3 | 100 2 | 140 1 | 180 0 | bnb 0 | doubles D20 1/3 D10 1/1 DB 0/1
```

An absent figure is `-`. If a case has no figure lines, they are not rendered, so the 23 existing cases stay as they are (rules-parity). New cases cover the lists of rules-parity; each expected line is worked out by hand first, as before.

Profile figures are tested in plain common tests, which also run on every target.

### 6. The store reads a Profile's finished Matches with one intents query per Match

New queries in `Match.sq`, using what is there: `finishedOf(profileId)` (matches joined with `match_sides` on `profile_id`, `phase = 'finished'`) and `sidesOfFinished(profileId)`. The intents come from the existing `intentsOf(matchId)`, one query per Match. `MatchStore.finishedMatchesOf(profileId)` groups the Sides in Kotlin and rebuilds each Match with `Match.restore`.

The plan was three queries in all, with an `intentsOfFinished(profileId)` for every intent at once. The first load test measured it on API 26: reading the one large result (about 183,000 rows) took about 1.9 s, because Android reads a result far larger than its cursor window in pieces and starts each piece again from the top. 1000 small queries took about 0.6 s. Batches of 25 to 200 Matches per query (`IN ?`) were slower than one per Match (0.65 to 1.6 s), so they are not used.

`Match.restore(setup, intents)` is a new core function for the store. It replays all intents in one pass and refuses an intent with the same reason `apply` would, giving its index. Rebuilding with `apply` per intent replays the whole Match for each one, which took about 1.9 s for 1000 Matches. `RestoreTest` compares `restore` with `apply` on every golden case and on 400 random intent sequences.

No index and no new table: either would change the schema (decision 7). The primary key `(match_id, seq)` already serves `intentsOf`.

### 7. The load test, and what happens if it fails

A device test in `store` (`androidDeviceTest`, with the AndroidX Test runner and the JUnit extension, test-only, Apache-2.0) on the Android 8.0 emulator (API 26, the app's `minSdk`):

- **Data:** 1000 finished Matches of 501, First to 3 Legs, Straight In, Double Out, Paul against a Guest, from a seeded generator in the test sources (Visits around a 3-Dart Average of 60, Checkouts at 40 % per attempt; Board input with positions in half of the Matches). Written in one transaction before measuring; writing is not measured.
- **Measured:** from `finishedMatchesOf` to the finished `ProfileFigures`, five runs in a row, no warm-up, median against 1 second. All five times are written into the task.

The limit of 1 second is (3), my own choice, based on Jakob Nielsen's limit at which a person's flow of thought stays uninterrupted ([NN/g: the 3 response time limits](https://www.nngroup.com/videos/3-response-time-limits-interaction-design/)). The emulator runs on a desktop processor, so a real old phone is slower; stats-tab therefore also checks the Stats page on Paul's phone.

**If the median is over 1 second:** first find where the time goes (reading, replay or figures) and fix what does not need a schema change. If it is still over, the work stops at that task and Paul decides. The fallback already settled is a cache of each Match's figures per Player (ADR-0004), as schema 3 with a migration test on real version 2 data, and in the same migration each Match's time zone (docs/domain-decisions.md, Profiles and data).

**Measured (task 3.3):** the first run had a median of 3962.6 ms: about 1.9 s reading, 1.9 s replay, 0.1 to 0.2 s for the Match figures and under 0.1 s for the Profile's figures. Both fixes in decision 6 need no schema change; with them the median is 842.9 ms.

*Alternative:* measure in the app with a debug-only button. Rejected: not repeatable, and nobody would run it again after a change to the core.

### 8. The summary's table

- **Data:** `SummaryPlayer` is replaced by `PlayerFigures` per Player; the view model builds `SummaryRow`s (label, a value and an optional detail per Player), leaving out count rows that are 0 for both. Formatting happens in the view model through the core's functions (`Summary.rows(language)`, as the language comes from the screen), with `"–"` for absent values, so the screen only lays out text and the labels.
- **Portrait:** a `Column` with a scrolling part (badge, winner, format, table) of `weight(1f)` and the fixed buttons below. The badge keeps reporting its place to the Match-won Moment (`onBadgePlaced`), also when the page has been scrolled before it shrinks in.
- **Landscape:** the left column as today (it scrolls on its own if the window is too low for it); on the right the table in a `Surface` of `weight(1f)` with its own `verticalScroll`, then the buttons. This keeps both buttons visible at 640 × 360 dp.
- **Rows:** the grid of the sketch: Player A at the left, the label in the middle, Player B at the right, values in `titleLarge` with tabular figures, the detail ("3 / 8") in `bodySmall` under the value. Values that do not fit shrink down to 12 sp, as the averages do today; a number never breaks, "14 Darts" may take a second line. The middle column is the sketch's 1.3 share, or wider when the longest word of a name needs it, so no name breaks mid-word. If a value would then get less than 56 dp, as with the largest font size at 360 dp width, every row puts its name above the two values instead. Each row is one semantics node (`clearAndSetSemantics`) with a content description built from the label and both values (match-screen, "The figures table with a screen reader"); a value with a detail is read with it, as "37,50 % 3 / 8".
- **Strings** (new; Spanish for Paul to review):

| Key | Deutsch | English | Español |
|---|---|---|---|
| `checkout_rate` | Checkout-Quote | Checkout rate | % de checkout |
| `first_nine_average` | First 9 | First 9 average | Promedio primeros 9 |
| `highest_checkout` | Höchster Checkout | Highest checkout | Checkout más alto |
| `best_leg` | Best Leg | Best leg | Mejor leg |
| `bed_and_breakfast` | Idioten | Bed and breakfast | Bed and Breakfast |
| `darts_count` (plural) | %1$d Darts | %1$d darts | %1$d dardos |
| `figure_row_description` | %1$s, %2$s %3$s, %4$s %5$s | same | same |

`three_dart_average` exists. "180", "140+" and "100+" are written the same in every language and are no strings. The detail "3 / 8" is built from two whole numbers formatted by the core (number-formatting, "Whole numbers").

## Risks / Trade-offs

- [The load test passes on the emulator but Stats feels slow on an old phone] → stats-tab loads on a background thread with a loading state, and checks on Paul's phone; a cache stays the fallback.
- [Bed and Breakfast counted in a busted Visit or before the In Rule surprises someone] → written in the spec with scenarios; the joke is about where the Darts landed, not what they scored.
- [Golden figure lines are long and tiring to work out by hand] → only the cases that cover figures carry them, with a comment line saying what each case checks.
- [Times come from the client and can be wrong, such as a phone clock set back] → they only order Matches and label records; a wrong time puts a Match in the wrong place but changes no figure.
- [Two Matches finished in the same millisecond] → ordered by id (decision 3), so the result is stable.

## Migration Plan

Nothing stored changes; schema version 2 stays. Matches saved by 0.1.0 to 0.3.1 are replayed like new ones, so their figures appear at once. Undoing the change in a later version removes only code. The update check from 0.3.1 belongs to the 0.4.0 release in stats-tab.
