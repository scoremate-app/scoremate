# Spec Delta

## ADDED Requirements

### Requirement: Landscape layout

In landscape, the board zone SHALL be in the middle with one card per Side to its left and right, both always the same size. The first Side is on the left. The ⋯ menu sits at the top right of the board zone and the round Undo button at its bottom right. Neither covers a scoring area of the board. The Match-winning Checkout dialog opens over the board zone.

#### Scenario: Rotating to landscape

- **WHEN** a Match between Paul and Max is open in portrait and the phone is turned sideways
- **THEN** Paul's card is on the left, the board in the middle and Max's card on the right

#### Scenario: Smallest landscape phone

- **WHEN** the Match screen is shown in landscape on a phone of 640 × 360 dp
- **THEN** both cards and a board of at least 240 dp are shown, and no text is cut off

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

When the portrait layout leaves no room for a board of at least 240 dp, both Sides SHALL share one compact row, with both scores in `score-md` and the Side to throw shown by colour only. If that is still not enough, the notice of board-input SHALL replace the board, while the ⋯ menu stays. The Match SHALL NOT change through this and SHALL continue as it was once the window is larger.

#### Scenario: Compact row

- **WHEN** the Match screen is shown on a phone of 360 × 640 dp in portrait
- **THEN** both Sides share one row, and the board is at least 240 dp wide

#### Scenario: Too small for a board

- **WHEN** a Match with two Darts in the current Visit is open and the window is made too small for the board
- **THEN** the notice is shown instead of the board

#### Scenario: Enough room again

- **WHEN** the window is made large again after the notice was shown
- **THEN** the board is back with the same two Darts and dots, and the same Side to throw

### Requirement: The summary in landscape

In landscape, the summary SHALL be shown in two columns: the result, the winner and the format on the left, the averages, "Revanche" with its caption, and "Fertig" on the right. In a window too small for its content, the summary SHALL scroll.

#### Scenario: Match finished in landscape

- **WHEN** a Match is confirmed in landscape
- **THEN** "Revanche" and "Fertig" are visible without scrolling on a phone of 640 × 360 dp or larger

## MODIFIED Requirements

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

### Requirement: The Match-winning Checkout is confirmed in a dialog

When the core awaits confirmation, a small dialog SHALL open over the input area: "[Player] gewinnt das Match", with "Bestätigen" (filled) and "Rückgängig" (text). "Bestätigen" finishes the Match, plays the Match-won Moment (moments) and opens the summary. "Rückgängig" takes back the Checkout Dart. The board takes no taps while the dialog is open.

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
