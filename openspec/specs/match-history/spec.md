# match-history Specification

## Purpose

Defines the Match history of the offline Space: which Matches it lists and in which order, what each row shows, the details of a finished or abandoned Match Dart by Dart, and deleting a Match with a snackbar that can bring it back.

## Requirements

### Requirement: Which Matches and in which order

A Profile's Match history SHALL hold every Match the Profile played, open, finished and abandoned. The history of "Alle Matches" SHALL hold every Match on the device. Both SHALL be ordered by the time a Match was last played, newest first, as the open Matches on Play are.

#### Scenario: Mixed phases

- **WHEN** Paul has an open Match last played today, a finished one from yesterday and an abandoned one from last week
- **THEN** Paul's history lists them in this order

### Requirement: A finished Match's row

A finished Match's row SHALL show the date it was last played (date-formatting), the opponents, then the result and the format, such as "3 : 1 · 501 · First to 3 Legs". The result SHALL count Sets when the Match has Sets, otherwise Legs. On a Profile's page the row SHALL name only the opponents ("gegen Max"), give the Profile's score first, and show the Profile's 3-Dart Average in that Match small at the right.

#### Scenario: On Paul's page

- **WHEN** Paul beat Max 3 : 1 on Sunday 2026-12-20, 501, First to 3 Legs, with an average of 57.12, in German
- **THEN** the row shows "So., 20. Dez.", "gegen Max", "3 : 1 · 501 · First to 3 Legs" and "57,12"

#### Scenario: Lost on Max's page

- **WHEN** the same Match is shown on Max's page
- **THEN** the row shows "gegen Paul" and "1 : 3"

#### Scenario: In "Alle Matches"

- **WHEN** the same Match is shown in "Alle Matches"
- **THEN** the row shows "Paul gegen Max" and "3 : 1", in the order of the Sides, and no average

### Requirement: Guests in the rows

A Guest SHALL be named in the rows by the name typed for it, and without a typed name as "Gast 1" or "Gast 2" by its place in the Match, as on the Match screen.

#### Scenario: Named Guest

- **WHEN** Paul played a Guest named "Onkel Udo"
- **THEN** Paul's row says "gegen Onkel Udo"

### Requirement: An open Match's row

An open Match's row SHALL be marked "Offen" and name both Sides, with the current Leg and the Legs won (and the Set and Sets won when the Match has Sets), as on Play. A tap SHALL resume the Match on the Match screen. It SHALL show no average.

#### Scenario: Resuming from Stats

- **WHEN** the row "Offen · Paul gegen Max · Leg 3 · Legs 1 : 1" is tapped
- **THEN** the Match screen shows that Match as it was left

### Requirement: An abandoned Match's row

An abandoned Match's row SHALL look like a finished Match's row, with "Abgebrochen" before the score at which the Match was stopped, such as "Abgebrochen · 1 : 2 · 301 · First to 3 Legs". On a Profile's page it SHALL show the Profile's 3-Dart Average in that Match, which counts toward no statistics.

#### Scenario: Abandoned at 1 : 2

- **WHEN** Paul abandoned a Match against Gast 1 at 1 : 2 in Legs
- **THEN** the row shows "Abgebrochen · 1 : 2" and Paul's average in that Match

### Requirement: Opening a Match's details

A tap on a finished or abandoned Match's row SHALL open that Match's details. The details SHALL have a back arrow and the ⋯ menu at the top, and no tab bar. Back SHALL return to the screen they were opened from.

#### Scenario: Open and back

- **WHEN** a finished row on Paul's page is tapped and then the back gesture is used
- **THEN** the details are shown, and then Paul's page at the same scroll position

### Requirement: The head of the details

The details SHALL start with both Sides' names ("Paul gegen Max"), the result as a large number without a shape behind it, in Legs, or in Sets when the Match has Sets ("3 : 0"), and one line with the date including the year, the Start score, the format, the In Rule unless it is Straight In, and the Out Rule. An abandoned Match SHALL show "Abgebrochen" with the score at which it was stopped in place of the result.

