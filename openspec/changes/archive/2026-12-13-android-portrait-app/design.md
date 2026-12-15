# Design

## Context

- **The repo today** has one Gradle module, `core`: Kotlin Multiplatform with JVM, JS, Wasm and iOS targets, no dependencies, no IO and no floating point, guarded by `scripts/check-no-float.sh`. Its API is `Match.start`/`Match.apply` with the intents Dart, Undo, ConfirmCheckout and Abandon, plus `Board`, `CheckoutRoutes` and number formatting. `MatchState` is replayed from the intent log.
- **Toolchain:** Kotlin 2.5.0 and JDK 25 locally and in CI. The Gradle wrapper moves from 9.9.3 down to 9.8.1 in this change (decision 1). The Android SDK is at `~/Android/Sdk` (platforms up to 36, build tools 36), with an emulator `Pixel_6_API_36.0`.
- **Fixed by earlier decisions:**
  - Compose Multiplatform, SQLite through SQLDelight, plain constructors instead of DI, minSdk 26, no Play Services, encrypted-only backup ([ADR-0003](../../../docs/adr/0003-kotlin-everywhere.md))
  - tap conversion ([ADR-0005](../../../docs/adr/0005-dart-positions-on-a-real-board.md))
  - app identity ([release.md](../../../docs/release.md))
  - the screens' behaviour ([docs/design/](../../../docs/design/))
- **The requirements** are in this change's specs.

## Goals / Non-Goals

**Goals:**

- A module layout that the browser client can join later without moving the UI or the strings.
- Every rule stays in `core`. The app only converts taps, draws, stores and navigates.
- Fast tests without an emulator for everything except the final manual check: storage, view models and tap conversion run on the JVM.

**Non-Goals:**

- A web or iOS target for the UI. The `app` module is multiplatform in shape, but has only the Android target.
- The other seven themes, motion and Moments, Keypad input.
- Release builds, signing and R8 tuning.

## Decisions

### 1. Versions

| Piece | Version | Why this one |
|---|---|---|
| Kotlin | 2.5.0 (unchanged) | |
| Gradle | **9.8.1** (from 9.9.3) | The highest Gradle that Kotlin 2.5.0 fully supports, so the whole combination is one Kotlin has tested. AGP 9.4 needs 9.6.0 or later. The wrapper's distribution checksum is pinned and verified against Gradle's published one. |
| Android Gradle Plugin | **9.4.1** | Kotlin 2.5.0 fully supports AGP 8.8.2 to 9.4.1. AGP 9.5.3 is newer but outside that range. AGP 9.4 needs Gradle 9.6.0 or later and builds against API 37 at most. |
| Compose Multiplatform | **1.13.0** (2026-12-01) | Newest stable release, built with Kotlin 2.4.20 and compatible with 2.5.0. It ships Material 3 1.13.0 (Jetpack Material3 1.5.0), Navigation 3 1.2.0 and Lifecycle 2.11.0. |
| SQLDelight | **2.4.1** (2026-10-06) | Newest stable release. It supports AGP 9's new DSL and built-in Kotlin, since 2.2/2.3. |
| compileSdk / targetSdk | 37.1 / 36 | Compose Multiplatform 1.13's Android artifacts require compileSdk 37.1 (found when building); AGP 9.4 supports API 37 and installs the platform itself. targetSdk stays 36. |
| minSdk | 26 | ADR-0003. |
| JVM bytecode | 17 | As `core` today; AGP 9.4 needs JDK 17 or later. |

The exact versions of kotlinx-coroutines and `androidx.activity:activity-compose` are the newest stable ones compatible with the above at implementation time. They go into `gradle/libs.versions.toml` like everything else.

*Alternative:* AGP 9.5.3. Rejected for now: Kotlin 2.5.0 does not list it as fully supported. When the next Kotlin release lists it, the bump is a separate one-line change.

### 2. Modules

```text
androidApp ──► app ──► store ──► core
                 └────────────► core
```

