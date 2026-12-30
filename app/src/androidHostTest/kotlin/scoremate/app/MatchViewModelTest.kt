package scoremate.app

import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import scoremate.app.TestApp.Companion.SHORT
import scoremate.app.TestApp.Companion.SHORT_FIRST_TO_3
import scoremate.app.TestApp.Companion.tapOn
import scoremate.app.figures.Figure
import scoremate.app.figures.FigureValue
import scoremate.app.match.MatchViewModel
import scoremate.app.match.Summary
import scoremate.app.match.VisitRow
import scoremate.core.CheckoutVisit
import scoremate.core.Dart
import scoremate.core.InRule
import scoremate.core.Language
import scoremate.core.OutRule
import scoremate.core.Phase
import scoremate.core.PlayerFigures
import scoremate.core.format
import scoremate.store.Format
import scoremate.store.StarterFoundBy

/** match-screen spec, up to the summary and the Rematch. */
class MatchViewModelTest {
    private val app = TestApp()

    @AfterTest
    fun close() = app.close()

    private fun MatchViewModel.throwDarts(vararg darts: Dart) = darts.forEach { tap(tapOn(it)) }

    @Test
    fun turnPasses() {
        val vm = MatchViewModel(app.graph, app.start())
        assertEquals(listOf(true, false), vm.state.value.sides.map { it.active })
        vm.throwDarts(Dart.single(20), Dart.single(20), Dart.single(20))
        assertEquals(listOf(false, true), vm.state.value.sides.map { it.active })
        assertEquals(441, vm.state.value.sides[0].remaining)
    }

    @Test
    fun visitInProgress() {
        val vm = MatchViewModel(app.graph, app.start())
        vm.throwDarts(Dart.treble(20), Dart.single(5))
        val visit = vm.state.value.visit
        assertEquals(listOf(Dart.treble(20), Dart.single(5)), visit.darts)
        assertEquals(65, visit.total)
        assertFalse(visit.finished)
        assertEquals(2, vm.state.value.marks.size)
        assertTrue(vm.state.value.marks.none { it.dimmed })
    }

    @Test
    fun afterABust() {
        val vm = MatchViewModel(app.graph, app.start(format = SHORT))
        // 101: 60, then 57 would leave −16.
        vm.throwDarts(Dart.treble(20), Dart.treble(19))
        val s = vm.state.value
        assertEquals(listOf(Dart.treble(20), Dart.treble(19)), s.visit.darts)
        assertTrue(s.visit.finished)
        assertEquals(0, s.visit.total)
        assertTrue(s.visit.busted)
        assertTrue(s.marks.all { it.dimmed })
        assertEquals(listOf(false, true), s.sides.map { it.active })
    }

    @Test
    fun dotsOfAFinishedVisitGoAtTheNextDart() {
        val vm = MatchViewModel(app.graph, app.start())
        vm.throwDarts(Dart.single(20), Dart.single(20), Dart.single(20))
        assertEquals(3, vm.state.value.marks.count { it.dimmed })
        vm.throwDarts(Dart.single(1))
        assertEquals(1, vm.state.value.marks.size)
        assertFalse(vm.state.value.marks.single().dimmed)
    }

    @Test
    fun undoRemovesTheDot() {
        val vm = MatchViewModel(app.graph, app.start())
        vm.throwDarts(Dart.single(20), Dart.single(19))
        vm.undo()
        assertEquals(1, vm.state.value.marks.size)
        assertEquals(listOf(Dart.single(20)), vm.state.value.visit.darts)
    }

    @Test
    fun undoAcrossALeg() {
        val vm = MatchViewModel(app.graph, app.start(format = SHORT_FIRST_TO_3))
        vm.throwDarts(Dart.treble(17), Dart.BULLSEYE)
        assertEquals(1, vm.state.value.sides[0].legsWon)
        vm.undo()
        val s = vm.state.value
        assertEquals(0, s.sides[0].legsWon)
        assertEquals(listOf(true, false), s.sides.map { it.active })
        assertEquals(50, s.sides[0].remaining)
        assertEquals(listOf(Dart.treble(17)), s.visit.darts)
    }

    @Test
    fun nothingToUndo() {
        val vm = MatchViewModel(app.graph, app.start())
        assertFalse(vm.state.value.canUndo)
        vm.throwDarts(Dart.single(1))
        assertTrue(vm.state.value.canUndo)
    }

    @Test
    fun routeOn170() {
        val vm = MatchViewModel(app.graph, app.start(format = Format(301, 3, null, InRule.Straight, OutRule.Double)))
        vm.throwDarts(Dart.treble(20), Dart.treble(17), Dart.single(20), Dart.MISS, Dart.MISS, Dart.MISS)
        val paul = vm.state.value.sides[0]
        assertEquals(170, paul.remaining)
        assertEquals(listOf(Dart.treble(20), Dart.treble(20), Dart.BULLSEYE), paul.route)
        assertNull(vm.state.value.sides[1].route)
    }

