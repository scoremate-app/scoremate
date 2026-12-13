# Match screen

## Setup

One page of chips, pre-filled from the last Match: Players, Start score, format, In and Out Rule, and draw or Bull-off. The very first Match uses fixed defaults: 501, First to 3 Legs, Straight In, Double Out, random draw.

- **Players:** each Side picks a Profile, types a new name (which creates a Profile), or adds a Guest. A Guest's optional name is saved with the Match but creates no Profile and is never suggested again; without a name a Guest is "Gast 1", "Gast 2".
- **Start score:** 301, 501 and 701 as chips; the others (101 to 1001) behind a "More" chip.
- **Format:** First to N Legs; Sets optional. "Best of" comes later.
- **In and Out Rule:** Straight, Double or Master each.
- **Starter:** Draw or Bull-off. With Draw, the app picks and shows the Starter. With Bull-off, the players throw at the real board and tap the winning Side: one tap.

A **Rematch** skips the setup: same Sides and format, and the Side that did not start the previous Match's first Leg starts (with 3+ Sides, the first Side moves to the back). No draw and no Bull-off.

## Portrait

- Score area on top, input in the thumb zone below.
- Both Sides keep their place. The Side to throw grows and sits on `primary-container` with its remaining score in `score-xl`; the waiting Side shrinks to one row with `score-md`.
- Under the scores: three Dart slots of the current Visit (the last Visit's Darts, dimmed, until the next Dart), the Visit's total, and the round Undo button.
- The ⋯ menu holds Abandon Match and, from step 3, the switch between Board and Keypad input.
- No app bar, no logo, no "Next" button: a Visit ends by itself after the third Dart, a Bust or a Checkout.

## Landscape

- The board (or keypad) in the middle, one Side's card on the left and one on the right. The Side to throw is highlighted by colour, not by size.
- The round Undo button sits at the bottom right of the board zone, ⋯ at its top right.

## Board input

- Tap where the Dart landed. A tap beside the board, or on the number ring, is a Miss at that spot: there is no Miss button and no hint text.
- The app converts the tap to a position on a real board and asks the core for its value ([ADR-0005](../adr/0005-dart-positions-on-a-real-board.md)).
- A light haptic tick confirms each Dart; its dot appears on the board.

## Keypad input (step 3)

Same layout in portrait and in the middle zone of landscape:

1. A connected button group Single / Double / Treble, plus ⋯ (landscape).
2. Numbers 1–20 in four rows of five.
3. A bottom row: 25, Bullseye, Miss, and in landscape the round Undo in the same corner as on the board.

The ring falls back to Single after every Dart, so a Single is one tap and a Double or Treble two. 25 and Bullseye ignore the ring. Keypad Darts have no position.

## Checkout route

When the Side to throw has met the In Rule and can finish with the Darts left in the Visit, its card shows one Checkout route as a pill under the score, such as "T20 T20 Bullseye". Otherwise nothing is shown. The routes come from the core's fixed list ([domain-decisions.md](../domain-decisions.md#checkout-routes)).

## The Match-winning Checkout

The Dart that would win the Match opens a small dialog over the input area: "<Side> wins the Match", with **Confirm** (filled) and **Undo** (text). Confirming plays the Match-won Moment and flows into the summary. Undo takes the Dart back, as everywhere else.

## Summary

- The result (3 : 1) in a tertiary shape, the winner as headline, the format as a caption.
- Step 2 shows the 3-Dart Average per Player, with two decimals. More figures (Checkout rate, 180s, highest Visit) arrive with their statistics.
- **Revanche** is the one filled button; under it the caption names who starts. **Fertig** (text) returns to Play.

## Always

- The screen stays on during a Match.
- Rotating the phone switches between portrait and landscape at any time; nothing is lost. Until landscape arrives in step 2 (c), the app stays in portrait.
