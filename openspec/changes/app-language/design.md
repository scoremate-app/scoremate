# Design

## Context

- **Texts:** all texts are Compose Multiplatform resources in `app/src/commonMain/composeResources/values{,-de,-es}/strings.xml`. `androidApp/src/main/res` has no translated `values-*`.
- **How the texts find their language:** Compose Multiplatform 1.13 picks the language from `androidx.compose.ui.text.intl.Locale.current`, which on Android is `java.util.Locale.getDefault()`. It does not read the activity's `Configuration`. Seen in the bytecode of `components-resources-android` 1.13.0 (`DefaultComposeEnvironment`). Its environment also reads `isSystemInDarkTheme()`, and with it `LocalConfiguration`, so every text recomposes when the configuration changes.
- **Numbers:** `App.kt` passes `languageFor(LocalLocale.current.language)` to the summary. `LocalLocale` follows the activity's configuration.
- **Activity:** `MainActivity` is a `ComponentActivity` (no AppCompat). `configChanges` holds `orientation|screenSize|smallestScreenSize|screenLayout|uiMode`, so rotation and the phone's dark mode only recompose. Its theme `Theme.ScoreMate` and the 12 start themes derive from `@android:style/Theme.Material.NoActionBar`.
- **Store:** colour and brightness are in the `settings` table, read on `io` while the first frame is held. The database is never read on the main thread.
- **Backup:** the backup rules already include the `sharedpref` domain, with the same encryption rules as the database.

### Trial on 2026-12-22

In a throwaway clone of `main` (37df0af), debug build, on the emulators Pixel 6 with Android 16 (API 36) and Android 12 (API 31). The phone was set to English. The app language was set with `adb shell cmd locale set-app-locales`, which is what Android's own settings do.

Android 16, with only `locales_config.xml` and `android:localeConfig` added:

- (1) A cold start with the app language `de-DE` shows every text in German.
- (2) Switched to `es-ES` on Settings: Android rebuilds the activity (`relaunch` in the log). Settings is shown again, all in Spanish.
- (3) Switched to `de-DE` on the Match screen with one Dart thrown and the ⋯ menu open: the Match and the Dart stay (301, "20"), and the words are German. **The ⋯ menu was closed by the rebuild.**
- (4) The same with `locale|layoutDirection` added to `configChanges`: no rebuild (no `relaunch` in the log). The texts change to Spanish in place, and **the ⋯ menu stays open**, now in Spanish. Play and Settings were then switched to English and to the system default; every text followed.
- (5) Settings › Apps › ScoreMate › App language is offered. It lists the system default, then German, English and Spanish, each with its regions. Choosing "Deutsch (Österreich)" stores `de-AT`, and the app is German. When the app stores plain `de`, Android marks "Deutsch".

Android 12, with a trial version of decision 2 (the choice read from a file in `attachBaseContext`, applied with `applyOverrideConfiguration` and `Locale.setDefault`):

- (6) A cold start with Spanish chosen: the first frame is Spanish.
- (7) **Rotation resets `Locale.getDefault()` to the phone's `en_US`,** while the configuration passed in still says `es`. Setting the default again in `onConfigurationChanged`, before `super`, keeps every text in Spanish. Without it the texts would turn English on the next recomposition.
- (8) Choosing German and rebuilding the activity (triggered by changing the font size, which is not in `configChanges`): the app is German.

Not tried: Android 8 (no image on this machine), the phone's language changing while the app runs on Android 12, and numbers on the summary. All three are checked in the tasks.

## Goals / Non-Goals

**Goals:**

- One record of the choice, so the app and Android can never disagree.
- A switch keeps everything on the screen where Android allows it.
- No new library, permission or database key.

**Non-Goals:**

- A general way to add languages; more languages are their own change.
- Translating Android's own words that the app does not show (TalkBack's role names follow TalkBack's language anyway).

## Decisions

### 1. Android 13 and later: Android's per-app language is the only record

The app reads and writes `LocaleManager.applicationLocales` (framework API 33, no library). System is the empty list; the three languages are the plain tags `de`, `en` and `es`. The app stores nothing of its own there.

