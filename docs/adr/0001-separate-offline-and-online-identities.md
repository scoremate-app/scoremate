# Offline and online identities are never linked

A person can have a Profile on a device and an Account on one or more servers, but ScoreMate never links, merges or syncs them: offline Matches and their statistics live only on the device, online Matches and their statistics live only on the server they were played on, and the app shows online statistics separately. We chose this over syncing so that the app works completely without a server, a self-hosted server can be switched off between events without losing anything offline, and no server operator ever holds data about offline play.

## Consequences

- A player's lifetime statistics are split across their Profile and each Account; there is no combined view.
- Losing or wiping a device loses its Profiles and offline statistics, unless the device's own backup or export covers them.
- Adding sync later would be a new decision that overturns this one, not an extension of it.
