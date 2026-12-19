# Design

## Context

- **Core:** `InputMethod.Keypad` exists, and the core accepts such a Dart only without a position. Each Dart carries its own input method, so a Visit may mix both. Nothing changes here.
- **Store:** `intents.input` already holds `keypad`. There is no place for a device setting, and the database is still at schema version 1, so no migration has ever run. `1.db` is the kept schema of version 1; it holds tables but no data.
- **Match screen:** `matchLayoutFor` picks a layout for a board zone of at least 262 × 262 dp. `MatchViewModel.show()` builds a new `MatchUiState` after every saved input. `DartBoard` has its own tap detection, which tells taps from swipes.
- **Canvas:** the artboards Main, Keypad, Portrait and PortraitKeypad were brought in line with the docs on 2026-12-19, including ⋯ beside the rings in portrait, 64 dp keys in portrait, `radius-md` for every key, and Undo in the same corner in landscape.

## Goals / Non-Goals

**Goals:**

- Which layout and key size a window gets is a pure function, tested on the JVM for all window sizes.
- Both inputs share one path through the view model, one tap rule and one place for Moments.
- The first migration is proven with data that the released version really writes.

**Non-Goals:**

- A general settings system. The table holds keys and texts; what each key means is decided where it is used.
- Keypad layouts for tablets. The Keypad fills the width it gets.

## Decisions

### 1. One table for device settings, schema version 2

`1.sqm` adds one table and touches no other:

```sql
CREATE TABLE settings (
  key TEXT NOT NULL PRIMARY KEY,
  value TEXT NOT NULL
);
```

A small `SettingsStore` in `store` reads and writes the input method as a fixed string, `board` or `keypad`, through `Codec`. No row, or a value it does not know, means Board input. The next change adds the colour theme as a further key, without another migration.

*Alternatives:*

- *Taking the input method of the last Dart.* Needs no migration, but forgets a switch that was not followed by a Dart.
- *Android's DataStore or SharedPreferences.* A second storage and a new dependency, outside the code shared with iOS, for two or three values. The database is already in the backup rules.

### 2. The migration is tested with data from version 1

`verifyMigrations` compares schemas only. So a JVM test works on real data:

1. **Frozen data.** Before the schema changes, the store code of 0.2.0 writes a database: two Profiles, a finished Match, and a Match open after two Darts of a Visit. The open Match has Darts from the board with positions, a Bust and an Undo behind it, and a Guest with a name. Its rows are kept as `version-1.sql` in the test resources, as plain `INSERT` statements that a reviewer can read.
2. **Migrate.** The test copies `1.db` to a temporary file, runs `version-1.sql` on it, and calls `Schema.migrate` from 1 to the current version.
3. **Check the rows.** Every row of the four old tables is the same before and after.
4. **Check through the app's eyes.** `MatchStore` and `ProfileStore` load the same Profiles, the finished Match with its result, the remembered setup, and the open Match with its scores, Darts, positions and Side to throw. The expected values are written out in the test.
5. **Play on.** The third Dart is entered with the Keypad, then the Match is played to its end, closed, reopened and loaded again.

The fixture is never regenerated: it stands for what is on people's phones. A later migration adds its own `version-N.sql`, and the test runs for each.

On Android, `AndroidSqliteDriver` runs the migration when it opens the file. That path is checked once on the emulator by installing the new debug build over a debug build of 0.2.0 (task 5.2), and once on Paul's phone in the same way (tasks 5.3 and 5.4). Debug builds have their own application ID, `de.scoremate.app.debug`, so the Play version and its data are not touched. The "Update check" with the Play versions stays on top of both, before v0.3.0.

*Alternative:* filling version 1 with today's `MatchStore`. Rejected: that code changes over time, so the test would slowly stop testing old data.

### 3. Ring and input method live in the view model

- **Input method:** read from `SettingsStore` together with the Match, so the board never flashes up before the Keypad. `switchInput()` changes the state at once and saves in the background. If saving fails, the switch still holds for this screen and a warning goes to the local log.
- **Ring:** its own `StateFlow`, not a field of `MatchUiState`. `show()` replaces that state after each save, and a ring chosen in the meantime would be lost.
- **Order of quick taps:** a key takes the ring and sets it back to Single in the same call, before the Dart goes into the queue. "Treble, 20, 20" is therefore always T20 and 20, however long saving takes. If a Dart is then not saved, the ring stays on Single and the player chooses it again.
- **One path:** `Input.Tap` becomes `Input.Throw(dart, method, position)`. Core call, saving, Moment and haptic are shared. Keypad Darts give no board mark, because marks are built from positions.

*Alternative:* the ring as UI state in the composable. Rejected: it would have to be saved across rotation and reset on Undo from outside, and the order of quick taps could not be tested on the JVM.

### 4. One tap rule for both inputs

`detectTaps` moves out of `DartBoard` into its own file and is used by the keys as well. Material's clickable would accept a finger that slides within one key, and the Keypad reaches the screen edges where the system bars are swiped in. The keys get their role, label and click action for TalkBack by hand, and report "pressed" for the shape morph from `radius-md` to one step rounder.

The rings are ordinary Material toggle buttons in the connected button group (`ButtonGroupDefaults`, part of the version in use): a wrongly chosen ring enters nothing.

### 5. Key sizes and the choice of layout

All rows share the space by one rule. From the smallest to the full size, every row grows by the same share:

