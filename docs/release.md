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

Rules:

- A GitHub Release APK must be signed with the **app signing key**, not the upload key. Otherwise it cannot update a Play install, nor be updated by one.
- Both keystores stay outside the repository and are backed up in two places. Local release builds read their paths and passwords from `~/.gradle/gradle.properties` or environment variables. CI reads them from GitHub secrets.
- Losing the upload key is recoverable through Play support. Losing the app signing key is not: GitHub APKs could then no longer update existing installs.

## Store listing

Not needed before the first release; see [docs/design/README.md](design/README.md#store-listing) (title "ScoreMate: Darts Scorer", Fastlane metadata).
