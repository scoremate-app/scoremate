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

### Requirement: The screen stack survives the app being ended

When Android ends the app in the background and the player returns to it, the app SHALL restore the screens as they were, including the open Match or summary, rather than opening on Play. The restored Match SHALL be rebuilt from storage, so it shows every saved Dart.

#### Scenario: Ended during a Match

- **WHEN** a Match is open on the Match screen, the app goes to the background and Android ends it, and the player returns to the app
- **THEN** the Match screen of that Match is shown again, exactly as it was left, and the back gesture leads to Play

#### Scenario: Ended on the summary

- **WHEN** the summary is shown and Android ends the app in the background, and the player returns to it
- **THEN** the summary of that Match is shown again

### Requirement: Three languages

All text SHALL be available in German, English and Spanish. The app follows the phone's language and uses English for any other language, unless another language is chosen for it (app-language). A build SHALL fail when a text is missing in any of the three.

#### Scenario: French phone

- **WHEN** the phone's language is French and no language is chosen for the app
- **THEN** the app is shown in English

#### Scenario: Missing translation

- **WHEN** a text exists in German and English but not in Spanish
- **THEN** the build fails and names the text

### Requirement: Look

The app SHALL show every screen in the colour and brightness chosen in Settings, and in indigo and dark until something is chosen. All colours SHALL come from one central theme (colour-themes). Text SHALL be set in Google Sans Flex, bundled in the app together with its licence text, and every score SHALL use tabular figures.

#### Scenario: Fresh install without network

- **WHEN** the app starts for the first time on a phone without any network
- **THEN** every text is shown in Google Sans Flex

#### Scenario: First start

- **WHEN** the app starts for the first time on a phone set to light
- **THEN** it is shown in indigo and dark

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

### Requirement: Portrait and landscape

Every screen SHALL work in portrait and in landscape, and SHALL follow the phone when it is rotated, unless the phone's own rotation lock is on. Play, Setup, Turniere, the Stats page and the Match details SHALL stay one scrolling column, which in wide windows is centred and limited in width.

#### Scenario: From Play to a Match in landscape

- **WHEN** the phone is held in landscape and "Wie zuletzt" is started on Play
- **THEN** Play, the Match screen and the summary are all shown in landscape, and every button can be reached

#### Scenario: Setup in landscape

- **WHEN** the Setup is open in landscape
- **THEN** every choice can be reached by scrolling, and "Starten" stays visible

#### Scenario: Match details in landscape

- **WHEN** the details of a finished Match are open in landscape on a phone of 640 × 360 dp
- **THEN** the head, the figures and every Leg can be reached by scrolling, and the back arrow and ⋯ stay visible

### Requirement: Rotating loses nothing

Rotating the phone or resizing the window SHALL keep the current screen and everything on it: saved Darts, unsaved choices on the Setup, and any open sheet, menu or dialog.

#### Scenario: Rotating mid-Visit

- **WHEN** Paul has thrown two Darts of a Visit and the phone is rotated
- **THEN** both Darts and their dots are still shown, and Paul is to throw his third Dart

#### Scenario: Rotating with a dialog open

- **WHEN** the question whether to abandon the Match is open and the phone is rotated
- **THEN** the question is still open

#### Scenario: Rotating during the Setup

- **WHEN** a Start score of 701 was chosen on the Setup and the phone is rotated
- **THEN** 701 is still chosen

### Requirement: No window size breaks the app

The app SHALL NOT crash at any window size, including split screen and windows resized while a Match is open.

#### Scenario: Split screen during a Match

- **WHEN** a Match is open and the app is put into split screen, resized, and returned to the full screen
- **THEN** the app keeps running, and the Match is shown as it was left
