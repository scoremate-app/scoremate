# profile-statistics Specification

## Purpose

Defines a Profile's statistics over its Matches: which Matches count, how their Darts are combined into figures, the records and top Checkouts, the Checkout rate per Double, the data behind the progression chart and the heatmap, and how quickly all of it must be ready.

## Requirements

### Requirement: Only finished Matches count

A Profile's statistics SHALL come only from the finished Matches in which the Profile played. An open Match SHALL count once it is finished; an Abandoned Match SHALL never count. A Match against a Guest SHALL count for the Profile. Within a Match only the Darts of the Profile's own Player SHALL count, as in match-statistics.

#### Scenario: Open and abandoned Matches

- **WHEN** Paul has two finished Matches, one open Match and one Abandoned Match
- **THEN** Paul's statistics come from the two finished Matches only

#### Scenario: Open Match finished later

- **WHEN** the open Match is finished
- **THEN** Paul's statistics come from three Matches

#### Scenario: Against a Guest

- **WHEN** Paul finished a Match against a Guest
- **THEN** that Match counts toward Paul's statistics, and nobody's statistics are kept for the Guest

### Requirement: Matches and Legs

A Profile's statistics SHALL hold the number of Matches played, the number of Matches won, the number of Legs won and the number of Legs played, over all counted Matches. A Match SHALL be won when the Profile's Side won it. A Leg SHALL be played when it was won by any Side.

#### Scenario: Win rate counts

- **WHEN** Paul finished 12 Matches and won 7 of them, winning 29 Legs in all
- **THEN** Paul's statistics hold 12 Matches played, 7 won and 29 Legs won

#### Scenario: Legs played

- **WHEN** Paul won one Match 3 : 1 and lost one 2 : 3
- **THEN** Paul's statistics hold 5 Legs won of 9 Legs played

### Requirement: Figures over all Darts together

The 3-Dart Average, the First 9 Average, the Checkout rate, the Checkout rate per Double and the counts 100+, 140+, 180 and Bed and Breakfast SHALL be computed over the Darts of all counted Matches together, by the rules of match-statistics, and never as the mean of each Match's figure. The Highest Checkout SHALL be the highest of all counted Matches, and Best Leg the fewest Darts of all counted Matches.

#### Scenario: Average over two Matches

- **WHEN** Paul scored 300 points with 6 Darts in one finished Match and 100 points with 12 Darts in another
- **THEN** Paul's 3-Dart Average is 400 × 3 / 18 = 66.666…, not 87.5, the mean of 150 and 25

#### Scenario: Checkout rate over two Matches

- **WHEN** Paul had 1 Checkout from 1 attempt in one Match and 1 from 9 in another
- **THEN** Paul's Checkout rate is 2 / 10, that is 20 %, not the mean of 100 % and 11.11 %

### Requirement: Absent Profile figures

A Profile without a counted Match SHALL have no 3-Dart Average, First 9 Average, Checkout rate, Highest Checkout or Best Leg, and no records; its counts SHALL be zero, and its top Checkouts, list per Double, progression and heatmap data SHALL be empty. The rules of match-statistics for absent figures SHALL apply over all counted Matches together.

#### Scenario: New Profile

- **WHEN** a Profile has only an open Match
- **THEN** it has 0 Matches played, no figures and no records

### Requirement: Records

A Profile's statistics SHALL hold three records, each with the Match it was set in and its time:

- the best 3-Dart Average of a single counted Match, with the time the Match was finished
- the Highest Checkout, with the time of its Checkout Dart
- Best Leg, with the time of the Dart that won that Leg

Between equal values, the record set later SHALL be shown. A record without a value SHALL be absent.

#### Scenario: Best Match Average

- **WHEN** Paul's counted Matches have 3-Dart Averages of 52.10, 61.40 and 58.00
- **THEN** the record is 61.40, with that Match and the time it was finished

