package scoremate.app.board

import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin
import scoremate.core.Board
import scoremate.core.BoardPosition
import scoremate.core.Dart

/**
 * The drawn, stylised board for a radius of [radius] pixels, and the conversion between a tap on it
 * and a position on a real board (board-input spec, design 6).
 *
 * The board is drawn from the core's table: [Board.SEGMENT_ORDER] and the wire directions of
 * [Board.BOUNDARIES]. Only the ring radii are stylised: the Bull is enlarged, and the Treble and Double
 * are each at least [minRingWidth] pixels wide. The app may use floating point here (ADR-0005); the
 * core decides every Dart from the whole-number position this class produces.
 */
class BoardLayout(val radius: Double, minRingWidth: Double) {
    /**
     * Outer edges in pixels of the Bullseye, Single Bull, inner Single, Treble, outer Single and
     * Double, then the outer edge of the number ring, which is [radius].
     */
    val edges: List<Double>

    init {
        require(radius > 0) { "radius must be positive: $radius" }
        val ringWidth = max(RING_FRACTION * radius, minRingWidth)
        val singleBull = FRACTIONS[1] * radius
        val double = FRACTIONS[5] * radius
        // The Single bands give up what the widened rings take, in proportion to their own widths.
        val singles = double - singleBull - 2 * ringWidth
        require(singles > 0) { "a board of radius $radius cannot hold rings $minRingWidth wide" }
        val innerShare = (FRACTIONS[2] - FRACTIONS[1]) / (FRACTIONS[4] - FRACTIONS[3] + FRACTIONS[2] - FRACTIONS[1])
        val innerSingle = singleBull + singles * innerShare
        val treble = innerSingle + ringWidth
        val outerSingle = treble + singles * (1 - innerShare)
        edges = listOf(FRACTIONS[0] * radius, singleBull, innerSingle, treble, outerSingle, outerSingle + ringWidth, radius)
    }

    /** Width in pixels of the Treble ring. */
    val trebleWidth: Double get() = edges[3] - edges[2]

    /** Width in pixels of the Double ring. */
    val doubleWidth: Double get() = edges[5] - edges[4]

    /** Where the numbers sit: the middle of the number ring. */
    val numberRadius: Double get() = (edges[5] + edges[6]) / 2

    /** Real units (0.1 mm) per pixel beyond the Double ring: the outer Single band's scale. */
    private val outsideScale = (REAL_EDGES[4] - REAL_EDGES[3]) / (edges[4] - edges[3])

    /**
     * The Dart drawn at ([x], [y]) pixels from the centre, with y pointing down as on screen, and a
     * real-board position whose value under [Board.dartAt] is that Dart.
     */
    fun tap(x: Double, y: Double): Tap {
        // Board coordinates: y points up, towards the 20.
        val bx = x
        val by = -y
        val r = hypot(bx, by)
        val band = edges.subList(0, BANDS).indexOfFirst { r <= it }.let { if (it == -1) MISS_BAND else it }
        val intended = dartOf(band, bx, by)
        val realR = toReal(r, band)
        val angle = if (r == 0.0) PI / 2 else atan2(by, bx)
        return place(intended, band, realR, angle)
    }

    /** Where on screen a real-board [position] is drawn, in pixels from the centre, y pointing down. */
    fun toScreen(position: BoardPosition): Pair<Double, Double> {
        val realR = hypot(position.x.toDouble(), position.y.toDouble())
        if (realR == 0.0) return 0.0 to 0.0
        val r = toPixels(realR)
        return position.x / realR * r to -(position.y / realR * r)
    }

    /** The Dart of [band] at the unrounded board point ([bx], [by]): exactly the area drawn there. */
    private fun dartOf(band: Int, bx: Double, by: Double): Dart = when (band) {
        0 -> Dart.BULLSEYE
        1 -> Dart.SINGLE_BULL
        MISS_BAND -> Dart.MISS
        else -> {
            val number = Board.SEGMENT_ORDER[segmentIndex(bx, by)]
            when (band) {
                3 -> Dart.treble(number)
                5 -> Dart.double(number)
                else -> Dart.single(number)
            }
        }
    }