    @Test
    fun notFinishable() {
        val vm = MatchViewModel(app.graph, app.start(format = Format(301, 3, null, InRule.Straight, OutRule.Double)))
        vm.throwDarts(Dart.treble(20), Dart.treble(20), Dart.treble(4), Dart.MISS, Dart.MISS, Dart.MISS)
        assertEquals(169, vm.state.value.sides[0].remaining)
        assertNull(vm.state.value.sides[0].route)
    }

    @Test
    fun legWon() {
        val vm = MatchViewModel(app.graph, app.start(format = SHORT_FIRST_TO_3))
        vm.throwDarts(Dart.treble(17), Dart.BULLSEYE)
        val s = vm.state.value
        assertEquals(Phase.InProgress, s.phase)
        assertNull(s.pendingWinner)
        assertEquals(listOf(1, 0), s.sides.map { it.legsWon })
        assertEquals(listOf(101, 101), s.sides.map { it.remaining })
        assertEquals(listOf(false, true), s.sides.map { it.active })
    }

    @Test
    fun confirm() {
        val vm = MatchViewModel(app.graph, app.start(format = SHORT))
        vm.throwDarts(Dart.treble(17), Dart.BULLSEYE)
        assertEquals(PlayerName.Given("Paul"), vm.state.value.pendingWinner)
        assertEquals(Phase.AwaitingConfirmation, vm.state.value.phase)
        vm.confirm()
        assertEquals(Phase.Finished, vm.state.value.phase)
        assertNotNull(vm.state.value.summary)
    }

    @Test
    fun theBoardTakesNoDartWhileTheDialogIsOpen() {
        val vm = MatchViewModel(app.graph, app.start(format = SHORT))
        vm.throwDarts(Dart.treble(17), Dart.BULLSEYE)
        vm.throwDarts(Dart.single(1))
        assertEquals(Phase.AwaitingConfirmation, vm.state.value.phase)
        assertEquals(2, vm.state.value.visit.darts.size)
    }

    @Test
    fun misTap() {
        val vm = MatchViewModel(app.graph, app.start(format = SHORT))
        vm.throwDarts(Dart.treble(17), Dart.BULLSEYE)
        vm.undo()
        val s = vm.state.value
        assertNull(s.pendingWinner)
        assertEquals(Phase.InProgress, s.phase)
        assertEquals(listOf(true, false), s.sides.map { it.active })
        assertEquals(50, s.sides[0].remaining)
    }

    @Test
    fun leavingWhileAwaitingConfirmation() {
        val id = app.start(format = SHORT)
        MatchViewModel(app.graph, id).throwDarts(Dart.treble(17), Dart.BULLSEYE)
        assertEquals(PlayerName.Given("Paul"), MatchViewModel(app.graph, id).state.value.pendingWinner)
    }

    @Test
    fun abandonConfirmed() {
        val id = app.start()
        val vm = MatchViewModel(app.graph, id)
        vm.throwDarts(Dart.single(20))
        vm.abandon()
        assertEquals(Phase.Abandoned, vm.state.value.phase)
        assertTrue(app.graph.matches.openMatches().none { it.id == id })
    }

    @Test
    fun backMidVisit() {
        val id = app.start()
        MatchViewModel(app.graph, id).throwDarts(Dart.treble(20))
        val resumed = MatchViewModel(app.graph, id).state.value
        assertEquals(listOf(Dart.treble(20)), resumed.visit.darts)
        assertEquals(listOf(true, false), resumed.sides.map { it.active })
        assertEquals(441, resumed.sides[0].remaining)
        assertEquals(1, resumed.marks.size)
    }

    @Test
    fun saveFails() {
        val vm = MatchViewModel(app.graph, app.start())
        vm.throwDarts(Dart.single(20))
        val before = vm.state.value
        app.driver.close()
        vm.throwDarts(Dart.single(19))
        val after = vm.state.value
        assertTrue(after.notSaved)
        assertEquals(before.copy(notSaved = true), after)
    }

    @Test
    fun aDartThatIsNotSavedGivesNoFeedback() {
        val vm = MatchViewModel(app.graph, app.start(format = SHORT))
        app.driver.close()
        // Two Trebles would bust from 101.
        vm.throwDarts(Dart.treble(20), Dart.treble(20))
        assertNull(vm.state.value.feedback)
    }

