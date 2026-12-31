# stats-screen Specification

## Purpose

Defines the Stats page of the offline Space: choosing a Profile or "Alle Matches", the figures, records, top Checkouts and Doubles shown for a Profile, the Matches below them, what a page without data shows, how it loads, and how it fits landscape and large text.

## Requirements

### Requirement: Which page Stats opens on

Stats SHALL open on the choice last made in its sheet: a Profile or "Alle Matches". Before any choice it SHALL open on the Profile that played most recently, and without any Profile on "Alle Matches". A chosen Profile that no longer exists SHALL count as no choice. The choice SHALL be kept on the device and survive the app being ended.

#### Scenario: First visit

- **WHEN** Stats is opened for the first time, and Max played after Paul
- **THEN** it shows Max's page

#### Scenario: After a choice

- **WHEN** Paul was chosen in the sheet, and the app is ended and started again
- **THEN** Stats opens on Paul's page

#### Scenario: Empty app

- **WHEN** Stats is opened on a device without any Profile
- **THEN** it shows "Alle Matches"

### Requirement: The header

The page SHALL start with the title "Statistik" and the gear in one row, and under it a button with the chosen Profile's initial, its name and ▾, or "Alle Matches" and ▾. Everything on the page SHALL scroll together. A screen reader SHALL read the button as changing the Profile, with the current choice.

#### Scenario: Header on Paul's page

- **WHEN** Paul's page is shown
- **THEN** the title row shows "Statistik" and the gear, and below it "Paul ▾" with "P"

### Requirement: Choosing a Profile

A tap on the button SHALL open a sheet with "Alle Matches" first, then every Profile, the one that played most recently first, and Profiles without a Match last, by name. The current choice SHALL be marked like the chosen Profile in the Setup's player sheet. A tap SHALL show that page and close the sheet. Back or a tap outside SHALL close it without a change.

#### Scenario: Order in the sheet

- **WHEN** Paul last played yesterday, Max today, and Ana has no Match left
- **THEN** the sheet lists Alle Matches, Max, Paul, Ana

#### Scenario: Low window

- **WHEN** the sheet is open in landscape on a phone of 640 × 360 dp
- **THEN** every entry can be reached by scrolling

### Requirement: The key figures

A Profile's page SHALL show the 3-Dart Average, the First 9 Average and the win rate as Matches won of Matches played ("7 von 12" with "Siege" below it). Under them it SHALL show one line with the Darts thrown, the Matches played, and the Legs won of the Legs played ("1026 Darts · 12 Matches · Legs 24 von 41"). All of them SHALL come from profile-statistics.

#### Scenario: Paul's figures

- **WHEN** Paul has 12 finished Matches, won 7, with 24 of 41 Legs and 1026 Darts, an average of 52.84 and a First 9 Average of 61.07, in German
- **THEN** the page shows "52,84", "61,07", "7 von 12" and "1026 Darts · 12 Matches · Legs 24 von 41"

### Requirement: The counts

Under the key figures, a Profile's page SHALL show four tiles: 100+, 140+, 180 and Bed and Breakfast, labelled "Idioten" in German. A count of zero SHALL show "0".

#### Scenario: No 180 yet

- **WHEN** Paul has 31 Visits of 100+, 9 of 140+, no 180 and 5 Bed and Breakfasts
- **THEN** the tiles show 31, 9, 0 and 5

### Requirement: Checkout

A section "Checkout" SHALL show the Checkout rate with Checkouts and attempts under it, such as "27,59 %" and "24 / 87". Then the records: Highest Checkout, Best Leg in Darts and the best Match 3-Dart Average, each with its date. Then the 5 top Checkouts, each with its date (profile-statistics). A tap on a record or a top Checkout SHALL open the details of its Match.

#### Scenario: Records

- **WHEN** Paul's Highest Checkout is 121 from 2026-12-14, his Best Leg 18 Darts and his best Match Average 64.20
- **THEN** the section shows "121" with "14. Dez.", "18 Darts" and "64,20", each with its date

#### Scenario: Tap on a top Checkout

- **WHEN** the top Checkout 100 is tapped
- **THEN** the details of the Match with that Checkout are shown

### Requirement: Doubles

