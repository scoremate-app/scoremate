package scoremate.app.stats

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import scoremate.app.PlayerName
import scoremate.app.formatLength
import scoremate.app.resources.Res
import scoremate.app.resources.abandoned
import scoremate.app.resources.against
import scoremate.app.resources.all_matches
import scoremate.app.resources.bed_and_breakfast
import scoremate.app.resources.best_leg
import scoremate.app.resources.best_match_average
import scoremate.app.resources.change_profile
import scoremate.app.resources.checkout_rate
import scoremate.app.resources.darts_count
import scoremate.app.resources.doubles_title
import scoremate.app.resources.first_nine_average
import scoremate.app.resources.highest_short
import scoremate.app.resources.ic_arrow_drop_down
import scoremate.app.resources.ic_list
import scoremate.app.resources.leg_number
import scoremate.app.resources.legs_score
import scoremate.app.resources.legs_won_of
import scoremate.app.resources.loading
import scoremate.app.resources.matches_count
import scoremate.app.resources.match_deleted
import scoremate.app.resources.matches_title
import scoremate.app.resources.moment_checkout
import scoremate.app.resources.no_finished_match
import scoremate.app.resources.no_matches
import scoremate.app.resources.open
import scoremate.app.resources.set_number
import scoremate.app.resources.sets_score
import scoremate.app.resources.stats_of
import scoremate.app.resources.tab_stats
import scoremate.app.resources.three_dart_average
import scoremate.app.resources.top_checkouts
import scoremate.app.resources.undo
import scoremate.app.resources.versus
import scoremate.app.resources.wins_label
import scoremate.app.resources.won_of
import scoremate.app.setup.Avatar
import scoremate.app.setup.SheetRow
import scoremate.app.text
import scoremate.app.theme.chosenOption
import scoremate.app.theme.sheetOption
import scoremate.app.theme.tabular
import scoremate.app.theme.tokens
import scoremate.app.ui.CentredColumn
import scoremate.app.ui.OneLine
import scoremate.app.ui.TabHeader
import scoremate.core.CalendarDay
import scoremate.core.DoubleTally
import scoremate.core.Language
import scoremate.core.Ratio
import scoremate.core.formatWhole
import scoremate.store.Profile
import scoremate.store.StatsChoice

/**
 * The Stats page (stats-screen): the header with the choice of a Profile or "Alle Matches", a
 * Profile's figures, and the Match history. The parts of stats-charts and profile-management are
 * not here yet (stats-tab design, Context).
 */
@Composable
fun StatsScreen(
    viewModel: StatsViewModel,
    language: Language,
    bottom: Dp,
    onSettings: () -> Unit,
    onResume: (matchId: String) -> Unit,
    onDetails: (matchId: String) -> Unit,
) {
    val t = tokens
    val state = viewModel.state.collectAsState().value
    LaunchedEffect(Unit) { viewModel.shown() }
    var choosing by rememberSaveable { mutableStateOf(false) }
    Box(Modifier.fillMaxSize()) {
        CentredColumn(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .safeDrawingPadding()
                .padding(start = t.space4, end = t.space4, top = t.space6, bottom = t.space4 + bottom),
            verticalArrangement = Arrangement.spacedBy(t.space3),
        ) {
            TabHeader(stringResource(Res.string.tab_stats), onSettings)
            state.selected?.let { ChoiceButton(it, state.profiles, onClick = { choosing = true }) }
            val page = state.shown
            val today = state.today
            when {
                page == null || today == null -> if (state.loading) Loading()
                page is StatsPage.All ->
                    if (page.rows.isEmpty()) Sentence(stringResource(Res.string.no_matches)) else Matches(page.rows, today, language, onResume, onDetails)
                page is StatsPage.OfProfile -> {
                    val summary = page.summary
                    if (summary == null) Sentence(stringResource(Res.string.no_finished_match)) else Summary(summary, today, language, onDetails)
                    if (page.rows.isNotEmpty()) Matches(page.rows, today, language, onResume, onDetails)
                }
            }
        }
        DeletedSnackbar(viewModel.snackbar, Modifier.align(Alignment.BottomCenter).safeDrawingPadding().padding(bottom = bottom))
    }
    val selected = state.selected
    if (choosing && selected != null) {
        ChoiceSheet(
            selected,
            state.profiles,
            onChoose = {
                choosing = false
                viewModel.choose(it)
            },
            onDismiss = { choosing = false },
        )
    }
}

