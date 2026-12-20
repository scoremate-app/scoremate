# Spec Delta

## ADDED Requirements

### Requirement: Dots have the light tone in every variant

A Dart's dot SHALL be in the light tone of the chosen colour, which is the `primary` of its dark variant, also when the app is light. It SHALL have a ring in the board's black, so it can be seen on every field.

#### Scenario: Dot in a light variant

- **WHEN** the app is in amber and light, and a Dart is entered on a black field
- **THEN** its dot has the same colour as in amber and dark

#### Scenario: Dot on a cream field

- **WHEN** a Dart is entered on a cream field in any of the eight colour variants
- **THEN** its black ring sets the dot apart from the field

## MODIFIED Requirements

### Requirement: Each Dart is confirmed and marked

Each accepted Dart SHALL be confirmed with exactly one haptic: a light tick, or the haptic of the Moment that the Dart triggers (moments). A tap that enters no Dart SHALL give no haptic. Each accepted Dart SHALL be marked by a dot where it was tapped. The dots of the current Visit SHALL stay until the Visit ends. The dots of a finished Visit SHALL stay dimmed until the next Dart. After an Undo, the dot of the taken-back Dart SHALL disappear.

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
