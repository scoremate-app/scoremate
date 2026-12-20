# Spec Delta

## ADDED Requirements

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
