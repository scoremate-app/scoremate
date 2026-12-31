# tab-navigation Specification

## Purpose

Defines the app's three tabs, Spielen, Turniere and Statistik: how they are shown in portrait and in landscape, which screens show them, how back moves between them, the gear on every tab, and the notice on Turniere.

## Requirements

### Requirement: Three tabs

The app SHALL have three tabs in this order: Spielen, Turniere and Statistik ("Play", "Tournaments", "Stats" in English; "Jugar", "Torneos", "Estadísticas" in Spanish). Exactly one tab SHALL be selected, and a tap on another tab SHALL show its page at once. The app SHALL open on Spielen.

#### Scenario: Cold start

- **WHEN** the app is started
- **THEN** Spielen is shown and selected in the tabs

#### Scenario: Switching

- **WHEN** Statistik is tapped on Spielen
- **THEN** the Stats page is shown and Statistik is selected

### Requirement: A floating bar in portrait

In portrait, the tabs SHALL sit in a floating bar at the bottom centre, in front of the page. The selected tab SHALL show a filled icon on a `secondary-container` pill; the others an outlined icon. Each tab SHALL be at least 48 dp high. Every tab page SHALL leave room below its last entry, so that nothing stays hidden behind the bar.

#### Scenario: Scrolled to the end

- **WHEN** the Stats page is scrolled to its end in portrait
- **THEN** the last Match row is fully visible above the bar

#### Scenario: Bar while scrolling

- **WHEN** a tab page is scrolled
- **THEN** the bar stays where it is

### Requirement: Behind the status bar

On every tab page, the space behind the status bar SHALL have the background `surface` as soon as content lies beneath it, so that the clock and the status icons stay readable (Android's edge-to-edge guidance). The page itself SHALL still start below the status bar.

#### Scenario: Scrolled under the clock

- **WHEN** Spielen is scrolled so that its title reaches the top of the screen
- **THEN** the title goes under a strip in `surface` and does not overlap the clock

### Requirement: A rail in landscape

In landscape, the tabs SHALL sit in a collapsed rail at the left edge instead of the bar, with each tab's icon and name. The page SHALL take the space beside the rail. Nothing that can be tapped SHALL sit under a camera cutout.

#### Scenario: Rotating on Stats

- **WHEN** the Stats page is shown in portrait and the phone is turned sideways
- **THEN** the bar is gone, the rail is at the left with Statistik selected, and the page is beside it

### Requirement: Screen readers read the tabs as tabs

A screen reader SHALL read each entry of the bar and of the rail as a tab with its name, whether it is selected, and its position among the three.

#### Scenario: TalkBack on the bar

- **WHEN** TalkBack reaches Turniere while Spielen is selected, with Deutsch as the app's language
- **THEN** it reads Turniere as a tab, not selected, 2 of 3

### Requirement: Only the tab pages show the tabs

Only Spielen, Turniere and the Stats page SHALL show the bar or the rail. Every other screen SHALL show neither: the Match screen, the Setup, the summary, Settings, the licence pages and the Match details.

#### Scenario: Opening a Match

- **WHEN** the "Fortsetzen" card is tapped on Spielen
- **THEN** the Match screen shows no bar and no rail

#### Scenario: Match details

- **WHEN** a finished Match is opened from the Stats page
- **THEN** its details show no bar and no rail, and a back arrow at the top

### Requirement: Back between tabs

The back gesture on Turniere or on the Stats page SHALL show Spielen with Spielen selected. On Spielen it SHALL leave the app as before. Switching tabs SHALL NOT pile up: after any number of switches, one back gesture from Turniere or Statistik leads to Spielen.

#### Scenario: Many switches

- **WHEN** Statistik, Turniere and Statistik are tapped in turn, and then the back gesture is used
- **THEN** Spielen is shown, and the next back gesture leaves the app

### Requirement: Each tab keeps its place

While the app runs, switching to another tab and back SHALL keep a tab page as it was left, including its scroll position and, on Stats, the chosen Profile. After Android ended the app in the background, the selected tab and the screens opened from it SHALL be shown again.

#### Scenario: Back to Stats

- **WHEN** the Stats page is scrolled to the Matches, Spielen is tapped, and then Statistik
- **THEN** the Stats page is still at the Matches

#### Scenario: Ended on Stats

- **WHEN** Match details are open from the Stats page, Android ends the app in the background, and the player returns
- **THEN** the same Match details are shown, and back leads to the Stats page with Statistik selected

### Requirement: The gear on every tab

Every tab page SHALL have the gear at the same place at the right end of its title row, with a spoken name for screen readers. It SHALL scroll away with the title. A tap SHALL open Settings (settings).

#### Scenario: Same place

- **WHEN** Spielen, Turniere and Statistik are shown in turn
- **THEN** the gear is at the same place on each of them

### Requirement: Tournaments are coming soon

Turniere SHALL show its title, the gear and only the notice "Kommt bald" ("Coming soon", "Próximamente"), with no button and nothing that can be tapped besides the gear and the tabs.

#### Scenario: Turniere

- **WHEN** Turniere is tapped
- **THEN** the page shows "Turniere", the gear and "Kommt bald", and nothing else
