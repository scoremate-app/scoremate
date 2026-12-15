# profile-names Specification

## Purpose

Defines when a Profile name is valid and when two Profile names count as the same, so every client keeps Profile names unique on a device in exactly the same way.

## Requirements

### Requirement: Names are tidied before use

A Profile name SHALL be tidied before it is checked, stored or compared:

- whitespace at the start and the end is removed
- each run of whitespace inside the name becomes a single space

The tidied name SHALL be the one stored and shown.

#### Scenario: Extra spaces

- **WHEN** the name "  Ana   María " is tidied
- **THEN** it becomes "Ana María"

### Requirement: Valid names

A tidied Profile name SHALL be valid when it has at least 1 and at most 24 characters, counted as Unicode code points. An empty name SHALL be rejected with the reason "name empty", a longer one with the reason "name too long".

#### Scenario: Only spaces

- **WHEN** the name "   " is checked
- **THEN** it is rejected with the reason "name empty"

#### Scenario: Too long

- **WHEN** a name of 25 letters is checked
- **THEN** it is rejected with the reason "name too long"

#### Scenario: Accents count once

- **WHEN** a name of 24 letters including "ü" and "ñ" is checked
- **THEN** it is valid

### Requirement: Same name ignoring case

Two Profile names SHALL be the same when their tidied forms are equal after every letter is turned into its lowercase form, the same way in every language. No other folding applies: "ß" and "ss" stay different, and so do letters with and without accents.

#### Scenario: Different case

- **WHEN** "Paul" and "PAUL" are compared
- **THEN** they are the same

#### Scenario: Umlauts and ñ

- **WHEN** "Jürgen" and "JÜRGEN" are compared, and "Íñigo" and "ÍÑIGO"
- **THEN** each pair is the same

#### Scenario: Accents matter

- **WHEN** "Jose" and "José" are compared
- **THEN** they are different

#### Scenario: Spaces are tidied first

- **WHEN** "ana maría" and " Ana  María" are compared
- **THEN** they are the same

### Requirement: Names are unique among a device's Profiles

A new Profile name SHALL be rejected with the reason "name taken" when it is the same as the name of an existing Profile on the device.

#### Scenario: Taken in another case

- **WHEN** a Profile "Max" exists and a new Profile "max" is checked
- **THEN** it is rejected with the reason "name taken"

### Requirement: The same answer on every platform

Tidying, checking and comparing names SHALL give the same result on every platform the rules run on.

#### Scenario: Names in the golden cases

- **WHEN** the name checks above, including umlauts, ñ, accents and ß, run on JVM, Android, JavaScript, WebAssembly and iOS
- **THEN** every platform gives the same results
