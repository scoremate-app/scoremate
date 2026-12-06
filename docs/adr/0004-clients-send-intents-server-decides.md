# Clients send intents, the server decides, one writer per Match

In online play, clients never send computed state. They send intents, each with an ID the client creates:

- **Scoring a Match:** Dart, Undo, Checkout confirmation, abandon, Bull-off result.
- **Running a Tournament (Organizer actions):** draw, walkover, reopening a Match, role changes.

The server checks every intent with the shared core and accepts or rejects it. The log of accepted intents is the source of truth: on the device and on the server, Match state, statistics and tables are derived from it and can always be rebuilt by the core. Exactly one device writes to a Match at a time. We chose this over syncing state or merging edits for four reasons:

- **R18 (connection loss):** catching up after a drop is safe, because intents are idempotent through their IDs and there is never a second writer to merge with.
- **R22 (rules exist once):** nothing is computed in two places.
- **Stats change safely:** a corrected statistics rule applies retroactively, and data imported from elsewhere (such as GDO X) is handled the same way.
- **R17 (local link later):** the intent stream does not depend on the transport, so a direct local link between devices would just be another transport.

This decision does not depend on the language choice in [ADR-0003](0003-kotlin-everywhere.md).

## Rules

- **Offline queue.** Only the scoring device's Match intents are queued while offline and caught up later. Organizer actions need a connection and are decided immediately.
- **Single writer.** Writing to a Match belongs to one device. It changes hands only by a handover, or when an Organizer explicitly takes it away.
- **Rejected intents.** If an Organizer takes writing rights away from a device that is offline, the server rejects that device's queued intents when it reconnects. The device shows them as rejected, so they can be re-entered by hand. Nothing entered is dropped silently.
- **Recomputation.** Derived figures may be cached, but they are recomputed when the core's version changes.

## Consequences

- Remote Matches, where Sides at different Boards score the same Match, need two writers. Supporting them will be a new decision that extends this one.
- The R19 export carries the Darts as the truth. It also carries derived summary tables for analysis, which import ignores.
