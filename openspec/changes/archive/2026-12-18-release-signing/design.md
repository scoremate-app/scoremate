# Design

## Context

- **`androidApp` today** has only the AGP default `release` build type, with no signing config and no R8. `checkNoProprietaryDependencies` reads `debugRuntimeClasspath` only. versionCode 10 and versionName `0.1.0` are written in `androidApp/build.gradle.kts`.
- **The merged manifest** already holds one `uses-permission`: the app's own signature-level `<applicationId>.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`, which androidx.core adds ([android-portrait-app design 10](../archive/2026-12-13-android-portrait-app/design.md)).
- **Navigation 3** saves the back stack with kotlinx.serialization: `@Serializable` routes registered polymorphically as `NavKey` in `App.kt`. This is the code most at risk under R8.
- **CI:** `ci.yml` runs on every push and pull request (tags included) with `actions/checkout@v7`, `actions/setup-java@v6` (Temurin 25) and `gradle/actions/setup-gradle@v6`. The repository is public, ID `1488736130`.
- **Keys** ([docs/release.md](../../../docs/release.md)): the upload keystore lives at `~/.config/scoremate/upload-keystore.jks`, alias `scoremate-upload`. The Play listing `de.scoremate.app` has uploads from the old app, so the Play Developer API can upload to it (GPP's README: only an app's very first upload must go through the Play Console).
- **Gradle Play Publisher:** 4.1.2 is the newest release. 4.0.0 added AGP 9 support and dropped older AGP and Gradle versions; 4.1.1 fixed Isolated Projects on Gradle 9.7. Application Default Credentials came in 3.12.0 and are still documented in the 4.1.2 README. The README marks the project as in maintenance mode.

## Goals / Non-Goals

**Goals:**

- A release that is one tag push away, once Paul has done the one-time setup in `docs/release.md`.
- No secret leaves the environment `play`; the code and tests that run there are the same ones that just passed without secrets.
- The setup is checkable from the outside: provider condition, service account permissions and environment rules are each written down and checked once.

**Non-Goals:**

- Checking that the tag points to a commit on `main`. The tag ruleset (guide step 7) limits who can create `v*` tags, which is enough for a one-person project.
- Uploading store texts, screenshots or in-app products. GPP can do it, but its `src/main/play/` layout differs from the Fastlane layout planned for the store listing; that choice is made in the listing change.

## Decisions

### 1. Signing config from Gradle properties

- Three project properties, read with `providers.gradleProperty`:
  - `scoremateUploadStoreFile`
  - `scoremateUploadStorePassword`
  - `scoremateUploadKeyPassword`
- **Locally** they are set in `~/.gradle/gradle.properties`. **In CI** they come from the environment variables `ORG_GRADLE_PROJECT_<name>`, which Gradle maps to the same properties. So there is a single code path, and the names contain no dots, which keeps them usable as environment variable names.
- The alias `scoremate-upload` is written in the build file: it is public and already in `release.md`.
- **When all three are set,** a signing config `upload` is created and assigned to the `release` build type. **When any is missing,** the release build type gets no signing config, and a task `checkUploadSigning` fails, naming the missing properties. `bundleRelease` and `assembleRelease` depend on it, wired through `androidComponents.onVariants` for the `release` variant, so an unsigned bundle is never produced. Compiling, linting and `check` do not depend on it, so they work without keys.
- **Alternative rejected:** reading a `keystore.properties` file next to the project, as Android's docs show. It is one more file that could be committed by mistake, and it needs a second mechanism for CI.

### 2. R8

- `isMinifyEnabled = true` and `isShrinkResources = true` with `proguard-android-optimize.txt`.
- No own rules at first. kotlinx.serialization, SQLDelight, Compose and Navigation 3 bring their consumer rules. A `proguard-rules.pro` is only added for a failure that is actually seen, with a comment naming it.
- **Checks:** `bundleRelease` runs in CI on every tag and `lintVitalRelease` runs with it. Behaviour is checked by Paul's phone test from the internal track, including process death on the release build, which exercises the serialized back stack.
- **Alternative rejected (Paul, 2026-12-13):** an instrumented smoke test of the release build on an emulator in CI. It costs CI minutes and setup, while the internal track gives a real-device check right away.

### 3. Version and tag

- versionCode and versionName stay hand-written. A small task `printVersionName` prints versionName.
- The workflow compares it with `${GITHUB_REF_NAME#v}` and fails with both values if they differ.
- **Alternative rejected (Paul):** deriving both numbers from the tag. Hand-written numbers keep a local release build identical to the CI one, and Play itself refuses a reused versionCode.

### 4. Gradle Play Publisher

- Plugin `com.github.triplet.play` 4.1.2, in the version catalog, applied to `androidApp` only.
- The `play {}` block:
  - `track.set("internal")`
  - `releaseStatus.set(ReleaseStatus.COMPLETED)`
  - `defaultToAppBundles.set(true)`
  - `useApplicationDefaultCredentials.set(true)` (a `Property<Boolean>` in 4.1.2; the README's `= true` is the same through Gradle's property assignment)
  - no `serviceAccountCredentials`
