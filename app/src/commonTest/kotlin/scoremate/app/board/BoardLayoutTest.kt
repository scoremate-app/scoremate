package scoremate.app.board

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.round
import kotlin.math.sin
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.fail
import scoremate.core.ApplyResult
import scoremate.core.Board
import scoremate.core.Dart
import scoremate.core.InRule
import scoremate.core.InputMethod
import scoremate.core.Intent
import scoremate.core.Match
import scoremate.core.MatchSetup
import scoremate.core.OutRule
import scoremate.core.Side
import scoremate.core.StartResult

/** board-input spec: the board is drawn from the core's table, and a tap gives the drawn Dart. */
class BoardLayoutTest {
    /** The board's radius in the Portrait artboard, in dp; tests use one pixel per dp. */
    private val portrait = BoardLayout(184.0, MIN_RING)

    @Test
    fun wideRingsOnASmallPhone() {
        // The smallest board: 0.15 · 120 = 18 px would be too narrow.
        val small = BoardLayout(120.0, MIN_RING)
        assertTrue(small.trebleWidth >= MIN_RING - 1e-9, "Treble ${small.trebleWidth}")
        assertTrue(small.doubleWidth >= MIN_RING - 1e-9, "Double ${small.doubleWidth}")
        assertTrue(small.edges.zipWithNext().all { (a, b) -> a < b }, "edges must grow: ${small.edges}")
        assertEquals(0.85 * 120, small.edges[5], 1e-9)
    }

    @Test
    fun ringsKeepTheirShapeWhenWideEnough() {
        val expected = listOf(0.085, 0.17, 0.34, 0.49, 0.70, 0.85, 1.0).map { it * 240 }
        expected.zip(BoardLayout(240.0, MIN_RING).edges).forEach { (e, a) -> assertEquals(e, a, 1e-9) }
    }

    @Test
    fun sameSegmentsAsTheRules() {
        for (i in Board.SEGMENT_ORDER.indices) {
            val expected = (99.0 - 18.0 * i) * PI / 180
            val drawn = BoardLayout.wireAngle(i)
            assertEquals(0.0, normalise(expected - drawn), 1e-5, "wire $i")
        }
        // The middle of each drawn segment gives that number.
        for ((i, number) in Board.SEGMENT_ORDER.withIndex()) {
            val middle = (90.0 - 18.0 * i) * PI / 180
            val r = (portrait.edges[3] + portrait.edges[4]) / 2
            val tap = portrait.tap(r * cos(middle), -r * sin(middle))
            assertEquals(Dart.single(number), tap.dart)
        }
    }

    @Test
    fun treble20() {
        val r = (portrait.edges[2] + portrait.edges[3]) / 2
        val tap = portrait.tap(0.0, -r)
        assertEquals(Dart.treble(20), tap.dart)
        assertEquals(Dart.treble(20), Board.dartAt(tap.position))
    }

    @Test
    fun closeToAWire() {
        // The wire between the 20 and the 1 is at 81°; tap one pixel on the 20's side of it, in the Double.
        val r = (portrait.edges[4] + portrait.edges[5]) / 2
        val wire = 81.0 * PI / 180
        val x = r * cos(wire) - sin(wire)
        val y = r * sin(wire) + cos(wire)
        val tap = portrait.tap(x, -y)
        assertEquals(Dart.double(20), tap.dart)
        assertEquals(Dart.double(20), Board.dartAt(tap.position))
    }

    @Test
    fun onTheNumberRing() {
        val tap = portrait.tap(0.0, -portrait.numberRadius)
        assertEquals(Dart.MISS, tap.dart)
        assertEquals(0, tap.position.x)
        assertTrue(tap.position.y > 1700, "straight above, outside the Double: ${tap.position}")
    }

