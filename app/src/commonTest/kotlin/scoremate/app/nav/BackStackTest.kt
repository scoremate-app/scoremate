package scoremate.app.nav

import androidx.navigation3.runtime.NavKey
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.serialization.PolymorphicSerializer
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

/**
 * The stack rules of the tabs (stats-tab design 1), with the same calls `App` makes: a tab tap is
 * [select], back is `removeLastOrNull` as in `NavDisplay`, and the screens leave with `remove` and
 * [replace]. A stack of only Play means the next back leaves the app.
 */
class BackStackTest {
    private fun stack(vararg routes: NavKey) = mutableListOf(*routes)

    private fun MutableList<NavKey>.back() = removeLastOrNull()

    // tab-navigation

    @Test
    fun coldStartIsPlay() {
        assertEquals(Tab.Play, stack(PlayRoute).tab)
    }

    @Test
    fun switching() {
        val stack = stack(PlayRoute)
        stack.select(Tab.Stats)
        assertEquals(listOf(PlayRoute, StatsRoute), stack)
        assertEquals(Tab.Stats, stack.tab)
    }

    @Test
    fun manySwitchesDoNotPileUp() {
        val stack = stack(PlayRoute)
        stack.select(Tab.Stats)
        stack.select(Tab.Tournaments)
        stack.select(Tab.Stats)
        assertEquals(listOf(PlayRoute, StatsRoute), stack)
        stack.back()
        assertEquals(listOf<NavKey>(PlayRoute), stack, "Spielen, and the next back leaves the app")
        assertEquals(Tab.Play, stack.tab)
    }

    @Test
    fun backFromEitherTabLeadsToPlay() {
        for (tab in listOf(Tab.Tournaments, Tab.Stats)) {
            val stack = stack(PlayRoute)
            stack.select(tab)
            stack.back()
            assertEquals(listOf<NavKey>(PlayRoute), stack)
        }
    }

    @Test
    fun tappingPlayOnPlayChangesNothing() {
        val stack = stack(PlayRoute)
        stack.select(Tab.Play)
        assertEquals(listOf<NavKey>(PlayRoute), stack)
    }

    @Test
    fun tappingTheSelectedTabKeepsOnlyItsPage() {
        val stack = stack(PlayRoute)
        stack.select(Tab.Stats)
        stack.select(Tab.Stats)
        assertEquals(listOf(PlayRoute, StatsRoute), stack)
    }

    @Test
    fun aScreenOnTopKeepsItsTabSelected() {
        assertEquals(Tab.Stats, stack(PlayRoute, StatsRoute, MatchDetailsRoute("m1")).tab)
        assertEquals(Tab.Tournaments, stack(PlayRoute, TournamentsRoute, SettingsRoute).tab)
        assertEquals(Tab.Play, stack(PlayRoute, MatchRoute("m1")).tab)
    }

    @Test
    fun theStackComesBackAfterTheAppWasEnded() {
        val json = Json { serializersModule = routeModule }
        val serializer = ListSerializer(PolymorphicSerializer(NavKey::class))
        val saved = listOf(PlayRoute, StatsRoute, MatchDetailsRoute("m1"))
        val restored = json.decodeFromString(serializer, json.encodeToString(serializer, saved)).toMutableList()
        assertEquals(saved, restored)
        assertEquals(Tab.Stats, restored.tab)
        restored.back()
        assertEquals(listOf(PlayRoute, StatsRoute), restored, "back leads to the Stats page with Statistik selected")
        assertEquals(Tab.Stats, restored.tab)
    }

    @Test
    fun everyRouteCanBeSaved() {
        val json = Json { serializersModule = routeModule }
        val serializer = PolymorphicSerializer(NavKey::class)
        val every = listOf(
            PlayRoute, TournamentsRoute, StatsRoute, SetupRoute, MatchRoute("m1"), SummaryRoute("m1"),
            MatchDetailsRoute("m1"), SettingsRoute, LicencesRoute, LicenceTextRoute("Apache-2.0", "Apache License 2.0"),
        )
        for (route in every) assertEquals(route, json.decodeFromString(serializer, json.encodeToString(serializer, route)))
    }

