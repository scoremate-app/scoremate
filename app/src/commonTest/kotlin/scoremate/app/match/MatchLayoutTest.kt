package scoremate.app.match

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import kotlin.math.hypot
import kotlin.math.min
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import scoremate.app.board.BoardLayout
import scoremate.app.board.MIN_RING_WIDTH_DP
import scoremate.app.board.boardRadius
import scoremate.core.InputMethod

/** match-screen spec, "Landscape layout" and "Small windows" with the board: every window size gets a layout that fits. */
class MatchLayoutTest {
    private fun layoutFor(width: Int, height: Int) = DpSize(width.dp, height.dp).let { matchLayoutFor(it, it, InputMethod.Board, density = 1f) }

    /** What the layout leaves for the board, in dp. */
    private fun boardZone(layout: MatchLayout, width: Int, height: Int): Pair<Double, Double> = when (layout) {
        MatchLayout.Landscape -> {
            val card = landscapeCardWidth(DpSize(width.dp, height.dp)).value.toDouble()
            width - 2 * (16 + 8 + card) to height.toDouble()
        }
        MatchLayout.Portrait -> width.toDouble() to height - (8.0 + 188 + 8 + 76 + 8 + 56 + 12)
        MatchLayout.Compact, MatchLayout.CompactWithNotice -> width.toDouble() to height - (8.0 + 76 + 8 + 56 + 12)
    }

    @Test
    fun everyWindowSize() {
        for (w in 1..1400) {
            for (h in 1..1400) {
                val layout = layoutFor(w, h)
                val (zoneWidth, zoneHeight) = boardZone(layout, w, h)
                val fits = min(zoneWidth, zoneHeight) >= 262
                assertEquals(layout != MatchLayout.CompactWithNotice, fits, "$w × $h dp: $layout")
            }
        }
    }

    @Test
    fun knownPhones() {
        assertEquals(MatchLayout.Compact, layoutFor(360, 592), "360 × 640 without its bars")
        assertEquals(MatchLayout.Portrait, layoutFor(360, 640))
        assertEquals(MatchLayout.Portrait, layoutFor(411, 914))
        assertEquals(MatchLayout.Landscape, layoutFor(640, 360))
        assertEquals(MatchLayout.Landscape, layoutFor(914, 412))
    }

    @Test
    fun theSplitScreenThatCrashedGetsNoPortraitLayout() {
        // Task 2.1: 411 × 452 dp, less 49 dp of status bar.
        assertEquals(MatchLayout.CompactWithNotice, layoutFor(411, 403))
        assertEquals(MatchLayout.Compact, layoutFor(411, 422))
    }

    @Test
    fun hidingTheBarsDoesNotChangeTheLayout() {
        // A low landscape window that only fits with the bars hidden.
        assertEquals(MatchLayout.Landscape, matchLayoutFor(landscape = DpSize(640.dp, 280.dp), portrait = DpSize(592.dp, 232.dp), InputMethod.Board, density = 1f))
    }

    @Test
    fun cardWidths() {
        assertEquals(212.dp, landscapeCardWidth(DpSize(914.dp, 412.dp)), "as on the artboard")
        assertEquals(148.dp, landscapeCardWidth(DpSize(640.dp, 360.dp)), "a narrow phone")
    }

    @Test
    fun cornerButtonsCoverNoScoringArea() {
        for (w in 606..1400) {
            for (h in 262 until w) {
                val (zoneWidth, zoneHeight) = boardZone(MatchLayout.Landscape, w, h)
                val radius = boardRadius(zoneWidth, zoneHeight, 1.0)!!
                val double = BoardLayout.DOUBLE_EDGE * radius
                // ⋯: a 48 dp square; Undo: a 56 dp circle; both 12 dp from the edge, in the right corners.
                val menu = hypot(zoneWidth / 2 - 48, zoneHeight / 2 - 12 - 48)
                val undo = hypot(zoneWidth / 2 - 28, zoneHeight / 2 - 12 - 28) - 28
                assertTrue(menu > double && undo > double, "$w × $h dp: $menu, $undo, Double ends at $double")
            }
        }
        // The constant above is where the Double is really drawn.
        assertEquals(BoardLayout.DOUBLE_EDGE * 120, BoardLayout(120.0, MIN_RING_WIDTH_DP).edges[5], 1e-9)
    }
}
