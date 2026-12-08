package scoremate.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class MatchSetupTest {
    private fun rejections(setup: MatchSetup) = assertIs<StartResult.Rejected>(Match.start(setup)).reasons

    @Test
    fun valid501DoubleOut() {
        val state = start(setup(startScore = 501, legsToWin = 3, inRule = InRule.Straight, outRule = OutRule.Double)).state
        assertEquals(Phase.InProgress, state.phase)
        assertEquals(listOf(501, 501), state.sides.map { it.remaining })
        assertEquals("A", state.sideToThrow)
        assertEquals("A", state.legStarter)
        assertEquals(1, state.legNumber)
        assertEquals(null, state.setNumber)
    }

    @Test
    fun allStartScoresFrom101To1001() {
        for (score in listOf(101, 201, 301, 401, 501, 601, 701, 801, 901, 1001)) start(setup(startScore = score))
    }

    @Test
    fun invalidStartScore() {
        for (score in listOf(500, 0, 1101, 1, 170)) {
            assertEquals(listOf(RejectionReason.InvalidStartScore), rejections(setup(startScore = score)))
        }
    }

    @Test
    fun invalidLegsToWin() = assertEquals(listOf(RejectionReason.InvalidLegsToWin), rejections(setup(legsToWin = 0)))

    @Test
    fun invalidSetsToWin() = assertEquals(listOf(RejectionReason.InvalidSetsToWin), rejections(setup(setsToWin = 0)))

    @Test
    fun samePlayerOnBothSides() {
        val setup = setup().copy(sides = listOf(Side("A", "p"), Side("B", "p")))
        assertEquals(listOf(RejectionReason.DuplicatePlayer), rejections(setup))
    }

    @Test
    fun notExactlyTwoSides() {
        val one = setup().copy(sides = listOf(Side("A", "a")))
        val three = setup().copy(sides = listOf(Side("A", "a"), Side("B", "b"), Side("C", "c")))
        val sameId = setup().copy(sides = listOf(Side("A", "a"), Side("A", "b")))
        for (s in listOf(one, three, sameId)) assertEquals(listOf(RejectionReason.InvalidSides), rejections(s))
    }

    @Test
    fun starterMustBeASide() = assertEquals(listOf(RejectionReason.InvalidStarter), rejections(setup(starter = "C")))

    @Test
    fun everyBrokenRuleIsNamed() {
        val reasons = rejections(setup(startScore = 7, legsToWin = 0, setsToWin = 0, starter = "X"))
        assertEquals(
            listOf(
                RejectionReason.InvalidStartScore,
                RejectionReason.InvalidLegsToWin,
                RejectionReason.InvalidSetsToWin,
                RejectionReason.InvalidStarter,
            ),
            reasons,
        )
    }
}
