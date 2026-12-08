package scoremate.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** Visits, the In Rule and Bust ("x01-match" spec). */
class ScoringTest {
    // --- Darts are entered one at a time by the Side to throw

    @Test
    fun visitOfThreeDarts() {
        val state = start().darts(t(20), t(20), s(20)).state
        assertEquals(361, state.side("A").remaining)
        assertEquals("B", state.sideToThrow)
        assertEquals(emptyList(), state.currentVisit)
    }

    @Test
    fun dartsStayInTheVisitUntilItEnds() {
        val state = start().darts(t(20), s(5)).state
        assertEquals(436, state.side("A").remaining)
        assertEquals("A", state.sideToThrow)
        assertEquals(listOf(t(20), s(5)), state.currentVisit)
    }

    @Test
    fun missStillCountsAsADart() {
        val state = start().darts(s(20), miss, miss).state
        assertEquals(481, state.side("A").remaining)
        assertEquals("B", state.sideToThrow)
        assertEquals(3, state.player("a").dartsCounted)
    }

    @Test
    fun dartsAreCreditedToThePlayerWhoseTurnItIs() {
        val state = start().darts(t(20), t(20), t(20), s(1), s(1), s(1)).state
        assertEquals(PlayerTally("a", 180, 3), state.player("a"))
        assertEquals(PlayerTally("b", 3, 3), state.player("b"))
        assertEquals("A", state.sideToThrow)
    }

    // --- In Rule

    @Test
    fun straightInScoresFromTheFirstDart() {
        assertEquals(481, start(setup(inRule = InRule.Straight)).darts(s(20)).state.side("A").remaining)
    }

    @Test
    fun doubleInNotYetMet() {
        val state = start(setup(inRule = InRule.Double)).darts(s(20), t(19), d(16)).state
        assertEquals(469, state.side("A").remaining)
        assertEquals(true, state.side("A").isIn)
    }

    @Test
    fun doubleInMetByTheBullseye() {
        assertEquals(451, start(setup(inRule = InRule.Double)).darts(Dart.BULLSEYE).state.side("A").remaining)
    }

    @Test
    fun doubleInIsNotMetByATreble() {
        val state = start(setup(inRule = InRule.Double)).darts(t(20)).state
        assertEquals(501, state.side("A").remaining)
        assertEquals(false, state.side("A").isIn)
    }

    @Test
    fun masterInMetByATreble() {
        assertEquals(441, start(setup(inRule = InRule.Master)).darts(t(20)).state.side("A").remaining)
    }

    @Test
    fun masterInIsNotMetByASingle() {
        assertEquals(501, start(setup(inRule = InRule.Master)).darts(s(20), Dart.SINGLE_BULL).state.side("A").remaining)
    }

    @Test
    fun sideStaysInForTheRestOfTheLeg() {
        // A: D20 S20 S1 (440 left); B misses; A: S5 still scores.
        val state = start(setup(inRule = InRule.Double)).darts(d(20), s(20), s(1), miss, miss, miss, s(5)).state
        assertEquals(435, state.side("A").remaining)
    }

    @Test
    fun inRuleAppliesToEachSideSeparately() {
        val state = start(setup(inRule = InRule.Double)).darts(d(20), miss, miss, s(20), s(20), s(20)).state
        assertEquals(501, state.side("B").remaining)
        assertEquals(false, state.side("B").isIn)
    }

    // --- Bust (A gets to the wanted score in Leg 1; B throws Misses in between)

    private fun aOn(remaining: Int, outRule: OutRule): Match {
        // From 101: A scores (101 - remaining) in one Visit of three Darts, then B misses three.
        var toScore = 101 - remaining
        val visit = List(3) {
            val dart = when {
                toScore >= 60 -> t(20)
                toScore > 20 -> s(20)
                toScore > 0 -> s(toScore)
                else -> miss
            }
            toScore -= dart.points
            dart
        }
        check(toScore == 0) { "cannot reach $remaining in one Visit" }
        return start(setup(startScore = 101, outRule = outRule)).darts(*visit.toTypedArray(), miss, miss, miss)
    }

    @Test
    fun bustBelowZero() {
        val state = aOn(40, OutRule.Double).darts(s(20), t(20)).state
        assertEquals(40, state.side("A").remaining)
        assertEquals("B", state.sideToThrow)
        assertEquals(emptyList(), state.currentVisit)
    }

    @Test
    fun bustOnZeroWithoutADoubleUnderDoubleOut() {
        assertEquals(20, aOn(20, OutRule.Double).darts(s(20)).state.side("A").remaining)
    }

    @Test
    fun bustOnZeroWithoutDoubleOrTrebleUnderMasterOut() {
        assertEquals(20, aOn(20, OutRule.Master).darts(s(20)).state.side("A").remaining)
    }

    @Test
    fun leftOnOneUnderDoubleOut() {
        val state = aOn(41, OutRule.Double).darts(s(20), s(20)).state
        assertEquals(41, state.side("A").remaining)
        assertEquals("B", state.sideToThrow)
    }

    @Test
    fun leftOnOneUnderMasterOut() {
        assertEquals(41, aOn(41, OutRule.Master).darts(s(20), s(20)).state.side("A").remaining)
    }

    @Test
    fun straightOutAllowsLeavingOne() {
        val state = aOn(21, OutRule.Straight).darts(s(20)).state
        assertEquals(1, state.side("A").remaining)
        assertEquals("A", state.sideToThrow)
    }

    @Test
    fun straightOutBustsOnlyBelowZero() {
        assertEquals(21, aOn(21, OutRule.Straight).darts(t(20)).state.side("A").remaining)
    }

    @Test
    fun bustUndoesGettingIn() {
        // 101 Double In: A D20 gets in (61 left), T20 leaves 1 and busts; B misses; A S20 must not score.
        val doubleIn = setup(startScore = 101, inRule = InRule.Double, outRule = OutRule.Double)
        val afterBust = start(doubleIn).darts(d(20), t(20)).state
        assertEquals(101, afterBust.side("A").remaining)
        assertEquals(false, afterBust.side("A").isIn)
        val nextVisit = start(doubleIn).darts(d(20), t(20), miss, miss, miss, s(20)).state
        assertEquals(101, nextVisit.side("A").remaining)
        assertEquals(false, nextVisit.side("A").isIn)
    }

    @Test
    fun bustKeepsASideInThatWasInBeforeTheVisit() {
        // A gets in during Visit 1 (D20 S20 S1: 40 left); B misses; A S20 T20 busts; A stays in.
        val doubleIn = setup(startScore = 101, inRule = InRule.Double, outRule = OutRule.Double)
        val state = start(doubleIn).darts(d(20), s(20), s(1), miss, miss, miss, s(20), t(20)).state
        assertEquals(40, state.side("A").remaining)
        assertEquals(true, state.side("A").isIn)
    }

    @Test
    fun bustIgnoresTheDartsThrownBeforeItInTheVisit() {
        // From 60: S20 (40 left), then T20 busts; the score returns to 60, not 40.
        val state = aOn(60, OutRule.Double).darts(s(20), t(20)).state
        assertEquals(60, state.side("A").remaining)
        assertNull(state.winner)
    }
}
