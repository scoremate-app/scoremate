# Design

## Context

- **The Match screen today** (`app/.../match/MatchScreen.kt`) is one fixed portrait column: cards of 188 and 76 dp, a 56 dp Visit row, and the board in the rest. `MatchViewModel` publishes one `MatchUiState` after every saved intent. `DartBoard` measures its zone and builds a `BoardLayout` from it.
- **The crash:** `BoardLayout` requires `radius > 0` and room for two 27 dp rings, so it throws below a radius of about 79 dp. The portrait layout needs about 356 dp above the board. Half of a 411 × 914 dp phone in split screen leaves the board 47 dp, a radius of 12 dp. Reproduced on the emulator in task 2.1, as soon as split screen opens.
- **Haptics:** `DartBoard` gives its tick on every tap, before the core has accepted the Dart. Compose's haptics go through `ViewCompat.performHapticFeedback`, which needs no permission. Every `Vibrator.vibrate` call needs `VIBRATE`, which `checkReleasePermissions` rejects.
- **Taps:** `DartBoard` uses `detectTapGestures`, which has no limit on movement: a swipe that starts and ends over the board counts as a tap where it ends. In landscape the board zone reaches the screen edges, so swiping in the system bars would enter a Dart or a Miss.
- **Motion:** `ScoreMateTheme` uses `MaterialTheme` without a motion scheme, so it has the standard one. `MotionScheme.expressive()` and `MaterialTheme(motionScheme = …)` exist in the Material 3 version in use.
- **Versions:** nothing changes in `core`, `store` or the schema. Version 0.1.0 is released from `main`, which does not contain this change.

## Goals / Non-Goals

**Goals:**

- Every layout decision that depends on size is a pure function, tested on the JVM for all window sizes. The app has no emulator tests.
- One state for both orientations: rotating only picks another layout for the same `MatchUiState`.
- Moments are decided in the view model, where they can be tested. The UI only plays them.

**Non-Goals:**

- A general system for window size classes. Only the Match screen and the summary choose between layouts.
- An animation between portrait and landscape.

## Decisions

### 1. The Activity handles size changes itself

`MainActivity` loses `screenOrientation` and gets `configChanges="orientation|screenSize|smallestScreenSize|screenLayout"`. Compose then lays out again in place. Open menus, dialogs, a running Moment and the keyboard survive, without a blank frame.

Language, font size and dark mode changes still recreate the Activity, and Android can still end it. The view models and the saved back stack cover both, as today. Open dialogs may close then, which the spec does not forbid.

*Alternative:* let Android recreate the Activity and save each small piece of state. Rejected: a Moment would be cut off, and every later dialog would need the same care.

### 2. One function picks the Match layout

`matchLayoutFor(landscape, portrait)` takes the usable size in dp for both orientations and returns the first layout that leaves a board of at least 240 dp (radius 120 plus the 11 dp margin, so a zone of 262 × 262 dp):

| Order | Layout | Condition (usable size) |
|---|---|---|
| 1 | Landscape | wider than high, width ≥ 606, height ≥ 262 |
| 2 | Portrait | width ≥ 262, height ≥ 618 |
| 3 | Compact portrait | width ≥ 262, height ≥ 422 |
| 4 | Compact portrait with the notice | anything else |

- **Usable size:** for landscape, the window without camera cutouts, because the system bars are hidden there. For portrait, the window without system bars and cutouts. The choice never depends on whether the bars are visible right now, so hiding them cannot flip it back.
- **Landscape measures,** from the artboard: 16 dp at the sides, 8 dp gaps, cards 212 dp wide. On narrow phones the cards shrink to no less than 148 dp, with 12 instead of 16 dp padding, so the board zone can be as wide as it is high, plus 16 dp for the corner buttons. Space that is left over goes to the board zone.
- **Compact row:** both cards side by side, 76 dp high, scores in `score-md`. This is the one exception to "`score-xl` never below 72 px on a phone" in the design README. It also helps a 360 × 640 dp phone, whose board has a radius of only about 107 dp today.
- **Fixed score area:** in portrait, the two cards sit in an area of constant height, so the springing cards no longer resize the board while the turn passes.
- **Fitting text:** scores, route pill and slots shrink to fit one line (`TextAutoSize`). "1001" and "Bullseye" do not fit the narrow cards otherwise.

