package scoremate.app.match

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import kotlin.math.floor
import kotlin.math.roundToInt
import scoremate.app.board.MIN_BOARD_ZONE_DP
import scoremate.core.InputMethod

/** The ways to lay out the Match screen (match-screen spec, "Landscape layout" and "Small windows"). */
enum class MatchLayout {
    /** The board or the Keypad in the middle, one card per Side on the left and right. */
    Landscape,

    /** Both cards above each other, then the Visit row, then the board or the Keypad. */
    Portrait,

    /** As [Portrait], with both Sides in one compact row. */
    Compact,

    /** As [Compact], with no room for the chosen input: a notice takes its place. */
    CompactWithNotice,
}

// All measures in dp.

/** Portrait: the Side to throw's card, the waiting Side's, and both together with the gap between them. */
internal const val ACTIVE_CARD = 188
internal const val WAITING_CARD = 76
internal const val PORTRAIT_CARDS = ACTIVE_CARD + 8 + WAITING_CARD

/** The one row both cards share in the compact layout. */
internal const val COMPACT_CARDS = 76

internal const val VISIT_ROW = 56

/** The round Undo button, in the Visit row or in the corner of the landscape input area. */
internal const val UNDO_BUTTON = 56

/** What lies above the input area besides the cards: margins, the gap and the Visit row. */
private const val ABOVE_THE_INPUT = 8 + 8 + VISIT_ROW + 12
internal const val COMPACT_ABOVE_THE_INPUT = COMPACT_CARDS + ABOVE_THE_INPUT

/** Landscape, from the artboard: the margins at both sides and the gaps beside the input area. */
internal const val LANDSCAPE_EDGE = 16
internal const val LANDSCAPE_GAP = 8

/** A landscape card is as wide as on the artboard, or down to [LANDSCAPE_MIN_CARD] on narrow phones. */
internal const val LANDSCAPE_CARD = 212
internal const val LANDSCAPE_MIN_CARD = 148

/** What the corner buttons add to the width of the landscape board zone. */
private const val LANDSCAPE_CORNERS = 16

/** What the two cards take at least of the width, with the margins and gaps beside them. */
private const val LANDSCAPE_MIN_CARDS = 2 * (LANDSCAPE_EDGE + LANDSCAPE_GAP + LANDSCAPE_MIN_CARD)

/**
 * The first layout that leaves room for [input]: a board of at least 240 dp, or a Keypad with keys of
 * 48 dp (design 5 of keypad-input). [landscape] is the usable size with the system bars hidden, as that
 * layout hides them, and [portrait] the one beside the bars. Neither depends on whether the bars are
 * visible right now, so hiding them cannot change the layout.
 *
 * [density] is in pixels per dp: a window that misses a limit of the Keypad only because it was rounded
 * down to the pixel still counts as big enough. The board allows for that itself.
 */
fun matchLayoutFor(landscape: DpSize, portrait: DpSize, input: InputMethod, density: Float): MatchLayout {
    val keypad = input == InputMethod.Keypad
    val board = DpSize(MIN_BOARD_ZONE_DP.dp, MIN_BOARD_ZONE_DP.dp)
    val besideTheCards = if (keypad) DpSize(KEYPAD_MIN_WIDTH.dp, LANDSCAPE_KEYPAD_MIN_HEIGHT.dp) else board
    val belowTheCards = if (keypad) DpSize((KEYPAD_MIN_WIDTH + 2 * KEYPAD_EDGE).dp, PORTRAIT_KEYPAD_MIN_HEIGHT.dp) else board

    fun Dp.reaches(limit: Dp) = if (keypad) (value * density).roundToInt() >= floor(limit.value * density) else this >= limit
    fun portraitFits(cards: Int) =
        portrait.width.reaches(belowTheCards.width) && portrait.height.reaches((cards + ABOVE_THE_INPUT).dp + belowTheCards.height)
    return when {
        landscape.width > landscape.height &&
            landscape.width.reaches(LANDSCAPE_MIN_CARDS.dp + besideTheCards.width) &&
            landscape.height.reaches(besideTheCards.height) -> MatchLayout.Landscape
        portraitFits(PORTRAIT_CARDS) -> MatchLayout.Portrait
        portraitFits(COMPACT_CARDS) -> MatchLayout.Compact
        else -> MatchLayout.CompactWithNotice
    }
}

/**
 * The width of each card in a [landscape] window: as on the artboard, or narrower so that the board
 * zone can be as wide as it is high, plus the corner buttons. What is left over goes to the board zone.
 * The Keypad gets the same, so switching the input moves nothing else.
 */
fun landscapeCardWidth(landscape: DpSize): Dp {
    val besideTheBoard = landscape.width - (2 * (LANDSCAPE_EDGE + LANDSCAPE_GAP)).dp
    return ((besideTheBoard - landscape.height - LANDSCAPE_CORNERS.dp) / 2).coerceIn(LANDSCAPE_MIN_CARD.dp, LANDSCAPE_CARD.dp)
}
