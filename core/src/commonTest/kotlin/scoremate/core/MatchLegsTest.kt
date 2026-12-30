package scoremate.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** The Legs and Visits of a Match, as its details show them (match-history). */
class MatchLegsTest {
    private val m3 = arrayOf(miss, miss, miss)

    @Test
    fun checkoutVisit() {
        // Paul (A) is on 76 and checks out with Treble 20 and Double 8.
        val match = start(setup(startScore = 101, legsToWin = 1)).darts(s(20), s(5), miss, *m3, t(20), d(8)).play(confirm)
        val leg = match.legs.single()
        assertEquals(VisitLog("A", "a", listOf(t(20), d(8)), 76, 0, busted = false), leg.visits.last())
        assertEquals("A", leg.winner)
        assertEquals(5, leg.winnerDarts)
    }

    @Test
    fun bust() {
        // Max (B), on 32, busts with Single 20 and Double 8.
        val match = start(setup(startScore = 101, legsToWin = 1)).darts(*m3, t(20), s(9), miss, *m3, s(20), d(8))
        assertEquals(VisitLog("B", "b", listOf(s(20), d(8)), 0, 32, busted = true), match.legs.single().visits.last())
    }

    @Test
    fun dartsBeforeDoubleIn() {
        val match = start(setup(inRule = InRule.Double)).darts(s(20), d(10), s(5))
        assertEquals(VisitLog("A", "a", listOf(s(20), d(10), s(5)), 25, 476, busted = false), match.legs.single().visits.single())
    }

    @Test
    fun visitsOfBothSidesInTheOrderThrown() {
        val match = start(setup(startScore = 101, legsToWin = 1)).darts(s(20), s(20), s(20), t(19), miss, miss, s(1))
        assertEquals(listOf("A", "B", "A"), match.legs.single().visits.map { it.side })
        assertEquals(listOf(41, 44, 40), match.legs.single().visits.map { it.remainingAfter })
    }

    @Test
    fun matchWithSets() {
        // First to 2 Sets of First to 2 Legs of 101: Set 1 A 2 : 0, Set 2 B 2 : 0, Set 3 A 2 : 1.
        var match = start(setup(startScore = 101, legsToWin = 2, setsToWin = 2))
        "AABBABA".forEachIndexed { leg, winner ->
            if ((if (leg % 2 == 0) 'A' else 'B') != winner) match = match.darts(*m3)
            match = match.darts(t(20), s(1), d(20))
        }
        val legs = match.play(confirm).legs
        assertEquals(listOf(1, 1, 2, 2, 3, 3, 3), legs.map { it.setNumber })
        assertEquals(listOf(1, 2, 1, 2, 1, 2, 3), legs.map { it.legNumber })
        assertEquals(listOf("A", "B", "A", "B", "A", "B", "A"), legs.map { it.starter })
        assertEquals("AABBABA".map { it.toString() }, legs.map { it.winner })
    }

    @Test
    fun noSetNumberWithoutSets() {
        val match = start(setup(startScore = 101, legsToWin = 2)).darts(t(20), s(1), d(20), *m3, t(20), s(1), d(20))
        assertEquals(listOf(null, null), match.legs.map { it.setNumber })
        assertEquals(listOf(1, 2), match.legs.map { it.legNumber })
    }

    @Test
    fun abandonedMatchEndsWithAnOpenLeg() {
        val match = start(setup(startScore = 101, legsToWin = 3)).darts(t(20), s(1), d(20), s(20)).play(abandon)
        val last = match.legs.last()
        assertEquals(2, match.legs.size)
        assertEquals("B", last.starter)
        assertNull(last.winner)
        assertNull(last.winnerDarts)
        assertEquals(VisitLog("B", "b", listOf(s(20)), 20, 81, busted = false), last.visits.single())
    }

    @Test
    fun legWithoutADartIsLeftOut() {
        val match = start(setup(startScore = 101, legsToWin = 3)).darts(t(20), s(1), d(20)).play(abandon)
        assertEquals(1, match.legs.size)
    }

    @Test
    fun undoneDartsAreNotInTheLegs() {
        val match = start().darts(t(20)).play(undo).darts(s(20))
        assertEquals(listOf(s(20)), match.legs.single().visits.single().darts)
    }

    @Test
    fun everyGoldenCaseAgreesWithItsFigures() {
        for (text in GOLDEN_CASES) {
            val match = goldenMatch(text)
            val name = text.lineSequence().first()
            for (side in match.setup.sides) {
                val figures = match.figures.player(side.playerId)
                val won = match.legs.filter { it.winner == side.id }
                assertEquals(figures.legsWon, won.size, "Legs won of ${side.id} in $name")
                assertEquals(figures.bestLeg, won.mapNotNull { it.winnerDarts }.minOrNull(), "Best Leg of ${side.id} in $name")
                val ownVisits = match.legs.flatMap { it.visits }.filter { it.side == side.id }
                assertEquals(figures.pointsScored, ownVisits.sumOf { it.points.toLong() }, "points of ${side.id} in $name")
            }
            assertEquals(match.effectiveDarts, match.legs.flatMap { leg -> leg.visits.flatMap { it.darts } }, "Darts in $name")
        }
    }
}
