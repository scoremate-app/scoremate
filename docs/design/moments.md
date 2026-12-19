# Moments

Moments are how the app reacts when something happens. They speak through shape, colour, motion and haptics, never through extra text, and they never block input: the next Dart can always be entered at once. Sound comes with the Caller, not before.

| Event | Look | Haptic | Length |
|---|---|---|---|
| **Bust** | A pill "Bust" in `error-container` over the top of the input area, the board or the Keypad | `REJECT` | about 1 s |
| **180** | A scalloped Expressive shape in `tertiary-container` pops up over the middle of the input area with "180" | Three `LONG_PRESS`, 90 ms apart, then `CONFIRM` | about 1 s |
| **Leg won** (not the Match) | A pill "Checkout" in `tertiary` over the top of the input area | `CONFIRM` | about 1 s |
| **Match won** | After confirming: the winner's shape fills the screen, then shrinks into the result badge on the summary. A tap or the back gesture skips it. | `CONFIRM`, then two `LONG_PRESS`, 140 ms apart | at most 1.5 s |

## Rules

- **One at a time:** a Dart triggers at most one Moment, the first that applies of Bust, Leg won and 180. Checking out 180 shows only "Checkout".
- **Only fresh input:** opening, resuming or undoing plays nothing, and neither does turning the phone.
- **The next input ends it:** Bust, 180 and Leg won disappear early when the next Dart is entered, a Dart is undone, or a ring is chosen on the Keypad.
- **One haptic per Dart:** the Moment's haptic replaces the light tick that confirms an ordinary Dart.
- **Only ready-made effects:** 180 and Match won are sequences of Android's own haptic effects. Composed patterns would need the vibration permission, and ScoreMate asks for none. The effects also follow the phone's touch feedback setting by themselves.
- Pills and shapes sit over the board or the Keypad but let taps through, so they never swallow a Dart or the choice of a ring.
- Motion uses springs from the Material 3 Expressive motion scheme, not easing curves.
- **Remove animations:** when Android's "Remove animations" setting is on, Moments appear and disappear without motion, and Match won goes straight to the summary. Haptics stay.
- `tertiary` appears only in Moments and in the result badge that Match won turns into, so seeing it always means something happened.
