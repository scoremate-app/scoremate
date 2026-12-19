# Spec Delta

## ADDED Requirements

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

## MODIFIED Requirements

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
