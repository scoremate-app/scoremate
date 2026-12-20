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
