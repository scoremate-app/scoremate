package scoremate.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Positions and their values ("board-geometry" spec). */
class BoardTest {
    private fun at(x: Int, y: Int) = Board.dartAt(BoardPosition(x, y))

    // --- Positions are integer coordinates on a regulation board

    @Test
    fun centreOfTheBoard() {
        assertTrue(BoardPosition(0, 0).isValid)
        assertEquals(Dart.BULLSEYE, at(0, 0))
    }

    @Test
    fun tooFarAway() {
        assertFalse(BoardPosition(0, 10001).isValid)
        assertFalse(BoardPosition(-10001, 0).isValid)
        assertTrue(BoardPosition(10000, -10000).isValid)
    }

    // --- Rings by distance from the centre

    @Test
    fun bullseyeEdge() = assertEquals(Dart.BULLSEYE, at(0, 63))

    @Test
    fun justOutsideTheBullseye() = assertEquals(Dart.SINGLE_BULL, at(0, 64))

    @Test
    fun onTheOuterTrebleWire() = assertEquals(t(20), at(0, 1070))

    @Test
    fun justOutsideTheTreble() = assertEquals(s(20), at(0, 1071))

    @Test
    fun beyondTheDoubleRing() {
        assertEquals(d(20), at(0, 1700))
        assertEquals(miss, at(0, 1701))
    }

    // --- Segments in board order

    @Test
    fun theFourDirections() {
        assertEquals(t(20), at(0, 1030))
        assertEquals(t(6), at(1030, 0))
        assertEquals(t(3), at(0, -1030))
        assertEquals(t(11), at(-1030, 0))
    }

    @Test
    fun eitherSideOfAWire() {
        // The wire between 20 and 1 points to 81°. At y = 1650 it crosses x ≈ 261.3,
        // so x = 261 lies just counterclockwise of it and x = 262 just clockwise.
        assertEquals(d(20), at(261, 1650))
        assertEquals(d(1), at(262, 1650))
    }

    @Test
    fun everySegmentInOrder() {
        // The middle of segment i points to 90° − 18°·i; its Treble is 103 mm out.
        val middles = listOf(
            0 to 1030, 318 to 980, 605 to 833, 833 to 605, 980 to 318, 1030 to 0, 980 to -318, 833 to -605,
            605 to -833, 318 to -980, 0 to -1030, -318 to -980, -605 to -833, -833 to -605, -980 to -318,
            -1030 to 0, -980 to 318, -833 to 605, -605 to 833, -318 to 980,
        )
        assertEquals(Board.SEGMENT_ORDER.map { t(it) }, middles.map { (x, y) -> at(x, y) })
    }

    // --- The board data is available to clients

    @Test
    fun drawingFromTheTable() {
        assertEquals(listOf(127, 318, 1980, 2140, 3240, 3400), Board.RING_DIAMETERS)
        assertEquals(20, Board.BOUNDARIES.size)
        assertEquals((1..20).toSet(), Board.SEGMENT_ORDER.toSet())
        assertEquals(20, Board.SEGMENT_ORDER.first())
    }

    // --- Every point has exactly one value

    @Test
    fun gridMatchesExactlyOneSegmentAndTheRingByDistance() {
        val diameters = Board.RING_DIAMETERS.map { it.toLong() * it }
        for (x in -1800..1800 step 7) {
            for (y in -1800..1800 step 7) {
                if (x == 0 && y == 0) continue
                val segments = Board.BOUNDARIES.indices.filter { i ->
                    val a = Board.BOUNDARIES[i]
                    val b = Board.BOUNDARIES[(i + 1) % 20]
                    a.x.toLong() * y - a.y.toLong() * x <= 0 && b.x.toLong() * y - b.y.toLong() * x > 0
                }
                assertEquals(1, segments.size, "($x, $y) lies in segments $segments")
                val number = Board.SEGMENT_ORDER[segments.single()]
                val fourRSquared = 4 * (x.toLong() * x + y.toLong() * y)
                val expected = when {
                    fourRSquared <= diameters[0] -> Dart.BULLSEYE
                    fourRSquared <= diameters[1] -> Dart.SINGLE_BULL
                    fourRSquared <= diameters[2] -> s(number)
                    fourRSquared <= diameters[3] -> t(number)
                    fourRSquared <= diameters[4] -> s(number)
                    fourRSquared <= diameters[5] -> d(number)
                    else -> miss
                }
                assertEquals(expected, at(x, y), "($x, $y)")
            }
        }
    }
}
