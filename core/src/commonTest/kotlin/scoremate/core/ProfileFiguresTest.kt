package scoremate.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** A Profile's statistics over its Matches (profile-statistics). The Profile is always Player a. */
class ProfileFiguresTest {
    private var clock = 0L
    private val m3 = arrayOf(miss, miss, miss)

    private fun Match.throwing(vararg darts: Dart) = play(*darts.map { keypad(it, clock++) }.toTypedArray())

    private fun Match.confirmed() = play(Intent.ConfirmCheckout(clock++))

    private fun played(id: String, match: Match) = PlayedMatch(id, match, "a")

    /** 101, A wins with one Checkout attempt: 40 left, then Double 20. */
    private fun won(): Match = start(setup(startScore = 101, legsToWin = 1)).throwing(miss, t(20), s(1), *m3, d(20)).confirmed()

    /** 101, B wins; A throws only Misses and has no Checkout attempt. */
    private fun lost(): Match = start(setup(startScore = 101, legsToWin = 1)).throwing(*m3, miss, t(20), s(1), *m3, d(20)).confirmed()

    /** First to 3 Legs of 101; [winners] names each Leg's winner. The Starter moves on Leg by Leg. */
    private fun legs(winners: String): Match = legsOf(setup(startScore = 101, legsToWin = 3), winners)

    /** [winners] names each Leg's winner in a Match of 101 with [setup]; the Starter moves on Leg by Leg, also across Sets. */
    private fun legsOf(setup: MatchSetup, winners: String): Match {
        var match = start(setup)
        winners.forEachIndexed { leg, winner ->
            if ((if (leg % 2 == 0) 'A' else 'B') != winner) match = match.throwing(*m3)
            match = match.throwing(t(20), s(1), d(20))
        }
        return match.confirmed()
    }

    /** 501, A wins with a Checkout Visit of [finish] after Visits that leave exactly its points. */
    private fun wonWithCheckout(vararg finish: Dart): Match {
        var need = 501 - finish.sumOf { it.points }
        val setupDarts = mutableListOf<Dart>()
        while (need >= 60) { setupDarts += t(20); need -= 60 }
        while (need > 20) { setupDarts += s(20); need -= 20 }
        if (need > 0) setupDarts += s(need)
        while (setupDarts.size % 3 != 0) setupDarts += miss
        var match = start(setup(legsToWin = 1))
        setupDarts.chunked(3).forEach { match = match.throwing(*it.toTypedArray(), *m3) }
        return match.throwing(*finish).confirmed()
    }

    // --- Only finished Matches count

    @Test
    fun openAndAbandonedMatchesDoNotCount() {
        val open = start(setup(startScore = 101, legsToWin = 1)).throwing(t(20))
        val abandoned = start().throwing(t(20)).play(Intent.Abandon(clock++))
        val figures = ProfileFigures.of(listOf(played("1", won()), played("2", won()), played("3", open), played("4", abandoned)))
        assertEquals(2, figures.matchesPlayed)
        assertEquals(202, figures.pointsScored)
    }

    @Test
    fun openMatchCountsOnceFinished() {
        val open = start(setup(startScore = 101, legsToWin = 1)).throwing(miss, t(20), s(1), *m3, d(20))
        val before = listOf(played("1", won()), played("2", won()), played("3", open))
        assertEquals(2, ProfileFigures.of(before).matchesPlayed)
        assertEquals(3, ProfileFigures.of(before.dropLast(1) + played("3", open.confirmed())).matchesPlayed)
    }

    @Test
    fun matchAgainstAGuestCounts() {
        // Player b is a Guest; the core does not tell them apart, so the Match counts for the Profile like any other.
        assertEquals(1, ProfileFigures.of(listOf(played("1", won()))).matchesPlayed)
    }

    // --- Matches and Legs

    @Test
    fun winRateCounts() {
        val wins = List(7) { legs("AAA") }
        val losses = listOf("AABBB", "AABBB", "AABBB", "ABBB", "ABBB").map(::legs)
        val figures = ProfileFigures.of((wins + losses).mapIndexed { i, m -> played("$i", m) })
        assertEquals(12, figures.matchesPlayed)
        assertEquals(7, figures.matchesWon)
        assertEquals(29, figures.legsWon)
    }

    @Test
    fun legsPlayed() {
        val figures = ProfileFigures.of(listOf(played("1", legs("ABAA")), played("2", legs("AABBB"))))
        assertEquals(5, figures.legsWon)
        assertEquals(9, figures.legsPlayed)
    }

