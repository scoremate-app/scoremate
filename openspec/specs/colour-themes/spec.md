# colour-themes Specification

## Purpose

Defines the looks of the app: four colours, each dark and light, how they follow the phone, what keeps them readable, and how the app looks while it starts.

## Requirements

### Requirement: Eight variants

The app SHALL have four colours (indigo, green, amber, slate), each in a dark and a light variant, with the values of the design tokens. Every screen, sheet, menu, dialog and Moment SHALL take its colours from the chosen variant. Only the board keeps its own dartboard colours in all of them.

#### Scenario: Light Match screen

- **WHEN** green and light are chosen and a Match is opened
- **THEN** cards, Visit row, menus and dialogs are in green light, and the board's fields look as before

### Requirement: Brightness follows the choice

With Dark or Light, the app SHALL keep that brightness whatever the phone is set to. With System, it SHALL follow the phone, also while it is open. A change by the phone SHALL keep the current screen and everything on it. On a phone that has no dark mode, System means light.

#### Scenario: Phone turns dark in the evening

- **WHEN** System is chosen, the question whether to abandon a Match is open, and the phone switches to dark
- **THEN** the app is dark at once, the question is still open, and the Match is unchanged

#### Scenario: Light on a dark phone

- **WHEN** Light is chosen and the phone is set to dark
- **THEN** the app is light

### Requirement: Chosen options stand out

In every chip and connected group, the chosen option SHALL be filled with `secondary` and its text SHALL be `on-secondary`. The ring keys of the Keypad (Single, Double, Treble) SHALL keep `primary` for the chosen ring and `secondary-container` for the others.

#### Scenario: Setup in light green

- **WHEN** the Setup is shown in light green with 501 and Double Out chosen
- **THEN** 501 and Double are filled with `secondary`, clearly darker than the options beside them

#### Scenario: Ring keys

- **WHEN** Treble is chosen on the Keypad in light amber
- **THEN** Treble is filled with `primary`, clearly darker than Single and Double

### Requirement: The chosen Profile stands out

In the player sheet, the row of the chosen Profile SHALL be filled with `secondary`, with its name and check mark in `on-secondary`. The avatar in this row SHALL be filled with `on-secondary`, with its letter in `secondary`. The other rows SHALL keep the sheet's background.

#### Scenario: Player sheet in light indigo

- **WHEN** Paul is Player 1 and the sheet for Player 1 is opened in light indigo
- **THEN** Paul's row stands out from the sheet, and the avatar with its letter stands out from the row

### Requirement: Menus stand out

The ⋯ menu in the Match and the menu "Mehr" in the Setup SHALL have the same background as the dialogs, `surface-container-highest`, in all eight variants.

#### Scenario: Menu in a dark variant

- **WHEN** the ⋯ menu is opened over the board in dark slate
- **THEN** it stands out from the cards and the area around the board

### Requirement: Contrast limits

In all eight variants, text SHALL have at least 4.5:1 contrast to its background. At least 3:1 SHALL be kept by Dart dots, current and dimmed, against the board's black, by the ring of the current dots against the other fields, by "Starten" against its card, by everything chosen (option, Profile, ring key) against what is not, and by the chosen Profile's avatar against its row. The build SHALL fail when a variant falls below a limit.

#### Scenario: A colour is changed

- **WHEN** a colour of one variant is changed so that the text on its chosen options has a contrast of 4.2:1
- **THEN** the build fails and names the variant, the two colours and the contrast

### Requirement: The start shows the chosen look

From the first frame the app draws, it SHALL show the chosen look. Until the choice is read, the phone's start picture SHALL stay. From Android 12 on, the start picture SHALL have the background of the look used last. On Android 8 to 11 a dark window MAY show briefly, also when Light is chosen.

#### Scenario: Cold start in light

- **WHEN** amber and light are chosen on Android 16, and the app is ended and started again
- **THEN** the start picture has the light amber background, and no dark or indigo frame is seen

#### Scenario: Choice cannot be read

- **WHEN** the stored choice cannot be read at the start
- **THEN** the app opens in indigo and dark

### Requirement: System bars can be read

The icons of the status and navigation bars SHALL be dark in light variants and light in dark ones, following the app's look and not the phone's. This SHALL also hold while a sheet or dialog is open. Bars that are swiped in over the landscape Match screen SHALL have light icons in every variant, because Android lays a dark veil under them.

#### Scenario: Light app on a dark phone

- **WHEN** the phone is set to dark and Light is chosen in the app
- **THEN** the clock and the battery are dark on the light screen

#### Scenario: Swiped in during a Match

- **WHEN** a Match is open in landscape in a light variant and the hidden bars are swiped in
- **THEN** their icons can be read
