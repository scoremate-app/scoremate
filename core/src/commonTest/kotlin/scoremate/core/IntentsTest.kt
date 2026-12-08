package scoremate.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** Undo, the append-only intent log, Checkout confirmation and finished Matches ("x01-match" spec). */
class IntentsTest {
    private val bo101 = setup(startScore = 101, legsToWin = 1)

    /** 101, 1 Leg to win: A T20 S1 miss (40 left), B misses, A S20 (20 left). Next: A on 20 with two Darts. */
    private fun aOn20WithTwoDartsLeft(setup: MatchSetup = bo101) = start(setup).darts(t(20), s(1), miss, miss, miss, miss, s(20))

    private fun awaitingConfirmation() = aOn20WithTwoDartsLeft().darts(d(10))

    // --- Undo

    @Test
    fun undoInsideAVisit() {
        val state = start().darts(t(20)).play(Intent.Undo).state
        assertEquals(501, state.side("A").remaining)
        assertEquals("A", state.sideToThrow)
        assertEquals(emptyList(), state.currentVisit)
        assertEquals(start().state, state)
    }

    @Test
    fun undoABust() {
        // A on 40: S20 then T20 busts; Undo brings back A's turn with the S20 counted.
        val onForty = start(setup(startScore = 101)).darts(t(20), s(1), miss, miss, miss, miss)
        val afterUndo = onForty.darts(s(20), t(20)).play(Intent.Undo).state
        assertEquals(onForty.darts(s(20)).state, afterUndo)
        assertEquals("A", afterUndo.sideToThrow)
        assertEquals(20, afterUndo.side("A").remaining)
        assertEquals(listOf(s(20)), afterUndo.currentVisit)
    }

    @Test
    fun undoAcrossALegBoundary() {
        val beforeCheckout = start(setup(startScore = 101, legsToWin = 3)).darts(t(20), s(1), miss, miss, miss, miss, s(20))
        val afterUndo = beforeCheckout.darts(d(10)).play(Intent.Undo).state
        assertEquals(beforeCheckout.state, afterUndo)
        assertEquals(1, afterUndo.legNumber)
        assertEquals(0, afterUndo.side("A").legsWon)
        assertEquals("A", afterUndo.sideToThrow)
        assertEquals(20, afterUndo.side("A").remaining)
    }

    @Test
    fun undoAcrossASetBoundary() {
        val sets = setup(startScore = 101, legsToWin = 1, setsToWin = 2)
        val beforeCheckout = start(sets).darts(t(20), s(1), miss, miss, miss, miss, s(20))
        val afterUndo = beforeCheckout.darts(d(10)).play(Intent.Undo).state
        assertEquals(beforeCheckout.state, afterUndo)
        assertEquals(1, afterUndo.setNumber)
        assertEquals(0, afterUndo.side("A").setsWon)
    }

    @Test
    fun undoIsRepeatableBackToTheFirstDart() {
        val match = start(setup(startScore = 101, legsToWin = 3)).darts(t(20), s(1), miss, miss, miss, miss, s(20), d(10), s(5))
        var undone = match
        repeat(match.effectiveDarts.size) { undone = undone.play(Intent.Undo) }
        assertEquals(start(setup(startScore = 101, legsToWin = 3)).state, undone.state)
    }

    @Test
    fun nothingToUndo() {
        assertEquals(RejectionReason.NothingToUndo, start().rejectionOf(Intent.Undo))
        assertEquals(RejectionReason.NothingToUndo, start().darts(t(20)).play(Intent.Undo).rejectionOf(Intent.Undo))
    }

    // --- The intent record is append-only

    @Test
    fun undoIsRecordedNotDeleted() {
        val match = start().darts(t(20)).play(Intent.Undo)
        assertEquals(listOf(Intent.ThrowDart(t(20)), Intent.Undo), match.intents)
        assertEquals(emptyList(), match.effectiveDarts)
    }

    @Test
    fun reThrowAfterUndo() {
        val match = start().darts(t(20)).play(Intent.Undo).darts(s(20))
        assertEquals(listOf(Intent.ThrowDart(t(20)), Intent.Undo, Intent.ThrowDart(s(20))), match.intents)
        assertEquals(listOf(s(20)), match.effectiveDarts)
        assertEquals(481, match.state.side("A").remaining)
    }

    @Test
    fun theLogOnlyGrows() {
        var match = start()
        for (intent in listOf(Intent.ThrowDart(t(20)), Intent.Undo, Intent.ThrowDart(s(1)), Intent.Undo, Intent.ThrowDart(s(2)))) {
            val before = match.intents
            match = match.play(intent)
            assertEquals(before + intent, match.intents)
        }
    }

