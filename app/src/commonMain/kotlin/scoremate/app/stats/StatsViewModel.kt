package scoremate.app.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlin.time.TimeSource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import scoremate.app.AppGraph
import scoremate.app.logInfo
import scoremate.app.logWarning
import scoremate.app.namesOf
import scoremate.core.CalendarDay
import scoremate.core.FigureRecord
import scoremate.core.Phase
import scoremate.core.ProfileFigures
import scoremate.store.Profile
import scoremate.store.ProfileMatch
import scoremate.store.StatsChoice
import scoremate.store.StoredMatch

data class StatsUiState(
    /** The page asked for: shown at once in the header, while its content may still be loading. */
    val selected: StatsChoice? = null,
    /** The sheet's entries after "Alle Matches": the most recently played Profile first. */
    val profiles: List<Profile> = emptyList(),
    /** The content last read. It is shown only while it belongs to [selected]. */
    val page: StatsPage? = null,
    /** Today, for writing the dates of [page]. */
    val today: CalendarDay? = null,
    /** A read has run longer than [StatsViewModel.INDICATOR_DELAY_MS]: the loading indicator shows. */
    val loading: Boolean = false,
) {
    /** The content of the page asked for, or `null` while it is not read yet. */
    val shown: StatsPage? get() = page?.takeIf { it.choice == selected }
}

/**
 * The Stats page (stats-screen; stats-tab design 3, 4, 7, 9). It lives as long as the activity, so
 * switching tabs keeps it. Each page is one read of its Matches, away from the main thread; it is
 * read again when the page is shown after a Match changed, or when another page is chosen.
 */
class StatsViewModel(private val graph: AppGraph) : ViewModel() {
    private val _state = MutableStateFlow(StatsUiState())
    val state: StateFlow<StatsUiState> = _state.asStateFlow()

    /** The choice made in the sheet while the app runs; it holds even when saving it failed. */
    private var chosen: StatsChoice? = null

    /** The [scoremate.store.MatchStore.version] the content was read at. */
    private var readAt: Long? = null
    private var reading: Job? = null

    /** The Stats page is shown: reads it when nothing is read yet or a Match changed since. */
    fun shown() {
        if (reading?.isActive == true) return
        if (readAt != graph.matches.version.value || _state.value.page == null) read()
    }

