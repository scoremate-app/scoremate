# Spec Delta

## MODIFIED Requirements

### Requirement: Play is where the app opens

The app SHALL open on Play, titled "Spielen" (German), "Play" (English) or "Jugar" (Spanish), with Spielen selected in the tabs (tab-navigation). Until the Space switcher exists, the top-right corner of Play SHALL hold only the gear that opens Settings (settings).

#### Scenario: Cold start

- **WHEN** the app is started
- **THEN** it shows Play, with the tabs and Spielen selected, and the gear at the top right

#### Scenario: Gear while scrolling

- **WHEN** many Matches are open and Play is scrolled down
- **THEN** the title and the gear scroll away together, and are back at the top

### Requirement: New Match

Play SHALL always offer "Neues Match", which opens the Setup.

#### Scenario: Empty app

- **WHEN** the app has no Profiles and no Matches
- **THEN** Play shows only the title, the gear, "Neues Match" and the tabs
