# Spec Delta

## ADDED Requirements

### Requirement: Golden cases can show each Player's figures

Besides the 3-Dart Average, the expected outcome of a golden case MAY list every figure of match-statistics for both Players, with the First 9 Average and the Checkout rate formatted in German, English and Spanish. A case that lists figures SHALL list all of them, and an absent figure SHALL be written as absent. The cases that cover the figures SHALL list them.

#### Scenario: Figures can be read

- **WHEN** a golden case that covers a figure is opened
- **THEN** each Player's figures can be read and checked by a person without running code

#### Scenario: Older cases stay as they are

- **WHEN** a golden case written before the figures is run
- **THEN** it passes without figure lines, as before

### Requirement: Golden cases cover the First 9 Average

Besides the rules already listed for golden cases, the golden cases SHALL cover at least:

- a First 9 Average with a Bust within the first nine Darts
- a First 9 Average with Darts before the In Rule
- a First 9 Average in a Leg that ended before the Player's third Visit

#### Scenario: Coverage check for the First 9 Average

- **WHEN** the golden cases are reviewed against this list
- **THEN** each listed item is covered by at least one case

### Requirement: Golden cases cover the Checkouts

Besides the rules already listed for golden cases, the golden cases SHALL cover at least:

- a Checkout attempt within a Visit, after a Dart that left a finishable score
- a busting Checkout attempt, and an undone Dart that would have been one
- Checkout attempts under Master Out and under Straight Out
- a Checkout rate exactly halfway between two rounded percentages
- the attempts and hits per Double, including the Bullseye

#### Scenario: Coverage check for the Checkouts

- **WHEN** the golden cases are reviewed against this list
- **THEN** each listed item is covered by at least one case

### Requirement: Golden cases cover the counts and Best Leg

Besides the rules already listed for golden cases, the golden cases SHALL cover at least:

- a Best Leg with a Bust in the won Leg
- a 180, a 140+, and a 100+ that is a Checkout
- a busted Visit that would have counted as 180, 140+ or 100+
- a Bed and Breakfast in another order, and one before the In Rule

#### Scenario: Coverage check for counts and Best Leg

- **WHEN** the golden cases are reviewed against this list
- **THEN** each listed item is covered by at least one case
