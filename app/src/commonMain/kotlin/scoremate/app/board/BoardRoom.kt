package scoremate.app.board

import kotlin.math.floor
import kotlin.math.min

/** Space in dp kept between the board's edge and the zone's sides, as in the artboards. */
const val BOARD_MARGIN_DP = 11.0

/** The narrowest in dp a Treble or Double may be drawn (board-input spec). */
const val MIN_RING_WIDTH_DP = 27.0

/** The smallest board in dp on which every area can be tapped safely (board-input spec). */
const val MIN_BOARD_DIAMETER_DP = 240.0

/** The smallest zone in dp, in either direction, that holds a board. */
const val MIN_BOARD_ZONE_DP = MIN_BOARD_DIAMETER_DP + 2 * BOARD_MARGIN_DP

/**
 * The radius in pixels of the board in a zone of [width] × [height] pixels at [density] pixels per dp,
 * or `null` when the zone leaves no room for a board of [MIN_BOARD_DIAMETER_DP]. Layout hands out whole
 * pixels, so a zone rounded down to the pixel still counts as big enough.
 */
fun boardRadius(width: Double, height: Double, density: Double): Double? {
    val side = min(width, height)
    if (side < floor(MIN_BOARD_ZONE_DP * density)) return null
    return side / 2 - BOARD_MARGIN_DP * density
}

/**
 * Whether a touch that has moved [distance] pixels from where it went down is still a tap. Beyond the
 * system's [limit] it is a swipe, which enters no Dart (board-input spec).
 */
fun isTap(distance: Float, limit: Float): Boolean = distance <= limit