/**
 * "Match gelöscht" with "Rückgängig" (match-history, "Deleting a Match"), above the tab bar. Its words
 * come from the resources, so they follow the language shown.
 */
@Composable
private fun DeletedSnackbar(host: SnackbarHostState, modifier: Modifier) {
    val message = stringResource(Res.string.match_deleted)
    val undo = stringResource(Res.string.undo)
    SnackbarHost(host, modifier) { data ->
        Snackbar(
            modifier = Modifier.widthIn(max = 560.dp).padding(tokens.space3),
            action = {
                TextButton(onClick = data::performAction, colors = ButtonDefaults.textButtonColors(contentColor = SnackbarDefaults.actionColor)) { Text(undo) }
            },
        ) { Text(message) }
    }
}

/** The loading indicator under the header (design 4); the tabs and the header stay usable. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun Loading() {
    val label = stringResource(Res.string.loading)
    Box(Modifier.fillMaxWidth().padding(vertical = tokens.space8), contentAlignment = Alignment.Center) {
        LoadingIndicator(Modifier.semantics { contentDescription = label })
    }
}

@Composable
private fun Sentence(text: String) = Text(
    text,
    style = MaterialTheme.typography.bodyLarge,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
    modifier = Modifier.padding(vertical = tokens.space4),
)

/** The page's name for a choice, as the button and screen readers give it. */
@Composable
private fun nameOf(choice: StatsChoice, profiles: List<Profile>): String? = when (choice) {
    StatsChoice.AllMatches -> stringResource(Res.string.all_matches)
    is StatsChoice.OfProfile -> profiles.firstOrNull { it.id == choice.profileId }?.name
}

