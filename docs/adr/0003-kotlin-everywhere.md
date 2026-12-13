# Kotlin everywhere: a shared rules core, a native Android app and a Ktor server

ScoreMate is written in Kotlin throughout. A Kotlin Multiplatform core holds the scoring rules, statistics, tournament logic, number formatting and the export format. A Compose Multiplatform UI runs as the native Android app and as the browser client. A Ktor server on the JVM serves the browser client and hosts online play. We chose Kotlin for three reasons: Camera input runs best with native access to the camera and an on-device model (R7), the offline-first app (R1) should be a real native app, and the same core compiles natively for a later iOS app (R6). R22 ("rules exist once") is met, but it did not decide the choice, because any stack that uses one language everywhere meets it. Kotlin, Gradle and Compose are new to Paul, and agents are slightly weaker in Kotlin than in TypeScript. We accept that learning curve on purpose (R15).

## Considered options

- **TypeScript everywhere** (a TS core, React Native or Capacitor for Android, a Node server, a web UI). Rejected. It meets R22 just as well, starts faster, makes the browser client trivial, and agents are strongest in it. But the camera and detection pipeline would sit behind a bridge, and the result would be a web-style app rather than a native one.
- **A TypeScript browser UI on top of the Kotlin core exported to JS.** Rejected. It would mean two toolchains (Gradle and npm) and a JS export layer to maintain for the core.

## Shape

- **Modules.** One Gradle repository with these modules:
  - `core`: rules, statistics, tournaments, number formatting, export/import. Pure Kotlin, no IO. For export and import, `core` only produces and reads the contents: the CSV texts and the manifest, as a map from file name to text. It also runs all validation. Zipping and unzipping happen on each platform, at the boundary.
  - `protocol`: wire types and protocol version.
  - the Compose Multiplatform app: Android, plus web through Wasm with a Kotlin/JS fallback.
  - `server`: Ktor.

  The detection model stays outside in `model/` ([ADR-0002](0002-detection-model-behind-a-contract.md)). Dependencies are wired with plain constructors, without a DI framework.
- **Numbers.** Only integers are stored. The core computes, rounds (to 2 decimals, half-up) and formats every derived figure for each language. Derived figures are computed and rounded in integer arithmetic, never through floating point. Rounding a `Double` half-up gets values like 45.665 wrong, because they cannot be stored exactly. Platforms never format numbers themselves, because `Double.toString` differs between JVM, JS and Wasm.
- **Storage.** SQLite through SQLDelight, on Android and on the server. The schema is plain SQL and migrations are verified in the build. PostgreSQL is not supported.
- **Server.**
  - Ktor on a JVM (Temurin) inside one Docker image for amd64 and arm64. The image contains the browser client, and all data lives in one volume.
  - The heap is capped (e.g. `-Xmx256m`), and the self-hosting guide states the minimum RAM.
  - Backups are taken with `VACUUM INTO`.
  - Supported hosts are a small VPS, a PaaS with a persistent volume, and a Raspberry Pi 4 or 5. A PaaS without persistent storage is not supported.
- **Transport and security.**
  - Real-time traffic uses WebSockets carrying JSON (kotlinx.serialization).
  - Connections use only HTTPS/WSS. TLS comes from the PaaS or from Caddy in front of the container. Cleartext is allowed only to `localhost` in debug builds.
  - Passwords are hashed with Argon2id.
  - Sessions are random tokens stored hashed in SQLite, not JWTs, so that a password reset ends every session of that Account immediately.
- **Operator tools.**
  - The Operator works through screens in the client.
  - The image has exactly one CLI command. It creates the first Operator, or resets that Operator's password when they have locked themselves out.
- **Translations (R16).**
  - One set of Compose Multiplatform string resources (DE/EN/ES, with plurals) in common code, used by Android and the browser.
  - The server sends codes, never text.
  - A test fails if a key is missing in any language.
