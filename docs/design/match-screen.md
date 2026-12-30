# Match screen

## Setup

One page of chips, pre-filled from the last Match: Players, Start score, format, In and Out Rule, and draw or Bull-off. The very first Match uses fixed defaults: 501, First to 3 Legs, Straight In, Double Out, random draw.

- **Players:** each Side picks a Profile, types a new name (which creates a Profile), or adds a Guest. A Guest's optional name is saved with the Match but creates no Profile and is never suggested again; without a name a Guest is "Gast 1", "Gast 2".
- **Start score:** 301, 501 and 701 as chips; the others (101 to 1001) behind a "More" chip.
- **Format:** First to N Legs; Sets optional. "Best of" comes later.
- **In and Out Rule:** Straight, Double or Master each.
- **Starter:** Draw or Bull-off. With Draw, the app picks and shows the Starter. With Bull-off, the players throw at the real board and tap the winning Side: one tap.

In landscape the page is one centred column of at most 560 dp. In a window under 480 dp high, the sheet that picks a player does not open the keyboard by itself, and its field, list and guest button scroll together.

A **Rematch** skips the setup: same Sides and format, and the Side that did not start the previous Match's first Leg starts (with 3+ Sides, the first Side moves to the back). No draw and no Bull-off.

## Portrait

- Score area on top, input in the thumb zone below.
- Both Sides keep their place. The Side to throw grows and sits on `primary-container` with its remaining score in `score-xl`; the waiting Side shrinks to one row with `score-md`.
- Under the scores: three Dart slots of the current Visit (the last Visit's Darts, dimmed, until the next Dart), the Visit's total, and the round Undo button.
- The ⋯ menu holds the switch between Board and Keypad input, and Abandon Match. It sits at the top right of the input area: beside the board, or to the right of the rings on the Keypad.
- The score area has a fixed height, so the board keeps its size while one card grows and the other shrinks.
- No app bar, no logo, no "Next" button: a Visit ends by itself after the third Dart, a Bust or a Checkout.

## Landscape

- The board (or the Keypad) in the middle, the first Side's card on the left and the second's on the right. The Side to throw is highlighted by colour, not by size.
- Each card holds the Side's name and Legs, the remaining score in `score-xl`, the Checkout route under it, and three Dart slots: the current Visit for the Side to throw, the last Visit's Darts, dimmed, for the Side that threw it.
- The Visit's total stands at the top right of the card in `title`, as tall as the name, so nobody takes it for the remaining score. After a Bust it is 0 in `error`.
- Text that does not fit a narrow card gets smaller, never cut off or broken into two lines. Only a name of several words may take two, and it breaks between words, never inside one. A single word that is too long even at the smallest size ends in "…".
- The round Undo button sits at the bottom right of the input area, ⋯ at its top right. Neither covers a scoring area or a key, and neither moves when the input is switched.
- The status and navigation bars are hidden, so the board or the Keypad gets the full height. A swipe from the edge shows them briefly. While they are hidden, going back takes two swipes: Android uses the first one to show the bars.
- Nothing sits under the camera cutout, whichever side it is on.

## Small windows

On a small phone, in split screen or in a floating window, the screen takes the first of these that leaves room for the chosen input, a board of at least 240 dp or a Keypad with keys of 48 dp:

1. Landscape, if the window is wider than high.
2. Portrait, as above.
3. Portrait with one **compact row** for both Sides: both scores in `score-md`, and the Side to throw shown by colour only.

If none does, the compact row stays and a short notice replaces the input: a smaller board or smaller keys could not be hit reliably. The Keypad needs more room than the board, so its notice can appear where the board would still fit. The app never switches the input by itself. ⋯ and Undo stay, and the Match waits unchanged until the window is larger. Dialogs scroll when they do not fit.

## Board input

- Tap where the Dart landed. A tap beside the board, or on the number ring, is a Miss at that spot: there is no Miss button and no hint text.
- Only a tap enters a Dart. A finger that slides across the board, such as the swipe that shows the hidden bars, enters nothing, not even a Miss.
- The app converts the tap to a position on a real board and asks the core for its value ([ADR-0005](../adr/0005-dart-positions-on-a-real-board.md)).
- A light haptic tick confirms each Dart once it is saved, unless the Dart triggers a [Moment](moments.md) with a haptic of its own; its dot appears on the board.

## Keypad input

Same layout in portrait, at the bottom edge in thumb reach, and in the middle zone of landscape:

1. A connected button group Single / Double / Treble, with ⋯ to its right.
2. Numbers 1–20 in four rows of five.
3. A bottom row: 25, Bullseye, Miss, and in landscape the round Undo in the same corner as on the board.

- **Ring:** it falls back to Single after every Dart, so a Single is one tap and a Double or Treble two. Single is also chosen after Undo and whenever the Keypad appears after switching. Rotating keeps the chosen ring. 25, Bullseye and Miss ignore it.
- **Key sizes:** number keys are 64 dp high where there is room and shrink to 48 dp at the least, with 8 dp between them. All rows shrink together. In portrait the large score cards stay until the keys would fall below 48 dp; only then does the compact row take over.
- **Taps:** as on the board, only a tap enters a Dart, and each Dart gives the same light tick. Choosing a ring gives none, so a haptic always means that a Dart was entered.
- Keypad Darts have no position, so the board shows no dot for them.

## Switching the input

The ⋯ menu offers the input that is not shown: "Zum Zahlenfeld wechseln" or "Zur Dartscheibe wechseln". It switches at once, also in the middle of a Visit, and the Match does not change. The device remembers the choice for every Match, new or resumed, also when no Dart follows the switch. Before the first switch it is the board.

## Checkout route

When the Side to throw has met the In Rule and can finish with the Darts left in the Visit, its card shows one Checkout route as a pill under the score, such as "T20 T20 Bullseye". Otherwise nothing is shown. The routes come from the core's fixed list ([domain-decisions.md](../domain-decisions.md#checkout-routes)).

## The Match-winning Checkout

The Dart that would win the Match opens a small dialog over the input area: "<Side> wins the Match", with **Confirm** (filled) and **Undo** (text). Confirming plays the Match-won Moment and flows into the summary. Undo takes the Dart back, as everywhere else. While the dialog is open, the board and the Keypad take no taps, and the Keypad is dimmed.

## Summary

- The result (3 : 1) in a tertiary shape, the winner as headline, the format as a caption.
- A table with one column per Player and one row per figure of the Match, most important first: 3-Dart Average, Checkout rate, First 9 Average, Highest Checkout, Best Leg, then the counts 180, 140+, 100+ and Bed and Breakfast ("Idiot"). A count row is left out when it is 0 for every Player; a figure without a value shows "–".
- **Revanche** is the one filled button; under it the caption names who starts. **Fertig** (text) returns to the tab page the Match was opened from.
- In portrait the table scrolls with the page, while Revanche and Fertig stay fixed at the bottom.
- In landscape there are two columns: the result, the winner and the format on the left; on the right the table, which scrolls inside its own panel, and below it both buttons, fixed. Both buttons are visible without scrolling on a phone of 640 × 360 dp.

## Always

- The screen stays on during a Match.
- Rotating the phone switches between portrait and landscape at any time; nothing is lost, and an open menu or dialog stays open.
- The Match screen and the summary show no tabs.
- Back, "Fertig", abandoning and leaving a Rematch return to the tab page the Match was opened from: Play, or Stats.