- **`core`** gains an Android target through `com.android.kotlin.multiplatform.library` (namespace `scoremate.core`), so its common tests and golden cases also run as Android host tests. Since Kotlin 2.5.0, the old `androidTarget` on `com.android.library` is deprecated unconditionally.
- **`store`**: Kotlin Multiplatform with the targets `android` (same plugin) and `jvm`, plus SQLDelight. It holds the schema, the queries and the classes `ProfileStore` and `MatchStore`. The JVM target exists only so its tests run on the plain JVM with the SQLite JDBC driver, without Robolectric or an emulator. Later, the server will not reuse this module: its schema holds Accounts.
- **`app`**: Kotlin Multiplatform with Compose Multiplatform. For now it has only the `android` target (same plugin), and its code sits in `commonMain`: screens, view models, theme, board drawing and tap conversion, and the strings as Compose resources. `androidMain` holds the few Android-only pieces: logging. The SQLite driver lives in `store`'s `androidMain`; keeping the screen on is common Compose (`Modifier.keepScreenOn()`). Later, the web target is added to this module.
- **`androidApp`**: `com.android.application` with AGP 9's built-in Kotlin, plus the Compose compiler plugin. It has `MainActivity`, the manifest, the backup rules, the launcher icon and the application ID. It holds no screens.

*Why `app` is multiplatform although only Android uses it:* ADR-0003 puts strings and UI in common code for the browser later. Starting in `commonMain` costs nothing now and avoids moving every file later.

*Alternative:* a single Android application module. Rejected: AGP 9 does not allow the KMP plugin in an application module, so the shared UI must sit in a library module anyway.

### 3. Core additions

All of these are pure Kotlin in `commonMain`, with no floating point, and covered by common tests and golden cases.

- **`Match.rematch(): RematchResult`** returns either `Ready(setup: MatchSetup)` or `Rejected(MatchNotFinished)`. It keeps every field of the setup, and its Starter is `sides[(indexOf(starter) + 1) % sides.size]`. Because it is written for any number of Sides, it already gives "the first Side moves to the back" once 3+ Sides exist. New reason: `RejectionReason.MatchNotFinished`.
- **`MatchState.lastVisit: FinishedVisit?`** holds `sideId`, `playerId`, `darts`, `points` and `busted`. **`MatchState.currentVisitPoints: Int`** is the points of the open Visit. `Replay` records the Visit in `endVisit`/`bust`/`checkout` just before it clears it. A pending Match-winning Checkout stays in `currentVisit`. Undo needs nothing extra, because the state is replayed.
  - The app pairs Darts with positions without knowing the rules: the last `currentVisit.size` entries of `effectiveThrows` belong to the current Visit, and the `lastVisit.darts.size` entries before them to the last Visit.
- **`object ProfileNames`:**
  - `tidy(name)` trims and collapses whitespace.
  - `check(name, existing: Collection<String>): NameRejection?` returns `Empty`, `TooLong` or `Taken`.
  - `key(name)` gives the tidied name with every `Char` mapped by `lowercaseChar()`: Unicode's simple case mapping, so one character always stays one character.
  
  Code points are counted by walking surrogate pairs. The store keeps `key` in a `UNIQUE` column.
- **Golden cases:**
  - A `rematch -> starter B | rejected MatchNotFinished` command.
  - The state's first line gains `| last A T20 T20 20 =140` or `| last A 20 T20 bust`, and `| visit 65`.
  - A small separate table of name cases (tidy, check and key), run on every target.
  - Updating the existing expected texts is a one-off mechanical edit, as in the previous change.

### 4. Storage schema

`store/src/commonMain/sqldelight/scoremate/store/`, schema version 1:

