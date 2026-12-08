package scoremate.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** The 3-Dart Average ("match-statistics" spec). B only throws Misses unless stated otherwise. */
class StatisticsTest {
    private fun average(match: Match, player: String = "a") = match.state.player(player).threeDartAverage

    @Test
    fun plainVisits() {
        // 60, 60 and 20, then 20, 5 and 1: 166 points in 6 Darts.
        val match = start().darts(t(20), t(20), s(20), miss, miss, miss, s(20), s(5), s(1))
        assertEquals(Ratio(83, 1), average(match))
    }

    @Test
    fun checkoutWithFewerThanThreeDarts() {
        // 101: A T17 Miss Miss (50 left); B misses; A checks out with one Bullseye: 101 points in 4 Darts.
        val match = start(setup(startScore = 101, legsToWin = 2)).darts(t(17), miss, miss, miss, miss, miss, Dart.BULLSEYE)
        assertEquals(Ratio(303, 4), average(match))
        assertEquals("75.75", average(match)!!.format(Language.EN))
    }

    @Test
    fun dartsBeforeTheInRuleCountWithNoPoints() {
        val match = start(setup(inRule = InRule.Double)).darts(s(20), t(19), d(16))
        assertEquals(Ratio(32, 1), average(match))
    }

    @Test
    fun undoneDartsDoNotCount() {
        val match = start().darts(t(20)).play(Intent.Undo).darts(s(20))
        assertEquals(PlayerTally("a", 20, 1), match.state.player("a"))
    }

    @Test
    fun noDartsYet() {
        assertNull(average(start(), "a"))
        assertNull(average(start().darts(t(20)), "b"))
    }

    @Test
    fun bustOnTheFirstDartCountsAsThreeDarts() {
        // 201 Double Out: A T20 T20 T20 (21 left); B misses; A S20 busts on 1 with the first Dart.
        val match = start(setup(startScore = 201)).darts(t(20), t(20), t(20), miss, miss, miss, s(20))
        assertEquals(PlayerTally("a", 180, 6), match.state.player("a"))
        assertEquals(Ratio(90, 1), average(match))
    }

    @Test
    fun bustAfterScoringDartsDiscardsTheirPoints() {
        // A on 21: S20 then T20 busts on the second Dart; the Visit adds 0 points and 3 Darts.
        val match = start(setup(startScore = 201)).darts(t(20), t(20), t(20), miss, miss, miss, s(19), t(20))
        assertEquals(PlayerTally("a", 180, 6), match.state.player("a"))
    }

    @Test
    fun dartsBelongToThePlayerWhoThrewThem() {
        val match = start().darts(t(20), t(20), t(20), s(1), s(2), s(3))
        assertEquals(Ratio(180, 1), average(match, "a"))
        assertEquals(Ratio(6, 1), average(match, "b"))
    }

    @Test
    fun averageSpansLegs() {
        // Leg 1 (101): A T20 S1 miss, B misses, A S20 D10: 101 points in 5 Darts.
        // Leg 2: B starts and misses, A T20: 60 points in 1 Dart. Total 161 points in 6 Darts.
        val match = start(setup(startScore = 101, legsToWin = 2))
            .darts(t(20), s(1), miss, miss, miss, miss, s(20), d(10), miss, miss, miss, t(20))
        assertEquals(PlayerTally("a", 161, 6), match.state.player("a"))
    }

    @Test
    fun pendingCheckoutDartCountsWhileAwaitingConfirmation() {
        val match = start(setup(startScore = 101, legsToWin = 1)).darts(t(20), s(1), miss, miss, miss, miss, s(20), d(10))
        assertEquals(Phase.AwaitingConfirmation, match.state.phase)
        assertEquals(PlayerTally("a", 101, 5), match.state.player("a"))
    }
}
