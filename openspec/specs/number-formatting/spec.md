# number-formatting Specification

## Purpose

Defines how derived figures such as averages are rounded and written out in each supported language, so that every client shows exactly the same text for the same Darts.

## Requirements

### Requirement: Half-up rounding to two decimals, exactly

A derived figure SHALL be rounded to two decimals, half-up, from its exact value, meaning the ratio of whole numbers. A value exactly halfway SHALL round away from zero. Rounding SHALL never pass through a floating-point approximation, so a value that is exactly halfway can never be rounded down.

#### Scenario: Exactly halfway

- **WHEN** a figure is exactly 9133 / 200 (45.665)
- **THEN** it rounds to 45.67

#### Scenario: Repeating decimal

- **WHEN** a figure is exactly 137 × 3 / 9 (45.666…)
- **THEN** it rounds to 45.67

#### Scenario: Below halfway

- **WHEN** a figure is exactly 136 / 3 (45.333…)
- **THEN** it rounds to 45.33

### Requirement: Language-specific decimal separator

A rounded figure SHALL always be written with exactly two decimals. The decimal separator SHALL be:

- a comma in German and Spanish
- a point in English

The integer part SHALL be written without grouping separators.

#### Scenario: German

- **WHEN** 45.665 is formatted for German
- **THEN** the text is "45,67"

#### Scenario: English

- **WHEN** 45.665 is formatted for English
- **THEN** the text is "45.67"

#### Scenario: Spanish

- **WHEN** 45.665 is formatted for Spanish
- **THEN** the text is "45,67"

#### Scenario: Whole number and zero

- **WHEN** 100 and 0 are formatted for English
- **THEN** the texts are "100.00" and "0.00"

#### Scenario: Large value

- **WHEN** 1234.5 is formatted for German
- **THEN** the text is "1234,50"

### Requirement: Absent figures are not formatted as numbers

A figure that does not exist, such as the 3-Dart Average of a Player with no Darts, SHALL be reported as absent and never formatted as "0.00".

#### Scenario: No average

- **WHEN** a Player has no Darts and the 3-Dart Average is requested for display
- **THEN** the result is absent, not a formatted number

### Requirement: Percentages

A rate, such as the Checkout rate, SHALL be written as a percentage: the rate times 100, rounded half-up to two decimals from its exact value like every other figure, with the language's decimal separator, followed by the percent sign. The percent sign SHALL be written as the Unicode CLDR writes it for the language:

- German and Spanish: after a no-break space (U+00A0)
- English: directly after the number

#### Scenario: German

- **WHEN** the rate 3 / 8 is formatted for German
- **THEN** the text is "37,50 %", with a no-break space before the percent sign

#### Scenario: English

- **WHEN** the rate 3 / 8 is formatted for English
- **THEN** the text is "37.50%"

#### Scenario: Spanish

- **WHEN** the rate 3 / 8 is formatted for Spanish
- **THEN** the text is "37,50 %", with a no-break space before the percent sign

#### Scenario: Exactly halfway

- **WHEN** the rate 1 / 800, exactly 0.125 %, is formatted for English
- **THEN** the text is "0.13%"

#### Scenario: Repeating decimal

- **WHEN** the rate 5 / 13 is formatted for German
- **THEN** the text is "38,46 %"

#### Scenario: All and none

- **WHEN** the rates 1 and 0 are formatted for English
- **THEN** the texts are "100.00%" and "0.00%"

### Requirement: Whole numbers

A whole number, such as a count, a Highest Checkout or the Darts of Best Leg, SHALL be written with the digits 0 to 9, without grouping separators and without decimals, in every language.

#### Scenario: Large count

- **WHEN** 1234 Darts are written for German, English and Spanish
- **THEN** the text is "1234" in each of them
