# Design

## Context

- **Theme:** `Theme.kt` holds one `ColorScheme`, `IndigoDark`, and `ScoreMateTheme` always uses it. All screens take their colours from `MaterialTheme.colorScheme`, so a second scheme needs no change in most of them. The other seven variants exist only in `docs/design/tokens.json`.
- **Store:** the `settings` table (schema version 2) holds keys and fixed strings; `SettingsStore` reads and writes the input method. 0.2.0 from Play has schema version 1 and no such table.
- **Start:** `MainActivity` uses a platform theme that is always dark and light system bar icons. `AppGraph` is built on first use; the database is never read on the main thread.
- **Screens:** the back stack is saved through the routes registered in `App.kt`. `orientation|screenSize|smallestScreenSize|screenLayout` are handled without recreating the activity; `uiMode` is not.
- **Licences:** the font's text lies in `composeResources/files/`; nothing shows it. `checkNoProprietaryDependencies` forbids some groups but does not look at licences.
- **Trial on 2026-12-20,** in a throwaway clone: Licensee 1.14.1 runs with Gradle 9.8.1 and AGP 9.4.1 on `:androidApp`. It finds 167 libraries in 44 groups, all Apache-2.0, the same for debug and release, and fails when Apache-2.0 is not allowed. A full `./gradlew check` and a release bundle built with it were not tried.

## Goals / Non-Goals

**Goals:**

- The chosen look is known before the first frame, without reading the database on the main thread.
- The colours that the contrast test checks are the ones the components use, not a second list.
- Nobody has to remember to update the licence list.

**Non-Goals:**

- Colours from the phone's wallpaper (dynamic colour), or a general settings framework.
- Running the app on a screenshot test tool. The eight variants are looked at once, by hand, with scripted screenshots.

## Decisions

### 1. Two keys in the existing table

`SettingsStore` gets `color_theme` (`indigo`, `green`, `amber`, `slate`) and `brightness` (`system`, `dark`, `light`), with the enums `ColorTheme` and `Brightness` in `store`. No row or an unknown text means indigo and dark. Each choice writes only its own key. No migration is needed; `2.db` stays as it is.

*Alternative:* a preferences file, which can be read faster at the start. Rejected: a second store with its own backup rules, and decision 3 makes the speed unnecessary.

### 2. One look for the whole process

`AppGraph` holds a `LookSettings` with a `StateFlow<Look?>` of colour and brightness. It is `null` until the stored choice is read on `io`. If reading fails, it becomes indigo and dark, with a warning in the log.

`choose(…)` changes the state first and then saves on `io`, in a scope that lives as long as the process. Saves run one at a time, each with the newest choice, so after quick taps the last one is stored. A failed save is logged, and the state keeps the choice, as `switchInput()` does.

*Why not in a view model:* the look outlives every screen, and leaving Settings right after a tap must not cancel the save.

### 3. The first frame waits for the look

- `MainActivity` starts the read in `onCreate` and holds the first draw with an `OnPreDrawListener` on its content view until the look is there. The phone keeps its start picture that long. This is Android's documented way and needs no library.
- **Android 12 and later** draw the start picture from a theme before any app code runs. `SplashScreen.setSplashScreenTheme` tells the system which theme to use next time. There are 12 such themes: four colours × System, Dark and Light. For System, the background comes from `values` and `values-night`. The app sets the theme with every choice and again at every start, because a restored backup brings the choice but not the system's note.
- The system remembers the theme **by its name.** So the names are fixed (`Start.Indigo.System` and so on) and never change. A name it cannot find falls back to the app's own theme, which is dark.
- **Android 8 to 11** use the activity's own theme. Its background becomes indigo dark instead of the platform's grey. With Light chosen, this window may show briefly; Paul accepted that.
- When the look is there, and at every change, the window's background is set to its `surface`, so no other colour shows through while rotating or resizing.

*Alternatives:* `androidx.core:core-splashscreen`: a further library, and it cannot know the choice earlier either. Reading the choice on the main thread: against the rule of the store, and a migration may run at that moment.

### 4. Dark or light while the app is open

`ScoreMateTheme(look)` picks one of eight schemes; for System it asks `isSystemInDarkTheme()`. `uiMode` joins `configChanges`, so a switch by the phone only recomposes, and dialogs, sheets and a running Moment stay. On phones without a dark mode `isSystemInDarkTheme()` is false, so System means light.

The system bar icons follow the scheme through `isAppearanceLightStatusBars` and `isAppearanceLightNavigationBars`, set beside `HideSystemBars` in `SystemBars.android.kt`. While the bars are hidden, their icons are light in every variant: Android lays a dark veil under swiped-in bars, and dark buttons of the three-button navigation cannot be read on it. `enableEdgeToEdge` puts back its first style at every change of the configuration, so a hidden view in the window sets the icons again after it. Sheets and dialogs are windows of their own, so they are checked separately (task 6.3).

