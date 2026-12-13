package scoremate.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

/** "Rematch setup" (x01-match spec). */
class RematchTest {
    /** 101, 1 Leg to win: the given Side wins the only Leg with T20 S1, then S20 D10, and confirms. */
    private fun finished(setup: MatchSetup, winnerFirst: Boolean = true): Match {
        val winner = listOf(t(20), s(1), miss)
        val loser = listOf(miss, miss, miss)
        val darts = if (winnerFirst) winner + loser + listOf(s(20), d(10)) else loser + winner + loser + listOf(s(20), d(10))
        return start(setup).darts(*darts.toTypedArray()).play(confirm)
    }

    private fun Match.rematchSetup() = assertIs<RematchResult.Ready>(rematch()).setup

    @Test
    fun theOtherSideStarts() {
        val original = setup(startScore = 101, legsToWin = 1, outRule = OutRule.Double, starter = "A")
        val rematch = finished(original).rematchSetup()
        assertEquals(original.copy(starter = "B"), rematch)
    }

    @Test
    fun rematchOfARematch() {
        val first = setup(startScore = 101, legsToWin = 1, starter = "A")
        val second = finished(first).rematchSetup()
        val third = finished(start(second).setup).rematchSetup()
        assertEquals("A", third.starter)
    }

    @Test
    fun theWinnerDoesNotMatter() {
        // A starts, B wins.
        val match = finished(setup(startScore = 101, legsToWin = 1, starter = "A"), winnerFirst = false)
        assertEquals("B", match.state.winner)
        assertEquals("B", match.rematchSetup().starter)
    }

    @Test
    fun noRematchBeforeTheEnd() {
        val inProgress = start()
        val awaiting = start(setup(startScore = 101, legsToWin = 1)).darts(t(20), s(1), miss, miss, miss, miss, s(20), d(10))
        val abandoned = start().play(abandon)
        for (match in listOf(inProgress, awaiting, abandoned)) {
            assertEquals(RematchResult.Rejected(RejectionReason.MatchNotFinished), match.rematch())
        }
    }
}
