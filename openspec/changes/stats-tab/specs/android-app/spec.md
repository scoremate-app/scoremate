# Spec Delta

## MODIFIED Requirements

### Requirement: Portrait and landscape

Every screen SHALL work in portrait and in landscape, and SHALL follow the phone when it is rotated, unless the phone's own rotation lock is on. Play, Setup, Turniere, the Stats page and the Match details SHALL stay one scrolling column, which in wide windows is centred and limited in width.

#### Scenario: From Play to a Match in landscape

- **WHEN** the phone is held in landscape and "Wie zuletzt" is started on Play
- **THEN** Play, the Match screen and the summary are all shown in landscape, and every button can be reached

#### Scenario: Setup in landscape

- **WHEN** the Setup is open in landscape
- **THEN** every choice can be reached by scrolling, and "Starten" stays visible

#### Scenario: Match details in landscape

- **WHEN** the details of a finished Match are open in landscape on a phone of 640 × 360 dp
- **THEN** the head, the figures and every Leg can be reached by scrolling, and the back arrow and ⋯ stay visible
