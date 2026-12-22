# Spec Delta

## MODIFIED Requirements

### Requirement: Summary

After a confirmed Match-winning Checkout, the summary SHALL show:

- the result in a `tertiary-container` shape: Legs, or Sets when the Match has Sets, for example "3 : 1"
- the winner as the headline and the format as a caption
- each Player's 3-Dart Average, formatted by the core for the app's language (app-language), or "–" for a Player without Darts

#### Scenario: German phone

- **WHEN** Paul wins 3 : 1 with a 3-Dart Average of 64.2 on a phone set to German, with System as the app's language
- **THEN** the summary shows "3 : 1", Paul as the winner and "64,20" for Paul

#### Scenario: German app on an English phone

- **WHEN** Paul wins with a 3-Dart Average of 64.2 on a phone set to English, with Deutsch as the app's language
- **THEN** the summary shows "64,20" for Paul