    // --- Match-winning Checkout awaits confirmation

    @Test
    fun matchWinningCheckoutAwaitsConfirmation() {
        val state = awaitingConfirmation().state
        assertEquals(Phase.AwaitingConfirmation, state.phase)
        assertEquals(0, state.side("A").remaining)
        assertEquals(listOf(s(20), d(10)), state.currentVisit)
        assertNull(state.winner)
        assertNull(state.sideToThrow)
    }

    @Test
    fun confirmingFinishesTheMatch() {
        val match = awaitingConfirmation().play(Intent.ConfirmCheckout)
        assertEquals(Phase.Finished, match.state.phase)
        assertEquals("A", match.state.winner)
        assertEquals(Intent.ConfirmCheckout, match.intents.last())
    }

    @Test
    fun misTapIsTakenBack() {
        val before = aOn20WithTwoDartsLeft()
        val state = before.darts(d(10)).play(Intent.Undo).state
        assertEquals(before.state, state)
        assertEquals(Phase.InProgress, state.phase)
        assertEquals(20, state.side("A").remaining)
        assertEquals(listOf(s(20)), state.currentVisit)
        assertEquals("A", state.sideToThrow)
    }

    @Test
    fun dartWhileAwaitingConfirmation() {
        val match = awaitingConfirmation()
        assertEquals(RejectionReason.AwaitingConfirmation, match.rejectionOf(Intent.ThrowDart(s(1))))
        assertEquals(RejectionReason.AwaitingConfirmation, match.rejectionOf(Intent.ThrowDart(Dart(25, Ring.Treble))))
    }

    @Test
    fun legWinningCheckoutNeedsNoConfirmation() {
        val state = aOn20WithTwoDartsLeft(setup(startScore = 101, legsToWin = 2)).darts(d(10)).state
        assertEquals(Phase.InProgress, state.phase)
        assertEquals(2, state.legNumber)
        assertEquals("B", state.sideToThrow)
    }

    // --- Confirmation only when awaiting it

    @Test
    fun confirmDuringPlay() {
        assertEquals(RejectionReason.NothingToConfirm, start().rejectionOf(Intent.ConfirmCheckout))
        assertEquals(RejectionReason.NothingToConfirm, aOn20WithTwoDartsLeft().rejectionOf(Intent.ConfirmCheckout))
    }

    // --- A finished Match is final

    @Test
    fun everyIntentIsRejectedOnceFinished() {
        val finished = awaitingConfirmation().play(Intent.ConfirmCheckout)
        for (intent in listOf(Intent.Undo, Intent.ConfirmCheckout, Intent.ThrowDart(s(1)))) {
            assertEquals(RejectionReason.MatchFinished, finished.rejectionOf(intent), "$intent")
        }
        assertEquals("A", finished.state.winner)
    }

    // --- Match state is derived from accepted intents

    @Test
    fun replayGivesTheSameState() {
        val played = start(setup(startScore = 101, legsToWin = 2))
            // Leg 1, A starts: A 40 left; B misses; A S20, T20 busts, Undo, then D10 checks out.
            .darts(t(20), s(1), miss, miss, miss, miss, s(20), t(20))
            .play(Intent.Undo)
            .darts(d(10))
            // Leg 2, B starts: B 41 left; A misses; B S20 S1 then Bullseye busts; two Undos; B S1 D10 checks out.
            .darts(s(20), s(20), s(20), miss, miss, miss, s(20), s(1), Dart.BULLSEYE)
            .play(Intent.Undo, Intent.Undo)
            .darts(s(1), d(10))
            // Leg 3, A starts: A 40 left; B misses; A D20 wins the Match, then confirms.
            .darts(t(20), s(1), miss, miss, miss, miss, d(20))
            .play(Intent.ConfirmCheckout)
        val replayed = start(played.setup).play(*played.intents.toTypedArray())
        assertEquals(played.state, replayed.state)
        assertEquals(played, replayed)
        assertEquals(Phase.Finished, replayed.state.phase)
    }

    @Test
    fun rejectedIntentsLeaveNoTrace() {
        val match = start().darts(t(20))
        val result = match.apply(Intent.ThrowDart(Dart(21, Ring.Single)))
        assertEquals(ApplyResult.Rejected(RejectionReason.InvalidDart), result)
        assertEquals(listOf(Intent.ThrowDart(t(20))), match.intents)
        assertEquals(441, match.state.side("A").remaining)
    }
}
