package scoremate.app.ui

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.isOutOfBounds

/**
 * Whether a touch that has moved [distance] pixels from where it went down is still a tap. Beyond the
 * system's [limit] it is a swipe, which enters no Dart (board-input and keypad-input specs).
 */
fun isTap(distance: Float, limit: Float): Boolean = distance <= limit

/**
 * The one tap rule of the board and the Keypad's keys. Calls [onTap] for a touch that is lifted without
 * having moved further than the system's limit for a tap. Everything else gives nothing: a swipe, also
 * one that comes back to where it began, a touch that leaves the area, and one that the system takes
 * over, such as a back gesture. [onPressed] tells whether a touch that can still become a tap is down.
 */
suspend fun PointerInputScope.detectTaps(onPressed: (Boolean) -> Unit = {}, onTap: (Offset) -> Unit) = awaitEachGesture {
    val down = awaitFirstDown()
    down.consume()
    onPressed(true)
    try {
        while (true) {
            val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: return@awaitEachGesture
            // A touch cancelled by the system arrives as already consumed.
            val cancelled = change.isConsumed || change.isOutOfBounds(size, Size.Zero)
            val distance = (change.position - down.position).getDistance()
            if (cancelled || !isTap(distance, viewConfiguration.touchSlop)) return@awaitEachGesture
            if (change.changedToUp()) {
                change.consume()
                onTap(change.position)
                return@awaitEachGesture
            }
        }
    } finally {
        onPressed(false)
    }
}
