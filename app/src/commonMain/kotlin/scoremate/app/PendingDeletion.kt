package scoremate.app

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * The Match deleted on the details but not yet written, while its snackbar offers "Rückgängig"
 * (stats-tab design 5). It lives for the process only: if Android ends the app before the deletion is
 * written, the id is lost and the Match stays (match-history, "A deletion is written only after the
 * snackbar"). Every list and figure leaves this Match out.
 */
class PendingDeletion {
    private val _pending = MutableStateFlow<String?>(null)
    val pending: StateFlow<String?> = _pending.asStateFlow()

    fun mark(matchId: String) {
        _pending.value = matchId
    }

    /** Forgets [matchId], unless another Match is pending by now. */
    fun clear(matchId: String) {
        _pending.compareAndSet(matchId, null)
    }
}
