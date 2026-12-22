# app-language Specification

## Purpose

Defines which language the app is shown in: the phone's by default or one chosen for this app, where that choice is kept, and how it applies.

## Requirements

### Requirement: The language the app is shown in

The language SHALL be one of System, Deutsch, English and Español. With System, the app SHALL be shown in the phone's language when that is German, English or Spanish, and in English otherwise. With a language chosen, the app SHALL be shown in that language whatever the phone's language is. A regional variant SHALL count as its language.

#### Scenario: System on a French phone

- **WHEN** System is chosen and the phone's language is French
- **THEN** the app is shown in English

#### Scenario: German on an English phone

- **WHEN** Deutsch is chosen and the phone's language is English
- **THEN** every screen is shown in German

#### Scenario: A regional variant

- **WHEN** German (Austria) is chosen for ScoreMate in Android's settings
- **THEN** the app is shown in German, and the app's menu marks Deutsch

### Requirement: Numbers follow the app's language

Every number that the core formats for a language, such as an average, SHALL be formatted for the language the app is shown in, not for the phone's language.

#### Scenario: German app on an English phone

- **WHEN** Deutsch is chosen on a phone set to English, and a Player's 3-Dart Average is 64.2
- **THEN** the summary shows "64,20"

#### Scenario: English app on a German phone

- **WHEN** English is chosen on a phone set to German, and a Player's 3-Dart Average is 64.2
- **THEN** the summary shows "64.20"

### Requirement: Before any choice

Until a language is chosen, the language SHALL be System. This SHALL also hold after an update from a version without the language menu.

#### Scenario: Update from 0.3.0

- **WHEN** 0.3.0 runs on a phone set to German and is updated to the first version with the language menu
- **THEN** the app is shown in German, and the language menu marks System

### Requirement: The app and Android agree

On Android 13 and later, the choice SHALL be Android's per-app language for ScoreMate and SHALL be kept nowhere else. A choice made in the app SHALL show in Android's settings, and one made there SHALL show in the app. Android's settings SHALL offer exactly German, English, Spanish and the system default.

#### Scenario: Chosen in the app

- **WHEN** Español is chosen in the app's menu on Android 13 or later
- **THEN** Settings › Apps › ScoreMate › Language shows Spanish

#### Scenario: Chosen in Android

- **WHEN** Deutsch is chosen for ScoreMate in Android's settings while the app is in the background, and the app is brought back
- **THEN** the app is shown in German, and its menu marks Deutsch

#### Scenario: System default in Android

- **WHEN** the system default is chosen for ScoreMate in Android's settings
- **THEN** the app's menu marks System

### Requirement: Android 8 to 12 keep the choice in the app

On Android 8 to 12, which have no per-app language, the app SHALL keep the choice itself, on the device, and SHALL show the chosen language from the first frame of every start. When the phone is updated to Android 13 or later, a choice kept by the app SHALL become Android's per-app language, unless one is set there already.

#### Scenario: Restart on Android 12

- **WHEN** Español is chosen on Android 12 and the app is ended and started again
- **THEN** the first frame of the app is in Spanish

#### Scenario: Phone updated to Android 13

- **WHEN** Deutsch was chosen on Android 12, the phone is updated to Android 13, and the app is started
- **THEN** the app is in German, and Android's settings show German for ScoreMate

### Requirement: A language applies at once

A tap on a language in the menu SHALL change the whole app at once, without a save button or a question, and close the menu. The language SHALL stay through rotation, resizing, the phone's brightness changing and the app being ended in the background.

#### Scenario: Switch in Settings

- **WHEN** English is tapped in the menu while the app is in German
- **THEN** the menu closes, Settings is shown in English, and Play is in English after going back

#### Scenario: Rotation on Android 12

- **WHEN** Español is chosen on Android 12 on a phone set to English, and the phone is rotated
- **THEN** every text is still in Spanish

### Requirement: Switching loses nothing

A switch of the language SHALL keep every saved Dart, the open Matches, the screen stack and unsaved choices on the Setup. On Android 13 and later, a switch made in Android's settings SHALL also keep an open sheet, menu or dialog and a running Moment.

#### Scenario: Switched in Android during a Match

- **WHEN** two Darts of a Visit are thrown, the ⋯ menu is open, and Español is chosen for ScoreMate in Android's settings
- **THEN** the Match shows both Darts, the ⋯ menu is still open and in Spanish, and the third Dart is to be thrown

#### Scenario: Switched in the app with an open Match

- **WHEN** a Match is open in the middle of a Visit, Settings is opened from Play, and the language is switched
- **THEN** Settings is shown again in the new language, and the Match on Play continues with the same Darts and turn
