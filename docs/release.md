# Release and signing

Facts the Android build and the release process rely on. The reasons are in [ADR-0003](adr/0003-kotlin-everywhere.md) (Distribution). No key, keystore or password is ever stored in this repository.

## App identity

- **applicationId:** `de.scoremate.app`. It is the existing Play Console listing of the old app, which was only ever on internal testing. It can never change.
- **Debug builds:** `de.scoremate.app.debug`, so a debug build installs next to the release.
- **Code packages** stay `scoremate.*` (for example `scoremate.core`); they are independent of the applicationId.
- **versionCode:** the first release of the new app is **10**, higher than any build of the old app. Every later release counts up from there.

## Signing

Play App Signing uses Paul's own app signing key. It was upgraded from the old key on 2026-12-11. So Play builds and the APKs in GitHub Releases carry the same signature, and users can switch between them without losing their offline data.

| Key | Used for | Alias | Kept at (Paul's machine) |
|---|---|---|---|
| App signing key | Signing the APKs for GitHub Releases. Google signs Play installs with the same key. | `scoremate-app` | `~/.config/scoremate/app-signing.jks` |
| Upload key | Signing the bundles uploaded to the Play Console only | `scoremate-upload` | `~/.config/scoremate/upload-keystore.jks` |

**App signing certificate, SHA-256** (public; use it to check a downloaded APK, and later for Android App Links):

```text
24:72:D5:99:AC:F8:24:B4:06:84:B7:AC:9F:CD:46:A1:55:22:34:2D:4A:3C:92:AC:DF:AF:20:04:F6:36:33:B7
```

**Upload certificate, SHA-256** (public; use it to check a release bundle and the upload key registered in Play):

```text
6D:4A:9B:F6:59:0A:00:82:89:33:7F:E6:8B:EB:18:E9:97:BB:60:D4:DC:C8:A7:20:A9:CD:BA:D0:99:7C:6A:45
```

**The two must be different.** If the Play Console shows the same fingerprint for both keys, the app signing key is registered as the upload key. Play then refuses every bundle CI signs. That was the case until Paul requested an upload key reset on 2026-12-15. The new upload key (`6D:4A:…`) is valid from 2026-12-17, 13:01.

To see which key signed a bundle:

```sh
keytool -printcert -jarfile androidApp/build/outputs/bundle/release/androidApp-release.aab
```

Rules:

- A GitHub Release APK must be signed with the **app signing key**, not the upload key. Otherwise it cannot update a Play install, nor be updated by one.
- Both keystores stay outside the repository and are backed up in two places. Local release builds read their paths and passwords from `~/.gradle/gradle.properties` or environment variables.
- **CI holds only the upload key,** as secrets of the GitHub environment `play`. The app signing key never goes to CI, at least until the GitHub Release APK is built (a later change).
- Losing the upload key is recoverable: request an upload key reset in the Play Console. The new key only becomes valid after a waiting period (two days in December 2026). Losing the app signing key is not: GitHub APKs could then no longer update existing installs.

## Publishing to the internal test track

Introduced by the OpenSpec change `release-signing` (archived as `openspec/changes/archive/2026-12-18-release-signing`); the requirements are in the main spec [android-release](../openspec/specs/android-release/spec.md).

- **What a release is:** an App Bundle of `de.scoremate.app`, built with R8 and signed with the upload key. CI uploads it with Gradle Play Publisher to Play's **internal** track as a completed release. Play re-signs it with the app signing key.
- **What starts it:** pushing a tag `v<versionName>`. The workflow `.github/workflows/release.yml` runs every check first. Then it builds and uploads in the environment `play`. It stops if the tag does not match `versionName` in `androidApp/build.gradle.kts`.
- **How CI signs in to Google:** no Google key exists. The workflow exchanges its GitHub identity token for a short-lived token of a service account through Workload Identity Federation. The provider accepts only tokens from this repository, from a `v*` tag and from a job in the environment `play`.
- **What the service account may do:** in the Play Console it sees only this app. It can view it and release to testing tracks. It cannot release to production, has no account permissions and is no admin. In Google Cloud it has no role and no key.
- **CI checks on the release variant:** `./gradlew check` runs these release checks on every branch push, every pull request, and every release tag (through `ci.yml`):
  - `checkNoProprietaryDependencies` covers both the debug and the release runtime classpath.
  - `checkReleasePermissions` fails if the merged release manifest requests any permission besides the app's own `de.scoremate.app.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`, which AndroidX adds.
  - `licenseeAndroidDebug` and `licenseeAndroidRelease` (from [Licensee](https://github.com/cashapp/licensee)) fail if a library in the app states no licence or one that is not allowed.
  - `checkLicenceTexts` fails if a licence that is in use has no text in the app.

  If one of the two licence checks fails for a new library:
  1. Check whether its licence fits GPL-3.0-or-later. If it does not, or if the library states none, the library cannot be used.
  2. Add the licence's SPDX identifier as `allow("…")` to `licensee { }` in `androidApp/build.gradle.kts`.
  3. Add its full text as `app/src/commonMain/composeResources/files/licences/<SPDX identifier>.txt`. The Licences page then lists it without any other change.

  None of these checks needs a key.

### Releasing a version

1. In `androidApp/build.gradle.kts`, raise `versionCode` by one and set `versionName`, for example `0.2.0`. Play refuses a versionCode it has seen before.
2. Update the German release note in `androidApp/src/main/play/release-notes/de-DE/default.txt` (at most 500 characters). The listing has only `de-DE`.
3. Commit, push, and wait for CI to be green.
4. Do the preparation of the [update check](#update-check) below, before the new version reaches Play. Then tag and push the tag:

   ```sh
   git tag v0.2.0
   git push origin v0.2.0
   ```

5. Watch the "Release" workflow in GitHub Actions. When it is green, the version shows in the Play Console under Testing › Internal testing, and testers get it from Play.
6. Open **Publishing overview** in the Play Console. The only thing allowed to wait there is the de-DE store listing change ("Sprache hinzufügen", app name "ScoreMate", see step 9 below). It does not block the internal test.
   - If the release itself is waiting there too, Play refused to send it for review automatically. Gradle Play Publisher then commits it with `changesNotSentForReview=true` and does not say so in the log.
   - In that case, send the release for review. Testers do not get it before that.
7. Update the app on the phone and finish the [update check](#update-check).

If the workflow fails **before** the upload, the versionCode is still free. Fix the cause, then delete and push the tag again (`git push --delete origin v0.2.0`). If it fails **after** the upload, raise the versionCode again.

A local release bundle is built with `./gradlew :androidApp:bundleRelease`. It needs the three properties from step 8 below. Without them it fails and names them, while `./gradlew check` and debug builds work without any key.

#### Update check

Part of every release. It checks on a real phone that saved data survives an update from Play, as the requirement "Saved data survives app updates" in [match-storage](../openspec/specs/match-storage/spec.md) demands.

Results so far:

| Update | Date | Result |
|---|---|---|
| 0.1.0 (10) → 0.2.0 (11) | 2026-12-18 | Not checked: the app was uninstalled before the update, so the data was gone. |
| 0.2.0 (11) → 0.3.0 (12) | 2026-12-20, 20:02 | Passed, on Paul's phone, updated from Play without uninstalling. |
| 0.3.0 (12) → 0.3.1 (13) | 2026-12-22, 16:44 | Passed, on Paul's phone, updated from Play without uninstalling. Some points not checked, see below. |
| 0.3.1 (13) → 0.4.0 (14) | 2026-12-31, 16:44 | Passed, on Paul's phone, updated from Play without uninstalling. Some points not checked, see below. |

Details of the update to 0.3.0, as Paul reported them:

- **Passed:**
  - The open Match was unchanged: PartyPaul 116 against Guest 1 141, Legs 0 : 0, with the Darts 20 and 5 of the open Visit.
  - PartyPaul was still to throw, with the third Dart open, seen on a screenshot taken with adb on the phone.
  - Paul continued exactly this Match after the update and played it to the win.
  - The remembered setup was there: PartyPaul and Guest 1, starter by Bull-off. 501, First to 3 Legs, Straight In and Double Out are also the defaults, so they do not show that the setup was kept.
  - The Profile PartyPaul was there, as part of the remembered setup.
  - The app opened in indigo and dark, with the board, as nothing had been chosen in 0.2.0.
  - On the release build, the Keypad, the colours, a start in light, the Licences and all four Moments worked.

Details of the update to 0.3.1, as Paul reported them and as checked with adb and a screenshot on the phone (Pixel 11 Pro, Android 17, phone language English):

- **Passed:**
  - Play installed 0.3.1 (versionCode 13) at 16:44; the first install is still 2026-12-18, so the app was not reinstalled.
  - The open Match was unchanged: PartyPaul 241, to throw, with Single 20 and two Darts open; Guest 1 155.
  - The second, older open Match was still there.
  - The remembered setup was there: PartyPaul and Guest 1, 301, First to 3 Legs, Double In, Double Out, starter by Bull-off. The Profile PartyPaul was there as part of it.
  - Grün, Hell and the Keypad were kept.
  - The row "Language" showed System, and the app was English like the phone.
- **Not checked:**
  - Continuing the Match and playing it to the end.
  - On the release build, a language chosen in the app showing in Android's settings and the other way round. The debug build passed it on the same phone.
  - The format of an average on the summary in German and English. The debug build passed it on the emulators.
  - The total number of Darts thrown, which the screen does not show.

Details of the update to 0.4.0, as Paul reported them ("passt alles: offenes Match, Statistik, Einstellungen") and as read with adb on the phone (Pixel 11 Pro, Android 17, phone language English):

- **Passed:**
  - Play installed 0.4.0 (versionCode 14) at 16:44:50; the first install is still 2026-12-18, so the app was not reinstalled.
  - The open Match was unchanged: PartyPaul 241, to throw, with Single 20 and two Darts open; Guest 1 155. On Stats, "Alle Matches" marks it "Open", and the second, older open Match too.
  - The finished Matches from before the update are on Stats and in the Match history: PartyPaul against Guest 1 on 18 Dec. (0 : 3) and against Amelie on 30 Dec. (1 : 0). Their details show their Legs.
  - The Profiles, the remembered setup (PartyPaul against Amelie, 501, First to 1 Leg, Double Out, starter by Bull-off), the colour, the brightness, the language and the input method were kept.
  - Play shows the tab bar, and Tournaments shows "Kommt bald".
  - The Stats page with Paul's own Matches is ready in 7 ms; the load test with 1000 Matches is written in the stats-tab design, decision 9.
- **Not checked:**
  - Playing the open Match to its end, its counting in the figures, and its summary with the figures table. It was still open in the middle of the Visit after the check.
  - The total number of Darts thrown, which 0.3.1 does not show.
  - What TalkBack says for the tabs and the figures table (the accessibility tree is right; nobody listened to the speech, task 8.3).

Before pushing the tag, with the previous version installed from Play (not the debug build):

1. Have at least one Profile, and start a Match with a setup that differs from the default, so the remembered setup can be recognised.
2. Leave the Match open in the middle of a Visit. Note the score, the Darts of the Visit and whose turn it is.

When the new version is available:

1. Update from Play. **Do not uninstall the app and do not clear its data:** both delete everything, and the check is lost for this release.
2. Check that:
   - the open Match is still there with the same score, Darts and turn, and can be continued and finished
   - the Profiles are still there
   - the remembered setup is still there
3. Record the result with both version numbers. If the check could not be done, record it as not checked, not as passed.

### One-time setup (Paul)

Do these steps once, in order. They need the [Google Cloud CLI](https://cloud.google.com/sdk/docs/install) (`gcloud`), the GitHub CLI (`gh`), and owner access to the Play Console account and to `scoremate-app/scoremate`. Nothing here goes into the repository. The values in angle brackets are yours to fill in; the names `github`, `scoremate` and `play-publisher` are suggestions that the rest of this guide uses.

**1. Google Cloud project.** Create a project that holds only the release identity, and switch on the APIs it needs. Billing is not needed.

```sh
gcloud auth login
export PROJECT_ID=<your-project-id>      # globally unique, e.g. scoremate-release-<something>
gcloud projects create "$PROJECT_ID" --name="ScoreMate release"
gcloud services enable androidpublisher.googleapis.com iam.googleapis.com \
  iamcredentials.googleapis.com sts.googleapis.com --project="$PROJECT_ID"
export PROJECT_NUMBER=$(gcloud projects describe "$PROJECT_ID" --format='value(projectNumber)')
export REPO_ID=$(gh api repos/scoremate-app/scoremate --jq .id)   # 1488736130
```

**2. Workload identity pool.**

```sh
gcloud iam workload-identity-pools create github \
  --project="$PROJECT_ID" --location=global --display-name="GitHub Actions"
```

**3. Provider with the attribute condition.** It trusts GitHub's token issuer, but only for this repository (by name and by ID), only for `v*` tags, and only for jobs in the environment `play`. The repository ID protects against a deleted repository whose name someone else takes.

```sh
gcloud iam workload-identity-pools providers create-oidc scoremate \
  --project="$PROJECT_ID" --location=global --workload-identity-pool=github \
  --display-name="scoremate-app/scoremate" \
  --issuer-uri="https://token.actions.githubusercontent.com" \
  --attribute-mapping="google.subject=assertion.sub,attribute.repository=assertion.repository,attribute.repository_id=assertion.repository_id,attribute.ref=assertion.ref,attribute.environment=assertion.environment" \
  --attribute-condition="assertion.repository == 'scoremate-app/scoremate' && assertion.repository_id == '$REPO_ID' && assertion.ref.startsWith('refs/tags/v') && assertion.environment == 'play'"
```

Check it:

```sh
gcloud iam workload-identity-pools providers describe scoremate \
  --project="$PROJECT_ID" --location=global --workload-identity-pool=github \
  --format='value(attributeCondition)'
```

**4. Service account, without roles and without keys.** Only identities from the provider may act as it. Do not create a key for it, and do not give it any project role.

```sh
gcloud iam service-accounts create play-publisher \
  --project="$PROJECT_ID" --display-name="ScoreMate Play publisher"
export SA_EMAIL="play-publisher@$PROJECT_ID.iam.gserviceaccount.com"
gcloud iam service-accounts add-iam-policy-binding "$SA_EMAIL" \
  --project="$PROJECT_ID" --role=roles/iam.workloadIdentityUser \
  --member="principalSet://iam.googleapis.com/projects/$PROJECT_NUMBER/locations/global/workloadIdentityPools/github/attribute.repository_id/$REPO_ID"
gcloud iam service-accounts keys list --iam-account="$SA_EMAIL" --managed-by=user   # must print nothing
```

**5. Note the two names for GitHub.** They are not secret.

```sh
echo "projects/$PROJECT_NUMBER/locations/global/workloadIdentityPools/github/providers/scoremate"   # PLAY_WIF_PROVIDER
echo "$SA_EMAIL"                                                                                 # PLAY_SERVICE_ACCOUNT
```

**6. Invite the service account in the Play Console.** If the Play Console asks you to link a Google Cloud project under Setup › API access, link the project from step 1 first.

1. Go to **Users and permissions** and choose **Invite new users**.
2. Enter the service account's email address (`$SA_EMAIL`).
3. Leave every **account permission** unticked: no admin, nothing account-wide.
4. Under **App permissions**, choose **Add app** and pick only ScoreMate (`de.scoremate.app`).
5. For that app, tick only these two:
   - **View app information (read-only)**
   - **Release apps to testing tracks**

   Leave everything else unticked, in particular "Release to production, exclude devices, and use Play App Signing". The labels may be slightly longer in the Console; what counts is this app only, testing tracks only.
6. Send the invitation. A service account needs no acceptance, but the access can take a while to become active: if the first upload is refused with a permission error, wait and try again before changing anything.

**7. GitHub environment, secrets, variables and tag ruleset.**

1. In the repository's **Settings › Environments**, create the environment **`play`**.
   - Under **Deployment branches and tags**, choose **Selected branches and tags**.
   - Add one rule of type **Tag** with the pattern `v*`, and no other rule.
   - Add no required reviewers.
2. Add the secrets to the environment, not to the repository. The passwords are typed at a hidden prompt, so they do not end up in the shell history.

   ```sh
   base64 -w0 ~/.config/scoremate/upload-keystore.jks \
     | gh secret set UPLOAD_KEYSTORE_BASE64 --env play --repo scoremate-app/scoremate
   gh secret set UPLOAD_STORE_PASSWORD --env play --repo scoremate-app/scoremate
   gh secret set UPLOAD_KEY_PASSWORD --env play --repo scoremate-app/scoremate
   ```

3. Add the two names from step 5 as environment variables:

   ```sh
   gh variable set PLAY_WIF_PROVIDER --env play --repo scoremate-app/scoremate \
     --body "projects/<PROJECT_NUMBER>/locations/global/workloadIdentityPools/github/providers/scoremate"
   gh variable set PLAY_SERVICE_ACCOUNT --env play --repo scoremate-app/scoremate \
     --body "play-publisher@<PROJECT_ID>.iam.gserviceaccount.com"
   ```

4. Check: `gh secret list --env play` shows the three secrets, `gh variable list --env play` the two variables, and `gh secret list` (repository level) none of them.
5. **Tag ruleset**, so that only you can create release tags. In **Settings › Rules › Rulesets**, choose **New ruleset › New tag ruleset**:
   - name it "Release tags" and set enforcement to **Active**
   - add **Repository admin** to the bypass list
   - target tags by the pattern `v*`
   - tick **Restrict creations**, **Restrict updates** and **Restrict deletions**

**8. Local release builds.** Add these lines to `~/.gradle/gradle.properties` (your home folder, never the project's `gradle.properties`). Gradle does not expand `~`, so write the full path.

```properties
scoremateUploadStoreFile=/home/<user>/.config/scoremate/upload-keystore.jks
scoremateUploadStorePassword=<keystore password>
scoremateUploadKeyPassword=<key password>
```

Gradle reads this file as Java properties, so a password is not always taken literally:

- A `\` starts an escape. Write `\\` for a single backslash.
- Spaces at the start of a value are dropped. Spaces at the end are kept and become part of the password.
- The safest way is to write every special character as `\uXXXX`: a backslash, a leading space, any non-ASCII letter. For example, `\` is a backslash and ` ` is a space.

The first local `./gradlew :androidApp:bundleRelease` shows whether Gradle read the password as intended. If not, it fails at signing because the password is wrong.

The file now holds passwords, so make it readable for you only:

```sh
chmod 600 ~/.gradle/gradle.properties
```

**9. Before the first release: check the upload key and Publishing overview.** Do not push `v0.1.0` before both are done.

1. **Upload key.** Not before 2026-12-17, 13:01, when the reset takes effect: open the app signing page in the Play Console (German: **App-Signatur**). Under the upload key (**Schlüssel hochladen**), the SHA-256 must start with `6D:4A` and match the upload certificate [above](#signing). The app signing key must still show `24:72:…`.
2. **Publishing overview.** The Play Console has an unsubmitted change to the de-DE store listing ("Sprache hinzufügen", app name "ScoreMate"). This one change may stay waiting:
   - It cannot be sent for review while the required declarations in the App content section of the dashboard are missing (privacy policy, data safety, content rating and so on).
   - Discarding it only resets the form; the change stays waiting.
   - It does not block the internal test: `v0.1.0` went through with it waiting on 2026-12-18.

   Check that nothing else is waiting. Anything waiting besides this listing change, in particular a release, has to be sent for review first.

Then push the first tag.

**Taking access away again:** delete the provider (`gcloud iam workload-identity-pools providers delete scoremate …`), or remove the service account under Users and permissions in the Play Console, or delete the environment `play`. Each one alone stops uploads; the upload key is not affected.

### Before anyone else gets write access

The release path trusts what reaches `main` and every `v*` tag, and the environment `play` releases without asking. That is fine while Paul is the only one who can write to the repository. Before anyone else gets write access, do all of the following:

1. **Only Paul is an admin.** Paul stays the only owner of the organisation `scoremate-app` and the only admin of the repository. Others get at most the role **Write**, never Maintain or Admin. Check with:

   ```sh
   gh api "orgs/scoremate-app/members?role=admin" --jq '.[].login'
   gh api repos/scoremate-app/scoremate/collaborators --jq '.[] | select(.permissions.admin) | .login'
   ```

   Both must print only Paul's login.
2. **CODEOWNERS.** Add `.github/CODEOWNERS` with Paul as owner of everything, and explicitly of `.github/`. The `.github/` line keeps the workflows and the CODEOWNERS file itself with Paul even if other paths get other owners later.

   ```text
   *          @<paul's-login>
   /.github/  @<paul's-login>
   ```

3. **Branch ruleset for `main`.** In **Settings › Rules › Rulesets**, choose **New ruleset › New branch ruleset**:
   - name it "main", set enforcement to **Active**, and target the default branch
   - tick **Restrict deletions** and **Block force pushes**
   - tick **Require a pull request before merging**, with:
     - 1 required approval
     - **Require review from Code Owners**
     - **Dismiss stale pull request approvals when new commits are pushed**
   - add **Repository admin** to the bypass list in the mode **For pull requests only**. Paul can then merge his own pull requests without a second reviewer, but nobody, Paul included, can push to `main` directly.
4. **Required reviewer for releases.** In **Settings › Environments › play**, tick **Required reviewers** and add Paul. Leave **Prevent self-review** off, so Paul can approve his own releases. From then on, every release waits in the "Release" workflow until Paul approves the `publish` job, and only then does it get the upload key and the Google token.

The tag ruleset from step 7 of the setup already limits `v*` tags to Paul.

## Store listing

Not needed before the first release; see [docs/design/README.md](design/README.md#store-listing) (title "ScoreMate: Darts Scorer", Fastlane metadata).
