package scoremate.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The fixed list of Checkout routes ("checkout-routes" spec). */
class CheckoutRoutesTest {
    // --- The tables parse

    @Test
    fun allThreeTablesParse() {
        for ((outRule, table) in CheckoutRoutes.TABLES) {
            val routes = CheckoutRoutes.parseTable(table)
            assertEquals(routes.size, CheckoutRoutes.all.keys.count { it.outRule == outRule }, "$outRule")
        }
        assertEquals(setOf(OutRule.Double, OutRule.Master, OutRule.Straight), CheckoutRoutes.TABLES.keys)
    }

    @Test
    fun theParserAcceptsOnlyTheListsNotation() {
        assertEquals(
            mapOf((60 to 3) to listOf(s(20), d(20)), (50 to 3) to listOf(Dart.SINGLE_BULL, s(5), d(10)), (50 to 1) to listOf(Dart.BULLSEYE)),
            CheckoutRoutes.parseTable("| 60 | 20 D20 | – | – |\n| 50 | 25 5 D10 | – | Bullseye |"),
        )
        for (row in listOf(
            "| 60 | S20 D20 | – | – |",
            "| 60 | 20 D20 | - | – |",
            "| 75 | D25 25 | – | – |",
            "| 63 | T21 | – | – |",
            "| 60 | 20  D20 | – | – |",
            "| 60 | 20 D20 | – |",
            "| 060 | 20 D20 | – | – |",
            "| 40 | DB | – | – |",
        )) {
            assertFailsWith<IllegalStateException>(row) { CheckoutRoutes.parseTable(row) }
        }
        assertFailsWith<IllegalStateException> { CheckoutRoutes.parseTable("| 40 | D20 | – | – |\n| 40 | D20 | – | – |") }
    }

    // --- Every route keeps the rules

    /** Every Dart a route may use: no Miss. */
    private val boardDarts = listOf(Dart.SINGLE_BULL, Dart.BULLSEYE) + (1..20).flatMap { listOf(s(it), d(it), t(it)) }

    /** Whether [score] can be finished under [outRule] with at most [darts] Darts, without busting on the way. */
    private fun canFinish(outRule: OutRule, score: Int, darts: Int): Boolean = darts > 0 && boardDarts.any { dart ->
        val left = score - dart.points
        (left == 0 && outRule.isMetBy(dart)) || (left > 0 && !outRule.isUnfinishable(left) && canFinish(outRule, left, darts - 1))
    }

    @Test
    fun everyRouteFinishesItsScore() {
        for ((key, route) in CheckoutRoutes.all) {
            val label = "$key: $route"
            assertTrue(route.isNotEmpty() && route.size <= key.dartsLeft, label)
            assertTrue(route.none { it.isMiss } && route.all { it.rejection == null }, label)
            assertEquals(key.remaining, route.sumOf { it.points }, label)
            assertTrue(key.outRule.isMetBy(route.last()), label)
            // No Dart before the last may leave a score that busts.
            var left = key.remaining
            for (dart in route.dropLast(1)) {
                left -= dart.points
                assertFalse(key.outRule.isUnfinishable(left), label)
            }
        }
    }

    @Test
    fun everyScoreWithoutARouteCannotBeFinished() {
        for (outRule in OutRule.entries) {
            for (score in 1..200) {
                for (dartsLeft in 1..3) {
                    val route = CheckoutRoutes.route(outRule, score, dartsLeft)
                    assertEquals(canFinish(outRule, score, dartsLeft), route != null, "$outRule $score with $dartsLeft: $route")
                }
            }
        }
    }

    @Test
    fun everyRouteContinuesAfterItsFirstDart() {
        for ((key, route) in CheckoutRoutes.all) {
            if (route.size < 2) continue
            val rest = CheckoutRoutes.route(key.outRule, key.remaining - route.first().points, key.dartsLeft - 1)
            assertEquals(route.drop(1), rest, "$key: $route")
        }
    }

    // --- One fixed list of routes

    @Test
    fun theClassicMaximum() = assertEquals(listOf(t(20), t(20), Dart.BULLSEYE), CheckoutRoutes.route(OutRule.Double, 170, 3))

    @Test
    fun masterOutMaximum() = assertEquals(listOf(t(20), t(20), t(20)), CheckoutRoutes.route(OutRule.Master, 180, 3))

    @Test
    fun fewerDartsLeftChangesTheRoute() {
        assertEquals(listOf(t(20), s(9), d(16)), CheckoutRoutes.route(OutRule.Double, 101, 3))
        assertEquals(listOf(t(17), Dart.BULLSEYE), CheckoutRoutes.route(OutRule.Double, 101, 2))
    }

    @Test
    fun oneDartOn50() = assertEquals(listOf(Dart.BULLSEYE), CheckoutRoutes.route(OutRule.Double, 50, 1))

    // --- No jumps within a Visit

    @Test
    fun routeContinuesAfterThePlannedDart() {
        assertEquals(listOf(t(20), t(17), d(8)), CheckoutRoutes.route(OutRule.Double, 127, 3))
        assertEquals(listOf(t(17), d(8)), CheckoutRoutes.route(OutRule.Double, 67, 2))
    }

    // --- No route when the score cannot be finished

    @Test
    fun bogeyNumber() = assertNull(CheckoutRoutes.route(OutRule.Double, 169, 3))

    @Test
    fun notEnoughDarts() = assertNull(CheckoutRoutes.route(OutRule.Double, 170, 2))

    @Test
    fun outsideTheList() {
        assertNull(CheckoutRoutes.route(OutRule.Master, 181, 3))
        assertNull(CheckoutRoutes.route(OutRule.Double, 40, 0))
        assertNull(CheckoutRoutes.route(OutRule.Double, 40, 4))
        assertNull(CheckoutRoutes.route(OutRule.Double, 1, 3))
    }
}
