# Tasks

## 1. Start conditions

Nothing from section 2 on starts before both are done.

- [x] 1.1 Work on the branch `landscape-and-moments` and do not switch it. `main` stays untouched by this change until 0.1.0 (or its last fix) is tagged there and confirmed on Paul's phone; waiting for that is not needed before section 2, only before 8.3. Changed by Paul on 2026-12-15; before, the start waited for `release-signing` to be archived. Verify:
  - `git branch --show-current` prints `landscape-and-moments`
  - `git log main..landscape-and-moments` holds only commits of this change, and `main` is an ancestor of the branch
- [x] 1.2 Paul approves the artboard ["Nach dem Match · Querformat"](https://claude.ai/artifact/8C6vLFEGRV7pPunFS4Wks6#artboard-SummaryLandscape) on the canvas. Verified when Paul says it is approved, or after his changes to it are read from the canvas and folded into "The summary in landscape" (`match-screen` delta) and design 10. Approved on 2026-12-15 as drawn, with "Revanche" and "Fertig" one below the other.

## 2. Small windows

- [x] 2.1 Reproduce the crash before fixing it. On the emulator `Pixel_6_API_36.0` with the debug build: open a Match, put the app into split screen through Recents, and drag the divider to make it smaller. Record the device size, window size and stack trace from `adb logcat` in this task. If it does not crash, find out why and correct design "Context" before 2.2.
  - Reproduced on 2026-12-15, as soon as the second app was chosen, without moving the divider. Device 1080 × 2400 px at 420 dpi, window 1080 × 1187 px (411 × 452 dp), board zone 1080 × 123 px:
    ```
    java.lang.IllegalArgumentException: a board of radius 32.625 cannot hold rings 70.875 wide
        at scoremate.app.board.BoardLayout.<init>(BoardLayout.kt:37)
        at scoremate.app.board.DartBoardKt.DartBoard$lambda$2(DartBoard.kt:81)
        at androidx.compose.foundation.layout.BoxWithConstraintsKt.BoxWithConstraints$lambda$0$0$0(BoxWithConstraints.kt:67)
    ```
- [x] 2.2 Secure the crash with tests that fail first (design 3): a JVM test that goes through every board zone from 0 to 1400 dp at densities 1, 2.625 and 3.5, and one with the exact zone size from 2.1. Verify both fail with the exception from 2.1.
- [x] 2.3 Add `boardRadius` and show the notice in `DartBoard` when it returns `null`. Add the notice text in German, English and Spanish. Add radius 120 to the exhaustive pixel test. Verify:
  - the tests from 2.2 and every scenario of "No board without room to aim" pass
  - the steps of 2.1 no longer crash on the emulator
- [x] 2.4 Add `matchLayoutFor` (design 2) with JVM tests: every size from 1 × 1 to 1400 × 1400 dp gets a layout, the first three always leave a board of 240 dp, and 360 × 640, 411 × 914, 640 × 360 and 914 × 412 dp get the expected one. Verify they pass.
- [x] 2.5 Build the compact row, the fixed score area in portrait, and the Match-winning dialog that scrolls in small windows. Update `docs/design/match-screen.md` (small windows) and the `score-xl` exception in `docs/design/README.md`. Verify the scenarios of "Small windows" and "Dialog in a small window" on the emulator in split screen, including a Match with two Darts in the current Visit that is unchanged afterwards.

## 3. Rotation

- [x] 3.1 Remove the portrait lock and its lint exceptions, and add `configChanges` (design 1). Verify on the emulator: rotating with the abandon question open, with the ⋯ menu open, and during a Setup with 701 chosen keeps each of them.
- [x] 3.2 Centre Play and Setup at no more than 560 dp, and adapt the player sheet for low windows (design 10). Verify the scenarios of "Portrait and landscape" and "The player sheet in low windows" on the emulator, with the keyboard open and closed.
- [x] 3.3 Give the summary its two columns after the artboard approved in 1.2, and let it scroll in small windows. Verify on the emulator that it matches the artboard at 914 × 412 dp, that "Revanche" and "Fertig" are visible without scrolling at 640 × 360 dp (`adb shell wm size` and `wm density`), and that everything can be reached in split screen.
- [x] 3.4 Update `docs/design/navigation.md` and `docs/design/match-screen.md`: the portrait-only notes go, and the landscape rules for Play, Setup and the summary come in. Verify both read consistently with the `android-app` and `match-screen` deltas.

## 4. Match screen in landscape

- [x] 4.1 Add `SideCard.visit` (design 4) with view-model tests for every scenario of "Each landscape card shows its Side's Visit". Verify they pass.
- [x] 4.2 Build the landscape layout after the artboard "Match · Board input · Querformat": cards, board zone, ⋯, Undo, dialog, and text that shrinks to fit. Verify:
  - the scenarios of "Landscape layout" and "Scores in landscape" on the emulator at 914 × 412 and 640 × 360 dp
  - the Visit's total in the `title` style, clearly smaller than the remaining score
  - "1001", "Bullseye" in a slot and the pill "T20 T20 Bullseye" in full on one line at 640 × 360 dp
  - ⋯ and Undo cover no scoring area
- [x] 4.3 Add `HideSystemBars`, make the board tell taps from swipes (design 5), and keep content out of the camera cutout. Add a JVM test for the limit: just below it the touch counts, just above it does not. Verify on the emulator in landscape:
  - the scenarios of "Full height in landscape", with a simulated cutout on either side
  - the scenarios of "A swipe enters no Dart": with a Match open, swipe the bars in from the top and the bottom edge over the board (`adb shell input swipe`), swipe them away again, and do a back gesture. Afterwards the Darts, the dots and the Side to throw are unchanged, and no new row is in the `intent` table
  - an ordinary tap on the number ring still gives a Miss
- [x] 4.4 Add the Visit's total at the top right of the card in the `title` style, the hidden system bars, the rule that a swipe enters no Dart, and the cutout rule to `docs/design/match-screen.md`. Verify it matches the `match-screen` delta.

## 5. Moments on the Match screen

- [x] 5.1 Add `momentOf` and `feedback` to the view model (design 6). Add JVM tests for every scenario of "What triggers a Moment" and "Opening a Match plays nothing", for a Set won, and for a Dart that could not be saved. Verify they pass.
- [x] 5.2 Set the expressive motion scheme in the theme and use it for the score cards (design 7). Verify the cards still spring on the emulator, and the board keeps its size while the turn passes.
- [x] 5.3 Move the haptic out of `DartBoard` into the feedback effect, with the patterns of design 9. Verify on Paul's phone: one light tick per ordinary Dart, only the Bust's haptic on a Bust, and nothing with touch feedback off.
  - Confirmed by Paul on 2026-12-18 with the debug build.
- [x] 5.4 Draw Bust, 180 and Leg won (design 7) with their strings in three languages. Verify on the emulator in both orientations:
  - the scenarios of "Look of Bust, 180 and Leg won" and "Moments never block input", including a tap through the 180 shape
  - "Bust without animations", with "Remove animations" switched on
- [x] 5.5 Update `docs/design/moments.md`: which Moment wins when two apply, the end at the next Dart or Undo, one haptic per Dart, and sequences of ready-made effects instead of composed patterns, with the reason. Verify it matches the `moments` spec.

## 6. Match won

- [x] 6.1 Build the overlay above the navigation (design 8): grow, change the route while covered, shrink into the badge, skip by tap or back gesture, and the 1.5 second limit. Verify on the emulator in both orientations:
  - every scenario of "Match won leads into the summary"; for "App ended during the Moment", stretch it with the animator scale 10× and use `adb shell am kill` in the background
  - "Match won without animations"
  - rotating while it runs ends on the summary with the badge in the right place
- [x] 6.2 Add a view-model test: a Match that is already finished when it is opened has no `feedback`, so it goes to the summary without the Moment. Verify it passes.

## 7. Texts

- [x] 7.1 List the new Spanish texts (notice, "Bust", "Checkout") for Paul. Verified when Paul has reviewed them and his corrections are in `values-es/strings.xml`.
  - Reviewed by Paul on 2026-12-18: accepted as they are, with "Bust" and "Checkout" kept as darts terms. No corrections.

## 8. Integration and release 0.2.0

- [x] 8.1 Verify `./gradlew check :androidApp:assembleDebug` passes from a clean build, `checkReleasePermissions` still allows only the app's own permission, and `git diff` shows no change in `core` or `store`.
- [x] 8.2 Paul plays a full Match with the debug build on his phone, turning it several times. Verified when Paul confirms:
  - landscape in both directions, the size of the board, and leaving the Match with the back gesture while the bars are hidden
  - no Dart appears through swiping, and no quick tap is lost
  - all four Moments, their haptics and lengths; adjust the numbers of design 9 if needed
  - split screen with a Match open

  Confirmed by Paul on 2026-12-18; the numbers of design 9 stay as they are.
- [x] 8.3 Only after `release-signing` is archived, the `v0.1.*` tag exists on `main` and the branch is merged (1.1). Prepare the release: read the highest used versionCode in the Play Console and set the next free one (11 only if 0.1.0 went through with 10), set `versionName` to `0.2.0`, and write the German release note (landscape and Moments, at most 500 characters). Verify `./gradlew -q :androidApp:printVersionName` prints `0.2.0` and `:androidApp:bundleRelease` passes.
  - Done 2026-12-18 after the merge (4128d5c): 0.1.0 went through with versionCode 10 and nothing else was uploaded, so `versionCode = 11`, `versionName = "0.2.0"`. The release note (420 characters) covers landscape and Moments. `printVersionName` prints `0.2.0`; `bundleRelease` passes, signed with the upload key `6D:4A:…`.
- [ ] 8.4 Before updating, Paul begins a Match in the Play build 0.1.0 on his phone (or its last fix), leaves it open in the middle of a Visit, and notes the score.
  - **Not checked.** Paul uninstalled the app before updating on 2026-12-18, so the data of 0.1.0 was gone.
- [x] 8.5 Paul starts the release with the tag `v0.2.0`, following [docs/release.md](../../../docs/release.md). Verify that the workflow is green and the Play Console shows 0.2.0 with the expected versionCode in the internal track.
  - Done 2026-12-18: tag `v0.2.0` on `main` (da2fd60), run 50304814984 green. The Play Console shows 0.2.0 with versionCode 11 available to internal testers, and only the known de-DE store listing change is waiting in Publishing overview.
- [ ] 8.6 Paul updates from Play, without uninstalling. Verified when Paul confirms on the release build:
  - the Match from 8.4 is still there with the same score and Darts, and can be continued and finished
  - Profiles and the remembered setup are still there
  - rotation, the four Moments with haptics, and split screen work (R8 may remove something the debug build has)

  Result on 2026-12-18 with 0.2.0 from Play on Paul's phone, installed fresh instead of updated (see 8.4). The task stays open because the update was not tested:
  - **Not checked:** whether an open Match, Profiles and the remembered setup survive an update. This is now a fixed check for the next release ("Update check" in `docs/release.md`).
  - **Confirmed:** rotation, all four Moments with haptics, and split screen.
  - **Confirmed, but no proof for an update:** Profiles and settings are kept after closing and reopening the app.

## Workflow follow-up

- Archive the change once 8.6 is confirmed; `moments` then becomes a main spec. Paul decided on 2026-12-18 to archive it with 8.4 and 8.6 open; the update check moves to the next release.
- After archive, change the Purpose of `openspec/specs/match-screen/spec.md`: it still says "in portrait".
- After archive, bring the canvas in line with the docs: the Visit's total in the landscape cards, no averages on the Side cards, and the 180 shape.
- In step 4, decide how the landscape summary makes room for the additional statistics rows: with three more rows, "Revanche" and "Fertig" no longer fit one below the other.
- Next change: step 3, Keypad input and Settings.
