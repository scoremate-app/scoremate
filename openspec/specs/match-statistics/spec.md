# match-statistics Specification

## Purpose

Defines the statistics derived from the Darts of a Match. Each figure comes only from the Darts the Player threw, and is computed the same way on every client and the server.

## Requirements

### Requirement: 3-Dart Average per Player

A Player's 3-Dart Average SHALL be the points scored divided by the Darts thrown, times three, over all Darts currently in the Match across all Legs and Sets. The value SHALL be exact: a ratio of whole numbers, never an approximation.

#### Scenario: Plain Visits

- **WHEN** a Player has thrown 60, 60 and 20, then 20, 5 and 1
- **THEN** the Player's 3-Dart Average is 166 × 3 / 6 = 83

### Requirement: Which Darts count toward the 3-Dart Average

Darts taken back by Undo SHALL NOT count. A Dart thrown before the Side met the In Rule SHALL count as a Dart with no points. A Visit that ended in a Checkout SHALL count only the Darts actually thrown.

#### Scenario: Checkout with fewer than three Darts

- **WHEN** in a 101 Match, a Player's Darts are a Visit of Treble 17, Miss and Miss, followed by a Checkout Visit of a single Bullseye
- **THEN** the Player's 3-Dart Average is 101 × 3 / 4 = 75.75

#### Scenario: Darts before the In Rule is met

- **WHEN** with Double In, a Player's first Visit is Single 20, Treble 19 and Double 16
- **THEN** the Player's 3-Dart Average is 32 × 3 / 3 = 32

#### Scenario: Undone Dart

- **WHEN** a Player throws Treble 20, it is taken back by Undo, and the Player then throws Single 20
- **THEN** only the Single 20 counts, as one Dart with 20 points

### Requirement: No average without Darts

A Player with no Darts in the Match SHALL have no 3-Dart Average, rather than an average of zero.

#### Scenario: No Darts yet

- **WHEN** a Player has not thrown in the Match
- **THEN** the Player has no 3-Dart Average

### Requirement: Busted Visit counts as three Darts

A busted Visit SHALL add no points and SHALL always count as three Darts toward the 3-Dart Average, however many Darts were thrown before it busted.

#### Scenario: Bust on the first Dart

- **WHEN** a Player has thrown one Visit of 60, 60 and 60, and a second Visit that busted on its first Dart
- **THEN** the Player's 3-Dart Average is 180 × 3 / 6 = 90

### Requirement: Darts belong to the Player who threw them

Each Player's statistics SHALL be computed only from that Player's own Darts.

#### Scenario: Two Players in a Leg

- **WHEN** Side A's Player and Side B's Player have each thrown in a Leg
- **THEN** each Player's 3-Dart Average uses only their own Darts
