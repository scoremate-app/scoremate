package scoremate.app.details

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import scoremate.app.figures.FiguresTable
import scoremate.app.figures.figureRows
import scoremate.app.formatParts
import scoremate.app.resources.Res
import scoremate.app.resources.abandoned
import scoremate.app.resources.back
import scoremate.app.resources.darts_count
import scoremate.app.resources.delete_match
import scoremate.app.resources.ic_arrow_back
import scoremate.app.resources.ic_more_horiz
import scoremate.app.resources.leg_number
import scoremate.app.resources.leg_starts
import scoremate.app.resources.leg_won_in
import scoremate.app.resources.more
import scoremate.app.resources.remaining
import scoremate.app.resources.set_number
import scoremate.app.resources.versus
import scoremate.app.text
import scoremate.app.theme.tabular
import scoremate.app.theme.tokens
import scoremate.app.ui.CentredColumn
import scoremate.core.DateStyle
import scoremate.core.Language
import scoremate.core.LegLog
import scoremate.core.VisitLog
import scoremate.core.formatDay
import scoremate.core.formatWhole

/**
 * The details of a finished or abandoned Match (match-history), after the artboard MatchDetails: the
 * back arrow, the names and ⋯ stay at the top; under them scroll the result, the figures table of the
 * summary and the Legs with their Visits.
 */
@Composable
fun MatchDetailsScreen(viewModel: MatchDetailsViewModel, language: Language, onBack: () -> Unit, onDelete: () -> Unit) {
    val t = tokens
    val state = viewModel.state.collectAsState().value
    LaunchedEffect(state.missing) { if (state.missing) onBack() }
    val details = state.details
    Column(Modifier.fillMaxSize().safeDrawingPadding()) {
        CentredColumn(Modifier.fillMaxWidth().padding(start = t.space4, end = t.space4, top = t.space6), Arrangement.Top) {
            Header(
                title = details?.let { stringResource(Res.string.versus, it.names[0].text(), it.names[1].text()) } ?: "",
                deletable = details?.deletable == true,
                onBack = onBack,
                onDelete = onDelete,
            )
        }
        if (details != null) {
            CentredColumn(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(start = t.space4, end = t.space4, top = t.space1, bottom = t.space8),
                verticalArrangement = Arrangement.spacedBy(t.space3),
            ) {
                Head(details, language)
                val rows = remember(details, language) { figureRows(details.figures, language) }
                FiguresTable(details.names, rows)
                Legs(details)
            }
        }
    }
}

/** The back arrow, "Paul gegen Max" and ⋯ with "Match löschen". */
@Composable
private fun Header(title: String, deletable: Boolean, onBack: () -> Unit, onDelete: () -> Unit) {
    var menu by rememberSaveable { mutableStateOf(false) }
    Row(verticalAlignment = Alignment.CenterVertically) {
        // As in the artboard: the 48 dp buttons reach 12 dp into the margin.
        IconButton(onClick = onBack, modifier = Modifier.offset(x = (-12).dp)) {
            Icon(painterResource(Res.drawable.ic_arrow_back), contentDescription = stringResource(Res.string.back))
        }
        Text(
            title,
            style = MaterialTheme.typography.titleLarge,
            maxLines = 2,
            modifier = Modifier.weight(1f).offset(x = (-12).dp + tokens.space1).semantics { heading() },
        )
        if (deletable) {
            Box(Modifier.offset(x = 12.dp)) {
                IconButton(onClick = { menu = true }, modifier = Modifier.size(48.dp)) {
                    Icon(
                        painterResource(Res.drawable.ic_more_horiz),
                        contentDescription = stringResource(Res.string.more),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                DropdownMenu(
                    expanded = menu,
                    onDismissRequest = { menu = false },
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(Res.string.delete_match)) },
                        onClick = { menu = false; onDelete() },
                    )
                }
            }
        }
    }
}

/** "3 : 0", or "Abgebrochen 1 : 2", and the line with the date and the format (match-history, "The head of the details"). */
@Composable
private fun Head(details: MatchDetails, language: Language) {
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(tokens.space1)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(tokens.space2),
            itemVerticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.semantics(mergeDescendants = true) {},
        ) {
            if (details.abandoned) {
                Text(stringResource(Res.string.abandoned), style = MaterialTheme.typography.titleLarge, color = colors.onSurfaceVariant)
            }
            Text(details.score.joinToString(" : "), style = MaterialTheme.typography.headlineLarge.tabular())
        }
        Text(
            (listOf(formatDay(details.day, details.today, DateStyle.WithWeekdayAndYear, language)) + formatParts(details.format)).joinToString(" · "),
            style = MaterialTheme.typography.bodySmall.tabular(),
            color = colors.onSurfaceVariant,
        )
    }
}

