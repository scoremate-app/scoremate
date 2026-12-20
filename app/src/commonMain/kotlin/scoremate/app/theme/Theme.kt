package scoremate.app.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.Font
import scoremate.app.resources.Res
import scoremate.app.resources.google_sans_flex
import scoremate.store.Brightness
import scoremate.store.Look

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

/** Whether this look is dark now: with System it follows the phone, also while the app is open. */
val Look.isDark: Boolean
    @Composable @ReadOnlyComposable get() = when (brightness) {
        Brightness.System -> isSystemInDarkTheme()
        Brightness.Dark -> true
        Brightness.Light -> false
    }

/**
 * The one theme: the colours of [look], type, tokens, and Material 3 Expressive's springs for every
 * motion.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ScoreMateTheme(look: Look, content: @Composable () -> Unit) {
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
        dartDot = dartDotFor(look.color),
        scoreXl = style(96, 96, 700, -2.0).copy(fontFeatureSettings = TABULAR),
        scoreMd = style(48, 52, 600, -1.0).copy(fontFeatureSettings = TABULAR),
    )
    CompositionLocalProvider(LocalScoreMateTokens provides tokens) {
        MaterialTheme(
            colorScheme = colorSchemeFor(look.color, look.isDark),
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
