package scoremate.app.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.Font
import scoremate.app.resources.Res
import scoremate.app.resources.google_sans_flex

/**
 * Indigo dark, the only colour theme in step 2 (docs/design/README.md). Taken from the
 * indigo-dark column of docs/design/tokens.json; from now on this code is the truth for it.
 */
val IndigoDark: ColorScheme = darkColorScheme(
    primary = Color(0xFFBDC2FF),
    onPrimary = Color(0xFF07159D),
    primaryContainer = Color(0xFF4F5BD5),
    onPrimaryContainer = Color(0xFFE7E7FF),
    secondary = Color(0xFFBFC3F8),
    onSecondary = Color(0xFF282C59),
    secondaryContainer = Color(0xFF3F4371),
    onSecondaryContainer = Color(0xFFADB1E6),
    tertiary = Color(0xFFE7B9D5),
    onTertiary = Color(0xFF45263C),
    tertiaryContainer = Color(0xFF5E3C53),
    onTertiaryContainer = Color(0xFFFFD7EF),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF12131A),
    onBackground = Color(0xFFE3E1EC),
    surface = Color(0xFF12131A),
    onSurface = Color(0xFFE3E1EC),
    surfaceVariant = Color(0xFF34343C),
    onSurfaceVariant = Color(0xFFC6C5D6),
    surfaceContainerLowest = Color(0xFF0D0E15),
    surfaceContainerLow = Color(0xFF1B1B22),
    surfaceContainer = Color(0xFF1F1F27),
    surfaceContainerHigh = Color(0xFF292931),
    surfaceContainerHighest = Color(0xFF34343C),
    outline = Color(0xFF908F9F),
    outlineVariant = Color(0xFF454654),
    inverseSurface = Color(0xFFE3E1EC),
    inverseOnSurface = Color(0xFF303038),
    inversePrimary = Color(0xFF4450CA),
    scrim = Color(0xFF000000),
)

/** Google Sans Flex, bundled with its licence (ADR-0003), one instance per weight the app uses. */
@Composable
private fun googleSansFlex(): FontFamily = FontFamily(
    listOf(400, 500, 600, 700).map { weight ->
        Font(
            Res.font.google_sans_flex,
            weight = FontWeight(weight),
            variationSettings = FontVariation.Settings(FontVariation.weight(weight)),
        )
    },
)

/** Tabular figures, so scores do not jump as digits change. */
private const val TABULAR = "tnum"

/** The one theme: colours, type, tokens, and Material 3 Expressive's springs for every motion. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ScoreMateTheme(content: @Composable () -> Unit) {
    val family = googleSansFlex()
    fun style(size: Int, line: Int, weight: Int, tracking: Double = 0.0) = TextStyle(
        fontFamily = family,
        fontSize = size.sp,
        lineHeight = line.sp,
        fontWeight = FontWeight(weight),
        letterSpacing = (tracking / size).em,
    )
    // Type scale from the tokens: headline 28/36, title 20/28, body 16/24, label 14/20, caption 12/16.
    val headline = style(28, 36, 600)
    val title = style(20, 28, 600)
    val body = style(16, 24, 400)
    val label = style(14, 20, 600, 0.1)
    val caption = style(12, 16, 500, 0.4)
    val typography = Typography(
        headlineLarge = headline, headlineMedium = headline, headlineSmall = headline,
        titleLarge = title, titleMedium = title, titleSmall = label,
        bodyLarge = body, bodyMedium = body, bodySmall = caption,
        labelLarge = label, labelMedium = label, labelSmall = caption,
    )
    val tokens = ScoreMateTokens(
        scoreXl = style(96, 96, 700, -2.0).copy(fontFeatureSettings = TABULAR),
        scoreMd = style(48, 52, 600, -1.0).copy(fontFeatureSettings = TABULAR),
    )
    CompositionLocalProvider(LocalScoreMateTokens provides tokens) {
        MaterialTheme(
            colorScheme = IndigoDark,
            motionScheme = MotionScheme.expressive(),
            typography = typography,
            content = content,
        )
    }
}

/** The design tokens Material 3 has no slot for. */
val tokens: ScoreMateTokens
    @Composable @ReadOnlyComposable get() = LocalScoreMateTokens.current

/** A text style with tabular figures, for any number that changes in place. */
fun TextStyle.tabular(): TextStyle = copy(fontFeatureSettings = TABULAR)
