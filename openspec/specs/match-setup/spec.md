# match-setup Specification

## Purpose

Defines the Setup screen for a new offline Match: one page of pre-filled choices, where picking Players, format, rules and how the Starter is found takes as few taps as possible.

## Requirements

### Requirement: One pre-filled page

The Setup SHALL be one page, pre-filled with the remembered setup (match-storage). In order, it shows:

- the two Players
- the Start score
- Legs to win and optional Sets
- the In Rule
- the Out Rule
- how the Starter is found
- one filled "Starten" button

Leaving the Setup with the back gesture SHALL return to Play without saving anything.

#### Scenario: Pre-filled

- **WHEN** the last Match was Paul against Max, 501, First to 3 Legs, Straight In, Double Out with a random draw, and "Neues Match" is tapped
- **THEN** the Setup shows exactly those choices, and one tap on "Starten" starts the Match

#### Scenario: Back

- **WHEN** a choice is changed on the Setup and the back gesture is used
- **THEN** Play is shown and the remembered setup is unchanged

### Requirement: Start score

The Start score SHALL be offered as chips for 301, 501 and 701, plus a "Mehr" chip that offers every Start score from 101 to 1001 in steps of 100.

#### Scenario: 1001

- **WHEN** "Mehr" is tapped and 1001 is picked
- **THEN** the Start score is 1001, and its chip replaces the "Mehr" label

### Requirement: Legs and Sets

Legs to win SHALL be offered as chips 1 to 5 under "First to … Legs". A "Sets" chip SHALL switch Sets on and off. With Sets on, a second row offers Sets to win from 1 to 5, and the Legs chips mean Legs to win per Set.

#### Scenario: Sets on

- **WHEN** "Sets" is switched on with 3 Legs and 2 Sets chosen
- **THEN** the Match is First to 2 Sets, each Set First to 3 Legs

### Requirement: In and Out Rule

The In Rule and the Out Rule SHALL each be a connected group of Straight, Double and Master, with exactly one chosen.

#### Scenario: Master Out

- **WHEN** Master is tapped in the Out group
- **THEN** the Out Rule is Master and the other two are not chosen

### Requirement: Picking a Player

Tapping a Player's row SHALL open a sheet with a name field, the device's Profiles below it with the most recently played first, and "Als Gast spielen". Typing narrows the Profiles to names containing the typed text, ignoring case. A Profile already picked for the other Side SHALL NOT be offered.

#### Scenario: Pick a Profile

- **WHEN** the sheet for Player 2 is open and "Max" is tapped
- **THEN** the sheet closes and Player 2 is Max

#### Scenario: Other Side's Profile

- **WHEN** Paul is Player 1 and the sheet for Player 2 is opened
- **THEN** Paul is not in the list

### Requirement: A new name creates a Profile

When the typed name is valid and is not the same as any Profile's name (profile-names), the sheet SHALL offer to use it as a new Profile. That Profile SHALL be created when the Match starts, not before. When the typed name is the same as an existing Profile's name, the sheet SHALL offer that Profile instead.

#### Scenario: New Profile

- **WHEN** "Jonas" is typed, no Profile "Jonas" exists, the new name is chosen and the Match is started
- **THEN** a Profile "Jonas" exists and plays in that Match

#### Scenario: Name exists in another case

- **WHEN** a Profile "Max" exists and "max" is typed
- **THEN** the sheet offers the Profile "Max" and no new Profile

#### Scenario: Setup left before starting

- **WHEN** "Jonas" is chosen as a new name and the Setup is left without starting
- **THEN** no Profile "Jonas" exists

### Requirement: Guests

"Als Gast spielen" SHALL add a Guest, using the typed name if there is one. A Guest without a name SHALL be shown as "Gast 1", "Gast 2" (and the matching words in English and Spanish), numbered in the order of the Sides. A Guest's name is never suggested again.

#### Scenario: Two unnamed Guests

- **WHEN** both Players are Guests without names
- **THEN** they are shown as "Gast 1" and "Gast 2"

#### Scenario: Named Guest is not remembered as a Profile

- **WHEN** a Match is played with a Guest named "Onkel Udo" and a new Setup is opened
- **THEN** "Onkel Udo" is not among the Profiles in the sheet

### Requirement: Finding the Starter

The Starter SHALL be found by "Auslosen" (random draw) or "Bull-off":

- With a draw, "Starten" picks one Side at random and opens the Match screen, where that Side is to throw.
- With a Bull-off, "Starten" first asks which Side won the Bull-off, and one tap on a Side starts the Match with that Side as Starter.

#### Scenario: Draw

- **WHEN** "Auslosen" is chosen and "Starten" is tapped
- **THEN** the Match screen opens with a randomly chosen Side to throw

#### Scenario: Bull-off

- **WHEN** "Bull-off" is chosen, "Starten" is tapped and Max is tapped as the winner
- **THEN** the Match starts with Max's Side to throw

### Requirement: Starting needs two Players

"Starten" SHALL be enabled only when both Players are set.

#### Scenario: Very first Setup

- **WHEN** the Setup is opened on a device without any Match, and only Player 1 has been picked
- **THEN** "Starten" is disabled until Player 2 is picked too

### Requirement: The player sheet in low windows

In a window too low for the sheet and the keyboard together, such as a phone in landscape, the sheet SHALL open without the keyboard. The name field, the Profiles and "Als Gast spielen" SHALL then scroll together, so each can be reached with the keyboard open or closed.

#### Scenario: Pick a Profile in landscape

- **WHEN** the sheet for Player 2 is opened in landscape and Max is the most recently played Profile
- **THEN** no keyboard covers the list, and one tap on "Max" picks him

#### Scenario: Named Guest in landscape

- **WHEN** "Udo" is typed in landscape with the keyboard open
- **THEN** "Als Gast „Udo“ spielen" can be reached by scrolling
