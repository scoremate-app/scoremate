# Design

## Context

`core` is a pure Kotlin Multiplatform library with no dependencies, no IO and no floating point in `commonMain`. `scripts/check-no-float.sh` guards the floating-point rule. Its API today:

- `Match.start(setup)` and `Match.apply(intent)`.
- `Intent` has three cases: `ThrowDart(dart)` and the singletons `Undo` and `ConfirmCheckout`.
- A `Match` keeps an append-only log of accepted intents. `effectiveDarts` is a fold over that log, and `MatchState` is replayed from it by `Replay`.
- Golden cases are text in `commonTest` and render the final state line by line.

Nothing outside `core` uses the API yet, and no Match is stored anywhere, so changing intent shapes needs no migration.

Positions follow [ADR-0005](../../../docs/adr/0005-dart-positions-on-a-real-board.md). The route list was reviewed as [docs/checkout-routes.md](../../../docs/checkout-routes.md). The requirements are in this change's four specs.

## Goals / Non-Goals

**Goals:**

- Every platform decides the value of every position identically, using integer arithmetic only.
- The route table in the core cannot drift from the reviewed list without a failing test.
- Change (b) can store and replay intents exactly as they are, including input method, position and time.

**Non-Goals:**

- Converting stylised-board taps to real positions, which happens in the app (change (b)).
- A Camera input pipeline. `InputMethod.Camera` exists only so the data model is complete.
- Statistics across Matches.

## Decisions

### 1. Intent shapes

- `data class BoardPosition(val x: Int, val y: Int)` holds tenths of a millimetre.
- `enum class InputMethod { Board, Keypad, Camera }`.
- Every intent carries `at: Long`, the time in epoch milliseconds:
  - `Intent.ThrowDart(dart: Dart, input: InputMethod, position: BoardPosition?, at: Long)`
  - `Intent.Undo(at)`, `Intent.ConfirmCheckout(at)` and the new `Intent.Abandon(at)`, all data classes. They were singletons; data classes make the log carry their times.
- `Match.effectiveThrows: List<Intent.ThrowDart>` replaces the fold's output. `effectiveDarts` stays, derived from it. Change (b) uses the throws to redraw the dots of the current and the previous Visit after a resume.

*Why a time on every intent, not only on Darts:* the Play screen sorts open Matches by when they were last played. The Match history needs to know when a Match was abandoned or confirmed. Both come from the time of the last intent.

*Alternative:* a separate `Throw` value class wrapping dart, input, position and time. Rejected: it adds a type without adding a rule, because `ThrowDart` already is that record.

### 2. Checks and their order

`Match.apply` checks in this order and returns the first reason:

1. Match finished → `MatchFinished`
2. Match abandoned → `MatchAbandoned`
3. For `ThrowDart`:
   - awaiting confirmation → `AwaitingConfirmation`
   - `dart.rejection` → `InvalidDart`
   - a position that is missing for Board or Camera input, present for Keypad input, or with a coordinate beyond ±10000 → `InvalidPosition`
   - `Board.dartAt(position) != dart` → `PositionMismatch`
4. For `Undo`, `ConfirmCheckout` and `Abandon`, the existing checks; `Abandon` itself needs none.

New `RejectionReason` entries: `InvalidPosition`, `PositionMismatch`, `MatchAbandoned`.

### 3. Abandon is derived, like confirmation

`Phase` gains `Abandoned`. The Match is abandoned when its last intent is `Abandon`. Because nothing is accepted afterwards, `Abandon` is always the last entry. Replay ignores `Abandon`, just as it ignores `ConfirmCheckout`, and `toState` sets the phase:

- `winner = null`
- `sideToThrow = null`
- `checkoutRoute = null`

Scores, Legs and the open Visit stay as replayed.

### 4. Board table and value rule

`object Board` in `commonMain` holds literal integers only:

- `RING_DIAMETERS`: 127, 318, 1980, 2140, 3240, 3400 (tenths of a millimetre). These are Bullseye, Single Bull, inner edge of the Treble, outer edge of the Treble, inner edge of the Double, outer edge of the Double. Diameters are used rather than radii because the Bullseye radius, 63.5, is not whole.
- `SEGMENT_ORDER`: 20, 1, 18, 4, 13, 6, 10, 15, 2, 17, 3, 19, 7, 16, 8, 11, 14, 9, 12, 5. Index 0 is the 20, then clockwise.
- `BOUNDARIES`: 20 direction vectors scaled by 10⁶, one per segment. Entry `i` is the wire counterclockwise of segment `i`, computed once as `round(10⁶·cos θ), round(10⁶·sin θ)` with θ = 99° − 18°·i and pasted as literals:

  ```text
   0 ( -156434,  987688)   5 ( 987688,  156434)  10 ( 156434, -987688)  15 (-987688, -156434)
   1 (  156434,  987688)   6 ( 987688, -156434)  11 (-156434, -987688)  16 (-987688,  156434)
   2 (  453990,  891007)   7 ( 891007, -453990)  12 (-453990, -891007)  17 (-891007,  453990)
   3 (  707107,  707107)   8 ( 707107, -707107)  13 (-707107, -707107)  18 (-707107,  707107)
   4 (  891007,  453990)   9 ( 453990, -891007)  14 (-891007, -453990)  19 (-453990,  891007)
  ```

