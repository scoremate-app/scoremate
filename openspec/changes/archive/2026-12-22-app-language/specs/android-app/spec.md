# Spec Delta

## MODIFIED Requirements

### Requirement: Three languages

All text SHALL be available in German, English and Spanish. The app follows the phone's language and uses English for any other language, unless another language is chosen for it (app-language). A build SHALL fail when a text is missing in any of the three.

#### Scenario: French phone

- **WHEN** the phone's language is French and no language is chosen for the app
- **THEN** the app is shown in English

#### Scenario: Missing translation

- **WHEN** a text exists in German and English but not in Spanish
- **THEN** the build fails and names the text