    @Test
    fun legsPlayedInAllSetsTogether() {
        // First to 2 Sets of First to 2 Legs: Set 1 A 2 : 0, Set 2 B 2 : 0, Set 3 A 2 : 1.
        val match = legsOf(setup(startScore = 101, legsToWin = 2, setsToWin = 2), "AABBABA")
        assertEquals("A", match.state.winner)
        val figures = ProfileFigures.of(listOf(played("1", match)))
        assertEquals(4, figures.legsWon)
        assertEquals(7, figures.legsPlayed)
    }

    @Test
    fun noLegsPlayedWithoutAFinishedMatch() {
        val open = start(setup(startScore = 101, legsToWin = 3)).throwing(t(20), s(1), d(20))
        assertEquals(0, ProfileFigures.of(listOf(played("1", open))).legsPlayed)
    }

    // --- Figures over all Darts together

    @Test
    fun averageOverTwoMatches() {
        // A scores 300 with 6 Darts in one lost Match, and 100 with 12 Darts in another.
        val first = start(setup(starter = "B", legsToWin = 1))
            .throwing(t(20), t(20), t(20), t(20), t(20), t(20), t(20), t(20), t(20), t(20), t(20), miss, t(20), t(19), d(12)).confirmed()
        val second = start(setup(starter = "B", legsToWin = 1)).throwing(
            t(20), t(20), t(20), *m3, t(20), t(20), t(20), *m3, *m3, *m3, *m3, t(20), s(20), s(20), t(20), t(19), d(12),
        ).confirmed()
        assertEquals(PlayerTally("a", 300, 6), first.state.player("a"))
        assertEquals(PlayerTally("a", 100, 12), second.state.player("a"))
        val figures = ProfileFigures.of(listOf(played("1", first), played("2", second)))
        assertEquals(Ratio(400 * 3, 18), figures.threeDartAverage)
        assertEquals("66.67", figures.threeDartAverage!!.format(Language.EN))
    }

    @Test
    fun checkoutRateOverTwoMatches() {
        val nineAttempts = start(setup(startScore = 101, legsToWin = 1))
            .throwing(miss, t(20), s(1), *m3, *m3, *m3, *m3, *m3, miss, miss, d(20)).confirmed()
        val figures = ProfileFigures.of(listOf(played("1", won()), played("2", nineAttempts)))
        assertEquals(Ratio(2, 10), figures.checkoutRate)
        assertEquals(2, figures.checkouts)
        assertEquals(10, figures.checkoutAttempts)
    }

    @Test
    fun firstNineAndCountsAddUp() {
        val a = wonWithCheckout(t(20), t(17), d(5))
        val b = wonWithCheckout(t(20), d(20))
        val figures = ProfileFigures.of(listOf(played("1", a), played("2", b)))
        val fa = a.figures.player("a")
        val fb = b.figures.player("a")
        assertEquals(fa.firstNinePoints + fb.firstNinePoints, figures.firstNinePoints)
        assertEquals(fa.firstNineDarts + fb.firstNineDarts, figures.firstNineDarts)
        assertEquals(fa.count180 + fb.count180, figures.count180)
        assertEquals(fa.count100 + fb.count100, figures.count100)
    }

    // --- Absent figures

    @Test
    fun newProfile() {
        val figures = ProfileFigures.of(listOf(played("1", start().throwing(t(20)))))
        assertEquals(0, figures.matchesPlayed)
        assertNull(figures.threeDartAverage)
        assertNull(figures.firstNineAverage)
        assertNull(figures.checkoutRate)
        assertNull(figures.highestCheckout)
        assertNull(figures.bestLeg)
        assertNull(figures.bestMatchAverage)
        assertEquals(0, figures.count100 + figures.count140 + figures.count180 + figures.bedAndBreakfast)
        assertTrue(figures.topCheckouts.isEmpty() && figures.doubles.isEmpty() && figures.progression.isEmpty() && figures.heatmap.isEmpty())
    }

    // --- Records

    /** 501, B starts; A throws [visits] and loses. B wins with [bVisit] per Visit, then [bFinish]. */
    private fun lostWith(visits: List<List<Dart>>, bVisit: List<Dart>, bFinish: List<Dart>): Match {
        var match = start(setup(starter = "B", legsToWin = 1))
        for (visit in visits) match = match.throwing(*bVisit.toTypedArray(), *visit.toTypedArray())
        return match.throwing(*bFinish.toTypedArray()).confirmed()
    }

