package scoremate.app.match

import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.min
import kotlin.math.roundToInt

// All measures in dp (design 5 of keypad-input).

/** The least width and height of a key (keypad-input spec). */
private const val KEY = 48

/** Between keys, and between the rows. */
internal const val KEY_GAP = 8

/** Portrait: beside the Keypad, and what stays free below it. */
internal const val KEYPAD_EDGE = 16
private const val BELOW_PORTRAIT = 8

/** Landscape: what stays free above and below, which is where ⋯ and Undo sit beside the board. */
internal const val LANDSCAPE_CORNER = 12

/** Five keys and their gaps. */
internal const val KEYPAD_MIN_WIDTH = 5 * KEY + 4 * KEY_GAP

internal const val PORTRAIT_KEYPAD_MIN_HEIGHT = 6 * KEY + 5 * KEY_GAP + BELOW_PORTRAIT
internal const val LANDSCAPE_KEYPAD_MIN_HEIGHT = 5 * KEY + UNDO_BUTTON + 5 * KEY_GAP + 2 * LANDSCAPE_CORNER

/** From the smallest to the full height of a kind of row. */
private class RowHeight(val smallest: Int, val full: Int)

private val RINGS = RowHeight(KEY, 52)
private val NUMBERS = RowHeight(KEY, 64)
private val PORTRAIT_BOTTOM = RowHeight(KEY, 56)

/** As high as the Undo button beside it, which keeps its size and place. */
private val LANDSCAPE_BOTTOM = RowHeight(UNDO_BUTTON, UNDO_BUTTON)

/** The heights of the Keypad's rows, the gaps, and the space under it, in pixels. */
internal data class KeypadSizes(
    val rings: Int,
    val number: Int,
    val bottom: Int,
    /** Between the rows. */
    val gap: Int,
    /** Between the keys of a row. */
    val columnGap: Int,
    val below: Int,
) {
    /** The rings, four rows of numbers, the bottom row, and the gaps between them. */
    val height: Int get() = rings + 4 * number + bottom + 5 * gap
}

/**
 * The rows of a Keypad in an area of [width] × [height] pixels at [density] pixels per dp, or `null`
 * when its keys would have to be smaller than 48 dp. Every row grows by the same share of the way from
 * its smallest to its full height. A pixel lost to rounding, here or in the layout around it, comes out
 * of the space below or out of a gap, never out of a key.
 */
internal fun keypadSizes(width: Int, height: Int, density: Float, landscape: Boolean): KeypadSizes? {
    val bottom = if (landscape) LANDSCAPE_BOTTOM else PORTRAIT_BOTTOM
    val margins = if (landscape) 2 * LANDSCAPE_CORNER else BELOW_PORTRAIT
    val smallest = RINGS.smallest + 4 * NUMBERS.smallest + bottom.smallest + 5 * KEY_GAP
    val full = RINGS.full + 4 * NUMBERS.full + bottom.full + 5 * KEY_GAP
    val share = ((height / density - margins - smallest) / (full - smallest)).coerceIn(0f, 1f)
    fun pixels(row: RowHeight) = floor((row.smallest + share * (row.full - row.smallest)) * density).toInt()

    val gap = floor(KEY_GAP * density).toInt()
    val columnGap = min(gap, (width - 5 * ceil(KEY * density).toInt()) / 4)
    val sizes = KeypadSizes(pixels(RINGS), pixels(NUMBERS), pixels(bottom), gap, columnGap, below = 0)
    val room = height - sizes.height
    if (columnGap < gap - 1 || room < 0) return null
    return sizes.copy(below = min(((if (landscape) LANDSCAPE_CORNER else BELOW_PORTRAIT) * density).roundToInt(), room))
}
