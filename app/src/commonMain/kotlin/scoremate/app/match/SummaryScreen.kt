package scoremate.app.match

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.stringResource
import scoremate.app.formatParts
import scoremate.app.resources.Res
import scoremate.app.resources.done
import scoremate.app.resources.rematch
import scoremate.app.resources.rematch_caption
import scoremate.app.resources.three_dart_average
import scoremate.app.resources.wins
import scoremate.app.text
import scoremate.app.theme.tabular
import scoremate.app.theme.tokens
import scoremate.core.Language
import scoremate.core.format

/** The summary after a confirmed Match-winning Checkout (match-screen spec, "Summary"). */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SummaryScreen(viewModel: MatchViewModel, language: Language, onRematch: (String) -> Unit, onDone: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val summary = state.summary ?: return
    val t = tokens
    val colors = MaterialTheme.colorScheme

    Column(
        Modifier.fillMaxSize().safeDrawingPadding().padding(start = t.space4, end = t.space4, top = t.space8, bottom = t.space4),
        verticalArrangement = Arrangement.spacedBy(t.space4),
    ) {
        Surface(
            shape = MaterialShapes.Cookie9Sided.toShape(),
            color = colors.tertiaryContainer,
            contentColor = colors.onTertiaryContainer,
            modifier = Modifier.size(192.dp).align(Alignment.CenterHorizontally),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(summary.result.joinToString(" : "), style = t.scoreMd)
            }
        }
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(stringResource(Res.string.wins, summary.winner.text()), style = MaterialTheme.typography.headlineLarge, textAlign = TextAlign.Center)
            Text(
                formatParts(summary.format).joinToString(" · "),
                style = MaterialTheme.typography.bodySmall.tabular(),
                color = colors.onSurfaceVariant,
            )
        }
        Surface(shape = RoundedCornerShape(t.radiusLg), color = colors.surfaceContainer, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(t.space4)) {
                Row(Modifier.padding(bottom = t.space2)) {
                    Text(summary.players[0].name.text(), style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                    Spacer(Modifier.weight(1f))
                    Text(
                        summary.players[1].name.text(),
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.onSurfaceVariant,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(1f),
                    )
                }
                HorizontalDivider(color = colors.outlineVariant)
                Row(Modifier.height(40.dp), verticalAlignment = Alignment.CenterVertically) {
                    val (first, second) = summary.players.map { it.threeDartAverage?.format(language) ?: "–" }
                    Text(first, style = MaterialTheme.typography.titleLarge.tabular(), modifier = Modifier.weight(1f))
                    Text(
                        stringResource(Res.string.three_dart_average),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                    Text(second, style = MaterialTheme.typography.titleLarge.tabular(), textAlign = TextAlign.End, modifier = Modifier.weight(1f))
                }
            }
        }
        Spacer(Modifier.weight(1f))
        Column(verticalArrangement = Arrangement.spacedBy(t.space2)) {
            Button(onClick = { viewModel.rematch(onRematch) }, modifier = Modifier.fillMaxWidth().height(56.dp)) {
                Text(stringResource(Res.string.rematch), style = MaterialTheme.typography.titleSmall)
            }
            Text(
                stringResource(Res.string.rematch_caption, summary.rematchStarter.text()),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            TextButton(onClick = onDone, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                Text(stringResource(Res.string.done), style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
