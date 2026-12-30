package scoremate.app.nav

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

/**
 * The screens (design 7). Each holds only ids, so a screen restored after Android ended the app
 * rebuilds its Match from storage.
 */
@Serializable
data object PlayRoute : NavKey

@Serializable
data object SetupRoute : NavKey

@Serializable
data class MatchRoute(val matchId: String) : NavKey

@Serializable
data class SummaryRoute(val matchId: String) : NavKey

@Serializable
data object SettingsRoute : NavKey

@Serializable
data object LicencesRoute : NavKey

/** The text of one licence; [id] as in `licenceTextPath`, [title] its name as shown on the Licences page. */
@Serializable
data class LicenceTextRoute(val id: String, val title: String) : NavKey

/** The tab page Turniere (tab-navigation). */
@Serializable
data object TournamentsRoute : NavKey

/** The tab page Statistik (tab-navigation). */
@Serializable
data object StatsRoute : NavKey

/** The details of one Match, opened from Stats (match-history). */
@Serializable
data class MatchDetailsRoute(val matchId: String) : NavKey

/**
 * Every route, for saving the back stack: when Android ends the app in the background, the same
 * screens come back (android-app spec, "The screen stack survives the app being ended").
 */
internal val routeModule = SerializersModule {
    polymorphic(NavKey::class) {
        subclass(PlayRoute::class)
        subclass(TournamentsRoute::class)
        subclass(StatsRoute::class)
        subclass(SetupRoute::class)
        subclass(MatchRoute::class)
        subclass(SummaryRoute::class)
        subclass(MatchDetailsRoute::class)
        subclass(SettingsRoute::class)
        subclass(LicencesRoute::class)
        subclass(LicenceTextRoute::class)
    }
}
