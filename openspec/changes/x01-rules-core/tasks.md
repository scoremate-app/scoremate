# Tasks

## 1. Build skeleton

- [x] 1.1 Add `.gradle/`, `.kotlin/`, `local.properties`, `.idea/` and `*.iml` to `.gitignore`. Verify with `git status`: it shows none of them after a build.
- [x] 1.2 Download a pinned Gradle distribution into the scratch folder and check it against its published SHA-256. Generate the wrapper (`gradlew`, `gradlew.bat`, `gradle/wrapper/*`) and delete the distribution. Verify that `./gradlew --version` prints the pinned Gradle version and JDK 25.
- [x] 1.3 Create `settings.gradle.kts` (including `:core`), the root `build.gradle.kts`, `gradle/libs.versions.toml` (Kotlin, kotlin-test) and `gradle.properties` (with `kotlin.native.ignoreDisabledTargets=true`). Add a short comment wherever a line is not obvious. Verify that `./gradlew projects` lists `:core`.
- [x] 1.4 Create `core/build.gradle.kts` with the targets jvm, js (nodejs), wasmJs (nodejs), iosArm64 and iosSimulatorArm64. JVM bytecode is Java 17. `kotlin-test` goes into commonTest, and there are no other dependencies. Add a single smoke test. Verify that `./gradlew check` runs the smoke test on JVM, JS and Wasm, and commit `kotlin-js-store/` if it is created.

## 2. Exact numbers and formatting

- [x] 2.1 Implement `Ratio` (Long numerator and denominator), half-up rounding to hundredths in integer arithmetic, `Language` (DE, EN, ES) and formatting with two decimals and no grouping. Absent figures are represented as an absent value, not as zero. Verify with common tests covering every scenario in `specs/number-formatting/spec.md`, passing on JVM, JS and Wasm.

## 3. Dart values and Match setup

- [x] 3.1 Implement the Dart type: Miss, Single/Double/Treble 1–20, Single Bull, Bullseye. It exposes value, whether it counts as a Double, and whether it counts as a Treble, and rejects invalid values with `InvalidDart`. Verify with tests for the "Dart values" requirement.
- [x] 3.2 Implement `MatchSetup`, `RejectionReason` and `Match.start` with all setup validations:
  - Start score: 101–1001 in steps of 100
  - Legs to win at least 1
  - Sets to win absent or at least 1
  - two Sides with one Player each and distinct Player identifiers
  - the Starter is one of the Sides

  Verify with tests for the "Match setup" requirement, including one test per rejection reason.

## 4. Scoring rules (replaying Darts into state)

- [x] 4.1 Implement the derived `MatchState`, computed by replaying the setup and the Darts: Visits of up to three Darts, the turn passing between Sides, and Darts credited to Players. Verify with tests for "Darts are entered one at a time by the Side to throw".
- [x] 4.2 Add the In Rule (Straight, Double, Master; applies per Side and per Leg). Verify with tests for the "In Rule" requirement, covering each In Rule.
- [x] 4.3 Add Bust (below zero, zero without meeting the Out Rule, unfinishable remainder) with the score returning to its value before the Visit. Verify with tests for every "Bust" scenario, under each Out Rule.
- [x] 4.4 Add Checkout, Leg and Set wins, the per-Set reset of Leg counts, and Throwing order rotation across Legs and Set boundaries. Verify with tests for "Checkout wins the Leg", "Legs, Sets and Match result" and "Throwing order rotates every Leg".

## 5. Intents, Undo and Checkout confirmation

