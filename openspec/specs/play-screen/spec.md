# play-screen Specification

## Purpose

Defines the Play screen of the offline Space, where the app opens: continuing open Matches, starting the last Match again, and starting a new one.

## Requirements

### Requirement: Play is where the app opens

The app SHALL open on Play, titled "Spielen" (German), "Play" (English) or "Jugar" (Spanish). Until the tab bar and the Space switcher exist, Play SHALL show no tab bar, and its top-right corner SHALL stay empty.

#### Scenario: Cold start

- **WHEN** the app is started
- **THEN** it shows Play, without a tab bar

### Requirement: Continue the newest open Match

When at least one Match is open, Play SHALL show the newest open Match as a large card at the top, labelled "Fortsetzen" (German), "Continue" (English) or "Continuar" (Spanish). It names the Players, shows the Legs (and Sets) won and the Side to throw. Tapping it SHALL open that Match on the Match screen.

#### Scenario: One open Match

- **WHEN** Paul against Max is open at 1 : 1 in Legs with Paul to throw
- **THEN** Play shows a card "Paul gegen Max" with "1 : 1" and Paul to throw, and tapping it resumes the Match

#### Scenario: No open Match

- **WHEN** no Match is open
- **THEN** Play shows no "Fortsetzen" card

### Requirement: The other open Matches in a compact list

When more than one Match is open, Play SHALL list the other open Matches below the card, newest first, one compact row each with the Players and the Legs (and Sets) won. Tapping a row SHALL resume that Match. Rows have no actions of their own.

#### Scenario: Three open Matches

- **WHEN** Matches X, Y and Z are open and Z was played most recently, then Y, then X
- **THEN** Z is the card, and the list below shows Y, then X

#### Scenario: Resuming moves a Match up

- **WHEN** Match X from the list is resumed and a Dart is entered
- **THEN** back on Play, X is the card and Z leads the list

### Requirement: Start like last time

When a Match was started before, Play SHALL offer "Wie zuletzt" with the Players and the format of the most recently started Match. One tap SHALL start a new Match with that setup. If that setup used a random draw, the app draws the Starter and the Match screen opens at once. If it used a Bull-off, the app first asks which Side won the Bull-off.

#### Scenario: Draw

- **WHEN** the last Match was Paul against Max, 501, First to 3 Legs, Double Out with a random draw, and "Wie zuletzt" is tapped
- **THEN** a new Match with that setup and a drawn Starter opens on the Match screen

#### Scenario: Bull-off

- **WHEN** the last Match used a Bull-off and "Wie zuletzt" is tapped
- **THEN** the app asks which Side won the Bull-off, and one tap on a Side starts the Match with that Side as Starter

#### Scenario: First start

- **WHEN** no Match was ever started
- **THEN** Play shows no "Wie zuletzt"

### Requirement: New Match

Play SHALL always offer "Neues Match", which opens the Setup.

#### Scenario: Empty app

- **WHEN** the app has no Profiles and no Matches
- **THEN** Play shows only the title and "Neues Match"
