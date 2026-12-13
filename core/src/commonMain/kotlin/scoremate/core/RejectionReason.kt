package scoremate.core

/**
 * Why the rules refused a setup or an intent. These are codes, never text:
 * clients translate them (R16).
 */
enum class RejectionReason {
    InvalidStartScore,
    InvalidLegsToWin,
    InvalidSetsToWin,
    InvalidSides,
    DuplicatePlayer,
    InvalidStarter,
    InvalidDart,

    /** Missing for Board or Camera input, present for Keypad input, or out of range. */
    InvalidPosition,

    /** The position gives a different Dart than the one entered. */
    PositionMismatch,

    AwaitingConfirmation,
    NothingToUndo,
    NothingToConfirm,
    MatchFinished,
    MatchAbandoned,

    /** A Rematch was asked for a Match that is not finished. */
    MatchNotFinished,
}