- `androidApp/src/main/res/xml/locales_config.xml` lists `en`, `de` and `es`, and the manifest points to it with `android:localeConfig`. Android then offers exactly these in its settings (trial 5).
- The file is written by hand. AGP's `generateLocaleConfig` reads only Android resources, and the texts live in Compose resources, so it would find none. A host test compares the file with the `values-*` folders of `composeResources`, so a fourth language cannot be added in one place only.
- The menu reads the current value when the activity starts and after every configuration change, so a choice made in Android while the app was in the background shows when the app comes back.
- Reading maps by the language alone: `de-AT` is Deutsch (trial 5). A tag of any other language, which only `adb` can set, is shown as System.

*Alternative:* the `settings` table, with the app pushing its value to Android. Rejected: two records that can drift apart, which Paul ruled out.

### 2. Android 8 to 12: one small preferences file

These versions have no per-app language, so the app's own record is the only one there.

- A preferences file `app_language` with one key `language` (`de`, `en` or `es`; no key means System).
- `MainActivity.attachBaseContext` reads it and, if a language is chosen, calls `Locale.setDefault` and `applyOverrideConfiguration` with only that locale set. Android then gives the activity's resources and every configuration it passes on (also on rotation) the chosen locale, so `LocalConfiguration`, `LocalLocale` and Android's own strings in Compose follow it.
- `onConfigurationChanged` sets `Locale.setDefault` again before `super`, because Android resets it on every configuration change (trial 7). The same path covers the phone's language being changed while the app runs.
- A choice writes the file, sets the default and calls `recreate()`. `applyOverrideConfiguration` can be called only once per activity, so a rebuild is needed. The choice is made only on Settings, where nothing but the language menu is open; Settings comes back from the saved back stack, and view models and the look stay in the process. `recreate()` waits until the activity's window has the focus again, that is until the menu's pop-up is gone: called at once, Android 12 on the emulator left the focus on the removed pop-up, and the next Back made the app not respond (found in task 3.1).
- **Handing over to Android 13:** on every start on Android 13 or later, if the file holds a language, the app gives it to `LocaleManager` unless Android already has one, and then deletes the file. After that, decision 1 alone applies.
- **Why a preferences file and not the `settings` table:** the language must be known before the activity has resources, so it is read on the main thread. The database is never read there. A preferences file of one key is small, and Android already backs it up with the same rules as the database. Reading the table asynchronously would need a second rebuild after every start with a chosen language.

*Alternatives:*

- *AppCompat* (`AppCompatDelegate.setApplicationLocales` with `autoStoreLocales`): Google's ready-made way, and inside it does the same as decisions 1 and 2. Rejected: it needs `AppCompatActivity`, so `Theme.ScoreMate` and the 12 start themes, whose names Android remembers, would have to derive from an AppCompat theme; and it brings a library with several more modules for about 40 lines of code.
- *Only Compose* (`LocalConfiguration` and `LocalContext` replaced inside `App`, choice in the database): no file and no rebuild, but the words Compose takes from the activity, such as the state names it gives TalkBack, would stay in the phone's language.

### 3. A switch happens in place on Android 13 and later

`locale|layoutDirection` joins `configChanges`. Android then sends the new configuration to the running activity instead of rebuilding it, and Compose recomposes in the new language. Open menus, sheets, dialogs and a running Moment stay (trial 4), as with rotation and dark mode today. `layoutDirection` has to be listed with `locale`, or Android still rebuilds the activity for a locale change.

The texts follow because Compose Multiplatform reads `LocalConfiguration` while it picks the language (Context). That is a detail of version 1.13, not a promise. If a later version stops reading it, some texts would stay in the old language until the next recomposition. Then the fallback is to take `locale|layoutDirection` out of `configChanges` again: Android rebuilds the activity, which was tried and works, but open menus close (trial 3). Task 4.2 checks this, and it is to be checked again with every update of Compose Multiplatform.

On Android 8 to 12, a switch made in the app rebuilds the activity (decision 2).

