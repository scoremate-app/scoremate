package scoremate.app.match

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import scoremate.app.AppGraph
import scoremate.app.PlayerName
import scoremate.app.board.BoardLayout
import scoremate.app.board.BoardMark
import scoremate.app.logWarning
import scoremate.app.namesOf
import scoremate.core.ApplyResult
import scoremate.core.BoardPosition
import scoremate.core.Dart
import scoremate.core.InputMethod
import scoremate.core.Intent
import scoremate.core.Language
import scoremate.core.Phase
import scoremate.core.PlayerFigures
import scoremate.core.Ratio
import scoremate.core.RejectionReason
import scoremate.core.RematchResult
import scoremate.core.Ring
import scoremate.core.format
import scoremate.core.formatPercent
import scoremate.core.formatWhole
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

/** A row of the summary's table, in the order the table shows them (match-screen, "Rows of the figures table"). */
enum class Figure { ThreeDartAverage, CheckoutRate, FirstNineAverage, HighestCheckout, BestLeg, Count180, Count140, Count100, BedAndBreakfast }

/**
 * One Player's value in a row of the summary's table, formatted by the core: "–" for a figure without
 * a value. [detail] goes under it, as "3 / 8" under the Checkout rate. [darts] is set for Best Leg,
 * which the screen writes with the word for Darts.
 */
data class FigureValue(val text: String, val detail: String? = null, val darts: Int? = null)

/** A row of the summary's table: one value per Player, in Side order. */
data class SummaryRow(val figure: Figure, val values: List<FigureValue>)

data class Summary(
    /** Legs, or Sets when the Match has Sets, of the Sides in Side order. */
    val result: List<Int>,
    val winner: PlayerName,
    val format: Format,
    /** The Players' names and figures, in Side order. */
    val names: List<PlayerName>,
    val figures: List<PlayerFigures>,
    /** Who starts the Rematch. */
    val rematchStarter: PlayerName,
) {
    /**
     * The rows of the table, with every number written for [language] (match-screen, "The figures
     * table"). A count row is left out when it is 0 for every Player; the other rows are always there.
     */
    fun rows(language: Language): List<SummaryRow> = buildList {
        fun row(figure: Figure, value: (PlayerFigures) -> FigureValue) = add(SummaryRow(figure, figures.map(value)))
        fun ratio(value: Ratio?) = FigureValue(value?.format(language) ?: ABSENT)
        fun count(figure: Figure, count: (PlayerFigures) -> Int) {
            if (figures.any { count(it) > 0 }) row(figure) { FigureValue(formatWhole(count(it))) }
        }
        row(Figure.ThreeDartAverage) { ratio(it.threeDartAverage) }
        row(Figure.CheckoutRate) { p ->
            p.checkoutRate?.let { FigureValue(it.formatPercent(language), "${formatWhole(p.checkouts)} / ${formatWhole(p.checkoutAttempts)}") }
                ?: FigureValue(ABSENT)
        }
        row(Figure.FirstNineAverage) { ratio(it.firstNineAverage) }
        row(Figure.HighestCheckout) { FigureValue(it.highestCheckout?.let(::formatWhole) ?: ABSENT) }
        row(Figure.BestLeg) { p -> p.bestLeg?.let { FigureValue(formatWhole(it), darts = it) } ?: FigureValue(ABSENT) }
        count(Figure.Count180) { it.count180 }
        count(Figure.Count140) { it.count140 }
        count(Figure.Count100) { it.count100 }
        count(Figure.BedAndBreakfast) { it.bedAndBreakfast }
    }

    private companion object {
        /** Shown for a figure without a value, never 0 (match-screen, "The figures table"). */
        const val ABSENT = "–"
    }
}

