package scoremate.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** The figures of a Match per Player (match-statistics). B only throws Misses unless stated otherwise. */
class FiguresTest {
    private val m3 = arrayOf(miss, miss, miss)

    private fun Match.of(player: String = "a") = figures.player(player)

    @Test
    fun abandonedMatchHasFiguresToo() {
        val match = start().darts(s(20), s(20), s(20), *m3, s(15), s(15), s(15), *m3, t(20), s(20), s(20)).play(abandon)
        assertEquals(Phase.Abandoned, match.state.phase)
        assertEquals(205, match.of().pointsScored)
        assertEquals(9, match.of().dartsCounted)
        assertEquals(1, match.of().count100)
    }

    // --- First 9 Average

    @Test
    fun laterVisitsDoNotCountForTheFirstNine() {
        val match = start(setup(legsToWin = 2)).darts(
            // Leg 1: 60, 45, 100, 140, then a Checkout of 156.
            s(20), s(20), s(20), *m3, s(15), s(15), s(15), *m3, t(20), s(20), s(20), *m3, t(20), t(20), s(20), *m3,
            t(20), t(20), d(18),
            // Leg 2, B starts: A throws 100 and 81 before B checks out.
            t(20), t(20), t(20), t(20), s(20), s(20), t(20), t(20), t(20), t(20), s(20), s(1), t(20), t(19), d(12),
        )
        assertEquals(15, match.of().firstNineDarts)
        assertEquals(Ratio(386 * 3, 15), match.of().firstNineAverage)
        assertEquals("77.20", match.of().firstNineAverage!!.format(Language.EN))
    }

    @Test
    fun bustWithinTheFirstNineDarts() {
        // 101: 45 (56 left), then S20 T20 busts on the second Dart, then 30.
        val match = start(setup(startScore = 101, legsToWin = 1)).darts(s(15), s(15), s(15), *m3, s(20), t(20), *m3, s(10), s(10), s(10))
        assertEquals(9, match.of().firstNineDarts)
        assertEquals(Ratio(25, 1), match.of().firstNineAverage)
    }

    @Test
    fun dartsBeforeTheInRuleInTheFirstNine() {
        val match = start(setup(inRule = InRule.Double)).darts(s(20), t(19), d(16), *m3, s(20), s(20), s(20), *m3, s(20), s(20), s(20))
        assertEquals(Ratio(152, 3), match.of().firstNineAverage)
        assertEquals("50.67", match.of().firstNineAverage!!.format(Language.EN))
    }

    @Test
    fun checkoutWithinTheFirstNineDarts() {
        val match = start(setup(startScore = 101, legsToWin = 2)).darts(t(19), s(4), miss, *m3, d(20))
        assertEquals(Ratio(303, 4), match.of().firstNineAverage)
    }

    // --- Checkout attempts

    @Test
    fun attemptsAreDecidedDartByDart() {
        // 60 left: S20 is no attempt, D20 on 40 is one, and a Checkout.
        val match = start(setup(startScore = 101, legsToWin = 2)).darts(t(13), s(2), miss, *m3, s(20), d(20))
        assertEquals(1, match.of().checkoutAttempts)
        assertEquals(1, match.of().checkouts)
    }

    @Test
    fun setUpDartAt50IsAnAttempt() {
        val match = start(setup(startScore = 101)).darts(s(1), t(16), s(2), *m3, s(10))
        assertEquals(1, match.of().checkoutAttempts)
    }

    @Test
    fun bustingDartIsAnAttempt() {
        // 2 left: S2 busts.
        val match = start(setup(startScore = 101)).darts(miss, t(20), t(13), *m3, s(2))
        assertEquals(1, match.of().checkoutAttempts)
        assertEquals(0, match.of().checkouts)
        assertEquals(Ratio(0, 1), match.of().checkoutRate)
    }

    @Test
    fun masterOut36() {
        val match = start(setup(startScore = 101, outRule = OutRule.Master)).darts(miss, t(20), s(5), *m3, s(12))
        assertEquals(1, match.of().checkoutAttempts)
    }

    @Test
    fun straightOut23IsNoAttempt() {
        val match = start(setup(startScore = 101, outRule = OutRule.Straight)).darts(t(20), s(18), miss, *m3, s(1))
        assertEquals(0, match.of().checkoutAttempts)
    }

    @Test
    fun singleBullOnlyFinishesUnderStraightOut() {
        val master = start(setup(startScore = 101, outRule = OutRule.Master)).darts(miss, t(20), s(16), *m3, s(1))
        val straight = start(setup(startScore = 101, outRule = OutRule.Straight)).darts(miss, t(20), s(16), *m3, s(1))
        assertEquals(0, master.of().checkoutAttempts)
        assertEquals(1, straight.of().checkoutAttempts)
    }

