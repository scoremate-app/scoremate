package scoremate.app.setup

import androidx.lifecycle.SavedStateHandle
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
import scoremate.app.namesOfChoices
import scoremate.core.InRule
import scoremate.core.NameRejection
import scoremate.core.OutRule
import scoremate.core.ProfileNames
import scoremate.store.Format
import scoremate.store.NewMatch
import scoremate.store.PlayerChoice
import scoremate.store.Profile
import scoremate.store.StartOutcome
import scoremate.store.StarterFoundBy

/** The player sheet for one Side (match-setup spec, "Picking a Player"). */
data class PlayerSheet(
    /** 0 for Player 1, 1 for Player 2. */
    val side: Int,
    val query: String = "",
    /** The Profiles to offer: narrowed by [query], without the other Side's Profile, most recently played first. */
    val profiles: List<Profile> = emptyList(),
    /** The Profile this Side has now, marked in the list. */
    val chosenProfileId: String? = null,
    /** The tidied typed name, when it can become a new Profile. */
    val newProfileName: String? = null,
    /** The typed name is longer than a Profile name may be. */
    val tooLong: Boolean = false,
    /** The name a Guest would get from [query]; `null` for an unnamed Guest. */
    val guestName: String? = null,
)

data class SetupUiState(
    val loaded: Boolean = false,
    /** The chosen Players in Side order; `null` where none is chosen yet. */
    val players: List<PlayerChoice?> = listOf(null, null),
    val startScore: Int = Format.DEFAULT.startScore,
    val legsToWin: Int = Format.DEFAULT.legsToWin,
    /** Sets to win, or `null` while Sets are off. */
    val setsToWin: Int? = null,
    val inRule: InRule = Format.DEFAULT.inRule,
    val outRule: OutRule = Format.DEFAULT.outRule,
    /** [StarterFoundBy.Draw] or [StarterFoundBy.BullOff]. */
    val starterFoundBy: StarterFoundBy = StarterFoundBy.Draw,
    val sheet: PlayerSheet? = null,
    /** True while the app asks who won the Bull-off. */
    val askingBullOff: Boolean = false,
) {
    val names: List<PlayerName?> get() = namesOfChoices(players)
    val canStart: Boolean get() = players.all { it != null }
    val format: Format get() = Format(startScore, legsToWin, setsToWin, inRule, outRule)
}

/**
 * The Setup screen (match-setup spec). It is pre-filled with the remembered setup, and its choices
 * live in [saved], so they survive Android ending the app. Nothing is stored before "Starten".
 */
class SetupViewModel(private val graph: AppGraph, private val saved: SavedStateHandle) : ViewModel() {
    private val _state = MutableStateFlow(SetupUiState())
    val state: StateFlow<SetupUiState> = _state.asStateFlow()

    private var profiles: List<Profile> = emptyList()
    private var starting = false

    init {
        viewModelScope.launch {
            val (remembered, all) = withContext(graph.io) {
                graph.matches.rememberedSetup() to graph.profiles.recentFirst()
            }
            profiles = all
            val restored = restore()
            _state.value = restored ?: SetupUiState(
                loaded = true,
                players = remembered?.players ?: listOf(null, null),
                startScore = remembered?.format?.startScore ?: Format.DEFAULT.startScore,
                legsToWin = remembered?.format?.legsToWin ?: Format.DEFAULT.legsToWin,
                setsToWin = remembered?.format?.setsToWin,
                inRule = remembered?.format?.inRule ?: Format.DEFAULT.inRule,
                outRule = remembered?.format?.outRule ?: Format.DEFAULT.outRule,
                starterFoundBy = remembered?.starterFoundBy ?: StarterFoundBy.Draw,
            )
            save()
        }
    }

    fun setStartScore(score: Int) = change { it.copy(startScore = score) }

    fun setLegsToWin(legs: Int) = change { it.copy(legsToWin = legs) }

    /** Switches Sets on (First to [DEFAULT_SETS] Sets) or off. */
    fun toggleSets() = change { it.copy(setsToWin = if (it.setsToWin == null) DEFAULT_SETS else null) }

    fun setSetsToWin(sets: Int) = change { it.copy(setsToWin = sets) }

    fun setInRule(rule: InRule) = change { it.copy(inRule = rule) }

    fun setOutRule(rule: OutRule) = change { it.copy(outRule = rule) }

    fun setStarterFoundBy(by: StarterFoundBy) = change { it.copy(starterFoundBy = by) }

    fun openSheet(side: Int) = _state.update { it.copy(sheet = sheetFor(it, side, "")) }

    fun closeSheet() = _state.update { it.copy(sheet = null) }

    fun type(query: String) = _state.update { s -> s.copy(sheet = s.sheet?.let { sheetFor(s, it.side, query) }) }

    fun chooseProfile(profile: Profile) = choose(PlayerChoice.Existing(profile.id, profile.name))

    fun chooseNewProfile() {
        val name = _state.value.sheet?.newProfileName ?: return
        choose(PlayerChoice.NewProfile(name))
    }

    fun chooseGuest() {
        val sheet = _state.value.sheet ?: return
        if (sheet.tooLong) return
        choose(PlayerChoice.Guest(sheet.guestName))
    }

    /** "Starten": with a draw, starts at once; with a Bull-off, first asks who won it. */
    fun start(onStarted: (String) -> Unit) {
        val s = _state.value
        if (!s.canStart) return
        if (s.starterFoundBy == StarterFoundBy.BullOff) {
            _state.update { it.copy(askingBullOff = true) }
        } else {
            launchStart(graph.random.nextInt(s.players.size), onStarted)
        }
    }

