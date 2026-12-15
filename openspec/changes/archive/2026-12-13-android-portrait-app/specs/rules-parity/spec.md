# Spec Delta

## MODIFIED Requirements

### Requirement: Every target matches every golden case exactly

Every build target of the rules SHALL produce, for every golden case, an outcome text that is character-for-character identical to the expected text. The build targets are JVM, Android, JavaScript, WebAssembly and iOS. A mismatch on any target SHALL fail the build that runs that target.

#### Scenario: All targets agree

- **WHEN** the golden cases run on JVM, Android, JavaScript and WebAssembly
- **THEN** every case's outcome text equals its expected text on each of them

#### Scenario: One target differs

- **WHEN** a single target formats one figure differently from the expected text
- **THEN** the build for that target fails and names the case and the difference

## ADDED Requirements

### Requirement: Golden cases cover the Rematch and the last Visit

Besides the rules already listed for golden cases, the golden cases SHALL cover at least:

- the Rematch setup of a finished Match
- the last finished Visit after a full Visit, after a Bust and after a Leg-winning Checkout

#### Scenario: Coverage check for the app's rules

- **WHEN** the golden cases are reviewed against this list
- **THEN** each listed item is covered by at least one case
