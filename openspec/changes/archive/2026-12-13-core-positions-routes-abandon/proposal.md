# Proposal

## Why

Step 2 builds the first Android app: offline 1v1 X01 with Board input, saving and resuming. The app needs three things from the shared core that do not exist yet (R22: rules exist once):

- **Abandoning a Match.** Open Matches can be resumed, so they must also be abandonable.
- **Checkout routes** for the Match screen.
- **Dart positions,** so Board input (and later Camera input) can record where each Dart landed, decided by one function on every platform ([ADR-0005](../../../docs/adr/0005-dart-positions-on-a-real-board.md)).

This is change (a) of step 2. Change (b) adds the Android app in portrait, and change (c) adds landscape and Moments.

## What Changes

- **Abandon.** A new intent abandons a Match that is in progress or awaiting confirmation. An abandoned Match has no winner and accepts nothing further.
- **Board geometry and positions.**
  - A fixed integer board table holds the regulation ring diameters and 20 segment boundary vectors, in tenths of a millimetre.
  - A single function turns a position into a Dart, using integer arithmetic only.
  - The table is public, so the app can draw its board from it.
- **Darts carry their entry data.** A Dart intent carries its input method (Board, Keypad, Camera), its position when the method has one, and the time it was entered.
  - The core rejects a missing position (Board and Camera input).
  - It rejects a position that is not allowed (Keypad input) or out of range.
  - It rejects a position whose value differs from the Dart.
  - **BREAKING** for the core API only (no other code uses it yet): `Intent.ThrowDart` gains fields, and every intent carries the time it was entered.
- **Checkout routes.** A fixed table in the core gives one Checkout route per Out Rule, remaining score and Darts left. The Match state shows it to the Side to throw only when that Side has met the In Rule and can finish with the Darts left. The table matches the reviewed list in [docs/checkout-routes.md](../../../docs/checkout-routes.md).
- **Golden cases** gain an abandoned Match and Darts with positions, including positions exactly on a wire.

**Out of scope:**

- the Android target and the app (change (b))
- storage
- converting stylised-board taps to real positions (the app's job)
- statistics across Matches, where abandoned Matches will be left out
- Keypad input UI, Camera input, and the GDO X import's handling of old positions

## Capabilities

### New Capabilities

- `board-geometry`: the regulation board as integer data (positions, rings, segments) and the one function that turns a position into a Dart.
- `checkout-routes`: which Checkout route is shown for an Out Rule, remaining score and Darts left, and when one is shown at all.

### Modified Capabilities

- `x01-match`:
  - abandoning a Match
  - Dart intents carry input method, position and time, and positions are checked against values
  - every intent carries its time
  - the Match state includes the Checkout route
- `rules-parity`: golden cases must also cover an abandoned Match, Darts with positions (including positions next to wires) and Checkout routes.

## Impact

- **Code:** `core/src/commonMain` gains:
  - `BoardPosition`, `InputMethod`, the board table and value function
  - the Checkout route table
  - the abandon intent and a `MatchAbandoned` rejection
  - new rejection reasons for positions
  
  `Intent`, `Match`, `MatchState` and `Replay` change. The golden-case format gains position and abandon syntax.
- **Docs:** [docs/checkout-routes.md](../../../docs/checkout-routes.md) is the reviewed source of the route table. Paul reviews it before the table is implemented.
- **Dependencies:** none. `core` stays pure Kotlin, without IO or floating point.
