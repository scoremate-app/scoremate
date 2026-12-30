package scoremate.core

/** Attempts and hits at one Double, under Double Out (match-statistics, "Checkout rate per Double"). */
data class DoubleTally(
    /** The Double's segment: 1–20, or 25 for the Bullseye. */
    val segment: Int,
    val attempts: Int,
    val hits: Int,
)

/** A Checkout Visit: its points and the time of its Checkout Dart. */
data class CheckoutVisit(val points: Int, val at: Long)

/** A Dart entered with a position, and when. */
data class PositionedDart(val position: BoardPosition, val at: Long)

/**
 * Everything match-statistics defines for one Player in one Match, as whole numbers. The derived
 * figures are exact [Ratio]s, `null` when there is nothing to compute them from.
 */
data class PlayerFigures(
    val playerId: String,
    /** Points and Darts as counted for the 3-Dart Average. */
    val pointsScored: Long,
    val dartsCounted: Long,
    /** Points and Darts of the Player's first three Visits in each Leg. */
    val firstNinePoints: Long,
    val firstNineDarts: Long,
    val checkoutAttempts: Int,
    /** Every Checkout Visit of the Player, in the order thrown. */
    val checkoutVisits: List<CheckoutVisit>,
    /** Darts of the Side's best won Leg, and the time of the Dart that won it; `null` without a won Leg. */
    val bestLeg: Int?,
    val bestLegAt: Long?,
    val legsWon: Int,
    val count100: Int,
    val count140: Int,
    val count180: Int,
    val bedAndBreakfast: Int,
    /** Ordered as match-statistics says: most attempts first, then the Double worth more. */
    val doubles: List<DoubleTally>,
    /** The Player's Darts that have a position, in the order thrown. */
    val positionedDarts: List<PositionedDart>,
) {
    val checkouts: Int get() = checkoutVisits.size

    val threeDartAverage: Ratio? get() = average(pointsScored, dartsCounted)

    val firstNineAverage: Ratio? get() = average(firstNinePoints, firstNineDarts)

    /** Checkouts per Checkout attempt; `null` without an attempt, 0 with attempts but no Checkout. */
    val checkoutRate: Ratio? get() = if (checkoutAttempts == 0) null else Ratio(checkouts.toLong(), checkoutAttempts.toLong())

    val highestCheckout: Int? get() = checkoutVisits.maxOfOrNull { it.points }
}

/** The figures of every Player of a Match (match-statistics). */
class MatchFigures internal constructor(val players: List<PlayerFigures>) {
    fun player(id: String): PlayerFigures = players.first { it.playerId == id }
}

internal fun average(points: Long, darts: Long): Ratio? = if (darts == 0L) null else Ratio(points * 3, darts)

/** Orders Doubles as match-statistics says: most attempts first, then the Double worth more points. */
internal fun List<DoubleTally>.inListOrder(): List<DoubleTally> =
    filter { it.attempts > 0 }.sortedWith(compareByDescending<DoubleTally> { it.attempts }.thenByDescending { it.segment })

private val BED_AND_BREAKFAST = listOf(Dart.single(1), Dart.single(5), Dart.single(20))

/** One Visit made of its Darts' records; the figures and the Legs of a Match both use it. */
internal class VisitOfRecords(val records: List<DartRecord>) {
    val side get() = records.first().side
    val leg get() = records.first().leg
    val visitInLeg get() = records.first().visitInLeg
    val end get() = records.first().visitEnd
    val hasEnded get() = end != VisitEnd.Open

    /** Points as counted for the 3-Dart Average: a Bust scores nothing. */
    val points: Int get() = if (end == VisitEnd.Bust) 0 else records.sumOf { it.scored }

    /** Darts as counted for the 3-Dart Average: a Bust always three, otherwise those thrown. */
    val darts: Int get() = if (end == VisitEnd.Bust) 3 else records.size
}

internal fun visitsOf(records: List<DartRecord>): List<VisitOfRecords> {
    val visits = mutableListOf<VisitOfRecords>()
    var current = mutableListOf<DartRecord>()
    for (record in records) {
        val first = current.firstOrNull()
        if (first != null && (first.side != record.side || first.leg != record.leg || first.visitInLeg != record.visitInLeg)) {
            visits += VisitOfRecords(current)
            current = mutableListOf()
        }
        current += record
    }
    if (current.isNotEmpty()) visits += VisitOfRecords(current)
    return visits
}

internal fun matchFigures(match: Match): MatchFigures {
    val setup = match.setup
    val throws = match.effectiveThrows
    val visits = visitsOf(recordDarts(setup, match.effectiveDarts))
    val at = { record: DartRecord -> throws[record.index].at }

    // Best Leg: per Leg the Side won, the Side's Darts in it and the time of the winning Dart.
    val wonLegs = visits.filter { it.end == VisitEnd.Checkout }.map { winning ->
        val dartsInLeg = visits.filter { it.leg == winning.leg && it.side == winning.side }.sumOf { it.darts }
        Triple(winning.side, dartsInLeg, at(winning.records.last()))
    }

    val checkoutDarts = visits.filter { it.end == VisitEnd.Checkout }.map { it.records.last().index }.toSet()

    val players = setup.sides.mapIndexed { side, owner ->
        val own = visits.filter { it.side == side }
        val ownRecords = own.flatMap { it.records }
        val firstNine = own.filter { it.visitInLeg < 3 }
        val ended = own.filter { it.hasEnded }
        // Fewest Darts; between equal Legs the later one (profile-statistics, "Records").
        val best = wonLegs.filter { it.first == side }.sortedWith(compareBy<Triple<Int, Int, Long>> { it.second }.thenByDescending { it.third }).firstOrNull()
        val doubles = ownRecords.filter { it.doubleTarget != null }.groupBy { it.doubleTarget!! }.map { (segment, attempts) ->
            DoubleTally(segment, attempts.size, attempts.count { it.index in checkoutDarts })
        }
        PlayerFigures(
            playerId = owner.playerId,
            pointsScored = own.sumOf { it.points.toLong() },
            dartsCounted = own.sumOf { it.darts.toLong() },
            firstNinePoints = firstNine.sumOf { it.points.toLong() },
            firstNineDarts = firstNine.sumOf { it.darts.toLong() },
            checkoutAttempts = ownRecords.count { it.isCheckoutAttempt },
            checkoutVisits = own.filter { it.end == VisitEnd.Checkout }.map { CheckoutVisit(it.points, at(it.records.last())) },
            bestLeg = best?.second,
            bestLegAt = best?.third,
            legsWon = wonLegs.count { it.first == side },
            count100 = ended.count { it.points in 100..139 },
            count140 = ended.count { it.points in 140..179 },
            count180 = ended.count { it.points == 180 },
            bedAndBreakfast = ended.count { v -> v.records.size == 3 && v.records.map { it.dart }.sortedBy { it.segment } == BED_AND_BREAKFAST },
            doubles = doubles.inListOrder(),
            positionedDarts = ownRecords.mapNotNull { r -> throws[r.index].position?.let { PositionedDart(it, throws[r.index].at) } },
        )
    }
    return MatchFigures(players)
}