    @Test
    fun bestMatchAverageIsDecidedOnExactValues() {
        val tens = listOf(s(10), s(10), s(10))
        // 395 points in 13 Visits (30.3846…) and 243 in 8 Visits (30.375): both "30,38".
        val long = lostWith(List(12) { tens } + listOf(listOf(s(15), s(10), s(10))), listOf(s(12), s(12), s(12)), listOf(s(1), d(16)))
        val short = lostWith(List(7) { tens } + listOf(listOf(s(11), s(11), s(11))), listOf(s(20), s(20), s(20)), listOf(s(1), d(10)))
        assertEquals(Ratio(395 * 3, 39), long.figures.player("a").threeDartAverage)
        assertEquals(Ratio(243 * 3, 24), short.figures.player("a").threeDartAverage)
        assertEquals(long.figures.player("a").threeDartAverage!!.format(Language.DE), short.figures.player("a").threeDartAverage!!.format(Language.DE))
        val record = ProfileFigures.of(listOf(played("short", short), played("long", long), played("won", lost()))).bestMatchAverage!!
        assertEquals("long", record.matchId)
        assertEquals(Ratio(395, 13), record.value)
        assertEquals(long.intents.last().at, record.at)
    }

    @Test
    fun bestMatchAverageWithItsMatch() {
        val low = wonWithCheckout(d(20))
        val high = wonWithCheckout(t(20), t(17), d(5))
        val record = ProfileFigures.of(listOf(played("low", low), played("high", high))).bestMatchAverage!!
        val best = listOf(low, high).maxOf { it.figures.player("a").threeDartAverage!! }
        assertEquals(best, record.value)
        assertEquals(if (best == high.figures.player("a").threeDartAverage) "high" else "low", record.matchId)
    }

    @Test
    fun equalHighestCheckoutsTheLaterIsShown() {
        val first = wonWithCheckout(t(20), t(17), d(5))
        val second = wonWithCheckout(t(20), t(17), d(5))
        val record = ProfileFigures.of(listOf(played("second", second), played("first", first))).highestCheckout!!
        assertEquals(121, record.value)
        assertEquals("second", record.matchId)
        assertEquals(second.intents.last { it is Intent.ThrowDart }.at, record.at)
    }

    @Test
    fun bestLegWithItsMatchAndTime() {
        val longer = wonWithCheckout(d(20))
        val shorter = wonWithCheckout(t(20), t(17), d(5))
        val record = ProfileFigures.of(listOf(played("longer", longer), played("shorter", shorter))).bestLeg!!
        val darts = listOf(longer, shorter).map { it.figures.player("a").bestLeg!! }
        assertEquals(darts.min(), record.value)
        assertEquals(if (darts[1] <= darts[0]) "shorter" else "longer", record.matchId)
    }

    // --- Top Checkouts

    @Test
    fun topCheckoutsWithTiesAndTheCut() {
        val finishes = listOf(
            "40" to arrayOf(d(20)), "121a" to arrayOf(t(20), t(17), d(5)), "81" to arrayOf(t(20), s(11), d(5)),
            "121b" to arrayOf(t(20), t(17), d(5)), "100" to arrayOf(t(20), d(20)), "60" to arrayOf(s(20), d(20)), "36" to arrayOf(d(18)),
        )
        val matches = finishes.map { (id, darts) -> played(id, wonWithCheckout(*darts)) }
        val top = ProfileFigures.of(matches).topCheckouts
        assertEquals(listOf(121, 121, 100, 81, 60), top.map { it.value })
        assertEquals(listOf("121b", "121a", "100", "81", "60"), top.map { it.matchId })
    }

    @Test
    fun fewerThanFiveCheckouts() {
        val top = ProfileFigures.of(listOf(played("1", won()), played("2", lost()))).topCheckouts
        assertEquals(listOf(40), top.map { it.value })
    }

    // --- Checkout rate per Double over Matches

    @Test
    fun onlyDoubleOutMatchesCountPerDouble() {
        val doubleOut = start(setup(startScore = 101, legsToWin = 1)).throwing(miss, t(20), s(9), *m3, miss, miss, d(16)).confirmed()
        val masterOut = start(setup(startScore = 101, legsToWin = 1, outRule = OutRule.Master))
            .throwing(miss, t(20), s(9), *m3, *m3, *m3, d(16)).confirmed()
        val figures = ProfileFigures.of(listOf(played("1", doubleOut), played("2", masterOut)))
        assertEquals(listOf(DoubleTally(16, 3, 1)), figures.doubles)
        assertEquals(7, figures.checkoutAttempts)
    }

    // --- Progression

