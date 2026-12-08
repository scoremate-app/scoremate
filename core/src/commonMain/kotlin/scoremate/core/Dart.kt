package scoremate.core

/** The ring a Dart landed in. Always written qualified (`Ring.Double`), never imported bare. */
enum class Ring(val multiplier: Int) {
    Single(1),
    Double(2),
    Treble(3),
}

/**
 * One Dart as entered: a segment and a ring. Segment 0 is a Miss, 1–20 are the numbers,
 * 25 is the Bull (Single Bull with [Ring.Single], Bullseye with [Ring.Double]).
 *
 * The type can hold values that do not exist on a board (such as a Treble Bull), because
 * an entered Dart must be able to reach the rules to be rejected; see [rejection].
 */
data class Dart(val segment: Int, val ring: Ring) {
    /** `null` if this Dart exists on a board, otherwise [RejectionReason.InvalidDart]. */
    val rejection: RejectionReason?
        get() = when {
            segment == MISS_SEGMENT && ring == Ring.Single -> null
            segment in 1..20 -> null
            segment == BULL_SEGMENT && ring != Ring.Treble -> null
            else -> RejectionReason.InvalidDart
        }

    val isMiss: Boolean get() = segment == MISS_SEGMENT

    /** Points this Dart is worth: 0 for a Miss, 25 for the Single Bull, 50 for the Bullseye. */
    val points: Int get() = segment * ring.multiplier

    /** True for any Double, including the Bullseye. */
    val countsAsDouble: Boolean get() = !isMiss && ring == Ring.Double

    val countsAsTreble: Boolean get() = !isMiss && ring == Ring.Treble

    companion object {
        private const val MISS_SEGMENT = 0
        private const val BULL_SEGMENT = 25

        val MISS = Dart(MISS_SEGMENT, Ring.Single)
        val SINGLE_BULL = Dart(BULL_SEGMENT, Ring.Single)
        val BULLSEYE = Dart(BULL_SEGMENT, Ring.Double)

        fun single(number: Int) = Dart(number, Ring.Single)
        fun double(number: Int) = Dart(number, Ring.Double)
        fun treble(number: Int) = Dart(number, Ring.Treble)
    }
}
