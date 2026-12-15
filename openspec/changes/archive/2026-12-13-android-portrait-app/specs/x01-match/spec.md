# Spec Delta

## ADDED Requirements

### Requirement: Rematch setup

A finished Match SHALL give the setup of its Rematch:

- the same Start score, Legs to win, Sets to win, In Rule and Out Rule
- the same Sides with the same Players, in the same order
- as Starter, the Side that follows the previous Match's first-Leg Starter in that order (with two Sides, the other Side)

A Match that is not finished SHALL give no Rematch, and the request SHALL be rejected with the reason "Match not finished".

#### Scenario: The other Side starts the Rematch

- **WHEN** a Match of 501, 3 Legs to win, Double Out between Sides A and B with Starter A is finished, and its Rematch setup is asked
- **THEN** the setup is 501, 3 Legs to win, Double Out, Sides A and B with the same Players, and Starter B

#### Scenario: Rematch of a Rematch

- **WHEN** the Rematch above (Starter B) is finished and its Rematch setup is asked
- **THEN** its Starter is A

#### Scenario: The winner does not matter

- **WHEN** a Match with Starter A is won by Side B and its Rematch setup is asked
- **THEN** its Starter is B, because B follows A, whoever won

#### Scenario: No Rematch before the end

- **WHEN** the Rematch setup of a Match that is in progress, awaiting confirmation or abandoned is asked
- **THEN** it is rejected with the reason "Match not finished"

### Requirement: The state shows the last finished Visit

The Match state SHALL show the most recently finished Visit that still counts: its Side, its Darts, the points it scored, and whether it busted. A Visit is finished when it ended after its third Dart, a Bust or a Checkout. A Match-winning Checkout awaiting confirmation is still the current Visit. Before any Visit has finished, the state SHALL show none.

#### Scenario: After a full Visit

- **WHEN** Side A on 501 throws Treble 20, Treble 20 and Single 20
- **THEN** the last Visit is Side A's, with those three Darts, 140 points, not busted, and the current Visit is empty

#### Scenario: After a Bust

- **WHEN** Side A on 40 throws Single 20 and then Treble 20
- **THEN** the last Visit is Side A's, with those two Darts, 0 points, busted

#### Scenario: After a Leg-winning Checkout

- **WHEN** Side A wins Leg 1 with Single 10 and Double 20, and the Match continues
- **THEN** the last Visit is Side A's, with those two Darts, 50 points, not busted

#### Scenario: Undo reopens the Visit

- **WHEN** Side A's third Dart ended its Visit and Undo is entered
- **THEN** that Visit is current again with its first two Darts, and the last Visit is the one finished before it, or none

#### Scenario: Nothing finished yet

- **WHEN** no Visit of the Match has finished
- **THEN** the state shows no last Visit

### Requirement: The state shows the points of the current Visit

The Match state SHALL show the points the current Visit has scored so far. Darts thrown before the Side met the In Rule SHALL add nothing.

#### Scenario: Two Darts in

- **WHEN** Side A on 501 throws Treble 20 and Single 5
- **THEN** the current Visit has scored 65 points

#### Scenario: Not in yet

- **WHEN** with Double In, Side A on 501 throws Single 20 and then Double 16
- **THEN** the current Visit has scored 32 points
