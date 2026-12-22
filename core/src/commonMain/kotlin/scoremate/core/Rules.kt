package scoremate.core

/** What the first scoring Dart of a Side in a Leg must hit. */
enum class InRule {
    Straight,
    Double,
    Master;

    fun isMetBy(dart: Dart): Boolean = when (this) {
        Straight -> !dart.isMiss
        Double -> dart.countsAsDouble
        Master -> dart.countsAsDouble || dart.countsAsTreble
    }
}

/** What the Checkout Dart must hit. */
enum class OutRule {
    Straight,
    Double,
    Master;

    fun isMetBy(dart: Dart): Boolean = when (this) {
        Straight -> !dart.isMiss
        Double -> dart.countsAsDouble
        Master -> dart.countsAsDouble || dart.countsAsTreble
    }

    /** A remaining score that no Dart can finish under this rule (1 under Double and Master Out). */
    fun isUnfinishable(remaining: Int): Boolean = this != Straight && remaining == 1

    /**
     * Whether a single Dart can finish [remaining] under this rule, which makes the next Dart a
     * Checkout attempt (match-statistics, "Scores one Dart can finish").
     */
    fun isFinishableWithOneDart(remaining: Int): Boolean {
        val double = remaining in 2..40 && remaining % 2 == 0
        val treble = remaining in 3..60 && remaining % 3 == 0
        return when (this) {
            Double -> double || remaining == 50
            Master -> double || treble || remaining == 50
            Straight -> remaining in 1..20 || double || treble || remaining == 25 || remaining == 50
        }
    }
}
