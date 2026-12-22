# Spec Delta

## ADDED Requirements

### Requirement: Rows of the figures table

The summary's table SHALL have one row per figure, in this order: 3-Dart Average, Checkout rate, First 9 Average, Highest Checkout, Best Leg, 180, 140+, 100+, Bed and Breakfast. The labels SHALL be the app's language's words for these figures; in German, Bed and Breakfast is "Idioten".

#### Scenario: All rows

- **WHEN** both Players threw at least one of each count in the Match
- **THEN** the table shows the nine rows in this order

### Requirement: The figures table

In the summary's table, the Checkout rate SHALL be shown as a percentage with Checkouts and Checkout attempts under it, such as "3 / 8", and Best Leg with the word for Darts, such as "14 Darts". A figure without a value SHALL show "–", never 0. A row of the counts 180, 140+, 100+ and Bed and Breakfast SHALL be left out when it is 0 for every Player; the other rows SHALL always be shown.

#### Scenario: Checkout rate and missing figures

- **WHEN** Paul wins 3 : 0 with 3 Checkouts from 8 attempts and a Best Leg of 14 Darts, and Max had 4 attempts and no Checkout, with Deutsch as the app's language
- **THEN** the Checkout rate row shows "37,50 %" with "3 / 8" for Paul and "0,00 %" with "0 / 4" for Max, and the Highest Checkout and Best Leg rows show "–" for Max

#### Scenario: A count row nobody has

- **WHEN** neither Player threw a Bed and Breakfast, and Paul threw one 180
- **THEN** the table has no Bed and Breakfast row, and its 180 row shows "1" for Paul and "0" for Max

#### Scenario: English

- **WHEN** the same Match is shown with English as the app's language
- **THEN** the Checkout rate shows "37.50%" for Paul

### Requirement: The figures table with a screen reader

A screen reader SHALL read each row of the summary's table as one item: the figure's name, then each Player's name with the value.

#### Scenario: TalkBack on the average row

- **WHEN** TalkBack reaches the 3-Dart Average row, with Deutsch as the app's language
- **THEN** it reads "3-Dart-Average, Paul 64,20, Max 48,35" as one item

### Requirement: The summary scrolls in portrait

In portrait, the result, the winner, the format and the table SHALL scroll together, while "Revanche", its caption and "Fertig" stay fixed at the bottom.

#### Scenario: Large text in portrait

- **WHEN** the summary with all nine rows is shown in portrait at 360 dp width with the largest font size
- **THEN** every row can be reached by scrolling and read in full, and "Revanche" and "Fertig" stay visible at the bottom

## MODIFIED Requirements

### Requirement: Summary

After a confirmed Match-winning Checkout, the summary SHALL show:

- the result in a `tertiary-container` shape: Legs, or Sets when the Match has Sets, for example "3 : 1"
- the winner as the headline and the format as a caption
- a table of the Match's figures (match-statistics), with one column per Player, every number formatted by the core for the app's language (app-language)

#### Scenario: German phone

- **WHEN** Paul wins 3 : 1 with a 3-Dart Average of 64.2 on a phone set to German, with System as the app's language
- **THEN** the summary shows "3 : 1", Paul as the winner and "64,20" for Paul

#### Scenario: German app on an English phone

- **WHEN** Paul wins with a 3-Dart Average of 64.2 on a phone set to English, with Deutsch as the app's language
- **THEN** the summary shows "64,20" for Paul

### Requirement: The summary in landscape

In landscape, the summary SHALL be shown in two columns: the result, the winner and the format on the left; the figures table, "Revanche" with its caption, and "Fertig" on the right. The table SHALL scroll inside its own panel, while "Revanche", its caption and "Fertig" stay fixed below it.

#### Scenario: Match finished in landscape

- **WHEN** a Match is confirmed in landscape
- **THEN** "Revanche" and "Fertig" are visible without scrolling on a phone of 640 × 360 dp or larger

#### Scenario: All rows in a small landscape window

- **WHEN** the summary with all nine rows is shown in landscape at 640 × 360 dp
- **THEN** every row can be reached by scrolling the table, and "Revanche" and "Fertig" stay where they are
