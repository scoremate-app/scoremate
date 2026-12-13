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

    /** Asks the rules to apply [intent]. A rejected intent changes nothing and is not recorded. */
    fun apply(intent: Intent): ApplyResult {
        val rejection = rejectionOf(intent)
        return if (rejection != null) ApplyResult.Rejected(rejection) else ApplyResult.Accepted(Match(setup, intents + intent))
    }

    private fun rejectionOf(intent: Intent): RejectionReason? {
        if (state.phase == Phase.Finished) return RejectionReason.MatchFinished
        if (state.phase == Phase.Abandoned) return RejectionReason.MatchAbandoned
        return when (intent) {
            is Intent.ThrowDart -> when {
                state.phase == Phase.AwaitingConfirmation -> RejectionReason.AwaitingConfirmation
                intent.dart.rejection != null -> intent.dart.rejection
                else -> positionRejectionOf(intent)
            }
            is Intent.Undo -> if (effectiveDarts.isEmpty()) RejectionReason.NothingToUndo else null
            is Intent.ConfirmCheckout ->
                if (state.phase == Phase.AwaitingConfirmation) null else RejectionReason.NothingToConfirm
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
    }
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
