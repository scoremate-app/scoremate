# Proposal

## Why

ScoreMate follows the phone's language and has no way to change it. Paul's phone is set to English, so the app is always in English, although Paul wants it in German. On 2026-12-22 Paul reversed the old rule "has no language setting" (spec android-app, "Three languages"; docs/design/README.md and navigation.md): the app keeps following the phone by default, and Settings gets a small language menu that stays in step with Android's own per-app language.

## What Changes

- **A row "Sprache" in Settings,** between the brightness and "Lizenzen". It shows the current choice. A tap opens a small menu with System, Deutsch, English and Español; each language is written in its own name. A tap in the menu applies at once, without a save button, like colour and brightness. Sketches: [Settings](https://claude.ai/artifact/8C6vLFEGRV7pPunFS4Wks6#artboard-SettingsLanguage), [the menu](https://claude.ai/artifact/8C6vLFEGRV7pPunFS4Wks6#artboard-SettingsLanguageMenu), [light](https://claude.ai/artifact/8C6vLFEGRV7pPunFS4Wks6#artboard-SettingsLanguageLight) and [landscape](https://claude.ai/artifact/8C6vLFEGRV7pPunFS4Wks6#artboard-SettingsLanguageLandscape).
- **System stays the default.** With System, the app does what it does today: German, English or Spanish after the phone, English for any other language.
- **One record of the choice.** On Android 13 and later it is Android's own per-app language, so Settings › Apps › ScoreMate › Language offers the same choice and both always show the same. On Android 8 to 12, which have no such setting, the app keeps the choice itself.
- **Numbers follow the app's language,** not the phone's: 64,20 in German and Spanish, 64.20 in English.
- **Nothing is lost by a switch.** On Android 13 and later the screen stays as it is, including an open Match, menu or dialog; only the words change. On Android 8 to 12 the switch rebuilds the screen once; Settings is shown again and every Dart is kept.
- **After the update from 0.3.0** nothing is chosen, so the app is in the phone's language as before.
- **Release 0.3.1** with version code 13, a German release note, and the [update check](../../../docs/release.md#update-check) from 0.3.0 on Play.

**Out of scope:**

- more languages, and regional variants of the three (Deutsch (Österreich) counts as Deutsch)
- languages written right to left
- the store listing, which stays German only
- changes to `core` and to the database schema

## Capabilities

### New Capabilities

- `app-language`: which language the app is shown in, where the choice is kept, how a choice applies, and that the app and Android always agree.

### Modified Capabilities

- `android-app`: "Three languages" no longer says the app has no language setting.
- `settings`: Settings holds the row "Sprache" with its menu.
- `match-screen`: the summary formats averages for the app's language, not the phone's.
- `match-storage`: what the update from 0.3.0 to 0.3.1 keeps.

## Impact

- **Code:**
  - `androidApp`: `MainActivity` (applying the language on Android 8 to 12, handing over to Android 13), a small class for the language in `androidApp`, `locales_config.xml`, `AndroidManifest.xml` (`localeConfig`, `locale|layoutDirection` in `configChanges`), version.
  - `app`: `SettingsScreen` (the row and its menu), `AppGraph` (the language passed in from `androidApp`), strings.
  - `store`, `core`: unchanged.
- **Stored data:** nothing in the database. On Android 8 to 12 one small preferences file with one key.
- **Dependencies:** none added.
- **Permissions:** none added.
- **Strings:** two texts in three languages ("Sprache", and "System" for the menu). The three language names are the same in every language. Paul reviews the Spanish.
- **Docs:** docs/design/README.md and navigation.md lose "no language setting"; release.md gets the result of the update check.