- **Android.**
  - The minimum version is API 26 (Android 8).
  - The app uses no Google Play Services and no other proprietary library: no Firebase, ML Kit, Crashlytics or analytics. The reasons are the GPL and that no data leaves the device except to a server the user chooses to play on, or into the user's own end-to-end encrypted Android backup.
  - Android backup stays on, but only end-to-end encrypted (amended 2026-12-11). Cloud backup requires client-side encryption, which Android offers once the device has a screen lock. Transfer to a new device is allowed. On Android versions that cannot require encryption (API 26–27), app data is excluded from cloud backup.
  - Fonts are bundled in the APK, not fetched through Google's downloadable-fonts provider, which needs Play Services. Google Sans Flex ships with its licence text.
- **Distribution.**
  - Mainly the Play Store, plus the APK in GitHub Releases.
  - Both are signed with Paul's own key, which is also uploaded to Play App Signing. Users can therefore switch between Play and GitHub builds without uninstalling and losing their offline data.
  - The keystore is never in the repository and is backed up in two places. CI signs builds using secrets.
  - Done on 2026-12-11: the Play listing `de.scoremate.app` was upgraded to Paul's own app signing key, with a separate upload key for the Play Console. GitHub APKs are signed with the app signing key. Identity, versionCode, key aliases and the certificate fingerprint are in [docs/release.md](../release.md).
  - F-Droid may come later, once the licence of the model weights is clear.
- **Detection model.**
  - The model ships inside the app, so Camera input works immediately and offline.
  - The repository holds only the model's file name and checksum. A release build downloads the weights from GitHub Releases and fails if the checksum is wrong. The Play base-module size is checked with `bundletool get-size total`.
  - A build without the model still succeeds and produces an app without Camera input. This keeps proving that the app is complete without a model (R20).
  - Importing a model file stays possible.
  - Devices without ARM64 get a clear notice that Camera input is unavailable.
  - The concrete inference runtime is chosen in model contract v1. It must be open source, run on the device and need no Play Services.
- **iOS stays real.** `core` and `protocol` declare iOS targets from the start. CI compiles them and runs the common tests on macOS: nightly or manually while the repository is private, on every change once it is public. Local Linux builds skip the iOS targets.
- **Proof of R22.** The core's tests live in common code and run on JVM, Android, JS, Wasm and iOS. Golden test vectors (Dart sequences with expected results, including formatted numbers) must match character for character on every target.
- **GDO X acceptance test.** A separate test checks the rules against real data, the GDO X tournament from the old server. It reads the old database dump from the path in `SCOREMATE_GDO_DUMP` and is skipped when that variable is not set. No copy or extract of the dump is ever placed in the repository folder.

## Browser client: target, spike, fallback

The target is the shared Compose UI on the web, through Wasm with a Kotlin/JS fallback. Compose for web is still Beta, so a spike decides before the first online change; the first offline Android change does not depend on it. The spike builds the scoring screen with Board input and must pass all of these on Safari on an iPhone and Chrome on a PC:

1. Acceptable load time over Wi-Fi.
2. Precise touch input on the drawn board.
3. Unsent intents in IndexedDB survive a reload.
4. The WebSocket reconnects.
5. Text input with umlauts and ñ.
6. Sound plays.
7. The UI is readable on a big screen.

If any of these fails, the fallback is a small separate browser UI in Kotlin/JS that renders to the DOM. It still shares the core, the protocol, sync, state logic and the translations. Only the screens are separate. The outcome is recorded as an amendment to this ADR.

The browser client keeps unsent intents and the running Match in IndexedDB, so a Wi-Fi drop, a reload or a crash loses nothing (R18). It does not start without the server: there is no service worker and no offline app shell (R5).

## Consequences

- Everything runs on one toolchain (Gradle), and the learning curve is front-loaded. The first changes build the core as a plain Kotlin library with tests before any UI.
- The licence of the model weights and the training data must be settled before the first public release, because the weights ship inside the APK.
- Dropping the "no proprietary dependencies" rule later, for example for crash reporting, would be a new decision, not a quiet addition.
- Supporting a LAN-only server without a domain and HTTPS would also be a new decision.