```sql
CREATE TABLE profile (
  id TEXT NOT NULL PRIMARY KEY,         -- random UUID, also the core's playerId
  name TEXT NOT NULL,                   -- tidied
  name_key TEXT NOT NULL UNIQUE,        -- ProfileNames.key
  created_at INTEGER NOT NULL
);
CREATE TABLE match (
  id TEXT NOT NULL PRIMARY KEY,
  start_score INTEGER NOT NULL, legs_to_win INTEGER NOT NULL, sets_to_win INTEGER,
  in_rule TEXT NOT NULL, out_rule TEXT NOT NULL,
  starter_side TEXT NOT NULL,
  starter_found_by TEXT NOT NULL,       -- 'draw' | 'bull_off' | 'rematch'
  started_at INTEGER NOT NULL,
  last_played_at INTEGER NOT NULL,      -- time of the last intent, else started_at
  phase TEXT NOT NULL                   -- cached from the core, see below
);
CREATE TABLE match_side (
  match_id TEXT NOT NULL REFERENCES match(id),
  position INTEGER NOT NULL,            -- order of Sides in the setup
  side_id TEXT NOT NULL, player_id TEXT NOT NULL,
  profile_id TEXT REFERENCES profile(id),  -- null for a Guest
  guest_name TEXT,                      -- null for a Profile or an unnamed Guest
  PRIMARY KEY (match_id, position)
);
CREATE TABLE intent (
  match_id TEXT NOT NULL REFERENCES match(id),
  seq INTEGER NOT NULL,
  kind TEXT NOT NULL,                   -- 'dart' | 'undo' | 'confirm' | 'abandon'
  segment INTEGER, ring TEXT, input TEXT, x INTEGER, y INTEGER,
  at INTEGER NOT NULL,
  PRIMARY KEY (match_id, seq)
);
```

- **Enum values are stored as fixed strings** through explicit mappings, never through `Enum.name`. Renaming a Kotlin constant must not break stored data.
- **`phase` is a cache.** It lets Play list the open Matches without replaying every Match. It is written in the same transaction as the intent that changed it, and a test replays each stored Match and compares the phase.
- **Appending an intent** is one transaction: insert the `intent` row, then update `last_played_at` and `phase`.
- **Starting a Match** is one transaction too: create any new Profiles, the `match` row and the `match_side` rows.
- **Setup memory:**
  - The Players, format and rules come from the most recently started Match.
  - Draw or Bull-off comes from the most recently started Match whose `starter_found_by` is not `rematch`.
  - Without any Match, the defaults from match-storage apply.
- **Profiles' "most recently played first"** comes from `MAX(match.last_played_at)` over their Matches, falling back to `created_at`.
- **IDs** are `kotlin.uuid.Uuid.random()`. A Guest's `player_id` is a fresh UUID per Match.
- **Migrations:** the SQLDelight `verifyMigrations` and `schemaOutputDirectory` options keep `1.db` in the repository, so every later migration is checked against it in the build.

*Alternative:* storing the Match as a serialized blob. Rejected: the intent log is the source of truth (ADR-0004), and rows are what later export (R19) and the server's ingestion need.

### 5. Saving before showing

Each `MatchViewModel` owns the current `Match` and a `Channel` of inputs, worked through one at a time:

1. `match.apply(intent)` with `at = clock()`.
2. If the intent was accepted: `matchStore.append(matchId, seq, intent, newPhase)` on `Dispatchers.IO`.
3. Only on success does the published `UiState` move to the new Match. If the write fails, the old state stays, and a snackbar says "Nicht gespeichert".

Taps that arrive during a write queue in order rather than being dropped. A local SQLite insert takes about a millisecond, so nobody notices the wait.

### 6. Board drawing and tap conversion

`BoardLayout` is a pure class in `app/commonMain` that takes the board's radius `R` in pixels. Its stylised ring edges, as fractions of `R`, follow the Portrait artboard:

| Stylised edge | Fraction of `R` | Real edge (0.1 mm) |
|---|---|---|
| Bullseye | 0.085 | 63.5 |
| Single Bull | 0.17 | 159 |
| inner Single | 0.34 | 990 |
| Treble | 0.49 | 1070 |
| outer Single | 0.70 | 1620 |
| Double | 0.85 | 1700 |
| number ring | 1.00 | (Miss) |

- **Minimum ring width.** If `0.15·R` is under 27 dp, the Treble and Double get 27 dp each, and the Single bands give up the difference.
- **Drawing** uses `Board.SEGMENT_ORDER`, and the wire angles come from `atan2` of `Board.BOUNDARIES`. The colours are fixed board tokens.
- **Conversion** works in `Double`, which the app may use (ADR-0005):
  1. Screen to board: `(dx, −dy)`, so y points up.
  2. Radius: linear within the tapped band, from its stylised edges to its real edges. Beyond the Double ring: `1701 + (r − 0.85R)·scale`, with the outer Single band's scale, capped at 10000.
  3. The angle stays as tapped.
