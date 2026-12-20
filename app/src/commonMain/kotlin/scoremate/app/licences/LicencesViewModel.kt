package scoremate.app.licences

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import scoremate.app.AppGraph
import scoremate.app.logWarning

/** Reads the list of libraries when the Licences page opens. */
class LicencesViewModel(graph: AppGraph) : ViewModel() {
    private val _libraries = MutableStateFlow<List<LibraryLicence>>(emptyList())

    /** Empty until the list is read, and if it cannot be read. */
    val libraries: StateFlow<List<LibraryLicence>> = _libraries.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                _libraries.value = withContext(graph.io) { readLibraryReport(graph.libraryReport()) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                logWarning("LicencesViewModel", "list of libraries not read ($e)")
            }
        }
    }
}
