package scoremate.core

/** How a Dart was entered. */
enum class InputMethod {
    /** Tapped on the drawn board; carries a position. */
    Board,

    /** Typed as a value; carries no position. */
    Keypad,

    /** Seen by a camera; carries a position. */
    Camera,
}

/**
 * Something a client asks the rules to do with a Match (ADR-0004). Every intent carries [at],
 * the time it was entered in milliseconds since 1970-01-01 00:00 UTC, supplied by the client.
 * The time is kept in the log but never checked and never changes the Match state.
 */
sealed interface Intent {
    val at: Long

    /** A Dart, with how it was entered and, for Board and Camera input, where it landed. */
    data class ThrowDart(
        val dart: Dart,
        val input: InputMethod,
        val position: BoardPosition?,
        override val at: Long,
    ) : Intent

    /** Takes back the most recent Dart that still counts. */
    data class Undo(override val at: Long) : Intent

    /** Confirms the Match-winning Checkout while the Match is awaiting confirmation. */
    data class ConfirmCheckout(override val at: Long) : Intent

    /** Abandons a Match that is in progress or awaiting confirmation. Nothing is accepted after it. */
    data class Abandon(override val at: Long) : Intent
}
