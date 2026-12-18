# Spec Delta

## MODIFIED Requirements

### Requirement: No network and no proprietary code

The app SHALL NOT request network access, and it SHALL NOT contain Google Play Services or any other proprietary library (no Firebase, ML Kit, Crashlytics or analytics). This SHALL hold for the debug APK and for the release bundle alike.

#### Scenario: Permissions

- **WHEN** the installed app's permissions are listed
- **THEN** network access is not among them

#### Scenario: Dependency check

- **WHEN** the debug APK's dependencies are listed
- **THEN** none of them is a Google Play Services, Firebase or analytics library

#### Scenario: Release dependency check

- **WHEN** the release bundle's dependencies are listed
- **THEN** none of them is a Google Play Services, Firebase or analytics library

#### Scenario: Release permissions

- **WHEN** the merged manifest of the release build is checked
- **THEN** the only permission it requests is the one it declares for itself (`de.scoremate.app.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`, added by AndroidX), and in particular it does not request network access