| Row | Smallest | Full size |
|---|---|---|
| Rings (and ⋯, always 48 dp) | 48 dp | 52 dp |
| Number keys, four rows | 48 dp | 64 dp |
| 25, Bullseye, Miss in portrait | 48 dp | 56 dp |
| 25, Bullseye, Miss, Undo in landscape | 56 dp | 56 dp |
| Five gaps | 8 dp | 8 dp |

In portrait 8 dp stay free below the Keypad, in landscape 12 dp above and below, which is where ⋯ and Undo sit beside the board. `matchLayoutFor` gets the input method and compares with the space that input needs:

| Layout | Board | Keypad |
|---|---|---|
| Landscape | width ≥ 606, height ≥ 262 | width ≥ 616, height ≥ 360 |
| Portrait | width ≥ 262, height ≥ 618 | width ≥ 304, height ≥ 692 (64 dp keys from 768) |
| Compact portrait | width ≥ 262, height ≥ 422 | width ≥ 304, height ≥ 496 (64 dp keys from 572) |
| Compact portrait with the notice | anything else | anything else |

These are usable sizes in dp: in portrait without system bars, in landscape the full height, because the bars are hidden. **What this gives on real sizes:**

| Window | System bars (status + navigation) | Usable height | Layout with the board | Layout with the Keypad | Number keys |
|---|---|---|---|---|---|
| 360 × 640 | 24 + 48 (three buttons) | 568 | compact row | compact row | 63 dp |
| 360 × 740 | 24 + 24 (gestures) | 692 | large cards | large cards, exactly at the limit | 48 dp |
| 360 × 740 | 24 + 48 (three buttons) | 668 | large cards | compact row | 64 dp |
| 411 × 914 | 49 + 24 (gestures) | 841 | large cards | large cards | 64 dp |
| 411 × 914 | 49 + 48 (three buttons) | 817 | large cards | large cards | 64 dp |
| 640 × 360 | hidden | 360 | landscape | landscape, exactly at the limit | 48 dp |
| 914 × 412 | hidden | 412 | landscape | landscape | 60 dp |

- The 49 dp status bar was measured on the emulator `Pixel_6_API_36.0` (camera cutout). 24 dp for the others is Android's standard without a cutout, and 24 and 48 dp are its usual navigation bars.
- **Paul's Pixel 11 Pro** has 1280 × 2856 px. At the default display size that should be about 427 × 952 dp, so some 850 dp are usable: large cards and 64 dp keys, with more than 80 dp to spare before the keys shrink. Paul confirms it on the phone (task 5.4).
- The limits are compared with a tolerance of one pixel, as the board does, so that rounding does not decide at 360 and 692 dp.
- The same card width is used for both inputs in landscape, so switching moves nothing but the input area.

*Alternatives:*

- *A flatter arrangement for low windows,* such as ten numbers in a row. Rejected with Paul: a second arrangement has to be learned, for a rare case.
- *Compact row as soon as the keys are smaller than 64 dp.* Rejected: the large score matters more from the oche than the last few dp of a key.

### 6. Where the Keypad sits, and what lies over it

The Keypad takes the board's place in the layout. In portrait it sits at the bottom of that area, in thumb reach; space that is left over stays above it. It has no panel behind it, as on the artboard; the notice keeps the panel that the board's notice has.

`MomentView` stays as it is. It places itself in the input area and sizes the 180 shape by the board that would fit there, which the smallest Keypad area (304 × 336 dp) always allows. A tap on a ring clears the current Moment in the view model, as an Undo does.

While the Match-winning Checkout awaits confirmation, the Keypad is disabled and dimmed, so "Bestätigen" is the only filled `primary` button.

### 7. Words

| | German | English | Spanish (for review) |
|---|---|---|---|
| Menu, to the Keypad | Zum Zahlenfeld wechseln | Switch to keypad | Cambiar al teclado numérico |
| Menu, to the board | Zur Dartscheibe wechseln | Switch to dartboard | Cambiar a la diana |
| Notice | Fenster zu klein für das Zahlenfeld | Window too small for the keypad | Ventana demasiado pequeña para el teclado numérico |
| Rings | Single, Double, Treble | Single, Double, Treble | Simple, Doble, Triple |

"25" and "Bullseye" are the notation of the route list, the same in every language. "Miss" exists already. The design README notes "Zahlenfeld" as the German UI word, next to "am Zug".

## Risks / Trade-offs

- **[The migration damages real data]** → It only adds a table. The test of decision 2, the checks with debug builds on the emulator and the phone, and the "Update check" before v0.3.0 cover it.
- **[A backup of version 2 is restored by version 1]** → Play offers no way back to a lower versionCode, so this needs a manual install. Not handled.
- **[The Keypad is chosen in a window that fits only the board]** → The notice appears although the board would fit. ⋯ stays, so the switch is two taps away. Switching by itself would surprise the player and change the remembered choice.
- **[On phones of about 620 to 690 dp usable height, switching also changes the score area]** → The board gets large cards there and the Keypad the compact row. Accepted: smaller keys would break the 48 dp rule.
- **[A Moment hides keys for up to a second]** → Taps go through, and the next Dart, Undo or ring ends it.
- **[Keypad Darts have no position]** → They are missing from later heatmaps. That is the domain decision for this input ([domain-decisions.md](../../../docs/domain-decisions.md#entering-darts)).

## Migration Plan

The migration from schema version 1 to 2 runs when the app first opens the database after the update. It is part of v0.3.0, which follows after the settings change. Until then `main` carries the new schema only in debug builds. A broken release is fixed by a new one with a higher versionCode.
