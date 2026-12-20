package scoremate.app

import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import scoremate.store.Brightness
import scoremate.store.ColorTheme
import scoremate.store.Look
import scoremate.store.SettingsStore

/**
 * The one look of the whole process (settings-and-colours, design 2). It outlives every screen, so a
 * choice is saved even when Settings is left right after the tap.
 */
class LookSettings(private val store: SettingsStore, io: CoroutineDispatcher) {
    private val scope = CoroutineScope(SupervisorJob() + io)
    private val saving = Mutex()
    private var loading = false

    private val _look = MutableStateFlow<Look?>(null)

    /** `null` until the stored choice is read. */
    val look: StateFlow<Look?> = _look.asStateFlow()

    /** Reads the stored choice, once per process. Called on the main thread, as the choices are. */
    fun load() {
        if (loading) return
        loading = true
        scope.launch {
            _look.value = try {
                store.look()
            } catch (e: Exception) {
                logWarning(TAG, "look not read, so it is the default ($e)")
                Look.DEFAULT
            }
        }
    }

    fun choose(color: ColorTheme) {
        val current = _look.value ?: return
        _look.value = current.copy(color = color)
        save { store.setColor(it.color) }
    }

    fun choose(brightness: Brightness) {
        val current = _look.value ?: return
        _look.value = current.copy(brightness = brightness)
        save { store.setBrightness(it.brightness) }
    }

    /** One at a time, each with the newest choice: the last one wins, also after quick taps. */
    private fun save(write: (Look) -> Unit) {
        scope.launch {
            saving.withLock {
                val newest = _look.value ?: return@withLock
                try {
                    write(newest)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    logWarning(TAG, "look not saved: $newest ($e)")
                }
            }
        }
    }

    private companion object {
        const val TAG = "LookSettings"
    }
}
