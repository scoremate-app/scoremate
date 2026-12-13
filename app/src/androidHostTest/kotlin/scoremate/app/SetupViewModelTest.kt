package scoremate.app

import androidx.lifecycle.SavedStateHandle
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import scoremate.app.setup.SetupViewModel
import scoremate.core.InRule
import scoremate.core.OutRule
import scoremate.store.Format
import scoremate.store.PlayerChoice
import scoremate.store.StarterFoundBy

/** match-setup spec. */
class SetupViewModelTest {
    private val app = TestApp()
    private val handle = SavedStateHandle()

    @AfterTest
    fun close() = app.close()

    private fun setup() = SetupViewModel(app.graph, handle)

    private fun startedWith(vm: SetupViewModel): String {
        var id: String? = null
        vm.start { id = it }
        return assertNotNull(id, "the Match did not start")
    }

    @Test
    fun preFilled() {
        app.start(format = Format(501, 3, null, InRule.Straight, OutRule.Double))
        val vm = setup()
        val s = vm.state.value
        assertEquals(listOf("Paul", "Max"), s.players.map { (it as PlayerChoice.Existing).name })
        assertEquals(Format(501, 3, null, InRule.Straight, OutRule.Double), s.format)
        assertEquals(StarterFoundBy.Draw, s.starterFoundBy)
        val match = app.graph.matches.load(startedWith(vm))!!
        assertEquals(listOf("Paul", "Max"), match.players.map { it.name })
    }

    @Test
    fun back() {
        app.start()
        val before = app.graph.matches.rememberedSetup()
        val vm = setup()
        vm.setStartScore(301)
        vm.setOutRule(OutRule.Master)
        // Leaving with the back gesture saves nothing.
        assertEquals(before, app.graph.matches.rememberedSetup())
    }

    @Test
    fun startScore1001() {
        val vm = setup()
        vm.setStartScore(1001)
        assertEquals(1001, vm.state.value.startScore)
        assertTrue(1001 in SetupViewModel.ALL_START_SCORES && 1001 !in SetupViewModel.CHIP_START_SCORES)
    }

    @Test
    fun setsOn() {
        app.start()
        val vm = setup()
        vm.toggleSets()
        vm.setLegsToWin(3)
        vm.setSetsToWin(2)
        val setup = app.graph.matches.load(startedWith(vm))!!.setup
        assertEquals(2, setup.setsToWin)
        assertEquals(3, setup.legsToWin)
        vm.toggleSets()
        assertNull(vm.state.value.setsToWin)
    }

    @Test
    fun masterOut() {
        val vm = setup()
        vm.setOutRule(OutRule.Master)
        assertEquals(OutRule.Master, vm.state.value.outRule)
    }

    @Test
    fun pickAProfile() {
        app.start()
        val vm = setup()
        vm.openSheet(1)
        val max = vm.state.value.sheet!!.profiles.first { it.name == "Max" }
        vm.chooseProfile(max)
        assertNull(vm.state.value.sheet)
        assertEquals(PlayerChoice.Existing(max.id, "Max"), vm.state.value.players[1])
    }

    @Test
    fun otherSidesProfileIsNotOffered() {
        app.start()
        val vm = setup()
        vm.openSheet(1)
        assertEquals(listOf("Max"), vm.state.value.sheet!!.profiles.map { it.name })
    }

    @Test
    fun typingNarrowsTheProfilesIgnoringCase() {
        app.start("Paul", "Max")
        app.start("Lena", "Tom")
        val vm = setup()
        // Player 1 is Lena now, so she is not offered for Player 2.
        vm.openSheet(1)
        vm.type("A")
        assertEquals(setOf("Paul", "Max"), vm.state.value.sheet!!.profiles.map { it.name }.toSet())
    }

    @Test
    fun newProfile() {
        app.start()
        val vm = setup()
        vm.openSheet(1)
        vm.type("  Jonas ")
        assertEquals("Jonas", vm.state.value.sheet!!.newProfileName)
        vm.chooseNewProfile()
        assertEquals(PlayerChoice.NewProfile("Jonas"), vm.state.value.players[1])
        val match = app.graph.matches.load(startedWith(vm))!!
        val jonas = app.graph.profiles.sameNameAs("Jonas")
        assertNotNull(jonas)
        assertEquals(jonas.id, match.players[1].profileId)
    }

