package scoremate.core

enum class Phase {
    InProgress,

    /** The last Dart is a Match-winning Checkout that has not been confirmed yet. */
    AwaitingConfirmation,
    Finished,

    /** Abandoned before it was finished: no winner, and nothing is accepted any more. */
    Abandoned,
}

data class SideState(
    val sideId: String,
    val playerId: String,
    val remaining: Int,
    /** Legs won in the current Set, or in the Match when it has no Sets. */
    val legsWon: Int,
    val setsWon: Int,
    /** Whether the Side has met the In Rule in the current Leg. */
    val isIn: Boolean,
)

/** A Visit that has ended: after its third Dart, a Bust or a Checkout. */
data class FinishedVisit(
    val sideId: String,
    val playerId: String,
    val darts: List<Dart>,
    /** Points the Visit scored; 0 when it busted. */
    val points: Int,
    val busted: Boolean,
)

/** Points and Darts a Player has to their name, as counted for the 3-Dart Average. */
data class PlayerTally(val playerId: String, val pointsScored: Long, val dartsCounted: Long) {
    /** Points per three Darts, exact; `null` when the Player has no Darts. */
    val threeDartAverage: Ratio?
        get() = if (dartsCounted == 0L) null else Ratio(pointsScored * 3, dartsCounted)
}

/** Everything derived from a Match's setup and its accepted intents. */
data class MatchState(
    val phase: Phase,
    /** Current Set number, or `null` when the Match has no Sets. */
    val setNumber: Int?,
    /** Current Leg number within the Set (or within the Match when it has no Sets). */
    val legNumber: Int,
    val legStarter: String,
    /** The Side to throw next; `null` unless the Match is in progress. */
    val sideToThrow: String?,
    /** Darts of the Visit in progress, including a pending Checkout Dart. */
    val currentVisit: List<Dart>,
    /** Points the Visit in progress has scored so far; Darts before getting in add nothing. */
    val currentVisitPoints: Int,
    /**
     * The most recently finished Visit that still counts, or `null` before any Visit has ended.
     * A Match-winning Checkout awaiting confirmation is still in [currentVisit].
     */
    val lastVisit: FinishedVisit?,
    val sides: List<SideState>,
    val players: List<PlayerTally>,
    /** Set only once the Match is finished. */
    val winner: String?,
    /**
     * The Checkout route for the Side to throw, from [CheckoutRoutes]: shown only while the Match is
     * in progress, the Side has met the In Rule, and its remaining score can be finished with the
     * Darts left in the Visit. Otherwise `null`.
     */
    val checkoutRoute: List<Dart>?,
) {
    fun side(id: String): SideState = sides.first { it.sideId == id }

    fun player(id: String): PlayerTally = players.first { it.playerId == id }
}
