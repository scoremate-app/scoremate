package scoremate.app

import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import scoremate.app.TestApp.Companion.SHORT
import scoremate.app.TestApp.Companion.SHORT_FIRST_TO_3
import scoremate.app.TestApp.Companion.tapOn
import scoremate.app.match.MatchUiState
import scoremate.app.match.MatchViewModel
import scoremate.app.match.Moment
import scoremate.core.Dart
import scoremate.core.InputMethod
import scoremate.core.Intent
import scoremate.core.Phase
import scoremate.core.Ring

/** The Keypad and the switch between the inputs, as far as the view model decides them. */
class KeypadInputTest {
    private var app = TestApp()

    @AfterTest
    fun close() = app.close()

    private val t20 = Dart.treble(20)

    private fun keypadMatch(id: String = app.start()) = MatchViewModel(app.graph, id).also {
        if (it.state.value.input == InputMethod.Board) it.switchInput()
    }

    private val MatchViewModel.darts get() = state.value.visit.darts

    private fun throwsOf(id: String) = app.graph.matches.load(id)!!.match.effectiveThrows

    // --- keypad-input: A key enters a Dart

    @Test
    fun single() {
        val id = app.start()
        val vm = keypadMatch(id)
        vm.tapNumber(20)
        assertEquals(listOf(Dart.single(20)), vm.darts)
        val stored = throwsOf(id).single()
        assertEquals(InputMethod.Keypad, stored.input)
        assertNull(stored.position)
    }

    @Test
    fun treble() {
        val vm = keypadMatch()
        vm.chooseRing(Ring.Treble)
        vm.tapNumber(19)
        assertEquals(listOf(Dart.treble(19)), vm.darts)
    }

    @Test
    fun keysWithoutARing() {
        val vm = keypadMatch()
        for (dart in listOf(Dart.SINGLE_BULL, Dart.BULLSEYE, Dart.MISS)) {
            vm.chooseRing(Ring.Treble)
            vm.tapKey(dart)
            assertEquals(Ring.Single, vm.ring.value, "after $dart")
        }
        assertEquals(listOf(Dart.SINGLE_BULL, Dart.BULLSEYE, Dart.MISS), vm.darts)
        assertEquals(75, vm.state.value.visit.total)
    }

    @Test
    fun noDotOnTheBoard() {
        val vm = keypadMatch()
        vm.tapNumber(20)
        vm.switchInput()
        assertEquals(InputMethod.Board, vm.state.value.input)
        assertEquals(listOf(Dart.single(20)), vm.darts)
        assertEquals(emptyList(), vm.state.value.marks)
    }

    // --- keypad-input: The ring falls back to Single

    @Test
    fun afterATreble() {
        app.close()
        app = TestApp(slow = true)
        val id = app.start()
        val vm = MatchViewModel(app.graph, id)
        app.finishSaving()
        vm.switchInput()
        // Nothing is saved before all three taps are done.
        vm.chooseRing(Ring.Treble)
        vm.tapNumber(20)
        assertEquals(Ring.Single, vm.ring.value)
        vm.tapNumber(20)
        assertEquals(emptyList(), vm.darts)
        app.finishSaving()
        assertEquals(listOf(t20, Dart.single(20)), vm.darts)
        assertEquals(listOf(t20, Dart.single(20)), throwsOf(id).map { it.dart })
    }

    @Test
    fun aRingChosenWhileADartIsSavedStays() {
        app.close()
        app = TestApp(slow = true)
        val vm = MatchViewModel(app.graph, app.start())
        app.finishSaving()
        vm.switchInput()
        vm.tapNumber(20)
        vm.chooseRing(Ring.Double)
        app.finishSaving()
        assertEquals(listOf(Dart.single(20)), vm.darts)
        assertEquals(Ring.Double, vm.ring.value)
    }

    @Test
    fun afterUndo() {
        val vm = keypadMatch()
        vm.tapNumber(20)
        vm.tapNumber(19)
        vm.chooseRing(Ring.Double)
        vm.undo()
        assertEquals(listOf(Dart.single(20)), vm.darts)
        assertEquals(Ring.Single, vm.ring.value)
    }

    @Test
    fun tappingTheChosenRingKeepsIt() {
        val vm = keypadMatch()
        vm.chooseRing(Ring.Double)
        vm.chooseRing(Ring.Double)
        assertEquals(Ring.Double, vm.ring.value)
    }

    @Test
    fun afterSwitchingTheInput() {
        val vm = keypadMatch()
        vm.chooseRing(Ring.Treble)
        vm.switchInput()
        vm.switchInput()
        assertEquals(InputMethod.Keypad, vm.state.value.input)
        assertEquals(Ring.Single, vm.ring.value)
    }

    // --- keypad-input: One haptic per Dart on the Keypad

    @Test
    fun aRingGivesNoFeedbackAndItsDartOne() {
        val vm = keypadMatch()
        vm.chooseRing(Ring.Treble)
        assertNull(vm.state.value.feedback)
        vm.tapNumber(20)
        val feedback = assertNotNull(vm.state.value.feedback)
        assertNull(feedback.moment)
        // A ring chosen before the screen has played the tick does not take it away.
        vm.chooseRing(Ring.Double)
        assertEquals(feedback, vm.state.value.feedback)
    }

    @Test
    fun dartNotSaved() {
        val vm = keypadMatch()
        vm.tapNumber(20)
        vm.feedbackPlayed()
        val before = vm.state.value
        app.driver.close()
        vm.chooseRing(Ring.Treble)
        vm.tapNumber(20)
        assertEquals(before.copy(notSaved = true), vm.state.value)
        assertEquals(Ring.Single, vm.ring.value)
    }

