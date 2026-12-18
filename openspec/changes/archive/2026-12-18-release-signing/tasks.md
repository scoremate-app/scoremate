# Tasks

## 1. One-time setup outside the repository (Paul)

- [x] 1.1 Write the release procedure and the step-by-step setup guide in [docs/release.md](../../../docs/release.md): Google Cloud project, workload identity pool and provider with the attribute condition of design 5, service account without keys or project roles, Play Console invitation (this app only, view and testing tracks only), GitHub environment `play` with its tag rule, three secrets and two variables, tag ruleset, local Gradle properties. Written with the proposal on 2026-12-13. Verified by 1.2 to 1.4: every command there runs as written, and any correction goes back into the guide.
- [x] 1.2 Paul follows guide steps 1 to 6 (Google Cloud and Play Console). Verify:
  - `gcloud iam workload-identity-pools providers describe` prints the attribute condition of design 5 exactly
  - `gcloud iam service-accounts keys list --managed-by=user` for the service account prints nothing
  - `gcloud projects get-iam-policy` shows no role for the service account
  - the Play Console shows the service account with only `de.scoremate.app`, "View app information (read-only)" and "Release apps to testing tracks", and no account permissions
- [x] 1.3 Paul follows guide step 7 (GitHub environment `play`, secrets, variables, tag ruleset). Verify:
  - `gh api repos/scoremate-app/scoremate/environments/play` shows a custom deployment policy, and `.../deployment-branch-policies` shows only the tag rule `v*`
  - `gh secret list --env play` lists exactly the three secrets
  - `gh variable list --env play` lists exactly the two variables
  - `gh secret list` (repository level) lists none of them
- [x] 1.4 Paul adds the three `scoremateUpload*` properties to `~/.gradle/gradle.properties` (guide step 8). Verify:
  - `stat -c %a ~/.gradle/gradle.properties` prints `600`
  - `git status` shows no new file
  - `grep -r scoremateUploadStorePassword` inside the repository finds only the names, never a value

## 2. Release build

- [x] 2.1 Add Gradle Play Publisher 4.1.2 to `gradle/libs.versions.toml`, declare it in the root build file and apply it to `androidApp` with the `play {}` block of design 4. Verify `./gradlew :androidApp:tasks --all` lists `publishReleaseBundle`, and that `./gradlew check` still passes with AGP 9.4.1 and Gradle 9.8.1.
- [x] 2.2 Add the signing config from the three properties and the task `checkUploadSigning` (design 1). Verify:
  - with the properties overridden as blank (`-PscoremateUploadStoreFile= -PscoremateUploadStorePassword= -PscoremateUploadKeyPassword=`), `./gradlew :androidApp:bundleRelease` fails, names all three properties and leaves no `.aab` behind
  - with the same overrides, `./gradlew check :androidApp:assembleDebug` passes
  - with Paul's properties, `bundleRelease` succeeds, and `keytool -printcert -jarfile androidApp/build/outputs/bundle/release/androidApp-release.aab` shows the same SHA-256 as `keytool -list -v -keystore ~/.config/scoremate/upload-keystore.jks -alias scoremate-upload`
- [x] 2.3 Turn on R8 for `release` (design 2). Verify:
  - `bundleRelease` and `lintVitalRelease` pass and `mapping.txt` is written
  - `assembleRelease` gives an APK that, on the emulator `Pixel_6_API_36.0`, opens Play, plays a Visit, survives `adb shell am kill de.scoremate.app` while in the background on the Match screen, and resumes the Match
  - any keep rule needed is in `androidApp/proguard-rules.pro` with a comment naming the failure
- [x] 2.4 Add the task `printVersionName` (design 3). Verify `./gradlew -q :androidApp:printVersionName` prints exactly `0.1.0`.
- [x] 2.5 Add `androidApp/src/main/play/release-notes/de-DE/default.txt`, the listing's only language: one short German line saying this is an internal test of the new app, under 500 characters (design 4). Verify it is the only file under `release-notes/` and that `wc -m` reports fewer than 500 characters.

## 3. Checks on the release variant

