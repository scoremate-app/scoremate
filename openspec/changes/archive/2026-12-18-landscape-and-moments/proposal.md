# Proposal

## Why

The app works only in portrait, and nothing on the screen reacts when a Bust, a 180 or a won Leg happens. Change (c) completes step 2: it adds landscape, which suits a phone on a stand next to the board, and the four Moments. The design is settled in [match-screen.md](../../../docs/design/match-screen.md#landscape) and [moments.md](../../../docs/design/moments.md).

While planning, a likely crash turned up: in a split-screen window, the portrait layout leaves the board so little room that its layout code throws an exception. This is calculated from the code and not yet seen on a device. Version 0.1.0 has it too. This change reproduces it, then fixes it.

**Order:** implementation does not wait for version 0.1.0. It happens on the branch `landscape-and-moments`, and `main` stays without it until 0.1.0 is tagged there and confirmed on Paul's phone. Only then is the branch merged, and the release 0.2.0 follows. Version 0.1.0 ships without this change.

## What Changes

- **Every screen rotates,** in both directions and at any time, and nothing is lost:
  - **Match screen:** the board in the middle, one card per Side on the left and right, as on the artboard "Match · Board input · Querformat". Each card holds its Side's Dart slots, with the Visit's total small at its top right. Undo sits at the bottom right of the board zone, ⋯ at its top right.
  - **Play and Setup:** stay one scrolling column, centred and limited in width.
  - **Summary:** two columns in landscape, with the result, winner and format on the left and the averages and buttons on the right, as on the new artboard "Nach dem Match · Querformat".
- **System bars:** the Match screen hides the status and navigation bars in landscape, so the board gets the full height. A swipe from the edge shows them briefly. Every other screen, and portrait, keeps them.
- **Swipes are not taps:** a swipe across the board, such as the one that shows or hides the system bars, enters no Dart and no Miss. Today every touch that is lifted over the board counts, however far it moved.
- **Small windows** (split screen, very small phones):
  - No window size may crash the app.
  - The Match screen falls back to a compact score row when that leaves room for a board that can be tapped safely.
  - If there is still too little room, a short notice replaces the board. The Match stays as it is and continues once the window is larger.
- **The four Moments** of moments.md: Bust, 180, Leg won and Match won. They never take a tap, they end at the next Dart or Undo, and they follow Android's "Remove animations" setting.
- **Haptics without a permission:** Moments use Android's ready-made haptic effects, the strong ones as a short sequence. Custom vibration patterns would need the `VIBRATE` permission, and the app keeps requesting none. Each accepted Dart gives exactly one haptic: the light tick, or its Moment's.
- **Motion:** the theme switches to Material 3's expressive motion scheme, as moments.md requires. It uses the standard one today.
- **Release 0.2.0** on the internal test track, with the next free versionCode, a German release note, and a phone test that includes updating from 0.1.0 with an open Match. Paul sets the tag.
- **Docs:** match-screen.md, moments.md, navigation.md and the design README are updated with the decisions above.

**Out of scope:**

- Keypad input, in portrait and landscape, and Settings (step 3)
- the averages shown on the artboards' Side cards: neither match-screen.md nor the portrait app has them
- sound and the Caller
- layouts made for tablets and foldables; they get the phone layout that fits their window
- changes to `core` or to the database schema
- any change to version 0.1.0

## Capabilities

### New Capabilities

- `moments`: how the app reacts to a Bust, a 180, a won Leg and a won Match: what triggers each Moment, how it looks and feels, how long it lasts, and that it never blocks input.

### Modified Capabilities

- `android-app`: the portrait lock is removed; every screen works in portrait and landscape.
- `match-screen`: the landscape layout, where the Visit's Darts and total are shown in it, hidden system bars, small windows, and the summary in landscape.
- `board-input`: a swipe enters no Dart, exactly one haptic per accepted Dart, and no board where it cannot be tapped safely.
- `match-setup`: the player sheet stays usable in landscape with the keyboard open.

## Impact

- **Code:**
  - `app`: `match/` (layouts, summary, Moments), `board/` (room check, taps told from swipes, haptic moved out of the board), `theme/` (motion scheme), `App.kt` (the Match-won Moment above the navigation), `play/` and `setup/` (column width, player sheet), and a small Android-only piece that hides the system bars.
  - `androidApp`: the portrait lock leaves the manifest, and the Activity handles size changes itself.
  - `core` and `store`: unchanged.
- **Strings:** "Bust", "Checkout", "180" and the notice for small windows, in three languages. Paul reviews the Spanish.
- **Dependencies:** no new library. `androidx.core`, already in the app through Compose, may be declared explicitly.
- **Permissions:** none added, so `checkReleasePermissions` stays as it is.
- **Release:** `versionCode`, `versionName` and the German release note in `androidApp`.