A section "Quote pro Doppel" SHALL show the three Doubles with the most attempts, in the order of match-statistics, each with its Checkout rate and hits of attempts, such as "D16 33,33 % 6 / 18". The Bullseye SHALL be written "Bullseye". Only Matches with Double Out count. Without any attempt at a Double, the section SHALL be left out.

#### Scenario: Three rows

- **WHEN** Paul has 31 attempts at Double 20, 18 at Double 16, 12 at Double 8 and 4 at Double 10
- **THEN** the rows are D20, D16 and D8, in this order

#### Scenario: Only Master Out

- **WHEN** all of Paul's Matches were played with Master Out
- **THEN** the page has no section "Quote pro Doppel"

### Requirement: Figures without a value

A figure without a value SHALL show "–", never 0, on the Stats page as in the summary. A record or a top Checkout that does not exist SHALL be left out.

#### Scenario: Never checked out

- **WHEN** Paul has finished Matches but never had a Checkout attempt
- **THEN** the Checkout rate shows "–", and there is no Highest Checkout and no top Checkout

### Requirement: A Profile without a finished Match

A Profile without a finished Match SHALL show one short sentence instead of the figures, the counts, Checkout and Doubles ("Noch kein Match beendet"). Its Matches SHALL still be listed below.

#### Scenario: Only an open Match

- **WHEN** Ana has one open Match and nothing else
- **THEN** Ana's page shows the sentence and, below it, the open Match

### Requirement: The Matches on a Profile's page

Below everything else, a Profile's page SHALL show the title "Matches" and the Profile's Match history (match-history), with the selected Profile's 3-Dart Average in each finished and abandoned row.

#### Scenario: Paul's Matches

- **WHEN** Paul's page is scrolled to its end
- **THEN** it shows "Matches" and every Match Paul played, the most recently played first

### Requirement: All Matches

"Alle Matches" SHALL show only the title row, the button and the whole Match history of the device, also Matches between two Guests, without figures and without an average in the rows. Without any Match it SHALL show one short sentence ("Noch keine Matches").

#### Scenario: Two Guests

- **WHEN** Gast 1 and Gast 2 finished a Match, and "Alle Matches" is chosen
- **THEN** that Match is in the list as "Gast 1 gegen Gast 2"

### Requirement: Loading in the background

The page SHALL read and compute its content away from the main thread, and the app SHALL stay responsive meanwhile. Until the content is ready, the page SHALL show its header and a loading indicator. Content shown before SHALL stay until the new content is ready, and SHALL be updated after a Match is finished, abandoned, deleted or brought back.

#### Scenario: First opening

- **WHEN** Stats is opened and its content takes longer than a moment
- **THEN** the header and a loading indicator are shown, and the tabs can still be tapped

#### Scenario: After a Match

- **WHEN** Paul finishes a Match and returns to Stats
- **THEN** the page shows figures that include that Match

### Requirement: Ready in time

The content of a Profile's page with 1000 finished Matches of 501, First to 3 Legs SHALL be read from the device's database and computed in at most 1 second on the Android 8.0 emulator (API 26), as the median of five runs: the figures and the rows of its Match history together. "Alle Matches" with the same Matches SHALL meet the same limit.

#### Scenario: Load test of the page

- **WHEN** the load test with 1000 generated finished Matches runs on the Android 8.0 emulator
- **THEN** the median of five runs, from reading the database to the figures and every history row, is at most 1 second, for Paul's page and for "Alle Matches"

### Requirement: Stats in landscape

In landscape, the page SHALL be one centred column of at most 560 dp beside the rail.

#### Scenario: Wide phone

- **WHEN** the Stats page is shown in landscape on a phone of 914 × 411 dp
- **THEN** its content is one column of at most 560 dp, centred in the space beside the rail

### Requirement: Large text on Stats

At the largest font size the page SHALL scroll, and its text MAY wrap. Numbers inside the count tiles SHALL shrink to fit and never be cut off.

#### Scenario: Largest font

- **WHEN** Paul's page is shown at the largest font size on 360 × 640 dp and on 640 × 360 dp
- **THEN** every label and number can be read in full, and a count of 1234 in a tile is shown whole
