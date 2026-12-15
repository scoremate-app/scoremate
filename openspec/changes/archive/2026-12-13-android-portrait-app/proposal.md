# Proposal

## Why

The core can play, undo, abandon and replay a Match, but nobody can use it yet. Change (b) of step 2 delivers the first app you can hold: offline 1v1 X01 on Android in portrait, with Board input, Profiles, saving after every Dart, resuming, and a summary with Rematch. Paul can then play real Matches on his phone and judge the design on the device. Change (c) adds landscape and Moments afterwards.

## What Changes

- **Core (R22).** The rules this app needs and that the browser and server will need later go into the core:
  - **Rematch:** the setup of a Rematch, where the Side after the previous Match's first-Leg Starter starts.
  - **Profile names:** what a valid name is, and when two names are the same (ignoring case).
  - **The last Visit:** the Match state shows the most recently finished Visit (its Side, Darts and whether it busted), so the Match screen can show it dimmed without working out Visit boundaries itself.
  - **Android target:** `core` gains an Android target, and its common tests and golden cases also run there.
- **Android app, portrait only,** as a debug APK:
  - **Play:** the newest open Match as a large "Fortsetzen" card, the other open Matches below it as a compact list (newest first), "Wie zuletzt" (one tap to the last Match's Players and format), and "Neues Match".
  - **Setup:** one page of chips, pre-filled from the last Match (fixed defaults for the very first Match). Players are picked from Profiles, typed as a new name (which creates a Profile) or added as Guests. Starter by random draw or by a one-tap Bull-off result. The layout follows the new Setup artboards.
  - **Match screen in portrait:** scores, Dart slots, the Visit's total, Undo, the Checkout route pill, Board input drawn from the core's board table, the ⋯ menu with Abandon (with confirmation), the Match-winning Checkout dialog, and the back gesture returning to Play. The screen stays on.
  - **Summary:** result, winner, format, the 3-Dart Average per Player formatted by the core, **Revanche** and **Fertig**.
  - **Storage:** every accepted intent is written to SQLite (SQLDelight) before the screen moves on. A Match is resumed by replaying its intents through the core, and it survives the app being killed.
  - **Look:** Indigo dark only, Google Sans Flex bundled with its licence, strings in German, English and Spanish. The app has no INTERNET permission and no proprietary libraries. Android backup only end-to-end encrypted.
- **Build:**
  - New modules `store`, `app` and `androidApp`.
  - Versions: Android Gradle Plugin 9.4.1, Compose Multiplatform 1.13.0, SQLDelight 2.4.1, with Kotlin 2.5.0 unchanged and the Gradle wrapper set to 9.8.1, so Kotlin 2.5.0 has tested the whole combination.
  - CI gains a step that builds the debug APK.
- **Docs:** [navigation.md](../../../docs/design/navigation.md) gets the list of open Matches on Play. [match-screen.md](../../../docs/design/match-screen.md) notes that the app stays in portrait until (c). The Rematch and Profile-name entries in [domain-decisions.md](../../../docs/domain-decisions.md) shrink to pointers after archive.

**Out of scope:**

- landscape and Moments (change (c))
- Keypad input and Settings: the other seven themes and light mode (step 3)
- the tab bar, Stats, Match history, Profile management and export (step 4)
- release signing, CI secrets and the Play internal test track (a change of their own, right after this one)
- 3+ Sides, teams, Solo Matches and Afterplay; the core still accepts exactly two Sides of one Player each

## Capabilities

### New Capabilities

- `profile-names`: when a Profile name is valid and when two names count as the same, on every platform.
- `match-storage`: how Profiles and Matches are kept on the device: every accepted intent saved at once, Matches rebuilt by replay, open Matches by recency, the setup memory, and encrypted-only backup.
- `board-input`: how a tap on the drawn stylised board becomes a Dart with a real-board position that the core accepts, including Misses beside the board.
- `play-screen`: the Play screen: continue the newest open Match, the list of other open Matches, "Wie zuletzt" and "Neues Match".
- `match-setup`: the Setup screen: Players (Profiles, new names, Guests), Start score, format, In and Out Rule, Starter by draw or Bull-off, and pre-filling.
- `match-screen`: the Match screen in portrait: scoring, Undo, Checkout route, abandoning, the Match-winning Checkout dialog, leaving and resuming, the summary and Rematch.
- `android-app`: the app as a whole: identity, portrait lock, languages, theme and font, no network and no proprietary libraries.

### Modified Capabilities

- `x01-match`:
  - the Rematch setup
  - the Match state shows the last finished Visit
- `rules-parity`: Android joins the targets that must match every golden case exactly.

## Impact

- **Code:**
  - `core` gains the Android target (Kotlin's `com.android.kotlin.multiplatform.library` plugin), `MatchSetup.rematch()`, `ProfileNames` and `MatchState.lastVisit`.
  - New modules:
    - `store`: Kotlin Multiplatform, Android and JVM, with SQLDelight.
    - `app`: Kotlin Multiplatform with Compose Multiplatform. Only the Android target for now; the web target joins later.
    - `androidApp`: the application module (`de.scoremate.app`).
- **Dependencies:**
  - Android Gradle Plugin 9.4.1
  - Compose Multiplatform 1.13.0 with Material 3 (1.13.0), Navigation 3 (1.2.0) and Lifecycle ViewModel (2.11.0)
  - SQLDelight 2.4.1, with the Android driver and the JVM SQLite driver for tests
  - kotlinx-coroutines and kotlinx-serialization (for saving the screen stack)
  - AndroidX Activity Compose
  
  All are open source and none needs Play Services. `core` itself stays without dependencies.
- **CI:** `ci.yml` builds `:androidApp:assembleDebug`, and `./gradlew check` now also runs the Android host tests. `ios.yml` must stay green with the Android plugin applied to `core`.
- **Local:** `local.properties` (already created, git-ignored) points Gradle to `~/Android/Sdk`.
- **Docs:** `docs/design/navigation.md` and `match-screen.md` are updated in this change. The design canvas gained the artboards "Neues Match (Einrichtung)" and "Neues Match · Spieler wählen" for Paul to approve.
