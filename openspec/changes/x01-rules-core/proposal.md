# Proposal

## Why

ScoreMate has a decided domain model (GLOSSARY.md, docs/domain-decisions.md) and a decided stack (ADR-0003, ADR-0004), but no code yet. R22 requires that the scoring rules exist exactly once and give identical results on every client and the server. So the first code is the shared rules core, built and tested as a plain Kotlin Multiplatform library before any UI. This first step also lets the Gradle, KMP and CI setup be learned without Android or Compose in the way.

This is step 1 of the first slice: offline 1v1 X01 on Android. Step 2 adds the Android app, which shows the Match screen with Board input, the Undo button and the confirmation dialog, and stores Matches.

## What Changes

- **Build setup.**
  - A Gradle build with a version catalog and no custom Gradle plugins ([ADR-0003](../../../docs/adr/0003-kotlin-everywhere.md)).
  - One Kotlin Multiplatform module, `core`, with targets JVM, JS, Wasm, iOS arm64 and iOS simulator arm64.
  - CI: a Linux job runs all non-iOS tests on every change. A macOS job runs the iOS tests nightly and on demand while the repository is private.
- **X01 Match rules in `core`** for a 1v1 Match (two Sides of one Player each):
  - setup: Start score, Legs to win, optional Sets to win, In Rule and Out Rule (each Straight, Double or Master), and the Starter of the first Leg
  - entering Darts one at a time, and the In Rule
  - Bust and Checkout
  - winning Legs, Sets and the Match
  - Throwing order rotation
  - Undo across Legs and Sets
- **Checkout confirmation as a core rule.** A Dart that would be the Match-winning Checkout puts the Match into an *awaiting confirmation* state. Confirming finishes the Match. Undo instead takes the Dart back. In that state no further Dart is accepted. The core owns this state and tests it; step 2 only adds the dialog.
- **Intent-based API** following ADR-0004. The Match is driven by intents (start, Dart, Undo, confirm Checkout). Each intent is either accepted or rejected with a reason, and the Match state is always derived by replaying the accepted intents.
- **3-Dart Average** per Player, as the first statistic, with a busted Visit counting as three Darts.
- **Number formatting.**
  - Derived figures are computed and rounded half-up to 2 decimals in integer arithmetic, never through floating point.
  - Formatting is done for German, English and Spanish.
- **Cross-platform proof of R22.** Golden cases, meaning Dart sequences with their expected state and formatted figures, run as common tests and must produce character-identical results on every target.

**Out of scope:**

- the Android app and any UI
- storage
- Board input positions
- Bull-off and the random draw (the first-Leg Starter is an input)
- more than two Sides, or more than one Player per Side
- Solo Match, abandoning a Match, Afterplay, statistics other than the 3-Dart Average
- the server and the protocol

## Capabilities

### New Capabilities

- `x01-match`: the rules of an X01 Match, covering:
  - setup and validation
  - entering Darts, the In Rule, Bust and Checkout
  - Legs, Sets and Match result
  - Throwing order
  - Undo
  - the confirmation of the Match-winning Checkout
- `match-statistics`: statistics derived from a Match's Darts, starting with each Player's 3-Dart Average.
- `number-formatting`: how derived figures are rounded and written out for each supported language.
- `rules-parity`: the guarantee that every build target computes and formats identical results for the same Darts (R22).

### Modified Capabilities

None. There are no existing specs yet.

## Impact

- **New files:**
  - the Gradle build: `settings.gradle.kts`, `build.gradle.kts`, `gradle/libs.versions.toml` and the Gradle wrapper
  - the `core/` module
  - CI workflows in `.github/workflows/`
  - `.gitignore` additions for Gradle and IDE files
- **Dependencies:** Kotlin and kotlin-test only. `core` has no runtime dependencies and no IO.
- **Not affected:** the domain docs and the ADRs. Rules settled in [domain-decisions.md](../../../docs/domain-decisions.md) move into the `x01-match` spec once this change is archived.
