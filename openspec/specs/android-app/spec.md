# android-app Specification

## Purpose

Defines the Android app as a whole: its identity on the device, the orientations and languages it supports, its look, and what it is never allowed to use or send.

## Requirements

### Requirement: App identity

The app SHALL have the application ID `de.scoremate.app`, and debug builds SHALL have `de.scoremate.app.debug`, so both can be installed side by side. The name under the icon SHALL be "ScoreMate" in every language. The first version code SHALL be 10.

#### Scenario: Debug next to release

- **WHEN** a debug build is installed on a phone that has the Play build
- **THEN** both apps are installed and keep separate data

### Requirement: Supported Android versions

The app SHALL run on Android 8.0 (API 26) and later.

#### Scenario: Oldest supported phone

- **WHEN** the app is installed on Android 8.0
- **THEN** it installs, and a Match can be played, saved and resumed

### Requirement: Portrait only for now

Until landscape is supported, every screen of the app SHALL stay in portrait when the phone is rotated.

#### Scenario: Rotating during a Match

- **WHEN** the phone is turned sideways on the Match screen
- **THEN** the screen stays in portrait and nothing changes

### Requirement: The screen stack survives the app being ended

When Android ends the app in the background and the player returns to it, the app SHALL restore the screens as they were, including the open Match or summary, rather than opening on Play. The restored Match SHALL be rebuilt from storage, so it shows every saved Dart.

#### Scenario: Ended during a Match

- **WHEN** a Match is open on the Match screen, the app goes to the background and Android ends it, and the player returns to the app
- **THEN** the Match screen of that Match is shown again, exactly as it was left, and the back gesture leads to Play

#### Scenario: Ended on the summary

- **WHEN** the summary is shown and Android ends the app in the background, and the player returns to it
- **THEN** the summary of that Match is shown again

### Requirement: Three languages

All text SHALL be available in German, English and Spanish. The app follows the phone's language, uses English for any other language, and has no language setting. A build SHALL fail when a text is missing in any of the three.

#### Scenario: French phone

- **WHEN** the phone's language is French
- **THEN** the app is shown in English

#### Scenario: Missing translation

- **WHEN** a text exists in German and English but not in Spanish
- **THEN** the build fails and names the text

### Requirement: Look

The app SHALL use the indigo dark colour theme from the design tokens for every screen, with all colours taken from one central theme. Text SHALL be set in Google Sans Flex, bundled in the app together with its licence text, and every score SHALL use tabular figures.

#### Scenario: Fresh install without network

- **WHEN** the app starts for the first time on a phone without any network
- **THEN** every text is shown in Google Sans Flex

### Requirement: No network and no proprietary code

The app SHALL NOT request network access, and it SHALL NOT contain Google Play Services or any other proprietary library (no Firebase, ML Kit, Crashlytics or analytics). This SHALL hold for the debug APK and for the release bundle alike.

#### Scenario: Permissions

- **WHEN** the installed app's permissions are listed
- **THEN** network access is not among them

#### Scenario: Dependency check

- **WHEN** the debug APK's dependencies are listed
- **THEN** none of them is a Google Play Services, Firebase or analytics library

#### Scenario: Release dependency check

- **WHEN** the release bundle's dependencies are listed
- **THEN** none of them is a Google Play Services, Firebase or analytics library

#### Scenario: Release permissions

- **WHEN** the merged manifest of the release build is checked
- **THEN** the only permission it requests is the one it declares for itself (`de.scoremate.app.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`, added by AndroidX), and in particular it does not request network access
