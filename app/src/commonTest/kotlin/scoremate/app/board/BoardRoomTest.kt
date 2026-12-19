package scoremate.app.board

import kotlin.math.min
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import scoremate.app.ui.isTap

/** board-input spec, "No board without room to aim": a board or the notice, never a crash. */
class BoardRoomTest {
    /** What [DartBoard] does with its zone: a board, or `null` for the notice. */
    private fun boardIn(width: Double, height: Double, density: Double): BoardLayout? =
        boardRadius(width, height, density)?.let { BoardLayout(it, MIN_RING_WIDTH_DP * density) }

    @Test
    fun everyZoneGivesABoardOrTheNotice() {
        for (density in DENSITIES) {
            for (w in 0..1400) {
                for (h in 0..1400) {
                    val board = boardIn(w * density, h * density, density)
                    assertEquals(min(w, h) >= 262, board != null, "$w × $h dp at $density")
                }
            }
        }
    }

    @Test
    fun theSplitScreenThatCrashed() {
        // Task 2.1: half of a 1080 × 2400 px screen at 420 dpi left the board 1080 × 123 px.
        assertNull(boardIn(1080.0, 123.0, 2.625))
    }

    @Test
    fun justEnoughRoom() {
        for (density in DENSITIES) {
            val board = assertNotNull(boardIn(262 * density, 500 * density, density))
            assertEquals(120 * density, board.radius, 1e-9)
            assertEquals(27 * density, board.trebleWidth, 1e-9)
            // "Every Single band is about 12 dp wide or more."
            assertTrue(board.edges[2] - board.edges[1] >= 11.5 * density, "inner Single")
            assertTrue(board.edges[4] - board.edges[3] >= 11.5 * density, "outer Single")
        }
    }

    @Test
    fun tooLittleRoom() {
        for (density in DENSITIES) assertNull(boardIn(261 * density, 500 * density, density))
    }

    @Test
    fun aZoneRoundedDownToWholePixelsStillCounts() {
        // 262 dp are 687.75 px at this density; layout hands out whole pixels.
        assertNotNull(boardIn(687.0, 1200.0, 2.625))
    }

    @Test
    fun aTapEndsAtTheLimit() {
        val limit = 21f
        assertTrue(isTap(0f, limit))
        assertTrue(isTap(20.9f, limit), "just below the limit")
        assertFalse(isTap(21.1f, limit), "just above the limit")
    }

    private companion object {
        val DENSITIES = listOf(1.0, 2.625, 3.5)
    }
}
