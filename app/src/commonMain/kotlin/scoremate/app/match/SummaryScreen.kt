package scoremate.app.match

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.toSize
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
import scoremate.app.ui.OneLine
import scoremate.core.Language
import scoremate.core.format

/**
 * The summary after a confirmed Match-winning Checkout (match-screen spec, "Summary"): one column, or
 * two in a wide window (artboard "Nach dem Match · Querformat"). A window too small for it scrolls.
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
    val scroll = rememberScrollState()
    val startRematch = { viewModel.rematch(onRematch) }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val twoColumns = maxWidth > maxHeight && maxWidth >= TWO_COLUMNS_MIN_WIDTH.dp
        BoxWithConstraints(Modifier.safeDrawingPadding()) {
            val viewport = maxHeight
            if (twoColumns) {
                Row(
                    Modifier
                        .verticalScroll(scroll)
                        .fillMaxWidth()
                        .heightIn(min = viewport)
                        .padding(horizontal = t.space8, vertical = t.space2),
                    horizontalArrangement = Arrangement.spacedBy(t.space8),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(t.space4)) {
                        Result(summary, onBadgePlaced)
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(t.space4)) {
                        Averages(summary, language)
                        Buttons(summary, startRematch, onDone)
                    }
                }
            } else {
                Column(
                    Modifier
                        .verticalScroll(scroll)
                        .fillMaxWidth()
                        .heightIn(min = viewport)
                        .padding(start = t.space4, end = t.space4, top = t.space8, bottom = t.space4),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(Modifier.padding(bottom = t.space4), verticalArrangement = Arrangement.spacedBy(t.space4)) {
                        Result(summary, onBadgePlaced)
                        Averages(summary, language)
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

/** Each Player's 3-Dart Average. */
@Composable
private fun Averages(summary: Summary, language: Language) {
    val t = tokens
    val colors = MaterialTheme.colorScheme
    Surface(shape = RoundedCornerShape(t.radiusLg), color = colors.surfaceContainer, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(t.space4)) {
            Row(Modifier.padding(bottom = t.space2), horizontalArrangement = Arrangement.spacedBy(t.space2)) {
                Text(summary.players[0].name.text(), style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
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
                val average = MaterialTheme.typography.titleLarge.tabular()
                OneLine(first, average, 12.sp, Modifier.weight(1f))
                Text(
                    stringResource(Res.string.three_dart_average),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    // In a narrow column the label needs more than a third to stay on one line.
                    modifier = Modifier.weight(1.4f),
                )
                OneLine(second, average, 12.sp, Modifier.weight(1f), TextAlign.End)
            }
        }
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
