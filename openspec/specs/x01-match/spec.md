# x01-match Specification

## Purpose

Defines the rules of an X01 Match: how it is set up, how Darts change the score, how Legs, Sets and the Match are won, how Undo works, and how the Match-winning Checkout is confirmed. Every client and the server use these rules unchanged.

## Requirements

### Requirement: Match setup

A Match SHALL be started from a setup that contains:

- the Start score, one of 101, 201, …, 1001
- Legs to win, at least 1
- Sets to win, either absent or at least 1
- an In Rule and an Out Rule, each Straight, Double or Master
- exactly two Sides, each with exactly one Player, whose Player identifiers differ
- the Starter of the first Leg, which must be one of the two Sides

A setup that breaks any of these SHALL be rejected with a reason naming the broken rule, and then no Match exists.

#### Scenario: Valid 501 Double-Out setup

- **WHEN** a Match is started with Start score 501, 3 Legs to win, no Sets, Straight In, Double Out, Sides A and B, and Starter A
- **THEN** the Match is in progress, both Sides have 501 remaining, and Side A's Player is to throw the first Dart of Leg 1

#### Scenario: Invalid Start score

- **WHEN** a Match is started with Start score 500
- **THEN** the setup is rejected with the reason "invalid Start score"

#### Scenario: Same Player on both Sides

- **WHEN** a Match is started with the same Player identifier on Side A and Side B
- **THEN** the setup is rejected with the reason "duplicate Player"

### Requirement: Dart values

A Dart SHALL be one of:

- a Miss, worth 0
- a Single, Double or Treble of a number from 1 to 20, worth once, twice or three times that number
- the Single Bull, worth 25, which counts as a Single
- the Bullseye, worth 50, which counts as a Double

Any other value SHALL be rejected.

#### Scenario: Treble 20

- **WHEN** a Treble 20 is entered
- **THEN** it is worth 60 and counts as a Treble

#### Scenario: Bullseye counts as a Double

- **WHEN** a Bullseye is entered
- **THEN** it is worth 50 and counts as a Double for the In Rule and the Out Rule

#### Scenario: Treble Bull does not exist

- **WHEN** a Treble of the Bull is entered
- **THEN** the Dart is rejected with the reason "invalid Dart"

### Requirement: Darts are entered one at a time by the Side to throw

Each accepted Dart SHALL be credited to the Player whose turn it is, and SHALL belong to that Player's current Visit. A Visit SHALL end after its third Dart, after a Bust, or after a Checkout. After a Visit ends, the turn SHALL pass to the other Side, unless the Leg or the Match has ended.

#### Scenario: Visit of three Darts

- **WHEN** Side A, on 501, throws Treble 20, Treble 20 and Single 20
- **THEN** Side A has 361 remaining and it is Side B's turn

#### Scenario: Miss still counts as a Dart

- **WHEN** Side A throws Single 20, Miss and Miss
- **THEN** the Visit has ended after three Darts, Side A's score dropped by 20, and it is Side B's turn

### Requirement: In Rule

Until a Side meets the In Rule in a Leg, its Darts SHALL score nothing but still count as Darts. Each In Rule SHALL be met by:

- Straight In: any scoring Dart
- Double In: a Double, including the Bullseye
- Master In: a Double or a Treble

The Dart that meets the In Rule SHALL score its full value. Once a Side meets the In Rule, it SHALL stay in for the rest of that Leg.

#### Scenario: Double In not yet met

- **WHEN** with Double In, Side A on 501 throws Single 20, Treble 19 and Double 16
- **THEN** only the Double 16 scores, and Side A has 469 remaining

#### Scenario: Master In met by a Treble

- **WHEN** with Master In, Side A on 501 throws Treble 20 as its first Dart of the Leg
- **THEN** the Dart scores 60 and Side A has 441 remaining

### Requirement: Bust

A Dart SHALL bust its Visit if, after it, the Side's remaining score would be:

