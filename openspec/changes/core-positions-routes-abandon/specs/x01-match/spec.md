# Spec Delta

## ADDED Requirements

### Requirement: A Dart records how it was entered

Every Dart intent SHALL carry its input method: Board input, Keypad input or Camera input.

- A Dart entered with Board or Camera input SHALL carry a position.
- A Dart entered with Keypad input SHALL carry none.

A Dart that breaks this, or whose position is invalid, SHALL be rejected with the reason "invalid position".

#### Scenario: Board input with a position

- **WHEN** a Treble 20 is entered with Board input at the position (0, 1030)
- **THEN** it is accepted, and the record keeps its input method and position

#### Scenario: Keypad input without a position

- **WHEN** a Treble 20 is entered with Keypad input and no position
- **THEN** it is accepted

#### Scenario: Board input without a position

- **WHEN** a Treble 20 is entered with Board input and no position
- **THEN** it is rejected with the reason "invalid position"

#### Scenario: Keypad input with a position

- **WHEN** a Treble 20 is entered with Keypad input at the position (0, 1030)
- **THEN** it is rejected with the reason "invalid position"

### Requirement: A position must give its Dart

A Dart that carries a position SHALL be accepted only if the board's value rule gives exactly that Dart for that position. Otherwise it SHALL be rejected with the reason "position does not match the Dart".

#### Scenario: Matching position

- **WHEN** a Double 20 is entered with Board input at the position (0, 1650)
- **THEN** it is accepted

#### Scenario: Mismatching position

- **WHEN** a Single 20 is entered with Board input at the position (0, 1650), which is in the Double 20
- **THEN** it is rejected with the reason "position does not match the Dart" and the state is unchanged

#### Scenario: Miss beside the board

- **WHEN** a Miss is entered with Board input at the position (2000, 0)
- **THEN** it is accepted

### Requirement: Every intent records when it was entered

Every intent SHALL carry the time it was entered, as whole milliseconds since 1970-01-01 00:00 UTC, supplied by the client. The time SHALL be kept in the record of intents. It SHALL NOT be checked and SHALL NOT change the Match state.

#### Scenario: Time is kept

- **WHEN** a Dart is entered at the time 1796990000000
- **THEN** the record holds that time with the Dart, and the Match state is the same as for any other time

### Requirement: Abandoning a Match

A Match that is in progress or awaiting confirmation SHALL accept an abandon intent. The Match then becomes *abandoned*:

- it has no winner
- its Darts, scores and Legs stay as they were
- no Side is to throw
- no Checkout route is shown

Abandoning a finished Match SHALL be rejected with the reason "Match finished".

#### Scenario: Abandon during play

- **WHEN** a Match is in progress in Leg 2 and the abandon intent is entered
- **THEN** the Match is abandoned, has no winner, and both Sides keep their remaining scores and Legs

#### Scenario: Abandon before the first Dart

- **WHEN** a Match has no Darts and the abandon intent is entered
- **THEN** the Match is abandoned

#### Scenario: Abandon instead of confirming

- **WHEN** the Match is awaiting confirmation and the abandon intent is entered
- **THEN** the Match is abandoned and has no winner

#### Scenario: Finished Match cannot be abandoned

- **WHEN** the Match is finished and the abandon intent is entered
- **THEN** it is rejected with the reason "Match finished"

### Requirement: An abandoned Match is final

Once a Match is abandoned, every further intent (Dart, Undo, confirmation or abandon) SHALL be rejected with the reason "Match abandoned", and the state SHALL NOT change.

#### Scenario: Undo after abandoning

- **WHEN** the Match is abandoned and Undo is entered
- **THEN** Undo is rejected with the reason "Match abandoned"

## MODIFIED Requirements

### Requirement: Match state is derived from accepted intents

The Match SHALL be driven only by intents: start, Dart, Undo, confirm Checkout and abandon. Each intent SHALL be either accepted or rejected with a reason. A rejected intent SHALL leave the state unchanged and SHALL NOT be recorded. Replaying the recorded accepted intents from scratch SHALL always yield exactly the same Match state.

#### Scenario: Replay gives the same state

- **WHEN** a Match is played with Darts, Undos and a confirmed Checkout, and its accepted intents are replayed into a fresh Match
- **THEN** the replayed Match state equals the original state in every detail

#### Scenario: Replay of an abandoned Match

- **WHEN** a Match is played with Darts carrying positions and then abandoned, and its accepted intents are replayed into a fresh Match
- **THEN** the replayed Match is abandoned and equals the original in every detail, including each Dart's input method, position and time

#### Scenario: Rejected intents leave no trace

- **WHEN** an invalid Dart is entered during a Match
- **THEN** it is rejected, the state is unchanged, and the recorded intents are unchanged
