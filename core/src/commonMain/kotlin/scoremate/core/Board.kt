package scoremate.core

/**
 * A point on a regulation board in tenths of a millimetre (ADR-0005). The origin is the centre
 * of the Bullseye; x points right and y points up, towards the 20.
 */
data class BoardPosition(val x: Int, val y: Int) {
    /** False when either coordinate is beyond ±10000, one metre from the centre. */
    val isValid: Boolean get() = x in -MAX_COORDINATE..MAX_COORDINATE && y in -MAX_COORDINATE..MAX_COORDINATE

    companion object {
        const val MAX_COORDINATE = 10_000
    }
}

/**
 * The regulation board as integer data, and the one rule that turns a position into a Dart
 * (board-geometry spec, ADR-0005). The table *is* the board: clients draw from it, and nothing
 * recomputes it. Only whole numbers are used, so every platform decides every position alike.
 */
object Board {
    /** A direction from the centre, scaled by 10⁶. */
    data class Direction(val x: Int, val y: Int)

    /**
     * Ring diameters in tenths of a millimetre, innermost first: Bullseye, Single Bull, inner and
     * outer edge of the Treble, inner and outer edge of the Double. Diameters rather than radii,
     * because the Bullseye radius (63.5) is not whole.
     */
    val RING_DIAMETERS: List<Int> = listOf(127, 318, 1980, 2140, 3240, 3400)

    /** The numbers clockwise from the top: index 0 is the 20. */
    val SEGMENT_ORDER: List<Int> = listOf(20, 1, 18, 4, 13, 6, 10, 15, 2, 17, 3, 19, 7, 16, 8, 11, 14, 9, 12, 5)

    /**
     * The wire counterclockwise of each segment of [SEGMENT_ORDER], as `round(10⁶·cos θ)`,
     * `round(10⁶·sin θ)` with θ = 99° − 18°·i, computed once and kept as literals.
     */
    val BOUNDARIES: List<Direction> = listOf(
        Direction(-156434, 987688),
        Direction(156434, 987688),
        Direction(453990, 891007),
        Direction(707107, 707107),
        Direction(891007, 453990),
        Direction(987688, 156434),
        Direction(987688, -156434),
        Direction(891007, -453990),
        Direction(707107, -707107),
        Direction(453990, -891007),
        Direction(156434, -987688),
        Direction(-156434, -987688),
        Direction(-453990, -891007),
        Direction(-707107, -707107),
        Direction(-891007, -453990),
        Direction(-987688, -156434),
        Direction(-987688, 156434),
        Direction(-891007, 453990),
        Direction(-707107, 707107),
        Direction(-453990, 891007),
    )

    /**
     * The Dart a [position] gives. A position on a ring wire belongs to the inner ring; one on a
     * segment wire belongs to the segment clockwise of it. The position must be valid.
     */
    fun dartAt(position: BoardPosition): Dart {
        require(position.isValid) { "position out of range: $position" }
        val x = position.x.toLong()
        val y = position.y.toLong()
        // Compare 4·r² with each D², innermost first: exact, with no square root.
        val fourRSquared = 4 * (x * x + y * y)
        val ring = RING_DIAMETERS.indexOfFirst { fourRSquared <= it.toLong() * it }
        if (ring == BULLSEYE) return Dart.BULLSEYE
        if (ring == SINGLE_BULL) return Dart.SINGLE_BULL
        if (ring == -1) return Dart.MISS
        val number = segmentAt(x, y)
        return when (ring) {
            TREBLE_OUTER_EDGE -> Dart.treble(number)
            DOUBLE_OUTER_EDGE -> Dart.double(number)
            else -> Dart.single(number)
        }
    }

    /** The number whose segment holds (x, y): clockwise of or on its wire, strictly before the next. */
    private fun segmentAt(x: Long, y: Long): Int {
        for (i in BOUNDARIES.indices) {
            val next = (i + 1) % BOUNDARIES.size
            if (cross(BOUNDARIES[i], x, y) <= 0 && cross(BOUNDARIES[next], x, y) > 0) return SEGMENT_ORDER[i]
        }
        error("every point outside the Bull lies in exactly one segment")
    }

    /** z of the cross product direction × (x, y): positive when (x, y) is counterclockwise of it. */
    private fun cross(direction: Direction, x: Long, y: Long): Long = direction.x * y - direction.y * x

    // Indices into RING_DIAMETERS of the circle each ring ends at.
    private const val BULLSEYE = 0
    private const val SINGLE_BULL = 1
    private const val TREBLE_OUTER_EDGE = 3
    private const val DOUBLE_OUTER_EDGE = 5
}
