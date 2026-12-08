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
    AwaitingConfirmation,
    NothingToUndo,
    NothingToConfirm,
    MatchFinished,
}