    @Test
    fun progressionHoldsTheLast20() {
        val matches = List(23) { played("m${it.toString().padStart(2, '0')}", won()) }
        val progression = ProfileFigures.of(matches.shuffled(kotlin.random.Random(7))).progression
        assertEquals(20, progression.size)
        assertEquals((3..22).map { "m${it.toString().padStart(2, '0')}" }, progression.map { it.matchId })
    }

    @Test
    fun matchWithoutAnAttemptHasNoRateInItsPoint() {
        val point = ProfileFigures.of(listOf(played("1", lost()))).progression.single()
        assertEquals(Ratio(0, 1), point.threeDartAverage)
        assertEquals(Ratio(0, 1), point.firstNineAverage)
        assertNull(point.checkoutRate)
    }

    @Test
    fun fewerThan20MatchesEachHaveAPoint() {
        assertEquals(3, ProfileFigures.of(List(3) { played("$it", won()) }).progression.size)
    }

    // --- Heatmap

    /** 101, A starts and throws six Misses; B wins. With [onBoard], A's Misses are tapped beside the board at y = [y0] … */
    private fun sixMisses(onBoard: Boolean, y0: Int): Match {
        fun a(i: Int) = if (onBoard) board(miss, -2000, y0 + i, clock++) else keypad(miss, clock++)
        return start(setup(startScore = 101, legsToWin = 1))
            .play(a(0), a(1), a(2)).throwing(miss, t(20), s(1)).play(a(3), a(4), a(5)).throwing(d(20)).confirmed()
    }

    @Test
    fun heatmapHoldsTheNewest300DartsWithAPosition() {
        val board = List(84) { played("b${it.toString().padStart(3, '0')}", sixMisses(true, it * 6)) }
        val keypad = List(34) { played("k${it.toString().padStart(3, '0')}", sixMisses(false, 0)) }
        val heatmap = ProfileFigures.of(board + keypad).heatmap
        assertEquals(300, heatmap.size)
        assertEquals((503 downTo 204).toList(), heatmap.map { it.position.y })
        assertTrue(heatmap.all { it.position.x == -2000 })
    }

    @Test
    fun undoneDartsAreNotInTheHeatmap() {
        val match = start(setup(startScore = 101, legsToWin = 1))
            .play(board(t(20), 0, 1030, clock++), Intent.Undo(clock++))
            .throwing(miss, t(20), s(1), *m3, d(20)).confirmed()
        assertTrue(ProfileFigures.of(listOf(played("1", match))).heatmap.isEmpty())
    }

    // --- Order by the time a Match was finished

    @Test
    fun matchCountsFromTheTimeItWasFinished() {
        // X starts first but is confirmed after Y.
        val x = start(setup(startScore = 101, legsToWin = 1)).play(keypad(miss, 1000), keypad(t(20), 1001), keypad(s(1), 1002))
        val y = start(setup(startScore = 101, legsToWin = 1)).play(
            keypad(miss, 2000), keypad(t(20), 2001), keypad(s(1), 2002), keypad(miss, 2003), keypad(miss, 2004), keypad(miss, 2005),
            keypad(d(20), 2006), Intent.ConfirmCheckout(3000),
        )
        val xDone = x.play(keypad(miss, 4000), keypad(miss, 4001), keypad(miss, 4002), keypad(d(20), 4003), Intent.ConfirmCheckout(5000))
        val progression = ProfileFigures.of(listOf(played("x", xDone), played("y", y))).progression
        assertEquals(listOf("y" to 3000L, "x" to 5000L), progression.map { it.matchId to it.finishedAt })
    }

    @Test
    fun matchesFinishedInTheSameMillisecondAreOrderedById() {
        fun finishedAt(at: Long) = start(setup(startScore = 101, legsToWin = 1))
            .play(keypad(miss, 1), keypad(t(20), 2), keypad(s(1), 3), keypad(miss, 4), keypad(miss, 5), keypad(miss, 6), keypad(d(20), 7), Intent.ConfirmCheckout(at))
        val list = listOf(played("b", finishedAt(9)), played("a", finishedAt(9)))
        assertEquals(listOf("a", "b"), ProfileFigures.of(list).progression.map { it.matchId })
        assertEquals(listOf("a", "b"), ProfileFigures.of(list.reversed()).progression.map { it.matchId })
    }

    @Test
    fun orderOfTheMatchesPassedInDoesNotMatter() {
        val matches = listOf(
            played("1", wonWithCheckout(t(20), t(17), d(5))), played("2", lost()), played("3", legs("ABABA")),
            played("4", sixMisses(true, 0)), played("5", wonWithCheckout(t(20), t(17), d(5))), played("6", won()),
        )
        assertEquals(ProfileFigures.of(matches), ProfileFigures.of(matches.reversed()))
    }
}