    @Test
    fun undoneDartIsNoAttempt() {
        val match = start(setup(startScore = 101)).darts(miss, t(20), s(1), *m3, s(20)).play(undo)
        assertEquals(0, match.of().checkoutAttempts)
    }

    // --- Checkout rate

    @Test
    fun rateWithItsCounts() {
        val match = start(setup(startScore = 101, legsToWin = 3)).darts(
            // Leg 1: attempts at 40, 20 and 10, the last a Checkout.
            miss, t(20), s(1), *m3, s(20), s(10), d(5),
            // Leg 2, B starts: attempts at 40, 20 and 10, then none at 5, then a Checkout at 4.
            *m3, miss, t(20), s(1), *m3, s(20), s(10), s(5), *m3, s(1), d(2),
            // Leg 3: one attempt, one Checkout.
            miss, t(20), s(1), *m3, d(20),
        )
        assertEquals(Phase.AwaitingConfirmation, match.state.phase)
        assertEquals(8, match.of().checkoutAttempts)
        assertEquals(3, match.of().checkouts)
        assertEquals(Ratio(3, 8), match.of().checkoutRate)
        assertNull(match.of("b").checkoutRate)
    }

    @Test
    fun attemptsWithoutACheckout() {
        val match = start(setup(startScore = 101)).darts(miss, t(20), s(1), *m3, miss, miss, miss, *m3, miss)
        assertEquals(4, match.of().checkoutAttempts)
        assertEquals(0, match.of().checkouts)
        assertEquals(Ratio(0, 1), match.of().checkoutRate)
    }

    // --- per Double

    @Test
    fun aMissedAndAHitDouble() {
        val match = start(setup(startScore = 101, legsToWin = 2)).darts(miss, t(20), s(1), *m3, s(20), d(10))
        assertEquals(listOf(DoubleTally(20, 1, 0), DoubleTally(10, 1, 1)), match.of().doubles)
    }

    @Test
    fun noDoublesUnderMasterOut() {
        val match = start(setup(startScore = 101, outRule = OutRule.Master)).darts(miss, t(20), s(5), *m3, s(12), s(12), s(6), *m3, s(3), s(1))
        assertEquals(5, match.of().checkoutAttempts)
        assertEquals(emptyList(), match.of().doubles)
    }

    @Test
    fun moreAttemptsFirst() {
        // 50: S18 is an attempt at the Bullseye; then three Darts at 32 for Double 16.
        val match = start(setup(startScore = 101)).darts(s(1), t(16), s(2), *m3, s(18), miss, miss, *m3, miss)
        assertEquals(listOf(DoubleTally(16, 3, 0), DoubleTally(25, 1, 0)), match.of().doubles)
    }

    @Test
    fun theBullseyeBeforeDouble20() {
        val match = start(setup(startScore = 101)).darts(s(1), t(16), s(2), *m3, s(10), miss)
        assertEquals(listOf(DoubleTally(25, 1, 0), DoubleTally(20, 1, 0)), match.of().doubles)
    }

    // --- Highest Checkout, Visit counts

    @Test
    fun severalCheckouts() {
        val match = start(setup(startScore = 201, legsToWin = 3)).darts(
            // Leg 1: 140, 21, then a Checkout of 40.
            t(20), t(20), s(20), *m3, s(20), s(1), miss, *m3, d(20),
            // Leg 2, B starts: 80, then a Checkout of 121.
            *m3, t(20), s(20), miss, *m3, t(20), t(17), d(5),
            // Leg 3: 120, then a Checkout of 81.
            t(20), t(20), miss, *m3, t(20), s(11), d(5),
        )
        assertEquals(listOf(40, 121, 81), match.of().checkoutVisits.map { it.points })
        assertEquals(121, match.of().highestCheckout)
        assertEquals(1, match.of().count140)
        // 120 and the Checkout of 121.
        assertEquals(2, match.of().count100)
        assertEquals(3, match.of().legsWon)
    }

    @Test
    fun bustedVisitCountsAsNo180() {
        // 140 left: T20 T20 T20 busts on the third Dart.
        val match = start(setup(startScore = 201)).darts(miss, t(20), s(1), *m3, t(20), t(20), t(20))
        assertEquals(0, match.of().count180)
        assertEquals(0, match.of().count140)
    }