/** Saves the open Legs by their place in the list. */
private val openLegsSaver = listSaver<Set<Int>, Int>(save = { it.toList() }, restore = { it.toSet() })

/** Every Leg, under "Set 1", "Set 2" … when the Match has Sets; the first is open at the start. */
@Composable
private fun Legs(details: MatchDetails) {
    var open by rememberSaveable(stateSaver = openLegsSaver) { mutableStateOf(setOf(0)) }
    details.legs.forEachIndexed { index, leg ->
        val set = leg.setNumber
        if (set != null && leg.legNumber == 1) {
            Text(
                stringResource(Res.string.set_number, set),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(top = tokens.space2).semantics { heading() },
            )
        }
        Leg(details, leg, index in open, onToggle = { open = if (index in open) open - index else open + index })
    }
}

/** One Leg: its number, Starter and winner; open, also its Visits (match-history, "The Legs in the details"). */
@Composable
private fun Leg(details: MatchDetails, leg: LegLog, open: Boolean, onToggle: () -> Unit) {
    val t = tokens
    val colors = MaterialTheme.colorScheme
    val caption = buildList {
        add(stringResource(Res.string.leg_starts, details.nameOf(leg.starter).text()))
        if (leg.winner != null && leg.winnerDarts != null) {
            val darts = pluralStringResource(Res.plurals.darts_count, leg.winnerDarts!!, leg.winnerDarts!!)
            add(stringResource(Res.string.leg_won_in, details.nameOf(leg.winner!!).text(), darts))
        }
    }.joinToString(" · ")
    Surface(shape = RoundedCornerShape(t.radiusLg), color = colors.surfaceContainer, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(horizontal = t.space4, vertical = if (open) t.space4 else 0.dp)) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = if (open) 40.dp else 56.dp)
                    .clickable(role = Role.Button, onClick = onToggle)
                    .semantics(mergeDescendants = true) {
                        // Read as expanded or collapsed by screen readers.
                        if (open) collapse { onToggle(); true } else expand { onToggle(); true }
                    },
                horizontalArrangement = Arrangement.spacedBy(t.space3),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(stringResource(Res.string.leg_number, leg.legNumber), style = MaterialTheme.typography.titleLarge)
                Text(
                    caption,
                    style = MaterialTheme.typography.bodySmall.tabular(),
                    color = colors.onSurfaceVariant,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(1f),
                )
            }
            if (open) Visits(details, leg)
        }
    }
}

/** The names, then the Visits in a column per Side, in the order thrown (match-history, "The Visits of a Leg"). */
@Composable
private fun Visits(details: MatchDetails, leg: LegLog) {
    val t = tokens
    val colors = MaterialTheme.colorScheme
    val columns = details.sideIds.map { side -> leg.visits.filter { it.side == side } }
    Row(Modifier.padding(vertical = t.space2), horizontalArrangement = Arrangement.spacedBy(t.space4)) {
        details.names.forEachIndexed { i, name ->
            Text(
                name.text(),
                style = MaterialTheme.typography.labelLarge,
                color = if (i == 0) colors.onSurface else colors.onSurfaceVariant,
                textAlign = if (i == 0) TextAlign.Start else TextAlign.End,
                modifier = Modifier.weight(1f),
            )
        }
    }
    for (row in 0 until columns.maxOf { it.size }) {
        HorizontalDivider(color = colors.outlineVariant)
        Row(Modifier.padding(vertical = t.space2), horizontalArrangement = Arrangement.spacedBy(t.space4)) {
            columns.forEachIndexed { i, visits ->
                Box(Modifier.weight(1f)) {
                    visits.getOrNull(row)?.let { Visit(it, end = i > 0) }
                }
            }
        }
    }
}

/** Points and "Rest 401" on one line, the Darts under them, at the right in the right column, as in the artboard. */
@Composable
private fun Visit(visit: VisitLog, end: Boolean) {
    val colors = MaterialTheme.colorScheme
    Column(
        Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        horizontalAlignment = if (end) Alignment.End else Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        FlowRow(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                formatWhole(visit.points),
                style = MaterialTheme.typography.labelLarge.tabular().copy(fontSize = 16.sp, lineHeight = 24.sp),
                color = if (visit.busted) colors.error else colors.onSurface,
            )
            Text(
                stringResource(Res.string.remaining, formatWhole(visit.remainingAfter)),
                style = MaterialTheme.typography.bodySmall.tabular(),
                color = colors.onSurfaceVariant,
            )
        }
        Text(
            visit.darts.map { it.text() }.joinToString(" "),
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
            textAlign = if (end) TextAlign.End else TextAlign.Start,
        )
    }
}
