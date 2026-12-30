package scoremate.app

import java.time.Instant
import java.time.ZoneOffset
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue
import scoremate.app.TestApp.Companion.SHORT
import scoremate.app.TestApp.Companion.SHORT_FIRST_TO_3
import scoremate.app.stats.HistoryRow
import scoremate.app.stats.StatsPage
import scoremate.app.stats.StatsTexts
import scoremate.app.stats.StatsViewModel
import scoremate.core.CalendarDay
import scoremate.core.Dart
import scoremate.core.InRule
import scoremate.core.Language
import scoremate.core.OutRule
import scoremate.store.Format
import scoremate.store.StatsChoice

/** stats-screen spec, the parts without a screen, and the rows of match-history. */
class StatsViewModelTest {
    private var app = TestApp()

    @AfterTest
    fun close() = app.close()

    private fun stats(): StatsViewModel = StatsViewModel(app.graph).also { it.shown() }

    private fun StatsViewModel.page() = assertNotNull(state.value.shown)

    /** Stats on Paul's page: with Max in the same Match, Max would come first by name. */
    private fun paul(): StatsViewModel = stats().also { it.choose(StatsChoice.OfProfile(id("Paul"))) }

    private fun StatsViewModel.profilePage() = assertIs<StatsPage.OfProfile>(page())

    private fun id(name: String) = app.graph.profiles.sameNameAs(name)!!.id

    private fun at(iso: String) = Instant.parse(iso).toEpochMilli()

    /** A Match of 101 that the starting Side wins with T17 and the Bullseye, confirmed. */
    private fun quickWin(first: String?, second: String?, starter: Int = 0): String {
        val match = app.start(first, second, format = SHORT, starter = starter)
        app.play(match, Dart.treble(17), Dart.BULLSEYE)
        app.confirm(match)
        return match
    }

    // Which page Stats opens on

    @Test
    fun firstVisit() {
        quickWin("Paul", null)
        quickWin("Max", null)
        val s = stats().state.value
        assertEquals(StatsChoice.OfProfile(id("Max")), s.selected)
        assertEquals("Max", stats().profilePage().profile.name)
    }

    @Test
    fun afterAChoice() {
        quickWin("Paul", null)
        quickWin("Max", null)
        stats().choose(StatsChoice.OfProfile(id("Paul")))
        // The app is ended and started again: a new view model on the same database.
        assertEquals("Paul", stats().profilePage().profile.name)
    }

    @Test
    fun alleMatchesIsKept() {
        quickWin("Paul", null)
        stats().choose(StatsChoice.AllMatches)
        assertIs<StatsPage.All>(stats().page())
    }

    @Test
    fun emptyApp() {
        val s = stats()
        assertEquals(StatsChoice.AllMatches, s.state.value.selected)
        assertEquals(emptyList(), assertIs<StatsPage.All>(s.page()).rows)
        assertEquals(emptyList(), s.state.value.profiles)
    }

    @Test
    fun aChosenProfileThatIsGoneCountsAsNoChoice() {
        quickWin("Paul", null)
        app.graph.settings.setStatsChoice(StatsChoice.OfProfile("gone"))
        assertEquals("Paul", stats().profilePage().profile.name)
    }

    // Choosing a Profile

    @Test
    fun orderInTheSheet() {
        val ana = app.start("Ana", null)
        app.abandon(ana)
        app.graph.matches.delete(ana)
        app.now = at("2026-12-29T18:00:00Z")
        quickWin("Paul", null)
        app.now = at("2026-12-30T18:00:00Z")
        quickWin("Max", null)
        assertEquals(listOf("Max", "Paul", "Ana"), stats().state.value.profiles.map { it.name })
    }

    @Test
    fun choosingShowsTheNewChoiceAtOnce() {
        quickWin("Paul", "Max")
        val s = stats()
        s.choose(StatsChoice.AllMatches)
        assertEquals(StatsChoice.AllMatches, s.state.value.selected)
        assertIs<StatsPage.All>(s.page())
    }

    // The key figures and the counts

    @Test
    fun paulsFigures() {
        quickWin("Paul", "Max")
        quickWin("Paul", "Max", starter = 1)
        val figures = assertNotNull(paul().profilePage().summary).figures
        assertEquals(2, figures.matchesPlayed)
        assertEquals(1, figures.matchesWon)
        assertEquals(1, figures.legsWon)
        assertEquals(2, figures.legsPlayed)
        // Paul threw two Darts in the Match he won, none in the one he lost.
        assertEquals(2, figures.dartsCounted)
        assertEquals("151,50", StatsTexts.figure(figures.threeDartAverage, Language.DE))
    }

