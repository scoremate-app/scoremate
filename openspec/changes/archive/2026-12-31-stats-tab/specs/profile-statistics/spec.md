# Spec Delta

## MODIFIED Requirements

### Requirement: Matches and Legs

A Profile's statistics SHALL hold the number of Matches played, the number of Matches won, the number of Legs won and the number of Legs played, over all counted Matches. A Match SHALL be won when the Profile's Side won it. A Leg SHALL be played when it was won by any Side.

#### Scenario: Win rate counts

- **WHEN** Paul finished 12 Matches and won 7 of them, winning 29 Legs in all
- **THEN** Paul's statistics hold 12 Matches played, 7 won and 29 Legs won

#### Scenario: Legs played

- **WHEN** Paul won one Match 3 : 1 and lost one 2 : 3
- **THEN** Paul's statistics hold 5 Legs won of 9 Legs played
