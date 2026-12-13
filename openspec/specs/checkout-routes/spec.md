# checkout-routes Specification

## Purpose

Defines which Checkout route the Side to throw is shown, and when one is shown at all, so every client suggests the same way to finish from the same fixed list.

## Requirements

### Requirement: One fixed list of routes

For each Out Rule, remaining score and number of Darts left (1, 2 or 3), there SHALL be at most one Checkout route: a sequence of Darts that finishes the score under that Out Rule within that many Darts. The routes SHALL be exactly those in the reviewed list [docs/checkout-routes.md](../../../docs/checkout-routes.md), which is their source. A route never contains a Miss.

#### Scenario: The classic maximum

- **WHEN** the route for Double Out, 170 remaining, 3 Darts left is asked
- **THEN** it is Treble 20, Treble 20, Bullseye

#### Scenario: Master Out maximum

- **WHEN** the route for Master Out, 180 remaining, 3 Darts left is asked
- **THEN** it is Treble 20, Treble 20, Treble 20

#### Scenario: Fewer Darts left changes the route

- **WHEN** the route for Double Out, 101 remaining, 2 Darts left is asked
- **THEN** it is Treble 17, Bullseye

#### Scenario: One Dart on 50

- **WHEN** the route for Double Out, 50 remaining, 1 Dart left is asked
- **THEN** it is the Bullseye

### Requirement: No jumps within a Visit

For every route of more than one Dart, the route for the score left after its first Dart, with one Dart fewer, SHALL be the rest of that route, under the same Out Rule. A player who hits the planned Dart then sees the same plan, one Dart shorter.

#### Scenario: Route continues after the planned Dart

- **WHEN** with Double Out the route for 127 remaining, 3 Darts left is Treble 20, Treble 17, Double 8, and the route for 67 remaining, 2 Darts left is asked
- **THEN** it is Treble 17, Double 8

#### Scenario: Every route continues

- **WHEN** for every Out Rule, every route of more than one Dart is compared with the route for the score left after its first Dart, with one Dart fewer
- **THEN** each of those routes is the rest of the longer route

### Requirement: No route when the score cannot be finished

There SHALL be no route when the remaining score cannot be finished under the Out Rule with the Darts left.

#### Scenario: Bogey number

- **WHEN** the route for Double Out, 169 remaining, 3 Darts left is asked
- **THEN** there is none

#### Scenario: Not enough Darts

- **WHEN** the route for Double Out, 170 remaining, 2 Darts left is asked
- **THEN** there is none

### Requirement: The Side to throw sees its route

While a Match is in progress, its state SHALL show a route for the Side to throw only when both hold:

- the Side has met the In Rule in the current Leg
- the list has a route for the Out Rule, the Side's remaining score and the Darts left in its Visit

Otherwise the state SHALL show no route. No route SHALL be shown while the Match is awaiting confirmation, finished or abandoned.

#### Scenario: Route updates within a Visit

- **WHEN** with Double Out, Side A on 170 throws Treble 20
- **THEN** the state shows the route Treble 20, Bullseye for the 110 left with 2 Darts

#### Scenario: Not in yet

- **WHEN** with Start score 101, Double In and Double Out, Side A has not met the In Rule yet and so still has 101 remaining
- **THEN** the state shows no route, although the list has one for 101

#### Scenario: Out of range

- **WHEN** Side A is to throw on 501
- **THEN** the state shows no route
