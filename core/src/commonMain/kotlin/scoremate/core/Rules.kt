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
}
