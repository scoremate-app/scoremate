# match-screen Specification

## Purpose

Defines the Match screen with Board input and Keypad input, in portrait and in landscape: what it shows while a Match is played, how the input is switched, how Undo, abandoning and the Match-winning Checkout work on it, and the summary with Rematch that follows a finished Match.

## Requirements

### Requirement: Scores of both Sides

In portrait, the score area at the top SHALL show both Sides in fixed places. The Side to throw is large, on `primary-container`, with its remaining score in `score-xl`. The waiting Side is one row with its remaining score in `score-md`. Each Side shows its Player's name and its Legs won, and its Sets won when the Match has Sets.

#### Scenario: Turn passes

- **WHEN** Paul's Visit ends and it is Max's turn
- **THEN** Max's card grows and takes `primary-container`, Paul's shrinks to one row, and neither changes place

### Requirement: The Visit row

In portrait, under the scores, the screen SHALL show three Dart slots, the Visit's total and the round Undo button:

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

When the core awaits confirmation, a small dialog SHALL open over the input area: "[Player] gewinnt das Match", with "Bestätigen" (filled) and "Rückgängig" (text). "Bestätigen" finishes the Match, plays the Match-won Moment (moments) and opens the summary. "Rückgängig" takes back the Checkout Dart. Neither the board nor the Keypad takes taps while the dialog is open.

#### Scenario: Confirm

- **WHEN** Paul's Dart would win the Match and "Bestätigen" is tapped
- **THEN** the Match is finished and the Match-won Moment leads into the summary

#### Scenario: Mis-tap

- **WHEN** the dialog is open and "Rückgängig" is tapped
- **THEN** the dialog closes and Paul is to throw that Dart again

#### Scenario: Leaving while awaiting confirmation

- **WHEN** the dialog is open and the back gesture is used, and the Match is later resumed
- **THEN** Play is shown, and on resuming the dialog opens again

#### Scenario: Dialog in a small window

- **WHEN** the dialog is open and the window becomes too small for the board
- **THEN** the dialog stays open, and both buttons can be reached

#### Scenario: Confirming with the Keypad

- **WHEN** the dialog is open over the Keypad and a number key beside it is tapped
- **THEN** no Dart is entered, and the dialog stays open

### Requirement: Abandoning asks once

The ⋯ menu SHALL offer "Match abbrechen". Choosing it SHALL ask for confirmation in a dialog whose destructive button uses `error`. Confirming abandons the Match and returns to the tab page the Match was opened from: Play, or the Stats page. Cancelling changes nothing.

#### Scenario: Abandon confirmed

- **WHEN** "Match abbrechen" is chosen and confirmed
- **THEN** the Match is abandoned, Play is shown, and the Match is no longer among the open Matches

#### Scenario: Abandon cancelled

- **WHEN** "Match abbrechen" is chosen and the dialog is cancelled
- **THEN** the Match continues unchanged

#### Scenario: Abandoned after resuming from Stats

- **WHEN** an open Match was resumed from Paul's page on Stats and is abandoned
- **THEN** Paul's page is shown, with the Match marked "Abgebrochen"

### Requirement: Leaving and coming back

The back gesture on the Match screen SHALL return without a dialog to the tab page the Match was opened from: Play, or the Stats page. The Match stays open with every Dart saved, and resuming it SHALL show it exactly as it was left.

#### Scenario: Back mid-Visit

- **WHEN** the back gesture is used after Paul's first Dart of a Visit
- **THEN** Play shows the Match as the "Fortsetzen" card, and resuming it shows Paul to throw his second Dart

#### Scenario: Back to Stats

- **WHEN** an open Match was resumed from the Stats page and the back gesture is used
- **THEN** the Stats page is shown with Statistik selected, and the Match is still marked "Offen"

### Requirement: The screen stays on

While the Match screen is shown, the device's screen SHALL NOT turn off by itself.

#### Scenario: Long Visit

- **WHEN** nobody touches the phone for longer than its screen timeout during a Match
- **THEN** the screen stays on

### Requirement: Summary

After a confirmed Match-winning Checkout, the summary SHALL show:

- the result in a `tertiary-container` shape: Legs, or Sets when the Match has Sets, for example "3 : 1"
- the winner as the headline and the format as a caption
- a table of the Match's figures (match-statistics), with one column per Player, every number formatted by the core for the app's language (app-language)

#### Scenario: German phone

