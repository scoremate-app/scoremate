package scoremate.app.match

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import scoremate.app.board.boardRadius
import scoremate.app.resources.Res
import scoremate.app.resources.moment_180
import scoremate.app.resources.moment_bust
import scoremate.app.resources.moment_checkout
import scoremate.app.theme.tokens

/** The Moment on screen, and how far it has sprung up. */
class ShownMoment(val number: Int, val moment: Moment) {
    internal val scale = Animatable(0.6f)
    internal val alpha = Animatable(0f)
}

/** How long Bust, 180 and Leg won stay (moments spec). The system's animation scale does not change it. */
private const val MOMENT_MILLIS = 1_000L

/**
 * Plays [feedback]: its haptic, and for Bust, 180 and Leg won the Moment, which is returned while it
 * is to be shown. The next Dart or Undo brings a new [feedback], which ends both at once. Call it above
 * the choice of layout, so that rotating the phone does not cut a Moment off (design 6).
 *
 * Match won is left alone; it belongs to [MatchWonOverlay].
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun playFeedback(feedback: Feedback?, onPlayed: () -> Unit): ShownMoment? {
    val haptics = LocalHapticFeedback.current
    val motion = MaterialTheme.motionScheme
    var shown by remember { mutableStateOf<ShownMoment?>(null) }
    LaunchedEffect(feedback?.number) {
        shown = null
        if (feedback == null || feedback.played || feedback.moment == Moment.MatchWon) return@LaunchedEffect
        onPlayed()
        launch { haptics.perform(feedback.moment) }
        val moment = feedback.moment ?: return@LaunchedEffect
        val current = ShownMoment(feedback.number, moment)
        shown = current
        // With "Remove animations" on, springs are at their end at once.
        val appearing = launch {
            launch { current.alpha.animateTo(1f, motion.fastEffectsSpec()) }
            current.scale.animateTo(1f, motion.fastSpatialSpec())
        }
        delay(MOMENT_MILLIS)
        appearing.cancel()
        current.alpha.animateTo(0f, motion.fastEffectsSpec())
        shown = null
    }
    return shown?.takeIf { it.number == feedback?.number }
}

/**
 * Bust, 180 or Leg won over the input area (moments spec, "Look of Bust, 180 and Leg won"). Taps go
 * through it to the board or the Keypad, so nothing here may be a Surface: that swallows touches.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MomentView(shown: ShownMoment, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val layer = Modifier.graphicsLayer {
        alpha = shown.alpha.value.coerceIn(0f, 1f)
        scaleX = shown.scale.value
        scaleY = shown.scale.value
    }
    BoxWithConstraints(modifier.fillMaxSize()) {
        when (shown.moment) {
            Moment.Bust -> MomentPill(stringResource(Res.string.moment_bust), colors.errorContainer, colors.onErrorContainer, layer.align(Alignment.TopCenter))
            Moment.LegWon -> MomentPill(stringResource(Res.string.moment_checkout), colors.tertiary, colors.onTertiary, layer.align(Alignment.TopCenter))
            Moment.OneEighty -> {
                val density = LocalDensity.current
                val radius = boardRadius(constraints.maxWidth.toDouble(), constraints.maxHeight.toDouble(), density.density.toDouble())
                    ?: return@BoxWithConstraints // No board to appear over.
                val diameter = with(density) { (radius * 2 * SHAPE_TO_BOARD).toFloat().toDp() }
                Box(
                    layer.align(Alignment.Center).size(diameter).background(colors.tertiaryContainer, MaterialShapes.Cookie12Sided.toShape()),
                    contentAlignment = Alignment.Center,
                ) {
                    val style = tokens.scoreXl
                    Text(
                        stringResource(Res.string.moment_180),
                        style = style,
                        color = colors.onTertiaryContainer,
                        autoSize = TextAutoSize.StepBased(minFontSize = 32.sp, maxFontSize = style.fontSize),
                        maxLines = 1,
                        softWrap = false,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(0.76f),
                    )
                }
            }
            Moment.MatchWon -> Unit
        }
    }
}

@Composable
private fun MomentPill(text: String, container: Color, content: Color, modifier: Modifier) {
    val t = tokens
    Text(
        text,
        style = MaterialTheme.typography.headlineLarge,
        color = content,
        maxLines = 1,
        modifier = Modifier.padding(top = t.space4).then(modifier).background(container, RoundedCornerShape(50)).padding(horizontal = t.space6, vertical = t.space2),
    )
}

/** The 180 shape's width as a share of the board's diameter. */
private const val SHAPE_TO_BOARD = 0.6
