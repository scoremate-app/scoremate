package scoremate.store

import scoremate.core.InRule
import scoremate.core.Match
import scoremate.core.MatchSetup
import scoremate.core.NameRejection
import scoremate.core.OutRule
import scoremate.core.PlayedMatch
import scoremate.core.RejectionReason

/** How the Starter of a Match's first Leg was found. */
enum class StarterFoundBy { Draw, BullOff, Rematch }

/** Who plays on a Side, as chosen on the Setup. */
sealed interface PlayerChoice {
    /** A Profile that already exists on the device. */
    data class Existing(val profileId: String, val name: String) : PlayerChoice

    /** A typed name that becomes a new Profile when the Match starts. */
    data class NewProfile(val name: String) : PlayerChoice

    /** A Guest, with an optional name that never becomes a Profile. */
    data class Guest(val name: String?) : PlayerChoice
}

/** The format and rules of a Match, without its Players. */
data class Format(
    val startScore: Int,
    val legsToWin: Int,
    val setsToWin: Int?,
    val inRule: InRule,
    val outRule: OutRule,
) {
    companion object {
        /** The fixed defaults for the very first Match (match-storage, "The setup is remembered"). */
        val DEFAULT = Format(501, 3, null, InRule.Straight, OutRule.Double)
    }
}

/** Everything needed to start a Match: two Players in Side order, the format and the Starter. */
data class NewMatch(
    val players: List<PlayerChoice>,
    val format: Format,
    /** Index into [players] of the Side that starts the first Leg. */
    val starterIndex: Int,
    val starterFoundBy: StarterFoundBy,
)

/** A Player of a stored Match. [name] is `null` only for an unnamed Guest. */
data class MatchPlayer(
    val sideId: String,
    val playerId: String,
    val profileId: String?,
    val name: String?,
) {
    val isGuest: Boolean get() = profileId == null
}

/** A Match as kept on the device, rebuilt by replaying its intents through the core. */
data class StoredMatch(
    val id: String,
    val players: List<MatchPlayer>,
    val starterFoundBy: StarterFoundBy,
    val startedAt: Long,
    val lastPlayedAt: Long,
    val match: Match,
) {
    val setup: MatchSetup get() = match.setup
    val format: Format get() = with(setup) { Format(startScore, legsToWin, setsToWin, inRule, outRule) }

    fun player(sideId: String): MatchPlayer = players.first { it.sideId == sideId }
}

/** The setup of the most recently started Match, for pre-filling the next one. */
data class RememberedSetup(
    val players: List<PlayerChoice>,
    val format: Format,
    /** Draw or Bull-off: a Rematch is never remembered as the way to find the Starter. */
    val starterFoundBy: StarterFoundBy,
)

sealed interface StartOutcome {
    data class Started(val match: StoredMatch) : StartOutcome

    /** A new Profile's name was refused, so nothing was saved. */
    data class NameRejected(val name: String, val reason: NameRejection) : StartOutcome

    /** The core refused the setup, so nothing was saved. */
    data class SetupRejected(val reasons: List<RejectionReason>) : StartOutcome
}

/** A finished Match of a Profile, with the Player who is the Profile in it. */
data class ProfileMatch(val stored: StoredMatch, val playerId: String) {
    /** What the core's ProfileFigures needs. */
    val played: PlayedMatch get() = PlayedMatch(stored.id, stored.match, playerId)
}
