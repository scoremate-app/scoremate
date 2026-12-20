# Spec Delta

## ADDED Requirements

### Requirement: The look is remembered

The device SHALL remember the chosen colour and the chosen brightness, each on its own. A stored value that the app does not know SHALL count as no choice. Without a choice, the colour SHALL be indigo and the brightness dark.

#### Scenario: After a restart

- **WHEN** slate and System are chosen and the app is ended and started again
- **THEN** the app is slate and follows the phone's brightness

#### Scenario: Only the colour was chosen

- **WHEN** green was chosen and the brightness never touched
- **THEN** the app is green and dark

#### Scenario: Unknown value

- **WHEN** the stored colour is one this version does not know, as after a restored backup of a later version
- **THEN** the app is indigo, and the stored brightness still holds

## MODIFIED Requirements

### Requirement: Saved data survives app updates

The stored data SHALL carry a schema version. Every later change to the schema SHALL come with a migration that keeps all existing Profiles and Matches, and the build SHALL verify each migration: its schema, and with stored Profiles and Matches that they are unchanged.

#### Scenario: Update keeps Matches

- **WHEN** the app is updated to a version with a newer schema
- **THEN** every Profile and Match from before is still there and replays to the same state

#### Scenario: From version 1 to version 2

- **WHEN** a database of schema version 1 holds Profiles, a finished Match and a Match open in the middle of a Visit, and the app is updated
- **THEN** every Profile, both Matches with all their Darts and the remembered setup are unchanged, and the open Match can be played on and finished

#### Scenario: From 0.2.0 to 0.3.0

- **WHEN** 0.2.0 holds Profiles and a Match open in the middle of a Visit, and the app is updated to 0.3.0 from Play
- **THEN** the Profiles, the remembered setup and the open Match with all its Darts are unchanged, and the app is indigo and dark

#### Scenario: From a build with the Keypad

- **WHEN** a build with database schema version 2 has remembered Keypad input and an open Match, and the app is updated
- **THEN** the open Match is shown with the Keypad, and the app is indigo and dark