### 4. One small seam between `app` and `androidApp`

`app` stays free of Android code (it gets a web target later). It gets an interface:

```kotlin
interface AppLanguage {
    /** The chosen language, or null for System. */
    val chosen: StateFlow<Language?>
    fun choose(language: Language?)
}
```

`chosen` is a flow, not a function, so Settings also shows a change made in Android's settings that does not change the words, such as Deutsch to the system default on a German phone. The activity reads it again in `onStart` and `onConfigurationChanged` (changed during task 2.1).

`Language` is the core's existing `DE`, `EN`, `ES`. `MainActivity` makes the Android implementation (decisions 1 and 2) and passes it to `App`, next to `graph`; it needs the activity for `recreate()`. The mapping between tags and `Language`, and the hand-over rule, are plain functions in `commonMain` with host tests. The file `AppLanguage.kt` with `languageFor` is the natural home.

### 5. Numbers need no new code

`languageFor(LocalLocale.current.language)` stays. `LocalLocale` comes from the activity's configuration, which carries the app's language on every version: from Android on 13 and later, from `applyOverrideConfiguration` on 8 to 12. So numbers and texts follow the same choice. Task 4.2 checks "64,20" and "64.20" on the summary on both emulators.

### 6. The row and the menu

After the artboards "SettingsLanguage" and "SettingsLanguageMenu".

- **Row:** between the brightness and "Lizenzen", in the style of the "Version" row: "Sprache" on the left, the current value on the right in `on-surface-variant`, followed by the Material Symbol "arrow_drop_down" as the sign that a menu opens. At least 56 dp high; the whole row is the touch target. For screen readers it is one element, read as "Sprache, Deutsch".
- **Menu:** a `DropdownMenu` anchored at the right end of the row, on `surface-container-highest` like the other menus (README, Colour). Four entries in this order: System, Deutsch, English, Español. The chosen one has the check icon at the end. Each entry is at least 48 dp high and acts as a radio button for screen readers.
- **Names:** "Deutsch", "English" and "Español" are constants in code, the same in every language, so they are not in `strings.xml`. Only "Sprache" and the menu's "System" are texts.
- **Two taps** from Settings to a language: a connected group like the brightness would take one, but four entries do not fit a 360 dp row at the largest font size, and Paul asked for a small menu.

### 7. Words

| German | English | Spanish (for Paul to review) |
|---|---|---|
| Sprache | Language | Idioma |
| System | System | Sistema |

The menu's "System" is its own text (`language_system`), even though it has the same words as the brightness's "System" today, so one can change without the other.

## Risks / Trade-offs

- [A later Compose Multiplatform stops recomposing texts on a locale change] → Task 4.2 finds it; fallback in decision 3.
- [Android 8 behaves differently from Android 12] → `applyOverrideConfiguration` and `Locale.setDefault` exist since long before API 26, but the trial ran only on 12. Task 4.3 runs on an Android 8 emulator.
- [Reading the preferences file on the main thread at every start on 8 to 12] → one key in a tiny file. The start time is compared in task 4.3.
- [A choice on 8 to 12 cannot be saved] → the file is written with `apply()`, which changes the value in memory at once (so the rebuild already reads it) and writes the file in the background. Android does not report a failed write; the choice then holds until the app ends, like the look.
- [The hand-over to Android 13 cannot be tested by a real system update] → it is simulated on the Android 16 emulator by writing the file with `run-as` before the start (task 3.3).
- [Tags with a region set in Android] → mapped by language (decision 1), tested.

## Migration Plan

- Nothing changes in the database; the schema stays at version 2.
- After the update from 0.3.0, Android has no app language for ScoreMate (0.3.0 had no `localeConfig`, so Android did not offer one) and there is no preferences file, so the language is System.
- Before the tag, 0.3.0 from Play must still be on Paul's phone, with a Match open in the middle of a Visit and colour, brightness and input other than the default (task 6.2).
- Going back to 0.3.0 is not possible: Play does not offer lower version codes. A fault is fixed with a higher version.
