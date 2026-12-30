package scoremate.store

import scoremate.core.BoardPosition
import scoremate.core.Dart
import scoremate.core.Intent
import scoremate.core.Match
import scoremate.core.MatchSetup
import scoremate.core.Phase
import scoremate.core.ProfileNames
import scoremate.core.RestoreResult
import scoremate.core.Side
import scoremate.core.StartResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import scoremate.store.db.Intents
import scoremate.store.db.Matches
import scoremate.store.db.ScoreMateDatabase
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/**
 * Keeps Matches on the device (match-storage spec): every accepted intent is appended at once,
 * and a Match is always rebuilt by replaying its intents through the core.
 */
@OptIn(ExperimentalUuidApi::class)
class MatchStore(
    private val db: ScoreMateDatabase,
    private val newId: () -> String = { Uuid.random().toString() },
) {
    private val queries get() = db.matchQueries

    private val _version = MutableStateFlow(0L)

    /**
     * Raised after every write that changes a Match: a start, an appended intent and a deletion. A
     * screen that keeps what it read compares it, to know whether to read again (stats-tab design 4).
     */
    val version: StateFlow<Long> = _version.asStateFlow()

    private fun changed() {
        _version.value++
    }

    /**
     * Starts a Match in one transaction: new Profiles, the Match and its Sides. If a new Profile's
     * name or the setup is refused, nothing is saved.
     */
    fun start(new: NewMatch, now: Long): StartOutcome = startInTransaction(new, now).also { if (it is StartOutcome.Started) changed() }

    private fun startInTransaction(new: NewMatch, now: Long): StartOutcome = db.transactionWithResult {
        val players = new.players.mapIndexed { index, choice ->
            val sideId = SIDE_IDS[index]
            when (choice) {
                is PlayerChoice.Existing -> MatchPlayer(sideId, choice.profileId, choice.profileId, choice.name)
                is PlayerChoice.NewProfile -> {
                    val rejection = ProfileNames.check(choice.name, db.profileQueries.allNames().executeAsList())
                    if (rejection != null) rollback(StartOutcome.NameRejected(choice.name, rejection))
                    val name = ProfileNames.tidy(choice.name)
                    val id = newId()
                    db.profileQueries.insert(id, name, ProfileNames.key(name), now)
                    MatchPlayer(sideId, id, id, name)
                }
                is PlayerChoice.Guest -> MatchPlayer(sideId, newId(), null, choice.name?.let(ProfileNames::tidy)?.ifEmpty { null })
            }
        }
        val format = new.format
        val setup = MatchSetup(
            startScore = format.startScore,
            legsToWin = format.legsToWin,
            setsToWin = format.setsToWin,
            inRule = format.inRule,
            outRule = format.outRule,
            sides = players.map { Side(it.sideId, it.playerId) },
            starter = SIDE_IDS[new.starterIndex],
        )
        val match = when (val started = Match.start(setup)) {
            is StartResult.Started -> started.match
            is StartResult.Rejected -> rollback(StartOutcome.SetupRejected(started.reasons))
        }
        val id = newId()
        queries.insertMatch(
            id, setup.startScore.toLong(), setup.legsToWin.toLong(), setup.setsToWin?.toLong(),
            Codec.inRule(setup.inRule), Codec.outRule(setup.outRule), setup.starter,
            Codec.starterFoundBy(new.starterFoundBy), now, now, Codec.phase(match.state.phase),
        )
        players.forEachIndexed { position, p ->
            queries.insertSide(id, position.toLong(), p.sideId, p.playerId, p.profileId, if (p.isGuest) p.name else null)
        }
        StartOutcome.Started(StoredMatch(id, players, new.starterFoundBy, now, now, match))
    }

    /**
     * Appends an accepted [intent] to Match [matchId], together with the [phase] it led to, in one
     * transaction. Throws if the write fails; then nothing is saved.
     */
    fun append(matchId: String, intent: Intent, phase: Phase) {
        appendInTransaction(matchId, intent, phase)
        changed()
    }

    private fun appendInTransaction(matchId: String, intent: Intent, phase: Phase) = db.transaction {
        val seq = queries.intentCount(matchId).executeAsOne()
        when (intent) {
            is Intent.ThrowDart -> queries.insertIntent(
                matchId, seq, KIND_DART, intent.dart.segment.toLong(), Codec.ring(intent.dart.ring),
                Codec.input(intent.input), intent.position?.x?.toLong(), intent.position?.y?.toLong(), intent.at,
            )
            is Intent.Undo -> queries.insertIntent(matchId, seq, KIND_UNDO, null, null, null, null, null, intent.at)
            is Intent.ConfirmCheckout -> queries.insertIntent(matchId, seq, KIND_CONFIRM, null, null, null, null, null, intent.at)
            is Intent.Abandon -> queries.insertIntent(matchId, seq, KIND_ABANDON, null, null, null, null, null, intent.at)
        }
        queries.afterIntent(intent.at, Codec.phase(phase), matchId)
    }

    /** The Match [id], rebuilt by replay, or `null` if there is none. */
    fun load(id: String): StoredMatch? {
        val row = queries.byId(id).executeAsOneOrNull() ?: return null
        val players = queries.sidesOf(id).executeAsList().map {
            MatchPlayer(it.side_id, it.player_id, it.profile_id, it.profile_name ?: it.guest_name)
        }
        return rebuild(row, players, queries.intentsOf(id).executeAsList())
    }

    /**
     * Every finished Match in which Profile [profileId] played, rebuilt by replay, with the Player who
     * is the Profile in it (match-storage, "A Profile's finished Matches"). Reads the Matches and their
     * Sides in one query each, then the intents Match by Match, and changes nothing. One query for all
     * intents is slower on Android, where a result far larger than the cursor window is read in pieces
     * (match-figures design 6).
     */
    fun finishedMatchesOf(profileId: String): List<ProfileMatch> {
        val rows = queries.finishedOf(profileId).executeAsList()
        val players = queries.sidesOfFinished(profileId).executeAsList().groupBy({ it.match_id }) {
            MatchPlayer(it.side_id, it.player_id, it.profile_id, it.profile_name ?: it.guest_name)
        }
        return rows.map { row ->
            val stored = rebuild(row, players.getValue(row.id), queries.intentsOf(row.id).executeAsList())
            ProfileMatch(stored, stored.players.first { it.profileId == profileId }.playerId)
        }
    }

    /**
     * Every Match in which Profile [profileId] played, open, finished and abandoned, rebuilt by replay,
     * with the Player who is the Profile in it, the most recently played first (match-storage, "All
     * Matches of a Profile"). Read like [finishedMatchesOf], and changes nothing.
     */
    fun matchesOf(profileId: String): List<ProfileMatch> =
        rebuildAll(
            queries.matchesOfProfile(profileId).executeAsList(),
            queries.sidesOfProfileMatches(profileId).executeAsList().map {
                SidePlayer(it.match_id, MatchPlayer(it.side_id, it.player_id, it.profile_id, it.profile_name ?: it.guest_name))
            },
        )
            .map { stored -> ProfileMatch(stored, stored.players.first { it.profileId == profileId }.playerId) }

    /**
     * Every Match of the offline Space, in any phase and also without a Profile, rebuilt by replay,
     * the most recently played first (match-storage, "Every Match of the device").
     */
    fun allMatches(): List<StoredMatch> =
        rebuildAll(
            queries.allMatches().executeAsList(),
            queries.allSides().executeAsList().map {
                SidePlayer(it.match_id, MatchPlayer(it.side_id, it.player_id, it.profile_id, it.profile_name ?: it.guest_name))
            },
        )

    /**
     * Deletes the finished or abandoned Match [matchId] with its Sides and intents, in one transaction
     * (match-storage, "Deleting a Match"). Returns whether it was deleted: an open Match, or one that
     * does not exist, is left as it is. Throws if the write fails; then nothing is deleted.
     */
    fun delete(matchId: String): Boolean = db.transactionWithResult {
        val phase = queries.byId(matchId).executeAsOneOrNull()?.phase
        if (phase != Codec.phase(Phase.Finished) && phase != Codec.phase(Phase.Abandoned)) return@transactionWithResult false
        queries.deleteIntentsOf(matchId)
        queries.deleteSidesOf(matchId)
        queries.deleteMatch(matchId)
        true
    }.also { if (it) changed() }

    private class SidePlayer(val matchId: String, val player: MatchPlayer)

    private fun rebuildAll(rows: List<Matches>, sides: List<SidePlayer>): List<StoredMatch> {
        val players = sides.groupBy({ it.matchId }) { it.player }
        return rows.map { row -> rebuild(row, players.getValue(row.id), queries.intentsOf(row.id).executeAsList()) }
    }

    private fun rebuild(row: Matches, players: List<MatchPlayer>, storedIntents: List<Intents>): StoredMatch {
        val id = row.id
        val setup = MatchSetup(
            startScore = row.start_score.toInt(),
            legsToWin = row.legs_to_win.toInt(),
            setsToWin = row.sets_to_win?.toInt(),
            inRule = Codec.inRule(row.in_rule),
            outRule = Codec.outRule(row.out_rule),
            sides = players.map { Side(it.sideId, it.playerId) },
            starter = row.starter_side,
        )
        val intents = storedIntents.map { stored ->
            when (stored.kind) {
                KIND_DART -> Intent.ThrowDart(
                    dart = Dart(stored.segment!!.toInt(), Codec.ring(stored.ring!!)),
                    input = Codec.input(stored.input!!),
                    position = stored.x?.let { x -> BoardPosition(x.toInt(), stored.y!!.toInt()) },
                    at = stored.at,
                )
                KIND_UNDO -> Intent.Undo(stored.at)
                KIND_CONFIRM -> Intent.ConfirmCheckout(stored.at)
                KIND_ABANDON -> Intent.Abandon(stored.at)
                else -> error("unknown intent kind ${stored.kind} in Match $id")
            }
        }
        val match = when (val result = Match.restore(setup, intents)) {
            is RestoreResult.Restored -> result.match
            is RestoreResult.SetupRejected -> error("stored Match $id has an invalid setup")
            is RestoreResult.Rejected ->
                error("stored intent ${storedIntents[result.index].seq} of Match $id is rejected: ${result.reason}")
        }
        return StoredMatch(id, players, Codec.starterFoundBy(row.starter_found_by), row.started_at, row.last_played_at, match)
    }

    /** The open Matches (neither finished nor abandoned), the most recently played first. */
    fun openMatches(): List<StoredMatch> = queries.openIds().executeAsList().mapNotNull(::load)

    /** The cached phase of every stored Match, by id, for checking it against replay. */
    internal fun cachedPhases(): Map<String, String> =
        queries.allIds().executeAsList().associateWith { queries.byId(it).executeAsOne().phase }

    /** The setup of the most recently started Match, or `null` if no Match was ever started. */
    fun rememberedSetup(): RememberedSetup? {
        val latest = queries.latestStarted().executeAsOneOrNull()?.let(::load) ?: return null
        val starterFoundBy = queries.latestStarterChoice().executeAsOneOrNull()?.let(Codec::starterFoundBy) ?: StarterFoundBy.Draw
        val players = latest.players.map { p ->
            if (p.profileId != null) PlayerChoice.Existing(p.profileId, p.name!!) else PlayerChoice.Guest(p.name)
        }
        return RememberedSetup(players, latest.format, starterFoundBy)
    }

    companion object {
        /** Side ids in Side order. */
        val SIDE_IDS = listOf("A", "B")

        private const val KIND_DART = "dart"
        private const val KIND_UNDO = "undo"
        private const val KIND_CONFIRM = "confirm"
        private const val KIND_ABANDON = "abandon"
    }
}
