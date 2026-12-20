package scoremate.app.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * What Material 3 has no role for: the board's colours (the same in every theme), spacing and
 * radii from the design tokens (docs/design/tokens.json).
 */
@Immutable
data class ScoreMateTokens(
    val board: BoardColors = BoardColors(),
    /** A Dart's dot on the board, see [dartDotFor]. */
    val dartDot: Color = Color.Unspecified,
    val space1: Dp = 4.dp,
    val space2: Dp = 8.dp,
    val space3: Dp = 12.dp,
    val space4: Dp = 16.dp,
    val space6: Dp = 24.dp,
    val space8: Dp = 32.dp,
    val radiusSm: Dp = 8.dp,
    val radiusMd: Dp = 16.dp,
    val radiusLg: Dp = 28.dp,
    val targetMin: Dp = 48.dp,
    val scoreXl: TextStyle = TextStyle.Default,
    val scoreMd: TextStyle = TextStyle.Default,
)

/** Real dartboard colours; they never change with the theme. */
@Immutable
data class BoardColors(
    val black: Color = Color(0xFF1A1A1A),
    val cream: Color = Color(0xFFE6D2AA),
    val red: Color = Color(0xFFCF343A),
    val green: Color = Color(0xFF309F6A),
    val white: Color = Color(0xFFF6F3EC),
    val wire: Color = Color(0xFF8F8A7E),
)

val LocalScoreMateTokens = staticCompositionLocalOf { ScoreMateTokens() }
