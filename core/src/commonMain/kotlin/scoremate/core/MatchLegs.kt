package scoremate.core

/** One Visit as the details of a Match show it (match-history, "The Visits of a Leg"). */
data class VisitLog(
    val side: String,
    val playerId: String,
    val darts: List<Dart>,
    /** Points as the Visit scored them: 0 for a Bust, and nothing for Darts before the In Rule. */
    val points: Int,
    /** The Side's remaining score after the Visit; after a Bust, the score from before it. */
    val remainingAfter: Int,
    val busted: Boolean,
)

/** One Leg of a Match, as the details show it (match-history, "The Legs in the details"). */
data class LegLog(
    /** The Set, counted from 1; `null` when the Match has no Sets. */
    val setNumber: Int?,
    /** The Leg, counted from 1 within its Set, or within the Match without Sets. */
    val legNumber: Int,
    val starter: String,
    /** The Side that checked out, also before the Match-winning Checkout is confirmed; `null` while the Leg is open. */
    val winner: String?,
    /** The Darts the winner's Side needed, counted as for Best Leg; `null` without a winner. */
    val winnerDarts: Int?,
    val visits: List<VisitLog>,
)

/**
 * The Legs of [match] that have a Dart in it, from the same Visits as its figures, so the details
 * always agree with the figures and the score. A Leg that has just begun without a Dart is left out.
 */
internal fun legsOf(match: Match): List<LegLog> {
    val setup = match.setup
    val sideCount = setup.sides.size
    val firstStarter = setup.sides.indexOfFirst { it.id == setup.starter }
    val visits = visitsOf(recordDarts(setup, match.effectiveDarts))
    val legsWonInSet = IntArray(sideCount)
    var setNumber = 1
    var legNumber = 1
    // The Visits come in the order thrown, so the groups are already in Leg order.
    return visits.groupBy { it.leg }.map { (leg, legVisits) ->
        val winning = legVisits.lastOrNull { it.end == VisitEnd.Checkout }
        val log = LegLog(
            setNumber = if (setup.setsToWin == null) null else setNumber,
            legNumber = legNumber,
            starter = setup.sides[(firstStarter + leg) % sideCount].id,
            winner = winning?.let { setup.sides[it.side].id },
            winnerDarts = winning?.let { w -> legVisits.filter { it.side == w.side }.sumOf { it.darts } },
            visits = legVisits.map { visit ->
                val before = visit.records.first().remainingBefore
                VisitLog(
                    side = setup.sides[visit.side].id,
                    playerId = setup.sides[visit.side].playerId,
                    darts = visit.records.map { it.dart },
                    points = visit.points,
                    remainingAfter = before - visit.points,
                    busted = visit.end == VisitEnd.Bust,
                )
            },
        )
        // The next Leg's place: a new Set once a Side has won this one.
        if (winning != null) {
            if (++legsWonInSet[winning.side] == setup.legsToWin && setup.setsToWin != null) {
                setNumber++
                legNumber = 1
                legsWonInSet.fill(0)
            } else {
                legNumber++
            }
        }
        log
    }
}