*Alternative:* Material's window size classes. Rejected: their limits know nothing about the board, and the question here is only whether the board fits.

### 3. The board decides for itself whether it fits

`DartBoard` uses its real measured size, not the estimate of decision 2. A pure function `boardRadius(width, height, density): Double?` returns `null` below a radius of 120 dp, and `DartBoard` then shows the notice instead of creating a `BoardLayout`. So no caller can crash it, whatever layout is picked. `BoardLayout` keeps its checks, because a violation there is a bug.

A JVM test walks every zone size from 0 to 1400 dp at densities 1, 2.625 and 3.5 and creates the board or expects the notice. The exhaustive pixel test of board-input gains the radius 120.

*Alternative:* `resizeableActivity="false"`. Rejected: Android 16 ignores it on large screens, and split screen is useful next to a video or a chat.

### 4. Landscape cards get their own Visit

`SideCard` gains `visit: VisitRow`, filled from `currentVisit` for the Side to throw and from `lastVisit` for the Side it belongs to, as the spec's list says. Portrait keeps using the single `VisitRow`. The core already provides both, so no rule moves into the app.

The total uses the `title` style (20/28, weight 600, tabular figures), the same as in the portrait Visit row and as the name on its left. The remaining score is at least 72 px, so the two cannot be mixed up. On the card it takes the card's text colour, or `error` after a Bust.

### 5. Hiding the system bars

A small `expect`/`actual` composable `HideSystemBars()` lives in `app/androidMain` next to the logger. It uses `WindowInsetsControllerCompat` with `BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE`, and shows the bars again when it leaves the composition. Only the landscape layout of the Match screen calls it. `androidx.core` is already in the app through Compose and is declared explicitly if the compiler needs it.

**Swipes enter nothing.** `DartBoard` replaces `detectTapGestures` with a small gesture of its own. It drops the touch when the finger moves further than `viewConfiguration.touchSlop` from where it went down, when the system cancels the touch, or when it leaves the zone. The limit applies to the whole zone, not only to a strip along the edge, because the swipe that sends the bars away starts inside. Whether a touch still counts is a pure function of its distance and the limit, tested on the JVM. The swipe itself is checked on the emulator.

*Alternative:* ignoring touches that begin in the system's edge area. Rejected: it would swallow real taps beside the board, which count as a Miss.

### 6. Moments come from the view model

- **Deciding:** a pure function `momentOf(before: MatchState, after: MatchState): Moment?` runs for accepted Darts only:
  1. Phase is `AwaitingConfirmation` or the Visit is still open: none.
  2. `lastVisit.busted`: Bust.
  3. Leg or Set number changed: Leg won.
  4. `lastVisit.points == 180`: 180.
  
  An accepted `ConfirmCheckout` gives Match won.
- **Publishing:** `MatchUiState` gains `feedback: Feedback?` with a running number and an optional Moment. Every accepted Dart sets a new one, Undo sets it to `null`, and loading a Match leaves it `null`, so resuming plays nothing. The UI reports it as played, which marks it instead of removing it: a recreated Activity does not repeat it, and the running Moment is not cut off.
- **Playing:** one `LaunchedEffect` keyed by the number, above the choice of layout, gives the haptic and shows the Moment for 1 second. The next Dart or Undo changes the key and ends both. The haptic of Match won runs beside the overlay of decision 8.
- **Haptic after saving:** the tick moves from `DartBoard` to this effect. Saving takes about 1 ms, so the delay cannot be felt.

*Alternative:* a separate event stream beside the state. Rejected: the state already carries one-time messages, and a second mechanism would need its own rules for rotation.

### 7. Drawing Moments

- **Pass-through:** a Moment is a plain `Box` with a background. Material's `Surface` swallows touches even when it is not clickable, so it must not be used here.
- **Shapes:** the pills sit 16 dp below the top of the board zone, as on the artboards. 180 uses `MaterialShapes.Cookie12Sided` at about 60 % of the board's diameter, with "180" in `score-xl`. The artboard still shows a pill for 180; moments.md wins.
- **Motion:** springs from `MaterialTheme.motionScheme`. The theme sets `MotionScheme.expressive()`, and the score cards switch from their hand-written spring to it.
- **Remove animations:** Android sets the animator scale to 0, which Compose exposes as `MotionDurationScale`. Springs then jump to their end by themselves. The 1 second on screen is a `delay`, which is not scaled. Match won checks for scale 0 and goes straight to the summary.

