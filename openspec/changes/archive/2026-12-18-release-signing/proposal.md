# Proposal

## Why

The portrait app exists only as a debug APK, so it can only reach a phone through a cable. Paul wants to test it the way users will get it: as a signed release from Google Play. This change adds the release build, signs it with the upload key, and has CI publish it to Play's internal test track, without any key, password or long-lived credential in the repository or in CI. It comes right after `android-portrait-app`, as decided there.

## What Changes

- **Release build of `androidApp`:**
  - An Android App Bundle, application ID `de.scoremate.app`, signed with the **upload key** (`scoremate-upload`). Play re-signs it with the app signing key (Play App Signing, [docs/release.md](../../../docs/release.md)).
  - Shrunk with R8 (code and resources). No emulator test of the release build; Paul's phone test from the internal track is the check.
  - The keystore path and passwords come from `~/.gradle/gradle.properties` locally or from environment variables in CI. Without them, a release bundle fails with a clear message, while `./gradlew check` and the debug APK keep working without any key (also in pull requests from forks).
- **Version:** `versionCode` and `versionName` stay hand-written in `androidApp/build.gradle.kts`. A release is started by pushing a tag `v<versionName>`, for example `v0.1.0`. The release workflow stops if the tag does not match `versionName`.
- **Publishing:**
  - A new workflow `release.yml` runs only on `v*` tags. It checks the tag against `versionName` and runs the full checks by calling `ci.yml` as a reusable workflow, so the check steps exist only once. Then it builds the signed bundle and uploads it with **Gradle Play Publisher 4.1.2** to the track `internal` as a completed release.
  - `ci.yml` becomes callable (`workflow_call`), and its push trigger is limited to branches, so a tag is not checked twice.
  - **No Play key exists.** CI signs in to Google through **Workload Identity Federation**: GitHub's OIDC token is exchanged for a short-lived token of a service account. GPP uses it through Application Default Credentials (supported since GPP 3.12.0, still documented for 4.1.2).
  - The **workload identity provider** accepts only tokens from the repository `scoremate-app/scoremate` (by name and by repository ID), from a `v*` tag, and from a job in the environment `play` (attribute condition).
  - The **service account** has no roles in its Google Cloud project. In the Play Console it is invited for this one app only, with permission to view the app and to release to testing tracks. It has no account permissions, is no admin, and cannot release to production.
  - The **GitHub environment `play`** can only be used by workflows from `v*` tags and needs no extra approval. It holds only the upload keystore and its two passwords as secrets, plus the provider's and service account's names as plain (non-secret) variables.
- **Checks:** the existing check for proprietary libraries also covers the release classpath, and a new check makes sure the merged release manifest requests no permission except the one the app declares for itself (AndroidX adds it for its own receivers).
- **Docs:** [docs/release.md](../../../docs/release.md) gets the release procedure and a step-by-step setup guide for Paul: Google Cloud project, workload identity pool and provider, service account, Play Console invitation with the right permissions, the GitHub environment with its secrets and variables, a tag ruleset, local release builds (with `chmod 600` on the properties file), and emptying Publishing overview in the Play Console before the first tag.

**Out of scope:**

- the APK for GitHub Releases signed with the app signing key. It comes before the first public release, and the app signing key stays out of CI until then.
- closed, open and production tracks, staged rollouts and promoting between tracks
- the store listing and Fastlane metadata (before the first public release, [docs/design/README.md](../../../docs/design/README.md#store-listing))
- an instrumented test of the release build on an emulator in CI (a one-time local emulator check during implementation stays)
- deriving version numbers from tags, and automatic version bumps

## Capabilities

### New Capabilities

- `android-release`: how a release of the Android app is built, signed, versioned and published to Play's internal test track, and the limits on the keys and access this needs.

### Modified Capabilities

- `android-app`: "No network and no proprietary code" is also checked on the release build, not only the debug APK.

## Impact

- **Code:** `androidApp/build.gradle.kts` (release build type, signing config from properties, R8, GPP `play {}` block, checks on the release variant), `androidApp/proguard-rules.pro` (new, only if R8 needs rules), `androidApp/src/main/play/release-notes/de-DE/default.txt` (a short German note; `de-DE` is the listing's only language), `gradle/libs.versions.toml` (GPP 4.1.2).
- **CI:** new `.github/workflows/release.yml`. In `ci.yml` only the triggers change (`workflow_call` added, `push` limited to branches); its steps stay as they are.
- **Outside the repository (Paul):** a Google Cloud project with a workload identity pool, provider and service account; the service account invited in the Play Console; the GitHub environment `play` with three secrets and two variables. Before the first tag, the upload key reset in Play must have taken effect (2026-12-17, 13:01), and the pending de-DE listing change in the Play Console is sent for review or discarded. All steps are in `docs/release.md`.
- **Dependencies:** Gradle Play Publisher 4.1.2 (Apache-2.0, a build-time plugin, not in the app); the action `google-github-actions/auth` in the release workflow only.
- **Docs:** `docs/release.md`; ADR-0003's distribution notes stay true and need no change.