    @Test
    fun besideTheBoard() {
        // The empty bottom-left corner of the 390 × 436 board zone, whose centre is at (195, 208).
        val tap = portrait.tap(-195.0, 228.0)
        assertEquals(Dart.MISS, tap.dart)
        assertTrue(tap.position.isValid)
        assertTrue(tap.position.x < 0 && tap.position.y < 0, "towards the bottom left: ${tap.position}")
    }

    @Test
    fun theCoreAcceptsTappedDarts() {
        var match = (Match.start(SETUP) as StartResult.Started).match
        for ((x, y) in listOf(0.0 to -80.0, 100.0 to 0.0, 0.0 to 0.0)) {
            val tap = portrait.tap(x, y)
            val result = match.apply(Intent.ThrowDart(tap.dart, InputMethod.Board, tap.position, at = 0))
            match = (result as? ApplyResult.Accepted)?.match ?: fail("rejected $tap: $result")
        }
    }

    @Test
    fun screenPositionsComeBackWhereTapped() {
        for ((x, y) in listOf(0.0 to -80.0, 37.0 to 12.0, -150.0 to 90.0, 3.0 to 2.0)) {
            val (sx, sy) = portrait.toScreen(portrait.tap(x, y).position)
            assertTrue(hypot(sx - x, sy - y) < 1.0, "($x, $y) drawn at ($sx, $sy)")
        }
    }

    @Test
    fun everyDrawnPixel() {
        for (radius in listOf(120.0, 150.0, 184.0, 240.0)) {
            val layout = BoardLayout(radius, MIN_RING)
            val reach = (radius * 1.3).toInt()
            var mostSteps = 0
            for (py in -reach..reach) {
                for (px in -reach..reach) {
                    val x = px.toDouble()
                    val y = py.toDouble()
                    val tap = layout.tap(x, y)
                    if (!tap.position.isValid || Board.dartAt(tap.position) != tap.dart) {
                        fail("R=$radius ($px, $py): $tap is not accepted")
                    }
                    val drawn = drawnAt(layout, x, -y)
                    if (tap.dart !in drawn) fail("R=$radius ($px, $py): ${tap.dart}, drawn $drawn")
                    mostSteps = maxOf(mostSteps, tap.nudgeSteps)
                }
            }
            assertTrue(mostSteps <= 2, "R=$radius needed $mostSteps nudge steps")
        }
    }

    /**
     * The Dart(s) drawn at board point ([bx], [by]), found by angle rather than by the layout's own
     * cross-product test. On a 45° wire, floating point may fall either way, so both neighbours count.
     */
    private fun drawnAt(layout: BoardLayout, bx: Double, by: Double): Set<Dart> {
        val r = hypot(bx, by)
        val e = layout.edges
        if (r <= e[0]) return setOf(Dart.BULLSEYE)
        if (r <= e[1]) return setOf(Dart.SINGLE_BULL)
        if (r > e[5]) return setOf(Dart.MISS)
        val degrees = atan2(by, bx) * 180 / PI
        val position = ((99.0 - degrees) / 18.0).mod(20.0)
        val indices = buildSet {
            add(floor(position).toInt() % 20)
            val nearest = round(position).toInt()
            if (abs(position - nearest) < 1e-9) {
                add((nearest + 19) % 20)
                add(nearest % 20)
            }
        }
        return indices.map { Board.SEGMENT_ORDER[it] }.map { number ->
            when {
                r <= e[2] -> Dart.single(number)
                r <= e[3] -> Dart.treble(number)
                r <= e[4] -> Dart.single(number)
                else -> Dart.double(number)
            }
        }.toSet()
    }

    private fun normalise(angle: Double): Double {
        var a = angle
        while (a > PI) a -= 2 * PI
        while (a <= -PI) a += 2 * PI
        return a
    }

    private companion object {
        const val MIN_RING = 27.0
        val SETUP = MatchSetup(501, 1, null, InRule.Straight, OutRule.Double, listOf(Side("A", "p1"), Side("B", "p2")), "A")
    }
}