    @Test
    fun noOneHundredAndEightyYet() {
        quickWin("Paul", "Max")
        val figures = assertNotNull(paul().profilePage().summary).figures
        assertEquals(1, figures.count100)
        assertEquals(0, figures.count140)
        assertEquals(0, figures.count180)
        assertEquals(0, figures.bedAndBreakfast)
    }

    // Checkout

    @Test
    fun recordsWithTheirDates() {
        app.now = at("2026-12-14T19:00:00Z")
        val won = quickWin("Paul", "Max")
        app.now = at("2026-12-30T19:00:00Z")
        val summary = assertNotNull(paul().profilePage().summary)
        val day = CalendarDay(2026, 12, 14)
        assertEquals(101, summary.highestCheckout?.value)
        assertEquals(won, summary.highestCheckout?.matchId)
        assertEquals(day, summary.highestCheckout?.day)
        assertEquals(2, summary.bestLeg?.value)
        assertEquals(day, summary.bestLeg?.day)
        assertEquals(day, summary.bestMatchAverage?.day)
        assertEquals(listOf(101), summary.topCheckouts.map { it.value })
        assertEquals(won, summary.topCheckouts.single().matchId)
        assertEquals("14. Dez.", StatsTexts.recordDay(day, CalendarDay(2026, 12, 30), Language.DE))
        assertEquals("151,50", StatsTexts.figure(summary.bestMatchAverage?.value, Language.DE))
    }

    @Test
    fun neverCheckedOut() {
        // Max starts and wins in one Visit; Paul never had a Checkout attempt.
        quickWin("Paul", "Max", starter = 1)
        val summary = assertNotNull(paul().profilePage().summary)
        assertEquals(StatsTexts.ABSENT, StatsTexts.percent(summary.figures.checkoutRate, Language.DE))
        assertNull(summary.highestCheckout)
        assertTrue(summary.topCheckouts.isEmpty())
        assertTrue(summary.doubles.isEmpty())
    }

    // Doubles

    @Test
    fun threeRowsOfDoubles() {
        val match = app.start("Paul", "Max", format = SHORT)
        val miss = Dart.MISS
        val max = arrayOf(miss, miss, miss)
        // Paul: 4 attempts at D20, 3 at D16, 2 at D8 and 1 at D4, which he hits.
        app.play(match, Dart.treble(20), Dart.single(1), miss, *max)
        app.play(match, miss, miss, Dart.single(8), *max)
        app.play(match, miss, miss, Dart.single(16), *max)
        app.play(match, miss, Dart.single(8), Dart.double(4))
        app.confirm(match)
        val doubles = assertNotNull(paul().profilePage().summary).doubles
        assertEquals(listOf(20, 16, 8), doubles.map { it.segment })
        assertEquals(listOf(4, 3, 2), doubles.map { it.attempts })
        assertEquals("D20", StatsTexts.double(doubles.first().segment))
        assertEquals("Bullseye", StatsTexts.double(25))
    }

    @Test
    fun onlyMasterOut() {
        val match = app.start("Paul", "Max", format = Format(101, 1, null, InRule.Straight, OutRule.Master))
        app.play(match, Dart.treble(20), Dart.single(1), Dart.MISS, Dart.MISS, Dart.MISS, Dart.MISS, Dart.double(20))
        app.confirm(match)
        val summary = assertNotNull(paul().profilePage().summary)
        assertNotNull(summary.figures.checkoutRate)
        assertTrue(summary.doubles.isEmpty())
    }

    // A Profile without a finished Match

    @Test
    fun onlyAnOpenMatch() {
        val open = app.start("Ana", null)
        val page = stats().profilePage()
        assertNull(page.summary)
        assertEquals(open, assertIs<HistoryRow.Open>(page.rows.single()).matchId)
    }

    @Test
    fun onlyAnAbandonedMatch() {
        val match = app.start("Ana", null)
        app.abandon(match)
        val page = stats().profilePage()
        assertNull(page.summary)
        assertTrue(assertIs<HistoryRow.Ended>(page.rows.single()).abandoned)
    }

    // The Matches on a Profile's page