### 8. Match won runs above the navigation

The shape has to cover the Match screen, stay while the route changes, and land on the summary. So `App` draws it above `NavDisplay`:

1. `Match` is finished and saved. The overlay grows a `Cookie9Sided` shape, the same as the badge, from the centre until it covers the window.
2. Fully covered, `Match` is replaced by `Summary` without a transition.
3. The summary reports the bounds of its badge. The overlay shrinks to them, the result fades in, and the overlay is removed.

- **The shape carries no name or text** while it grows. moments.md rules out extra text, and "the winner's shape" is read as the result badge's shape, since Players have no shapes of their own.
- **Limit:** the whole sequence runs under a 1.5 second timeout, after which the overlay is removed.
- **Skipping:** the overlay takes all taps and the back gesture, and jumps to the end. A tap therefore never reaches "Revanche" underneath.
- **After a restart:** a finished Match without a fresh `feedback` goes straight to the summary, as today.

*Alternative:* a shared element transition between the two routes. Rejected: it animates the badge between two places, but has no step that fills the screen, and skipping it is harder.

### 9. Haptic patterns

| Moment | Effects | 
|---|---|
| Bust | `Reject` |
| Leg won | `Confirm` |
| 180 | three `LongPress`, 90 ms apart, then `Confirm` |
| Match won | `Confirm`, then two `LongPress`, 140 ms apart |

`ViewCompat` replaces effects that older Android versions lack, so this works from API 26. The sequences are a starting point. Paul tunes them on the phone, which changes only these numbers.

### 10. The other screens

- **Play and Setup:** the column gets a maximum width of 560 dp and is centred.
- **Player sheet:** in windows under 480 dp high, the field does not take the focus on opening, and the field, list and guest button share one scrolling list. In portrait nothing changes.
- **Summary:** after the artboard "Nach dem Match · Querformat" ([canvas](https://claude.ai/artifact/8C6vLFEGRV7pPunFS4Wks6#artboard-SummaryLandscape)), which Paul approved on 2026-12-15. Two columns when the window is wider than high and at least 600 dp wide, otherwise the column of today, which now scrolls.

### 11. Release 0.2.0

`versionCode` is the next number Play has not seen. That is 11 only if 0.1.0 goes through with 10 at the first attempt; a failed upload may have used up more. The highest used number is read in the Play Console just before the release. The release uses the workflow from `release-signing` unchanged.

## Risks / Trade-offs

- **[The crash cannot be reproduced]** → Then the calculation in Context is wrong somewhere. Task 2.1 finds out why before anything is fixed. The notice and its test are built either way.
- **[With the bars hidden, the first back swipe may only show the bars]** → That is how Android treats hidden navigation bars. Leaving the Match in landscape may take two swipes. Paul judges it on the phone (task 8.2). If it annoys, hiding only the status bar is a small change to decision 5 and to the spec.
- **[A hasty tap that slides further than the limit is lost]** → It enters nothing, gives no haptic, and is tapped again. A wrong Dart would be worse. Paul judges it on the phone (task 8.2).
- **[Dialogs and menus can bring the bars back for a moment]** → Accepted. The layout does not depend on their visibility.
- **[Android's ready-made effects feel weaker than custom patterns]** → Accepted for an app without permissions.
- **[The 180 shape hides the board for a second]** → Taps go through and end it at once.
- **[The expressive motion scheme also changes menus, sheets and buttons]** → Intended by the design README. The phone test covers it.
- **[Work on this change could slip into 0.1.x]** → All of it stays on the branch `landscape-and-moments` (task 1.1). `main` is not touched until 0.1.0, or its last fix, is tagged there and confirmed, so a possible 0.1.1 is still built without this change. The release tasks from 8.3 on start only after the merge.
- **[The branch and `main` drift apart while 0.1.0 is being released]** → Fixes for 0.1.x are few and land on `main`; the branch takes them in before 8.3, and 8.1 is run again after the merge.

## Migration Plan

No stored data changes, so updating from 0.1.0 keeps every Match; the phone test proves it with a Match begun in 0.1.0. Play does not allow going back to a lower versionCode, so a broken 0.2.0 is fixed by a new release with a higher one.
