package scoremate.app

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.AbstractApplier
import androidx.compose.runtime.BroadcastFrameClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Composition
import androidx.compose.runtime.Recomposer
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import scoremate.app.match.NotSavedMessage
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The message "Not saved" (match-storage spec, "Saving fails"), composed without a screen. */
@OptIn(ExperimentalCoroutinesApi::class)
class NotSavedMessageTest {
    private var notSaved by mutableStateOf(false)
    private val snackbar = SnackbarHostState()

    @Test
    fun staysUntilItHasBeenShown() = composed {
        notSaved = true
        frames()
        assertEquals("Not saved", assertNotNull(snackbar.currentSnackbarData, "the message cancelled itself").visuals.message)
        assertTrue(notSaved)

        // What the snackbar's host does when the time is up.
        snackbar.currentSnackbarData!!.dismiss()
        frames()
        assertNull(snackbar.currentSnackbarData)
        assertFalse(notSaved)
    }

    @Test
    fun aLaterFailureIsShownAgain() = composed {
        repeat(2) {
            notSaved = true
            frames()
            assertNotNull(snackbar.currentSnackbarData).dismiss()
            frames()
            assertNull(snackbar.currentSnackbarData)
        }
    }

    private class Scene(private val test: TestScope, private val clock: BroadcastFrameClock) {
        /** Lets Compose take up every change, over several frames. */
        fun frames() = repeat(5) {
            Snapshot.sendApplyNotifications()
            test.runCurrent()
            clock.sendFrame(it * 16_000_000L)
            test.runCurrent()
        }
    }

    private fun composed(block: Scene.() -> Unit) = runTest {
        val clock = BroadcastFrameClock()
        val recomposer = Recomposer(coroutineContext + clock)
        val running = launch(clock) { recomposer.runRecomposeAndApplyChanges() }
        val composition = Composition(NoNodes, recomposer)
        composition.setContent { Message() }
        try {
            Scene(this, clock).apply { frames() }.block()
        } finally {
            composition.dispose()
            recomposer.cancel()
            running.cancel()
        }
    }

    @Composable
    private fun Message() = NotSavedMessage(notSaved, "Not saved", snackbar, onShown = { notSaved = false })

    /** [NotSavedMessage] draws nothing, so there are no nodes to place. */
    private object NoNodes : AbstractApplier<Unit>(Unit) {
        override fun insertTopDown(index: Int, instance: Unit) = Unit
        override fun insertBottomUp(index: Int, instance: Unit) = Unit
        override fun remove(index: Int, count: Int) = Unit
        override fun move(from: Int, to: Int, count: Int) = Unit
        override fun onClear() = Unit
    }
}
