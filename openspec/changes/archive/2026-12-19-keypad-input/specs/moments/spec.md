# Spec Delta

## MODIFIED Requirements

### Requirement: Look of Bust, 180 and Leg won

These three Moments SHALL appear over the input area, the board or the Keypad, in portrait and in landscape:

- **Bust:** a pill "Bust" in `error-container` over the top of the input area
- **180:** a scalloped shape in `tertiary-container` with "180" over the middle of the input area
- **Leg won:** a pill "Checkout" in `tertiary` over the top of the input area

They carry no other text.

#### Scenario: Leg won in landscape

- **WHEN** Paul checks out in Leg 1 of a First to 3 Legs Match in landscape
- **THEN** the pill "Checkout" appears over the top of the board, between the two cards

#### Scenario: 180 with the Keypad

- **WHEN** the third Treble 20 of a Visit is entered with the Keypad
- **THEN** the same 180 shape appears over the middle of the Keypad

### Requirement: Moments never block input

While Bust, 180 or Leg won is shown, the board and the Keypad SHALL take taps as usual, also where the Moment covers it. Each of them SHALL disappear about 1 second after it appeared, or at once when the next Dart is accepted, a Dart is undone, or a ring is tapped on the Keypad.

#### Scenario: Tapping through a 180

- **WHEN** the 180 shape covers the Treble 20 and Max taps there for his first Dart
- **THEN** Max's Treble 20 is entered and the shape disappears

#### Scenario: Undo during a Bust

- **WHEN** the Bust pill is shown and Undo is tapped
- **THEN** the Dart is taken back and the pill disappears

#### Scenario: Choosing a ring during a Moment

- **WHEN** the "Checkout" pill covers "Double" on the Keypad and the player taps there
- **THEN** Double is chosen and the pill disappears
