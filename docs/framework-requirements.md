# Framework requirements

What the technology choice has to satisfy. The tech stack is decided last, in its own ADR, against this list. Each entry says what is needed, never how.

Status: **decided** = settled by Paul; **to confirm** = taken from the old project's notes and not yet confirmed for the rebuild.

## Running without a server

- **R1 · Offline first on Android** (decided). On the Android app, everything except online play works with no server and no network: Matches, Tournaments, Profiles, statistics, camera auto-scoring.
- **R2 · Server is optional and may be off** (decided). A server can be switched off between events; the app then loses only online play and the online statistics view.
- **R3 · Offline data stays on the device** (decided, [ADR-0001](adr/0001-separate-offline-and-online-identities.md)). No offline data ever goes to a server.

- **R17 · Offline means one device per Match** (decided). Without a server, a Match is scored on a single device; sharing a Match between devices requires online play. The choice must not rule out a direct local link between devices later. Offline Tournaments are limited to one Board for the same reason.
- **R19 · Open export and import** (decided). All offline data can be exported to, and imported from, an open table format that spreadsheets read, for backup, moving to a new device and your own analysis.

## Platforms

- **R4 · Android app** (decided).
- **R5 · PC: online only** (decided). On a PC, ScoreMate runs in the browser as a client that the server delivers; it is only for online play (scoring, running a Tournament, spectating, big screen). There is no offline use on a PC.
- **R6 · iOS: browser first, app later** (decided). iPhone users start with the browser client through their server's link, so online only. A native iOS app with offline play can come later, possibly built by the community, and must not require the rules to be implemented again (R22).

## Camera auto-scoring

- **R7 · Detection runs on the device** (decided). No server or cloud involved; works offline. The licence choice depends on this (see R13).
- **R20 · Replaceable detection model** (decided, [ADR-0002](adr/0002-detection-model-behind-a-contract.md)). The camera setup lives in the app; the detection model lives in a self-contained `model/` folder and reaches the app only through a versioned model contract, so it can be swapped or split into its own repository without changing the app. The app is complete without any model. Training data and images are never committed; model weights are published as release downloads under their own licence, not stored in the repository.
- **R8 · Camera on PC: not planned** (decided). Camera input is an Android feature. A webcam in the online browser client is at most a possible extra much later.

## Online play

- **R9 · Real-time online** (decided). In online play only: several devices see the same Match or Tournament live, both scorers at several boards and spectators. Typical use is a private server among friends.
- **R10 · Self-hosted server** (decided). No public server. Anyone can run their own on a common hoster using a short guide; no support. Paul's server is closed and invite-only.
- **R11 · Accounts without email** (decided). Username and password; the server operator resets forgotten passwords.
- **R18 · Survives connection loss** (decided). A device scoring an Online Match keeps scoring while disconnected and catches the server up when the connection returns; nothing entered is lost.
- **R12 · App and server versions drift** (decided). App updates arrive via the store, while a self-hosted server may stay old, so the app must detect an incompatible server and say so instead of failing silently.

## Project

- **R21 · Server-supplied packs** (decided). A server can supply its own Sound pack, and later a Skin pack, to the app. Private packs stay on that server and never enter this repository.
- **R13 · Open source, GPL-3.0-or-later** for app and server (decided). Deliberately not AGPL, because the server is only a meeting point and detection runs on the device. Revisit if detection ever moves to a server.
- **R14 · No money** (decided). No ads, no billing, no paid service needed to use the app.
- **R22 · Rules exist once** (decided). Scoring rules, statistics and tournament logic are implemented in exactly one place and shared by every client and the server, so offline and online results always match to the last decimal. A new client must never need its own copy of the rules.
- **R15 · Maintainable by one developer working with agents** (decided). Spec-driven with OpenSpec. Built in small steps toward the first release.
- **R16 · Languages: German, English, Spanish** (decided). All three from the first release.

## Open points for the tech stack ADR

The current leaning is Kotlin everywhere (a shared rules core, a native Android app, a server that also delivers the browser client), driven by R22. The stack ADR still has to answer:

1. **Browser client vs R18.** A PC scorer at a tournament must survive Wi-Fi drops, so even an "online only" browser client needs to keep entering Darts locally and catch up later.
2. **GDO X data.** The real, unrecoverable data from the old server (the GDO X tournament and its Darts): does it move to the new server? This affects the server database choice and the migration effort.
3. **Browser UI technology.** It has to be settled, ideally by a small spike, whether the browser client can share Android's UI (still beta for the web) or should be a separate small client that only shares the rules core.
4. **Check against every requirement**, especially R12 (version handshake), R16 (one set of translations for Android and browser), R17 (local link later), R19 (open export format), R20 (model contract on Android) and R21 (server-supplied packs on both clients).
5. **Learning curve.** Kotlin, Compose and Gradle are new to Paul, and agents are slightly weaker in Kotlin than in TypeScript; R15 has to weigh that.