    /** Rounds the real point to whole units and, if that crossed a wire, steps it back. */
    private fun place(intended: Dart, band: Int, realR: Double, angle: Double): Tap {
        val towardMiddleR = when (band) {
            MISS_BAND -> 1.0
            else -> if (realR < (REAL_INNER[band] + REAL_EDGES[band]) / 2) 1.0 else -1.0
        }
        val towardMiddleAngle = if (band == 0 || band == 1 || band == MISS_BAND) {
            0.0
        } else {
            val middle = segmentMiddle(intended.segment)
            val delta = normalise(middle - angle)
            if (delta >= 0) 1.0 else -1.0
        }
        for (steps in 0..MAX_STEPS) {
            for (radial in 0..steps) {
                val tangential = steps - radial
                if (tangential > 0 && towardMiddleAngle == 0.0) continue
                val r = (realR + radial * towardMiddleR).coerceAtMost(MAX_RADIUS)
                val a = if (r > 0) angle + tangential * towardMiddleAngle / r else angle
                val position = BoardPosition((r * cos(a)).roundToInt(), (r * sin(a)).roundToInt())
                if (position.isValid && Board.dartAt(position) == intended) return Tap(intended, position, steps)
            }
        }
        error("no position for $intended at r=$realR, angle=$angle")
    }

    private fun toReal(r: Double, band: Int): Double {
        if (band == MISS_BAND) return (REAL_EDGES[5] + 1 + (r - edges[5]) * outsideScale).coerceAtMost(MAX_RADIUS)
        val pxInner = if (band == 0) 0.0 else edges[band - 1]
        return REAL_INNER[band] + (r - pxInner) / (edges[band] - pxInner) * (REAL_EDGES[band] - REAL_INNER[band])
    }

    private fun toPixels(realR: Double): Double {
        val band = REAL_EDGES.indexOfFirst { realR <= it }
        if (band == -1) return edges[5] + max(0.0, realR - REAL_EDGES[5] - 1) / outsideScale
        val pxInner = if (band == 0) 0.0 else edges[band - 1]
        return pxInner + (realR - REAL_INNER[band]) / (REAL_EDGES[band] - REAL_INNER[band]) * (edges[band] - pxInner)
    }

    /** The result of a tap: the Dart drawn under it, its real position, and how many unit steps rounding needed. */
    data class Tap(val dart: Dart, val position: BoardPosition, val nudgeSteps: Int)

    companion object {
        /** Stylised outer edges as fractions of the radius, as in the Portrait artboard. */
        private val FRACTIONS = listOf(0.085, 0.17, 0.34, 0.49, 0.70, 0.85, 1.0)

        /** Where the scoring area ends, as a fraction of the radius: the Double's outer edge. */
        val DOUBLE_EDGE = FRACTIONS[5]

        /** Width of the Treble and the Double as a fraction of the radius, before any widening. */
        private const val RING_FRACTION = 0.15

        /** Real outer edges in 0.1 mm of the six scoring bands, from [Board.RING_DIAMETERS]. */
        private val REAL_EDGES = Board.RING_DIAMETERS.map { it / 2.0 }

        /** Real inner edges of the six bands. */
        private val REAL_INNER = listOf(0.0) + REAL_EDGES.dropLast(1)

        private const val BANDS = 6
        private const val MISS_BAND = 6
        private const val MAX_RADIUS = BoardPosition.MAX_COORDINATE.toDouble()

        /** Rounding never needs more; the board-input tests check every pixel against it. */
        const val MAX_STEPS = 4

        /** Angle of the wire counterclockwise of segment [index], in radians. */
        fun wireAngle(index: Int): Double = Board.BOUNDARIES[index].let { atan2(it.y.toDouble(), it.x.toDouble()) }

        /**
         * The index into [Board.SEGMENT_ORDER] of the segment holding the board point ([bx], [by]):
         * the core's cross-product test, run on unrounded coordinates.
         */
        fun segmentIndex(bx: Double, by: Double): Int {
            val wires = Board.BOUNDARIES
            for (i in wires.indices) {
                val next = wires[(i + 1) % wires.size]
                if (cross(wires[i], bx, by) <= 0 && cross(next, bx, by) > 0) return i
            }
            error("every point outside the Bull lies in exactly one segment")
        }

        private fun cross(direction: Board.Direction, x: Double, y: Double): Double = direction.x * y - direction.y * x

        /** The middle direction of the segment of [number], in radians. */
        private fun segmentMiddle(number: Int): Double {
            val index = Board.SEGMENT_ORDER.indexOf(number)
            return (90.0 - 18.0 * index) * PI / 180
        }

        /** [angle] brought into (−π, π]. */
        private fun normalise(angle: Double): Double {
            var a = angle
            while (a > PI) a -= 2 * PI
            while (a <= -PI) a += 2 * PI
            return a
        }
    }
}
