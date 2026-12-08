package scoremate.core

/** Something a client asks the rules to do with a Match (ADR-0004). */
sealed interface Intent {
    data class ThrowDart(val dart: Dart) : Intent

    /** Takes back the most recent Dart that still counts. */
    data object Undo : Intent

    /** Confirms the Match-winning Checkout while the Match is awaiting confirmation. */
    data object ConfirmCheckout : Intent
}
