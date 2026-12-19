# Design

How ScoreMate looks and behaves. This folder is the source of truth for design rules and behaviour. The Claude Design artifacts (the design system and the screen canvas, linked below) are the visual sketchbook: they show what the rules here describe, and where the two disagree, this folder wins and the artifact gets fixed.

- [navigation.md](navigation.md): Spaces, tabs, the Play screen and settings
- [match-screen.md](match-screen.md): setup, the Match screen in portrait and landscape, Board and Keypad input, the summary
- [moments.md](moments.md): Bust, 180, Leg won and Match won, motion and haptics
- [tokens.json](tokens.json): colours, type, spacing, radii and sizes for all eight themes. It is a copy of the design system's tokens and the source for the Kotlin theme. Once the theme exists in code, the code is the truth and this file is updated from it, not the other way round.

Sketchbook: [design system](https://claude.ai/artifact/5EZ1FgYsDC3hyAPFqjdvpP) and [screens](https://claude.ai/artifact/8C6vLFEGRV7pPunFS4Wks6).

## The two rules

Every screen is checked against both:

1. **Clean and minimal.** Nothing on a screen that is not needed right now. If a screen needs explaining, it has too much on it.
2. **Intuitive, with as few taps as possible.** The most common path is the shortest one, and nothing asks for a confirmation that Undo could replace.

## Foundations

- **Material 3 Expressive**, in the style of current Google apps on Android: springs, shape morphs, tonal surfaces.
- **Font:** Google Sans Flex, bundled in the app with its licence text (no downloadable fonts: they need Play Services, see [ADR-0003](../adr/0003-kotlin-everywhere.md)). Tabular figures for every score.
- **Icons:** Material Symbols Rounded, weight 400, fill 0 (fill 1 for a selected tab). No emoji.

### Colour

- Four colour themes, each dark and light: **indigo** (default, `#4F5BD5`), green (`#309F6A`), amber (`#E8A400`), slate (`#5E6B7D`). Dark is the default; light is a choice in settings. All four ship in version 1.
- Colours live in one central theme in code. No screen hard-codes a colour, and every screen must work in all eight themes.
- Paint on `surface`; lift panels with `surface-container-*`, never with shadows.
- At most one filled `primary` button per screen (two only when they are alternatives). Everything else is tonal or text.
- The Side to throw sits on `primary-container`, the waiting Side on `surface-container`.
- `tertiary` is reserved for Moments: seeing it means something happened. `error` is for Bust and destructive actions only.
- Text meets 4.5:1 contrast in every theme.

### The board

- A stylised board with widened Double and Treble rings (at least 27 px wide) and an enlarged Bullseye, in real dartboard colours that never change with the theme: Singles black and cream, Doubles and Trebles red and green, Single Bull green, Bullseye red, numbers white on black.
- The board is drawn from the core's board table, so the segment a player sees is the one that counts ([ADR-0005](../adr/0005-dart-positions-on-a-real-board.md)).
- Each Dart of the Visit is marked with a dot in `primary`.

### Type, shape, spacing

- Styles: `score-xl` (remaining score of the Side to throw, never below 72 px on a phone, except for four digits on a narrow landscape card; the compact row of [small windows](match-screen.md#small-windows) uses `score-md` instead), `score-md`, `headline`, `title`, `body`, `label`, `caption`.
- Spacing `space-1` (4) to `space-8` (32); screen edges `space-4`; keys `space-2` apart.
- Corners: `radius-sm` for Dart slots, `radius-md` for keys and cards, `radius-lg` for panels and sheets, `radius-full` for buttons and chips. Pressed keys morph one step rounder.
- Every touch target is at least 48 px.

## Words

- One set of strings in German, English and Spanish from the first screen. The app follows the phone's language, so it has no language setting.
- Domain words exactly as in the [glossary](../../GLOSSARY.md): Match, Leg, Visit, Dart, Side, Starter, Bull-off, Checkout, Bust, Bullseye, Profile. Never "Runde", "Aufnahme", "Wurf", "Turn" or "Bull". The German UI says "am Zug" for the Side to throw and "Zahlenfeld" for the Keypad; code, specs and the glossary say "Keypad".
- Sentence case, verbs first on buttons ("Starten", "Revanche", "Rückgängig"). *Du* in German, informal *tú* in Spanish.
- No emoji, no exclamation marks. Moments speak through shape, motion and haptics.
- Numbers are always formatted by the core: averages show two decimals in the language's style (64,20 in German, 64.20 in English).

## Store listing

Not needed before the first release. Then:

- Store title "ScoreMate: Darts Scorer", translated for German, English and Spanish. The name under the icon stays "ScoreMate" in every language.
- Store texts live in the repository as Fastlane metadata (`fastlane/metadata/android/<language>/`), which F-Droid reads too.
- "ScoreMate" is already used by unrelated apps on Google Play (none for darts), which the title's suffix sets apart.
