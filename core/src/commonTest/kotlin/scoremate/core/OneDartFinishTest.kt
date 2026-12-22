package scoremate.core

import kotlin.test.Test
import kotlin.test.assertEquals

/** The scores one Dart can finish (match-statistics, "Scores one Dart can finish"). */
class OneDartFinishTest {
    /** The 62 Darts of the board that score: every Single, Double and Treble, and both Bulls. */
    private val scoringDarts: List<Dart> =
        (1..20).flatMap { listOf(Dart.single(it), Dart.double(it), Dart.treble(it)) } + Dart.SINGLE_BULL + Dart.BULLSEYE

    @Test
    fun thereAre62ScoringDarts() {
        assertEquals(62, scoringDarts.size)
    }

    @Test
    fun eachListIsExactlyTheScoresSomeDartFinishes() {
        for (rule in OutRule.entries) {
            val byTheBoard = (1..60).filter { score -> scoringDarts.any { it.points == score && rule.isMetBy(it) } }.toSet()
            for (score in 0..200) {
                assertEquals(score in byTheBoard, rule.isFinishableWithOneDart(score), "$rule Out, score $score")
            }
        }
    }

    @Test
    fun theListsOfTheSpec() {
        val double = (2..40 step 2).toSet() + 50
        assertEquals(double, (0..200).filter(OutRule.Double::isFinishableWithOneDart).toSet())
        assertEquals(double + (3..60 step 3), (0..200).filter(OutRule.Master::isFinishableWithOneDart).toSet())
        assertEquals(
            (1..20).toSet() + (2..40 step 2) + (3..60 step 3) + 25 + 50,
            (0..200).filter(OutRule.Straight::isFinishableWithOneDart).toSet(),
        )
    }

    @Test
    fun singleBull() {
        // Master Out: the Single Bull does not finish. Straight Out: it does.
        assertEquals(false, OutRule.Master.isFinishableWithOneDart(25))
        assertEquals(true, OutRule.Straight.isFinishableWithOneDart(25))
    }
}
