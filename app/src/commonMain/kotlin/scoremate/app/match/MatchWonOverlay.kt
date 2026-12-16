package scoremate.app.match

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/**
 * The Match-won Moment, held above the navigation, because it covers the Match screen, stays while the
 * route changes underneath, and lands on the summary (design 8).
 */
@Stable
class MatchWonMoment {
    /** One run: it opens the summary by itself, at the latest when it ends. */
    internal class Run(val openSummary: () -> Unit) {
        /** 0 to [FULL]: how far the shape has grown from nothing to covering the window. */
        val grown = Animatable(0f)

        /** 0 to [FULL]: how far it has shrunk from there to the result badge. */
        val shrunk = Animatable(0f)
        val alpha = Animatable(1f)
    }

    internal var run by mutableStateOf<Run?>(null)

    /** Where the summary's result badge is, in the window; `null` until it has been laid out. */
    var badge by mutableStateOf<Rect?>(null)

    /** Starts the Moment. [openSummary] replaces the Match with the summary; calling it again does nothing. */
    fun start(openSummary: () -> Unit) {
        badge = null
        run = Run(openSummary)
    }
}

/** Draws [moment] over everything while it runs, and takes every tap and the back gesture: both skip it. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MatchWonOverlay(moment: MatchWonMoment) {
    val run = moment.run ?: return
    val haptics = LocalHapticFeedback.current
    val motion = MaterialTheme.motionScheme
    val shape = MaterialShapes.Cookie9Sided.toShape()
    val color = MaterialTheme.colorScheme.tertiaryContainer
    val end = {
        run.openSummary()
        if (moment.run === run) moment.run = null
    }

    LaunchedEffect(run) {
        val haptic = launch { haptics.perform(Moment.MatchWon) }
        val animated = currentCoroutineContext()[MotionDurationScale]?.scaleFactor != 0f
        if (!animated) {
            // "Remove animations": straight to the summary, only the haptic stays.
            run.openSummary()
            haptic.join()
        } else {
            withTimeoutOrNull(MATCH_WON_MILLIS) {
                val growing = launch { run.grown.animateTo(FULL, motion.slowSpatialSpec()) }
                snapshotFlow { run.grown.value }.first { it >= COVERED }
                run.openSummary()
                snapshotFlow { moment.badge }.first { it != null }
                growing.cancel()
                val shrinking = launch { run.shrunk.animateTo(FULL, motion.defaultSpatialSpec()) }
                snapshotFlow { run.shrunk.value }.first { it >= LANDED }
                // The badge underneath has the same shape and colour, so only the result fades in,
                // while the spring settles.
                run.alpha.animateTo(0f, motion.defaultEffectsSpec())
                shrinking.cancel()
            }
        }
        end()
    }

    NavigationBackHandler(rememberNavigationEventState(NavigationEventInfo.None), onBackCompleted = end)
    Canvas(Modifier.fillMaxSize().pointerInput(run) { detectTapGestures { end() } }) {
        // Read in every frame, so rotating the phone meanwhile moves the shape along.
        val full = size.maxDimensionToCorners * FILL * run.grown.value / FULL
        val covering = Rect(Offset(size.width / 2 - full / 2, size.height / 2 - full / 2), Size(full, full))
        val rect = moment.badge?.let { lerp(covering, it, run.shrunk.value / FULL) } ?: covering
        if (rect.width <= 0) return@Canvas
        translate(rect.left, rect.top) {
            drawOutline(shape.createOutline(rect.size, layoutDirection, this), color, alpha = run.alpha.value.coerceIn(0f, 1f))
        }
    }
}

/** The whole Moment takes no longer than this (moments spec), at any animation scale. */
private const val MATCH_WON_MILLIS = 1_500L

/** The springs run in percent: their default end threshold is then too small to be seen as a jump. */
private const val FULL = 100f

/** The width of a circle through the corners of this area. */
private val Size.maxDimensionToCorners: Float get() = kotlin.math.hypot(width, height)

/** How much wider than that circle the cookie is at [FULL]: its notches reach in to about 84 %, plus a reserve. */
private const val FILL = 1.35f

/** The growth, in percent, from which the cookie's notches lie outside the window. */
private const val COVERED = FULL / FILL / 0.8f

/** The share of the way to the badge, in percent, from which the rest can no longer be seen. */
private const val LANDED = 99f