data class MatchUiState(
    val loaded: Boolean = false,
    /** The Match no longer exists. */
    val missing: Boolean = false,
    val phase: Phase = Phase.InProgress,
    /** Board or Keypad input, as this device remembers it (match-storage spec). */
    val input: InputMethod = InputMethod.Board,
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

    private val _ring = MutableStateFlow(Ring.Single)

    /**
     * The ring chosen on the Keypad. Not part of [state], which a Dart replaces once it is saved: a
     * ring chosen in the meantime would be lost.
     */
    val ring: StateFlow<Ring> = _ring.asStateFlow()

    private var stored: StoredMatch? = null
    private val inputs = Channel<Input>(Channel.UNLIMITED)
    private val savingInputMethod = Mutex()
    private var startingRematch = false
    private var feedbackNumber = 0

    private sealed interface Input {
        data class Throw(val dart: Dart, val method: InputMethod, val position: BoardPosition?) : Input
        data object Undo : Input
        data object Confirm : Input
        data object Abandon : Input
    }

    init {
        viewModelScope.launch {
            // Together, so that the board is never shown before a remembered Keypad.
            val (loaded, method) = withContext(graph.io) { graph.matches.load(matchId) to graph.settings.inputMethod() }
            if (loaded == null) {
                _state.value = MatchUiState(loaded = true, missing = true)
                return@launch
            }
            show(loaded, feedback = null, method)
            for (input in inputs) handle(input)
        }
    }

    /** A tap on the board. */
    fun tap(tap: BoardLayout.Tap) {
        inputs.trySend(Input.Throw(tap.dart, InputMethod.Board, tap.position))
    }

    /** A tap on one of the Keypad's numbers: a Dart in the chosen [ring]. */
    fun tapNumber(number: Int) = tapKey(Dart(number, _ring.value))

    /** A tap on a key of the Keypad that gives [dart] whatever ring is chosen: 25, Bullseye or Miss. */
    fun tapKey(dart: Dart) {
        // At once and not when the Dart is saved, so the next tap never finds this Dart's ring.
        _ring.value = Ring.Single
        inputs.trySend(Input.Throw(dart, InputMethod.Keypad, position = null))
    }

    /** Chooses the ring of the next number on the Keypad, and ends a Moment that may cover a key. */
    fun chooseRing(ring: Ring) {
        if (_state.value.phase != Phase.InProgress) return
        _ring.value = ring
        // One that the screen has not taken up yet keeps its haptic.
        _state.update { if (it.feedback?.moment != null && it.feedback.played) it.copy(feedback = null) else it }
    }

    /**
     * Switches between Board and Keypad input at once, and remembers the choice for this device. If
     * that fails, the switch still holds for this screen.
     */
    fun switchInput() {
        if (!_state.value.loaded) return
        _ring.value = Ring.Single
        _state.update { it.copy(input = if (it.input == InputMethod.Board) InputMethod.Keypad else InputMethod.Board) }
        viewModelScope.launch {
            // One at a time, each with the newest choice: the last one wins, also after quick switches.
            savingInputMethod.withLock {
                val method = _state.value.input
                try {
                    withContext(graph.io) { graph.settings.setInputMethod(method) }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    logWarning(TAG, "input method not saved: $method ($e)")
                }
            }
        }
    }

    fun undo() {
        _ring.value = Ring.Single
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
            is Input.Throw -> Intent.ThrowDart(input.dart, input.method, input.position, at)
            Input.Undo -> Intent.Undo(at)
            Input.Confirm -> Intent.ConfirmCheckout(at)
            Input.Abandon -> Intent.Abandon(at)
        }
        val next = when (val result = current.match.apply(intent)) {
            is ApplyResult.Accepted -> result.match
            is ApplyResult.Rejected -> {
                if (result.reason == RejectionReason.PositionMismatch) {
                    // A bug in tap conversion (board-input spec, "A rejected position is a bug").
                    logWarning(TAG, "position mismatch: $input")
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
                is Input.Throw -> Feedback(++feedbackNumber, momentOf(current.match.state, next.state))
                Input.Confirm -> Feedback(++feedbackNumber, Moment.MatchWon)
                Input.Undo, Input.Abandon -> null
            }
            show(current.copy(match = next, lastPlayedAt = at), feedback)
        } else {
            _state.update { it.copy(notSaved = true) }
        }
    }

    private fun show(match: StoredMatch, feedback: Feedback?, method: InputMethod = _state.value.input) {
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
                names = names,
                figures = match.players.map { match.match.figures.player(it.playerId) },
                rematchStarter = winnerName(rematchStarter),
            )
        } else {
            null
        }
        _state.value = MatchUiState(
            loaded = true,
            phase = state.phase,
            input = method,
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
