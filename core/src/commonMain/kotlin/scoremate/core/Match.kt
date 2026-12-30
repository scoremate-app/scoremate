package scoremate.core

/**
 * An X01 Match: its setup and the append-only log of every accepted intent (ADR-0004).
 * The log is the source of truth; [state] is always derived from it and never stored.
 */
class Match private constructor(
    val setup: MatchSetup,
    /** Every accepted intent in order, including Undo, ConfirmCheckout and Abandon. Never shrinks. */
    val intents: List<Intent>,
) {
    /**
     * The Dart intents that still count, with their input method, position and time: the log with
     * every Undo cancelling the latest Dart before it.
     */
    val effectiveThrows: List<Intent.ThrowDart> by lazy {
        val throws = mutableListOf<Intent.ThrowDart>()
        for (intent in intents) {
            when (intent) {
                is Intent.ThrowDart -> throws.add(intent)
                is Intent.Undo -> throws.removeAt(throws.lastIndex)
                is Intent.ConfirmCheckout, is Intent.Abandon -> Unit
            }
        }
        throws.toList()
    }

    /** The Darts that still count, in order. */
    val effectiveDarts: List<Dart> by lazy { effectiveThrows.map { it.dart } }

    val state: MatchState by lazy {
        // A confirmation or an abandon is only ever the final intent, because nothing is accepted after it.
        val last = intents.lastOrNull()
        replay(setup, effectiveDarts, confirmed = last is Intent.ConfirmCheckout, abandoned = last is Intent.Abandon)
    }

    /** Every figure of match-statistics for each Player, from the Darts that still count. */
    val figures: MatchFigures by lazy { matchFigures(this) }

    /** Each Leg with a Dart in it, with its Starter, winner and Visits, for a Match's details (match-history). */
    val legs: List<LegLog> by lazy { legsOf(this) }

    /** Asks the rules to apply [intent]. A rejected intent changes nothing and is not recorded. */
    fun apply(intent: Intent): ApplyResult {
        val rejection = rejectionOf(intent, state.phase, hasDarts = effectiveDarts.isNotEmpty())
        return if (rejection != null) ApplyResult.Rejected(rejection) else ApplyResult.Accepted(Match(setup, intents + intent))
    }

    /**
     * The setup of this Match's Rematch: same format, rules and Sides, started by the Side after
     * this Match's first-Leg Starter (x01-match spec, "Rematch setup"). Only for a finished Match.
     */
    fun rematch(): RematchResult {
        if (state.phase != Phase.Finished) return RematchResult.Rejected(RejectionReason.MatchNotFinished)
        val starterAt = setup.sides.indexOfFirst { it.id == setup.starter }
        val next = setup.sides[(starterAt + 1) % setup.sides.size]
        return RematchResult.Ready(setup.copy(starter = next.id))
    }

    override fun equals(other: Any?): Boolean = other is Match && setup == other.setup && intents == other.intents

    override fun hashCode(): Int = 31 * setup.hashCode() + intents.hashCode()

    companion object {
        fun start(setup: MatchSetup): StartResult {
            val rejections = setup.rejections()
            return if (rejections.isEmpty()) StartResult.Started(Match(setup, emptyList())) else StartResult.Rejected(rejections)
        }

        /**
         * Rebuilds a saved Match from its setup and intents. Each intent is checked by the same rules as
         * [apply], with the same result, but in one pass through the Darts instead of a replay of the whole
         * Match for every intent (match-figures, task 3.3).
         */
        fun restore(setup: MatchSetup, intents: List<Intent>): RestoreResult {
            val setupRejections = setup.rejections()
            if (setupRejections.isNotEmpty()) return RestoreResult.SetupRejected(setupRejections)
            var replay = Replay(setup)
            val darts = mutableListOf<Dart>()
            var confirmed = false
            var abandoned = false
            intents.forEachIndexed { index, intent ->
                val phase = when {
                    abandoned -> Phase.Abandoned
                    confirmed -> Phase.Finished
                    replay.isMatchWon -> Phase.AwaitingConfirmation
                    else -> Phase.InProgress
                }
                rejectionOf(intent, phase, hasDarts = darts.isNotEmpty())?.let { return RestoreResult.Rejected(index, it) }
                when (intent) {
                    is Intent.ThrowDart -> {
                        replay.throwDart(intent.dart)
                        darts += intent.dart
                    }
                    is Intent.Undo -> {
                        darts.removeAt(darts.lastIndex)
                        replay = Replay(setup).apply { darts.forEach(::throwDart) }
                    }
                    is Intent.ConfirmCheckout -> confirmed = true
                    is Intent.Abandon -> abandoned = true
                }
            }
            return RestoreResult.Restored(Match(setup, intents))
        }

        private fun rejectionOf(intent: Intent, phase: Phase, hasDarts: Boolean): RejectionReason? {
            if (phase == Phase.Finished) return RejectionReason.MatchFinished
            if (phase == Phase.Abandoned) return RejectionReason.MatchAbandoned
            return when (intent) {
                is Intent.ThrowDart -> when {
                    phase == Phase.AwaitingConfirmation -> RejectionReason.AwaitingConfirmation
                    intent.dart.rejection != null -> intent.dart.rejection
                    else -> positionRejectionOf(intent)
                }
                is Intent.Undo -> if (hasDarts) null else RejectionReason.NothingToUndo
                is Intent.ConfirmCheckout -> if (phase == Phase.AwaitingConfirmation) null else RejectionReason.NothingToConfirm
                is Intent.Abandon -> null
            }
        }

        /** Board and Camera input carry a valid position that gives the Dart; Keypad input carries none. */
        private fun positionRejectionOf(intent: Intent.ThrowDart): RejectionReason? {
            val position = intent.position
            val needsPosition = intent.input != InputMethod.Keypad
            return when {
                needsPosition != (position != null) -> RejectionReason.InvalidPosition
                position == null -> null
                !position.isValid -> RejectionReason.InvalidPosition
                Board.dartAt(position) != intent.dart -> RejectionReason.PositionMismatch
                else -> null
            }
        }
    }
}

/** A saved Match rebuilt by [Match.restore], or why it cannot be. */
sealed interface RestoreResult {
    data class Restored(val match: Match) : RestoreResult

    /** The intent at [index] (counted from 0) is refused by the rules. */
    data class Rejected(val index: Int, val reason: RejectionReason) : RestoreResult

    data class SetupRejected(val reasons: List<RejectionReason>) : RestoreResult
}

sealed interface StartResult {
    data class Started(val match: Match) : StartResult

    data class Rejected(val reasons: List<RejectionReason>) : StartResult
}

sealed interface RematchResult {
    data class Ready(val setup: MatchSetup) : RematchResult

    data class Rejected(val reason: RejectionReason) : RematchResult
}

sealed interface ApplyResult {
    data class Accepted(val match: Match) : ApplyResult

    data class Rejected(val reason: RejectionReason) : ApplyResult
}
