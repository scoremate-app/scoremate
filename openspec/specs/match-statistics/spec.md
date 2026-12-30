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

### Requirement: Figures of any Match

Every figure in this spec SHALL be computed from the Darts currently in the Match, the same way whatever its phase: in progress, finished or abandoned. Darts taken back by Undo SHALL NOT count toward any figure.

#### Scenario: Abandoned Match

- **WHEN** a Match is abandoned after Paul has thrown 60, 45 and 100
- **THEN** Paul's figures of that Match are computed from these three Visits, as they would be in a finished Match

### Requirement: First 9 Average per Player

A Player's First 9 Average SHALL be the 3-Dart Average over the Player's first three Visits in each Leg, over all Legs of the Match together. These Visits SHALL count as they do for the 3-Dart Average: a busted Visit adds no points and counts as three Darts, a Checkout Visit counts only the Darts actually thrown, and a Dart thrown before the Side met the In Rule counts as a Dart with no points. A Leg in which the Player threw fewer than three Visits SHALL count with the Visits the Player threw.

#### Scenario: Later Visits do not count

- **WHEN** in Leg 1 Paul's first three Visits score 60, 45 and 100 and his fourth scores 140, and in Leg 2 he throws two Visits of 100 and 81 before Max checks out
- **THEN** Paul's First 9 Average is (205 + 181) × 3 / 15 = 77.2

#### Scenario: Bust within the first nine Darts

- **WHEN** in a 101 Match, a Player's first three Visits of the Leg are 45, a Bust on its second Dart, and 30
- **THEN** the Player's First 9 Average is 75 × 3 / 9 = 25

#### Scenario: Darts before the In Rule

- **WHEN** with Double In, a Player's first three Visits are Single 20, Treble 19 and Double 16, then 60, then 60
- **THEN** the Player's First 9 Average is 152 × 3 / 9 = 50.666…

#### Scenario: Checkout within the first nine Darts

- **WHEN** in a 101 Match with Double Out, a Player throws Treble 19, Single 4 and Miss, then checks out with Double 20
- **THEN** the Player's First 9 Average is 101 × 3 / 4 = 75.75

### Requirement: Checkout attempts

A Dart SHALL be a Checkout attempt when the Side's remaining score right before that Dart is one that a single Dart can finish under the Out Rule. This SHALL be decided Dart by Dart, also within a Visit. A Dart that busts SHALL still count as a Checkout attempt. The attempt SHALL be credited to the Player who threw the Dart.

#### Scenario: Within a Visit

- **WHEN** with Double Out, a Player on 60 throws Single 20 and then Double 20
- **THEN** the Single 20 is no Checkout attempt, and the Double 20 is one, and a Checkout

#### Scenario: Set-up Dart at 50

- **WHEN** with Double Out, a Player on 50 throws Single 10
- **THEN** the Single 10 counts as a Checkout attempt

#### Scenario: Busting attempt

- **WHEN** with Double Out, a Player on 2 throws Single 2
- **THEN** the Visit busts, and the Single 2 counts as a Checkout attempt

#### Scenario: Master Out

- **WHEN** with Master Out, a Player on 36 throws Single 12
- **THEN** the Single 12 counts as a Checkout attempt

#### Scenario: Straight Out score that one Dart cannot finish

- **WHEN** with Straight Out, a Player on 23 throws any Dart
- **THEN** that Dart is no Checkout attempt

### Requirement: Scores one Dart can finish

The scores that a single Dart can finish SHALL be:

- Double Out: even 2 to 40, or 50
- Master Out: even 2 to 40, multiples of 3 up to 60, or 50
- Straight Out: 1 to 20, even up to 40, multiples of 3 up to 60, 25, or 50

#### Scenario: Single Bull under Master Out

- **WHEN** with Master Out, a Player is on 25
- **THEN** the next Dart is no Checkout attempt, because the Single Bull does not finish under Master Out

#### Scenario: Single Bull under Straight Out

- **WHEN** with Straight Out, a Player is on 25
- **THEN** the next Dart is a Checkout attempt

### Requirement: Checkout rate per Player

A Player's Checkouts SHALL be the Player's Checkout Darts, so every Checkout is also a Checkout attempt. The Checkout rate SHALL be Checkouts divided by Checkout attempts, as an exact ratio, and SHALL be reported together with both counts. A Player with no Checkout attempt SHALL have no Checkout rate. A Player with Checkout attempts but no Checkout SHALL have a Checkout rate of zero.

#### Scenario: Rate with its counts

- **WHEN** a Player has 3 Checkouts from 8 Checkout attempts
- **THEN** the Player's Checkout rate is 3 / 8, reported as 37.5 % with 3 and 8

#### Scenario: Attempts without a Checkout

- **WHEN** a Player has 4 Checkout attempts and no Checkout
- **THEN** the Player's Checkout rate is 0, reported with 0 and 4