- **The intended Dart** is the band's ring plus the segment found by the same cross-product test as the core, run on the unrounded coordinates. That is exactly the area drawn under the finger.
- **Rounding:** round to `Int`. If `Board.dartAt(p) != intended`, step one unit radially towards the band's middle and/or tangentially towards the segment's middle, then check again. At most a few steps are ever needed, because the core's wires deviate from the drawn ones by less than 0.001 mm. The test asserts this bound.
- **The exhaustive test** walks every pixel of the board zone for `R` = 150, 184 and 240. For each pixel it checks that the core accepts the Dart with its position, and that the Dart equals the drawn area.

### 7. Screens, state and navigation

- **Composition root.** `AppGraph` is built once in `MainActivity`. It holds the SQLite driver, the stores, `clock: () -> Long`, `random: Random` and `language: Language`, and it creates the view models through `viewModel { … }` factories. It is plain constructors, without a DI framework.
- **View models** (`androidx.lifecycle.ViewModel`, Lifecycle 2.11.0 multiplatform): `PlayViewModel`, `SetupViewModel` and `MatchViewModel`. Each exposes one `StateFlow<UiState>`, and composables only render that state and send events. The summary uses the same `MatchViewModel`, because it reads the same finished Match.
- **Navigation 3** (1.2.0). The back stack comes from `rememberNavBackStack`, with the routes `Play`, `Setup`, `Match(id)` and `Summary(id)` as `@Serializable` `NavKey`s:
  - Starting a Match replaces `Setup` with `Match`.
  - Confirming replaces `Match` with `Summary`.
  - Rematch replaces `Summary` with a new `Match`.
  - Back on `Match` or `Summary` pops to `Play`.
  
  The back stack is saved with the Activity's saved state, so when Android ends the app in the background, the same screens come back. Each route holds only IDs, and its view model rebuilds the Match from storage, so a restored screen always shows what was saved. A cold start (the app swiped away or started anew) opens on Play. This needs the kotlinx.serialization plugin and runtime, which are open source. The Setup's unsaved choices are kept in the view model's `SavedStateHandle`, so they survive too. *Alternative:* a plain `mutableStateListOf<Route>` that opens on Play after the process dies. Rejected: Paul wants to land back in the running Match.
- **Dart notation** in the slots and the pill follows the route list: `20`, `D20`, `T20`, `25`, `Bullseye`. A Miss shows as "Miss" in German and English and "Fallo" in Spanish (Paul to confirm).
- **Smaller pieces:**
  - The screen is kept on by `Modifier.keepScreenOn()` on the Match screen. It is common Compose UI, so no `androidMain` actual is needed.
  - Haptics use Compose's `LocalHapticFeedback` with a light tick type.
  - The orientation is locked by `android:screenOrientation="portrait"` on the single activity.
  - The app draws edge to edge (enforced by targetSdk 36) and respects the system bar insets.
- **The language** comes from `Locale.current.language`: `de` gives `Language.DE`, `es` gives `Language.ES`, and anything else gives `Language.EN`, both for core formatting and for the resources' fallback (`values/` holds English).

### 8. Look

- **Theme.** `ScoreMateTheme` wraps `MaterialExpressiveTheme`, or `MaterialTheme` with the expressive motion scheme if the former is still experimental in Material3 1.5. It uses a `darkColorScheme` filled from the indigo-dark values in `docs/design/tokens.json`, the type scale from the tokens, and a `ScoreMateTokens` CompositionLocal for what M3 lacks: the board colours, `score-xl` and `score-md`, spacing and radii. Once this exists, the Kotlin theme is the truth for indigo dark (design README).
- **Font.** Google Sans Flex's variable TTF from the official Google Fonts repository goes into `app/src/commonMain/composeResources/font/`, and its `OFL.txt` into `composeResources/files/`. Scores use `fontFeatureSettings = "tnum"`.
- **Icons.** The handful the app needs (undo, more, back, check, person) are copied as vector drawables from Material Symbols Rounded (Apache 2.0) into `composeResources/drawable/`. *Alternative:* `material-icons-extended`. Rejected: it is large, deprecated, and not the Rounded set.
- **Launcher icon.** A simple adaptive icon (a stylised board in indigo on dark, plus a monochrome layer) marked as a placeholder. The final icon comes before the first release.