    @Test
    fun maxThrowsAfterPaul() {
        val vm = MatchViewModel(app.graph, app.start())
        vm.throwDarts(Dart.treble(20), Dart.single(20), Dart.single(20), Dart.single(20))
        val (paul, max) = vm.state.value.sides.map { it.visit }
        assertEquals(VisitRow(listOf(Dart.single(20)), finished = false, total = 20, busted = false), max)
        assertEquals(
            VisitRow(listOf(Dart.treble(20), Dart.single(20), Dart.single(20)), finished = true, total = 100, busted = false),
            paul,
        )
    }

    @Test
    fun cardsAfterABust() {
        val vm = MatchViewModel(app.graph, app.start(format = SHORT))
        vm.throwDarts(Dart.treble(20), Dart.treble(19))
        val (paul, max) = vm.state.value.sides.map { it.visit }
        assertEquals(VisitRow(listOf(Dart.treble(20), Dart.treble(19)), finished = true, total = 0, busted = true), paul)
        assertEquals(VisitRow.EMPTY, max)
    }

    @Test
    fun totalAndRemainingScoreOnTheCard() {
        val vm = MatchViewModel(app.graph, app.start())
        vm.throwDarts(Dart.treble(20), Dart.single(5))
        val paul = vm.state.value.sides[0]
        assertEquals(65, paul.visit.total)
        assertEquals(436, paul.remaining)
    }

    @Test
    fun theSameSideThrowsAgain() {
        val vm = MatchViewModel(app.graph, app.start(format = SHORT_FIRST_TO_3))
        // Paul starts Leg 1, Max wins it and starts Leg 2.
        vm.throwDarts(Dart.MISS, Dart.MISS, Dart.MISS, Dart.treble(17), Dart.BULLSEYE)
        val checkout = VisitRow(listOf(Dart.treble(17), Dart.BULLSEYE), finished = true, total = 101, busted = false)
        assertEquals(listOf(false, true), vm.state.value.sides.map { it.active })
        assertEquals(listOf(VisitRow.EMPTY, checkout), vm.state.value.sides.map { it.visit })
        vm.throwDarts(Dart.single(1))
        assertEquals(listOf(Dart.single(1)), vm.state.value.sides[1].visit.darts)
        assertFalse(vm.state.value.sides[1].visit.finished)
    }

    @Test
    fun thePendingCheckoutIsOnItsCard() {
        val vm = MatchViewModel(app.graph, app.start(format = SHORT))
        vm.throwDarts(Dart.treble(17), Dart.BULLSEYE)
        assertEquals(VisitRow(listOf(Dart.treble(17), Dart.BULLSEYE), finished = false, total = 101, busted = false), vm.state.value.sides[0].visit)
    }

    @Test
    fun aMissingMatchIsLeft() {
        assertTrue(MatchViewModel(app.graph, "gone").state.value.missing)
    }

    @Test
    fun summary() {
        val vm = MatchViewModel(app.graph, app.start(format = SHORT))
        vm.throwDarts(Dart.treble(17), Dart.BULLSEYE)
        vm.confirm()
        val summary = assertNotNull(vm.state.value.summary)
        assertEquals(listOf(1, 0), summary.result)
        assertEquals(PlayerName.Given("Paul"), summary.winner)
        assertEquals(SHORT, summary.format)
        assertEquals(listOf(PlayerName.Given("Paul"), PlayerName.Given("Max")), summary.names)
        // 101 in two Darts: 151.5 per three Darts, the Bullseye at 50 the one attempt; Max threw none.
        val rows = summary.rows(Language.DE)
        assertEquals(
            listOf(Figure.ThreeDartAverage, Figure.CheckoutRate, Figure.FirstNineAverage, Figure.HighestCheckout, Figure.BestLeg, Figure.Count100),
            rows.map { it.figure },
        )
        assertEquals(
            listOf(
                listOf(FigureValue("151,50"), FigureValue("–")),
                listOf(FigureValue("100,00\u00A0%", "1 / 1"), FigureValue("–")),
                listOf(FigureValue("151,50"), FigureValue("–")),
                listOf(FigureValue("101"), FigureValue("–")),
                listOf(FigureValue("2", darts = 2), FigureValue("–")),
                listOf(FigureValue("1"), FigureValue("0")),
            ),
            rows.map { it.values },
        )
    }

    /** A summary of Paul against Max with the given figures; only the rows depend on them. */
    private fun summaryOf(paul: PlayerFigures, max: PlayerFigures) =
        Summary(listOf(3, 0), PlayerName.Given("Paul"), Format.DEFAULT, listOf(PlayerName.Given("Paul"), PlayerName.Given("Max")), listOf(paul, max), PlayerName.Given("Max"))

