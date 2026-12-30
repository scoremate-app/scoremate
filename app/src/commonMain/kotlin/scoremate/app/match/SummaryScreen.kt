package scoremate.app.match

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.stringResource
import scoremate.app.figures.FiguresTable
import scoremate.app.formatParts
import scoremate.app.resources.Res
import scoremate.app.resources.done
import scoremate.app.resources.rematch
import scoremate.app.resources.rematch_caption
import scoremate.app.resources.wins
import scoremate.app.text
import scoremate.app.theme.tabular
import scoremate.app.theme.tokens
import scoremate.core.Language

/**
 * The summary after a confirmed Match-winning Checkout (match-screen spec, "Summary"), after the
 * artboards SummaryTable and SummaryTableLandscape. In portrait the result, the winner, the format and
 * the table scroll together above the fixed buttons; in a wide window the table scrolls in its own
 * panel on the right, above the buttons (match-figures, design 8).
 *
 * [onBadgePlaced] reports where the result badge is, for the Match-won Moment that shrinks into it.
 */
@Composable
fun SummaryScreen(
    viewModel: MatchViewModel,
    language: Language,
    onBadgePlaced: (Rect) -> Unit,
    onRematch: (String) -> Unit,
    onDone: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val summary = state.summary ?: return
    val t = tokens
    // The page in portrait, the table in landscape: so a rotation keeps the place in the table.
    val scroll = rememberScrollState()
    val resultScroll = rememberScrollState()
    val rows = remember(summary, language) { summary.rows(language) }
    val startRematch = { viewModel.rematch(onRematch) }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val twoColumns = maxWidth > maxHeight && maxWidth >= TWO_COLUMNS_MIN_WIDTH.dp
        Box(Modifier.safeDrawingPadding()) {
            if (twoColumns) {
                Row(
                    Modifier.fillMaxSize().padding(horizontal = t.space8, vertical = t.space4),
                    horizontalArrangement = Arrangement.spacedBy(t.space8),
                ) {
                    // Centred, and scrolling on its own when the window is too low for it.
                    BoxWithConstraints(Modifier.weight(1f).fillMaxHeight()) {
                        val height = maxHeight
                        Column(
                            Modifier.verticalScroll(resultScroll).fillMaxWidth().heightIn(min = height),
                            verticalArrangement = Arrangement.spacedBy(t.space4, Alignment.CenterVertically),
                        ) {
                            Result(summary, onBadgePlaced)
                        }
                    }
                    Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(t.space3)) {
                        FiguresTable(summary.names, rows, Modifier.weight(1f, fill = false), scroll)
                        Buttons(summary, startRematch, onDone)
                    }
                }
            } else {
                Column(Modifier.fillMaxSize().padding(start = t.space4, end = t.space4, top = t.space6, bottom = t.space4)) {
                    Column(
                        Modifier.weight(1f).verticalScroll(scroll).padding(bottom = t.space4),
                        verticalArrangement = Arrangement.spacedBy(t.space4),
                    ) {
                        Result(summary, onBadgePlaced)
                        FiguresTable(summary.names, rows)
                    }
                    Buttons(summary, startRematch, onDone)
                }
            }
        }
    }
}

/** From this window width in dp on, a window wider than high gets two columns. */
private const val TWO_COLUMNS_MIN_WIDTH = 600

/** The result badge, the winner and the format. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ColumnScope.Result(summary: Summary, onBadgePlaced: (Rect) -> Unit) {
    val t = tokens
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = MaterialShapes.Cookie9Sided.toShape(),
        color = colors.tertiaryContainer,
        contentColor = colors.onTertiaryContainer,
        modifier = Modifier
            .size(192.dp)
            .align(Alignment.CenterHorizontally)
            .onGloballyPositioned { onBadgePlaced(Rect(it.positionInRoot(), it.size.toSize())) },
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
            textAlign = TextAlign.Center,
        )
    }
}

/** "Revanche" with its caption, and "Fertig" under it. */
@Composable
private fun Buttons(summary: Summary, onRematch: () -> Unit, onDone: () -> Unit) {
    val t = tokens
    Column(verticalArrangement = Arrangement.spacedBy(t.space2)) {
        Button(onClick = onRematch, modifier = Modifier.fillMaxWidth().height(56.dp)) {
            Text(stringResource(Res.string.rematch), style = MaterialTheme.typography.titleSmall)
        }
        Text(
            stringResource(Res.string.rematch_caption, summary.rematchStarter.text()),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        TextButton(onClick = onDone, modifier = Modifier.fillMaxWidth().height(48.dp)) {
            Text(stringResource(Res.string.done), style = MaterialTheme.typography.labelLarge)
        }
    }
}
