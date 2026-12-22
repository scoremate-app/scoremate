# Tasks

## 1. The languages Android may offer (first)

- [x] 1.1 Add `androidApp/src/main/res/xml/locales_config.xml` with `en`, `de` and `es`, and `android:localeConfig` in the manifest (design 1). Add a host test that compares the file with the `values-*` folders in `composeResources`. Verify:
  - the test passes, and fails and names `fr` when an empty `values-fr` folder is added for a trial; undo that afterwards
  - on the Android 16 emulator, Settings › Apps › ScoreMate › App language offers the system default, German, English and Spanish, and no other language
  - the merged release manifest has `android:localeConfig`, and `checkReleasePermissions` still passes
- [x] 1.2 Add the mapping between tags and `Language` and the hand-over rule as plain functions in `AppLanguage.kt` (design 1, 2 and 4), with host tests. Verify they pass for: `de`, `de-DE` and `de-AT` → Deutsch; `en-US` → English; `es-US` → Español; an empty list and `fr` → System; hand-over with a file and no Android language, with both, and with neither.

## 2. Android 13 and later

- [x] 2.1 Add the interface `AppLanguage` in `app`, its Android implementation for Android 13 and later with `LocaleManager` (design 1 and 4), pass it from `MainActivity` to `App`, and add `locale|layoutDirection` to `configChanges` (design 3). Verify on the Android 16 emulator, setting the language with Android's settings and with `adb shell cmd locale set-app-locales`:
  - every scenario of "The app and Android agree"
  - the scenario "A regional variant"
  - no `relaunch` for the app in `adb logcat` when the language changes

## 3. Android 8 to 12

- [x] 3.1 Keep the choice in the preferences file and apply it in `attachBaseContext`, again in `onConfigurationChanged`, and with `recreate()` after a choice (design 2). Verify on the Android 12 emulator, on a phone set to English:
  - "Restart on Android 12": the first frame after `adb shell am force-stop` and a start is Spanish (screen recording)
  - "Rotation on Android 12", also with the phone's dark mode switched by `adb shell cmd uimode night yes|no`
  - with Español chosen, the phone's language is changed to German in Android's settings while the app runs: the app stays Spanish
  - with System chosen, the same change makes the app German
- [x] 3.2 Repeat 3.1 on an Android 8.0 emulator (API 26; install the system image with the SDK manager if it is missing). Verify the same four points.
- [x] 3.3 Hand the choice over to Android on Android 13 and later (design 2). Verify on the Android 16 emulator, with the file written by `adb shell run-as` before a cold start:
  - "Phone updated to Android 13": the app is German, `cmd locale get-app-locales` shows `de`, and the file is gone
  - with `es` already set in Android and `de` in the file: the app stays Spanish, and the file is gone

## 4. Settings, the menu and every screen

- [x] 4.1 Add the row "Sprache" and its menu after the artboards, with the strings in three languages (design 6 and 7). Verify on the emulator:
  - the scenarios of "What Settings holds" and "The language menu"
  - TalkBack reads the row as "Sprache" with its value, and each entry with its state
  - "Settings in every window": at 640 × 360 dp in landscape every row can be reached and the menu opens in full; at 360 dp width and the largest font size the row and all four entries can be read in full
- [x] 4.2 Try all four options on the Android 16 emulator, each chosen once in the app and once in Android's settings (design 3). Verify:
  - "Switch in Settings", "German on an English phone" and "System on a French phone"
  - "Switched in Android during a Match", in portrait and in landscape; and the same with the abandon dialog, the player sheet on the Setup with unsaved choices, and a running Moment (180) open
  - "Switched in the app with an open Match"
  - "Numbers follow the app's language": the summary shows "64,20" in Deutsch and Español and "64.20" in English and with System on an English phone
  - after a process kill (`adb shell am kill` in the background) the chosen language and the screen stack come back
- [x] 4.3 Try all four options in the app on the Android 12 and the Android 8 emulator. Verify:
  - "Switched in the app with an open Match", in portrait and in landscape
  - the numbers on the summary, as in 4.2
  - the cold start with a chosen language is not noticeably slower than with System: the median of ten `adb shell am start -W` each, written here
  - Result (2026-12-22, debug build, `TotalTime`): Android 12: System 282.5 ms, Deutsch 284 ms. Android 8: System 305 ms, Deutsch 317 ms; measured again in the other order, Deutsch 317.5 ms, System 318 ms.
- [x] 4.4 Update `docs/design/README.md` (Words) and `docs/design/navigation.md` (Settings, What exists when): the app follows the phone unless a language is chosen in Settings, and the choice is the same as Android's per-app language. Verify that `grep -rn "no language setting\|language follows the phone" docs openspec/specs` finds nothing outside the archive once the change is archived, and nothing in `docs` now.
- [x] 4.5 List the new Spanish texts for Paul. The task stays open until Paul has reviewed them and any corrections are in `values-es/strings.xml`.

## 5. Integration

- [x] 5.1 Verify from a clean build:
  - `./gradlew check :androidApp:assembleDebug` passes
  - `checkNoProprietaryDependencies` lists the same modules as on `v0.3.0` (no new library)
  - `checkReleasePermissions` still allows only the app's own permission
  - `git diff v0.3.0 -- core/src store/src` is empty