### 9. Strings

- Compose resources in `app/src/commonMain/composeResources/values{,-de,-es}/strings.xml`, with plurals where counts appear.
- A JVM test parses the three files and fails, naming the key, when a `string` or `plurals` key is missing in any of them. It is part of `./gradlew check`.
- Domain words follow the glossary ("am Zug", "Revanche", "Bullseye"). The Spanish texts are written in this change, and Paul reviews them.

### 10. Manifest and backup

- **Manifest:**
  - no `<uses-permission>` of our own, so the app has no INTERNET permission. The merged manifest keeps the app's own `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`, which androidx.core adds to guard unexported receivers below API 33; it is signature-level and grants nothing.
  - `android:allowBackup="true"`
  - `fullBackupContent` and `dataExtractionRules` as below
- **`res/xml/backup_rules.xml`** (API 26–27, which cannot require encryption) excludes every domain.
- **`res/xml-v28/backup_rules.xml`** includes the database and shared preferences with `requireFlags="clientSideEncryption"`.
- **`res/xml/data_extraction_rules.xml`** (API 31+) has `<cloud-backup disableIfNoEncryptionCapabilities="true">` including the database, and `<device-transfer>` including it too.
- **A dependency check:** a Gradle task, run in CI, prints the `debugRuntimeClasspath` of `androidApp` and fails if any group starts with `com.google.android.gms`, `com.google.firebase` or `com.google.mlkit`.

### 11. CI

`ci.yml` keeps its steps, and `./gradlew check` now also runs the Android host tests and lint. A new step runs `./gradlew :androidApp:assembleDebug` and then the dependency check. GitHub's `ubuntu-latest` image already has the Android SDK with `ANDROID_HOME` set. `ios.yml` applies the Android plugin to `core` on macOS, whose runner images also ship the Android SDK. If one does not, `android-actions/setup-android` is added there.

## Risks / Trade-offs

- **[Going back from Gradle 9.9.3 to 9.8.1]** → `core` built on both. Nothing in the build uses features newer than 9.8.
- **[AGP 9 with KMP is young]** → Only the officially recommended pieces are used: `com.android.kotlin.multiplatform.library` for libraries and a separate application module. No custom Gradle plugins.
- **[The Android plugin in `core` could break `ios.yml`]** → Task 9.3 checks the iOS workflow explicitly after Paul's push.
- **[Variable font rendering on API 26–27]** → `FontVariation` needs API 26, which is our minimum. The emulator check includes an API 26 image if one can be installed. Otherwise this is accepted as an untested edge.
- **[Large screens ignore the portrait lock from Android 16]** → Accepted. Tablets and foldables get a stretched portrait until (c), and nothing breaks.
- **[`lowercaseChar()` could differ between platforms for exotic letters]** → The name golden cases run on every target. Only the letters covered are guaranteed, which suits names typed on a phone.
- **[Saving before showing adds latency per Dart]** → A local insert takes about 1 ms. If the emulator check feels any lag, the fallback is optimistic display with a rollback on failure. The spec would have to change for that.

## Migration Plan

Nothing is stored yet, so schema version 1 is created fresh. After archive:

- the new specs join `openspec/specs/`
- the Rematch and Profile-name entries in `docs/domain-decisions.md` shrink to pointers
- the canvas's Home artboard is updated to the decided Play layout ("Fortsetzen" card plus list)

## Open Questions

- The Spanish word for Miss in the Dart slots ("Fallo"?) and all other Spanish texts: Paul reviews them, which changes only `values-es/strings.xml`.
- Legs to win above 5 and "Best of" are not offered on the Setup in (b). They arrive with a later format change and need no other change here.
