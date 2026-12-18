# Spec Delta

## ADDED Requirements

### Requirement: The player sheet in low windows

In a window too low for the sheet and the keyboard together, such as a phone in landscape, the sheet SHALL open without the keyboard. The name field, the Profiles and "Als Gast spielen" SHALL then scroll together, so each can be reached with the keyboard open or closed.

#### Scenario: Pick a Profile in landscape

- **WHEN** the sheet for Player 2 is opened in landscape and Max is the most recently played Profile
- **THEN** no keyboard covers the list, and one tap on "Max" picks him

#### Scenario: Named Guest in landscape

- **WHEN** "Udo" is typed in landscape with the keyboard open
- **THEN** "Als Gast „Udo“ spielen" can be reached by scrolling