    @Test
    fun nameExistsInAnotherCase() {
        app.start()
        val vm = setup()
        vm.openSheet(1)
        vm.type("max")
        val sheet = vm.state.value.sheet!!
        assertNull(sheet.newProfileName)
        assertEquals("Max", sheet.profiles.first().name)
    }

    @Test
    fun tooLongNameIsNeitherProfileNorGuest() {
        val vm = setup()
        vm.openSheet(0)
        vm.type("A".repeat(25))
        val sheet = vm.state.value.sheet!!
        assertTrue(sheet.tooLong)
        assertNull(sheet.newProfileName)
        vm.chooseGuest()
        assertNull(vm.state.value.players[0])
    }

    @Test
    fun aNameTypedForTheOtherSideIsTaken() {
        val vm = setup()
        vm.openSheet(0)
        vm.type("Jonas")
        vm.chooseNewProfile()
        vm.openSheet(1)
        vm.type("jonas")
        assertNull(vm.state.value.sheet!!.newProfileName)
    }

    @Test
    fun setupLeftBeforeStarting() {
        val vm = setup()
        vm.openSheet(0)
        vm.type("Jonas")
        vm.chooseNewProfile()
        assertNull(app.graph.profiles.sameNameAs("Jonas"))
    }

    @Test
    fun twoUnnamedGuests() {
        val vm = setup()
        for (side in 0..1) {
            vm.openSheet(side)
            vm.chooseGuest()
        }
        assertEquals(listOf(PlayerName.Guest(1), PlayerName.Guest(2)), vm.state.value.names)
        val match = app.graph.matches.load(startedWith(vm))!!
        assertEquals(listOf(PlayerName.Guest(1), PlayerName.Guest(2)), namesOf(match.players))
    }

    @Test
    fun namedGuestIsNotRememberedAsAProfile() {
        val first = setup()
        first.openSheet(0)
        first.type("Paul")
        first.chooseNewProfile()
        first.openSheet(1)
        first.type("Onkel Udo")
        first.chooseGuest()
        assertEquals(PlayerChoice.Guest("Onkel Udo"), first.state.value.players[1])
        startedWith(first)
        val next = SetupViewModel(app.graph, SavedStateHandle())
        next.openSheet(1)
        assertTrue(next.state.value.sheet!!.profiles.none { it.name == "Onkel Udo" })
    }

    @Test
    fun draw() {
        val drawn = TestApp(drawnSide = 1)
        try {
            drawn.start()
            val vm = SetupViewModel(drawn.graph, SavedStateHandle())
            var id: String? = null
            vm.start { id = it }
            val match = drawn.graph.matches.load(id!!)!!
            assertEquals("B", match.match.state.sideToThrow)
            assertEquals(StarterFoundBy.Draw, match.starterFoundBy)
        } finally {
            drawn.close()
        }
    }

    @Test
    fun bullOff() {
        app.start()
        val vm = setup()
        vm.setStarterFoundBy(StarterFoundBy.BullOff)
        var id: String? = null
        vm.start { id = it }
        assertTrue(vm.state.value.askingBullOff)
        assertNull(id)
        vm.bullOffWonBy(1) { id = it }
        val match = app.graph.matches.load(id!!)!!
        assertEquals("Max", match.player(match.match.state.sideToThrow!!).name)
        assertEquals(StarterFoundBy.BullOff, match.starterFoundBy)
    }

    @Test
    fun veryFirstSetup() {
        val vm = setup()
        assertEquals(Format.DEFAULT, vm.state.value.format)
        assertFalse(vm.state.value.canStart)
        vm.openSheet(0)
        vm.type("Paul")
        vm.chooseNewProfile()
        assertFalse(vm.state.value.canStart)
        var started = false
        vm.start { started = true }
        assertFalse(started)
        vm.openSheet(1)
        vm.chooseGuest()
        assertTrue(vm.state.value.canStart)
    }

    @Test
    fun choicesSurviveAndroidEndingTheApp() {
        app.start()
        val vm = setup()
        vm.setStartScore(701)
        vm.toggleSets()
        vm.openSheet(1)
        vm.type("Jonas")
        vm.chooseNewProfile()
        // A new view model on the same saved state, as after the process was ended.
        val restored = SetupViewModel(app.graph, handle).state.value
        assertEquals(701, restored.startScore)
        assertEquals(SetupViewModel.DEFAULT_SETS, restored.setsToWin)
        assertEquals(PlayerChoice.NewProfile("Jonas"), restored.players[1])
        assertEquals("Paul", (restored.players[0] as PlayerChoice.Existing).name)
    }
}