- **Task:** `:androidApp:publishReleaseBundle`.
- **Release notes:** the listing has one language, `de-DE`, so there is one German file, `androidApp/src/main/play/release-notes/de-DE/default.txt`. Without it, GPP copies the notes of the previous release, which belong to the old app.
- **Sending for review:** GPP has no setting for `changesNotSentForReview`. Its own fallback is in `PlayApiService.commit()` in 4.1.2 (checked in the source at tag 4.1.2):
  - It first commits the edit normally, which sends the changes for review.
  - If Play answers with a `badRequest` whose message mentions `changesNotSentForReview`, it commits again with `changesNotSentForReview=true` and logs nothing.
  - A failure of the second commit is rethrown together with the first one.
  - What follows from this is under Risks.
- **Mapping file:** it travels inside the bundle, so GPP needs no setting for it. CI also stores `mapping.txt` as a workflow artifact.
- **Alternatives:** fastlane supply (would bring Ruby into CI) and uploading by hand (Paul chose GPP). If GPP stops working with a future AGP, the upload step can be swapped for either without touching the signing or the Google side.

### 5. Signing in to Google without a key

- **Workload Identity Federation through a service account.** In the publish job, `google-github-actions/auth` gets `workload_identity_provider` and `service_account` from the environment's variables and writes a credentials file. That file exchanges GitHub's OIDC token for a short-lived token of the service account, and it points `GOOGLE_APPLICATION_CREDENTIALS` at itself. GPP then picks it up through Application Default Credentials. No GPP `impersonateServiceAccount` is needed, because the credentials file already impersonates.
- **Provider attribute condition:**

  ```text
  assertion.repository == 'scoremate-app/scoremate'
  && assertion.repository_id == '1488736130'
  && assertion.ref.startsWith('refs/tags/v')
  && assertion.environment == 'play'
  ```

  The repository ID guards against a deleted and re-created repository of the same name. The `environment` claim is only present when the job runs in that environment.
- **Binding:** `roles/iam.workloadIdentityUser` on the service account for `principalSet://…/attribute.repository_id/1488736130`. The service account has no other role in the project and no key. Required APIs: Google Play Android Developer API, IAM, IAM Service Account Credentials, Security Token Service.
- **Play Console:** the service account is invited as a user. It gets app permissions for `de.scoremate.app` only, "View app information (read-only)" and "Release apps to testing tracks". It gets no account permissions, no admin rights, and not "Release to production".
- **Pinning:** the action is pinned to a full commit SHA, with its version in a comment, because it runs where the secrets are.
- **Alternative rejected (Paul):** a JSON key of the service account as a GitHub secret. It would be a long-lived credential to rotate and protect.

### 6. Workflow `release.yml`

- **`ci.yml` becomes reusable:**
  - It gains the trigger `workflow_call`.
  - Its push trigger is limited to branches (`push: branches: ['**']`). With only a branch filter, pushing a tag no longer starts it, so a release tag is not checked twice.
  - `pull_request` stays.
  - Its steps stay exactly as they are and live only there.
- **Trigger:** `release.yml` runs on `on: push: tags: ['v*']`, with `concurrency: release` and no cancelling. Top-level `permissions: contents: read`.
- **Job `version`:** no environment and no secrets. It checks out the code, runs `printVersionName` and compares the result with `${GITHUB_REF_NAME#v}`. If they differ, it fails and names both.
- **Job `verify`:** `uses: ./.github/workflows/ci.yml`, with no secrets passed. A tag therefore runs exactly the checks a branch push runs, and a new check in `ci.yml` applies to releases at once. It runs in parallel with `version`.
- **Job `publish`:** `needs: [version, verify]`, `environment: play`, `permissions: { contents: read, id-token: write }`. Because a mismatching tag fails `version`, the environment `play` is never entered for it.
  1. Checkout and setup.
  2. Decode `UPLOAD_KEYSTORE_BASE64` to `$RUNNER_TEMP/upload.jks`.
  3. `./gradlew :androidApp:bundleRelease` with the three `ORG_GRADLE_PROJECT_*` variables.
  4. The auth action.
  5. `./gradlew :androidApp:publishReleaseBundle`.
  6. Upload the bundle and `mapping.txt` as artifacts.
  7. An `if: always()` step deletes the keystore.
- **Why auth is late:** auth comes after the build, so the Google token is fresh when the upload starts.
- **Gradle cache:** every workflow sets `cache-provider: basic` on `gradle/actions/setup-gradle`. The default, Enhanced Caching, is a proprietary library and would also run in the job that holds the upload key. `publish` also sets `cache-read-only: true`, which the basic provider respects (checked in the source of v6): it restores a cache but never saves one.
- **Why separate jobs:** the keystore only reaches a runner once the checks have passed. All jobs build from the same commit.
- **Alternative rejected (Paul, 2026-12-14):** copying the steps of `ci.yml` into `verify`. Two copies would drift apart.