- [x] 3.1 Extend `checkNoProprietaryDependencies` to `releaseRuntimeClasspath` (design 8). Verify it passes, and that adding `com.google.android.gms:play-services-base` as a temporary `releaseImplementation` makes it fail and name it (then remove it again).
- [x] 3.2 Add `checkReleasePermissions` and wire it into `check` (design 8). Verify it passes, and that a temporary `android.permission.INTERNET` in a release-only manifest makes it fail and name the permission (then remove it again).
- [x] 3.3 Update the dependency-check comment in `androidApp/build.gradle.kts` and the "CI" paragraph of [docs/release.md](../../../docs/release.md) so both name the release checks. Verify `./gradlew check` runs both new checks (visible in `--console=plain` output).

## 4. Release workflow

- [x] 4.1 Make `ci.yml` reusable (design 6): add `workflow_call` and limit `push` to `branches: ['**']`, keeping `pull_request` and every step unchanged. Verify:
  - `git diff .github/workflows/ci.yml` touches only the `on:` block
  - after Paul's next branch push, CI runs as before
- [x] 4.2 Write `.github/workflows/release.yml` with the jobs `version`, `verify` (`uses: ./.github/workflows/ci.yml`, no secrets) and `publish` of design 6. Pin `google-github-actions/auth` to a full commit SHA, with its version in a comment, and use the newest release of the action. Verify:
  - both workflow files parse (`python3 -c "import yaml,sys; [yaml.safe_load(open(f)) for f in sys.argv[1:]]" .github/workflows/ci.yml .github/workflows/release.yml`)
  - `release.yml` repeats none of `ci.yml`'s check steps
  - `ios.yml` is unchanged
  - no secret or variable name appears outside the `publish` job

## 5. First release (integration)

- [x] 5.1 Paul pushes a tag `v0.0.0-check` on the current commit. Verify:
  - the `version` job fails and names `0.0.0-check` and `0.1.0`
  - `publish` does not start, and the environment `play` shows no deployment for it
  - the "CI" workflow did not start a separate run for the tag; it ran only as `verify` inside "Release"

  Paul deletes the tag afterwards.
- [x] 5.2 Paul prepares the Play Console before the first tag (guide step 9), not before 2026-12-17, 13:01, when the upload key reset takes effect. Verify:
  - the app signing page shows `6D:4A:…` for the upload key and `24:72:…` for the app signing key, both matching `docs/release.md`
  - the pending de-DE listing change (app name "ScoreMate") is sent for review or discarded, and Publishing overview shows no changes waiting

  Done 2026-12-18, with one deviation. Both keys match. The listing change ("Sprache hinzufügen") could be neither sent (blocked while the App content declarations in the dashboard are missing) nor discarded (that only resets the form). The release went through anyway, so `docs/release.md` (guide step 9, "Releasing a version" step 6) and the `android-release` spec now allow this one change to wait; only a release waiting as well is a problem.
- [x] 5.3 Once 5.2 is done, Paul pushes `v0.1.0`. Verify:
  - all three jobs are green
  - the Play Console shows version 10 (`0.1.0`) as a completed release in the internal track, with its deobfuscation file and the German release note
  - Publishing overview shows nothing waiting, so GPP's `changesNotSentForReview` fallback was not needed
  - the workflow artifacts hold the bundle and `mapping.txt`

  Done 2026-12-18: tag `v0.1.0` on `main` (d278a9c), run 50300954118 with all three jobs green, "Committing changes" in the log, artifact `release-v0.1.0` present. Version 10 (0.1.0) is active in the internal track; only the listing change from 5.2 is waiting.
- [x] 5.4 Paul installs 0.1.0 from the internal track on his phone, next to the debug build. Verified when Paul confirms each of these on the release build:
  - a Match played, left, and resumed after a force stop
  - with "Don't keep activities": leaving the Match screen and the summary and returning to the same screen
  - the Match-winning dialog and Rematch
  - German, English and Spanish
  - the debug build still installed with its own data

  Done 2026-12-18: Paul installed 0.1.0 from Play and confirmed every point.

## Workflow follow-up

- Archive the change once 5.4 is confirmed; `android-release` then becomes a main spec.
- Before the first public release: the GitHub Release APK signed with the app signing key, and the store listing with Fastlane metadata (GPP's `src/main/play/` layout vs Fastlane gets decided there).