    @Test
    fun selectingFromAnEmptyStackStartsWithPlay() {
        val stack = stack()
        stack.select(Tab.Stats)
        assertEquals(listOf(PlayRoute, StatsRoute), stack)
    }

    // match-screen: back, "Fertig", abandoning and the Rematch return to the tab page below

    @Test
    fun backMidVisitReturnsToPlay() {
        val stack = stack(PlayRoute, MatchRoute("m1"))
        stack.back()
        assertEquals(listOf<NavKey>(PlayRoute), stack)
    }

    @Test
    fun backReturnsToStats() {
        val stack = stack(PlayRoute, StatsRoute, MatchRoute("m1"))
        stack.back()
        assertEquals(listOf(PlayRoute, StatsRoute), stack)
        assertEquals(Tab.Stats, stack.tab)
    }

    @Test
    fun abandonConfirmedReturnsToPlay() {
        val stack = stack(PlayRoute, MatchRoute("m1"))
        stack.remove(MatchRoute("m1"))
        assertEquals(listOf<NavKey>(PlayRoute), stack)
    }

    @Test
    fun abandonedAfterResumingFromStats() {
        val stack = stack(PlayRoute, StatsRoute, MatchRoute("m1"))
        stack.remove(MatchRoute("m1"))
        assertEquals(listOf(PlayRoute, StatsRoute), stack)
    }

    @Test
    fun done() {
        val stack = stack(PlayRoute, MatchRoute("m1"))
        stack.replace(MatchRoute("m1"), SummaryRoute("m1"))
        stack.remove(SummaryRoute("m1"))
        assertEquals(listOf<NavKey>(PlayRoute), stack)
    }

    @Test
    fun doneAfterResumingFromStats() {
        val stack = stack(PlayRoute, StatsRoute, MatchRoute("m1"))
        stack.replace(MatchRoute("m1"), SummaryRoute("m1"))
        assertEquals(listOf(PlayRoute, StatsRoute, SummaryRoute("m1")), stack)
        stack.remove(SummaryRoute("m1"))
        assertEquals(listOf(PlayRoute, StatsRoute), stack)
    }

    @Test
    fun backOnTheSummaryIsDone() {
        val stack = stack(PlayRoute, StatsRoute, SummaryRoute("m1"))
        stack.back()
        assertEquals(listOf(PlayRoute, StatsRoute), stack)
    }

    @Test
    fun rematchStartedFromStats() {
        val stack = stack(PlayRoute, StatsRoute, SummaryRoute("m1"))
        stack.replace(SummaryRoute("m1"), MatchRoute("m2"))
        stack.back()
        assertEquals(listOf(PlayRoute, StatsRoute), stack)
    }

    @Test
    fun aRepeatedReplaceIsHarmless() {
        val stack = stack(PlayRoute, MatchRoute("m1"))
        stack.replace(MatchRoute("m1"), SummaryRoute("m1"))
        stack.replace(MatchRoute("m1"), SummaryRoute("m1"))
        assertEquals(listOf(PlayRoute, SummaryRoute("m1")), stack)
    }

    // settings: the gear on every tab

    @Test
    fun settingsReturnsToTheTabItWasOpenedFrom() {
        for (tab in Tab.entries) {
            val stack = stack(PlayRoute)
            stack.select(tab)
            stack.open(SettingsRoute)
            assertEquals(tab, stack.tab)
            stack.back()
            assertEquals(tab, stack.tab)
            assertEquals(if (tab == Tab.Play) listOf(PlayRoute) else listOf(PlayRoute, tab.route), stack)
        }
    }

    @Test
    fun theGearTappedTwiceOpensSettingsOnce() {
        val stack = stack(PlayRoute, StatsRoute)
        stack.open(SettingsRoute)
        stack.open(SettingsRoute)
        assertEquals(listOf(PlayRoute, StatsRoute, SettingsRoute), stack)
    }
}
