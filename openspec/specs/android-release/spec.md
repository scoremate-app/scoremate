# android-release Specification

## Purpose

Defines how a release of the Android app is built, signed, versioned and published to Play's internal test track, and the limits on the keys and access that this needs.

## Requirements

### Requirement: The release is an App Bundle signed with the upload key

A release of the Android app SHALL be an Android App Bundle with the application ID `de.scoremate.app`, signed with the upload key (alias `scoremate-upload`). It SHALL never be signed with the debug key or the app signing key.

#### Scenario: Signed release bundle

- **WHEN** a release bundle is built with the upload keystore available
- **THEN** the bundle has the application ID `de.scoremate.app` and its signing certificate is the upload key's

#### Scenario: Play accepts the bundle

- **WHEN** the release bundle is uploaded to the Play Console
- **THEN** Play accepts it as signed with the registered upload key

### Requirement: Keys and passwords never enter the repository

No keystore, key password, keystore password or Google credential SHALL be stored in the repository. A release build SHALL read the keystore's path and passwords from the developer's own Gradle properties or from environment variables.

#### Scenario: Searching the repository

- **WHEN** the repository, including its history, is searched for keystores, passwords and credential files
- **THEN** none is found

### Requirement: Building without keys

Without the upload keystore and its passwords, building a release bundle SHALL fail with a message that names the missing settings. Running the checks and building the debug APK SHALL work without any key.

#### Scenario: Release without keystore

- **WHEN** a release bundle is built on a machine without the upload keystore settings
- **THEN** the build fails and names the missing settings, and no unsigned bundle is produced

#### Scenario: Pull request from a fork

- **WHEN** CI runs the checks and builds the debug APK for a pull request that has no access to any secret
- **THEN** both succeed

### Requirement: The release build is shrunk

The release build SHALL be shrunk and optimised with R8, for code and resources, and the R8 mapping file SHALL be kept with every published release.

#### Scenario: Mapping kept

- **WHEN** a release is published
- **THEN** Play has its R8 mapping file, which travels inside the bundle, and CI keeps a copy of the mapping file as an artifact

### Requirement: A release is started by a version tag

A release SHALL be started only by pushing a git tag `v<versionName>`. The version name and version code SHALL be the ones written in the app's build file. When the tag does not match the version name, the release SHALL stop before anything is uploaded.

#### Scenario: Matching tag

- **WHEN** the build file says version name `0.1.0` and the tag `v0.1.0` is pushed
- **THEN** the release runs and publishes version `0.1.0`

#### Scenario: Mismatching tag

- **WHEN** the build file says version name `0.1.0` and the tag `v0.2.0` is pushed
- **THEN** the release stops before uploading and names both versions

#### Scenario: Push without tag

- **WHEN** a commit is pushed to any branch without a tag
- **THEN** no release runs, and the usual checks run as before

### Requirement: A release passes every check first

A release SHALL publish nothing unless all checks pass for the tagged commit: the tests on every local target, the floating-point guard, lint, the dependency check, the licence check and the permission check.

#### Scenario: A failing test

- **WHEN** a `v*` tag is pushed on a commit where one test fails
- **THEN** the release stops and nothing is uploaded

#### Scenario: A library without an allowed licence

- **WHEN** a `v*` tag is pushed on a commit where a library in the app has no allowed licence
- **THEN** the release stops and nothing is uploaded

### Requirement: Published to the internal test track

A release SHALL be uploaded to Play's internal test track as a completed release, so internal testers get it without a further step in the Play Console. It SHALL never be uploaded to the closed, open or production track. The unsent de-DE store listing change ("Sprache hinzufügen", app name "ScoreMate") MAY wait in the Play Console's Publishing overview; it SHALL NOT hold back a release to the internal track. Any other change waiting there, in particular a release, SHALL be sent for review.

#### Scenario: Version on the phone

- **WHEN** the release for `v0.1.0` has been published and Play has processed it
- **THEN** an internal tester can install version `0.1.0` (version code 10) from Play on their phone

#### Scenario: Unsent listing change waiting

- **WHEN** a release is published while the de-DE store listing change is the only change waiting in Publishing overview
- **THEN** the release is active in the internal test track, and only the listing change is still waiting

#### Scenario: Release waiting

- **WHEN** Publishing overview shows the release itself waiting after the workflow is green
- **THEN** internal testers do not get it until it is sent for review, and the release procedure in `docs/release.md` says to send it

### Requirement: CI holds no long-lived Google credential

CI SHALL sign in to Google Play only with a short-lived token, obtained by exchanging the workflow's own identity token through workload identity federation. No key of the service account SHALL exist.

#### Scenario: Service account keys

- **WHEN** the service account's keys are listed in Google Cloud
- **THEN** it has no user-managed key

### Requirement: Only a release from this repository's version tags can get a token

The workload identity provider SHALL accept only identity tokens issued by GitHub Actions for the repository `scoremate-app/scoremate`, matched by name and by repository ID, for a ref `refs/tags/v*`, from a job in the environment `play`.

#### Scenario: Token from a branch

- **WHEN** a workflow on a branch of `scoremate-app/scoremate` tries to obtain a Google token
- **THEN** the token exchange is refused

#### Scenario: Token from another repository

- **WHEN** a workflow in a fork or any other repository tries to obtain a Google token through the provider
- **THEN** the token exchange is refused

### Requirement: The service account may only release this app to testing tracks

The service account SHALL have no roles in its Google Cloud project beyond what workload identity federation needs. In the Play Console it SHALL be a user of the app `de.scoremate.app` only, with permission to view the app and to release to testing tracks, and without account permissions, admin rights or the permission to release to production.

#### Scenario: Permissions in the Play Console

- **WHEN** the service account's entry under "Users and permissions" is opened
- **THEN** it shows only the app `de.scoremate.app`, with "View app information" and "Release apps to testing tracks", and no account permissions

#### Scenario: Attempted production release

- **WHEN** a token of the service account is used to create a production release
- **THEN** Play refuses it

### Requirement: Release secrets live only in the environment `play`

The upload keystore and its passwords SHALL be stored only as secrets of the GitHub environment `play`. That environment SHALL be usable only by workflows from `v*` tags. The names of the workload identity provider and the service account SHALL be plain variables of the same environment. No other secret SHALL be needed for a release.

#### Scenario: Workflow on a branch

- **WHEN** a workflow running for a branch or a pull request asks for the environment `play`
- **THEN** GitHub refuses to run that job, so it never sees the secrets