`Board.dartAt(p)` works in `Long` throughout:

1. Ring: compare `4·(x² + y²)` with each `D²`, innermost first. The first diameter that is greater than or equal gives the ring, so a point on a wire belongs to the inner ring. Past the last diameter it is a Miss.
2. Segment, for the Single, Treble and Double rings: with `cross(a, b) = a.x·b.y − a.y·b.x`, the point is in segment `i` when `cross(B[i], p) ≤ 0` and `cross(B[i+1 mod 20], p) > 0`. That is clockwise of or on its counterclockwise wire, and strictly counterclockwise of the next wire. A point on a wire therefore belongs to the segment clockwise of it.
3. The largest product is about 10⁴ · 10⁶ = 10¹⁰, well inside `Long`.

The table *is* the board. The vectors are not exact angles, but the error is below 0.001 mm at the Double ring, and nothing ever recomputes them.

*Alternative:* polar angles with `atan2`. Rejected: floating point, so values near wires could differ between platforms, which is exactly what ADR-0005 rules out.

*Alternative:* an 18° lookup on rounded integer angles. Rejected: still needs trigonometry to get the angle.

### 5. Route table as the list's own text

`CheckoutRoutes` keeps the three tables of [docs/checkout-routes.md](../../../docs/checkout-routes.md) as raw Kotlin strings, row for row as written there: `| 170 | T20 T20 Bullseye | – | – |`. They are parsed lazily into a map keyed by Out Rule, score and Darts left. The parser accepts only the list's notation (`20`, `D16`, `T20`, `25`, `Bullseye`, `–`) and fails on anything else.

- **jvmTest** reads `../docs/checkout-routes.md` (relative to the `core` module, which is Gradle's test working directory). It checks that each table's rows equal the core's strings exactly. Editing either side alone fails the build.
- **commonTest** checks every route against the rules:
  - the Darts sum to the score
  - the last Dart meets the Out Rule
  - no route is longer than the Darts left, and none contains a Miss
  - no route is listed for a score that cannot be finished
  - no jumps: after a route's first Dart, the route for the rest with one Dart fewer is the rest of it
  
  It also covers the spec scenarios.

*Why text instead of a generated Kotlin map:* the reviewed list and the code are then literally the same characters, so review and implementation cannot disagree, and the list stays easy to edit by hand.

*Alternative:* computing routes from rules at runtime. Rejected: Paul wants one reviewed list that can be changed route by route, and the PDC card is a list, not a rule.

### 6. Route in the Match state

`MatchState.checkoutRoute: List<Dart>?` is set in `Replay.toState` when all of these hold:

- the phase is in progress
- the thrower has met the In Rule (`isIn`)
- `CheckoutRoutes.route(outRule, remaining, 3 − currentVisit.size)` exists

The thrower's remaining score already includes the Darts of the open Visit, so the route updates after every Dart.

### 7. Golden-case format

- `dart T20@0,1030` is a Board input Dart at that position. `dart T20` without `@` stays Keypad input, so the existing cases keep their meaning.
- New commands: `abandon -> ok | rejected <Reason>`.
- Times are synthetic, the intent's index in the case, because they do not affect the state.
- The state's first line gains `| route <Darts|->`, and phase can be `abandoned`. All existing expected texts get `| route -` or their route. That is a one-off mechanical edit, made together with the renderer change.

## Risks / Trade-offs

- **[The app draws the board differently from the table]** → Change (b) draws from `Board`'s data and nudges a rounded tap back into the tapped area (ADR-0005). A `PositionMismatch` in the app is a bug, and change (b) logs it.
- **[The PDC card's style suits strong players]** → The list is plain text. Paul can change any route, and the tests follow.
- **[Synthetic times in golden cases hide time bugs]** → Times do not affect state. A replay test checks that times survive replay unchanged.
- **[Breaking API change]** → No other code exists yet. Change (b) is the first user.

## Migration Plan

None: nothing is stored yet. After archive, the new specs `board-geometry` and `checkout-routes` join `openspec/specs/`, and the Checkout route and position decisions in [domain-decisions.md](../../../docs/domain-decisions.md) can shrink to a pointer.

## Open Questions

- **Straight In with Start score 101.** Under Straight In, a Side that has not scored yet is not "in", so it is shown no route on its first Visit at 101, although any scoring Dart would get it in. This follows Paul's rule literally. It affects only Start score 101, and changing it later touches only decision 6.
