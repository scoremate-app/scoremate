# Navigation

## Spaces

The app shows one [Space](../../GLOSSARY.md#identity) at a time: the offline Space on this device, or a server Space. A switcher in the top right, like the account avatar in Google apps, picks it. The rules are in [domain-decisions.md](../domain-decisions.md#spaces-offline-and-servers); in short:

- Every tab shows only the selected Space's content, never mixed.
- Once the switcher exists, its menu holds the [Settings](#settings), which the gear opens until then. Colour and Caller apply to the whole device; logging in and out applies per server; Operator screens appear only for an Operator.
- The app remembers the last Space. An unreachable server shows a notice with a button back to Offline, but never on the Match screen.
- The browser client is a server Space without the switcher.

## Tabs

Three tabs, in a floating bar at the bottom in portrait and a rail at the left in landscape:

| Tab | Holds |
|---|---|
| **Play** (Spielen) | Open Matches, quick start, new Match, Practice games (offline Space only) |
| **Tournaments** (Turniere) | Tournaments of the selected Space. Until Tournaments exist, only a plain notice "Kommt bald" ("Coming soon", "Próximamente"), with no buttons. |
| **Stats** (Statistik) | Figures per Profile (offline) or Account (server), and the Match history. Opens on the last selected Profile. |

There is no drawer and no Profile tab: a Profile's page is its statistics.

- **Portrait:** a floating bar like the one in Google Photos, built from Material 3's `HorizontalFloatingToolbar`. Material 3 meant that component for actions, not for navigation; we use it for the tabs on purpose. Screen readers must still announce it as tabs: each entry is a tab, says whether it is selected, and its position ("tab 2 of 3").
- Below the last entry of every tab's page there is enough room that nothing ends up behind the floating bar.
- **Landscape:** a collapsed `WideNavigationRail` at the left edge instead of the bar, as the Android guidelines recommend for wider windows.
- Only the three tab pages show the bar or the rail. The Match screen, the Setup, the summary, Settings, the licence pages and a Match's details show neither.

## Play

From top to bottom, each part shown only when it has content:

1. **Continue** (Fortsetzen): the most recently played open Match, as a large card. Several Matches can be open; the others follow below it as a compact list, newest first, and are also in the Match history once it exists.
2. **Like last time** (Wie zuletzt): the last Match's Players and format, started with one tap.
3. **New Match** (Neues Match): one page of pre-filled chips ([match-screen.md](match-screen.md#setup)).
4. **Practice games**, in the offline Space only.

The list of recent Matches lives in Stats, not on Play.

In landscape, Play is one centred column of at most 560 dp, like the Setup.

## Stats

One page per Profile, calm and with few cards ([sketch](https://claude.ai/artifact/8C6vLFEGRV7pPunFS4Wks6#artboard-StatsB)). Everything scrolls together:

1. The title "Statistik" and the selected Profile's name with ▾. A tap opens a sheet like the Setup's player sheet, with "Alle Matches" first and then every Profile, most recently played first. A ⋯ to the right of the name offers "Umbenennen", "Zusammenführen" and "Löschen" ([domain-decisions.md](../domain-decisions.md#profiles-and-data)).
2. The key figures: 3-Dart Average, First 9 Average and the win rate ("7 von 12"), with the Darts, Matches and Legs won under them.
3. **Entwicklung**: the progression chart, with chips for 3-Dart Average, First 9 Average and Checkout rate.
4. The counts 100+, 140+, 180 and Bed and Breakfast ("Idioten").
5. **Checkout**: the Checkout rate as a ring, the records (Highest Checkout, Best Leg, best Match 3-Dart Average) and the top Checkouts.
6. **Quote pro Doppel**: the double ring, each Double tinted by its Checkout rate, and the Doubles with the most attempts as rows.
7. **Heatmap**: dots on the real board.
8. **Matches**: the Profile's Match history.

In landscape, Stats, a Match's details and the "Kommt bald" page are one centred column of at most 560 dp beside the rail, like Play and the Setup. The rings, the double ring and the heatmap keep their portrait size; "Entwicklung" grows up to the column's width. Phones get no list-detail layout in landscape, although a large phone is wider than 840 dp there: at about 410 dp high, both panes would show only a few rows. Two panes (`ListDetailPaneScaffold`) are kept for tablets and foldables. The Profile sheet behaves like the Setup's player sheet in low windows.

At large font sizes the Stats pages scroll, so their text may wrap. Only numbers inside fixed shapes (the rings, the double ring and the count tiles) shrink, and they are never cut off. This is checked at the largest font size on 360 × 640 dp and on 640 × 360 dp.

"Alle Matches" shows only the whole Match history, without figures and without the average in its rows, so Matches between two Guests can be found too. Stats opens on the last selected Profile; before any was selected, on the most recently played one; without any Profile, on "Alle Matches". A Profile without a finished Match shows a short sentence instead of its figures, while its Matches list still shows open and abandoned ones.

## Settings

A gear at the top right of every tab page opens Settings directly, without a menu. It scrolls with the title. Every tab has the gear at the same place in its title row, because the Space switcher that later takes its place must be reachable from every tab. Settings is one page with a back arrow, and back returns to the tab page the gear was tapped on:

1. **Colour** (Farbe): four circles, one for each [colour theme](README.md#colour).
2. **Brightness** (Helligkeit): System, Dark or Light.
3. **Language** (Sprache): a small menu with System, Deutsch, English and Español, each language in its own name. System, the default, follows the phone (German, English or Spanish, otherwise English). From Android 13 on the choice is the same as Android's own per-app language, so a choice in either place shows in the other.
4. **Export** (Daten exportieren), from step 4: saves all offline data as a ZIP file through the system's "save as" picker ([domain-decisions.md](../domain-decisions.md#profiles-and-data)).
5. **Licences** (Lizenzen): a page with ScoreMate's own licence and source code, the font, the icons and every library in the app. Each licence opens its full text, also without a network.
6. **Version**.

A tap on a colour, a brightness or a language applies at once, so there is no save button. Switching between Board and Keypad stays in the Match's ⋯ menu.

## Back and leaving

- Back on Tournaments or Stats shows Play; back on Play leaves the app. Switching tabs never piles up: after any number of switches, one back leads to Play.
- The back gesture on the Match screen returns without a dialog to the tab page the Match was opened from: Play, or Stats (in landscape it takes [two swipes](match-screen.md#landscape)). Every Dart is already saved, so the Match is simply open.
- "Fertig" and the back gesture on the summary return to the same tab page. A Rematch returns there too when it is left.
- Abandoning a Match is in the Match screen's ⋯ menu, asks for confirmation, and then returns to the same tab page.

## What exists when

- **Step 2:** Play only, so there is no tab bar and no Space switcher yet. The top right of Play stays empty.
- **Step 3:** the gear at the top right of Play, which opens Settings with colour, brightness, licences and version. Version 0.3.1 adds the language.
- **Step 4:** the tab bar with all three tabs: Play, Tournaments with only its "Kommt bald" notice, and Stats (statistics, Match history, Profile management, export). Version 0.4.0 brings the tabs, the gear on every tab page, and Stats with its figures and the Match history. Version 0.4.1 brings the charts on Stats and their animations. Profile management with the export comes after it, then the import.
- **Later:** Tournaments, Practice games, and the Space switcher with the first online change. It takes the gear's place, and Settings moves into its menu.