    @Test
    fun visitInProgressIsNotCounted() {
        val match = start().darts(t(20), t(20))
        assertEquals(0, match.of().count100)
        assertEquals(120, match.of().pointsScored)
    }

    @Test
    fun visitCountsByPoints() {
        // 180, 140 and 100: 81 left.
        val match = start().darts(t(20), t(20), t(20), *m3, t(20), t(20), s(20), *m3, t(20), s(20), s(20))
        assertEquals(1, match.of().count180)
        assertEquals(1, match.of().count140)
        assertEquals(1, match.of().count100)
    }

    // --- Best Leg, Legs won

    @Test
    fun onlyWonLegsCountForBestLeg() {
        val match = start(setup(startScore = 301, legsToWin = 2)).darts(
            // Leg 1: A wins in 8 Darts.
            t(20), t(20), t(20), *m3, t(20), s(20), s(20), *m3, s(1), d(10),
            // Leg 2, B starts and wins in 6 Darts; A throws 3.
            t(20), t(20), t(20), *m3, t(20), t(17), d(5),
            // Leg 3: A wins in 11 Darts.
            s(20), s(20), s(20), *m3, s(20), s(20), s(20), *m3, t(20), t(20), s(20), *m3, s(1), d(20),
        )
        assertEquals(8, match.of().bestLeg)
        assertEquals(6, match.of("b").bestLeg)
        assertEquals(2, match.of().legsWon)
        assertEquals(1, match.of("b").legsWon)
    }

    @Test
    fun bustInAWonLegCountsThreeDarts() {
        // 3, 3, a Bust on its first Dart, 3, and a Checkout with the second Dart: 14.
        val match = start(setup(startScore = 301, legsToWin = 1)).darts(
            t(20), t(20), t(20), *m3, t(20), s(20), s(20), *m3, s(20), *m3, s(1), miss, miss, *m3, miss, d(10),
        )
        assertEquals(14, match.of().bestLeg)
        assertEquals(14L, match.of().dartsCounted)
    }

    @Test
    fun legsWonAcrossSets() {
        // Set 1 A wins 3 : 2, Set 2 B wins 3 : 1. The Starter moves on Leg by Leg, also across the Sets.
        val winners = "ABABA" + "BABB"
        var match = start(setup(startScore = 101, legsToWin = 3, setsToWin = 2))
        winners.forEachIndexed { leg, winner ->
            val starter = if (leg % 2 == 0) 'A' else 'B'
            if (starter != winner) match = match.darts(*m3)
            match = match.darts(t(20), s(1), d(20))
        }
        assertEquals(Phase.InProgress, match.state.phase)
        assertEquals(4, match.of().legsWon)
        assertEquals(5, match.of("b").legsWon)
    }

    // --- Bed and Breakfast

    @Test
    fun bedAndBreakfastInAnyOrder() {
        assertEquals(1, start().darts(s(1), s(20), s(5)).of().bedAndBreakfast)
    }

    @Test
    fun notWithADouble() {
        assertEquals(0, start().darts(s(20), d(5), s(1)).of().bedAndBreakfast)
    }

    @Test
    fun bedAndBreakfastBeforeTheInRule() {
        assertEquals(1, start(setup(inRule = InRule.Double)).darts(s(20), s(5), s(1)).of().bedAndBreakfast)
    }

    @Test
    fun bustedBedAndBreakfast() {
        // 27 left: S20 (7), S5 (2), S1 leaves 1 and busts.
        val match = start(setup(startScore = 101)).darts(t(20), s(14), miss, *m3, s(20), s(5), s(1))
        assertEquals(1, match.of().bedAndBreakfast)
    }

    // --- Absent figures, and the same 3-Dart Average as the state

    @Test
    fun noDartsYet() {
        val figures = start().of()
        assertNull(figures.threeDartAverage)
        assertNull(figures.firstNineAverage)
        assertNull(figures.checkoutRate)
        assertNull(figures.highestCheckout)
        assertNull(figures.bestLeg)
        assertEquals(listOf(0, 0, 0, 0, 0, 0, 0), with(figures) { listOf(checkouts, checkoutAttempts, legsWon, count100, count140, count180, bedAndBreakfast) })
    }

    @Test
    fun sameThreeDartAverageAsTheStateInEveryGoldenCase() {
        for (case in GOLDEN_CASES) {
            val match = goldenMatch(case)
            for (tally in match.state.players) {
                val figures = match.figures.player(tally.playerId)
                assertEquals(tally.pointsScored, figures.pointsScored, case.lines().first())
                assertEquals(tally.dartsCounted, figures.dartsCounted, case.lines().first())
            }
        }
    }
}
