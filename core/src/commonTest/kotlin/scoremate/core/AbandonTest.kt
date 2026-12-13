package scoremate.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** Abandoning a Match, and that an abandoned Match is final ("x01-match" spec). */
class AbandonTest {
    private val bo101 = setup(startScore = 101, legsToWin = 1)

    /** 101, 1 Leg to win: A on 20 after T20 S1 M, B misses, A S20 D10 wins the Match. */
    private fun awaitingConfirmation() = start(bo101).darts(t(20), s(1), miss, miss, miss, miss, s(20), d(10))

    // --- Abandoning a Match

    @Test
    fun abandonDuringPlay() {
        // 101, first to 2 Legs: A wins Leg 1; in Leg 2, B (the starter) scores 60 and A 20.
        val inLeg2 = start(setup(startScore = 101, legsToWin = 2))
            .darts(t(20), s(1), miss, miss, miss, miss, s(20), d(10))
            .darts(t(20), miss, miss, s(20), miss)
        val before = inLeg2.state
        val state = inLeg2.play(abandon).state
        assertEquals(Phase.Abandoned, state.phase)
        assertNull(state.winner)
        assertNull(state.sideToThrow)
        assertEquals(2, state.legNumber)
        assertEquals(before.sides, state.sides)
        assertEquals(41, state.side("B").remaining)
        assertEquals(81, state.side("A").remaining)
        assertEquals(1, state.side("A").legsWon)
        assertEquals(before.currentVisit, state.currentVisit)
        assertEquals(before.players, state.players)
    }

    @Test
    fun abandonBeforeTheFirstDart() {
        val state = start().play(abandon).state
        assertEquals(Phase.Abandoned, state.phase)
        assertEquals(501, state.side("A").remaining)
    }

    @Test
    fun abandonInsteadOfConfirming() {
        val state = awaitingConfirmation().play(abandon).state
        assertEquals(Phase.Abandoned, state.phase)
        assertNull(state.winner)
        assertNull(state.sideToThrow)
        assertEquals(0, state.side("A").remaining)
    }

    @Test
    fun finishedMatchCannotBeAbandoned() {
        val finished = awaitingConfirmation().play(confirm)
        assertEquals(RejectionReason.MatchFinished, finished.rejectionOf(abandon))
        assertEquals(Phase.Finished, finished.state.phase)
    }

    // --- An abandoned Match is final

    @Test
    fun undoAfterAbandoning() {
        assertEquals(RejectionReason.MatchAbandoned, start().darts(t(20)).play(abandon).rejectionOf(undo))
    }

    @Test
    fun everyIntentIsRejectedOnceAbandoned() {
        for (abandoned in listOf(start().darts(t(20)).play(abandon), awaitingConfirmation().play(abandon))) {
            for (intent in listOf(keypad(s(1)), board(t(20), 0, 1030), undo, confirm, abandon)) {
                assertEquals(ApplyResult.Rejected(RejectionReason.MatchAbandoned), abandoned.apply(intent), "$intent")
            }
        }
    }

    // --- Replay of an abandoned Match

    @Test
    fun replayOfAnAbandonedMatch() {
        val played = start().play(
            board(t(20), 0, 1030, at = 1_796_990_000_000),
            board(d(20), 0, 1650, at = 1_796_990_001_000),
            keypad(s(5), at = 1_796_990_002_000),
            Intent.Undo(at = 1_796_990_003_000),
            board(miss, 2000, 0, at = 1_796_990_004_000),
            Intent.Abandon(at = 1_796_990_005_000),
        )
        val replayed = start(played.setup).play(*played.intents.toTypedArray())
        assertEquals(Phase.Abandoned, replayed.state.phase)
        assertEquals(played.state, replayed.state)
        assertEquals(played.intents, replayed.intents)
        assertEquals(played.effectiveThrows, replayed.effectiveThrows)
    }
}