### 7. GitHub environment `play`

- **Deployment rule:** "Selected branches and tags" with a single tag rule `v*`. No required reviewers (Paul's choice).
- **Secrets:** `UPLOAD_KEYSTORE_BASE64`, `UPLOAD_STORE_PASSWORD`, `UPLOAD_KEY_PASSWORD`.
- **Variables:** `PLAY_WIF_PROVIDER` (full provider resource name) and `PLAY_SERVICE_ACCOUNT` (email).
- Nothing release-related is a repository-level secret.

### 8. Checks on the release variant

- **`checkNoProprietaryDependencies`** reads both `debugRuntimeClasspath` and `releaseRuntimeClasspath`.
- **New `checkReleasePermissions`** reads the merged manifest of the `release` variant, without signing or R8. It fails on any `uses-permission` other than `de.scoremate.app.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`.
- Both are wired into `check`, so `ci.yml` runs them on every branch push and pull request, and through `verify` on every release tag.

## Risks / Trade-offs

- **[GPP is in maintenance mode]** → It is a build-time tool only and has a small surface (one upload task). If a future AGP breaks it, decision 4 names the replacements. The Google-side setup stays the same, because both alternatives accept Application Default Credentials or a credentials file.
- **[GPP 4.1.2 is not documented as tested with AGP 9.4.1 and Gradle 9.8.1]** → Task 2.1 checks that the plugin applies and the publish tasks exist before anything else is built on it.
- **[R8 strips something only the release uses, e.g. the serialized back stack]** → Paul's phone test covers process death on the release build. A fix is a keep rule plus a new versionCode.
- **[The first upload through the API is refused]** → GPP's README says only an app's very first upload must be manual. If Play still refuses, Paul uploads the bundle from the workflow artifact once in the Play Console, and later tags use CI.
- **[Play Console permission names change]** → The guide names the intent, not only the labels: this app only, testing tracks only, no account permissions.
- **[A new service account in Play can take a while to become usable]** → The guide says to wait and retry before debugging.
- **[Play has the wrong upload key registered]** Until the reset Paul requested on 2026-12-15, the app signing key (`24:72:…`) was also registered as the upload key. Play refuses a bundle signed with the real upload key (`6D:4A:…`) until the reset takes effect on 2026-12-17, 13:01.
  - → No tag `v0.1.0` before then. First, Paul checks in the Play Console that the upload key shows `6D:4A:…` (guide step 9, task 5.2).
  - → Both fingerprints are in `docs/release.md`, with the rule that they must differ.
  - If a tag is pushed too early, only the upload fails. The versionCode stays free, and the tag can be deleted and pushed again later.
- **[Play cannot send the release for review automatically]** The Play Console has an unsubmitted change to the de-DE store listing (app name "ScoreMate"). In such a case Play may refuse a commit with "Changes cannot be sent for review automatically".
  - GPP then commits again with `changesNotSentForReview=true` (decision 4). The workflow stays green, but the release waits under Publishing overview until someone sends the changes for review, and the listing change goes along with it.
  - → **Before the first tag** (guide step 9, task 5.2), Paul sends the pending listing change for review or discards it, so Publishing overview is empty.
  - → **After every release,** the release procedure in `docs/release.md` says to check Publishing overview. If changes are waiting there, the fallback was used: Paul checks what is waiting and sends it for review.
  - **Outcome (2026-12-18):** the listing change could be neither sent nor discarded. Sending is blocked while the App content declarations in the dashboard are missing, and discarding only resets the form. `v0.1.0` went through to the internal track anyway. So this one listing change may stay waiting. Only a release waiting there as well is a problem (`docs/release.md`, guide step 9 and "Releasing a version" step 6).
- **[Anyone with write access can push a `v*` tag]** → The tag ruleset in guide step 7 restricts creating `v*` tags to Paul. The provider condition and the environment rule do not replace it, since they trust any `v*` tag in the repository.

## Migration Plan

1. Paul follows the guide in `docs/release.md` (Google Cloud, Play Console, GitHub). Nothing in the repository depends on it until a tag is pushed.
2. The build and workflow changes are merged. Pushes and pull requests behave as before, plus the two release-variant checks.
3. Paul builds a release bundle locally once (`./gradlew :androidApp:bundleRelease`) to check the local properties.
4. From 2026-12-17, 13:01, Paul checks in the Play Console that the registered upload key is `6D:4A:…`, and that nothing besides the pending de-DE listing change waits in Publishing overview (see the outcome note under Risks).
5. Paul pushes `v0.1.0`. If the publish job fails before the upload, versionCode 10 is still free: fix the cause, delete and re-push the tag.
6. **Rollback:** delete `release.yml` or the environment `play`, and remove `workflow_call` from `ci.yml` if wanted. Revoke access by deleting the provider or removing the service account in the Play Console. The upload key is not affected by any of this.