/** "Paul ▾" with the initial, or "Alle Matches ▾" with the list icon (stats-screen, "The header"). */
@Composable
private fun ChoiceButton(choice: StatsChoice, profiles: List<Profile>, onClick: () -> Unit) {
    val t = tokens
    val colors = MaterialTheme.colorScheme
    val name = nameOf(choice, profiles) ?: return
    val description = stringResource(Res.string.change_profile, name)
    val all = choice == StatsChoice.AllMatches
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = colors.surfaceContainerHigh,
        contentColor = colors.onSurface,
        modifier = Modifier.heightIn(min = 48.dp).semantics { contentDescription = description },
    ) {
        Row(
            Modifier
                .clearAndSetSemantics {}
                .padding(start = if (all) t.space3 else 6.dp, end = t.space4, top = 6.dp, bottom = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(t.space2),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (all) {
                Icon(painterResource(Res.drawable.ic_list), contentDescription = null, modifier = Modifier.size(24.dp))
            } else {
                Avatar(name, colors.chosenOption, size = 36.dp)
            }
            Text(
                name,
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 16.sp, lineHeight = 24.sp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
            Icon(painterResource(Res.drawable.ic_arrow_drop_down), contentDescription = null, modifier = Modifier.size(18.dp))
        }
    }
}

/**
 * The sheet "Statistik von": "Alle Matches", then every Profile, the one that played most recently
 * first, marked as in the Setup's player sheet (stats-screen, "Choosing a Profile"). It scrolls, so
 * every entry can be reached in a low window.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChoiceSheet(selected: StatsChoice, profiles: List<Profile>, onChoose: (StatsChoice) -> Unit, onDismiss: () -> Unit) {
    val t = tokens
    val colors = MaterialTheme.colorScheme
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = colors.sheetOption.container,
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = t.space4, end = t.space4, bottom = t.space6),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                stringResource(Res.string.stats_of),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(bottom = t.space2).semantics { heading() },
            )
            SheetRow(
                stringResource(Res.string.all_matches),
                initial = null,
                chosen = selected == StatsChoice.AllMatches,
                onClick = { onChoose(StatsChoice.AllMatches) },
                icon = Res.drawable.ic_list,
            )
            HorizontalDivider(Modifier.padding(vertical = t.space1), color = colors.outlineVariant)
            for (profile in profiles) {
                val choice = StatsChoice.OfProfile(profile.id)
                SheetRow(profile.name, initial = profile.name, chosen = selected == choice, onClick = { onChoose(choice) })
            }
        }
    }
}

/** Everything above a Profile's Matches. */
@Composable
private fun Summary(summary: ProfileSummary, today: CalendarDay, language: Language, onDetails: (String) -> Unit) {
    KeyFigures(summary, language)
    Counts(summary)
    Checkout(summary, today, language, onDetails)
    if (summary.doubles.isNotEmpty()) Doubles(summary.doubles, language)
}

/** 3-Dart Average, First 9 and the wins, and the line under them (stats-screen, "The key figures"). */
@Composable
private fun KeyFigures(summary: ProfileSummary, language: Language) {
    val t = tokens
    val f = summary.figures
    Column {
        val figures = listOf(
            StatsTexts.figure(f.threeDartAverage, language) to stringResource(Res.string.three_dart_average),
            StatsTexts.figure(f.firstNineAverage, language) to stringResource(Res.string.first_nine_average),
            stringResource(Res.string.won_of, f.matchesWon, f.matchesPlayed) to stringResource(Res.string.wins_label),
        )
        val least = figures.maxOf { (value, label) -> maxOf(widthOf(value, valueStyle) * VALUE_SHRINK, widestWordOf(label, captionStyle)) }
        EqualGrid(columns = figures.size, least = least, modifier = Modifier.padding(vertical = t.space2)) {
            for ((value, label) in figures) KeyFigure(value, label)
        }
        // As in the artboard: the line sits 8 dp closer than the page's gap.
        Spacer(Modifier.height(t.space1))
        Text(
            listOf(
                pluralStringResource(Res.plurals.darts_count, f.dartsCounted.coerceAtMost(Int.MAX_VALUE.toLong()).toInt(), f.dartsCounted),
                pluralStringResource(Res.plurals.matches_count, f.matchesPlayed, f.matchesPlayed),
                stringResource(Res.string.legs_won_of, f.legsWon, f.legsPlayed),
            ).joinToString(" · "),
            style = MaterialTheme.typography.bodySmall.tabular(),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun FlowRowScope.KeyFigure(value: String, label: String) {
    Column(
        Modifier.weight(1f).semantics(mergeDescendants = true) {},
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        OneLine(value, valueStyle, min = 8.sp)
        Text(label, style = captionStyle, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** 100+, 140+, 180 and Bed and Breakfast; a number shrinks to fit and is never cut off. */
@Composable
private fun Counts(summary: ProfileSummary) {
    val t = tokens
    val f = summary.figures
    val counts = listOf(
        f.count100 to "100+",
        f.count140 to "140+",
        f.count180 to "180",
        f.bedAndBreakfast to stringResource(Res.string.bed_and_breakfast),
    )
    val least = counts.maxOf { (count, label) -> maxOf(widthOf(formatWhole(count), valueStyle) * VALUE_SHRINK, widestWordOf(label, captionStyle)) } + t.space3 * 2
    EqualGrid(columns = counts.size, least = least) {
        for ((count, label) in counts) CountTile(count, label)
    }
}

/** Tiles in one row are equally high, also when one label takes two lines. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FlowRowScope.CountTile(count: Int, label: String) {
    val t = tokens
    Surface(
        shape = RoundedCornerShape(t.radiusMd),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.weight(1f).fillMaxRowHeight(),
    ) {
        Column(
            Modifier.padding(t.space3).semantics(mergeDescendants = true) {},
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            OneLine(formatWhole(count), valueStyle, min = 8.sp, align = TextAlign.Center)
            Text(label, style = captionStyle, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        }
    }
}

/**
 * Up to [columns] equally wide parts side by side, as many as fit at the [least] width each; the
 * rest go on new lines. A large font so gets fewer per row instead of cut numbers or broken words.
 */
@Composable
private fun EqualGrid(columns: Int, least: Dp, modifier: Modifier = Modifier, content: @Composable FlowRowScope.() -> Unit) {
    val gap = tokens.space2
    BoxWithConstraints(modifier) {
        val fit = ((maxWidth + gap) / (least + gap)).toInt().coerceIn(1, columns)
        // As even as the rows can be: four tiles go 2 + 2, not 3 + 1.
        val rows = (columns + fit - 1) / fit
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(gap),
            verticalArrangement = Arrangement.spacedBy(gap),
            maxItemsInEachRow = (columns + rows - 1) / rows,
            content = content,
        )
    }
}

/** How far a number of the [EqualGrid] may shrink before fewer parts go side by side. */
private const val VALUE_SHRINK = 0.8f

private val valueStyle @Composable get() = MaterialTheme.typography.headlineLarge.tabular()
private val captionStyle @Composable get() = MaterialTheme.typography.bodySmall

/**
 * The width of [text] on one line. The rows of the page give each part at least the width of its
 * number and of its longest word, and put the next part on a new line when that does not fit, so
 * that a large font never cuts a number off or breaks a word in two (stats-screen, "Large text").
 */
@Composable
private fun widthOf(text: String, style: TextStyle): Dp {
    val measurer = rememberTextMeasurer()
    val px = measurer.measure(text, style, maxLines = 1, softWrap = false).size.width
    return with(LocalDensity.current) { px.toDp() }
}

@Composable
private fun widestWordOf(text: String, style: TextStyle): Dp = text.split(' ').maxOf { widthOf(it, style) }

/** A card of the page, such as "Checkout". */
@Composable
private fun Section(title: String, content: @Composable ColumnScope.() -> Unit) {
    val t = tokens
    Surface(shape = RoundedCornerShape(t.radiusLg), color = MaterialTheme.colorScheme.surfaceContainer, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(t.space4), verticalArrangement = Arrangement.spacedBy(t.space3)) {
            Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
            content()
        }
    }
}

/** The Checkout rate, the records and the top Checkouts (stats-screen, "Checkout"). */
@Composable
private fun Checkout(summary: ProfileSummary, today: CalendarDay, language: Language, onDetails: (String) -> Unit) {
    val t = tokens
    val colors = MaterialTheme.colorScheme
    val f = summary.figures
    Section(stringResource(Res.string.moment_checkout)) {
        // The records go under the rate when a large font leaves no room beside it.
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(t.space4),
            verticalArrangement = Arrangement.spacedBy(t.space3),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            // The ring of stats-charts comes later; until then the rate stands where it will be.
            val rate = StatsTexts.percent(f.checkoutRate, language)
            val description = stringResource(Res.string.checkout_rate) + ", " + rate + ", " +
                stringResource(Res.string.won_of, f.checkouts, f.checkoutAttempts)
            Column(
                Modifier.widthIn(min = 96.dp).clearAndSetSemantics { contentDescription = description },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                OneLine(rate, MaterialTheme.typography.headlineLarge.tabular(), min = 14.sp)
                Text(
                    "${formatWhole(f.checkouts)} / ${formatWhole(f.checkoutAttempts)}",
                    style = MaterialTheme.typography.bodySmall.tabular(),
                    color = colors.onSurfaceVariant,
                )
            }
            val records = listOfNotNull(
                summary.highestCheckout?.let { RecordText(stringResource(Res.string.highest_short), formatWhole(it.value), it.day, it.matchId) },
                summary.bestLeg?.let { RecordText(stringResource(Res.string.best_leg), pluralStringResource(Res.plurals.darts_count, it.value, it.value), it.day, it.matchId) },
                summary.bestMatchAverage?.let { RecordText(stringResource(Res.string.best_match_average), StatsTexts.figure(it.value, language), it.day, it.matchId) },
            )
            if (records.isNotEmpty()) {
                val least = records.maxOf {
                    widestWordOf(it.label, captionStyle) + t.space2 +
                        maxOf(widthOf(it.value, recordStyle), widthOf(StatsTexts.recordDay(it.day, today, language), captionStyle))
                }
                Column(Modifier.weight(1f).widthIn(min = least), verticalArrangement = Arrangement.spacedBy(t.space2)) {
                    for (record in records) Record(record, today, language, onClick = { onDetails(record.matchId) })
                }
            }
        }
        if (summary.topCheckouts.isNotEmpty()) {
            Text(stringResource(Res.string.top_checkouts), style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = t.space2))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(t.space2), verticalArrangement = Arrangement.spacedBy(t.space2)) {
                for (top in summary.topCheckouts) {
                    Surface(onClick = { onDetails(top.matchId) }, shape = RoundedCornerShape(t.radiusMd), color = colors.surfaceContainerHighest) {
                        Row(
                            Modifier.heightIn(min = 32.dp).padding(horizontal = t.space3).semantics(mergeDescendants = true) {},
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(formatWhole(top.value), style = MaterialTheme.typography.labelLarge.tabular())
                            Text(StatsTexts.recordDay(top.day, today, language), style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

private class RecordText(val label: String, val value: String, val day: CalendarDay, val matchId: String)

private val recordStyle @Composable get() = MaterialTheme.typography.titleLarge.tabular()

/** One record: its name at the left, its value and the day it was set at the right; a tap opens its Match. */
@Composable
private fun Record(record: RecordText, today: CalendarDay, language: Language, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(Modifier.clickable(onClick = onClick).semantics(mergeDescendants = true) {}, verticalAlignment = Alignment.CenterVertically) {
        Text(record.label, style = captionStyle, color = colors.onSurfaceVariant, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(tokens.space2))
        Column(horizontalAlignment = Alignment.End) {
            Text(record.value, style = recordStyle, textAlign = TextAlign.End)
            Text(StatsTexts.recordDay(record.day, today, language), style = captionStyle, color = colors.onSurfaceVariant)
        }
    }
}

/** The three Doubles with the most attempts (stats-screen, "Doubles"). */
@Composable
private fun Doubles(doubles: List<DoubleTally>, language: Language) {
    val colors = MaterialTheme.colorScheme
    Section(stringResource(Res.string.doubles_title)) {
        Column {
            for (double in doubles) {
                HorizontalDivider(color = colors.outlineVariant)
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 40.dp).semantics(mergeDescendants = true) {},
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(StatsTexts.double(double.segment), style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                    Text(
                        Ratio(double.hits.toLong(), double.attempts.toLong()).let { StatsTexts.percent(it, language) },
                        style = MaterialTheme.typography.labelLarge.tabular(),
                    )
                    Spacer(Modifier.width(tokens.space1))
                    Text(
                        "${formatWhole(double.hits)} / ${formatWhole(double.attempts)}",
                        style = MaterialTheme.typography.bodySmall.tabular(),
                        color = colors.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

/** The title "Matches" and the Match history (match-history). */
@Composable
private fun Matches(rows: List<HistoryRow>, today: CalendarDay, language: Language, onResume: (String) -> Unit, onDetails: (String) -> Unit) {
    val t = tokens
    Column(Modifier.padding(top = t.space2)) {
        Text(
            stringResource(Res.string.matches_title),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(bottom = t.space2).semantics { heading() },
        )
        for (row in rows) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            when (row) {
                is HistoryRow.Open -> OpenRow(row, onClick = { onResume(row.matchId) })
                is HistoryRow.Ended -> EndedRow(row, today, language, onClick = { onDetails(row.matchId) })
            }
        }
    }
}

@Composable
private fun names(names: List<PlayerName>): String = stringResource(Res.string.versus, names[0].text(), names[1].text())

/** "Offen", both Sides, and the Leg and the Legs won as on Play; a tap resumes the Match. */
@Composable
private fun OpenRow(row: HistoryRow.Open, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val details = buildList {
        row.setNumber?.let { add(stringResource(Res.string.set_number, it)) }
        add(stringResource(Res.string.leg_number, row.legNumber))
        row.setsWon?.let { add(stringResource(Res.string.sets_score, it[0], it[1])) }
        add(stringResource(Res.string.legs_score, row.legsWon[0], row.legsWon[1]))
    }.joinToString(" · ")
    RowShape(Modifier.clickable(onClick = onClick), average = null) {
        Surface(shape = RoundedCornerShape(50), color = colors.secondaryContainer, contentColor = colors.onSecondaryContainer) {
            Text(stringResource(Res.string.open), style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
        }
        Text(names(row.names), style = MaterialTheme.typography.bodyLarge)
        Text(details, style = MaterialTheme.typography.bodySmall.tabular(), color = colors.onSurfaceVariant)
    }
}

/** A finished or abandoned Match: the day, the opponents, the result and the format, and the average; a tap opens its details. */
@Composable
private fun EndedRow(row: HistoryRow.Ended, today: CalendarDay, language: Language, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val title = if (row.onProfilePage) {
        stringResource(Res.string.against, row.names.map { it.text() }.joinToString(", "))
    } else {
        names(row.names)
    }
    val details = buildList {
        if (row.abandoned) add(stringResource(Res.string.abandoned))
        add(StatsTexts.score(row.score))
        addAll(formatLength(row.format))
    }.joinToString(" · ")
    RowShape(Modifier.clickable(onClick = onClick), average = if (row.onProfilePage) StatsTexts.figure(row.average, language) else null) {
        Text(StatsTexts.rowDay(row.day, today, language), style = MaterialTheme.typography.bodySmall.tabular(), color = colors.onSurfaceVariant)
        Text(title, style = MaterialTheme.typography.bodyLarge)
        Text(details, style = MaterialTheme.typography.bodySmall.tabular(), color = colors.onSurfaceVariant)
    }
}

@Composable
private fun RowShape(modifier: Modifier, average: String?, lines: @Composable ColumnScope.() -> Unit) {
    val t = tokens
    Row(
        modifier.fillMaxWidth().heightIn(min = 64.dp).padding(vertical = t.space2).semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(t.space3),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp), content = lines)
        average?.let {
            Text(it, style = MaterialTheme.typography.labelLarge.tabular(), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
