package scoremate.app.board

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import scoremate.app.theme.tokens
import scoremate.core.Board
import scoremate.core.BoardPosition

/** A Dart's mark on the board: where it landed, and whether it belongs to a finished Visit. */
data class BoardMark(val position: BoardPosition, val dimmed: Boolean)

/** Space kept between the board's edge and the zone's sides, as in the Portrait artboard. */
private val BoardMargin = 11.dp

/** The narrowest a Treble or Double may be drawn (board-input spec). */
private val MinRingWidth = 27.dp

private val MarkRadius = 7.dp

/**
 * The stylised board, filling its zone. A tap anywhere in the zone gives a Dart through
 * [BoardLayout.tap]: beside the board and on the number ring, a Miss. Each tap is confirmed with a
 * light haptic tick; the caller decides whether the Dart is accepted.
 */
@Composable
fun DartBoard(
    marks: List<BoardMark>,
    enabled: Boolean,
    description: String,
    onTap: (BoardLayout.Tap) -> Unit,
    modifier: Modifier = Modifier,
) {
    val board = tokens.board
    val primary = MaterialTheme.colorScheme.primary
    val outline = MaterialTheme.colorScheme.outlineVariant
    val haptics = LocalHapticFeedback.current
    val measurer = rememberTextMeasurer()
    val numberStyle = MaterialTheme.typography.labelLarge.merge(
        TextStyle(color = board.white, fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
    )
    val currentOnTap by rememberUpdatedState(onTap)
    val currentEnabled by rememberUpdatedState(enabled)

    BoxWithConstraints(modifier) {
        val density = LocalDensity.current
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }
        val marginPx = with(density) { BoardMargin.toPx() }
        val radius = min(widthPx, heightPx) / 2 - marginPx
        val minRing = with(density) { MinRingWidth.toPx() }
        val layout = remember(radius, minRing) { BoardLayout(radius.toDouble(), minRing.toDouble()) }
        val markRadius = with(density) { MarkRadius.toPx() }

        Canvas(
            Modifier
                .fillMaxSize()
                .semantics { contentDescription = description }
                .pointerInput(layout) {
                    detectTapGestures { offset ->
                        if (!currentEnabled) return@detectTapGestures
                        val tap = layout.tap((offset.x - size.width / 2f).toDouble(), (offset.y - size.height / 2f).toDouble())
                        haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                        currentOnTap(tap)
                    }
                },
        ) {
            val centre = Offset(size.width / 2f, size.height / 2f)
            val e = layout.edges.map { it.toFloat() }
            drawCircle(board.black, e[6], centre)
            drawCircle(outline, e[6], centre, style = Stroke(1.5f))
            for (i in Board.SEGMENT_ORDER.indices) {
                val dark = i % 2 == 0
                val single = if (dark) board.black else board.cream
                val ring = if (dark) board.red else board.green
                val bands = listOf(e[1] to e[2] to single, e[2] to e[3] to ring, e[3] to e[4] to single, e[4] to e[5] to ring)
                for ((edges, colour) in bands) {
                    val path = sector(centre, edges.first, edges.second, BoardLayout.wireAngle(i))
                    drawPath(path, colour)
                    drawPath(path, board.wire, style = Stroke(1f))
                }
            }
            drawCircle(board.green, e[1], centre)
            drawCircle(board.wire, e[1], centre, style = Stroke(1f))
            drawCircle(board.red, e[0], centre)
            drawCircle(board.wire, e[0], centre, style = Stroke(1f))
            for ((i, number) in Board.SEGMENT_ORDER.withIndex()) {
                val angle = (90.0 - 18.0 * i) * PI / 180
                val r = layout.numberRadius
                val text = measurer.measure(number.toString(), numberStyle)
                val at = Offset(
                    centre.x + (r * cos(angle)).toFloat() - text.size.width / 2f,
                    centre.y - (r * sin(angle)).toFloat() - text.size.height / 2f,
                )
                drawText(text, topLeft = at)
            }
            for (mark in marks) drawMark(layout, centre, mark, primary, board.black, markRadius)
        }
    }
}

/** The annular sector between [inner] and [outer] that runs 18° clockwise from the wire at [wireAngle]. */
private fun sector(centre: Offset, inner: Float, outer: Float, wireAngle: Double): Path {
    // Screen angles run clockwise from 3 o'clock; board angles counterclockwise.
    val start = (-wireAngle * 180 / PI).toFloat()
    return Path().apply {
        arcTo(Rect(centre, outer), start, SEGMENT_SWEEP, forceMoveTo = true)
        arcTo(Rect(centre, inner), start + SEGMENT_SWEEP, -SEGMENT_SWEEP, forceMoveTo = false)
        close()
    }
}

private fun DrawScope.drawMark(layout: BoardLayout, centre: Offset, mark: BoardMark, fill: Color, ring: Color, radius: Float) {
    val (x, y) = layout.toScreen(mark.position)
    val at = Offset(centre.x + x.toFloat(), centre.y + y.toFloat())
    val alpha = if (mark.dimmed) DIMMED else 1f
    drawCircle(fill, radius, at, alpha = alpha)
    drawCircle(ring, radius, at, alpha = alpha, style = Stroke(2f))
}

private const val SEGMENT_SWEEP = 18f
private const val DIMMED = 0.45f
