# Proposal

## Why

ScoreMate has exactly one look, indigo and dark. In a bright pub or garden a dark screen is hard to read, and the design promises four colours, each dark and light, for version 1. This change brings them, together with the first Settings screen, and closes step 3 as v0.3.0. Paul approved the sketches on 2026-12-20: [Settings](https://claude.ai/artifact/8C6vLFEGRV7pPunFS4Wks6#artboard-Settings), [light](https://claude.ai/artifact/8C6vLFEGRV7pPunFS4Wks6#artboard-SettingsLight), [landscape](https://claude.ai/artifact/8C6vLFEGRV7pPunFS4Wks6#artboard-SettingsLandscape), [Licences](https://claude.ai/artifact/8C6vLFEGRV7pPunFS4Wks6#artboard-Licenses), Play [dark](https://claude.ai/artifact/8C6vLFEGRV7pPunFS4Wks6#artboard-PlayDark), [light](https://claude.ai/artifact/8C6vLFEGRV7pPunFS4Wks6#artboard-PlayLight) and [amber](https://claude.ai/artifact/8C6vLFEGRV7pPunFS4Wks6#artboard-PlayAmberDark), and the [light Match screen](https://claude.ai/artifact/8C6vLFEGRV7pPunFS4Wks6#artboard-PortraitLight).

Every library in the app also asks that its licence is passed on with the app. So far only the font's is. The Settings screen is the place for it.

## What Changes

- **Settings screen,** opened by a gear at the top right of Play, directly and without a menu. It holds colour, brightness, and below them two quiet rows: Licences and Version.
- **Four colours** (indigo, green, amber, slate), **each dark and light.** Brightness is System, Dark or Light. A tap applies at once; there is no save button. Without a stored choice the app is indigo and dark.
- **The start follows the choice:** no flash of the wrong colours, and system bar icons that can be read in both brightnesses. One limit stays: on Android 8 to 11, a dark window may show briefly when Light is chosen.
- **Three colour rules,** because the eight variants showed where today's roles are too weak:
  - Dart dots on the board always use the light tone of the chosen colour. Today's role would leave them at 2.2:1 on black fields in light variants.
  - "Starten" on the "Wie zuletzt" card has inverted colours: the card's text colour as fill, the card's colour as text.
  - Chosen options use `secondary`: in chips, in connected groups and for the chosen Profile in the player sheet. Today's role is as weak as 1.05:1 against what is next to it. The avatar in the chosen Profile's row gets the two colours the other way round. Single, Double and Treble on the Keypad keep `primary`.
- **A licence list that keeps itself correct.** It is made from the app's real dependencies at build time with [Licensee](https://github.com/cashapp/licensee) (Apache-2.0). `check` fails when a library has a licence that is missing or not allowed. Only the font and the symbols are listed by hand, and a test fails for a font file without a licence text.
- **An automatic contrast test** for all eight variants; its limits are below.
- **Bug fix:** at the largest font size, "Legs 0" is no longer cut off on the large cards in portrait. The same goes for the total of the Visit in portrait ("180" showed as "18") and for "Bullseye" in the Dart slots in landscape. Names on the landscape cards no longer break inside a word. These faults are already in 0.2.0.
- **Release 0.3.0** with version code 12. Its German release note covers the Keypad and the colours. The [update check](../../../docs/release.md#update-check) is done for the first time, with an open Match in 0.2.0 from Play.

### Contrast limits

Text needs 4.5:1. Everything else that has to be seen needs 3:1. "Lowest" is the weakest of the eight variants, computed from [tokens.json](../../../docs/design/tokens.json) on 2026-12-20.

| What | Limit | Lowest |
|---|---|---|
| Every text colour on the background it is made for | 4.5:1 | 4.53 |
| Dart dot on the board's black | 3:1 | 10.19 |
| Dimmed Dart dot on the board's black | 3:1 | 3.08 |
| The black ring of a dot in the current Visit, on cream, red and green | 3:1 | 3.49 |
| "Starten": the button against its card | 3:1 | 4.53 |
| "Starten": text on the button | 4.5:1 | 4.53 |
| Chosen option against an option that is not chosen (group) | 3:1 | 5.24 |
| Chosen chip against the page | 3:1 | 6.13 |
| Chosen Profile's row against the player sheet | 3:1 | 5.82 |
| The avatar in that row against the row | 3:1 | 6.43 |
| Chosen ring key (Single, Double, Treble) against the other ring keys | 3:1 | 4.62 |
| Text on a chosen option, the chosen Profile's name, and the letter in its avatar | 4.5:1 | 6.43 |
| Text on the chosen ring key | 4.5:1 | 6.46 |
| Text on the other ring keys | 4.5:1 | 4.53 |
| Text on an option that is not chosen | 4.5:1 | 11.12 |

The test proves the colour pairs, not what a screen does with them. So every existing screen is also looked at in all eight variants.

### What an update from 0.2.0 keeps

- Open Matches, Profiles and the remembered setup.
- There is no remembered input method to keep: 0.2.0 has no Keypad. After the update a Match opens with the board. A choice made in a build that already has the Keypad stays.
- There is no stored colour either, so the app looks as before: indigo and dark.

**Out of scope:**

- a language setting (the app follows the phone), a switch for vibration, and Board or Keypad input in Settings (it stays in the Match's ⋯ menu)
- Profile management and export (step 4), the Caller, a how-to-play page, and a themed app icon
- the Space switcher. When it arrives, Settings moves into its menu.
- changes to `core` and to the database schema

## Capabilities

### New Capabilities

- `settings`: the Settings screen: how it is opened, what it holds, and that a choice applies at once.
- `colour-themes`: the eight colour variants, following the system, the roles that make things readable, the contrast limits, and the look while the app starts.
- `licences`: which licences the app shows, where the list comes from, and when the build fails.

### Modified Capabilities

- `android-app`: the look is no longer fixed to indigo dark.
- `play-screen`: the top-right corner holds the gear, and "Starten" has inverted colours.
- `board-input`: the colour of the Dart dots.
- `match-screen`: the largest font size cuts nothing off on the portrait cards, nor the Darts and the total of a Visit, and no name breaks inside a word in landscape.
- `match-storage`: colour and brightness are remembered, and what an update from 0.2.0 keeps.
- `android-release`: the licence check is one of the checks a release must pass.

## Impact

- **Code:**
  - `app`: `theme/` (eight colour schemes), a new `settings/` with three screens, the gear on Play, `ui/Controls.kt`, the player sheet, the board's dots, `match/Scores.kt`, `App.kt`, `AppGraph`.
  - `store`: two more keys in `SettingsStore`.
  - `androidApp`: start themes, the first frame, `configChanges`, Licensee, version.
  - `core`: unchanged.
- **Stored data:** two more keys in the `settings` table. The schema stays at version 2.
- **Dependencies:** the Gradle plugin Licensee 1.14.1, which is not part of the app, and `kotlinx-serialization-json` to read the list (same project and version as the serialization library already in the app, Apache-2.0).
- **Permissions:** none added. The source code link opens the browser, which needs none.
- **Strings:** about 20 texts in three languages. Paul reviews the Spanish.
- **Docs:** the design README gets the three rules; navigation.md and release.md change.