#### Scenario: Head of a finished Match

- **WHEN** the details of Paul's 3 : 0 against Max on 2026-12-20, 501, First to 3 Legs, Double Out are shown in German
- **THEN** the head shows "Paul gegen Max", "3 : 0" and "So., 20. Dez. 2026 · 501 · First to 3 Legs · Double Out"

### Requirement: The figures in the details

Under the head, the details SHALL show the figures table of the summary for that Match, with the same rows, values, "–" and left-out count rows, and the same reading by screen readers (match-screen). An abandoned Match SHALL show its figures the same way.

#### Scenario: Same as the summary

- **WHEN** a Match's summary showed "64,20" and "48,35" as 3-Dart Averages and no Bed and Breakfast row
- **THEN** its details show the same values and no Bed and Breakfast row

### Requirement: The Legs in the details

Under the figures, the details SHALL list each Leg, under a heading per Set when the Match has Sets. Each Leg SHALL show its number, its Starter and its winner with the Darts the winner needed ("Leg 1 · Paul beginnt · Paul in 14 Darts"). The first Leg SHALL be open and the others closed. A tap on a Leg SHALL open or close it.

#### Scenario: Match with Sets

- **WHEN** the details of a Match with Sets are shown
- **THEN** its Legs are grouped under "Set 1", "Set 2" and so on

#### Scenario: Leg not finished

- **WHEN** the details of an abandoned Match are shown
- **THEN** its last Leg shows its Starter and no winner

### Requirement: The Visits of a Leg

An open Leg SHALL show its Visits in a column per Side, in the order thrown. Each Visit SHALL show its points, the remaining score after it ("Rest 401") and its Darts written as on the Match screen ("T20 20 20"). A busted Visit SHALL show 0 points in `error` and the remaining score from before it.

#### Scenario: Checkout Visit

- **WHEN** Paul checked out 76 with Treble 20 and Double 8
- **THEN** that Visit shows "76", "Rest 0" and "T20 D8"

#### Scenario: Bust

- **WHEN** Max, on 32, busted with Single 20 and Double 8
- **THEN** that Visit shows "0" in `error`, "Rest 32" and "20 D8"

### Requirement: Deleting a Match

The ⋯ menu of a finished or abandoned Match's details SHALL offer "Match löschen". Choosing it SHALL ask nothing: the details close, the Match is gone from every list and every figure, and a snackbar "Match gelöscht" with "Rückgängig" is shown for a few seconds. An open Match SHALL NOT be deletable.

#### Scenario: Delete

- **WHEN** "Match löschen" is chosen in the details of a finished Match opened from Paul's page
- **THEN** Paul's page is shown without that Match, its figures without that Match's Darts, and the snackbar

#### Scenario: Figures of the opponent

- **WHEN** a finished Match between Paul and Max is deleted
- **THEN** it is gone from Max's history and figures too

### Requirement: Undo brings the Match back

"Rückgängig" on the snackbar SHALL bring the Match back unchanged, in every list and every figure, as if it had never been deleted.

#### Scenario: Undo

- **WHEN** a Match was deleted and "Rückgängig" is tapped
- **THEN** the Match is back in its place in the history, and the figures are as before

### Requirement: A deletion is written only after the snackbar

The deletion SHALL be written to the device only once the snackbar is gone: after its time, when it is swiped away, or when the page is left. If the app is ended before that, nothing SHALL be deleted. A new deletion SHALL first write the one before it.

#### Scenario: Ended during the snackbar

- **WHEN** a Match was deleted and Android ends the app while the snackbar is shown
- **THEN** after the next start the Match is still there

#### Scenario: Last Match deleted

- **WHEN** the most recently started Match is deleted and the snackbar is gone
- **THEN** "Wie zuletzt" on Play shows the setup of the Match started before it