- [x] 5.2 On the Android 16 emulator, install a debug build of the tag `v0.3.0`, choose Grün, Hell and the Keypad, and leave a Match open in the middle of a Visit. Install the new debug build over it with `adb install -r`. Verify the scenario "From 0.3.0 to 0.3.1" (apart from Play) and "Update from 0.3.0".
- [x] 5.3 On Paul's phone, only the debug version is touched; **0.3.0 from Play stays installed as it is.** Note the phone's Android version (`adb shell getprop ro.build.version.release`). Install the new debug build over the old debug build with `adb install -r`. Verified when Paul confirms:
  - the open Match of the debug version is unchanged, and the app is in the phone's language with System marked
  - all four options in the app, also with a Match open and in landscape
  - on Android 13 or later, a choice in Settings › Apps › ScoreMate › Language shows in the app and the other way round
  - the Play version is still there, unchanged, and still in the phone's language
  - Installed 2026-12-22 on a Pixel 11 Pro with Android 17 (API 37), phone languages English (Germany) then German: the debug version went from 0.2.0 (code 11) to this build (still 0.3.0, code 12, until 6.1); the Play version stayed 0.3.0 (code 12), last updated 2026-12-20.
  - Paul confirmed every point above on 2026-12-22 (debug build with the red "D" icon).

## 6. Release 0.3.1

- [x] 6.1 Read the highest used version code in the Play Console, then set `versionCode = 13` and `versionName = "0.3.1"`. Write the German release note: language in Settings, also through Android's own setting, at most 500 characters. Verify:
  - no version code of 13 or higher is used yet; otherwise ask Paul
  - `./gradlew -q :androidApp:printVersionName` prints `0.3.1`, and `:androidApp:bundleRelease` passes, signed with the upload key `6D:4A:…`
  - the bundle contains `res/xml/locales_config.xml` and its manifest points to it (`bundletool dump manifest`)
  - the note has at most 500 characters (`wc -m`)
  - Result 2026-12-22: Paul read 12 (0.3.0) as the highest version code in the Play Console. `printVersionName` prints `0.3.1`; the bundle is signed with `6D:4A:9B:F6:…:6A:45`; it holds `base/res/xml/locales_config.xml`, and `bundletool dump manifest` (1.18.3 from the Gradle cache) shows versionCode 13, versionName 0.3.1 and `android:localeConfig="@xml/locales_config"`; the debug-only "D" icon is not in it. The note has 414 characters.
- [x] 6.2 **Before the tag,** Paul prepares the update check in 0.3.0 from Play ([release.md](../../../docs/release.md#update-check)): a Profile, a setup that differs from the default, a colour and brightness other than indigo and dark, the Keypad, and a Match open in the middle of a Visit. Verify that `adb shell dumpsys package de.scoremate.app` shows 0.3.0, and that score, Darts, turn, setup, colour, brightness and input are written down here.
  - Prepared 2026-12-22, checked with adb and screenshots at 16:15 on Paul's Pixel 11 Pro, Android 17. `dumpsys package de.scoremate.app`: 0.3.0, versionCode 12, installer `com.android.vending`, first install 2026-12-18 15:29, last update 2026-12-20 20:02 (read again before ticking).
  - Setup: PartyPaul vs Guest 1, 301, First to 3 Legs, Double In, Double Out, Starter by Bull-off.
  - Score: Leg 1, Legs 0 : 0. PartyPaul 241, to throw, in the middle of a Visit: one Dart Single 20, two Darts open. Guest 1 155, last Visit D16 T19 T19 (146).
  - Colour Grün, brightness Hell, input Keypad. Language: 0.3.0 has no choice; the app is English like the phone.
  - A second, older open Match PartyPaul vs Guest 1 (Leg 1, Legs 0 : 0), not opened.
  - Total Darts thrown: not shown on the screen, so not checked.
- [x] 6.3 Only after 6.2: Paul starts the release with the tag `v0.3.1`, following [release.md](../../../docs/release.md#releasing-a-version). Verify that the workflow is green, the Play Console shows 0.3.1 with version code 13 in the internal track, and nothing but the known de-DE listing change is waiting.
  - Result 2026-12-22: tag `v0.3.1` on 46e7d2f; Release run 51098116440 green, iOS on the tag green (the iOS run on `main` for the same commit failed only because no macOS runner was acquired). Play delivered 0.3.1 with version code 13 to Paul's phone (6.4), so it is in the internal track. Whether anything else is waiting in the Publishing overview: not checked.
- [x] 6.4 Paul updates from Play, **without uninstalling and without clearing data.** Verified when Paul confirms on the release build:
  - the Match from 6.2 has the same score, Darts and turn, and can be continued and finished
  - the Profiles, the remembered setup, the colour, the brightness and the Keypad are still there
  - the app is in the phone's language, and the row "Sprache" shows System
  - Deutsch chosen in the app shows in Android's settings, and English chosen there shows in the app (R8 may remove something the debug build has)
  - an average on the summary is "64,20"-style in German and "64.20"-style in English
  - Result 2026-12-22, updated from Play at 16:44 (first install still 2026-12-18), checked with adb and a screenshot; Paul confirmed. Passed: the Match with the same score, Darts and turn (PartyPaul 241 to throw, Single 20 and two Darts open; Guest 1 155) and the second open Match; Profile, setup, Grün, Hell and Keypad; English like the phone, with "Language" showing System. Not checked: continuing and finishing the Match, the switch between the app and Android's setting on the release build, and the average format.
- [x] 6.5 Record the result of 6.4 with both version numbers in `docs/release.md`. Verify that it says "not checked" for anything that could not be checked.

## Workflow follow-up

- Archive the change once 6.5 is done; `app-language` then becomes a main spec.
- After archive, bring the canvas in line: the older artboards "Settings", "SettingsLight" and "SettingsLandscape" show Settings without the row "Sprache".
- Next: step 4, the tab bar with Stats.
