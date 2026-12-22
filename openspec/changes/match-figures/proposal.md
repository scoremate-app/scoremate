# Proposal

## Why

So far the core computes one figure, the 3-Dart Average, and the summary shows nothing else. Step 4 brings the Stats tab, which needs every figure Paul settled on 2026-12-22 (docs/domain-decisions.md, Statistics and History): per Match for the summary and the Match details, and over all finished Matches for a Profile's page. This change builds the figures first, in the core, so that stats-tab only has to show them, and it puts the same figures into the summary at once.

## What Changes

- **All figures of a Match, per Player, in the core:** 3-Dart Average, First 9 Average, Checkout rate with Checkouts and Checkout attempts, Highest Checkout, Best Leg, Legs won, 180, 140+, 100+ and Bed and Breakfast, and the Checkout rate per Double. Every rule is written down, including the edge cases: Darts before the In Rule, a Bust within the first nine Darts, an undone Dart, a Leg the opponent won.
- **A Profile's figures over its finished Matches, in the core:** Matches played and won, Legs won, the same figures over all Darts together (never a mean of the Matches), the records (best Match Average, Highest Checkout, Best Leg, each with its Match and time), the 5 top Checkouts, the rate per Double, the data for "Entwicklung" (last 20 finished Matches) and for the heatmap (last 300 Darts with a position). Only finished Matches count; Matches against a Guest count. Charts are not drawn in this change: the data waits for stats-charts.
- **Percentages formatted by the core:** "37,50 %" in German and Spanish, "37.50%" in English, as the Unicode CLDR writes them. Missing figures stay absent and show as "–".
- **The summary gets the figures table,** one column per Player, the rows in the settled order, count rows left out when they are 0 for both Players. In portrait the table scrolls with the page and "Revanche" and "Fertig" stay fixed at the bottom; in landscape the table scrolls inside its own panel on the right, with both buttons fixed below it. Sketches: [portrait](https://claude.ai/artifact/8C6vLFEGRV7pPunFS4Wks6#artboard-SummaryTable) and [landscape](https://claude.ai/artifact/8C6vLFEGRV7pPunFS4Wks6#artboard-SummaryTableLandscape).
- **Golden cases show the figures,** so every platform must compute and format them to the same character.
- **A load test:** 1000 generated finished Matches are read from the database and turned into a Profile's figures on the Android 8.0 emulator (API 26), within 1 second. It decides whether the figures need a cache (schema 3); without a failure the schema stays at version 2.
- **No release of its own.** The change ships in 0.4.0 together with stats-tab, which carries the version, the release note and the update check.

**Out of scope:**

- the tab bar, the Stats page, the Match history and the Match details (stats-tab)
- renaming, merging and deleting Profiles (profile-management)
- export and import
- drawing "Entwicklung", the rings and the heatmap (stats-charts), and every filter (stats-filters)
- Hold and Break, Trebleless Visits, Solo Matches
- a change to the database schema, unless the load test fails (then Paul decides first; see design)

## Capabilities

### New Capabilities

- `profile-statistics`: a Profile's figures over its finished Matches: which Matches count, how figures are combined, the records, the top Checkouts, the rate per Double, the data for "Entwicklung" and the heatmap, and how fast they must be ready.

### Modified Capabilities

- `match-statistics`: every figure of a Match per Player, not only the 3-Dart Average.
- `number-formatting`: percentages and whole numbers.
- `match-screen`: the summary shows the figures table, in portrait and in landscape.
- `rules-parity`: the golden cases cover and show the figures.
- `match-storage`: a Profile's finished Matches can be read for its figures, without a schema change.

## Impact

- **Code:**
  - `core`: the replay records what each figure needs; new files for the figures of a Match and of a Profile; percent formatting.
  - `store`: one read of a Profile's finished Matches; a device test with generated Matches.
  - `app`: `MatchViewModel` (the summary's figures), `SummaryScreen` (the table, its scrolling), strings.
  - `androidApp`: unchanged.
- **Stored data:** none changed; schema version 2 stays.
- **Dependencies:** test-only libraries for the device test in `store` (AndroidX Test runner and JUnit extension, Apache-2.0). No runtime library.
- **Permissions:** none added.
- **Strings:** labels of the table rows and "%d Darts" in three languages. Paul reviews the Spanish.
- **Docs:** docs/domain-decisions.md loses the Statistics points that move into the specs.
