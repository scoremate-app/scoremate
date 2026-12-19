# Proposal

## Why

Darts can only be entered by tapping the drawn board. Some players prefer buttons: they are quicker for people who call out numbers, and they need no aiming on a small screen. Step 3 starts with this second way to enter a Dart. The design is settled in [match-screen.md](../../../docs/design/match-screen.md#keypad-input-step-3) and on the artboards "Match · Keypad input" ([landscape](https://claude.ai/artifact/8C6vLFEGRV7pPunFS4Wks6#artboard-Keypad), [portrait](https://claude.ai/artifact/8C6vLFEGRV7pPunFS4Wks6#artboard-PortraitKeypad)).

The core and the database already know Keypad input: such a Dart has a value and no position. What is missing is the screen, the switch, and remembering the choice.

## What Changes

- **A Keypad on the Match screen,** in portrait and landscape, in place of the board:
  - Single / Double / Treble as a connected button group with ⋯ beside it, the numbers 1–20 in four rows of five, and below them 25, Bullseye and Miss. In landscape Undo sits in the same corner as on the board.
  - The ring falls back to Single after every Dart, after Undo and after switching the input.
- **Switching at any time,** also in the middle of a Visit, with one entry in the ⋯ menu. Darts already thrown stay, and Undo reaches back across the switch.
- **The app remembers the choice** for this device. It applies to every Match, including resumed ones. The first start uses the board.
- **Small windows:** the Keypad needs more height than the board. Its keys shrink to 48 dp, then both Sides share the compact row, then a notice takes its place. ⋯ stays, so the player can switch to the board. On a normal large phone the large cards stay in portrait.
- **Moments** appear over the Keypad as they do over the board, and taps go through them. Tapping Single, Double or Treble also ends them, because they may cover keys.
- **First database migration:** a small table for device settings brings the schema to version 2. A test fills a version 1 database with Profiles, a finished Match and a Match open in the middle of a Visit, migrates it, and checks that everything is unchanged and the Match can be played on. The build's own check compares only the schema, not the data.
- **Words:** the German UI says "Zahlenfeld" for the Keypad. Code, specs and glossary keep "Keypad".
- **Docs:** match-screen.md, moments.md and the design README get the decisions above.

**Out of scope:**

- the Settings screen, colour themes and light mode. They are the next change and will use the same settings table.
- the release. Both changes together become v0.3.0; version numbers, release note and the "Update check" on the phone ([release.md](../../../docs/release.md#update-check)) belong to the second one.
- a second arrangement of the keys for very low windows, and switching the input automatically
- entering a whole Visit as one number
- changes to `core`

## Capabilities

### New Capabilities

- `keypad-input`: entering Darts with buttons for number and ring: the keys, how the ring behaves, what counts as a tap, the haptic, and the smallest size.

### Modified Capabilities

- `match-screen`: switching between Board and Keypad input; landscape layout, small windows and the Match-winning Checkout now cover both.
- `match-storage`: the input method is remembered, and updates are proven with real data, not only with the schema.
- `moments`: Bust, 180 and Leg won also appear over the Keypad, and choosing a ring ends them.

## Impact

- **Code:**
  - `app`: `match/` (Keypad, layout choice, menu entry, view model), `board/` (the tap rule moves out so both inputs share it), `AppGraph`.
  - `store`: the settings table, its migration and a small settings store.
  - `core`: unchanged.
- **Stored data:** schema version 2 adds one table and changes none. Darts are stored as before; `keypad` is already a valid input method.
- **Strings:** ring names, two menu entries and the notice, in three languages. Paul reviews the Spanish.
- **Dependencies and permissions:** none added.
- **Canvas:** the four Match artboards were brought in line with the docs on 2026-12-19, before this proposal.