- **WHEN** Paul wins 3 : 1 with a 3-Dart Average of 64.2 on a phone set to German, with System as the app's language
- **THEN** the summary shows "3 : 1", Paul as the winner and "64,20" for Paul

#### Scenario: German app on an English phone

- **WHEN** Paul wins with a 3-Dart Average of 64.2 on a phone set to English, with Deutsch as the app's language
- **THEN** the summary shows "64,20" for Paul

### Requirement: Leaving the summary

The summary SHALL end with "Revanche" (filled), a caption naming who starts the Rematch, and "Fertig" (text). "Fertig" SHALL return to the tab page the Match was opened from: Play, or the Stats page. The back gesture on the summary SHALL do the same as "Fertig". A Rematch SHALL return to the same tab page as the Match before it.

#### Scenario: Done

- **WHEN** "Fertig" is tapped
- **THEN** Play is shown and the finished Match is not among the open Matches

#### Scenario: Done after resuming from Stats

- **WHEN** a Match resumed from the Stats page is won and "Fertig" is tapped
- **THEN** the Stats page is shown, with the Match among the finished ones and counted in the figures

#### Scenario: Rematch started from Stats

- **WHEN** a Match resumed from the Stats page is won, "Revanche" is tapped, and the back gesture is used on the Rematch
- **THEN** the Stats page is shown

### Requirement: Rematch

"Revanche" SHALL start the core's Rematch of the finished Match at once, with the same Players (Guests with the same names) and without any setup, draw or Bull-off. The caption under it SHALL name the Player who starts it.

#### Scenario: Rematch starter

- **WHEN** Paul started the first Leg of the finished Match
- **THEN** the caption says that Max starts, and "Revanche" opens a new Match with Max to throw

### Requirement: Landscape layout

In landscape, the board or the Keypad SHALL be in the middle with one card per Side to its left and right, both always the same size. The first Side is on the left. The ⋯ menu sits at the top right of this input area and the round Undo button at its bottom right. Neither covers a scoring area of the board or a key. The Match-winning Checkout dialog opens over the input area.

#### Scenario: Rotating to landscape

- **WHEN** a Match between Paul and Max is open in portrait and the phone is turned sideways
- **THEN** Paul's card is on the left, the board in the middle and Max's card on the right

#### Scenario: Smallest landscape phone

- **WHEN** the Match screen is shown in landscape on a phone of 640 × 360 dp
- **THEN** both cards and a board of at least 240 dp are shown, and no text is cut off

#### Scenario: Smallest landscape phone with the Keypad

- **WHEN** the Match screen is shown with Keypad input in landscape on a phone of 640 × 360 dp
- **THEN** both cards and the whole Keypad are shown, with number keys 48 dp high

### Requirement: Scores in landscape

In landscape, each card SHALL show its Side's name, Legs won, Sets won when the Match has Sets, and the remaining score in `score-xl`. The Side to throw is on `primary-container`, and only this colour marks it. Its Checkout route pill sits under the score.

#### Scenario: Turn passes in landscape

- **WHEN** Paul's Visit ends in landscape and it is Max's turn
- **THEN** Max's card takes `primary-container`, Paul's loses it, and neither changes size or place

#### Scenario: Four-digit score

- **WHEN** a Match from 1001 is shown in landscape on a phone of 640 × 360 dp
- **THEN** "1001" is shown in full on one line, smaller than `score-xl` if needed

### Requirement: Each landscape card shows its Side's Visit

In landscape, each card SHALL hold three Dart slots, with the Visit's total at the top right of the card. The total SHALL be in the `title` style with tabular figures, like the name beside it, never in a score style:

- the Side to throw: the Darts and points of its current Visit
- the Side of the last finished Visit, until it throws again: that Visit's Darts, dimmed, and its points, or 0 in `error` after a Bust
- otherwise: empty slots and no total

#### Scenario: Max throws after Paul

- **WHEN** Paul's Visit scored 100 and Max has thrown a Single 20
- **THEN** Max's card shows "20" and the total 20, and Paul's card shows his three Darts dimmed and the total 100

#### Scenario: After a Bust

- **WHEN** Paul's Visit busted and Max has not thrown yet
- **THEN** Paul's card shows the busted Visit's Darts dimmed and 0 in `error`, and Max's card shows empty slots

#### Scenario: Total and remaining score

- **WHEN** Paul has thrown 65 points in his Visit and has 436 left
- **THEN** "65" is as tall as his name (20 px), and "436" is at least 72 px

#### Scenario: The same Side throws again

