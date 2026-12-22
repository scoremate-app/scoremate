# Spec Delta

## MODIFIED Requirements

### Requirement: Play is where the app opens

The app SHALL open on Play, titled "Spielen" (German), "Play" (English) or "Jugar" (Spanish). Until the tab bar and the Space switcher exist, Play SHALL show no tab bar, and its top-right corner SHALL hold only the gear that opens Settings (settings).

#### Scenario: Cold start

- **WHEN** the app is started
- **THEN** it shows Play, without a tab bar and with the gear at the top right

#### Scenario: Gear while scrolling

- **WHEN** many Matches are open and Play is scrolled down
- **THEN** the title and the gear scroll away together, and are back at the top

### Requirement: Start like last time

When a Match was started before, Play SHALL offer "Wie zuletzt" with the Players and the format of the most recently started Match. One tap SHALL start a new Match with that setup. If that setup used a random draw, the app draws the Starter and the Match screen opens at once. If it used a Bull-off, the app first asks which Side won the Bull-off. The card is `primary-container`; its button "Starten" SHALL have the inverted colours, `on-primary-container` with text in `primary-container`.

#### Scenario: Draw

- **WHEN** the last Match was Paul against Max, 501, First to 3 Legs, Double Out with a random draw, and "Wie zuletzt" is tapped
- **THEN** a new Match with that setup and a drawn Starter opens on the Match screen

#### Scenario: Bull-off

- **WHEN** the last Match used a Bull-off and "Wie zuletzt" is tapped
- **THEN** the app asks which Side won the Bull-off, and one tap on a Side starts the Match with that Side as Starter

#### Scenario: First start

- **WHEN** no Match was ever started
- **THEN** Play shows no "Wie zuletzt"

#### Scenario: Button in every variant

- **WHEN** Play shows "Wie zuletzt" in any of the eight colour variants
- **THEN** "Starten" stands out from its card as a filled button

### Requirement: New Match

Play SHALL always offer "Neues Match", which opens the Setup.

#### Scenario: Empty app

- **WHEN** the app has no Profiles and no Matches
- **THEN** Play shows only the title, the gear and "Neues Match"
