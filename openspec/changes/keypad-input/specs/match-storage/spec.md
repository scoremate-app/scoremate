# Spec Delta

## ADDED Requirements

### Requirement: The input method is remembered

The device SHALL remember whether Board or Keypad input was used last. A switch SHALL be saved at once, not only with the next Dart. The remembered input SHALL apply to every Match on the device, new or resumed. Before the first switch it SHALL be Board input.

#### Scenario: First start

- **WHEN** a Match is opened on a device where the input was never switched
- **THEN** the board is shown

#### Scenario: Resumed Match

- **WHEN** a Match was begun with the board, the input was switched to the Keypad in another Match, and the first one is resumed
- **THEN** it is shown with the Keypad, and its earlier Darts keep their input method and position

#### Scenario: Switched without throwing

- **WHEN** the input is switched to the Keypad and the app is ended before the next Dart
- **THEN** the Match is shown with the Keypad when it is opened again

## MODIFIED Requirements

### Requirement: Saved data survives app updates

The stored data SHALL carry a schema version. Every later change to the schema SHALL come with a migration that keeps all existing Profiles and Matches, and the build SHALL verify each migration: its schema, and with stored Profiles and Matches that they are unchanged.

#### Scenario: Update keeps Matches

- **WHEN** the app is updated to a version with a newer schema
- **THEN** every Profile and Match from before is still there and replays to the same state

#### Scenario: From version 1 to version 2

- **WHEN** a database of schema version 1 holds Profiles, a finished Match and a Match open in the middle of a Visit, and the app is updated
- **THEN** every Profile, both Matches with all their Darts and the remembered setup are unchanged, and the open Match can be played on and finished