- **WHEN** Paul wins a Leg and also starts the next one
- **THEN** his card shows the Checkout Visit dimmed until his next Dart

### Requirement: Full height in landscape

While the Match screen shows its landscape layout, the phone's status and navigation bars SHALL be hidden. A swipe from the edge SHALL show them briefly. In portrait and on every other screen they SHALL be visible. Nothing that is shown or can be tapped SHALL sit under a camera cutout.

#### Scenario: Leaving the Match

- **WHEN** the Match screen in landscape is left for Play or the summary
- **THEN** the status and navigation bars are visible again

#### Scenario: Showing and hiding the bars enters nothing

- **WHEN** the hidden bars are swiped in from an edge next to the board, and then swiped away again
- **THEN** no Dart is entered, not even a Miss, and Paul is still to throw the same Dart

#### Scenario: Camera cutout

- **WHEN** the phone's camera cutout is at the left edge in landscape
- **THEN** the left card starts beside it

### Requirement: Small windows

When the portrait layout leaves no room for a board of at least 240 dp, or for a chosen Keypad with keys of 48 dp, both Sides SHALL share one compact row, with both scores in `score-md` and the Side to throw shown by colour only. If that is still not enough, the notice of board-input or keypad-input SHALL take its place, while the ⋯ menu stays. The Match SHALL NOT change through this and SHALL continue as it was once the window is larger.

#### Scenario: Compact row

- **WHEN** the Match screen is shown on a phone of 360 × 640 dp in portrait
- **THEN** both Sides share one row, and the board is at least 240 dp wide

#### Scenario: Too small for a board

- **WHEN** a Match with two Darts in the current Visit is open and the window is made too small for the board
- **THEN** the notice is shown instead of the board

#### Scenario: Enough room again

- **WHEN** the window is made large again after the notice was shown
- **THEN** the board is back with the same two Darts and dots, and the same Side to throw

#### Scenario: Large cards with the Keypad

- **WHEN** the Match screen is shown with Keypad input in portrait on a phone of 411 × 914 dp
- **THEN** the Side to throw has its large card, the waiting Side its row, and the whole Keypad is visible

#### Scenario: Keypad on a small phone

- **WHEN** the Match screen is shown with Keypad input in portrait on a phone of 360 × 640 dp
- **THEN** both Sides share one row, and the whole Keypad is visible

#### Scenario: Room for the board only

- **WHEN** the window has room for the board but not for the Keypad, and Keypad input is chosen
- **THEN** the Keypad's notice is shown until the window is larger or the player switches to the board

### Requirement: The summary in landscape

In landscape, the summary SHALL be shown in two columns: the result, the winner and the format on the left; the figures table, "Revanche" with its caption, and "Fertig" on the right. The table SHALL scroll inside its own panel, while "Revanche", its caption and "Fertig" stay fixed below it.

#### Scenario: Match finished in landscape

- **WHEN** a Match is confirmed in landscape
- **THEN** "Revanche" and "Fertig" are visible without scrolling on a phone of 640 × 360 dp or larger

#### Scenario: All rows in a small landscape window

- **WHEN** the summary with all nine rows is shown in landscape at 640 × 360 dp
- **THEN** every row can be reached by scrolling the table, and "Revanche" and "Fertig" stay where they are

### Requirement: Switching between Board and Keypad input

The ⋯ menu SHALL offer exactly one entry for the input that is not shown: "Zum Zahlenfeld wechseln" or "Zur Dartscheibe wechseln". Choosing it SHALL replace the input at once, at any point of a Match and without a question. The app SHALL NOT switch the input by itself. The Match SHALL NOT change: Darts, scores and the Side to throw stay as they are.

#### Scenario: Switching mid-Visit

- **WHEN** Paul has thrown two Darts on the board and switches to the Keypad
- **THEN** both Darts stay in their slots, and Paul is to throw the third Dart of the same Visit

#### Scenario: Undo across the switch

- **WHEN** a Dart was entered on the board, one with the Keypad, and Undo is tapped twice
- **THEN** both Darts are taken back, the Keypad's first

#### Scenario: Back to the board

- **WHEN** a Visit has a Dart from the board and a Dart from the Keypad, and the input is switched to the board
- **THEN** the board shows the dot of the first Dart only

### Requirement: Large text fits the portrait cards

At every font size of the phone, the large cards in portrait SHALL show the Legs won, and the Sets won when the Match has Sets, in full. The name and this line SHALL shrink to fit the card. The card SHALL NOT grow, so the board or the Keypad keeps its size. At the normal font size the cards SHALL look as before.

