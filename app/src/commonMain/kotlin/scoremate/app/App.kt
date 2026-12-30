package scoremate.app

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLocale
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.scene.Scene
import androidx.navigation3.ui.NavDisplay
import androidx.navigation3.ui.defaultPopTransitionSpec
import androidx.navigation3.ui.defaultPredictivePopTransitionSpec
import androidx.navigation3.ui.defaultTransitionSpec
import androidx.savedstate.serialization.SavedStateConfiguration
import scoremate.app.details.MatchDetailsScreen
import scoremate.app.details.MatchDetailsViewModel
import scoremate.app.licences.LicenceTextScreen
import scoremate.app.licences.LicencesScreen
import scoremate.app.licences.LicencesViewModel
import scoremate.app.match.MatchScreen
import scoremate.app.match.MatchViewModel
import scoremate.app.match.MatchWonMoment
import scoremate.app.match.MatchWonOverlay
import scoremate.app.match.SummaryScreen
import scoremate.app.nav.LicenceTextRoute
import scoremate.app.nav.LicencesRoute
import scoremate.app.nav.MatchDetailsRoute
import scoremate.app.nav.MatchRoute
import scoremate.app.nav.PlayRoute
import scoremate.app.nav.SettingsRoute
import scoremate.app.nav.SetupRoute
import scoremate.app.nav.StatsRoute
import scoremate.app.nav.SummaryRoute
import scoremate.app.nav.Tab
import scoremate.app.nav.TournamentsRoute
import scoremate.app.nav.open
import scoremate.app.nav.replace
import scoremate.app.nav.routeModule
import scoremate.app.nav.select
import scoremate.app.play.PlayScreen
import scoremate.app.play.PlayViewModel
import scoremate.app.settings.SettingsScreen
import scoremate.app.setup.SetupScreen
import scoremate.app.setup.SetupViewModel
import scoremate.app.stats.StatsScreen
import scoremate.app.stats.StatsViewModel
import scoremate.app.theme.ScoreMateTheme
import scoremate.app.theme.isDark
import scoremate.app.tournaments.TournamentsScreen
import scoremate.app.ui.TabScaffold

/** Saves the back stack, so the same screens come back after Android ended the app (android-app). */
private val routes = SavedStateConfiguration { serializersModule = routeModule }

/** Marks the entries of the three tab pages: switching between them shows the page at once. */
private val tabPage = mapOf("scoremate.tabPage" to true)

private val Scene<NavKey>.isTabPage get() = entries.lastOrNull()?.metadata?.containsKey("scoremate.tabPage") == true

private val AnimatedContentTransitionScope<Scene<NavKey>>.betweenTabs get() = initialState.isTabPage && targetState.isTabPage

private val noTransition = EnterTransition.None togetherWith ExitTransition.None

/**
 * The whole app: the three tab pages and every screen opened from them on one saved back stack
 * (design 7; stats-tab design 1). It shows
 * nothing until the chosen look is read; then, with the first frame it wants drawn, it calls [onReady].
 * [appLanguage] is the language chosen for the app, kept by the platform (app-language, design 4).
 */
