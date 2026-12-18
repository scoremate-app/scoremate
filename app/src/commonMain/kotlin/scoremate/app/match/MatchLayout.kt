package scoremate.app.match

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import scoremate.app.board.MIN_BOARD_ZONE_DP

/** The ways to lay out the Match screen (match-screen spec, "Landscape layout" and "Small windows"). */
enum class MatchLayout {
    /** The board in the middle, one card per Side on the left and right. */
    Landscape,

    /** Both cards above each other, then the Visit row, then the board. */
    Portrait,

    /** As [Portrait], with both Sides in one compact row. */
    Compact,

    /** As [Compact], with no room for the board: a notice takes its place. */
    CompactWithoutBoard,
}

// All measures in dp.

/** Portrait: the Side to throw's card, the waiting Side's, and both together with the gap between them. */
internal const val ACTIVE_CARD = 188
internal const val WAITING_CARD = 76
internal const val PORTRAIT_CARDS = ACTIVE_CARD + 8 + WAITING_CARD

/** The one row both cards share in the compact layout. */
internal const val COMPACT_CARDS = 76

internal const val VISIT_ROW = 56

/** What lies above the board besides the cards: margins, the gap and the Visit row. */
private const val ABOVE_THE_BOARD = 8 + 8 + VISIT_ROW + 12
internal const val COMPACT_ABOVE_THE_BOARD = COMPACT_CARDS + ABOVE_THE_BOARD

/** Landscape, from the artboard: the margins at both sides and the gaps beside the board zone. */
internal const val LANDSCAPE_EDGE = 16
internal const val LANDSCAPE_GAP = 8

/** A landscape card is as wide as on the artboard, or down to [LANDSCAPE_MIN_CARD] on narrow phones. */
internal const val LANDSCAPE_CARD = 212
internal const val LANDSCAPE_MIN_CARD = 148

/** What the corner buttons add to the width of the landscape board zone. */
private const val LANDSCAPE_CORNERS = 16

private const val LANDSCAPE_MIN_WIDTH = 2 * (LANDSCAPE_EDGE + LANDSCAPE_GAP + LANDSCAPE_MIN_CARD) + MIN_BOARD_ZONE_DP

/**
 * The first layout that leaves a board of at least 240 dp (design 2). [landscape] is the usable size
 * with the system bars hidden, as that layout hides them, and [portrait] the one beside the bars.
 * Neither depends on whether the bars are visible right now, so hiding them cannot change the layout.
 */
fun matchLayoutFor(landscape: DpSize, portrait: DpSize): MatchLayout {
    val zone = MIN_BOARD_ZONE_DP.dp
    return when {
        landscape.width > landscape.height && landscape.width >= LANDSCAPE_MIN_WIDTH.dp && landscape.height >= zone -> MatchLayout.Landscape
        portrait.width < zone -> MatchLayout.CompactWithoutBoard
        portrait.height >= (PORTRAIT_CARDS + ABOVE_THE_BOARD).dp + zone -> MatchLayout.Portrait
        portrait.height >= COMPACT_ABOVE_THE_BOARD.dp + zone -> MatchLayout.Compact
        else -> MatchLayout.CompactWithoutBoard
    }
}

/**
 * The width of each card in a [landscape] window: as on the artboard, or narrower so that the board
 * zone can be as wide as it is high, plus the corner buttons. What is left over goes to the board zone.
 */
fun landscapeCardWidth(landscape: DpSize): Dp {
    val besideTheBoard = landscape.width - (2 * (LANDSCAPE_EDGE + LANDSCAPE_GAP)).dp
    return ((besideTheBoard - landscape.height - LANDSCAPE_CORNERS.dp) / 2).coerceIn(LANDSCAPE_MIN_CARD.dp, LANDSCAPE_CARD.dp)
}
