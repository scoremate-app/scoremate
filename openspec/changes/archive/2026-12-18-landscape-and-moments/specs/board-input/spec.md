# Spec Delta

## ADDED Requirements

### Requirement: No board without room to aim

The board SHALL be drawn only where its diameter is at least 240 dp. At that size every Single band is about 12 dp wide or more, beside the widened Double and Treble rings. With less room, a short notice SHALL take its place: "Fenster zu klein für die Dartscheibe". The notice takes no Darts.

#### Scenario: Just enough room

- **WHEN** the board zone allows a board of exactly 240 dp
- **THEN** the board is drawn and takes Darts

#### Scenario: Too little room

- **WHEN** the board zone allows only 239 dp
- **THEN** the notice is shown, and tapping it enters nothing

#### Scenario: Every window size

- **WHEN** the board zone has any size from nothing up to a large tablet, at any screen density
- **THEN** either the board or the notice is shown, and the app does not crash

### Requirement: A swipe enters no Dart

Only a tap SHALL enter a Dart. A touch that moves further than the system's limit for a tap, or that the system takes over for a gesture of its own, SHALL enter nothing, not even a Miss, and SHALL give no haptic. This holds everywhere in the board zone, in portrait and in landscape.

#### Scenario: Swiping in the system bars

- **WHEN** the system bars are hidden and a swipe from the top or bottom edge crosses the board
- **THEN** the bars appear, and no Dart is entered

#### Scenario: Swiping the system bars away

- **WHEN** the bars are shown briefly and a swipe over the board zone towards the edge sends them away
- **THEN** no Dart is entered

#### Scenario: Back gesture

- **WHEN** the back gesture starts at the edge of the board zone
- **THEN** no Dart is entered

#### Scenario: Slightly unsteady tap

- **WHEN** a finger moves less than the system's limit for a tap before it is lifted
- **THEN** the Dart is entered as usual

## MODIFIED Requirements

### Requirement: The board is drawn from the core's table

The drawn board SHALL take its segment order and segment boundaries from the core's board data. It is stylised:

- the Double and Treble rings are widened to at least 27 px each
- the Bullseye and the Single Bull are enlarged

Its colours SHALL be real dartboard colours in every theme. The numbers sit on a black ring outside the Double ring.

#### Scenario: Same segments as the rules

- **WHEN** the board is drawn
- **THEN** each drawn segment spans the same directions as the core's boundaries for that number

#### Scenario: Wide rings on a small phone

- **WHEN** the board is drawn at its smallest size, in portrait or landscape
- **THEN** the Double and Treble rings are each at least 27 px wide

### Requirement: Each Dart is confirmed and marked

Each accepted Dart SHALL be confirmed with exactly one haptic: a light tick, or the haptic of the Moment that the Dart triggers (moments). A tap that enters no Dart SHALL give no haptic. Each accepted Dart SHALL be marked by a dot in `primary` where it was tapped. The dots of the current Visit SHALL stay until the Visit ends. The dots of a finished Visit SHALL stay dimmed until the next Dart. After an Undo, the dot of the taken-back Dart SHALL disappear.

#### Scenario: Third Dart

- **WHEN** the third Dart of a Visit is entered
- **THEN** all three dots stay, dimmed, until the next Side's first Dart

#### Scenario: Undo removes the dot

- **WHEN** Undo takes back the second Dart of a Visit
- **THEN** only the first Dart's dot remains

#### Scenario: Ordinary Dart

- **WHEN** a Dart is accepted that triggers no Moment
- **THEN** the phone gives one light tick

#### Scenario: Dart with a Moment

- **WHEN** a Dart busts the Visit
- **THEN** the phone gives the Bust's haptic and no light tick

#### Scenario: Dart not saved

- **WHEN** a Dart cannot be saved and is not entered
- **THEN** the phone gives no haptic

#### Scenario: Dots after rotating

- **WHEN** the phone is rotated during a Visit
- **THEN** each dot is drawn in the same segment and ring as before