    @Test
    fun paulsMatches() {
        val won = quickWin("Paul", "Max")
        val lost = quickWin("Paul", "guest:Tom", starter = 1)
        val abandoned = app.start("Paul", "Max", format = SHORT_FIRST_TO_3)
        app.play(abandoned, Dart.treble(17), Dart.BULLSEYE)
        app.abandon(abandoned)
        val open = app.start("Max", "Paul")
        app.start("Max", "Lena")
        val rows = paul().profilePage().rows
        assertEquals(listOf(open, abandoned, lost, won), rows.map { it.matchId })

        val openRow = assertIs<HistoryRow.Open>(rows[0])
        assertEquals(listOf(PlayerName.Given("Max"), PlayerName.Given("Paul")), openRow.names)
        assertEquals(1, openRow.legNumber)

        val abandonedRow = assertIs<HistoryRow.Ended>(rows[1])
        assertTrue(abandonedRow.abandoned)
        assertEquals(listOf(1, 0), abandonedRow.score)
        assertEquals("1 : 0", StatsTexts.score(abandonedRow.score))

        val lostRow = assertIs<HistoryRow.Ended>(rows[2])
        assertEquals(listOf(PlayerName.Given("Tom")), lostRow.names)
        assertEquals(listOf(0, 1), lostRow.score)
        // Paul threw no Dart in that Match.
        assertNull(lostRow.average)

        val wonRow = assertIs<HistoryRow.Ended>(rows[3])
        assertEquals(listOf(PlayerName.Given("Max")), wonRow.names)
        assertEquals(listOf(1, 0), wonRow.score)
        assertTrue(wonRow.onProfilePage)
        assertEquals("151,50", StatsTexts.figure(wonRow.average, Language.DE))
        assertEquals(SHORT, wonRow.format)
    }

    @Test
    fun setsAreTheScoreOfAMatchWithSets() {
        val sets = Format(101, 1, 2, InRule.Straight, OutRule.Double)
        val match = app.start("Paul", "Max", format = sets)
        app.play(match, Dart.treble(17), Dart.BULLSEYE)
        app.abandon(match)
        val row = assertIs<HistoryRow.Ended>(paul().profilePage().rows.single())
        assertEquals(listOf(1, 0), row.score)
    }

    // The rows of match-history, by scenario

    /** Paul beats Max 3 : 1 in 101, First to 3 Legs: every Leg is won by its Starter but the fourth. */
    private fun paulBeatsMax(): String {
        val match = app.start("Paul", "Max", format = SHORT_FIRST_TO_3)
        app.play(match, Dart.treble(17), Dart.BULLSEYE)
        app.play(match, Dart.treble(17), Dart.BULLSEYE)
        app.play(match, Dart.treble(17), Dart.BULLSEYE)
        app.play(match, Dart.MISS, Dart.MISS, Dart.MISS, Dart.treble(17), Dart.BULLSEYE)
        app.confirm(match)
        return match
    }

    @Test
    fun onPaulsPage() {
        val match = paulBeatsMax()
        val row = assertIs<HistoryRow.Ended>(paul().profilePage().rows.single())
        assertEquals(match, row.matchId)
        assertEquals(listOf(PlayerName.Given("Max")), row.names)
        assertEquals("3 : 1", StatsTexts.score(row.score))
        assertEquals(SHORT_FIRST_TO_3, row.format)
        // 303 points in 6 Darts.
        assertEquals("151,50", StatsTexts.figure(row.average, Language.DE))
    }

    @Test
    fun lostOnMaxsPage() {
        paulBeatsMax()
        val s = stats().also { it.choose(StatsChoice.OfProfile(id("Max"))) }
        val row = assertIs<HistoryRow.Ended>(s.profilePage().rows.single())
        assertEquals(listOf(PlayerName.Given("Paul")), row.names)
        assertEquals("1 : 3", StatsTexts.score(row.score))
    }

    @Test
    fun inAlleMatches() {
        paulBeatsMax()
        val row = assertIs<HistoryRow.Ended>(stats().also { it.choose(StatsChoice.AllMatches) }.page().rows.single())
        assertEquals(listOf(PlayerName.Given("Paul"), PlayerName.Given("Max")), row.names)
        assertEquals("3 : 1", StatsTexts.score(row.score))
        assertNull(row.average)
    }

    @Test
    fun namedGuest() {
        quickWin("Paul", "guest:Onkel Udo")
        val row = assertIs<HistoryRow.Ended>(paul().profilePage().rows.single())
        assertEquals(listOf(PlayerName.Given("Onkel Udo")), row.names)
    }

