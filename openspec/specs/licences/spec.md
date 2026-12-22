# licences Specification

## Purpose

Defines how the app names the licences of everything it contains, and how the build makes sure that nothing is missing and nothing unsuitable gets in.

## Requirements

### Requirement: The Licences page

"Lizenzen" in Settings SHALL open a page that names, with their licences:

- ScoreMate itself (GPL-3.0-or-later) and the address of its source code
- the font Google Sans Flex (OFL-1.1) and the Material Symbols (Apache-2.0)
- below them, under each licence, the libraries in the app by their group, and how many modules they are

#### Scenario: Reading the list

- **WHEN** Licences is opened on a phone without any network
- **THEN** the whole list is shown

### Requirement: Licence texts are in the app

Tapping an entry with a licence SHALL show the full text of that licence, without a network. Every licence named on the page SHALL have its text in the app.

#### Scenario: Font licence

- **WHEN** "Google Sans Flex" is tapped in flight mode
- **THEN** the full text of the SIL Open Font License 1.1 is shown, with the font's copyright line

### Requirement: The source code link

Tapping "Quellcode" SHALL open the public repository in the phone's browser. The app itself SHALL load nothing. The address SHALL be readable on the page, and without a browser the tap SHALL do nothing.

#### Scenario: Open the repository

- **WHEN** "Quellcode" is tapped
- **THEN** the browser opens `https://github.com/scoremate-app/scoremate`, and the app still has no network access

### Requirement: The list comes from the real dependencies

The list of libraries SHALL be made by the build from everything that the app of that build contains, including libraries brought in by others. It SHALL NOT be kept by hand. The tool that makes it SHALL be open source.

#### Scenario: New library

- **WHEN** a library under an allowed licence is added to the app
- **THEN** the next build lists it, without any other change

### Requirement: The build fails on a licence problem

The checks SHALL fail, naming the library, when a library in the app states no licence or one that is not on the list of allowed licences. They SHALL also fail when an allowed licence that is in use has no text in the app.

#### Scenario: Licence not allowed

- **WHEN** a library is added whose licence is not on the list
- **THEN** the checks fail and name the library and its licence

#### Scenario: No licence stated

- **WHEN** a library is added that states no licence
- **THEN** the checks fail and name the library

### Requirement: Fonts have a licence text

The checks SHALL fail when the app contains a font file that has no licence text and no entry on the Licences page.

#### Scenario: Second font

- **WHEN** a font file is added without a licence text
- **THEN** the checks fail and name the file
