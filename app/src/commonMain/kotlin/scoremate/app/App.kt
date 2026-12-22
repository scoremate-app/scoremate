package scoremate.app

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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLocale
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass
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
import scoremate.app.nav.MatchRoute
import scoremate.app.nav.PlayRoute
import scoremate.app.nav.SettingsRoute
import scoremate.app.nav.SetupRoute
import scoremate.app.nav.SummaryRoute
import scoremate.app.play.PlayScreen
import scoremate.app.play.PlayViewModel
import scoremate.app.settings.SettingsScreen
import scoremate.app.setup.SetupScreen
import scoremate.app.setup.SetupViewModel
import scoremate.app.theme.ScoreMateTheme
import scoremate.app.theme.isDark

/**
 * The routes for saving the back stack: when Android ends the app in the background, the same
 * screens come back (android-app spec, "The screen stack survives the app being ended").
 */
private val routes = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclass(PlayRoute::class)
            subclass(SetupRoute::class)
            subclass(MatchRoute::class)
            subclass(SummaryRoute::class)
            subclass(SettingsRoute::class)
            subclass(LicencesRoute::class)
            subclass(LicenceTextRoute::class)
        }
    }
}

/**
 * The whole app: Play, Setup, Match, summary and Settings on one saved back stack (design 7). It shows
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
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
            NavDisplay(
                backStack = backStack,
                onBack = { backStack.removeLastOrNull() },
                entryDecorators = listOf(
                    rememberSaveableStateHolderNavEntryDecorator(),
                    rememberViewModelStoreNavEntryDecorator(),
                ),
                entryProvider = entryProvider {
                    entry<PlayRoute> {
                        PlayScreen(
                            viewModel = viewModel { PlayViewModel(graph) },
                            onResume = { backStack.add(MatchRoute(it)) },
                            onNewMatch = { backStack.add(SetupRoute) },
                            onStarted = { backStack.add(MatchRoute(it)) },
                            onSettings = { backStack.open(SettingsRoute) },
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

/** Opens [route] once, also when it is tapped twice before it is shown. */
private fun NavBackStack<NavKey>.open(route: NavKey) {
    if (lastOrNull() != route) add(route)
}

/** Puts [new] where [old] is; does nothing if [old] is gone already, so a repeated call is harmless. */
private fun NavBackStack<NavKey>.replace(old: NavKey, new: NavKey) {
    val index = indexOf(old)
    if (index >= 0) set(index, new)
}