- below zero
- exactly zero without the Dart meeting the Out Rule
- a score that can no longer be finished under the Out Rule (for Double Out and Master Out, a remaining score of 1)

On a Bust, the Visit SHALL end at once, and the Side SHALL be restored completely to its state before the Visit: its remaining score, and whether it has met the In Rule. The turn SHALL pass to the other Side.

#### Scenario: Below zero

- **WHEN** Side A on 40 throws Single 20 and then Treble 20
- **THEN** the Visit busts after the second Dart, Side A has 40 remaining, and it is Side B's turn

#### Scenario: Zero without a Double under Double Out

- **WHEN** with Double Out, Side A on 20 throws Single 20
- **THEN** the Visit busts and Side A has 20 remaining

#### Scenario: Left on 1 under Double Out

- **WHEN** with Double Out, Side A on 41 throws Single 20 and then Single 20
- **THEN** the Visit busts after the second Dart and Side A has 41 remaining

#### Scenario: Bust undoes getting in

- **WHEN** with Double In and Double Out, Side A on 101 throws Double 20 (getting in, 61 left) and then Treble 20 (1 left, a Bust)
- **THEN** Side A has 101 remaining and is not in, so a Single 20 in its next Visit scores nothing

#### Scenario: Straight Out allows finishing on 1

- **WHEN** with Straight Out, Side A on 21 throws Single 20
- **THEN** the Visit does not bust and Side A has 1 remaining

### Requirement: Checkout wins the Leg

A Dart that brings a Side's remaining score to exactly zero while meeting the Out Rule SHALL be a Checkout. It ends the Visit and the Leg is won by that Side. Each Out Rule SHALL be met by:

- Straight Out: any Dart
- Double Out: a Double, including the Bullseye
- Master Out: a Double or a Treble

#### Scenario: Double Out Checkout on the Bullseye

- **WHEN** with Double Out, Side A on 50 throws a Bullseye, and this does not win the Match
- **THEN** Side A wins the Leg

#### Scenario: Master Out Checkout on a Treble

- **WHEN** with Master Out, Side A on 57 throws Treble 19, and this does not win the Match
- **THEN** Side A wins the Leg

### Requirement: Legs, Sets and Match result

A Side SHALL win the Match when it reaches Legs to win, if the Match has no Sets. If the Match has Sets:

- a Side SHALL win a Set when it reaches Legs to win within that Set
- the Leg count of both Sides SHALL start again from zero in each new Set
- a Side SHALL win the Match when it reaches Sets to win

Every new Leg SHALL start with both Sides on the Start score and neither Side in.

#### Scenario: Leg won, Match continues

- **WHEN** in a Match of 3 Legs to win without Sets, Side A wins the first Leg
- **THEN** Side A has 1 Leg, Leg 2 starts, and both Sides have the Start score remaining

#### Scenario: Set won

- **WHEN** in a Match of 2 Sets to win with 3 Legs to win per Set, Side A wins its third Leg of Set 1
- **THEN** Side A has 1 Set, Set 2 starts, and both Sides have 0 Legs in Set 2

### Requirement: Throwing order rotates every Leg

The Starter of the first Leg SHALL be the one given in the setup. Each following Leg SHALL be started by the Side that did not start the previous Leg. This rotation SHALL continue across Set boundaries.

#### Scenario: Second Leg

- **WHEN** Side A started Leg 1 and Leg 1 is won by either Side
- **THEN** Side B is the Starter of Leg 2

#### Scenario: Across a Set boundary

- **WHEN** Side A started the last Leg of Set 1
- **THEN** Side B is the Starter of the first Leg of Set 2

### Requirement: Match-winning Checkout awaits confirmation

A Checkout that would win the Match SHALL NOT finish it. Instead, the Match SHALL enter the state *awaiting confirmation*. In that state:

