package scoremate.core

/**
 * Plays the effective Darts of a Match through the rules from the start and returns the state.
 * The Darts are already valid: invalid ones are rejected before they reach the log.
 */
internal fun replay(setup: MatchSetup, darts: List<Dart>, confirmed: Boolean, abandoned: Boolean): MatchState =
    Replay(setup).apply { darts.forEach(::throwDart) }.toState(confirmed, abandoned)

private class Replay(private val setup: MatchSetup) {
    private val sideCount = setup.sides.size
    private val firstStarter = setup.sides.indexOfFirst { it.id == setup.starter }

    private val remaining = IntArray(sideCount) { setup.startScore }
    private val isIn = BooleanArray(sideCount)
    private val legsWon = IntArray(sideCount)
    private val setsWon = IntArray(sideCount)
    private val points = LongArray(sideCount)
    private val dartsCounted = LongArray(sideCount)

    /** Legs finished in the whole Match; drives the Throwing order across Set boundaries. */
    private var legsPlayed = 0
    private var setNumber = 1
    private var legNumber = 1
    private var thrower = firstStarter
    private val visit = mutableListOf<Dart>()
    private var visitPoints = 0
    // The thrower's state when the Visit began; a Bust restores both (x01-match spec, "Bust").
    private var visitStartRemaining = setup.startScore
    private var visitStartIsIn = false
    private var matchWonBy: Int? = null
    private var lastVisit: FinishedVisit? = null

    fun throwDart(dart: Dart) {
        check(matchWonBy == null) { "no Dart can follow a Match-winning Checkout" }
        val side = thrower
        if (!isIn[side] && setup.inRule.isMetBy(dart)) isIn[side] = true
        val scored = if (isIn[side]) dart.points else 0
        val after = remaining[side] - scored
        visit += dart
        when {
            after < 0 || (after == 0 && !setup.outRule.isMetBy(dart)) || setup.outRule.isUnfinishable(after) -> bust(side)
            after == 0 -> checkout(side, scored)
            else -> {
                remaining[side] = after
                visitPoints += scored
                if (visit.size == 3) endVisit(side, dartsInVisit = 3)
            }
        }
    }

    private fun bust(side: Int) {
        remaining[side] = visitStartRemaining
        isIn[side] = visitStartIsIn
        visitPoints = 0
        // A busted Visit always counts as three Darts with no points (GLOSSARY: 3-Dart Average).
        endVisit(side, dartsInVisit = 3, busted = true)
    }

    private fun checkout(side: Int, scored: Int) {
        remaining[side] = 0
        visitPoints += scored
        legsWon[side]++
        val wonSetOrMatch = legsWon[side] == setup.legsToWin
        val setsToWin = setup.setsToWin
        val matchWon = when {
            !wonSetOrMatch -> false
            setsToWin == null -> true
            else -> ++setsWon[side] == setsToWin
        }
        if (matchWon) {
            // The Checkout Dart stays in the open Visit until it is confirmed.
            matchWonBy = side
            return
        }
        commitVisit(side, dartsInVisit = visit.size)
        legsPlayed++
        if (wonSetOrMatch) {
            setNumber++
            legNumber = 1
            legsWon.fill(0)
        } else {
            legNumber++
        }
        remaining.fill(setup.startScore)
        isIn.fill(false)
        thrower = (firstStarter + legsPlayed) % sideCount
        visitStartRemaining = setup.startScore
        visitStartIsIn = false
    }

    private fun endVisit(side: Int, dartsInVisit: Int, busted: Boolean = false) {
        commitVisit(side, dartsInVisit, busted)
        thrower = (side + 1) % sideCount
        visitStartRemaining = remaining[thrower]
        visitStartIsIn = isIn[thrower]
    }

    private fun commitVisit(side: Int, dartsInVisit: Int, busted: Boolean = false) {
        val owner = setup.sides[side]
        lastVisit = FinishedVisit(owner.id, owner.playerId, visit.toList(), visitPoints, busted)
        points[side] += visitPoints.toLong()
        dartsCounted[side] += dartsInVisit.toLong()
        visit.clear()
        visitPoints = 0
    }

    fun toState(confirmed: Boolean, abandoned: Boolean): MatchState {
        val winner = matchWonBy
        val phase = when {
            // Scores, Legs and the open Visit stay as replayed; only the phase changes.
            abandoned -> Phase.Abandoned
            winner == null -> Phase.InProgress
            confirmed -> Phase.Finished
            else -> Phase.AwaitingConfirmation
        }
        return MatchState(
            phase = phase,
            setNumber = if (setup.setsToWin == null) null else setNumber,
            legNumber = legNumber,
            legStarter = setup.sides[(firstStarter + legsPlayed) % sideCount].id,
            sideToThrow = if (phase == Phase.InProgress) setup.sides[thrower].id else null,
            currentVisit = visit.toList(),
            currentVisitPoints = visitPoints,
            lastVisit = lastVisit,
            sides = setup.sides.mapIndexed { i, s ->
                SideState(s.id, s.playerId, remaining[i], legsWon[i], setsWon[i], isIn[i])
            },
            players = setup.sides.mapIndexed { i, s ->
                // The open Visit belongs to the thrower and counts with the Darts thrown so far
                // (a bust would already have ended it).
                val open = i == thrower
                val openPoints = if (open) visitPoints.toLong() else 0L
                val openDarts = if (open) visit.size.toLong() else 0L
                PlayerTally(s.playerId, points[i] + openPoints, dartsCounted[i] + openDarts)
            },
            winner = if (phase == Phase.Finished) setup.sides[winner!!].id else null,
            // The thrower's remaining score already includes the open Visit, so the route follows every Dart.
            checkoutRoute = if (phase == Phase.InProgress && isIn[thrower]) {
                CheckoutRoutes.route(setup.outRule, remaining[thrower], 3 - visit.size)
            } else {
                null
            },
        )
    }
}
