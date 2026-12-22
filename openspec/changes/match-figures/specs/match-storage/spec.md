# Spec Delta

## ADDED Requirements

### Requirement: A Profile's finished Matches

The stored data SHALL give, for a Profile, every finished Match in which the Profile played, each rebuilt by replay, together with the Player who is the Profile in it. Open and abandoned Matches SHALL NOT be among them. Reading them SHALL change nothing in the stored data.

#### Scenario: Paul's finished Matches

- **WHEN** Paul has played two finished Matches, one against Max and one against a Guest, and Max and a Guest played a finished Match without Paul
- **THEN** Paul's finished Matches are those two, each with Paul's Player

#### Scenario: Matches from earlier versions

- **WHEN** finished Matches were saved by 0.3.1 and the app is updated
- **THEN** they are among the Profile's finished Matches, rebuilt from their saved intents
