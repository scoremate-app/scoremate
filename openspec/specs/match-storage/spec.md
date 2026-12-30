# match-storage Specification

## Purpose

Defines how the offline Space keeps Profiles and Matches on the device: every accepted intent is saved at once, Matches come back exactly by replay, and nothing leaves the device except through encrypted Android backup.

## Requirements

### Requirement: Every accepted intent is saved at once

Each intent the core accepts SHALL be saved on the device before the app shows its result. A rejected intent SHALL NOT be saved. If saving fails, the app SHALL NOT show the intent as accepted, and it SHALL tell the player that the input was not saved.

#### Scenario: Killed after a Dart

- **WHEN** a Dart is shown on the Match screen and the app is then killed by the system
- **THEN** after a restart, resuming the Match shows that Dart

#### Scenario: Save fails

- **WHEN** saving a Dart fails
- **THEN** the Match screen shows the state before that Dart and a short message that it was not saved

### Requirement: A Match is rebuilt by replay

A saved Match SHALL be rebuilt by replaying its saved intents, in order, through the core. The rebuilt Match SHALL equal the Match as it was when its last intent was saved, including every Dart's input method, position and time.

#### Scenario: Resume mid-Visit

- **WHEN** a Match is left after the second Dart of a Visit and later resumed
- **THEN** the same Side is to throw its third Dart, with the same scores, Checkout route and Darts on the board as before

#### Scenario: Undos survive

- **WHEN** a Match with Darts and Undos is saved and rebuilt
- **THEN** the rebuilt record holds the same intents in the same order, and the same Darts count

### Requirement: Profiles are kept with unique names

Profiles SHALL be kept on the device with their tidied names. A Profile SHALL NOT be saved under a name that is the same as an existing Profile's, ignoring case (profile-names).

#### Scenario: Duplicate refused

- **WHEN** a Profile "Max" exists and a Profile "MAX" is about to be created
- **THEN** no second Profile is created

### Requirement: Guests stay with their Match

A Guest SHALL be saved only as part of its Match, with its optional typed name. Saving a Guest SHALL NOT create a Profile.

#### Scenario: Named Guest

- **WHEN** a Match is started with a Guest named "Onkel Udo"
- **THEN** the Match keeps that name for the Guest, and no Profile "Onkel Udo" exists

### Requirement: Open Matches by recency

The open Matches, meaning those neither finished nor abandoned, SHALL be listed newest first by the time of their last intent. A Match without any intent yet SHALL count from the time it was started.

#### Scenario: Two open Matches

- **WHEN** Match X was last played at 20:00 and Match Y at 21:00, and both are open
- **THEN** the list of open Matches is Y, then X

#### Scenario: Finished and abandoned Matches are not open

- **WHEN** a Match is confirmed as won, or abandoned
- **THEN** it no longer appears among the open Matches

### Requirement: The setup is remembered

The setup of the most recently started Match SHALL be remembered: its Players, Start score, Legs and Sets to win, In and Out Rule, and whether the Starter came from a draw or a Bull-off. When no Match was ever started, the defaults SHALL be 501, First to 3 Legs, no Sets, Straight In, Double Out and a random draw.

#### Scenario: First Match ever

- **WHEN** the setup is opened on a device without any Match
- **THEN** it shows 501, First to 3 Legs, Straight In, Double Out and a random draw

#### Scenario: After a Match

- **WHEN** the last started Match was 301, First to 2 Legs, Double In, Master Out with a Bull-off between Paul and Max
- **THEN** the setup remembers exactly that

### Requirement: Data leaves the device only in encrypted backup

The app's data SHALL leave the device only through Android's own backup:

- Cloud backup SHALL include the data only when the backup is encrypted on the device (end to end).
- Devices that cannot require that encryption (Android 8.0 and 8.1) SHALL exclude the data from cloud backup.
- Transfer to a new device SHALL be allowed.

#### Scenario: Old Android

- **WHEN** the app runs on Android 8.1 and a cloud backup is made
- **THEN** the backup holds none of the app's Profiles or Matches

#### Scenario: No screen lock

- **WHEN** a device without a screen lock makes a cloud backup
- **THEN** the backup holds none of the app's Profiles or Matches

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

### Requirement: A Profile's finished Matches

The stored data SHALL give, for a Profile, every finished Match in which the Profile played, each rebuilt by replay, together with the Player who is the Profile in it. Open and abandoned Matches SHALL NOT be among them. Reading them SHALL change nothing in the stored data.

#### Scenario: Paul's finished Matches

- **WHEN** Paul has played two finished Matches, one against Max and one against a Guest, and Max and a Guest played a finished Match without Paul
- **THEN** Paul's finished Matches are those two, each with Paul's Player

#### Scenario: Matches from earlier versions

- **WHEN** finished Matches were saved by 0.3.1 and the app is updated
- **THEN** they are among the Profile's finished Matches, rebuilt from their saved intents
