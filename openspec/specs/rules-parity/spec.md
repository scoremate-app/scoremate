# rules-parity Specification

## Purpose

Guarantees R22: for the same Darts, every platform the rules run on gives identical results, down to the last formatted character, so offline and online figures always match.

## Requirements

### Requirement: Golden cases define expected results

The project SHALL keep a set of golden cases. Each case consists of a Match setup, a sequence of intents, and the expected outcome written as text. The outcome lists each intent's acceptance or rejection reason, the final Match state, and each Player's 3-Dart Average formatted in German, English and Spanish.

#### Scenario: Case content is readable

- **WHEN** a golden case is opened
- **THEN** its setup, intents and expected outcome can be read and checked by a person without running code

### Requirement: Golden cases cover the rules that can drift

The golden cases SHALL cover at least:

- every In Rule and every Out Rule
- a Bust for each Bust condition
- a Match with Sets
- Undo across a Leg boundary
- a confirmed Match-winning Checkout
- a Checkout taken back while awaiting confirmation
- a value exactly halfway between two rounded results

#### Scenario: Coverage check

- **WHEN** the golden cases are reviewed against this list
- **THEN** each listed item is covered by at least one case

### Requirement: Every target matches every golden case exactly

Every build target of the rules SHALL produce, for every golden case, an outcome text that is character-for-character identical to the expected text. The build targets are JVM, Android, JavaScript, WebAssembly and iOS. A mismatch on any target SHALL fail the build that runs that target.

#### Scenario: All targets agree

- **WHEN** the golden cases run on JVM, Android, JavaScript and WebAssembly
- **THEN** every case's outcome text equals its expected text on each of them

#### Scenario: One target differs

- **WHEN** a single target formats one figure differently from the expected text
- **THEN** the build for that target fails and names the case and the difference

### Requirement: iOS is checked regularly

The golden cases and all other common tests SHALL also run for iOS:

- while the repository is private, at least nightly and on demand
- once it is public, on every change

#### Scenario: Nightly iOS run

- **WHEN** the nightly check runs
- **THEN** the common tests including all golden cases run on the iOS simulator target and their result is reported

### Requirement: Golden cases cover positions, abandoning and routes

Besides the rules already listed for golden cases, the golden cases SHALL cover at least:

- an abandoned Match
- Darts entered with positions within one tenth of a millimetre of a ring wire and of a segment wire
- a position rejected because it does not give its Dart
- a Checkout route that changes within a Visit
- a Side shown no route because it has not met the In Rule

#### Scenario: Coverage check for the new rules

- **WHEN** the golden cases are reviewed against this list
- **THEN** each listed item is covered by at least one case

### Requirement: Golden cases cover the Rematch and the last Visit

Besides the rules already listed for golden cases, the golden cases SHALL cover at least:

- the Rematch setup of a finished Match
- the last finished Visit after a full Visit, after a Bust and after a Leg-winning Checkout

#### Scenario: Coverage check for the app's rules

- **WHEN** the golden cases are reviewed against this list
- **THEN** each listed item is covered by at least one case
