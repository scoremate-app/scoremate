# Design

## Context

The repository holds only docs and OpenSpec so far. There is no Gradle and no code yet. The machine has OpenJDK 25 installed, but no Gradle and no Kotlin command-line tools. There is no git remote yet, so CI only starts running once one exists. The stack is fixed by [ADR-0003](../../../docs/adr/0003-kotlin-everywhere.md). Two of its points matter here: `core` is pure Kotlin with no IO, and derived numbers are integers only. The sync model is fixed by [ADR-0004](../../../docs/adr/0004-clients-send-intents-server-decides.md): the core receives intents and derives state by replaying them. For the motivation, see proposal.md (section "Why"). For the behaviour, see the four specs of this change.

## Goals / Non-Goals

**Goals:**

- A build that Paul, who is new to Gradle, can read top to bottom: one module, a version catalog, no `buildSrc`, no convention plugins, no custom Gradle code.
- A core API that an Android ViewModel (step 2) and later the server can call without adapting anything.
- Floating point must not be able to slip into the rules unnoticed.

**Non-Goals:**

- An Android target in `core`. It is added in step 2, together with the Android Gradle Plugin, so step 1 needs no Android SDK.
- A `protocol` module, intent IDs and serialization. Those belong to the first online change.
- Publishing `core` as a library artifact.

## Decisions

### 1. Repository and build layout

The Gradle project sits at the repository root, with one included module `:core`:

- `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`
- `gradle/libs.versions.toml`
- the Gradle wrapper
- `core/build.gradle.kts`, `core/src/commonMain`, `core/src/commonTest`

Versions of Kotlin, Gradle and the GitHub Actions are the latest stable at the time of implementation and are pinned in the catalog and wrapper.

*Alternative:* a `build-logic` folder with convention plugins. Rejected for now, because it pays off only with several modules, and ADR-0003 rules it out to keep the learning curve flat.

### 2. JDK and bytecode level

The build runs on the installed JDK 25, and CI uses Temurin 25. Kotlin compiles JVM bytecode for Java 17, so the same `core` later runs on Android and on the server without changes. No automatic JDK download (toolchain provisioning) is configured.

*Alternative:* a Gradle toolchain with automatic download. Rejected: one more moving part with no benefit on a single machine with the right JDK.

### 3. Targets

`core` has these targets:

- `jvm()`
- `js { nodejs() }`
- `wasmJs { nodejs() }`
- `iosArm64()`
- `iosSimulatorArm64()`

JS and Wasm tests run in Node.js, which the Kotlin plugin downloads itself, so no browser is needed. On Linux, the iOS targets are skipped; `kotlin.native.ignoreDisabledTargets=true` in `gradle.properties` silences the warning. The lock file that the Kotlin plugin creates for its JS tooling (in `kotlin-js-store/`) is committed.

### 4. Package

The root package is `scoremate.core`. The Android `applicationId` is decided separately in step 2 (see Open Questions). A rename this early only touches a few files.

### 5. Core API: pure functions over intents

- `MatchSetup` holds the setup values. `Match.start(setup)` either returns a new Match or rejects with the reasons.
- `Intent` is a sealed type with three cases: `ThrowDart(dart)`, `Undo` and `ConfirmCheckout`.
- `Match.apply(intent)` returns `Accepted(match)` or `Rejected(reason)`.
- A `Match` is immutable. It holds the setup and an **append-only log of every accepted intent**, including `Undo` and `ConfirmCheckout`. Nothing is ever removed from the log ([ADR-0004](../../../docs/adr/0004-clients-send-intents-server-decides.md)).
- Two derivation steps run over the log:
  1. **Effective Darts.** A fold over the log: `ThrowDart` pushes its Dart, `Undo` pops the most recent effective Dart, and `ConfirmCheckout` sets the confirmed flag.
  2. **`MatchState`.** Replaying the setup and the effective Darts gives the derived view: phase, scores, turn, current Visit, Legs, Sets and winner.

**Undo is an entry, not a deletion.** The state after an Undo is the replay of the effective Darts without the popped one. This makes the "restores exactly" requirement true by construction. At the same time, the log still shows that a Dart was entered and taken back, which later sync (catching up by intent ID) and audits need. `Undo` cannot follow a `ConfirmCheckout`, because the Match is finished by then. So a confirmation is always the last log entry.

**Awaiting confirmation is derived, not stored.** The Match is awaiting confirmation when its last effective Dart is a Match-winning Checkout and the log has no `ConfirmCheckout` after it.

**Throwing order.** Which Side throws comes from the Leg number and the first-Leg Starter. For 1v1 it alternates. The data model already keeps Sides as a list, so more Sides later do not change the API.

*Alternative:* deleting the undone Dart from the stored list. Rejected: it loses the history of what was entered, contradicts ADR-0004 (the log of accepted intents is the source of truth), and would make catching up an online Match ambiguous.

*Alternative:* a mutable state machine with inverse operations for Undo. Rejected: every rule would need a correct inverse, across Leg and Set boundaries too, and that is where bugs live.

*Cost:* each intent replays the log. A long Match has a few hundred Darts, so this is negligible. Caching can come later without changing the API.

### 6. Rejections are codes, not text

