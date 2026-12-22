# Spec Delta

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

#### Scenario: From 0.3.0 to 0.3.1

- **WHEN** 0.3.0 holds Profiles, a colour and brightness other than the default, the Keypad, and a Match open in the middle of a Visit, and the app is updated to 0.3.1 from Play
- **THEN** the Profiles, the remembered setup, the colour, the brightness, the Keypad and the open Match with all its Darts and its turn are unchanged, and the app is in the phone's language with System marked
