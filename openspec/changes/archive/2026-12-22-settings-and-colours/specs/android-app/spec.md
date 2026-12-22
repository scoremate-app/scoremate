# Spec Delta

## MODIFIED Requirements

### Requirement: Look

The app SHALL show every screen in the colour and brightness chosen in Settings, and in indigo and dark until something is chosen. All colours SHALL come from one central theme (colour-themes). Text SHALL be set in Google Sans Flex, bundled in the app together with its licence text, and every score SHALL use tabular figures.

#### Scenario: Fresh install without network

- **WHEN** the app starts for the first time on a phone without any network
- **THEN** every text is shown in Google Sans Flex

#### Scenario: First start

- **WHEN** the app starts for the first time on a phone set to light
- **THEN** it is shown in indigo and dark
