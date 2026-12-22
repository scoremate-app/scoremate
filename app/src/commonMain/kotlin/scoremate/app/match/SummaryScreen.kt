package scoremate.app.match

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.ui.unit.Dp
import androidx.compose.runtime.remember
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import org.jetbrains.compose.resources.pluralStringResource
import scoremate.app.resources.bed_and_breakfast
import scoremate.app.resources.best_leg
import scoremate.app.resources.checkout_rate
import scoremate.app.resources.darts_count
import scoremate.app.resources.figure_row_description
import scoremate.app.resources.first_nine_average
import scoremate.app.resources.highest_checkout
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
                        FiguresTable(summary, rows, Modifier.weight(1f, fill = false), scroll)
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
                        FiguresTable(summary, rows)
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

/**
 * The Match's figures: the Players' names on top, then a row per figure with Player A at the left, the
 * figure's name in the middle and Player B at the right (match-screen, "The figures table"). With
 * [scroll], the table scrolls inside its own panel.
 *
 * The middle column is as wide as the artboard's grid gives it, or as wide as the longest word of a
 * figure's name needs, so no name is broken mid-word. When that would leave a value less than
 * [MIN_VALUE_WIDTH], as with the largest font size on a narrow phone, every row puts the name above
 * the two values instead (match-screen, "Large text in portrait").
 */
@Composable
private fun FiguresTable(summary: Summary, rows: List<SummaryRow>, modifier: Modifier = Modifier, scroll: ScrollState? = null) {
    val t = tokens
    val colors = MaterialTheme.colorScheme
    val names = summary.names.map { it.text() }
    val labels = rows.map { labelOf(it.figure) }
    val labelStyle = MaterialTheme.typography.bodySmall
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val inner = maxWidth - t.space4 * 2
        val longestWord = remember(labels, labelStyle, density) {
            val px = labels.flatMap { it.split(' ') }.maxOf { measurer.measure(it, labelStyle, density = density).size.width }
            with(density) { px.toDp() }
        }
        val labelWidth = maxOf(inner * (LABEL_WEIGHT / (LABEL_WEIGHT + 2 * VALUE_WEIGHT)), longestWord + LABEL_PADDING * 2)
        val stacked = labelWidth > inner - MIN_VALUE_WIDTH * 2
        Surface(shape = RoundedCornerShape(t.radiusLg), color = colors.surfaceContainer, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.then(if (scroll != null) Modifier.verticalScroll(scroll) else Modifier).padding(t.space4)) {
                Row(Modifier.padding(bottom = t.space2), horizontalArrangement = Arrangement.spacedBy(t.space2)) {
                    Text(names[0], style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                    Text(
                        names[1],
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.onSurfaceVariant,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(1f),
                    )
                }
                rows.forEachIndexed { i, row -> FigureRow(row, labels[i], names, labelWidth.takeUnless { stacked }) }
            }
        }
    }
}

/**
 * One row of the table, read by a screen reader as one item (match-screen, "The figures table with a
 * screen reader"): the name in a middle column [labelWidth] wide, or above the values when it is `null`.
 */
@Composable
private fun FigureRow(row: SummaryRow, label: String, names: List<String>, labelWidth: Dp?) {
    val colors = MaterialTheme.colorScheme
    val values = row.values.map { textOf(it) }
    val spoken = row.values.zip(values) { value, text -> listOfNotNull(text, value.detail).joinToString(" ") }
    val description = stringResource(Res.string.figure_row_description, label, names[0], spoken[0], names[1], spoken[1])
    HorizontalDivider(color = colors.outlineVariant)
    val semantics = Modifier.fillMaxWidth().heightIn(min = 40.dp).padding(vertical = 4.dp).clearAndSetSemantics { contentDescription = description }
    val labelText = @Composable { modifier: Modifier ->
        Text(label, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant, textAlign = TextAlign.Center, modifier = modifier)
    }
    if (labelWidth == null) {
        Column(semantics) {
            labelText(Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(tokens.space2)) {
                FigureCell(values[0], row.values[0].detail, row.values[0].darts != null, Alignment.Start, Modifier.weight(1f))
                FigureCell(values[1], row.values[1].detail, row.values[1].darts != null, Alignment.End, Modifier.weight(1f))
            }
        }
    } else {
        Row(semantics, verticalAlignment = Alignment.CenterVertically) {
            FigureCell(values[0], row.values[0].detail, row.values[0].darts != null, Alignment.Start, Modifier.weight(1f))
            labelText(Modifier.width(labelWidth).padding(horizontal = LABEL_PADDING))
            FigureCell(values[1], row.values[1].detail, row.values[1].darts != null, Alignment.End, Modifier.weight(1f))
        }
    }
}

/**
 * A Player's value, shrinking to fit as the averages do, with its [detail] under it. A number never
 * breaks; a value with a word in it ([wraps]), as "14 Darts", goes onto a second line before it gets
 * too small.
 */
@Composable
private fun FigureCell(text: String, detail: String?, wraps: Boolean, alignment: Alignment.Horizontal, modifier: Modifier) {
    val align = if (alignment == Alignment.End) TextAlign.End else TextAlign.Start
    val style = MaterialTheme.typography.titleLarge.tabular()
    Column(modifier, horizontalAlignment = alignment) {
        Text(
            text,
            style = style,
            autoSize = TextAutoSize.StepBased(minFontSize = 12.sp, maxFontSize = style.fontSize, stepSize = 0.5.sp),
            maxLines = if (wraps) 2 else 1,
            softWrap = wraps,
            textAlign = align,
            modifier = Modifier.fillMaxWidth(),
        )
        if (detail != null) {
            Text(
                detail,
                style = MaterialTheme.typography.bodySmall.tabular(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = align,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/** The text of a value: Best Leg with the word for Darts. */
@Composable
private fun textOf(value: FigureValue): String =
    value.darts?.let { pluralStringResource(Res.plurals.darts_count, it, it) } ?: value.text

@Composable
private fun labelOf(figure: Figure): String = when (figure) {
    Figure.ThreeDartAverage -> stringResource(Res.string.three_dart_average)
    Figure.CheckoutRate -> stringResource(Res.string.checkout_rate)
    Figure.FirstNineAverage -> stringResource(Res.string.first_nine_average)
    Figure.HighestCheckout -> stringResource(Res.string.highest_checkout)
    Figure.BestLeg -> stringResource(Res.string.best_leg)
    // Written the same in every language.
    Figure.Count180 -> "180"
    Figure.Count140 -> "140+"
    Figure.Count100 -> "100+"
    Figure.BedAndBreakfast -> stringResource(Res.string.bed_and_breakfast)
}

/** The table's columns, as in the artboard: the figure's name gets a little more than a value. */
private const val VALUE_WEIGHT = 1f
private const val LABEL_WEIGHT = 1.3f
private val LABEL_PADDING = 4.dp

/** The least width a value keeps beside the figure's name; below it, names go above the values. */
private val MIN_VALUE_WIDTH = 56.dp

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
