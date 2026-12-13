# Tasks

## 1. Review gate

- [x] 1.1 Paul reviews [docs/checkout-routes.md](../../../docs/checkout-routes.md) and either confirms it or edits routes in it. Verified when Paul says the list is final. Group 5 does not start before this.

## 2. Intent shapes and entry data

- [x] 2.1 Add `BoardPosition` and `InputMethod`. Turn `Undo` and `ConfirmCheckout` into data classes with `at: Long`, and give `ThrowDart` `input`, `position` and `at` (design 1). Update `Match`'s fold, `effectiveThrows` and every existing test. Verify `./gradlew jvmTest` passes with the existing golden cases unchanged in meaning.
- [x] 2.2 Add a replay test showing that input method, position and time of every intent survive replay unchanged. Verify it passes on JVM.

## 3. Board geometry

- [x] 3.1 Add `object Board` with `RING_DIAMETERS`, `SEGMENT_ORDER` and the 20 `BOUNDARIES` literals from design 4. Verify `scripts/check-no-float.sh` passes.
- [x] 3.2 Implement `Board.dartAt(position)` in `Long` arithmetic (design 4). Add common tests for every board-geometry scenario: centre, (0, 63), (0, 64), (0, 1070), (0, 1071), (0, 1701), the four directions, and either side of the 20/1 wire. Verify the tests pass on JVM, JS and Wasm.
- [x] 3.3 Add a common test that walks a grid over ±1800 in steps of 7 and checks that every point except the origin matches exactly one segment, and that the Miss and Bull rings come out by distance. Verify it passes on JVM, JS and Wasm.

## 4. Positions on Dart intents

- [x] 4.1 Add `InvalidPosition` and `PositionMismatch`, and the checks in the order of design 2. Add common tests for every scenario of "A Dart records how it was entered" and "A position must give its Dart". Verify they pass.

## 5. Abandon

- [x] 5.1 Add `Intent.Abandon`, `Phase.Abandoned` and `MatchAbandoned`, with abandon derived from the last intent (design 3). Add common tests for every scenario of "Abandoning a Match" and "An abandoned Match is final", plus the replay of an abandoned Match. Verify they pass.

## 6. Checkout routes

- [x] 6.1 Add `CheckoutRoutes` with the three tables of `docs/checkout-routes.md` as raw strings and a strict parser for its notation (design 5). Verify a common test that parses all three tables without error.
- [x] 6.2 Add a jvmTest that reads `../docs/checkout-routes.md` and checks that its table rows equal the core's strings exactly. Verify it passes, and fails when one route in either place is changed.
- [x] 6.3 Add common tests that check every route against the rules (sum, finishing Dart, length, no Miss) and that every score without a route really cannot be finished within the Darts left. Check the no-jumps rule: for every route of more than one Dart, the route for the score left after its first Dart, with one Dart fewer, is the rest of it. Also cover the scenarios of "One fixed list of routes", "No jumps within a Visit" and "No route when the score cannot be finished". Verify they pass.
- [x] 6.4 Add `MatchState.checkoutRoute` (design 6), with common tests for "The Side to throw sees its route": the route after Treble 20 on 170, not in yet at 101, 501, awaiting confirmation, abandoned. Verify they pass.

## 7. Golden cases

- [x] 7.1 Extend the golden format: `@x,y` positions, `abandon`, synthetic times, `| route …` and phase `abandoned` (design 7). Update every existing expected text in one go and document the syntax in `Golden.kt`'s header. Verify all existing cases pass with the new renderer.
- [x] 7.2 Add golden cases for each new item of the rules-parity coverage list:
  - an abandoned Match
  - Darts with positions next to a ring wire and a segment wire
  - a `PositionMismatch`
  - a route changing within a Visit
  - no route before getting in

  Verify they pass on JVM, JS and Wasm.

## 8. Integration

- [x] 8.1 Run `./gradlew check`, `scripts/check-no-float.sh` and `scripts/check-no-float-test.sh` locally. Verify all three pass, and that the CI workflow, including the iOS run, is green after Paul pushes.

## Workflow follow-up

- After archive, shorten the Checkout route and position entries in `docs/domain-decisions.md` to pointers to the new specs.
