# Proposal

## Why

Since match-figures, the core has computed every figure of a Match and of a Profile, but only the summary shows any of it, and a finished Match can never be seen again. Step 4's second change gives the app its three tabs, and with them a place for a Profile's statistics and the Match history. It also carries release 0.4.0 (versionCode 14), which brings match-figures and this change to Play.

## What Changes

- **Tabs:** Spielen · Turniere · Statistik.
  - In portrait they sit in a floating `HorizontalFloatingToolbar` that screen readers announce as tabs ("Tab 2 von 3", selected or not). In landscape they sit in a collapsed `WideNavigationRail` at the left.
  - Only the three tab pages show the bar or the rail. The Match screen, the Setup, the summary, Settings and the Match details show neither.
  - Back from Turniere or Statistik leads to Spielen, and from Spielen it leaves the app.
- **Turniere** shows only "Kommt bald" and nothing else ([TournamentsSoon](https://claude.ai/artifact/8C6vLFEGRV7pPunFS4Wks6#artboard-TournamentsSoon)).
- **The gear** sits at the same place at the top right of every tab and opens Settings. Back from Settings returns to the tab it was opened from.
- **The Stats page**, after variant B ([StatsB](https://claude.ai/artifact/8C6vLFEGRV7pPunFS4Wks6#artboard-StatsB), [StatsLandscape](https://claude.ai/artifact/8C6vLFEGRV7pPunFS4Wks6#artboard-StatsLandscape)), without its charts:
  - **"Paul ▾"** opens a sheet with "Alle Matches" first and then every Profile ([StatsProfileSheet](https://claude.ai/artifact/8C6vLFEGRV7pPunFS4Wks6#artboard-StatsProfileSheet)). The last choice is kept on the device.
  - **The key figures:** 3-Dart Average, First 9 and the win rate ("7 von 12"), with Darts, Matches and Legs under them.
  - **The counts:** 100+, 140+, 180 and "Idioten".
  - **Checkout:** the Checkout rate with its counts, the three records with their dates, and the five top Checkouts.
  - **Quote pro Doppel:** the three Doubles with the most attempts, as rows (Paul's choice; the double ring comes with stats-charts).
  - **The Matches**, below all of that.
  - "Alle Matches" shows only the Match history ([AllMatches](https://claude.ai/artifact/8C6vLFEGRV7pPunFS4Wks6#artboard-AllMatches)).
- **The Match history:**
  - Each row shows the date, the opponents, the result and the format, and the selected Profile's average.
  - An open Match is marked "Offen" and resumes on a tap. An Abandoned one is marked "Abgebrochen".
  - Every other row opens the **Match details**: the figures table and each Leg with its Visits ([MatchDetails](https://claude.ai/artifact/8C6vLFEGRV7pPunFS4Wks6#artboard-MatchDetails)).
- **Deleting a Match** from the ⋯ of its details, with no question. A snackbar "Match gelöscht · Rückgängig" brings it back. The deletion is written only once the snackbar is gone.
- **Loading in the background:** the page shows a loading indicator until its figures are ready. The time is measured on Paul's phone, with 1000 generated Matches and with Paul's own Matches.
- **Back follows where a Match was opened (Paul's choice):** a Match resumed from Stats returns to Stats with the back gesture and with "Fertig", not to Play.
- **Dates formatted by the core (Paul's choice):** with month abbreviations after the Unicode CLDR, such as "So., 20. Dez." in German, "Sun, Dec 20" in English and "dom, 20 dic" in Spanish. The year is added when the date is not in the current year, and in the Match details always.
- **Release 0.4.0** (versionCode 14), with a release note. The update check from 0.3.1 plays a Match to its end, shows the summary's table on Paul's phone for the first time, and checks that older Matches appear in Stats.

**Out of scope:**

- renaming, merging and deleting Profiles, and the ⋯ beside the name (profile-management)
- export and import
- "Entwicklung", the Checkout ring, the double ring and the heatmap (stats-charts)
- every filter (stats-filters)
- a change to the stored data: schema version 2 stays

## Capabilities

### New Capabilities

- `tab-navigation`: the three tabs, the bar in portrait and the rail in landscape, which screens show them, back between tabs, the gear on every tab, and the Tournaments notice.
- `stats-screen`: the Stats page: choosing a Profile or "Alle Matches", the figures, records, top Checkouts and Doubles it shows, empty states, loading, landscape and large text.
- `match-history`: the Match history rows, the Match details with Legs and Visits, and deleting a Match with Undo.
- `date-formatting`: how the core writes a date in German, English and Spanish.

### Modified Capabilities

- `play-screen`: Play now has the tab bar.
- `settings`: the gear is on every tab, and back returns to that tab.
- `match-screen`: back and "Fertig" return to the screen the Match was opened from.
- `match-storage`: the store reads all of a Profile's Matches and every Match in the Space. It deletes a Match, lists Profiles by when they last played, and remembers the choice on Stats. A new update scenario from 0.3.1 to 0.4.0.
- `profile-statistics`: a Profile's statistics also hold the Legs played.
- `android-app`: Stats, the Match details and the Tournaments notice are columns of limited width, like Play.

## Impact

- **Code:**
  - `core`: date formatting, Legs played in `ProfileFigures`, and a public log of a Match's Legs and Visits for the details.
  - `store`: new queries (a Profile's Matches, all Matches, deleting a Match, Profiles by last Match) and a settings key. The load test also covers the history.
  - `app`: tab scaffold, routes, `StatsScreen`/`StatsViewModel`, `MatchDetailsScreen`, `TournamentsScreen`, and the pending deletion. Back from Match and summary changes. New strings.
  - `androidApp`: versionCode 14, versionName 0.4.0, release note.
- **Stored data:** no schema change; one new settings key (no migration).
- **Dependencies:** none new. The tab bar and rail come from material3, which the app already uses.
- **Permissions:** none added.
- **Strings:** tab names, "Kommt bald", Stats labels, history rows, details, snackbar and empty states, weekday and month names in three languages. Paul reviews the Spanish.
- **Docs:** navigation.md (back to the screen a Match was opened from, which screens show the bar), match-screen.md (Back and leaving), and domain-decisions.md (History and Statistics points that move into specs). docs/release.md gets the 0.4.0 row of the update check.
