# Moments

Moments are how the app reacts when something happens. They speak through shape, colour, motion and haptics, never through extra text, and they never block input: the next Dart can always be entered at once. Sound comes with the Caller, not before.

| Event | Look | Haptic | Length |
|---|---|---|---|
| **Bust** | A pill "Bust" in `error-container` over the top of the board | `REJECT` | about 1 s |
| **180** | A scalloped Expressive shape in `tertiary-container` pops up over the board with "180" | A strong composed pattern | about 1 s |
| **Leg won** (not the Match) | A pill "Checkout" in `tertiary` | `CONFIRM` | about 1 s |
| **Match won** | After confirming: the winner's shape fills the screen, then shrinks into the result badge on the summary. A tap skips it. | A strong composed pattern | at most 1.5 s |

## Rules

- Pills and shapes sit over the board but let taps through, so they never swallow a Dart.
- Motion uses springs from the Material 3 Expressive motion scheme, not easing curves.
- **Remove animations:** when Android's "Remove animations" setting is on, Moments appear and disappear without motion, and Match won goes straight to the summary. Haptics stay.
- `tertiary` appears only in Moments, so seeing it always means something happened.

## When

- Step 2 (b): the Match-winning Checkout dialog, which is a rule, not a Moment.
- Step 2 (c): all four Moments, together with landscape.