- [x] 5.1 Implement `Intent` (`ThrowDart`, `Undo`, `ConfirmCheckout`) and `Match.apply`, which returns `Accepted` or `Rejected`. The Match keeps an append-only log of every accepted intent, including Undo and ConfirmCheckout. The effective Darts are derived from it, with Undo cancelling the most recent effective Dart. Rejected intents are not recorded. Verify with tests for the "Undo" and "The intent record is append-only" requirements, including Undo of a Bust and across a Leg boundary and a Set boundary.
- [x] 5.2 Derive the *awaiting confirmation* phase from a final Match-winning Checkout. Confirming finishes the Match. Darts are rejected while awaiting confirmation, and `NothingToConfirm` is returned outside that state. Verify with tests for every scenario of "Match-winning Checkout awaits confirmation" and "Confirmation only when awaiting it".
- [x] 5.3 Reject every intent with `MatchFinished` once the Match is finished. Add a replay test: replaying the accepted intents into a fresh Match gives an equal state. Verify with tests for "A finished Match is final" and "Match state is derived from accepted intents".

## 6. Statistics

- [x] 6.1 Implement each Player's 3-Dart Average as a `Ratio` with these rules:
  - Darts before the In Rule is met count with no points.
  - A busted Visit counts as 3 Darts and 0 points.
  - A Checkout Visit counts only the Darts actually thrown.
  - A Player with no Darts has no average.

  Verify with tests for every scenario in `specs/match-statistics/spec.md`.

## 7. Golden cases

- [x] 7.1 Implement the test-only golden-case parser and the state renderer in `core/src/commonTest`, using the format in design.md (decision 8). On a mismatch, the test reports the case name and the first differing line. Verify by checking that a deliberately wrong expected line fails with that message.
- [x] 7.2 Write the golden cases. They cover every In Rule, every Out Rule, each Bust condition, a Match with Sets, Undo across a Leg boundary, a confirmed Match-winning Checkout, a Checkout taken back while awaiting confirmation, and the exactly-halfway 45.665 rounding. Verify that `./gradlew check` passes them on JVM, JS and Wasm.

## 8. CI

- [x] 8.1 Write `scripts/check-no-float.sh` (design.md, decision 7). It fails on floating-point type use, conversions and literals in `core/src/commonMain`, and ignores comments. Also write `scripts/check-no-float-test.sh` with fixtures in `scripts/no-float-fixtures/{allowed,forbidden}/`. Verify:
  - `scripts/check-no-float-test.sh` passes: the allowed fixture (`Ring.Double`, `Ring.Double.points`, `InRule.Double`, `"Double In"`, a comment with 45.665) passes the guard, and every forbidden fixture (`: Double`, `: Float`, `<Double>`, `as Double`, `Double.NaN`, `toDouble(`, `toFloat(`, `1.5`, `2e3`, `1f`) fails it.
  - `scripts/check-no-float.sh` passes on the real `core/src/commonMain`.
- [x] 8.2 Add `.github/workflows/ci.yml`. It runs on push and pull request, on Ubuntu with Temurin 25, and runs `./gradlew check`, `scripts/check-no-float-test.sh` and `scripts/check-no-float.sh`. Check the workflow syntax with `actionlint` if it is available.
- [x] 8.3 Add `.github/workflows/ios.yml`. It runs nightly and on demand, on macOS, and runs `./gradlew iosSimulatorArm64Test`. A comment notes that the trigger switches to every push once the repository is public. Verify the syntax with `actionlint` if it is available. The real run is verified once a remote exists (see Workflow follow-up).

## 9. Integration check

- [x] 9.1 Run `./gradlew clean check` from a clean checkout and `openspec validate x01-rules-core --strict`. Verify that both succeed and that `git status` shows only intended files.

## Workflow follow-up

- Create the GitHub remote and push. Confirm that `ci.yml` passes, then trigger `ios.yml` by hand and confirm the iOS tests pass.
- Archive the change after review.
- After archiving, remove the rules that now live in the `x01-match` and `match-statistics` specs from `docs/domain-decisions.md`.
- Step 2 (Android app) starts by deciding the package root and `applicationId`, then adds the Android target to `core`.
- Step 2 must not offer a manual choice of the first-Leg Starter. It offers at least a random draw, and a Bull-off if possible ([domain-decisions.md](../../../docs/domain-decisions.md), "Throwing order": there is no manual choice).
