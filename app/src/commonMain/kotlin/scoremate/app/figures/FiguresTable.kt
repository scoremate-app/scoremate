package scoremate.app.figures

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import scoremate.app.PlayerName
import scoremate.app.resources.Res
import scoremate.app.resources.bed_and_breakfast
import scoremate.app.resources.best_leg
import scoremate.app.resources.checkout_rate
import scoremate.app.resources.darts_count
import scoremate.app.resources.figure_row_description
import scoremate.app.resources.first_nine_average
import scoremate.app.resources.highest_checkout
import scoremate.app.resources.three_dart_average
import scoremate.app.text
import scoremate.app.theme.tabular
import scoremate.app.theme.tokens

/**
 * The figures of one Match, in the summary and in the details: the Players' names on top, then a row per figure with Player A at the left, the
 * figure's name in the middle and Player B at the right (match-screen, "The figures table"). With
 * [scroll], the table scrolls inside its own panel.
 *
 * The middle column is as wide as the artboard's grid gives it, or as wide as the longest word of a
 * figure's name needs, so no name is broken mid-word. When that would leave a value less than
 * [MIN_VALUE_WIDTH], as with the largest font size on a narrow phone, every row puts the name above
 * the two values instead (match-screen, "Large text in portrait").
 */
@Composable
internal fun FiguresTable(players: List<PlayerName>, rows: List<FigureRow>, modifier: Modifier = Modifier, scroll: ScrollState? = null) {
    val t = tokens
    val colors = MaterialTheme.colorScheme
    val names = players.map { it.text() }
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
                rows.forEachIndexed { i, row -> TableRow(row, labels[i], names, labelWidth.takeUnless { stacked }) }
            }
        }
    }
}

/**
 * One row of the table, read by a screen reader as one item (match-screen, "The figures table with a
 * screen reader"): the name in a middle column [labelWidth] wide, or above the values when it is `null`.
 */
@Composable
private fun TableRow(row: FigureRow, label: String, names: List<String>, labelWidth: Dp?) {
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
