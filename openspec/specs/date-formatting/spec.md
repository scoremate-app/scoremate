# date-formatting Specification

## Purpose

Defines how the core writes a calendar date as text in German, English and Spanish, so that every client shows the same date the same way, after the Unicode CLDR patterns with month abbreviations.

## Requirements

### Requirement: The calendar day of a time

A time SHALL be written as the calendar day it falls on in the device's time zone at that instant, summer time included. The core SHALL be given that calendar day, together with the current one, and SHALL never read a clock or a time zone itself.

#### Scenario: Late in the evening

- **WHEN** a Match was last played at 2026-12-20T23:30 in Berlin (22:30 UTC) and the device is in Berlin
- **THEN** its date is Sunday 2026-12-20

### Requirement: Names of weekdays and months

The core SHALL write weekdays and months with these abbreviations, exactly as written here, dots included:

- German: Mo., Di., Mi., Do., Fr., Sa., So.; Jan., Feb., März, Apr., Mai, Juni, Juli, Aug., Sept., Okt., Nov., Dez.
- English: Mon … Sun; Jan, Feb, Mar, Apr, May, Jun, Jul, Aug, Sep, Oct, Nov, Dec
- Spanish: lun, mar, mié, jue, vie, sáb, dom; ene, feb, mar, abr, may, jun, jul, ago, sept, oct, nov, dic

#### Scenario: May in German

- **WHEN** Friday 2026-05-08 is written with its weekday for German
- **THEN** the text is "Fr., 8. Mai"

### Requirement: A date with its weekday

A date with its weekday SHALL be written as "So., 20. Dez." in German, "Sun, Dec 20" in English and "dom, 20 dic" in Spanish. The day SHALL have no leading zero. When the date is not in the current year, the year SHALL follow: "So., 20. Dez. 2026", "Sun, Dec 20, 2026", "dom, 20 dic 2026".

#### Scenario: This year

- **WHEN** Sunday 2026-12-20 is written with its weekday on 2026-12-30
- **THEN** the texts are "So., 20. Dez.", "Sun, Dec 20" and "dom, 20 dic"

#### Scenario: Another year

- **WHEN** Wednesday 2025-12-03 is written with its weekday on 2026-01-02 for German
- **THEN** the text is "Mi., 3. Dez. 2025"

### Requirement: A date with its weekday and year

Where a date SHALL always carry its year, it SHALL be written as "So., 20. Dez. 2026" in German, "Sun, Dec 20, 2026" in English and "dom, 20 dic 2026" in Spanish, whatever the current year.

#### Scenario: Current year

- **WHEN** Sunday 2026-12-20 is written with its year on 2026-12-30 for English
- **THEN** the text is "Sun, Dec 20, 2026"

### Requirement: A date without its weekday

A date without its weekday SHALL be written as "14. Dez." in German, "Dec 14" in English and "14 dic" in Spanish. When the date is not in the current year, the year SHALL follow: "14. Dez. 2025", "Dec 14, 2025", "14 dic 2025".

#### Scenario: Top Checkout of this year

- **WHEN** 2026-12-14 is written without its weekday on 2026-12-30 for Spanish
- **THEN** the text is "14 dic"

#### Scenario: Top Checkout of last year

- **WHEN** 2025-12-14 is written without its weekday on 2026-12-30 for English
- **THEN** the text is "Dec 14, 2025"
