package scoremate.app.licences

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import scoremate.app.logWarning
import scoremate.app.resources.Res
import scoremate.app.resources.ic_chevron_right
import scoremate.app.resources.ic_open_in_new
import scoremate.app.resources.libraries
import scoremate.app.resources.licences
import scoremate.app.resources.modules
import scoremate.app.resources.source_code
import scoremate.app.theme.tokens
import scoremate.app.ui.CentredColumn
import scoremate.app.ui.LinkRow
import scoremate.app.ui.ScreenHeader
import scoremate.app.ui.SectionLabel

/** What is in the app and under which licences (licences spec; artboard "Licenses"). */
@Composable
fun LicencesScreen(viewModel: LicencesViewModel, onText: (id: String, title: String) -> Unit, onBack: () -> Unit) {
    val libraries by viewModel.libraries.collectAsStateWithLifecycle()
    val uriHandler = LocalUriHandler.current
    val t = tokens
    CentredColumn(
        Modifier.fillMaxSize().safeDrawingPadding().padding(start = t.space4, end = t.space4, top = t.space6),
        verticalArrangement = Arrangement.spacedBy(t.space4),
    ) {
        ScreenHeader(stringResource(Res.string.licences), onBack)
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(bottom = t.space4),
            verticalArrangement = Arrangement.spacedBy(t.space4),
        ) {
            Column {
                OWN_ENTRIES.forEachIndexed { i, entry ->
                    LinkRow(entry.name, Res.drawable.ic_chevron_right, { onText(entry.textId, entry.licence) }, entry.licence)
                    if (i == 0) {
                        val address = SOURCE_CODE_URL.removePrefix("https://")
                        LinkRow(stringResource(Res.string.source_code), Res.drawable.ic_open_in_new, {
                            try {
                                uriHandler.openUri(SOURCE_CODE_URL)
                            } catch (e: IllegalArgumentException) { // No browser on this phone.
                                logWarning("LicencesScreen", "source code not opened ($e)")
                            }
                        }, address)
                    }
                }
            }
            if (libraries.isNotEmpty()) {
                Column {
                    SectionLabel(stringResource(Res.string.libraries))
                    for (licence in libraries) {
                        LinkRow(
                            licence.name,
                            Res.drawable.ic_chevron_right,
                            { onText(licence.id, licence.name) },
                            pluralStringResource(Res.plurals.modules, licence.modules, licence.modules),
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(t.space2)) {
                            for (group in licence.groups) {
                                Text(group, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

/** The full text of one licence, from the app itself. */
@Composable
fun LicenceTextScreen(id: String, title: String, io: CoroutineDispatcher, onBack: () -> Unit) {
    val paragraphs by produceState(emptyList<String>(), id) {
        value = withContext(io) { licenceParagraphs(Res.readBytes(licenceTextPath(id)).decodeToString()) }
    }
    val t = tokens
    CentredColumn(
        Modifier.fillMaxSize().safeDrawingPadding().padding(start = t.space4, end = t.space4, top = t.space6),
        verticalArrangement = Arrangement.spacedBy(t.space4),
    ) {
        ScreenHeader(onBack) { modifier ->
            // A licence's name is long, and the header takes its room from the text.
            val style = MaterialTheme.typography.titleLarge
            Text(
                title,
                style = style.copy(lineHeight = 1.3.em),
                autoSize = TextAutoSize.StepBased(minFontSize = 12.sp, maxFontSize = style.fontSize),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = modifier,
            )
        }
        // Not before the text is there: an empty list would forget how far it was scrolled.
        if (paragraphs.isNotEmpty()) {
            LazyColumn(
                Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = t.space4),
                verticalArrangement = Arrangement.spacedBy(t.space3),
            ) {
                items(paragraphs) { Text(it, style = MaterialTheme.typography.bodyLarge.copy(fontSize = 14.sp, lineHeight = 20.sp)) }
            }
        }
    }
}