### 5. Eight schemes in code, and roles with a name

The eight `ColorScheme`s go into `theme/ColorSchemes.kt`, with `background` = `surface` and `surfaceVariant` = `surface-container-highest` as today. From then on the code is the truth for them. A test compares them with `tokens.json`, so the two cannot drift apart unnoticed.

Roles that this change introduces get a name in `theme/`, each a pair of container and content:

| Role | Container | Content | Used by |
|---|---|---|---|
| chosen option | `secondary` | `on-secondary` | `ChoiceChip`, `ConnectedGroup`, the chosen Profile's row (`SheetRow`) |
| avatar on a chosen option | `on-secondary` | `secondary` | the avatar in the chosen Profile's row |
| option not chosen | `surface-container-high` (chip: `surface`, Profile: the sheet's `surface-container-low`) | `on-surface` | `ChoiceChip`, `ConnectedGroup`, `SheetRow` |
| chosen ring key | `primary` | `on-primary` | Single, Double, Treble on the Keypad, as today |
| ring key not chosen | `secondary-container` | `on-secondary-container` | as above |
| inverted button | `on-primary-container` | `primary-container` | "Starten" on the card, the Checkout route pill |

The avatar needs colours of its own in the chosen row: today's `primary-container` would have only 1.16:1 on `secondary` in light indigo. `Avatar` is also used on the Setup, where Player 1's is highlighted on a plain row; there it keeps `primary-container`. So the choice of colours is passed in, and `highlighted` alone no longer decides it.

The ring keys keep `primary` because they are keys that are pressed all the time, not a setting, and their contrast is sufficient.

The dot's colour depends on the colour but not on the brightness, so it becomes a value in `ScoreMateTokens`: the `primary` of the dark scheme.

Tonal buttons and filled Dart slots stay `secondary-container`. They are not choices.

The ⋯ menu in the Match and the menu "Mehr" in the Setup use `surface-container-highest`, as the dialogs do. Material's own role for menus, `surface-container`, is also the colour of the cards, and in the dark variants the menus hardly stood out (Paul, 2026-12-20).

### 6. The contrast test

A test in `commonTest` goes through all eight schemes and checks every line of the table in proposal.md. It uses the roles of decision 5 and the board's colours from `BoardColors`, so it checks what the components draw. The dimmed dot is mixed with the black below it at the board's own `DIMMED` value. Colours are compared as WCAG 2 defines it.

"Every text colour on the background it is made for" means:

- `on-x` on `x`, for primary, secondary, tertiary, error, their containers, and the surface
- `on-surface` and `on-surface-variant` on `surface` and on every `surface-container` step
- `primary` and `error` as text on the surfaces of dialogs, sheets and cards that use them

The outline of a chip that is not chosen is not in the test (1.62:1). Its text shows that it is there, and the limit applies to what tells options apart.

### 7. Settings, Licences and the licence text are three routes

`SettingsRoute`, `LicencesRoute` and `LicenceTextRoute(id)` are added to `App.kt` and to the saved routes. All three use the Setup's header with the back arrow and the `CentredColumn`; only the content below the header scrolls.

- **Gear:** a 48 dp icon button in Play's title row, the Material Symbol "settings". It scrolls with the title.
- **Colours:** four circles of 68 dp in the theme's `primary-container`, each in the app's current brightness; the chosen one has a ring in `primary` and a check. They act as radio buttons for screen readers, with the name as label.
- **Brightness:** the existing `ConnectedGroup`. Labels in it and below the circles shrink to their width (`OneLine`), for the largest font size.
- **Version:** `:androidApp` reads `versionName` from the installed package and passes it into `AppGraph`.

### 8. Licensee makes the list

Licensee is applied to `:androidApp`, the only module that knows everything in the app:

```kotlin
licensee {
    allow("Apache-2.0")
    bundleAndroidAsset.set(true)
}
```

- It reads the resolved runtime classpath of each variant and is part of `check`, so CI and the release workflow run it without any change.
- It puts its report into the app as an asset. `:androidApp` passes a function that reads it into `AppGraph`; the Licences view model calls it on `io` when the page opens.
- The report is read with `kotlinx-serialization-json`, tolerant of unknown fields, and grouped by licence and then by `groupId`. The reading is plain Kotlin in `commonMain` and tested with a small sample.
- An `allow` for another licence is added by hand, after checking that it fits GPL-3.0-or-later.
- The two BOMs on the classpath are only version lists, so Licensee leaves them out. The sketch counted them and showed 169; the app will show 167 plus what `kotlinx-serialization-json` adds.

**Licensee first:** task 1.1 proves it in the real project, including a full `check` and a release bundle. If it fails there, the work stops and Paul decides before anything is switched to AboutLibraries.

*Alternatives:*

- *AboutLibraries:* ready-made, but for Compose 1.13 with AGP 9 only a release candidate exists (15.4.0-rc01), and its own screen would not be used. It remains the second choice.
- *Google's oss-licenses plugin:* its screen is part of Play Services.
- *`org.json` from Android for reading:* no further library, but it does not run in the host tests.

### 9. Licence texts and the part kept by hand

The texts lie in `composeResources/files/licences/`, named after their SPDX identifier: `GPL-3.0-or-later.txt`, `Apache-2.0.txt`, and `OFL-1.1-google-sans-flex.txt`, which is the existing font file moved there, because the OFL text carries the font's own copyright line. The entries for ScoreMate, the font and the symbols are a short list in code.

Checked by tests and by `check`:

- every file in `font/` has an entry in that list, and its text exists
- the GPL text is the same as the repository's `LICENSE`
- every SPDX identifier in Licensee's report has a text. This is a small Gradle task `checkLicenceTexts` in `:androidApp`, because only there the report exists.

No library in the app brings a NOTICE file that would have to be shown as well. This was checked on 2026-12-20 in the 98 libraries that contain files; the others only point to them.

"Quellcode" opens the address through `LocalUriHandler`. If no browser is there, the error is caught and logged.

### 10. "Legs 0" at the largest font size

The row of name and Legs in `PortraitCard` is 52 dp high, for 28 + 16 = 44 sp of text. At a large font size the text needs more, and the second line is cut off. Both lines shrink by the same share, so that together they fit into the 52 dp. `TextAutoSize` is not used for the name, because it would also shrink a long name that is only too wide; such a name still ends with an ellipsis at its normal size. Up to the size at which 44 sp fit into 52 dp, nothing changes. The card's height is a constant that `matchLayoutFor` uses, so it must not grow: otherwise the board shrinks or the layout changes.

`CompactCards` and `LandscapeCard` use the same "Legs" line and are looked at too. If it is cut off there, it is fixed the same way.

**The Visit** has the same fault, found while looking at the screenshots and added after Paul's review:

- The total in the Visit row has a fixed width of 48 dp and did not shrink, so "180" showed as "18". It now shrinks to that width. The width stays fixed, so the Dart slots do not move when the total appears.
- In landscape, "Bullseye" in a Dart slot was cut off, because its smallest size of 6 sp grows with the phone's font size. The limit is now 3 sp, which is 6 dp at the largest font size: what the narrowest card (148 dp) needs.
- The total on the landscape cards takes the width it needs from the name and was never cut off.
- The name beside it broke inside words ("M" / "ax"), because `TextAutoSize` counts such a break as fitting. `fitName` now chooses size and lines itself: the largest size at which the words fit on two lines, down to 9 dp, then "…". The limit is in dp, so it does not grow with the phone's font size. At 9 dp "Maximilian" fits beside "180" on the 148 dp card at the largest font size. Screen readers always get the whole name.

### 11. Words

| German | English | Spanish (reviewed by Paul) |
|---|---|---|
| Einstellungen | Settings | Ajustes |
| Farbe | Colour | Color |
| Indigo, Grün, Bernstein, Schiefer | Indigo, Green, Amber, Slate | Índigo, Verde, Ámbar, Pizarra |
| Helligkeit | Brightness | Apariencia |
| System, Dunkel, Hell | System, Dark, Light | Sistema, Oscuro, Claro |
| Lizenzen | Licences | Licencias |
| Quellcode | Source code | Código fuente |
| Bibliotheken | Libraries | Bibliotecas |
| %d Module | %d modules | %d módulos |
| Version | Version | Versión |

Names of licences and libraries, and the licence texts, stay in English in every language.

## Risks / Trade-offs

- [Licensee stops working with a later AGP] → It is only used at build time and can be replaced without touching the screens; only the reading of the report changes.
- [Licensee fails with the full `check` or the release build] → Task 1.1 finds out before anything is built on it.
- [R8 or resource shrinking changes the names of the start themes] → The names are checked in the release bundle (task 4.2). In the worst case the start picture is dark.
- [Holding the first frame makes the start slower] → Only one small read happens before it. The start time is compared with 0.2.0 on the phone.
- [A screen uses a colour pair that the contrast test does not know] → All screens are looked at in all eight variants (group 6).
- [The test and the canvas drift apart] → The canvas is brought in line after archive, as after the last changes.

## Migration Plan

- The update from 0.2.0 runs the migration from schema version 1 to 2 that the Keypad change brought. This change adds no migration. It is the first time that the migration reaches a phone from Play, so the update check in `docs/release.md` matters more than usual.
- Before the tag, 0.2.0 from Play must still be on Paul's phone, with a Match open in the middle of a Visit.
- Going back to 0.2.0 is not possible: Play does not offer lower version codes, and 0.2.0 cannot open schema version 2. A fault is fixed with a higher version.