    /** A page was chosen in the sheet: shows it, and keeps the choice on the device (design 7). */
    fun choose(choice: StatsChoice) {
        chosen = choice
        _state.update { it.copy(selected = choice) }
        viewModelScope.launch {
            try {
                withContext(graph.io) { graph.settings.setStatsChoice(choice) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                logWarning(TAG, "Stats choice not saved: ${e.message}")
            }
        }
        read()
    }

    private fun read() {
        reading?.cancel()
        reading = viewModelScope.launch {
            val indicator = launch {
                delay(INDICATOR_DELAY_MS)
                _state.update { it.copy(loading = true) }
            }
            try {
                val version = graph.matches.version.value
                // The choice first, which is quick, so the header shows it while the page is read.
                val (choice, profiles) = withContext(graph.io) { resolve(chosen) }
                _state.update { it.copy(selected = choice, profiles = profiles) }
                val read = withContext(graph.io) { readPage(choice, profiles) }
                readAt = version
                _state.update { it.copy(page = read.page, today = read.today, loading = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                logWarning(TAG, "Stats not read: ${e.message}")
                _state.update { it.copy(loading = false) }
            } finally {
                indicator.cancel()
            }
        }
    }

    private class Read(val page: StatsPage, val today: CalendarDay)

    /** The page to show and the sheet's Profiles; runs on [AppGraph.io]. */
    private fun resolve(asked: StatsChoice?): Pair<StatsChoice, List<Profile>> {
        val profiles = graph.profiles.byLastMatch()
        // A chosen Profile that no longer exists counts as no choice (stats-screen, "Which page Stats opens on").
        fun valid(choice: StatsChoice?) = choice?.takeIf { it !is StatsChoice.OfProfile || profiles.any { p -> p.id == it.profileId } }
        val choice = valid(asked) ?: valid(graph.settings.statsChoice())
            ?: profiles.firstOrNull()?.let { StatsChoice.OfProfile(it.id) }
            ?: StatsChoice.AllMatches
        return choice to profiles
    }

    /** Reads and computes one page; runs on [AppGraph.io]. */
    private fun readPage(choice: StatsChoice, profiles: List<Profile>): Read {
        val start = TimeSource.Monotonic.markNow()
        val page = when (choice) {
            StatsChoice.AllMatches -> StatsPage.All(graph.matches.allMatches().map(::rowOfAll))
            is StatsChoice.OfProfile -> profilePage(profiles.first { it.id == choice.profileId })
        }
        logInfo(STATS_TAG, "stats ready in ${start.elapsedNow().inWholeMilliseconds} ms, ${page.rows.size} Matches")
        return Read(page, graph.dayOf(graph.clock()))
    }

    private fun profilePage(profile: Profile): StatsPage.OfProfile {
        val matches = graph.matches.matchesOf(profile.id)
        val summary = if (matches.none { it.stored.match.state.phase == Phase.Finished }) {
            null
        } else {
            val figures = ProfileFigures.of(matches.map { it.played })
            ProfileSummary(
                figures = figures,
                highestCheckout = figures.highestCheckout?.dated(),
                bestLeg = figures.bestLeg?.dated(),
                bestMatchAverage = figures.bestMatchAverage?.dated(),
                topCheckouts = figures.topCheckouts.map { it.dated() },
                doubles = figures.doubles.filter { it.attempts > 0 }.take(ProfileSummary.DOUBLE_ROWS),
            )
        }
        return StatsPage.OfProfile(profile, summary, matches.map(::rowOfProfile))
    }

    private fun <T> FigureRecord<T>.dated() = Dated(value, matchId, graph.dayOf(at))

    private fun rowOfProfile(played: ProfileMatch): HistoryRow {
        val stored = played.stored
        openRow(stored)?.let { return it }
        val own = stored.players.indexOfFirst { it.playerId == played.playerId }
        val names = namesOf(stored.players)
        val score = scoreOf(stored)
        return HistoryRow.Ended(
            matchId = stored.id,
            day = graph.dayOf(stored.lastPlayedAt),
            abandoned = stored.match.state.phase == Phase.Abandoned,
            names = names.filterIndexed { i, _ -> i != own },
            onProfilePage = true,
            score = listOf(score[own]) + score.filterIndexed { i, _ -> i != own },
            format = stored.format,
            average = stored.match.figures.player(played.playerId).threeDartAverage,
        )
    }

    private fun rowOfAll(stored: StoredMatch): HistoryRow = openRow(stored) ?: HistoryRow.Ended(
        matchId = stored.id,
        day = graph.dayOf(stored.lastPlayedAt),
        abandoned = stored.match.state.phase == Phase.Abandoned,
        names = namesOf(stored.players),
        onProfilePage = false,
        score = scoreOf(stored),
        format = stored.format,
        average = null,
    )

    /** The row of an open Match, or `null` when the Match is finished or abandoned. */
    private fun openRow(stored: StoredMatch): HistoryRow.Open? {
        val state = stored.match.state
        if (state.phase == Phase.Finished || state.phase == Phase.Abandoned) return null
        return HistoryRow.Open(
            matchId = stored.id,
            names = namesOf(stored.players),
            legNumber = state.legNumber,
            setNumber = state.setNumber,
            legsWon = state.sides.map { it.legsWon },
            setsWon = if (stored.setup.setsToWin == null) null else state.sides.map { it.setsWon },
        )
    }

    /** Sets won when the Match has Sets, otherwise Legs won, in Side order (match-history, rows). */
    private fun scoreOf(stored: StoredMatch): List<Int> = stored.match.state.sides.map { side ->
        if (stored.setup.setsToWin == null) side.legsWon else side.setsWon
    }

    companion object {
        /** A quicker read shows no indicator, so it does not flash (design 4). */
        const val INDICATOR_DELAY_MS = 300L

        /** The tag of the line that tells how long a page took (design 9). */
        const val STATS_TAG = "ScoreMate.Stats"

        private const val TAG = "ScoreMate"
    }
}
