package scoremate.app.nav

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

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
