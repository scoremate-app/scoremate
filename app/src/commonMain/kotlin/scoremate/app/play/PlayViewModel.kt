package scoremate.app.play

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import scoremate.app.AppGraph
import scoremate.app.PlayerName
import scoremate.app.logWarning
import scoremate.app.namesOf
import scoremate.app.namesOfChoices
import scoremate.core.Phase
import scoremate.store.Format
import scoremate.store.NewMatch
import scoremate.store.RememberedSetup
import scoremate.store.StartOutcome
import scoremate.store.StarterFoundBy
import scoremate.store.StoredMatch

/** An open Match as Play shows it. */
data class OpenMatchItem(
    val id: String,
    val names: List<PlayerName>,
    val legsWon: List<Int>,
    /** Sets won per Side, or `null` when the Match has no Sets. */
    val setsWon: List<Int>?,
    val legNumber: Int,
    val setNumber: Int?,
    /** The Player to throw, or `null` while the Match-winning Checkout awaits confirmation. */
    val toThrow: PlayerName?,
)

/** "Wie zuletzt": the Players and format of the most recently started Match. */
data class LastTimeItem(
    val names: List<PlayerName>,
    val format: Format,
    val starterFoundBy: StarterFoundBy,
)

data class PlayUiState(
    val loaded: Boolean = false,
    /** The open Matches, the most recently played first: the first is the "Fortsetzen" card. */
    val open: List<OpenMatchItem> = emptyList(),
    val lastTime: LastTimeItem? = null,
    /** True while the app asks who won the Bull-off for "Wie zuletzt". */
    val askingBullOff: Boolean = false,
)

/** The Play screen (play-screen spec). */
class PlayViewModel(private val graph: AppGraph) : ViewModel() {
    private val _state = MutableStateFlow(PlayUiState())
    val state: StateFlow<PlayUiState> = _state.asStateFlow()

    private var remembered: RememberedSetup? = null
    private var starting = false

    /** Reads the open Matches and the remembered setup again; called whenever Play is shown. */
    fun refresh() {
        viewModelScope.launch {
            val (open, setup) = withContext(graph.io) { graph.matches.openMatches() to graph.matches.rememberedSetup() }
            remembered = setup
            _state.update {
                it.copy(
                    loaded = true,
                    open = open.map(::itemOf),
                    lastTime = setup?.let { s ->
                        LastTimeItem(namesOfChoices(s.players).map { name -> name!! }, s.format, s.starterFoundBy)
                    },
                )
            }
        }
    }

    /**
     * "Wie zuletzt": with a draw, starts at once with a drawn Starter; with a Bull-off, first asks
     * who won it.
     */
    fun startLikeLastTime(onStarted: (String) -> Unit) {
        val setup = remembered ?: return
        if (setup.starterFoundBy == StarterFoundBy.BullOff) {
            _state.update { it.copy(askingBullOff = true) }
        } else {
            start(setup, graph.random.nextInt(setup.players.size), onStarted)
        }
    }

    /** The Side at [sideIndex] won the Bull-off for "Wie zuletzt". */
    fun bullOffWonBy(sideIndex: Int, onStarted: (String) -> Unit) {
        val setup = remembered ?: return
        _state.update { it.copy(askingBullOff = false) }
        start(setup, sideIndex, onStarted)
    }

    fun cancelBullOff() = _state.update { it.copy(askingBullOff = false) }

    private fun start(setup: RememberedSetup, starterIndex: Int, onStarted: (String) -> Unit) {
        if (starting) return
        starting = true
        viewModelScope.launch {
            val new = NewMatch(setup.players, setup.format, starterIndex, setup.starterFoundBy)
            val outcome = withContext(graph.io) { graph.matches.start(new, graph.clock()) }
            starting = false
            when (outcome) {
                is StartOutcome.Started -> onStarted(outcome.match.id)
                else -> logWarning(TAG, "like last time not started: $outcome")
            }
        }
    }

    private fun itemOf(stored: StoredMatch): OpenMatchItem {
        val state = stored.match.state
        val names = namesOf(stored.players)
        val toThrow = state.sideToThrow?.takeIf { state.phase == Phase.InProgress }?.let { side ->
            names[stored.players.indexOfFirst { it.sideId == side }]
        }
        return OpenMatchItem(
            id = stored.id,
            names = names,
            legsWon = state.sides.map { it.legsWon },
            setsWon = if (stored.setup.setsToWin == null) null else state.sides.map { it.setsWon },
            legNumber = state.legNumber,
            setNumber = state.setNumber,
            toThrow = toThrow,
        )
    }

    private companion object {
        const val TAG = "ScoreMate"
    }
}