#### Scenario: Largest font

- **WHEN** a Match is shown in portrait on a phone of 411 × 914 dp at the largest font size
- **THEN** "Legs 0" can be read in full on both cards, and the board is as large as at the normal font size

#### Scenario: Match with Sets

- **WHEN** a Match with Sets is shown in portrait at the largest font size
- **THEN** "Sets 1 · Legs 0" can be read in full on both cards

### Requirement: Large text fits the Visit

At every font size of the phone, the Visit's total and the text of each Dart SHALL be readable in full in every layout, with either input. They SHALL shrink; the Dart slots SHALL NOT move.

A name on a landscape card SHALL break only between words or after a hyphen, onto at most two lines, and otherwise shrink, down to 9 dp. What is still too long SHALL end in "…".

At the normal font size only a name that used to break inside a word SHALL look different.

#### Scenario: Highest total

- **WHEN** a Visit of three times T20 is shown at the largest font size, in portrait, in the compact layout or in landscape
- **THEN** "180" and all three "T20" can be read in full

#### Scenario: Longest Dart on the narrowest card

- **WHEN** a Visit with Bullseye, Miss and Bullseye is shown at the largest font size on a landscape card of 148 dp
- **THEN** "Bullseye" and "Miss" can be read in full

#### Scenario: Name beside the highest total

- **WHEN** "Max", "Paul" or "Maximilian" has scored 180 and is shown at the largest font size on a landscape card of 148 dp
- **THEN** the name stands in full on one line, smaller than "180" if needed

#### Scenario: Name of two words

- **WHEN** "Anna Lena" is shown in the same place
- **THEN** "Anna" and "Lena" stand below each other, both in full

#### Scenario: A word too long for the card

- **WHEN** one word of a name is wider than the room beside the total even at 9 dp
- **THEN** it ends in "…" on the same line

### Requirement: Rows of the figures table

The summary's table SHALL have one row per figure, in this order: 3-Dart Average, Checkout rate, First 9 Average, Highest Checkout, Best Leg, 180, 140+, 100+, Bed and Breakfast. The labels SHALL be the app's language's words for these figures; in German, Bed and Breakfast is "Idioten".

#### Scenario: All rows

- **WHEN** both Players threw at least one of each count in the Match
- **THEN** the table shows the nine rows in this order

### Requirement: The figures table

In the summary's table, the Checkout rate SHALL be shown as a percentage with Checkouts and Checkout attempts under it, such as "3 / 8", and Best Leg with the word for Darts, such as "14 Darts". A figure without a value SHALL show "–", never 0. A row of the counts 180, 140+, 100+ and Bed and Breakfast SHALL be left out when it is 0 for every Player; the other rows SHALL always be shown.

#### Scenario: Checkout rate and missing figures

- **WHEN** Paul wins 3 : 0 with 3 Checkouts from 8 attempts and a Best Leg of 14 Darts, and Max had 4 attempts and no Checkout, with Deutsch as the app's language
- **THEN** the Checkout rate row shows "37,50 %" with "3 / 8" for Paul and "0,00 %" with "0 / 4" for Max, and the Highest Checkout and Best Leg rows show "–" for Max

#### Scenario: A count row nobody has

- **WHEN** neither Player threw a Bed and Breakfast, and Paul threw one 180
- **THEN** the table has no Bed and Breakfast row, and its 180 row shows "1" for Paul and "0" for Max

#### Scenario: English

- **WHEN** the same Match is shown with English as the app's language
- **THEN** the Checkout rate shows "37.50%" for Paul

### Requirement: The figures table with a screen reader

A screen reader SHALL read each row of the summary's table as one item: the figure's name, then each Player's name with the value.

#### Scenario: TalkBack on the average row

- **WHEN** TalkBack reaches the 3-Dart Average row, with Deutsch as the app's language
- **THEN** it reads "3-Dart-Average, Paul 64,20, Max 48,35" as one item

### Requirement: The summary scrolls in portrait

In portrait, the result, the winner, the format and the table SHALL scroll together, while "Revanche", its caption and "Fertig" stay fixed at the bottom.

#### Scenario: Large text in portrait

- **WHEN** the summary with all nine rows is shown in portrait at 360 dp width with the largest font size
- **THEN** every row can be reached by scrolling and read in full, and "Revanche" and "Fertig" stay visible at the bottom