#### Scenario: No attempt

- **WHEN** a Player has not had a Checkout attempt
- **THEN** the Player has no Checkout rate

### Requirement: Checkout rate per Double

Under Double Out, each Checkout attempt SHALL also count for the Double that the remaining score before the Dart requires: half the remaining score for 2 to 40, the Bullseye for 50. A Checkout SHALL count as a hit for that Double. Under Master Out and Straight Out, attempts SHALL count only toward the overall Checkout rate and toward no Double.

#### Scenario: A missed and a hit Double

- **WHEN** with Double Out, a Player on 40 throws Single 20 and then Double 10
- **THEN** Double 20 has 0 hits of 1 attempt, and Double 10 has 1 hit of 1 attempt

#### Scenario: Master Out

- **WHEN** with Master Out, a Player has 5 Checkout attempts
- **THEN** they count toward the Player's Checkout rate, and the Player's list per Double is empty

### Requirement: Order of the Doubles

The Doubles SHALL be listed by attempts, most first; between equal attempts, the Double worth more points first, so the Bullseye before Double 20. A Double without an attempt SHALL NOT be listed.

#### Scenario: Equal attempts

- **WHEN** with Double Out, a Player on 40 throws Single 20 and then Double 10
- **THEN** the list is Double 20 with 0 of 1, then Double 10 with 1 of 1, and no other Double

#### Scenario: More attempts first

- **WHEN** a Player has 1 attempt at the Bullseye and 3 at Double 16
- **THEN** Double 16 is listed before the Bullseye

### Requirement: Highest Checkout per Player

A Player's Highest Checkout SHALL be the most points scored by any of the Player's Checkout Visits, counting the whole Visit. A Player without a Checkout SHALL have no Highest Checkout.

#### Scenario: Several Checkouts

- **WHEN** a Player's Checkout Visits scored 40, 121 and 81
- **THEN** the Player's Highest Checkout is 121

### Requirement: Best Leg per Player

A Player's Best Leg SHALL be the fewest Darts the Player's Side needed in a Leg of the Match that the Side won. The Darts SHALL be counted as for the 3-Dart Average: a busted Visit as three Darts, the Checkout Visit with the Darts actually thrown, Darts before the In Rule included. A Player whose Side won no Leg SHALL have no Best Leg.

#### Scenario: Only won Legs

- **WHEN** Paul's Side won one Leg in 18 Darts and one in 15 Darts, and lost a Leg in which Paul threw 12 Darts
- **THEN** Paul's Best Leg is 15

#### Scenario: Bust in a won Leg

- **WHEN** Paul wins a Leg with Visits of three Darts, three Darts, a Bust on its first Dart, three Darts, and a Checkout with the second Dart
- **THEN** that Leg counts 14 Darts

### Requirement: Legs won per Player

A Player's Legs won SHALL be the Legs the Player's Side won in the Match, in all Sets together.

#### Scenario: Match with Sets

- **WHEN** Paul's Side won Set 1 by 3 Legs to 2 and lost Set 2 by 1 Leg to 3
- **THEN** Paul has 4 Legs won

### Requirement: Visit counts per Player

Each Player SHALL have the counts of the Player's ended Visits that scored 100 to 139 points (100+), 140 to 179 points (140+) and exactly 180 points (180). A Visit's points SHALL be those it scored: a busted Visit scores 0, and Darts before the In Rule score nothing. A Checkout Visit SHALL count by its points. A Visit still in progress SHALL NOT be counted.

#### Scenario: A Checkout of 121

- **WHEN** a Player checks out with Treble 20, Treble 17 and Double 5
- **THEN** that Visit counts as one 100+

#### Scenario: Bust

- **WHEN** a Player's Visit of Treble 20, Treble 20 and Treble 20 busts
- **THEN** the Visit counts as no 180

### Requirement: Bed and Breakfast per Player

Each Player SHALL have the count of the Player's ended Visits made of exactly Single 20, Single 5 and Single 1, in any order. Such a Visit SHALL be counted by its Darts, also when it busted or was thrown before the Side met the In Rule.

#### Scenario: Any order

- **WHEN** a Player's Visit is Single 1, Single 20 and Single 5
- **THEN** the Player has one Bed and Breakfast

#### Scenario: Not with a Double

- **WHEN** a Player's Visit is Single 20, Double 5 and Single 1
- **THEN** it is no Bed and Breakfast

### Requirement: Absent figures

A figure that has nothing to be computed from SHALL be absent, never zero: the First 9 Average without Darts, the Checkout rate without a Checkout attempt, the Highest Checkout without a Checkout, and Best Leg without a won Leg. Counts SHALL be zero when nothing was counted.

#### Scenario: No Darts yet

- **WHEN** a Player has not thrown in the Match
- **THEN** the Player's 3-Dart Average, First 9 Average, Checkout rate, Highest Checkout and Best Leg are absent, and every count is 0