    // --- moments: Moments never block input

    @Test
    fun choosingARingDuringAMoment() {
        val vm = keypadMatch(app.start(format = SHORT_FIRST_TO_3))
        vm.chooseRing(Ring.Treble)
        vm.tapNumber(17)
        vm.tapKey(Dart.BULLSEYE)
        assertEquals(Moment.LegWon, vm.state.value.feedback?.moment)
        vm.feedbackPlayed()
        vm.chooseRing(Ring.Double)
        assertNull(vm.state.value.feedback)
        assertEquals(Ring.Double, vm.ring.value)
    }

    @Test
    fun oneEightyWithTheKeypad() {
        val vm = keypadMatch()
        repeat(3) {
            vm.chooseRing(Ring.Treble)
            vm.tapNumber(20)
        }
        assertEquals(Moment.OneEighty, vm.state.value.feedback?.moment)
    }

    // --- match-screen: Switching between Board and Keypad input

    @Test
    fun switchingMidVisit() {
        val vm = MatchViewModel(app.graph, app.start())
        vm.tap(tapOn(t20))
        vm.tap(tapOn(Dart.single(5)))
        val before = vm.state.value
        vm.switchInput()
        assertEquals(before.copy(input = InputMethod.Keypad), vm.state.value)
        vm.tapNumber(1)
        assertEquals(listOf(t20, Dart.single(5), Dart.single(1)), vm.state.value.sides[0].visit.darts)
        assertEquals(listOf(false, true), vm.state.value.sides.map { it.active })
    }

    @Test
    fun undoAcrossTheSwitch() {
        val vm = MatchViewModel(app.graph, app.start())
        vm.tap(tapOn(t20))
        vm.switchInput()
        vm.tapNumber(5)
        vm.undo()
        assertEquals(listOf(t20), vm.darts)
        vm.undo()
        assertEquals(emptyList(), vm.darts)
        assertEquals(InputMethod.Keypad, vm.state.value.input)
    }

    @Test
    fun backToTheBoard() {
        val vm = MatchViewModel(app.graph, app.start())
        val first = tapOn(t20)
        vm.tap(first)
        vm.switchInput()
        vm.tapNumber(5)
        vm.switchInput()
        assertEquals(listOf(t20, Dart.single(5)), vm.darts)
        assertEquals(listOf(first.position), vm.state.value.marks.map { it.position })
    }

    @Test
    fun theKeypadTakesNoDartWhileTheDialogIsOpen() {
        val vm = keypadMatch(app.start(format = SHORT))
        vm.chooseRing(Ring.Treble)
        vm.tapNumber(17)
        vm.tapKey(Dart.BULLSEYE)
        val dialog = vm.state.value
        assertEquals(PlayerName.Given("Paul"), dialog.pendingWinner)
        vm.chooseRing(Ring.Treble)
        vm.tapNumber(1)
        assertEquals(dialog, vm.state.value)
        assertEquals(Phase.AwaitingConfirmation, vm.state.value.phase)
        assertEquals(Ring.Single, vm.ring.value)
    }

    // --- match-storage: The input method is remembered

    @Test
    fun firstStart() = assertEquals(InputMethod.Board, MatchViewModel(app.graph, app.start()).state.value.input)

    @Test
    fun resumedMatch() {
        val first = app.start()
        val tap = tapOn(t20)
        MatchViewModel(app.graph, first).tap(tap)
        keypadMatch(app.start())
        val resumed = MatchViewModel(app.graph, first)
        assertEquals(InputMethod.Keypad, resumed.state.value.input)
        resumed.tapNumber(5)
        assertEquals(listOf(InputMethod.Board, InputMethod.Keypad), throwsOf(first).map { it.input })
        assertEquals(listOf(tap.position, null), throwsOf(first).map { it.position })
    }

    @Test
    fun switchedWithoutThrowing() {
        val id = app.start()
        MatchViewModel(app.graph, id).switchInput()
        assertEquals(InputMethod.Keypad, MatchViewModel(app.graph, id).state.value.input)
        assertEquals(emptyList(), app.graph.matches.load(id)!!.match.intents.filterIsInstance<Intent.ThrowDart>())
    }

    @Test
    fun theBoardIsNeverShownBeforeARememberedKeypad() {
        app.close()
        app = TestApp(slow = true)
        app.graph.settings.setInputMethod(InputMethod.Keypad)
        val vm = MatchViewModel(app.graph, app.start())
        val seen = mutableListOf<MatchUiState>()
        val scope = CoroutineScope(Dispatchers.Main)
        scope.launch { vm.state.collect { seen += it } }
        app.finishSaving()
        vm.tapNumber(20)
        app.finishSaving()
        scope.cancel()
        assertFalse(seen.first().loaded)
        val shown = seen.filter { it.loaded }
        assertEquals(2, shown.size)
        assertTrue(shown.all { it.input == InputMethod.Keypad })
    }

    @Test
    fun quickSwitchesRememberTheLast() {
        app.close()
        app = TestApp(slow = true)
        val id = app.start()
        val vm = MatchViewModel(app.graph, id)
        app.finishSaving()
        repeat(3) { vm.switchInput() }
        app.finishSaving()
        assertEquals(InputMethod.Keypad, vm.state.value.input)
        assertEquals(InputMethod.Keypad, app.graph.settings.inputMethod())
    }

    @Test
    fun aChoiceThatCannotBeSavedHoldsForThisScreen() {
        val vm = MatchViewModel(app.graph, app.start())
        val before = vm.state.value
        app.driver.close()
        vm.switchInput()
        assertEquals(before.copy(input = InputMethod.Keypad), vm.state.value)
    }
}
