package scoremate.app

import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import scoremate.app.TestApp.Companion.SHORT
import scoremate.app.TestApp.Companion.SHORT_FIRST_TO_3
import scoremate.app.match.MatchViewModel
import scoremate.app.play.PlayViewModel
import scoremate.core.Dart
import scoremate.store.StarterFoundBy

/** play-screen spec. */
class PlayViewModelTest {
    private val app = TestApp()

    @AfterTest
    fun close() = app.close()

    private fun play(): PlayViewModel = PlayViewModel(app.graph).also { it.refresh() }

    @Test
    fun emptyApp() {
        val s = play().state.value
        assertTrue(s.loaded)
        assertTrue(s.open.isEmpty())
        assertNull(s.lastTime)
    }

    @Test
    fun oneOpenMatch() {
        val id = app.start(format = SHORT_FIRST_TO_3)
        // Paul wins Leg 1, Max wins Leg 2; Leg 3 is Paul's to start.
        app.play(id, Dart.treble(17), Dart.BULLSEYE)
        app.play(id, Dart.treble(17), Dart.BULLSEYE)
        val card = play().state.value.open.single()
        assertEquals(listOf(PlayerName.Given("Paul"), PlayerName.Given("Max")), card.names)
        assertEquals(listOf(1, 1), card.legsWon)
        assertEquals(3, card.legNumber)
        assertEquals(PlayerName.Given("Paul"), card.toThrow)
        assertNull(card.setsWon)
    }

    @Test
    fun noOpenMatch() {
        val id = app.start(format = SHORT)
        app.play(id, Dart.treble(17), Dart.BULLSEYE)
        MatchViewModel(app.graph, id).confirm()
        assertTrue(play().state.value.open.isEmpty())
    }

    @Test
    fun threeOpenMatches() {
        val x = app.start("Paul", "Max")
        val y = app.start("Lena", "Tom")
        val z = app.start("Jonas", "Sarah")
        assertEquals(listOf(z, y, x), play().state.value.open.map { it.id })
    }

    @Test
    fun resumingMovesAMatchUp() {
        val x = app.start("Paul", "Max")
        val y = app.start("Lena", "Tom")
        val z = app.start("Jonas", "Sarah")
        MatchViewModel(app.graph, x).tap(TestApp.tapOn(Dart.single(20)))
        assertEquals(listOf(x, z, y), play().state.value.open.map { it.id })
    }

    @Test
    fun likeLastTimeWithADraw() {
        val drawn = TestApp(drawnSide = 1)
        try {
            drawn.start()
            val vm = PlayViewModel(drawn.graph).also { it.refresh() }
            val last = assertNotNull(vm.state.value.lastTime)
            assertEquals(StarterFoundBy.Draw, last.starterFoundBy)
            var id: String? = null
            vm.startLikeLastTime { id = it }
            val match = drawn.graph.matches.load(id!!)!!
            assertEquals(listOf("Paul", "Max"), match.players.map { it.name })
            assertEquals("B", match.match.state.sideToThrow)
        } finally {
            drawn.close()
        }
    }

    @Test
    fun likeLastTimeWithABullOff() {
        app.start(by = StarterFoundBy.BullOff)
        val vm = play()
        var id: String? = null
        vm.startLikeLastTime { id = it }
        assertTrue(vm.state.value.askingBullOff)
        assertNull(id)
        vm.bullOffWonBy(1) { id = it }
        val match = app.graph.matches.load(id!!)!!
        assertEquals("Max", match.player(match.match.state.sideToThrow!!).name)
    }

    @Test
    fun firstStart() {
        assertNull(play().state.value.lastTime)
    }
}
