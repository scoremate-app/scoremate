# moments Specification

## Purpose

Defines Moments: how the app reacts with shape, colour, motion and haptics when a Visit busts, scores 180, wins a Leg or wins the Match, without ever getting in the way of the next Dart.

## Requirements

### Requirement: What triggers a Moment

An accepted Dart SHALL trigger at most one Moment, the first of these that applies:

1. **Bust:** the Dart busts the Visit.
2. **Leg won:** the Dart wins a Leg but not the Match, also when that Leg wins a Set.
3. **180:** the Dart ends a Visit that scored 180.

Confirming the Match-winning Checkout SHALL trigger **Match won**. Nothing else triggers a Moment.

#### Scenario: 180

- **WHEN** Paul throws three Treble 20 from 501 under Straight In
- **THEN** the 180 Moment plays once, with the third Dart

#### Scenario: Three Treble 20 without being in

- **WHEN** Paul throws three Treble 20 under Double In before his first Double
- **THEN** no Moment plays, because the Visit scored nothing

#### Scenario: Checkout with 180

- **WHEN** Paul checks out 180 with three Treble 20 under Master Out and wins a Leg but not the Match
- **THEN** only the Leg-won Moment plays

#### Scenario: Match-winning Dart

- **WHEN** a Dart would win the Match
- **THEN** the confirmation dialog opens and no Moment plays until it is confirmed

### Requirement: Opening a Match plays nothing

A Moment SHALL play only for the input that triggers it. Opening, resuming or restoring a Match, undoing a Dart, and rotating the phone SHALL NOT play one.

#### Scenario: Resuming after a Bust

- **WHEN** the last Visit of an open Match was a Bust and the Match is resumed from Play
- **THEN** no Moment plays

#### Scenario: The same Dart again

- **WHEN** a busting Dart is undone and a busting Dart is entered again
- **THEN** the Bust Moment plays again

### Requirement: Look of Bust, 180 and Leg won

These three Moments SHALL appear over the input area, the board or the Keypad, in portrait and in landscape:

- **Bust:** a pill "Bust" in `error-container` over the top of the input area
- **180:** a scalloped shape in `tertiary-container` with "180" over the middle of the input area
- **Leg won:** a pill "Checkout" in `tertiary` over the top of the input area

They carry no other text.

#### Scenario: Leg won in landscape

- **WHEN** Paul checks out in Leg 1 of a First to 3 Legs Match in landscape
- **THEN** the pill "Checkout" appears over the top of the board, between the two cards

#### Scenario: 180 with the Keypad

- **WHEN** the third Treble 20 of a Visit is entered with the Keypad
- **THEN** the same 180 shape appears over the middle of the Keypad

### Requirement: Moments never block input

While Bust, 180 or Leg won is shown, the board and the Keypad SHALL take taps as usual, also where the Moment covers it. Each of them SHALL disappear about 1 second after it appeared, or at once when the next Dart is accepted, a Dart is undone, or a ring is tapped on the Keypad.

#### Scenario: Tapping through a 180

- **WHEN** the 180 shape covers the Treble 20 and Max taps there for his first Dart
- **THEN** Max's Treble 20 is entered and the shape disappears

#### Scenario: Undo during a Bust

- **WHEN** the Bust pill is shown and Undo is tapped
- **THEN** the Dart is taken back and the pill disappears

#### Scenario: Choosing a ring during a Moment

- **WHEN** the "Checkout" pill covers "Double" on the Keypad and the player taps there
- **THEN** Double is chosen and the pill disappears

### Requirement: Match won leads into the summary

After "Bestätigen", a shape in `tertiary-container` SHALL grow until it fills the screen, then shrink into the result badge of the summary. This SHALL take at most 1.5 seconds. A tap anywhere or the back gesture SHALL skip to the summary. The Match is already finished and saved when the Moment starts.

#### Scenario: Confirmed

- **WHEN** "Bestätigen" is tapped after Paul's Match-winning Checkout
- **THEN** the shape fills the screen and becomes the result badge of the summary within 1.5 seconds

#### Scenario: Skipped

- **WHEN** the screen is tapped while the shape grows
- **THEN** the summary is shown at once, and the tap presses nothing on it

#### Scenario: App ended during the Moment

- **WHEN** Android ends the app while the Moment plays, and the player returns
- **THEN** the summary is shown without the Moment

### Requirement: Haptics of the Moments

Each Moment SHALL have its own haptic, made only of the system's ready-made effects, so that the app needs no vibration permission:

- **Bust:** the system's "reject" effect
- **Leg won:** the system's "confirm" effect
- **180** and **Match won:** a strong sequence of several effects, different for each

They SHALL follow the phone's own touch feedback setting.

#### Scenario: Touch feedback switched off

- **WHEN** touch feedback is off in the phone's settings and a Visit busts
- **THEN** the pill appears and the phone does not vibrate

#### Scenario: Permissions

- **WHEN** the installed app's permissions are listed
- **THEN** vibration is not among them

### Requirement: Remove animations

When Android's "Remove animations" setting is on, Bust, 180 and Leg won SHALL appear and disappear without motion, for the same time as otherwise. Match won SHALL go straight to the summary. The haptics stay.

#### Scenario: Bust without animations

- **WHEN** "Remove animations" is on and a Visit busts
- **THEN** the pill is there at once, stays about 1 second, and is gone at once, and the phone gives the Bust's haptic

#### Scenario: Match won without animations

- **WHEN** "Remove animations" is on and the Match-winning Checkout is confirmed
- **THEN** the summary is shown at once, with the Match-won haptic

### Requirement: `tertiary` means something happened

The colours `tertiary` and `tertiary-container` SHALL be used only by Moments and by the result badge that Match won turns into.

#### Scenario: Ordinary play

- **WHEN** a Visit ends without a Moment
- **THEN** nothing on the Match screen is shown in `tertiary` or `tertiary-container`
