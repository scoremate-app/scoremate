# Spec Delta

## ADDED Requirements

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
