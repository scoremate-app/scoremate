package scoremate.app

import java.time.Instant
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import scoremate.app.TestApp.Companion.SHORT
import scoremate.app.TestApp.Companion.SHORT_FIRST_TO_3
import scoremate.app.details.MatchDetails
import scoremate.app.details.MatchDetailsViewModel
import scoremate.app.figures.figureRows
import scoremate.app.match.MatchViewModel
import scoremate.core.CalendarDay
import scoremate.core.Dart
import scoremate.core.DateStyle
import scoremate.core.InRule
import scoremate.core.Language
import scoremate.core.OutRule
import scoremate.core.formatDay
import scoremate.store.Format

/** The details of a Match (match-history), the parts without a screen. */
class MatchDetailsViewModelTest {
    private val app = TestApp()

    @AfterTest
    fun close() = app.close()

    private fun details(matchId: String): MatchDetails = assertNotNull(MatchDetailsViewModel(app.graph, matchId).state.value.details)

    /** Paul on 76 checks out with T20 D8, after Max on 32 busted with 20 D8 (match-history, "The Visits of a Leg"). */
    private fun checkoutAfterABust(): String {
        val match = app.start("Paul", "Max", format = SHORT)
        app.play(match, Dart.SINGLE_BULL, Dart.MISS, Dart.MISS)
        app.play(match, Dart.treble(20), Dart.single(9), Dart.MISS)
        app.play(match, Dart.MISS, Dart.MISS, Dart.MISS)
        app.play(match, Dart.single(20), Dart.double(8))
        app.play(match, Dart.treble(20), Dart.double(8))
        app.confirm(match)
        return match
    }

    @Test
    fun headOfAnAbandonedMatch() {
        app.now = Instant.parse("2026-12-20T15:00:00Z").toEpochMilli()
        val format = Format(501, 3, null, InRule.Straight, OutRule.Double)
        val match = app.start("Paul", "Max", format = format)
        app.abandon(match)
        val d = details(match)
        assertEquals(listOf(PlayerName.Given("Paul"), PlayerName.Given("Max")), d.names)
        assertEquals(CalendarDay(2026, 12, 20), d.day)
        assertEquals("So., 20. Dez. 2026", formatDay(d.day, d.today, DateStyle.WithWeekdayAndYear, Language.DE))
        assertEquals(format, d.format)
        assertTrue(d.abandoned)
        assertEquals(listOf(0, 0), d.score)
    }

    @Test
    fun checkoutVisitAndBust() {
        val d = details(checkoutAfterABust())
        assertEquals(listOf(1, 0), d.score)
        val leg = d.legs.single()
        val paul = leg.visits.filter { it.side == d.sideIds[0] }
        val max = leg.visits.filter { it.side == d.sideIds[1] }
        val checkout = paul.last()
        assertEquals(76, checkout.points)
        assertEquals(0, checkout.remainingAfter)
        assertEquals(listOf(Dart.treble(20), Dart.double(8)), checkout.darts)
        val bust = max.last()
        assertTrue(bust.busted)
        assertEquals(0, bust.points)
        assertEquals(32, bust.remainingAfter)
        assertEquals(listOf(Dart.single(20), Dart.double(8)), bust.darts)
        assertEquals(d.sideIds[0], leg.starter)
        assertEquals(d.sideIds[0], leg.winner)
        assertEquals(8, leg.winnerDarts)
    }

    @Test
    fun sameFiguresAsTheSummary() {
        val match = checkoutAfterABust()
        val summary = assertNotNull(MatchViewModel(app.graph, match).state.value.summary)
        val d = details(match)
        assertEquals(summary.rows(Language.DE), figureRows(d.figures, Language.DE))
        assertEquals(summary.names, d.names)
    }

    @Test
    fun legNotFinished() {
        val match = app.start("Paul", "Max", format = SHORT_FIRST_TO_3)
        app.play(match, Dart.treble(17), Dart.BULLSEYE)
        app.play(match, Dart.treble(20))
        app.abandon(match)
        val d = details(match)
        assertTrue(d.deletable)
        assertEquals(2, d.legs.size)
        val last = d.legs.last()
        assertEquals(2, last.legNumber)
        assertEquals(d.sideIds[1], last.starter)
        assertNull(last.winner)
        assertNull(last.winnerDarts)
    }

    @Test
    fun matchWithSets() {
        val sets = Format(101, 1, 2, InRule.Straight, OutRule.Double)
        val match = app.start("Paul", "Max", format = sets)
        app.play(match, Dart.treble(17), Dart.BULLSEYE)
        app.play(match, Dart.treble(17), Dart.BULLSEYE)
        app.abandon(match)
        val d = details(match)
        assertEquals(listOf(1 to 1, 2 to 1), d.legs.map { it.setNumber to it.legNumber })
        assertEquals(listOf(1, 1), d.score)
    }

    @Test
    fun anOpenMatchCannotBeDeleted() {
        val match = app.start("Paul", "Max")
        assertEquals(false, details(match).deletable)
    }

    @Test
    fun aMatchThatIsGone() {
        assertTrue(MatchDetailsViewModel(app.graph, "gone").state.value.missing)
    }
}
