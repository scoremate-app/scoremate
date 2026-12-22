# Spec Delta

## MODIFIED Requirements

### Requirement: A release passes every check first

A release SHALL publish nothing unless all checks pass for the tagged commit: the tests on every local target, the floating-point guard, lint, the dependency check, the licence check and the permission check.

#### Scenario: A failing test

- **WHEN** a `v*` tag is pushed on a commit where one test fails
- **THEN** the release stops and nothing is uploaded

#### Scenario: A library without an allowed licence

- **WHEN** a `v*` tag is pushed on a commit where a library in the app has no allowed licence
- **THEN** the release stops and nothing is uploaded
