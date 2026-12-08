package scoremate.core

/**
 * An X01 Match: its setup and the append-only log of every accepted intent (ADR-0004).
 * The log is the source of truth; [state] is always derived from it and never stored.
 */
class Match private constructor(
    val setup: MatchSetup,
    /** Every accepted intent in order, including Undo and ConfirmCheckout. Never shrinks. */
    val intents: List<Intent>,
) {
    /** The Darts that still count: the log with every Undo cancelling the latest Dart before it. */
    val effectiveDarts: List<Dart> by lazy {
        val darts = mutableListOf<Dart>()
        for (intent in intents) {
            when (intent) {
                is Intent.ThrowDart -> darts.add(intent.dart)
                Intent.Undo -> darts.removeAt(darts.lastIndex)
                Intent.ConfirmCheckout -> Unit
            }
        }
        darts.toList()
    }

    val state: MatchState by lazy {
        // A confirmation is only ever accepted as the final intent, because it finishes the Match.
        replay(setup, effectiveDarts, confirmed = intents.lastOrNull() == Intent.ConfirmCheckout)
    }

    /** Asks the rules to apply [intent]. A rejected intent changes nothing and is not recorded. */
    fun apply(intent: Intent): ApplyResult {
        val rejection = rejectionOf(intent)
        return if (rejection != null) ApplyResult.Rejected(rejection) else ApplyResult.Accepted(Match(setup, intents + intent))
    }

    private fun rejectionOf(intent: Intent): RejectionReason? {
        if (state.phase == Phase.Finished) return RejectionReason.MatchFinished
        return when (intent) {
            is Intent.ThrowDart -> when {
                state.phase == Phase.AwaitingConfirmation -> RejectionReason.AwaitingConfirmation
                else -> intent.dart.rejection
            }
            Intent.Undo -> if (effectiveDarts.isEmpty()) RejectionReason.NothingToUndo else null
            Intent.ConfirmCheckout ->
                if (state.phase == Phase.AwaitingConfirmation) null else RejectionReason.NothingToConfirm
        }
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

sealed interface ApplyResult {
    data class Accepted(val match: Match) : ApplyResult

    data class Rejected(val reason: RejectionReason) : ApplyResult
}
