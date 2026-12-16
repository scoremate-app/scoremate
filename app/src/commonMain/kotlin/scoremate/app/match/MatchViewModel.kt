package scoremate.app.match

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import scoremate.app.AppGraph
import scoremate.app.PlayerName
import scoremate.app.board.BoardLayout
import scoremate.app.board.BoardMark
import scoremate.app.logWarning
import scoremate.app.namesOf
import scoremate.core.ApplyResult
import scoremate.core.Dart
import scoremate.core.InputMethod
import scoremate.core.Intent
import scoremate.core.Phase
import scoremate.core.Ratio
import scoremate.core.RejectionReason
import scoremate.core.RematchResult
import scoremate.store.Format
import scoremate.store.MatchStore
import scoremate.store.NewMatch
import scoremate.store.PlayerChoice
import scoremate.store.StartOutcome
import scoremate.store.StarterFoundBy
import scoremate.store.StoredMatch

/** One Side's card on the Match screen. */
data class SideCard(
    val name: PlayerName,
    val remaining: Int,
    val legsWon: Int,
    /** Sets won, or `null` when the Match has no Sets. */
    val setsWon: Int?,
    /** The Side to throw (or whose Match-winning Checkout awaits confirmation): large, on `primary-container`. */
    val active: Boolean,
    /** The Checkout route as a pill under the score, or `null`. */
    val route: List<Dart>?,
    /** This Side's own Visit, for the landscape card; portrait shows [MatchUiState.visit] instead. */
    val visit: VisitRow,
)

/**
 * The three Dart slots and the total, under the scores in portrait and on each Side's card in landscape
 * (match-screen spec, "The Visit row" and "Each landscape card shows its Side's Visit").
 */
data class VisitRow(
    val darts: List<Dart>,
    /** The Darts are the last finished Visit's, shown dimmed until the next Dart. */
    val finished: Boolean,
    val total: Int?,
    val busted: Boolean,
) {
    companion object {
        val EMPTY = VisitRow(emptyList(), finished = false, total = null, busted = false)
    }
}

/** What the summary shows of one Player. */
data class SummaryPlayer(val name: PlayerName, val threeDartAverage: Ratio?)

data class Summary(
    /** Legs, or Sets when the Match has Sets, of the Sides in Side order. */
    val result: List<Int>,
    val winner: PlayerName,
    val format: Format,
    val players: List<SummaryPlayer>,
    /** Who starts the Rematch. */
    val rematchStarter: PlayerName,
)

data class MatchUiState(
    val loaded: Boolean = false,
    /** The Match no longer exists. */
    val missing: Boolean = false,
    val phase: Phase = Phase.InProgress,
    val sides: List<SideCard> = emptyList(),
    val visit: VisitRow = VisitRow.EMPTY,
    val marks: List<BoardMark> = emptyList(),
    val canUndo: Boolean = false,
    /** Set while the Match-winning Checkout awaits confirmation: the Player who would win. */
    val pendingWinner: PlayerName? = null,
    val summary: Summary? = null,
    /** The last Dart could not be saved; shown once as a short message. */
    val notSaved: Boolean = false,
    /** The reaction to the last accepted Dart or confirmation; `null` after opening the Match or an Undo. */
    val feedback: Feedback? = null,
)

/**
 * A Match on the Match screen and its summary (match-screen spec). Inputs are worked through one at
 * a time: the core applies an intent, the store saves it, and only then does the screen show the new
 * state (design 5). If saving fails, the screen keeps the state before that input.
 */
class MatchViewModel(private val graph: AppGraph, private val matchId: String) : ViewModel() {
    private val _state = MutableStateFlow(MatchUiState())
    val state: StateFlow<MatchUiState> = _state.asStateFlow()

    private var stored: StoredMatch? = null
    private val inputs = Channel<Input>(Channel.UNLIMITED)
    private var startingRematch = false
    private var feedbackNumber = 0

    private sealed interface Input {
        data class Tap(val tap: BoardLayout.Tap) : Input
        data object Undo : Input
        data object Confirm : Input
        data object Abandon : Input
    }

    init {
        viewModelScope.launch {
            val loaded = withContext(graph.io) { graph.matches.load(matchId) }
            if (loaded == null) {
                _state.value = MatchUiState(loaded = true, missing = true)
                return@launch
            }
            show(loaded, feedback = null)
            for (input in inputs) handle(input)
        }
    }

    fun tap(tap: BoardLayout.Tap) {
        inputs.trySend(Input.Tap(tap))
    }

    fun undo() {
        inputs.trySend(Input.Undo)
    }

    fun confirm() {
        inputs.trySend(Input.Confirm)
    }

    fun abandon() {
        inputs.trySend(Input.Abandon)
    }

    fun notSavedShown() = _state.update { it.copy(notSaved = false) }

    /** The screen has started to play the current [Feedback]. */
    fun feedbackPlayed() = _state.update { it.copy(feedback = it.feedback?.copy(played = true)) }