    @Test
    fun abandonedAtOneToTwo() {
        val match = app.start("Paul", null, format = SHORT_FIRST_TO_3)
        app.play(match, Dart.treble(17), Dart.BULLSEYE)
        app.play(match, Dart.treble(17), Dart.BULLSEYE)
        app.play(match, Dart.MISS, Dart.MISS, Dart.MISS, Dart.treble(17), Dart.BULLSEYE)
        app.abandon(match)
        val row = assertIs<HistoryRow.Ended>(paul().profilePage().rows.single())
        assertTrue(row.abandoned)
        assertEquals(listOf(PlayerName.Guest(1)), row.names)
        assertEquals("1 : 2", StatsTexts.score(row.score))
        // 101 points in 5 Darts.
        assertEquals("60,60", StatsTexts.figure(row.average, Language.DE))
    }

    // All Matches

    @Test
    fun twoGuests() {
        val guests = quickWin(null, null)
        quickWin("Paul", "Max")
        val s = stats().also { it.choose(StatsChoice.AllMatches) }
        val row = assertIs<HistoryRow.Ended>(assertIs<StatsPage.All>(s.page()).rows.last())
        assertEquals(guests, row.matchId)
        assertEquals(listOf(PlayerName.Guest(1), PlayerName.Guest(2)), row.names)
        assertNull(row.average)
        assertEquals(false, row.onProfilePage)
    }

    @Test
    fun allMatchesNamesEverySide() {
        quickWin("Paul", "Max", starter = 1)
        val row = assertIs<HistoryRow.Ended>(stats().also { it.choose(StatsChoice.AllMatches) }.page().rows.single())
        assertEquals(listOf(PlayerName.Given("Paul"), PlayerName.Given("Max")), row.names)
        assertEquals(listOf(0, 1), row.score)
    }

    // Dates of the rows

    @Test
    fun theDayOfARowIsCountedInTheDevicesTimeZone() {
        // 23:30 UTC on Sunday is already Monday in Berlin.
        app.now = at("2026-12-20T23:30:00Z")
        quickWin("Paul", "Max")
        app.now = at("2026-12-30T12:00:00Z")
        val s = stats().state.value
        val row = assertIs<HistoryRow.Ended>(assertNotNull(s.shown).rows.single())
        val today = assertNotNull(s.today)
        assertEquals(CalendarDay(2026, 12, 30), today)
        assertEquals("Mo., 21. Dez.", StatsTexts.rowDay(row.day, today, Language.DE))
        assertEquals("Mon, Dec 21", StatsTexts.rowDay(row.day, today, Language.EN))
    }

    @Test
    fun theSameMatchInUtc() {
        app.close()
        app = TestApp(zone = ZoneOffset.UTC)
        app.now = at("2026-12-20T23:30:00Z")
        quickWin("Paul", "Max")
        val s = stats().state.value
        val row = assertIs<HistoryRow.Ended>(assertNotNull(s.shown).rows.single())
        assertEquals("So., 20. Dez.", StatsTexts.rowDay(row.day, assertNotNull(s.today), Language.DE))
    }

    @Test
    fun aRowOfLastYearHasTheYear() {
        app.now = at("2025-12-20T12:00:00Z")
        quickWin("Paul", "Max")
        app.now = at("2026-01-02T12:00:00Z")
        val s = stats().state.value
        val row = assertIs<HistoryRow.Ended>(assertNotNull(s.shown).rows.single())
        assertEquals("Sa., 20. Dez. 2025", StatsTexts.rowDay(row.day, assertNotNull(s.today), Language.DE))
    }

    // Loading in the background

    @Test
    fun afterAMatch() {
        quickWin("Paul", "Max")
        val s = paul()
        assertEquals(1, s.profilePage().summary?.figures?.matchesPlayed)
        quickWin("Paul", "Max")
        s.shown()
        assertEquals(2, s.profilePage().summary?.figures?.matchesPlayed)
        assertEquals(2, s.profilePage().rows.size)
    }

    @Test
    fun nothingChangedNothingIsRead() {
        quickWin("Paul", "Max")
        val s = paul()
        val before = s.page()
        s.shown()
        assertSame(before, s.page())
    }

    @Test
    fun noIndicatorForAQuickRead() {
        quickWin("Paul", "Max")
        assertEquals(false, stats().state.value.loading)
    }

