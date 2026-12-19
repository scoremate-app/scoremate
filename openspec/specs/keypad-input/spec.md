# keypad-input Specification

## Purpose

Defines Keypad input: entering a Dart with buttons for its number and ring instead of tapping the drawn board, quickly and without aiming, and without recording a position.

## Requirements

### Requirement: The keys of the Keypad

The Keypad SHALL show, from top to bottom:

1. the rings Single, Double and Treble as one connected group with exactly one chosen, and the ⋯ menu to their right
2. the numbers 1 to 20 in reading order, in four rows of five
3. 25, Bullseye and Miss, and in landscape the round Undo button to their right

It SHALL fill the width of the input area and sit at its bottom edge.

#### Scenario: Keypad in portrait

- **WHEN** a Match is shown with Keypad input in portrait
- **THEN** the rings, the numbers 1 to 20, 25, Bullseye and Miss are visible without scrolling, and Undo is in the Visit row as with the board

#### Scenario: Undo in landscape

- **WHEN** the input is switched between board and Keypad in landscape
- **THEN** the Undo button stays in the same place

### Requirement: A key enters a Dart

Tapping a number SHALL enter that number in the chosen ring. 25, Bullseye and Miss SHALL enter the Single Bull, the Bullseye and a Miss, whatever ring is chosen. The Dart SHALL be recorded with Keypad input and without a position.

#### Scenario: Single

- **WHEN** a Visit begins and "20" is tapped
- **THEN** a Single 20 is entered, with one tap

#### Scenario: Treble

- **WHEN** "Treble" and then "19" are tapped
- **THEN** a Treble 19 is entered

#### Scenario: Keys without a ring

- **WHEN** "Treble" is chosen and "25" is tapped
- **THEN** a Single Bull worth 25 is entered

#### Scenario: No dot on the board

- **WHEN** a Dart was entered with the Keypad and the input is switched to the board
- **THEN** the Dart is in its slot, and the board shows no dot for it

### Requirement: The ring falls back to Single

Single SHALL be chosen when the Keypad appears, and again after every tap on a number, 25, Bullseye or Miss, and after every Undo. Tapping the chosen ring SHALL keep it. Each key SHALL use the ring that was chosen when it was tapped, however quickly the taps follow each other.

#### Scenario: After a Treble

- **WHEN** "Treble", "20" and "20" are tapped quickly, one after the other
- **THEN** a Treble 20 and a Single 20 are entered, in this order

#### Scenario: After Undo

- **WHEN** "Double" is chosen and Undo is tapped
- **THEN** the last Dart is taken back, and Single is chosen

#### Scenario: Rotating

- **WHEN** "Treble" is chosen and the phone is rotated
- **THEN** "Treble" is still chosen

### Requirement: One haptic per Dart on the Keypad

Each Dart accepted from the Keypad SHALL give exactly one haptic: the same light tick as on the board, or the haptic of the Moment it triggers (moments). Choosing a ring SHALL give none, so a haptic always means that a Dart was entered.

#### Scenario: Treble 20

- **WHEN** "Treble" and "20" are tapped and the Dart triggers no Moment
- **THEN** the phone gives one light tick, with the second tap

#### Scenario: Dart not saved

- **WHEN** a Dart from the Keypad cannot be saved
- **THEN** it is not entered, the phone gives no haptic, and the player is told that it was not saved

### Requirement: A swipe over the Keypad enters no Dart

Only a tap SHALL enter a Dart. A touch that moves further than the system's limit for a tap, leaves its key, or is taken over by the system for a gesture of its own SHALL enter nothing.

#### Scenario: Swiping in the system bars

- **WHEN** the system bars are hidden and a swipe from the top or bottom edge crosses the Keypad
- **THEN** the bars appear, and no Dart is entered

#### Scenario: Back gesture

- **WHEN** the back gesture starts on a key at the edge of the screen
- **THEN** no Dart is entered

### Requirement: No Keypad without room for its keys

Every key and ring SHALL be at least 48 dp wide and high, with 8 dp between number keys. Where there is more room, number keys SHALL grow to at most 64 dp in height. With too little room for 48 dp, a short notice SHALL take the Keypad's place: "Fenster zu klein für das Zahlenfeld". The notice enters no Darts, and the ⋯ menu stays.

#### Scenario: Enough room

- **WHEN** a Match is shown with Keypad input in portrait on a phone of 411 × 914 dp
- **THEN** the number keys are 64 dp high

#### Scenario: Too little room

- **WHEN** the window is made too small for keys of 48 dp
- **THEN** the notice is shown, and "Zur Dartscheibe wechseln" can still be chosen in the ⋯ menu

#### Scenario: Every window size

- **WHEN** the Match screen has any window size
- **THEN** either the whole Keypad or the notice is shown, no key is cut off, and the app does not crash