`RejectionReason` is an enum (`InvalidStartScore`, `InvalidLegsToWin`, `InvalidSetsToWin`, `InvalidSides` (not exactly two Sides, or two Sides with the same id), `DuplicatePlayer`, `InvalidStarter`, `InvalidDart`, `AwaitingConfirmation`, `NothingToUndo`, `NothingToConfirm`, `MatchFinished`). The UI translates the codes (R16, step 2). The texts quoted in the specs are the English meaning of these codes.

### 7. Exact numbers, no floating point

- A derived figure is a `Ratio(numerator: Long, denominator: Long)`.
- Rounding half-up to hundredths: for a non-negative n/d, `hundredths = (200·n + d) / (2·d)` in integer division.
- Formatting writes `hundredths / 100`, the decimal separator for the `Language` (`DE`, `EN`, `ES`), and `hundredths % 100` padded to two digits.
- A 3-Dart Average stays far inside `Long`.

**Guard.** "Double" is a domain word in ScoreMate (the ring, Double In, Double Out), so the guard must not search for the bare word. The script `scripts/check-no-float.sh` scans `core/src/commonMain`, ignoring comments, and fails on floating-point *use* only:
- a type annotation `: Double` or `: Float`
- a type argument `<Double` or `<Float`
- a cast `as Double` or `as Float`
- the companion objects `Double.` and `Float.` (for example `Double.NaN`), but not when preceded by a dot, so `Ring.Double.points` is allowed
- the conversions `toDouble(` and `toFloat(`
- floating-point literals such as `1.5`, `2e3` and `1f`

The guard has its own self-test, `scripts/check-no-float-test.sh`. It runs the script against fixtures in `scripts/no-float-fixtures/`: an `allowed/` file with domain uses such as `Ring.Double`, `Ring.Double.points`, `InRule.Double`, `"Double In"` and a comment mentioning 45.665 must pass, and each file in `forbidden/` must fail. Domain code always qualifies the ring as `Ring.Double` and never imports enum entries by their bare names, so the patterns stay unambiguous. A regex is cruder than a lint rule, but it is enough for a module that must never use floating point, and both scripts run in CI.

*Alternative:* `BigDecimal`. Rejected: it does not exist in common Kotlin and would need a third-party library.

### 8. Golden cases as readable text inside the common tests

The golden cases live in `core/src/commonTest` as Kotlin raw strings, one case per string, in a small line-based format:

```text
case: double-in
setup: 501 legs=1 sets=- in=double out=double starter=A
darts S20 T19 D16 -> ok
darts T20 D20 S5 -> ok
dart TB -> rejected InvalidDart
expect:
phase in-progress | set - | leg 1 | starter A | turn A | visit - | winner -
A remaining 469 legs 0 sets 0 in yes | avg de 32,00 en 32.00 es 32,00
B remaining 456 legs 0 sets 0 in yes | avg de 45,00 en 45.00 es 45,00
```

`darts` is shorthand for several Dart intents that must each be accepted. Lines starting with `#` are comments.

A test-only renderer turns the actual result into the same text format, and the test compares the two strings exactly. On a mismatch it reports the case name and the first differing line.

*Alternative:* `.txt` files under test resources. Rejected for now: reading files in common tests on JS, Wasm and iOS needs platform-specific file code or Gradle code generation, and both work against the plain build. The cases can move to files later without changing the format.

### 9. CI

Two GitHub Actions workflows:

- **`ci.yml`**, on every push and pull request, on Ubuntu with Temurin 25:
  - `./gradlew check`, which runs the JVM, JS and Wasm tests
  - the floating-point guard
- **`ios.yml`**, nightly and on demand, on macOS:
  - `./gradlew iosSimulatorArm64Test`
  - It switches to running on every push once the repository is public.

### 10. Gradle wrapper without an installed Gradle

A Gradle distribution is downloaded once into the scratch folder, its checksum is checked, and it is used to run `gradle wrapper --gradle-version <pinned>`. From then on, only `./gradlew` is used, and the distribution is thrown away.

## Risks / Trade-offs

- **[Kotlin, Gradle and KMP are new to Paul]** → The setup stays deliberately minimal, every build file is commented where something is not obvious, and tasks are small enough to check one at a time.
- **[iOS runs only nightly while private]** → A JVM-only API can stay in for up to a day. The floating-point guard and the common source set already block the most likely parity breaks. The Kotlin compiler also rejects JVM-only APIs in `commonMain`, so the nightly run mainly catches differences in runtime behaviour.
- **[The golden format is coupled to the test renderer]** → Changing the renderer rewrites the expected text of every case. The format is therefore kept minimal and changed only deliberately.
- **[No remote yet, so CI cannot run]** → The workflows are written and checked locally for syntax. They take effect once Paul creates the remote.
- **[The Android target is missing until step 2]** → Adding it is one target block plus the Android Gradle Plugin. The common code is already target-neutral, so step 2 adds no rule changes.

## Migration Plan

None. This is the first code in the repository. After archive, the rules now covered by the `x01-match` and `match-statistics` specs are removed from [domain-decisions.md](../../../docs/domain-decisions.md), as that file intends.

## Open Questions

- The final package and Android `applicationId`, for example a reverse domain Paul controls. It is decided at the start of step 2, and renaming the `core` package then is mechanical.