    private fun figures(
        id: String,
        points: Long = 0,
        darts: Long = 0,
        attempts: Int = 0,
        checkouts: List<Int> = emptyList(),
        bestLeg: Int? = null,
        count100: Int = 0,
        count140: Int = 0,
        count180: Int = 0,
        bedAndBreakfast: Int = 0,
    ) = PlayerFigures(
        playerId = id,
        pointsScored = points,
        dartsCounted = darts,
        firstNinePoints = points,
        firstNineDarts = darts,
        checkoutAttempts = attempts,
        checkoutVisits = checkouts.map { CheckoutVisit(it, at = 0) },
        bestLeg = bestLeg,
        bestLegAt = bestLeg?.let { 0L },
        legsWon = checkouts.size,
        count100 = count100,
        count140 = count140,
        count180 = count180,
        bedAndBreakfast = bedAndBreakfast,
        doubles = emptyList(),
        positionedDarts = emptyList(),
    )

    @Test
    fun allRowsInTheirOrder() {
        val paul = figures("p", 321, 15, 8, listOf(40, 32, 100), 14, count100 = 2, count140 = 1, count180 = 1, bedAndBreakfast = 1)
        val rows = summaryOf(paul, figures("m", 967, 60)).rows(Language.DE)
        assertEquals(Figure.entries, rows.map { it.figure })
    }

    @Test
    fun checkoutRateAndMissingFigures() {
        val paul = figures("p", 321, 15, attempts = 8, checkouts = listOf(40, 32, 100), bestLeg = 14)
        val rows = summaryOf(paul, figures("m", 967, 60, attempts = 4)).rows(Language.DE).associate { it.figure to it.values }
        assertEquals(listOf(FigureValue("37,50\u00A0%", "3 / 8"), FigureValue("0,00\u00A0%", "0 / 4")), rows[Figure.CheckoutRate])
        assertEquals(listOf(FigureValue("100"), FigureValue("–")), rows[Figure.HighestCheckout])
        assertEquals(listOf(FigureValue("14", darts = 14), FigureValue("–")), rows[Figure.BestLeg])
        assertEquals(listOf(FigureValue("64,20"), FigureValue("48,35")), rows[Figure.ThreeDartAverage])
    }

    @Test
    fun aCountRowNobodyHas() {
        val rows = summaryOf(figures("p", 321, 15, count180 = 1), figures("m", 967, 60)).rows(Language.DE)
        assertEquals(listOf(Figure.ThreeDartAverage, Figure.CheckoutRate, Figure.FirstNineAverage, Figure.HighestCheckout, Figure.BestLeg, Figure.Count180), rows.map { it.figure })
        assertEquals(listOf(FigureValue("1"), FigureValue("0")), rows.last().values)
    }

    @Test
    fun theSameMatchInEachLanguage() {
        val summary = summaryOf(figures("p", 321, 15, attempts = 8, checkouts = listOf(40, 32, 100), bestLeg = 14), figures("m", 967, 60, attempts = 4))
        val texts = Language.entries.associateWith { language ->
            summary.rows(language).flatMap { row -> row.values.flatMap { listOfNotNull(it.text, it.detail) } }
        }
        val counts = listOf("100", "–", "14", "–")
        assertEquals(listOf("64,20", "48,35", "37,50\u00A0%", "3 / 8", "0,00\u00A0%", "0 / 4", "64,20", "48,35") + counts, texts[Language.DE])
        assertEquals(listOf("64.20", "48.35", "37.50%", "3 / 8", "0.00%", "0 / 4", "64.20", "48.35") + counts, texts[Language.EN])
        assertEquals(texts[Language.DE], texts[Language.ES])
    }

    @Test
    fun summaryWithSets() {
        val vm = MatchViewModel(app.graph, app.start(format = Format(101, 1, 2, InRule.Straight, OutRule.Double)))
        // Set 1: Paul. Set 2 is started by Max, who misses; Paul wins it.
        vm.throwDarts(Dart.treble(17), Dart.BULLSEYE)
        vm.throwDarts(Dart.MISS, Dart.MISS, Dart.MISS, Dart.treble(17), Dart.BULLSEYE)
        vm.confirm()
        assertEquals(listOf(2, 0), vm.state.value.summary!!.result)
    }

    @Test
    fun rematch() {
        val id = app.start(format = SHORT, starter = 0)
        val vm = MatchViewModel(app.graph, id)
        vm.throwDarts(Dart.treble(17), Dart.BULLSEYE)
        vm.confirm()
        assertEquals(PlayerName.Given("Max"), vm.state.value.summary!!.rematchStarter)
        var next: String? = null
        vm.rematch { next = it }
        val rematch = app.graph.matches.load(next!!)!!
        assertEquals("Max", rematch.player(rematch.match.state.sideToThrow!!).name)
        assertEquals(listOf("Paul", "Max"), rematch.players.map { it.name })
        assertEquals(SHORT, rematch.format)
        assertEquals(StarterFoundBy.Rematch, rematch.starterFoundBy)
    }
}