- the Checkout Dart is shown as thrown
- confirming the Checkout SHALL finish the Match with that Side as the winner
- Undo SHALL take back the Checkout Dart and return the Match to the Visit as it was before that Dart
- any further Dart SHALL be rejected with the reason "awaiting confirmation"

#### Scenario: Match-winning Checkout

- **WHEN** Side A, needing one more Leg to win the Match, checks out
- **THEN** the Match is awaiting confirmation, Side A shows 0 remaining, and no winner is set yet

#### Scenario: Confirming finishes the Match

- **WHEN** the Match is awaiting confirmation and the Checkout is confirmed
- **THEN** the Match is finished and Side A is the winner

#### Scenario: Mis-tap is taken back

- **WHEN** the Match is awaiting confirmation after Side A's second Dart of a Visit, and Undo is entered
- **THEN** the Match is in progress, Side A's remaining score and first Dart of the Visit are as before the Checkout Dart, and it is still Side A's turn

#### Scenario: Dart while awaiting confirmation

- **WHEN** the Match is awaiting confirmation and another Dart is entered
- **THEN** the Dart is rejected with the reason "awaiting confirmation" and the state is unchanged

#### Scenario: Leg-winning Checkout needs no confirmation

- **WHEN** a Checkout wins a Leg but not the Match
- **THEN** the next Leg starts immediately, without any confirmation

### Requirement: Undo

Undo SHALL take back the most recently accepted Dart and restore the Match exactly to its state before that Dart. This includes the scores, the turn, the current Visit, and the counts of Legs and Sets won. Undo SHALL be repeatable back across Legs and Sets, down to the first Dart. Undo with no Dart in the Match SHALL be rejected with the reason "nothing to undo".

#### Scenario: Undo inside a Visit

- **WHEN** Side A on 501 throws Treble 20 and then Undo is entered
- **THEN** Side A has 501 remaining and is still to throw the first Dart of the Visit

#### Scenario: Undo a Bust

- **WHEN** Side A's Visit busted on its second Dart and Undo is entered
- **THEN** it is Side A's turn again, with the first Dart of the Visit counted and the second not yet thrown

#### Scenario: Undo across a Leg boundary

- **WHEN** Side A won Leg 1 with a Checkout, Leg 2 has no Darts yet, and Undo is entered
- **THEN** Leg 1 is in progress again, Side A has 0 Legs, and Side A is to throw the Dart that was the Checkout

#### Scenario: Nothing to undo

- **WHEN** no Dart has been thrown in the Match and Undo is entered
- **THEN** Undo is rejected with the reason "nothing to undo"

### Requirement: A finished Match is final

Once a Match is finished, every Dart, Undo and confirmation SHALL be rejected with the reason "Match finished", and the state SHALL NOT change.

#### Scenario: Undo after finishing

- **WHEN** the Match is finished and Undo is entered
- **THEN** Undo is rejected with the reason "Match finished" and Side A stays the winner

### Requirement: Confirmation only when awaiting it

Confirming a Checkout while the Match is not awaiting confirmation SHALL be rejected with the reason "nothing to confirm".

#### Scenario: Confirm during play

- **WHEN** the Match is in progress and a confirmation is entered
- **THEN** it is rejected with the reason "nothing to confirm" and the state is unchanged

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

### Requirement: The intent record is append-only

Every accepted intent, including Undo and confirm Checkout, SHALL be appended to the Match's record of intents. Nothing SHALL ever be removed from or changed in that record. The Darts that count are derived from it: an Undo cancels the most recent Dart that still counts, but the Dart and the Undo both stay in the record.

#### Scenario: Undo is recorded, not deleted

- **WHEN** Side A throws Treble 20 and then Undo is entered
- **THEN** the record holds the Dart followed by the Undo, and no Dart counts in the Match

#### Scenario: Re-throw after Undo

- **WHEN** Side A throws Treble 20, Undo is entered, and Side A throws Single 20
- **THEN** the record holds all three intents in order, and only the Single 20 counts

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
