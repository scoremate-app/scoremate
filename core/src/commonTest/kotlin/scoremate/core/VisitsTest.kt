package scoremate.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** "The state shows the last finished Visit" and "the points of the current Visit" (x01-match spec). */
class VisitsTest {
    // --- The state shows the last finished Visit

    @Test
    fun afterAFullVisit() {
        val state = start().darts(t(20), t(20), s(20)).state
        assertEquals(FinishedVisit("A", "a", listOf(t(20), t(20), s(20)), points = 140, busted = false), state.lastVisit)
        assertEquals(emptyList(), state.currentVisit)
        assertEquals(0, state.currentVisitPoints)
    }

    @Test
    fun afterABust() {
        // 101: A scores 61 to reach 40, B misses three, then A busts with S20 T20.
        val state = start(setup(startScore = 101)).darts(t(20), s(1), miss, miss, miss, miss, s(20), t(20)).state
        assertEquals(FinishedVisit("A", "a", listOf(s(20), t(20)), points = 0, busted = true), state.lastVisit)
        assertEquals(40, state.side("A").remaining)
    }

    @Test
    fun afterALegWinningCheckout() {
        // 101, 3 Legs: A to 50 with T17, then S10 D20 after B's misses.
        val state = start(setup(startScore = 101)).darts(t(17), miss, miss, miss, miss, miss, s(10), d(20)).state
        assertEquals(FinishedVisit("A", "a", listOf(s(10), d(20)), points = 50, busted = false), state.lastVisit)
        assertEquals(2, state.legNumber)
    }

    @Test
    fun undoReopensTheVisit() {
        val firstVisit = start().darts(t(20), t(20), s(20))
        val state = firstVisit.darts(s(1), s(2), s(3)).play(undo).state
        assertEquals(listOf(s(1), s(2)), state.currentVisit)
        assertEquals(firstVisit.state.lastVisit, state.lastVisit)

        val reopened = start().darts(t(20), t(20), s(20)).play(undo).state
        assertEquals(listOf(t(20), t(20)), reopened.currentVisit)
        assertNull(reopened.lastVisit)
    }

    @Test
    fun nothingFinishedYet() {
        assertNull(start().state.lastVisit)
        assertNull(start().darts(t(20), t(20)).state.lastVisit)
    }

    @Test
    fun matchWinningCheckoutStaysCurrent() {
        // 101, 1 Leg: A gets to 20 (lastVisit is that Visit), B misses, then A S20 D10 awaits confirmation.
        val state = start(setup(startScore = 101, legsToWin = 1)).darts(t(20), s(1), miss, miss, miss, miss, s(20), d(10)).state
        assertEquals(Phase.AwaitingConfirmation, state.phase)
        assertEquals(listOf(s(20), d(10)), state.currentVisit)
        assertEquals(40, state.currentVisitPoints)
        assertEquals(FinishedVisit("B", "b", listOf(miss, miss, miss), points = 0, busted = false), state.lastVisit)
    }

    // --- The state shows the points of the current Visit

    @Test
    fun twoDartsIn() {
        assertEquals(65, start().darts(t(20), s(5)).state.currentVisitPoints)
    }

    @Test
    fun notInYet() {
        assertEquals(32, start(setup(inRule = InRule.Double)).darts(s(20), d(16)).state.currentVisitPoints)
    }
}
