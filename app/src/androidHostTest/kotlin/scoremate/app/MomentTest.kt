package scoremate.app

import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import scoremate.app.TestApp.Companion.SHORT
import scoremate.app.TestApp.Companion.SHORT_FIRST_TO_3
import scoremate.app.TestApp.Companion.tapOn
import scoremate.app.match.MatchViewModel
import scoremate.app.match.Moment
import scoremate.core.Dart
import scoremate.core.InRule
import scoremate.core.OutRule
import scoremate.core.Phase
import scoremate.store.Format

/** moments spec: what triggers a Moment, and that opening a Match plays nothing. */
class MomentTest {
    private val app = TestApp()
    private val t20 = Dart.treble(20)

    @AfterTest
    fun close() = app.close()

    private fun match(format: Format = Format.DEFAULT) = MatchViewModel(app.graph, app.start(format = format))

    private fun MatchViewModel.throwDarts(vararg darts: Dart) = darts.forEach { tap(tapOn(it)) }

    private val MatchViewModel.feedback get() = state.value.feedback

    @Test
    fun anOrdinaryDartGivesATick() {
        val vm = match()
        vm.throwDarts(Dart.single(20))
        val first = assertNotNull(vm.feedback)
        assertNull(first.moment)
        vm.throwDarts(Dart.single(20))
        assertNotEquals(first.number, vm.feedback!!.number)
        vm.throwDarts(Dart.single(20))
        assertNull(vm.feedback!!.moment, "an ordinary Visit's end")
    }

    @Test
    fun oneEighty() {
        val vm = match()
        vm.throwDarts(t20, t20)
        assertNull(vm.feedback!!.moment)
        vm.throwDarts(t20)
        assertEquals(Moment.OneEighty, vm.feedback!!.moment)
    }

    @Test
    fun threeTreble20WithoutBeingIn() {
        val vm = match(Format(501, 3, null, InRule.Double, OutRule.Double))
        vm.throwDarts(t20, t20, t20)
        assertNull(vm.feedback!!.moment)
    }

    @Test
    fun bust() {
        val vm = match(SHORT)
        vm.throwDarts(t20, t20)
        assertEquals(Moment.Bust, vm.feedback!!.moment)
    }

    @Test
    fun legWon() {
        val vm = match(SHORT_FIRST_TO_3)
        vm.throwDarts(Dart.treble(17), Dart.BULLSEYE)
        assertEquals(Moment.LegWon, vm.feedback!!.moment)
    }

    @Test
    fun checkoutWith180() {
        // 301: 121 in the first Visit leaves 180.
        val vm = match(Format(301, 3, null, InRule.Straight, OutRule.Master))
        vm.throwDarts(t20, t20, Dart.single(1), Dart.MISS, Dart.MISS, Dart.MISS)
        assertEquals(180, vm.state.value.sides[0].remaining)
        vm.throwDarts(t20, t20, t20)
        assertEquals(1, vm.state.value.sides[0].legsWon)
        assertEquals(Moment.LegWon, vm.feedback!!.moment)
    }

    @Test
    fun setWon() {
        val vm = match(Format(101, 1, 2, InRule.Straight, OutRule.Double))
        vm.throwDarts(Dart.treble(17), Dart.BULLSEYE)
        assertEquals(1, vm.state.value.sides[0].setsWon)
        assertEquals(Moment.LegWon, vm.feedback!!.moment)
    }

    @Test
    fun matchWinningDart() {
        val vm = match(SHORT)
        vm.throwDarts(Dart.treble(17), Dart.BULLSEYE)
        assertEquals(Phase.AwaitingConfirmation, vm.state.value.phase)
        assertNull(vm.feedback!!.moment)
        vm.confirm()
        assertEquals(Moment.MatchWon, vm.feedback!!.moment)
    }

    @Test
    fun resumingAfterABust() {
        val id = app.start(format = SHORT)
        MatchViewModel(app.graph, id).throwDarts(t20, t20)
        assertNull(MatchViewModel(app.graph, id).feedback)
    }

    @Test
    fun undoPlaysNothingAndTheSameDartPlaysAgain() {
        val vm = match(SHORT)
        vm.throwDarts(t20, t20)
        val first = vm.feedback!!
        vm.undo()
        assertNull(vm.feedback)
        vm.throwDarts(t20)
        assertEquals(Moment.Bust, vm.feedback!!.moment)
        assertNotEquals(first.number, vm.feedback!!.number)
    }

    @Test
    fun playedOnlyOnce() {
        val vm = match(SHORT)
        vm.throwDarts(t20, t20)
        val before = vm.feedback!!
        vm.feedbackPlayed()
        assertEquals(before.copy(played = true), vm.feedback)
        vm.undo()
        vm.throwDarts(t20)
        assertTrue(!vm.feedback!!.played)
    }

    @Test
    fun openingAFinishedMatchPlaysNothing() {
        val id = app.start(format = SHORT)
        MatchViewModel(app.graph, id).apply {
            throwDarts(Dart.treble(17), Dart.BULLSEYE)
            confirm()
        }
        val reopened = MatchViewModel(app.graph, id).state.value
        assertEquals(Phase.Finished, reopened.phase)
        assertNull(reopened.feedback)
    }
}
