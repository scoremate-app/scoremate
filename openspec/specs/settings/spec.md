# settings Specification

## Purpose

Defines the Settings screen of the app on this device: how it is opened, what it holds, and how a choice takes effect.

## Requirements

### Requirement: Opening and leaving Settings

The gear at the top right of every tab page (tab-navigation) SHALL open Settings directly, without a menu in between. The gear SHALL have a spoken name for screen readers. The back arrow and the back gesture SHALL return to the tab page the gear was tapped on. Settings SHALL show no tabs.

#### Scenario: Open and back

- **WHEN** the gear on Play is tapped and then the back gesture is used
- **THEN** Settings is shown, and then Play again

#### Scenario: From Stats

- **WHEN** the gear on the Stats page is tapped and then the back arrow
- **THEN** Settings is shown without tabs, and then the Stats page with Statistik selected

### Requirement: What Settings holds

Settings SHALL show, in this order: the colour, the brightness, a row "Sprache", a row "Lizenzen" and a row "Version". It SHALL offer nothing else. The colours are four circles with their names below: Indigo, Grün, Bernstein and Schiefer. The brightness is a connected group of System, Dunkel and Hell. Exactly one colour and one brightness are marked as chosen.

#### Scenario: First start

- **WHEN** Settings is opened on a device where nothing was ever chosen
- **THEN** Indigo and Dunkel are marked, and the row "Sprache" shows System

#### Scenario: Screen reader

- **WHEN** a screen reader moves over the colours
- **THEN** it reads each colour's name and whether it is chosen

### Requirement: A choice applies at once

Tapping a colour or a brightness SHALL change the whole app at once, without a save button or a question, and the choice SHALL be saved. If saving fails, the choice SHALL still hold until the app ends, and the failure SHALL be written to the local log without a message on the screen.

#### Scenario: Another colour

- **WHEN** "Grün" is tapped in Settings
- **THEN** Settings itself turns green at once, and so does Play after going back

#### Scenario: Several quick taps

- **WHEN** Grün, Bernstein and Schiefer are tapped quickly one after the other and the app is started again
- **THEN** the app is slate

#### Scenario: Not saved

- **WHEN** a choice cannot be saved
- **THEN** the app shows the chosen look until it ends, and the previous one after the next start

### Requirement: The app's version

The "Version" row SHALL show the version name of the installed app. It SHALL do nothing when tapped.

#### Scenario: Release 0.3.0

- **WHEN** Settings is opened in the release 0.3.0
- **THEN** the row shows "0.3.0"

### Requirement: Settings in every window

Settings and its sub-pages SHALL be one column, centred and limited in width in wide windows. The header SHALL stay in place while the content scrolls. At the largest font size, no label SHALL be cut off.

#### Scenario: Smallest landscape phone

- **WHEN** Settings is shown in landscape on a phone of 640 × 360 dp
- **THEN** every row can be reached by scrolling, and the back arrow stays visible

#### Scenario: Largest font

- **WHEN** Settings is shown on a phone 360 dp wide at the largest font size
- **THEN** the names of all colours and brightnesses can be read in full

### Requirement: Settings survives rotation and the app being ended

After a rotation, and after Android ended the app in the background, Settings or the licence page that was open SHALL be shown again, with Play behind it.

#### Scenario: Ended on a licence text

- **WHEN** a licence text is open, Android ends the app in the background, and the player returns
- **THEN** the same licence text is shown, and going back leads to Licences, Settings and Play

### Requirement: The language menu

The row "Sprache" SHALL show the current language and open a menu with System, Deutsch, English and Español, in this order, with the current one marked. The three languages SHALL be written in their own names in every language of the app. The back gesture or a tap outside SHALL close the menu without a change.

#### Scenario: Names in Spanish

- **WHEN** the app is in Spanish and the menu is opened
- **THEN** it shows "Sistema", "Deutsch", "English" and "Español"

#### Scenario: Closed without a choice

- **WHEN** the menu is open and the back gesture is used
- **THEN** the menu closes, Settings stays open, and the language is unchanged

#### Scenario: Screen reader

- **WHEN** a screen reader moves over the row and then over the menu
- **THEN** it reads "Sprache" with the current language, and each entry with whether it is chosen
