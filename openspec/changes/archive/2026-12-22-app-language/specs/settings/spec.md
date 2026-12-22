# Spec Delta

## MODIFIED Requirements

### Requirement: What Settings holds

Settings SHALL show, in this order: the colour, the brightness, a row "Sprache", a row "Lizenzen" and a row "Version". It SHALL offer nothing else. The colours are four circles with their names below: Indigo, Grün, Bernstein and Schiefer. The brightness is a connected group of System, Dunkel and Hell. Exactly one colour and one brightness are marked as chosen.

#### Scenario: First start

- **WHEN** Settings is opened on a device where nothing was ever chosen
- **THEN** Indigo and Dunkel are marked, and the row "Sprache" shows System

#### Scenario: Screen reader

- **WHEN** a screen reader moves over the colours
- **THEN** it reads each colour's name and whether it is chosen

## ADDED Requirements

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
