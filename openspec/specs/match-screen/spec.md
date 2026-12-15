# match-screen Specification

## Purpose

Defines the Match screen in portrait with Board input: what it shows while a Match is played, how Undo, abandoning and the Match-winning Checkout work on it, and the summary with Rematch that follows a finished Match.

## Requirements

### Requirement: Scores of both Sides

The score area at the top SHALL show both Sides in fixed places. The Side to throw is large, on `primary-container`, with its remaining score in `score-xl`. The waiting Side is one row with its remaining score in `score-md`. Each Side shows its Player's name and its Legs won, and its Sets won when the Match has Sets.

#### Scenario: Turn passes

- **WHEN** Paul's Visit ends and it is Max's turn
- **THEN** Max's card grows and takes `primary-container`, Paul's shrinks to one row, and neither changes place

### Requirement: The Visit row

Under the scores, the screen SHALL show three Dart slots, the Visit's total and the round Undo button:

- During a Visit, the slots show its Darts and the total shows its points so far.
- Between the end of a Visit and the next Dart, the slots show the finished Visit's Darts, dimmed, and the total shows its points.
- The total of a busted Visit is shown in `error`.

#### Scenario: Visit in progress

- **WHEN** Paul has thrown Treble 20 and Single 5
- **THEN** the slots show "T20", "5" and an empty slot, and the total is 65

#### Scenario: After a Bust

- **WHEN** Paul's Visit busted on its second Dart and Max has not thrown yet
- **THEN** the slots show Paul's two Darts dimmed, and the total 0 in `error`

### Requirement: Undo

The round Undo button SHALL take back the most recent Dart, across Visits, Legs and Sets, as the core allows. It SHALL be disabled when there is nothing to undo.

#### Scenario: Undo across a Leg

- **WHEN** Paul won Leg 1 and Undo is tapped before Leg 2's first Dart
- **THEN** Leg 1 is back in play, with Paul to throw the Dart that was the Checkout

#### Scenario: Nothing to undo

- **WHEN** a new Match has no Darts
- **THEN** the Undo button is disabled

### Requirement: Checkout route pill

When the core shows a Checkout route for the Side to throw, that Side's card SHALL show it as a pill under the score, in the notation of the route list (for example "T20 T20 Bullseye"). Otherwise no pill is shown.

#### Scenario: On 170

- **WHEN** Paul is to throw on 170 under Double Out
- **THEN** his card shows the pill "T20 T20 Bullseye"

#### Scenario: Not finishable

- **WHEN** Paul is to throw on 169 under Double Out
- **THEN** no pill is shown

### Requirement: A Leg ends without interruption

A Leg-winning Checkout that does not win the Match SHALL start the next Leg at once: Legs won update, both Sides are back on the Start score, and the next Starter is to throw. Nothing has to be confirmed.

#### Scenario: Leg won

- **WHEN** Paul checks out in Leg 1 of a First to 3 Legs Match
- **THEN** the screen shows Leg 2 with Paul on 1 Leg and Max to throw from the Start score

### Requirement: The Match-winning Checkout is confirmed in a dialog

When the core awaits confirmation, a small dialog SHALL open over the input area: "[Player] gewinnt das Match", with "Bestätigen" (filled) and "Rückgängig" (text). "Bestätigen" finishes the Match and opens the summary. "Rückgängig" takes back the Checkout Dart. The board takes no taps while the dialog is open.

#### Scenario: Confirm

- **WHEN** Paul's Dart would win the Match and "Bestätigen" is tapped
- **THEN** the Match is finished and the summary opens

#### Scenario: Mis-tap

- **WHEN** the dialog is open and "Rückgängig" is tapped
- **THEN** the dialog closes and Paul is to throw that Dart again

#### Scenario: Leaving while awaiting confirmation

- **WHEN** the dialog is open and the back gesture is used, and the Match is later resumed
- **THEN** Play is shown, and on resuming the dialog opens again

### Requirement: Abandoning asks once

The ⋯ menu SHALL offer "Match abbrechen". Choosing it SHALL ask for confirmation in a dialog whose destructive button uses `error`. Confirming abandons the Match and returns to Play. Cancelling changes nothing.

#### Scenario: Abandon confirmed

- **WHEN** "Match abbrechen" is chosen and confirmed
- **THEN** the Match is abandoned, Play is shown, and the Match is no longer among the open Matches

#### Scenario: Abandon cancelled

- **WHEN** "Match abbrechen" is chosen and the dialog is cancelled
- **THEN** the Match continues unchanged

### Requirement: Leaving and coming back

The back gesture on the Match screen SHALL return to Play without a dialog. The Match stays open with every Dart saved, and resuming it SHALL show it exactly as it was left.

#### Scenario: Back mid-Visit

- **WHEN** the back gesture is used after Paul's first Dart of a Visit
- **THEN** Play shows the Match as the "Fortsetzen" card, and resuming it shows Paul to throw his second Dart

### Requirement: The screen stays on

While the Match screen is shown, the device's screen SHALL NOT turn off by itself.

#### Scenario: Long Visit

- **WHEN** nobody touches the phone for longer than its screen timeout during a Match
- **THEN** the screen stays on

### Requirement: Summary

After a confirmed Match-winning Checkout, the summary SHALL show:

- the result in a `tertiary-container` shape: Legs, or Sets when the Match has Sets, for example "3 : 1"
- the winner as the headline and the format as a caption
- each Player's 3-Dart Average, formatted by the core for the phone's language, or "–" for a Player without Darts

#### Scenario: German phone

- **WHEN** Paul wins 3 : 1 with a 3-Dart Average of 64.2 on a phone set to German
- **THEN** the summary shows "3 : 1", Paul as the winner and "64,20" for Paul

### Requirement: Leaving the summary

The summary SHALL end with "Revanche" (filled), a caption naming who starts the Rematch, and "Fertig" (text), which returns to Play. The back gesture on the summary SHALL do the same as "Fertig".

#### Scenario: Done

- **WHEN** "Fertig" is tapped
- **THEN** Play is shown and the finished Match is not among the open Matches

### Requirement: Rematch

"Revanche" SHALL start the core's Rematch of the finished Match at once, with the same Players (Guests with the same names) and without any setup, draw or Bull-off. The caption under it SHALL name the Player who starts it.

#### Scenario: Rematch starter

- **WHEN** Paul started the first Leg of the finished Match
- **THEN** the caption says that Max starts, and "Revanche" opens a new Match with Max to throw
