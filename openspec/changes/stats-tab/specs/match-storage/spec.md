# Spec Delta

## ADDED Requirements

### Requirement: All Matches of a Profile

The stored data SHALL give, for a Profile, every Match in which it played, open, finished and abandoned, each rebuilt by replay, with the Player who is the Profile in it. They SHALL be ordered by the time of their last intent, newest first. Reading them SHALL change nothing in the stored data.

#### Scenario: Paul's Matches

- **WHEN** Paul has one open, two finished and one abandoned Match, and Max and a Guest played a Match without Paul
- **THEN** Paul's Matches are those four, the most recently played first, each with Paul's Player

### Requirement: Every Match of the device

The stored data SHALL give every Match of the offline Space, open, finished and abandoned, each rebuilt by replay, ordered by the time of their last intent, newest first, also Matches without any Profile.

#### Scenario: Two Guests

- **WHEN** Gast 1 and Gast 2 finished a Match
- **THEN** it is among every Match of the device

### Requirement: Profiles by their last Match

The stored data SHALL list the Profiles by the time of the last intent of any Match they played, the most recent first, and the Profiles without a Match after them, by name ignoring case.

#### Scenario: Order

- **WHEN** Max played today, Paul yesterday, and Ana has no Match
- **THEN** the order is Max, Paul, Ana

### Requirement: Deleting a Match

A finished or abandoned Match SHALL be deletable from the stored data, with its Sides and all its intents, in one transaction. The Profiles that played in it SHALL stay. An open Match SHALL NOT be deleted. If the write fails, nothing SHALL be deleted, and the failure SHALL be written to the local log.

#### Scenario: Deleted Match

- **WHEN** a finished Match between Paul and Max is deleted
- **THEN** it is in no list and in no Profile's Matches, and Paul and Max still exist

#### Scenario: Open Match refused

- **WHEN** deleting an open Match is attempted
- **THEN** the Match stays unchanged

### Requirement: The choice on Stats is remembered

The device SHALL remember the last choice made on Stats: one Profile, or "Alle Matches". A stored Profile that no longer exists, or a value the app does not know, SHALL count as no choice. Remembering it SHALL change neither the schema nor any other setting.

#### Scenario: Restart

- **WHEN** "Alle Matches" was chosen and the app is started again
- **THEN** the remembered choice is "Alle Matches"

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

#### Scenario: From 0.3.1 to 0.4.0

- **WHEN** 0.3.1 holds Profiles, finished Matches from 0.1.0 to 0.3.1, and a Match open in the middle of a Visit, and the app is updated to 0.4.0 from Play
- **THEN** the finished Matches appear on Stats and in the Match history with the figures their Darts give, and the open Match is marked "Offen", can be finished, and then counts
