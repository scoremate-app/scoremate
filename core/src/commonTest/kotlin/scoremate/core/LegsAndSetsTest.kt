package scoremate.core

import kotlin.test.Test
import kotlin.test.assertEquals

/** Checkout, Legs, Sets and the Throwing order ("x01-match" spec). */
class LegsAndSetsTest {
    /** 101 Double Out: the Starter checks out in two Visits (T20 S1 miss, then S20 D10); the other Side misses. */
    private fun Match.starterWinsLeg(): Match = darts(t(20), s(1), miss, miss, miss, miss, s(20), d(10))

    private val bo101 = setup(startScore = 101, legsToWin = 3)

    @Test
    fun doubleOutCheckoutOnTheBullseye() {
        // A: T17 = 51 → 50 left; B misses; A hits the Bullseye.
        val state = start(bo101).darts(t(17), miss, miss, miss, miss, miss, Dart.BULLSEYE).state
        assertEquals(1, state.side("A").legsWon)
        assertEquals(2, state.legNumber)
    }

    @Test
    fun masterOutCheckoutOnATreble() {
        // A: S20 S20 S4 = 44 → 57 left; B misses; A hits T19.
        val state = start(setup(startScore = 101, outRule = OutRule.Master)).darts(s(20), s(20), s(4), miss, miss, miss, t(19)).state
        assertEquals(1, state.side("A").legsWon)
    }

    @Test
    fun straightOutCheckoutOnASingle() {
        val state = start(setup(startScore = 101, outRule = OutRule.Straight)).darts(t(20), s(20), s(1), miss, miss, miss, s(20)).state
        assertEquals(1, state.side("A").legsWon)
    }

    @Test
    fun legWonMatchContinues() {
        val state = start(bo101).starterWinsLeg().state
        assertEquals(Phase.InProgress, state.phase)
        assertEquals(1, state.side("A").legsWon)
        assertEquals(2, state.legNumber)
        assertEquals(listOf(101, 101), state.sides.map { it.remaining })
        assertEquals(emptyList(), state.currentVisit)
    }

    @Test
    fun newLegResetsTheInRule() {
        // Leg 1, Double In: A D20 S20 miss (41 left); B misses; A S20 S1 D10 checks out.
        // Leg 2: B starts with a Single 20, which does not get B in.
        val doubleIn = setup(startScore = 101, inRule = InRule.Double)
        val state = start(doubleIn).darts(d(20), s(20), miss, miss, miss, miss, s(20), s(1), d(10), s(20)).state
        assertEquals(2, state.legNumber)
        assertEquals(101, state.side("B").remaining)
        assertEquals(false, state.side("B").isIn)
        assertEquals(false, state.side("A").isIn)
    }

    @Test
    fun secondLegIsStartedByTheOtherSide() {
        val state = start(bo101).starterWinsLeg().state
        assertEquals("B", state.legStarter)
        assertEquals("B", state.sideToThrow)
    }

    @Test
    fun throwingOrderKeepsAlternating() {
        val afterTwo = start(bo101).starterWinsLeg().starterWinsLeg().state
        assertEquals("A", afterTwo.legStarter)
        assertEquals(1, afterTwo.side("A").legsWon)
        assertEquals(1, afterTwo.side("B").legsWon)
        assertEquals(3, afterTwo.legNumber)
    }

    @Test
    fun setWon() {
        // 2 Sets to win, 3 Legs per Set. Starters alternate A, B, A, B, A: A wins Legs 1, 3, 5.
        val sets = setup(startScore = 101, legsToWin = 3, setsToWin = 2)
        var match = start(sets)
        repeat(5) { match = match.starterWinsLeg() }
        val state = match.state
        assertEquals(1, state.side("A").setsWon)
        assertEquals(0, state.side("B").setsWon)
        assertEquals(2, state.setNumber)
        assertEquals(1, state.legNumber)
        assertEquals(listOf(0, 0), state.sides.map { it.legsWon })
    }

    @Test
    fun throwingOrderRotatesAcrossTheSetBoundary() {
        // Set 1 has 5 Legs (A started the last one), so B starts the first Leg of Set 2.
        val sets = setup(startScore = 101, legsToWin = 3, setsToWin = 2)
        var match = start(sets)
        repeat(5) { match = match.starterWinsLeg() }
        assertEquals("B", match.state.legStarter)
        assertEquals("B", match.state.sideToThrow)
    }

    @Test
    fun matchWithoutSetsIsWonAtLegsToWin() {
        val state = start(setup(startScore = 101, legsToWin = 1)).starterWinsLeg().state
        assertEquals(Phase.AwaitingConfirmation, state.phase)
        assertEquals(1, state.side("A").legsWon)
    }

    @Test
    fun matchWithSetsIsWonAtSetsToWin() {
        // 1 Leg per Set, 2 Sets to win. Set 1: A starts and wins. Set 2: B starts, misses, A wins.
        val sets = setup(startScore = 101, legsToWin = 1, setsToWin = 2)
        val state = start(sets).starterWinsLeg()
            .darts(miss, miss, miss, t(20), s(1), miss, miss, miss, miss, s(20), d(10)).state
        assertEquals(Phase.AwaitingConfirmation, state.phase)
        assertEquals(2, state.side("A").setsWon)
        assertEquals(2, state.setNumber)
    }
}