    // Deleting a Match (match-history; design 5)

    private fun StatsViewModel.snackbarShown() = snackbar.currentSnackbarData != null

    @Test
    fun delete() {
        val kept = quickWin("Paul", "Max")
        val deleted = paulBeatsMax()
        val s = paul()
        s.delete(deleted)
        val page = s.profilePage()
        assertEquals(listOf(kept), page.rows.map { it.matchId })
        assertEquals(1, page.summary?.figures?.matchesPlayed)
        assertEquals(2L, page.summary?.figures?.dartsCounted)
        assertTrue(s.snackbarShown())
        // Not written while the snackbar shows: ended now, the Match would stay.
        assertNotNull(app.graph.matches.load(deleted))
    }

    @Test
    fun figuresOfTheOpponent() {
        quickWin("Max", "Paul")
        val deleted = paulBeatsMax()
        val s = paul()
        s.delete(deleted)
        s.choose(StatsChoice.OfProfile(id("Max")))
        val page = s.profilePage()
        assertEquals(1, page.rows.size)
        assertEquals(1, page.summary?.figures?.matchesPlayed)
        s.snackbar.currentSnackbarData!!.dismiss()
        s.choose(StatsChoice.OfProfile(id("Max")))
        assertEquals(1, s.profilePage().rows.size)
    }

    @Test
    fun undo() {
        quickWin("Paul", "Max")
        val deleted = paulBeatsMax()
        quickWin("Paul", "Max")
        val s = paul()
        val before = s.profilePage()
        s.delete(deleted)
        s.snackbar.currentSnackbarData!!.performAction()
        assertEquals(before, s.profilePage())
        assertNull(app.graph.pendingDeletion.pending.value)
        assertNotNull(app.graph.matches.load(deleted))
    }

    @Test
    fun theSnackbarGoneWritesTheDeletion() {
        val deleted = paulBeatsMax()
        val s = paul()
        s.delete(deleted)
        s.snackbar.currentSnackbarData!!.dismiss()
        assertNull(app.graph.matches.load(deleted))
        assertNull(app.graph.pendingDeletion.pending.value)
        assertEquals(emptyList(), s.profilePage().rows)
        // Written by the page itself: nothing to read again.
        val page = s.page()
        s.shown()
        assertSame(page, s.page())
    }

    @Test
    fun lastMatchDeleted() {
        quickWin("Paul", "Max")
        val latest = paulBeatsMax()
        val s = paul()
        s.delete(latest)
        assertEquals(SHORT_FIRST_TO_3, app.graph.matches.rememberedSetup()?.format)
        s.snackbar.currentSnackbarData!!.dismiss()
        assertEquals(SHORT, app.graph.matches.rememberedSetup()?.format)
    }

    @Test
    fun aSecondDeletionWritesTheFirst() {
        val first = quickWin("Paul", "Max")
        val second = paulBeatsMax()
        val s = paul()
        s.delete(first)
        s.delete(second)
        assertNull(app.graph.matches.load(first))
        assertNotNull(app.graph.matches.load(second))
        assertEquals(second, app.graph.pendingDeletion.pending.value)
        assertTrue(s.snackbarShown())
        assertEquals(emptyList(), s.profilePage().rows)
        // "Rückgängig" brings back only the second.
        s.snackbar.currentSnackbarData!!.performAction()
        assertEquals(listOf(second), s.profilePage().rows.map { it.matchId })
    }

    @Test
    fun leavingThePageWritesTheDeletion() {
        val deleted = quickWin("Paul", "Max")
        val s = paul()
        s.delete(deleted)
        s.leave()
        assertNull(app.graph.matches.load(deleted))
        assertTrue(!s.snackbarShown())
    }

    @Test
    fun leavingWithoutADeletionWritesNothing() {
        val match = quickWin("Paul", "Max")
        val s = paul()
        s.leave()
        assertNotNull(app.graph.matches.load(match))
    }

    @Test
    fun aFailedWriteShowsTheMatchAgain() {
        // The store refuses to delete an open Match, as it would a failed write.
        val open = app.start("Paul", "Max")
        val s = paul()
        s.delete(open)
        assertEquals(emptyList(), s.profilePage().rows)
        s.snackbar.currentSnackbarData!!.dismiss()
        assertNotNull(app.graph.matches.load(open))
        assertEquals(listOf(open), s.profilePage().rows.map { it.matchId })
    }
}
