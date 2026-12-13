package scoremate.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** The Side to throw sees its route ("checkout-routes" spec). */
class CheckoutRouteStateTest {
    /** 501: A scores 180 and 151 while B misses, so A is on 170 with three Darts. */
    private fun aOn170() = start().darts(t(20), t(20), t(20), miss, miss, miss, t(20), t(17), d(20), miss, miss, miss)

    @Test
    fun routeBeforeTheVisit() {
        val state = aOn170().state
        assertEquals(170, state.side("A").remaining)
        assertEquals(listOf(t(20), t(20), Dart.BULLSEYE), state.checkoutRoute)
    }

    @Test
    fun routeUpdatesWithinAVisit() {
        val state = aOn170().darts(t(20)).state
        assertEquals(110, state.side("A").remaining)
        assertEquals(listOf(t(20), Dart.BULLSEYE), state.checkoutRoute)
    }

    @Test
    fun noRouteWhenTheDartsLeftAreNotEnough() {
        // 170 with two Darts left after a Miss.
        assertNull(aOn170().darts(miss).state.checkoutRoute)
    }

    @Test
    fun notInYet() {
        val state = start(setup(startScore = 101, inRule = InRule.Double, outRule = OutRule.Double)).state
        assertEquals(101, state.side("A").remaining)
        assertEquals(listOf(t(20), s(9), d(16)), CheckoutRoutes.route(OutRule.Double, 101, 3))
        assertNull(state.checkoutRoute)
    }

    @Test
    fun routeOnceIn() {
        // Double In: A gets in with D20 and is on 61 with two Darts left.
        val state = start(setup(startScore = 101, inRule = InRule.Double)).darts(d(20)).state
        assertEquals(61, state.side("A").remaining)
        assertEquals(listOf(t(15), d(8)), state.checkoutRoute)
    }

    @Test
    fun outOfRange() = assertNull(start().state.checkoutRoute)

    @Test
    fun routeFollowsTheOutRule() {
        val state = start(setup(startScore = 101, outRule = OutRule.Master)).darts(t(20), s(1), miss, miss, miss, miss).state
        assertEquals(40, state.side("A").remaining)
        assertEquals(listOf(d(20)), state.checkoutRoute)
        val straight = start(setup(startScore = 101, outRule = OutRule.Straight)).darts(t(20), s(20), s(4)).darts(miss, miss, miss).state
        assertEquals(17, straight.side("A").remaining)
        assertEquals(listOf(s(17)), straight.checkoutRoute)
    }

    @Test
    fun noRouteWhileAwaitingConfirmation() {
        val awaiting = start(setup(startScore = 101, legsToWin = 1)).darts(t(20), s(1), miss, miss, miss, miss, s(20), d(10)).state
        assertEquals(Phase.AwaitingConfirmation, awaiting.phase)
        assertNull(awaiting.checkoutRoute)
    }

    @Test
    fun noRouteWhenAbandoned() {
        val match = aOn170()
        assertEquals(listOf(t(20), t(20), Dart.BULLSEYE), match.state.checkoutRoute)
        assertNull(match.play(abandon).state.checkoutRoute)
    }

    @Test
    fun noRouteWhenFinished() {
        val finished = start(setup(startScore = 101, legsToWin = 1)).darts(t(20), s(1), miss, miss, miss, miss, s(20), d(10)).play(confirm).state
        assertNull(finished.checkoutRoute)
    }
}
