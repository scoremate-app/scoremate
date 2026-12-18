# Spec Delta

## ADDED Requirements

### Requirement: Portrait and landscape

Every screen SHALL work in portrait and in landscape, and SHALL follow the phone when it is rotated, unless the phone's own rotation lock is on. Play and Setup SHALL stay one scrolling column, which in wide windows is centred and limited in width.

#### Scenario: From Play to a Match in landscape

- **WHEN** the phone is held in landscape and "Wie zuletzt" is started on Play
- **THEN** Play, the Match screen and the summary are all shown in landscape, and every button can be reached

#### Scenario: Setup in landscape

- **WHEN** the Setup is open in landscape
- **THEN** every choice can be reached by scrolling, and "Starten" stays visible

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

## REMOVED Requirements

### Requirement: Portrait only for now

**Reason**: It applied only until landscape was supported, which this change adds.
**Migration**: Replaced by "Portrait and landscape" and "Rotating loses nothing". Nothing stored changes.
