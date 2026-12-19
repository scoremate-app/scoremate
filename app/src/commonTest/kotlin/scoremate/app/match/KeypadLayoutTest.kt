package scoremate.app.match

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import scoremate.core.InputMethod

/** keypad-input spec, "No Keypad without room for its keys", and match-screen spec, "Small windows". */
class KeypadLayoutTest {
    /** The usable window in whole pixels, as the screen gets it, and its size in dp. */
    private class Window(val width: Int, val height: Int, val density: Float) {
        val size = DpSize((width / density).dp, (height / density).dp)

        fun layout(input: InputMethod) = matchLayoutFor(size, size, input, density)

        private fun px(dp: Int) = (dp * density).roundToInt()

        /** What the layout leaves for the Keypad, every distance rounded to the pixel as Compose does. */
        fun area(layout: MatchLayout): Pair<Int, Int> = when (layout) {
            MatchLayout.Landscape -> width - 2 * (px(16) + px(8) + (landscapeCardWidth(size).value * density).roundToInt()) to height
            MatchLayout.Portrait -> width - 2 * px(16) to height - (px(8) + px(188 + 8 + 76) + px(8) + px(56) + px(12))
            else -> width - 2 * px(16) to height - (px(8) + px(76) + px(8) + px(56) + px(12))
        }

        fun keys(layout: MatchLayout) = area(layout).let { (w, h) -> keypadSizes(w, h, density, layout == MatchLayout.Landscape) }
    }

    /** [width] × [height] dp, rounded down to whole pixels. */
    private fun window(width: Int, height: Int, density: Float) =
        Window(floor(width * density).toInt(), floor(height * density).toInt(), density)

    private fun check(width: Int, height: Int, board: MatchLayout, keypad: MatchLayout, key: Int) {
        for (density in DENSITIES) {
            val window = window(width, height, density)
            val name = "$width × $height dp at $density"
            assertEquals(board, window.layout(InputMethod.Board), "$name, board")
            assertEquals(keypad, window.layout(InputMethod.Keypad), "$name, Keypad")
            assertEquals(key, (window.keys(keypad)!!.number / density).roundToInt(), "$name, number keys")
        }
    }

    @Test
    fun theSizesOfTheDesign() {
        check(360, 568, MatchLayout.Compact, MatchLayout.Compact, key = 63)
        check(360, 692, MatchLayout.Portrait, MatchLayout.Portrait, key = 48)
        check(360, 668, MatchLayout.Portrait, MatchLayout.Compact, key = 64)
        check(411, 841, MatchLayout.Portrait, MatchLayout.Portrait, key = 64)
        check(411, 817, MatchLayout.Portrait, MatchLayout.Portrait, key = 64)
        check(640, 360, MatchLayout.Landscape, MatchLayout.Landscape, key = 48)
        check(914, 412, MatchLayout.Landscape, MatchLayout.Landscape, key = 60)
    }

    @Test
    fun aLargePhoneKeepsLargeCardsAndKeys() = check(427, 850, MatchLayout.Portrait, MatchLayout.Portrait, key = 64)

    @Test
    fun theLimitsOfTheDesign() {
        fun layoutFor(width: Int, height: Int) = window(width, height, 1f).layout(InputMethod.Keypad)
        assertEquals(MatchLayout.Landscape, layoutFor(616, 360))
        assertEquals(MatchLayout.CompactWithNotice, layoutFor(615, 360))
        assertEquals(MatchLayout.CompactWithNotice, layoutFor(616, 359))
        assertEquals(MatchLayout.Portrait, layoutFor(304, 692))
        assertEquals(MatchLayout.Compact, layoutFor(304, 691))
        assertEquals(MatchLayout.Compact, layoutFor(304, 496))
        assertEquals(MatchLayout.CompactWithNotice, layoutFor(304, 495))
        assertEquals(MatchLayout.CompactWithNotice, layoutFor(303, 900))
        // 64 dp keys from 768 and 572 dp.
        assertEquals(listOf(64, 63), listOf(768, 767).map { window(304, it, 1f).keys(MatchLayout.Portrait)!!.number })
        assertEquals(listOf(64, 63), listOf(572, 571).map { window(304, it, 1f).keys(MatchLayout.Compact)!!.number })
    }

    @Test
    fun everyWindowSizeGivesAWholeKeypadOrTheNotice() {
        for (density in DENSITIES) {
            val least = 48 * density
            for (w in 1..1400) {
                for (h in 1..1400) {
                    val window = window(w, h, density)
                    val layout = window.layout(InputMethod.Keypad)
                    val landscape = w > h && w >= 616 && h >= 360
                    val portrait = w >= 304 && h >= 496
                    assertEquals(!landscape && !portrait, layout == MatchLayout.CompactWithNotice, "$w × $h dp at $density: $layout")
                    if (layout == MatchLayout.CompactWithNotice) continue
                    val (width, height) = window.area(layout)
                    val keys = window.keys(layout) ?: error("no Keypad at $w × $h dp, $density: $layout")
                    val fits = keys.height + keys.below <= height && keys.below >= 0 && 5 * least + 4 * keys.columnGap <= width
                    val gaps = keys.columnGap > 8 * density - 2 && keys.gap > 8 * density - 1
                    val rightSize = gaps && keys.number >= least && keys.number <= 64 * density && keys.rings >= least && keys.bottom >= least
                    // What ⋯ and Undo leave for the three rings and the three keys beside them.
                    val rings = (width - 48 * density - keys.columnGap - 2 * 4 * density) / 3
                    val bottom = (width - (if (layout == MatchLayout.Landscape) 56 * density + keys.columnGap else 0f) - 2 * keys.columnGap) / 3
                    assertTrue(fits && rightSize && rings >= least && bottom >= least, "$w × $h dp at $density: $layout, $keys in $width × $height")
                }
            }
        }
    }

    @Test
    fun rowsGrowTogether() {
        val half = assertNotNull(keypadSizes(400, 336 + 38, 1f, landscape = false))
        assertEquals(KeypadSizes(rings = 50, number = 56, bottom = 52, gap = 8, columnGap = 8, below = 8), half)
        val landscape = assertNotNull(keypadSizes(400, 360 + 34, 1f, landscape = true))
        assertEquals(KeypadSizes(rings = 50, number = 56, bottom = 56, gap = 8, columnGap = 8, below = 12), landscape)
    }

    private companion object {
        val DENSITIES = listOf(1f, 2.625f, 3.5f)
    }
}
