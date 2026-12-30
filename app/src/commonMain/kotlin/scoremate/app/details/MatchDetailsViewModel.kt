package scoremate.app.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import scoremate.app.AppGraph
import scoremate.app.PlayerName
import scoremate.app.logWarning
import scoremate.app.namesOf
import scoremate.core.CalendarDay
import scoremate.core.LegLog
import scoremate.core.Phase
import scoremate.core.PlayerFigures
import scoremate.store.Format

/** One finished or abandoned Match as its details show it (match-history). */
data class MatchDetails(
    val matchId: String,
    /** The Players' names, ids of their Sides and figures, in Side order. */
    val names: List<PlayerName>,
    val sideIds: List<String>,
    val figures: List<PlayerFigures>,
    /** Sets won when the Match has Sets, otherwise Legs won, in Side order. */
    val score: List<Int>,
    val abandoned: Boolean,
    /** Only a finished or abandoned Match can be deleted (match-history, "Deleting a Match"). */
    val deletable: Boolean,
    /** The day the Match was last played, and today, for writing the date. */
    val day: CalendarDay,
    val today: CalendarDay,
    val format: Format,
    val legs: List<LegLog>,
) {
    /** The name of the Side [sideId]. */
    fun nameOf(sideId: String): PlayerName = names[sideIds.indexOf(sideId)]
}

data class MatchDetailsUiState(
    val details: MatchDetails? = null,
    /** The Match no longer exists, or could not be read. */
    val missing: Boolean = false,
)

/** Reads one Match for its details, once, away from the main thread (match-history; stats-tab design 6). */
class MatchDetailsViewModel(private val graph: AppGraph, private val matchId: String) : ViewModel() {
    private val _state = MutableStateFlow(MatchDetailsUiState())
    val state: StateFlow<MatchDetailsUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            _state.value = try {
                withContext(graph.io) { read() }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                logWarning(TAG, "Match details not read: ${e.message}")
                MatchDetailsUiState(missing = true)
            }
        }
    }

    private fun read(): MatchDetailsUiState {
        val stored = graph.matches.load(matchId) ?: return MatchDetailsUiState(missing = true)
        val match = stored.match
        val phase = match.state.phase
        val hasSets = stored.setup.setsToWin != null
        return MatchDetailsUiState(
            MatchDetails(
                matchId = stored.id,
                names = namesOf(stored.players),
                sideIds = stored.players.map { it.sideId },
                figures = stored.players.map { match.figures.player(it.playerId) },
                score = match.state.sides.map { if (hasSets) it.setsWon else it.legsWon },
                abandoned = phase == Phase.Abandoned,
                deletable = phase == Phase.Finished || phase == Phase.Abandoned,
                day = graph.dayOf(stored.lastPlayedAt),
                today = graph.dayOf(graph.clock()),
                format = stored.format,
                legs = match.legs,
            ),
        )
    }

    private companion object {
        const val TAG = "ScoreMate"
    }
}
