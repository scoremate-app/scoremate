package scoremate.core

/** A Match a Profile played: the Match's id, the Match, and the Player who is the Profile in it. */
data class PlayedMatch(val id: String, val match: Match, val playerId: String)

/** A figure together with the Match it comes from and its time (profile-statistics, "Records"). */
data class FigureRecord<T>(val value: T, val matchId: String, val at: Long)

/** One point of the progression: one finished Match (profile-statistics, "Progression data"). */
data class ProgressionPoint(
    val matchId: String,
    val finishedAt: Long,
    val threeDartAverage: Ratio?,
    val firstNineAverage: Ratio?,
    /** `null` when the Player had no Checkout attempt in the Match. */
    val checkoutRate: Ratio?,
)

/**
 * A Profile's statistics over its finished Matches (profile-statistics). Every figure is computed
 * from the whole numbers of all counted Matches together, never as a mean of the Matches.
 */
data class ProfileFigures(
    val matchesPlayed: Int,
    val matchesWon: Int,
    val legsWon: Int,
    /** The Legs of the counted Matches that any Side won, in all Sets together. */
    val legsPlayed: Int,
    val pointsScored: Long,
    val dartsCounted: Long,
    val firstNinePoints: Long,
    val firstNineDarts: Long,
    val checkouts: Int,
    val checkoutAttempts: Int,
    val count100: Int,
    val count140: Int,
    val count180: Int,
    val bedAndBreakfast: Int,
    /** The best 3-Dart Average of a single Match, with the time the Match was finished. */
    val bestMatchAverage: FigureRecord<Ratio>?,
    /** The Highest Checkout, with the time of its Checkout Dart. */
    val highestCheckout: FigureRecord<Int>?,
    /** Best Leg in Darts, with the time of the Dart that won that Leg. */
    val bestLeg: FigureRecord<Int>?,
    /** The 5 highest Checkouts, highest first; between equal ones the newer first. */
    val topCheckouts: List<FigureRecord<Int>>,
    /** Over the Matches played with Double Out, in the order of match-statistics. */
    val doubles: List<DoubleTally>,
    /** The last 20 counted Matches, oldest first. */
    val progression: List<ProgressionPoint>,
    /** The last 300 Darts with a position, newest first. */
    val heatmap: List<PositionedDart>,
) {
    val threeDartAverage: Ratio? get() = average(pointsScored, dartsCounted)

    val firstNineAverage: Ratio? get() = average(firstNinePoints, firstNineDarts)

    val checkoutRate: Ratio? get() = if (checkoutAttempts == 0) null else Ratio(checkouts.toLong(), checkoutAttempts.toLong())

    companion object {
        const val TOP_CHECKOUTS = 5
        const val PROGRESSION_MATCHES = 20
        const val HEATMAP_DARTS = 300

        /**
         * The statistics of the Profile that is [PlayedMatch.playerId] in each of [matches]. Only finished
         * Matches count; the order of [matches] does not matter.
         */
        fun of(matches: List<PlayedMatch>): ProfileFigures {
            // Oldest first by the time the win was confirmed, then by id, so equal times stay stable.
            val counted = matches.filter { it.match.state.phase == Phase.Finished }
                .map { Counted(it, it.match.intents.last().at, it.match.figures.player(it.playerId)) }
                .sortedWith(compareBy<Counted> { it.finishedAt }.thenBy { it.played.id })
            val figures = counted.map { it.figures }

            // Events of several Matches in time order: by their own time, then by the Match's place, then as thrown.
            fun <T> chronological(events: List<Triple<Long, Int, T>>) =
                events.withIndex().sortedWith(compareBy<IndexedValue<Triple<Long, Int, T>>> { it.value.first }.thenBy { it.value.second }.thenBy { it.index })
                    .map { it.value }

            val checkoutEvents = chronological(
                counted.flatMapIndexed { place, c -> c.figures.checkoutVisits.map { Triple(it.at, place, FigureRecord(it.points, c.played.id, it.at)) } },
            ).map { it.third }
            // Highest first; between equal ones the newer, which is the later in time order.
            val byPoints = checkoutEvents.withIndex().sortedWith(compareByDescending<IndexedValue<FigureRecord<Int>>> { it.value.value }.thenByDescending { it.index }).map { it.value }

            val bestLeg = counted.withIndex().filter { it.value.figures.bestLeg != null }
                .sortedWith(compareBy<IndexedValue<Counted>> { it.value.figures.bestLeg }.thenByDescending { it.value.figures.bestLegAt }.thenByDescending { it.index })
                .firstOrNull()?.value?.let { FigureRecord(it.figures.bestLeg!!, it.played.id, it.figures.bestLegAt!!) }

            // Later Matches come later in `counted`, so maxWith keeps the last of equal averages.
            val bestAverage = counted.filter { it.figures.threeDartAverage != null }
                .let { list -> list.withIndex().maxWithOrNull(compareBy<IndexedValue<Counted>> { it.value.figures.threeDartAverage!! }.thenBy { it.index }) }
                ?.value?.let { FigureRecord(it.figures.threeDartAverage!!, it.played.id, it.finishedAt) }

            val doubles = counted.filter { it.played.match.setup.outRule == OutRule.Double }.flatMap { it.figures.doubles }
                .groupBy { it.segment }
                .map { (segment, tallies) -> DoubleTally(segment, tallies.sumOf { it.attempts }, tallies.sumOf { it.hits }) }
                .inListOrder()

            val heatmap = chronological(
                counted.flatMapIndexed { place, c -> c.figures.positionedDarts.map { Triple(it.at, place, it) } },
            ).map { it.third }.takeLast(HEATMAP_DARTS).reversed()

            return ProfileFigures(
                matchesPlayed = counted.size,
                matchesWon = counted.count { it.won },
                legsWon = figures.sumOf { it.legsWon },
                // Every Side has one Player, so the Players' Legs won add up to the Legs played.
                legsPlayed = counted.sumOf { c -> c.played.match.figures.players.sumOf { it.legsWon } },
                pointsScored = figures.sumOf { it.pointsScored },
                dartsCounted = figures.sumOf { it.dartsCounted },
                firstNinePoints = figures.sumOf { it.firstNinePoints },
                firstNineDarts = figures.sumOf { it.firstNineDarts },
                checkouts = figures.sumOf { it.checkouts },
                checkoutAttempts = figures.sumOf { it.checkoutAttempts },
                count100 = figures.sumOf { it.count100 },
                count140 = figures.sumOf { it.count140 },
                count180 = figures.sumOf { it.count180 },
                bedAndBreakfast = figures.sumOf { it.bedAndBreakfast },
                bestMatchAverage = bestAverage,
                highestCheckout = byPoints.firstOrNull(),
                bestLeg = bestLeg,
                topCheckouts = byPoints.take(TOP_CHECKOUTS),
                doubles = doubles,
                progression = counted.takeLast(PROGRESSION_MATCHES).map {
                    ProgressionPoint(it.played.id, it.finishedAt, it.figures.threeDartAverage, it.figures.firstNineAverage, it.figures.checkoutRate)
                },
                heatmap = heatmap,
            )
        }
    }
}

private class Counted(val played: PlayedMatch, val finishedAt: Long, val figures: PlayerFigures) {
    val won: Boolean get() = played.match.state.winner == played.match.setup.sides.first { it.playerId == played.playerId }.id
}