    fun bullOffWonBy(sideIndex: Int, onStarted: (String) -> Unit) {
        _state.update { it.copy(askingBullOff = false) }
        launchStart(sideIndex, onStarted)
    }

    fun cancelBullOff() = _state.update { it.copy(askingBullOff = false) }

    private fun launchStart(starterIndex: Int, onStarted: (String) -> Unit) {
        val s = _state.value
        if (starting || !s.canStart) return
        starting = true
        viewModelScope.launch {
            val new = NewMatch(s.players.map { it!! }, s.format, starterIndex, s.starterFoundBy)
            val outcome = withContext(graph.io) { graph.matches.start(new, graph.clock()) }
            starting = false
            when (outcome) {
                is StartOutcome.Started -> onStarted(outcome.match.id)
                else -> logWarning("ScoreMate", "Match not started: $outcome")
            }
        }
    }

    private fun choose(choice: PlayerChoice) = change { s ->
        val side = s.sheet?.side ?: return@change s
        s.copy(players = s.players.mapIndexed { i, p -> if (i == side) choice else p }, sheet = null)
    }

    private fun sheetFor(state: SetupUiState, side: Int, query: String): PlayerSheet {
        val other = state.players[1 - side]
        val hidden = (other as? PlayerChoice.Existing)?.profileId
        val key = ProfileNames.key(query)
        val offered = profiles
            .filter { it.id != hidden && ProfileNames.key(it.name).contains(key) }
            // A Profile with exactly the typed name comes first.
            .sortedBy { if (ProfileNames.key(it.name) == key) 0 else 1 }
        // A name typed for the other Side is taken too, as it becomes a Profile at the start.
        val taken = profiles.map { it.name } + listOfNotNull((other as? PlayerChoice.NewProfile)?.name)
        val rejection = ProfileNames.check(query, taken)
        val tidy = ProfileNames.tidy(query)
        return PlayerSheet(
            side = side,
            query = query,
            profiles = offered,
            chosenProfileId = (state.players[side] as? PlayerChoice.Existing)?.profileId,
            newProfileName = if (rejection == null) tidy else null,
            tooLong = rejection == NameRejection.TooLong,
            guestName = tidy.ifEmpty { null },
        )
    }

    private fun change(transform: (SetupUiState) -> SetupUiState) {
        _state.update(transform)
        save()
    }

    // The choices are kept as plain values in the SavedStateHandle.

    private fun save() {
        val s = _state.value
        if (!s.loaded) return
        saved[KEY_LOADED] = true
        s.players.forEachIndexed { i, p -> saved["$KEY_PLAYER$i"] = encode(p) }
        saved[KEY_START] = s.startScore
        saved[KEY_LEGS] = s.legsToWin
        saved[KEY_SETS] = s.setsToWin ?: 0
        saved[KEY_IN] = s.inRule.name
        saved[KEY_OUT] = s.outRule.name
        saved[KEY_STARTER] = s.starterFoundBy.name
    }

    private fun restore(): SetupUiState? {
        if (saved.get<Boolean>(KEY_LOADED) != true) return null
        return SetupUiState(
            loaded = true,
            players = (0..1).map { decode(saved.get<String>("$KEY_PLAYER$it") ?: "") },
            startScore = saved[KEY_START] ?: Format.DEFAULT.startScore,
            legsToWin = saved[KEY_LEGS] ?: Format.DEFAULT.legsToWin,
            setsToWin = (saved.get<Int>(KEY_SETS) ?: 0).takeIf { it > 0 },
            inRule = InRule.valueOf(saved[KEY_IN] ?: Format.DEFAULT.inRule.name),
            outRule = OutRule.valueOf(saved[KEY_OUT] ?: Format.DEFAULT.outRule.name),
            starterFoundBy = StarterFoundBy.valueOf(saved[KEY_STARTER] ?: StarterFoundBy.Draw.name),
        )
    }

    private fun encode(choice: PlayerChoice?): String = when (choice) {
        null -> ""
        is PlayerChoice.Existing -> "E${choice.profileId}$SEPARATOR${choice.name}"
        is PlayerChoice.NewProfile -> "N${choice.name}"
        is PlayerChoice.Guest -> "G${choice.name ?: ""}"
    }

    private fun decode(text: String): PlayerChoice? = when (text.firstOrNull()) {
        'E' -> text.drop(1).split(SEPARATOR, limit = 2).let { PlayerChoice.Existing(it[0], it[1]) }
        'N' -> PlayerChoice.NewProfile(text.drop(1))
        'G' -> PlayerChoice.Guest(text.drop(1).ifEmpty { null })
        else -> null
    }

    companion object {
        /** Sets to win when Sets are switched on. */
        const val DEFAULT_SETS = 3

        /** The Start scores behind "Mehr": 101 to 1001 in steps of 100. */
        val ALL_START_SCORES = (1..10).map { it * 100 + 1 }

        /** The Start scores with their own chip. */
        val CHIP_START_SCORES = listOf(301, 501, 701)

        private const val SEPARATOR = '\u001F'
        private const val KEY_LOADED = "setup.loaded"
        private const val KEY_PLAYER = "setup.player"
        private const val KEY_START = "setup.start"
        private const val KEY_LEGS = "setup.legs"
        private const val KEY_SETS = "setup.sets"
        private const val KEY_IN = "setup.in"
        private const val KEY_OUT = "setup.out"
        private const val KEY_STARTER = "setup.starter"
    }
}