#### Scenario: Equal Highest Checkouts

- **WHEN** Paul checked out 121 on 2026-12-01 and again on 2026-12-20, and never more
- **THEN** the Highest Checkout record is 121 from 2026-12-20

### Requirement: Top Checkouts

A Profile's statistics SHALL list its 5 highest Checkout Visits from the counted Matches, highest first, each with its points, its Match and the time of its Checkout Dart. Equal Checkouts SHALL each be listed; between equal ones the newer SHALL come first. With fewer than 5 Checkouts, all of them SHALL be listed.

#### Scenario: Ties and the cut

- **WHEN** Paul's Checkouts are 40, 121 on 2026-12-01, 81, 121 on 2026-12-20, 100, 60 and 36
- **THEN** the list is 121 (2026-12-20), 121 (2026-12-01), 100, 81, 60

### Requirement: Checkout rate per Double over Matches

A Profile's Checkout rate per Double SHALL combine the attempts and hits per Double of all counted Matches played with Double Out, ordered and filtered as in match-statistics. Matches played with Master Out or Straight Out SHALL add nothing to it.

#### Scenario: Mixed Out Rules

- **WHEN** Paul had 3 attempts at Double 16 in a Double Out Match and 4 attempts on 32 in a Master Out Match
- **THEN** Paul's list shows Double 16 with 3 attempts

### Requirement: Progression data

A Profile's statistics SHALL provide one point per counted Match for its last 20 counted Matches, ordered by the time each was finished, oldest first. Each point SHALL hold that Match's 3-Dart Average, First 9 Average and Checkout rate of the Profile's Player. A Match without a Checkout attempt SHALL have no Checkout rate in its point. With fewer than 20 counted Matches, every counted Match SHALL have a point.

#### Scenario: More than 20 Matches

- **WHEN** Paul finished 23 Matches
- **THEN** there are 20 points, from the 4th oldest to the newest Match, oldest first

#### Scenario: Match without an attempt

- **WHEN** in one of these Matches Paul had no Checkout attempt
- **THEN** that point has a 3-Dart Average and a First 9 Average but no Checkout rate

### Requirement: Heatmap data

A Profile's statistics SHALL provide the positions of the Profile's Player's last 300 Darts that have a position, from the counted Matches, newest first. Misses entered beside the board SHALL be included. Darts entered without a position SHALL be left out without taking a place among the 300. Darts taken back by Undo SHALL NOT be included.

#### Scenario: Mixed input

- **WHEN** Paul's newest Darts in finished Matches are 200 Keypad Darts, and before them 500 Board Darts
- **THEN** the heatmap data holds the newest 300 of the Board Darts

#### Scenario: Miss beside the board

- **WHEN** Paul entered a Miss by tapping beside the board
- **THEN** its position is part of the heatmap data

### Requirement: Order of Matches by the time they were finished

Whenever the counted Matches are ordered by time, the time of a Match SHALL be the time of the intent that confirmed its Match-winning Checkout.

#### Scenario: Played across midnight

- **WHEN** Paul started a Match on 2026-12-20 and confirmed its win on 2026-12-21
- **THEN** the Match counts as finished on 2026-12-21

### Requirement: Ready in time without a cache

The statistics of a Profile with 1000 finished Matches of 501, First to 3 Legs, SHALL be read from the device's database and computed in at most 1 second on the Android 8.0 emulator (API 26), as the median of five runs. The figures SHALL be derived from the saved intents, so Matches saved by earlier versions count as soon as this version is installed.

#### Scenario: Load test

- **WHEN** the load test with 1000 generated finished Matches runs on the Android 8.0 emulator
- **THEN** the median of five runs, from reading the database to the finished statistics, is at most 1 second

#### Scenario: Matches from earlier versions

- **WHEN** a version with these statistics is installed over 0.3.1, which saved finished Matches
- **THEN** those Matches count at once, with the figures their Darts give