@Composable
fun App(graph: AppGraph, appLanguage: AppLanguage, onReady: () -> Unit) {
    val look = graph.look.look.collectAsState().value ?: return
    ScoreMateTheme(look) {
        WindowFollowsLook(dark = look.isDark)
        SideEffect(onReady)
        // Numbers follow the language the app is shown in, which the configuration carries (app-language, design 5).
        val language = languageFor(LocalLocale.current.language)
        val chosenLanguage = appLanguage.chosen.collectAsState().value
        val backStack = rememberNavBackStack(routes, PlayRoute)
        val matchWon = remember { MatchWonMoment() }
        // Switching tabs takes a tab page off the stack. Its view model and its saved state live
        // here instead, so the page is as it was left when its tab is chosen again (stats-tab design 1).
        val stats = viewModel { StatsViewModel(graph) }
        val tabStates = rememberSaveableStateHolder()
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
            NavDisplay(
                backStack = backStack,
                onBack = {
                    // Back from Statistik leaves the page: a pending deletion is written (stats-tab design 5).
                    if (backStack.lastOrNull() == StatsRoute) stats.leave()
                    backStack.removeLastOrNull()
                },
                transitionSpec = { if (betweenTabs) noTransition else defaultTransitionSpec<NavKey>()(this) },
                popTransitionSpec = { if (betweenTabs) noTransition else defaultPopTransitionSpec<NavKey>()(this) },
                predictivePopTransitionSpec = { edge -> if (betweenTabs) noTransition else defaultPredictivePopTransitionSpec<NavKey>()(this, edge) },
                entryDecorators = listOf(
                    rememberSaveableStateHolderNavEntryDecorator(),
                    rememberViewModelStoreNavEntryDecorator(),
                ),
                entryProvider = entryProvider {
                    entry<PlayRoute>(metadata = tabPage) {
                        TabScaffold(Tab.Play, onSelect = backStack::select) { bottom ->
                            PlayScreen(
                                viewModel = viewModel { PlayViewModel(graph) },
                                bottom = bottom,
                                onResume = { backStack.add(MatchRoute(it)) },
                                onNewMatch = { backStack.add(SetupRoute) },
                                onStarted = { backStack.add(MatchRoute(it)) },
                                onSettings = { backStack.open(SettingsRoute) },
                            )
                        }
                    }
                    entry<TournamentsRoute>(metadata = tabPage) {
                        TabScaffold(Tab.Tournaments, onSelect = backStack::select) { bottom ->
                            TournamentsScreen(bottom, onSettings = { backStack.open(SettingsRoute) })
                        }
                    }
                    entry<StatsRoute>(metadata = tabPage) {
                        // Every way off the page writes a pending deletion first (stats-tab design 5).
                        TabScaffold(Tab.Stats, onSelect = { if (it != Tab.Stats) stats.leave(); backStack.select(it) }) { bottom ->
                            tabStates.SaveableStateProvider(Tab.Stats.name) {
                                StatsScreen(
                                    viewModel = stats,
                                    language = language,
                                    bottom = bottom,
                                    onSettings = { stats.leave(); backStack.open(SettingsRoute) },
                                    onResume = { stats.leave(); backStack.add(MatchRoute(it)) },
                                    onDetails = { stats.leave(); backStack.open(MatchDetailsRoute(it)) },
                                )
                            }
                        }
                    }
                    entry<MatchDetailsRoute> { route ->
                        MatchDetailsScreen(
                            viewModel = viewModel { MatchDetailsViewModel(graph, route.matchId) },
                            language = language,
                            onBack = { backStack.remove(route) },
                            onDelete = {
                                backStack.remove(route)
                                stats.delete(route.matchId)
                            },
                        )
                    }
                    entry<SetupRoute> { route ->
                        SetupScreen(
                            viewModel = viewModel { SetupViewModel(graph, createSavedStateHandle()) },
                            onBack = { backStack.remove(route) },
                            onStarted = { backStack.replace(route, MatchRoute(it)) },
                        )
                    }
                    entry<MatchRoute> { route ->
                        MatchScreen(
                            viewModel = viewModel { MatchViewModel(graph, route.matchId) },
                            onWon = { matchWon.start { backStack.replace(route, SummaryRoute(route.matchId)) } },
                            onFinished = { backStack.replace(route, SummaryRoute(route.matchId)) },
                            onLeave = { backStack.remove(route) },
                        )
                    }
                    entry<SettingsRoute> { route ->
                        SettingsScreen(
                            look = look,
                            version = graph.version,
                            onColor = graph.look::choose,
                            onBrightness = graph.look::choose,
                            language = chosenLanguage,
                            onLanguage = appLanguage::choose,
                            onLicences = { backStack.open(LicencesRoute) },
                            onBack = { backStack.remove(route) },
                        )
                    }
                    entry<LicencesRoute> { route ->
                        LicencesScreen(
                            viewModel = viewModel { LicencesViewModel(graph) },
                            onText = { id, title -> backStack.open(LicenceTextRoute(id, title)) },
                            onBack = { backStack.remove(route) },
                        )
                    }
                    entry<LicenceTextRoute> { route ->
                        LicenceTextScreen(route.id, route.title, graph.io, onBack = { backStack.remove(route) })
                    }
                    // No transition: the Match-won Moment leads here, or nothing does.
                    entry<SummaryRoute>(metadata = NavDisplay.transitionSpec { EnterTransition.None togetherWith ExitTransition.None }) { route ->
                        SummaryScreen(
                            viewModel = viewModel { MatchViewModel(graph, route.matchId) },
                            language = language,
                            onBadgePlaced = { matchWon.badge = it },
                            onRematch = { backStack.replace(route, MatchRoute(it)) },
                            onDone = { backStack.remove(route) },
                        )
                    }
                },
            )
            MatchWonOverlay(matchWon)
        }
    }
}
