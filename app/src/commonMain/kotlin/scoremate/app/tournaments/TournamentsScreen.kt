package scoremate.app.tournaments

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import org.jetbrains.compose.resources.stringResource
import scoremate.app.resources.Res
import scoremate.app.resources.coming_soon
import scoremate.app.resources.tab_tournaments
import scoremate.app.theme.tokens
import scoremate.app.ui.CentredColumn
import scoremate.app.ui.TabHeader

/**
 * Turniere until Tournaments exist: the title, the gear and "Kommt bald", nothing else
 * (tab-navigation, "Tournaments are coming soon"; artboard TournamentsSoon).
 */
@Composable
fun TournamentsScreen(bottom: Dp, onSettings: () -> Unit) {
    val t = tokens
    CentredColumn(
        Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(start = t.space4, end = t.space4, top = t.space6, bottom = t.space4 + bottom),
        verticalArrangement = Arrangement.spacedBy(t.space3),
    ) {
        TabHeader(stringResource(Res.string.tab_tournaments), onSettings)
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            Text(
                stringResource(Res.string.coming_soon),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}