    /** Starts the Rematch of this finished Match at once and passes its id to [onStarted]. */
    fun rematch(onStarted: (String) -> Unit) {
        val current = stored ?: return
        val setup = (current.match.rematch() as? RematchResult.Ready)?.setup ?: return
        if (startingRematch) return
        startingRematch = true
        val players = current.players.map { p ->
            if (p.profileId != null) PlayerChoice.Existing(p.profileId!!, p.name!!) else PlayerChoice.Guest(p.name)
        }
        val new = NewMatch(players, current.format, MatchStore.SIDE_IDS.indexOf(setup.starter), StarterFoundBy.Rematch)
        viewModelScope.launch {
            val outcome = withContext(graph.io) { graph.matches.start(new, graph.clock()) }
            startingRematch = false
            when (outcome) {
                is StartOutcome.Started -> onStarted(outcome.match.id)
                else -> logWarning(TAG, "Rematch not started: $outcome")
            }
        }
    }

    private suspend fun handle(input: Input) {
        val current = stored ?: return
        val at = graph.clock()
        val intent = when (input) {
            is Input.Tap -> Intent.ThrowDart(input.tap.dart, InputMethod.Board, input.tap.position, at)
            Input.Undo -> Intent.Undo(at)
            Input.Confirm -> Intent.ConfirmCheckout(at)
            Input.Abandon -> Intent.Abandon(at)
        }
        val next = when (val result = current.match.apply(intent)) {
            is ApplyResult.Accepted -> result.match
            is ApplyResult.Rejected -> {
                if (result.reason == RejectionReason.PositionMismatch && input is Input.Tap) {
                    // A bug in tap conversion (board-input spec, "A rejected position is a bug").
                    logWarning(TAG, "position mismatch: ${input.tap}")
                }
                return
            }
        }
        val saved = try {
            withContext(graph.io) { graph.matches.append(matchId, intent, next.state.phase) }
            true
        } catch (e: Exception) {
            logWarning(TAG, "intent not saved: $intent ($e)")
            false
        }
        if (saved) {
            val feedback = when (input) {
                is Input.Tap -> Feedback(++feedbackNumber, momentOf(current.match.state, next.state))
                Input.Confirm -> Feedback(++feedbackNumber, Moment.MatchWon)
                Input.Undo, Input.Abandon -> null
            }
            show(current.copy(match = next, lastPlayedAt = at), feedback)
        } else {
            _state.update { it.copy(notSaved = true) }
        }
    }

    private fun show(match: StoredMatch, feedback: Feedback?) {
        stored = match
        val state = match.match.state
        val names = namesOf(match.players)
        val hasSets = match.setup.setsToWin != null
        val active = state.sideToThrow
            ?: state.sides.firstOrNull { it.remaining == 0 }?.sideId.takeIf { state.phase == Phase.AwaitingConfirmation }
        val current = state.currentVisit
        val last = state.lastVisit
        val currentRow = VisitRow(current, finished = false, total = state.currentVisitPoints, busted = false)
        val lastRow = last?.let { VisitRow(it.darts, finished = true, total = it.points, busted = it.busted) }
        val sides = state.sides.mapIndexed { i, side ->
            SideCard(
                name = names[i],
                remaining = side.remaining,
                legsWon = side.legsWon,
                setsWon = if (hasSets) side.setsWon else null,
                active = side.sideId == active,
                route = if (side.sideId == state.sideToThrow) state.checkoutRoute else null,
                visit = when {
                    side.sideId == active && current.isNotEmpty() -> currentRow
                    side.sideId == last?.sideId && lastRow != null -> lastRow
                    else -> VisitRow.EMPTY
                },
            )
        }
        val throws = match.match.effectiveThrows
        val visit = if (current.isNotEmpty()) currentRow else lastRow ?: VisitRow.EMPTY
        // The last entries of the effective throws are the current Visit's; before them, the last Visit's.
        val marks = if (current.isNotEmpty()) {
            throws.takeLast(current.size).mapNotNull { t -> t.position?.let { BoardMark(it, dimmed = false) } }
        } else if (last != null) {
            throws.takeLast(last.darts.size).mapNotNull { t -> t.position?.let { BoardMark(it, dimmed = true) } }
        } else {
            emptyList()
        }
        val winnerName = { id: String -> names[match.players.indexOfFirst { it.sideId == id }] }
        val summary = if (state.phase == Phase.Finished) {
            val rematchStarter = (match.match.rematch() as RematchResult.Ready).setup.starter
            Summary(
                result = state.sides.map { if (hasSets) it.setsWon else it.legsWon },
                winner = winnerName(state.winner!!),
                format = match.format,
                players = match.players.mapIndexed { i, p ->
                    SummaryPlayer(names[i], state.player(p.playerId).threeDartAverage)
                },
                rematchStarter = winnerName(rematchStarter),
            )
        } else {
            null
        }
        _state.value = MatchUiState(
            loaded = true,
            phase = state.phase,
            sides = sides,
            visit = visit,
            marks = marks,
            canUndo = throws.isNotEmpty() && (state.phase == Phase.InProgress || state.phase == Phase.AwaitingConfirmation),
            pendingWinner = if (state.phase == Phase.AwaitingConfirmation) active?.let(winnerName) else null,
            summary = summary,
            feedback = feedback,
        )
    }

    private companion object {
        const val TAG = "ScoreMate"
    }
}
