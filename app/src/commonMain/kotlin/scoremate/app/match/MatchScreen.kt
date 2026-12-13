package scoremate.app.match

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import scoremate.app.board.DartBoard
import scoremate.app.resources.Res
import scoremate.app.resources.abandon_explanation
import scoremate.app.resources.abandon_match
import scoremate.app.resources.abandon_question
import scoremate.app.resources.board_description
import scoremate.app.resources.confirm
import scoremate.app.resources.ic_more_horiz
import scoremate.app.resources.ic_undo
import scoremate.app.resources.keep_playing
import scoremate.app.resources.legs_won
import scoremate.app.resources.match_menu
import scoremate.app.resources.not_saved
import scoremate.app.resources.sets_and_legs_won
import scoremate.app.resources.undo
import scoremate.app.resources.wins_the_match
import scoremate.app.text
import scoremate.app.theme.tabular
import scoremate.app.theme.tokens
import scoremate.core.Dart
import scoremate.core.Phase

/**
 * The Match screen in portrait with Board input (match-screen spec; artboard "Portrait"): scores on
 * top, the Visit row, and the board in the thumb zone. The screen stays on while it is shown.
 */
@Composable
fun MatchScreen(viewModel: MatchViewModel, onFinished: () -> Unit, onLeave: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val notSaved = stringResource(Res.string.not_saved)

    LaunchedEffect(state.phase, state.missing) {
        when {
            state.missing || state.phase == Phase.Abandoned -> onLeave()
            state.phase == Phase.Finished -> onFinished()
        }
    }
    LaunchedEffect(state.notSaved) {
        if (state.notSaved) {
            viewModel.notSavedShown()
            snackbar.showSnackbar(notSaved)
        }
    }

    val t = tokens
    Box(Modifier.fillMaxSize().keepScreenOn()) {
        if (!state.loaded || state.sides.isEmpty()) return@Box
        Column(Modifier.fillMaxSize()) {
            Column(
                Modifier.statusBarsPadding().padding(start = t.space4, end = t.space4, top = t.space2, bottom = t.space3),
                verticalArrangement = Arrangement.spacedBy(t.space2),
            ) {
                state.sides.forEach { SideCardView(it) }
                VisitRowView(state.visit, canUndo = state.canUndo, onUndo = viewModel::undo)
            }
            BoardZone(state, viewModel, Modifier.weight(1f))
        }
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).windowInsetsPadding(WindowInsets.navigationBars))
    }
}

@Composable
private fun SideCardView(side: SideCard) {
    val t = tokens
    val colors = MaterialTheme.colorScheme
    val height by animateDpAsState(if (side.active) 188.dp else 76.dp, spring(dampingRatio = 0.6f, stiffness = 500f))
    val container by animateColorAsState(if (side.active) colors.primaryContainer else colors.surfaceContainer)
    val content = if (side.active) colors.onPrimaryContainer else colors.onSurfaceVariant
    Surface(
        shape = RoundedCornerShape(t.radiusLg),
        color = container,
        contentColor = content,
        modifier = Modifier.fillMaxWidth().height(height),
    ) {
        Column(Modifier.padding(horizontal = t.space4, vertical = t.space3), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(Modifier.height(52.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(side.name.text(), style = MaterialTheme.typography.titleLarge, maxLines = 1)
                    Text(
                        side.setsWon?.let { stringResource(Res.string.sets_and_legs_won, it, side.legsWon) }
                            ?: stringResource(Res.string.legs_won, side.legsWon),
                        style = MaterialTheme.typography.bodySmall.tabular(),
                    )
                }
                if (!side.active) {
                    Text(side.remaining.toString(), style = t.scoreMd)
                }
                side.route?.let { route ->
                    Surface(shape = RoundedCornerShape(50), color = colors.onPrimaryContainer, contentColor = colors.primaryContainer) {
                        Text(
                            route.map { it.text() }.joinToString("  "),
                            style = MaterialTheme.typography.labelLarge.tabular(),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            maxLines = 1,
                        )
                    }
                }
            }
            if (side.active) {
                Text(side.remaining.toString(), style = t.scoreXl.copy(fontSize = 108.sp, lineHeight = 108.sp), maxLines = 1)
            }
        }
    }
}

@Composable
private fun VisitRowView(visit: VisitRow, canUndo: Boolean, onUndo: () -> Unit) {
    val t = tokens
    val colors = MaterialTheme.colorScheme
    Row(Modifier.height(56.dp), horizontalArrangement = Arrangement.spacedBy(t.space2), verticalAlignment = Alignment.CenterVertically) {
        for (i in 0..2) {
            DartSlot(visit.darts.getOrNull(i), visit.finished, Modifier.weight(1f))
        }
        Text(
            visit.total?.toString() ?: "",
            style = MaterialTheme.typography.titleLarge.tabular(),
            color = if (visit.busted) colors.error else colors.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(48.dp),
        )
        FilledTonalIconButton(
            onClick = onUndo,
            enabled = canUndo,
            shape = CircleShape,
            modifier = Modifier.size(56.dp),
            colors = IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = colors.secondaryContainer,
                contentColor = colors.onSecondaryContainer,
            ),
        ) {
            Icon(painterResource(Res.drawable.ic_undo), contentDescription = stringResource(Res.string.undo))
        }
    }
}

@Composable
private fun DartSlot(dart: Dart?, finished: Boolean, modifier: Modifier) {
    val t = tokens
    val colors = MaterialTheme.colorScheme
    val radius = t.radiusSm
    if (dart == null) {
        val outline = colors.outlineVariant
        Box(
            modifier.height(56.dp).drawBehind {
                drawRoundRect(
                    outline,
                    cornerRadius = CornerRadius(radius.toPx()),
                    style = Stroke(1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx()))),
                )
            },
        )
        return
    }
    Surface(
        shape = RoundedCornerShape(radius),
        color = if (finished) colors.surfaceContainerHigh else colors.secondaryContainer,
        contentColor = if (finished) colors.onSurfaceVariant else colors.onSecondaryContainer,
        modifier = modifier.height(56.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            val label = dart.text()
            // "Bullseye" does not fit a narrow slot at title size.
            val style = if (label.length > LONG_LABEL) MaterialTheme.typography.labelLarge else MaterialTheme.typography.titleLarge
            Text(label, style = style.tabular(), maxLines = 1)
        }
    }
}

/** The board, the ⋯ menu, and the dialogs that open over the input area. */
@Composable
private fun BoardZone(state: MatchUiState, viewModel: MatchViewModel, modifier: Modifier) {
    val t = tokens
    val colors = MaterialTheme.colorScheme
    var menuOpen by remember { mutableStateOf(false) }
    var askingAbandon by remember { mutableStateOf(false) }
    Surface(
        color = colors.surfaceContainerLow,
        shape = RoundedCornerShape(topStart = t.radiusLg, topEnd = t.radiusLg),
        modifier = modifier.fillMaxWidth(),
    ) {
        Box(Modifier.windowInsetsPadding(WindowInsets.navigationBars)) {
            DartBoard(
                marks = state.marks,
                enabled = state.phase == Phase.InProgress,
                description = stringResource(Res.string.board_description),
                onTap = viewModel::tap,
                modifier = Modifier.fillMaxSize(),
            )
            Box(Modifier.align(Alignment.TopEnd).padding(2.dp)) {
                IconButton(onClick = { menuOpen = true }, modifier = Modifier.size(48.dp)) {
                    Icon(
                        painterResource(Res.drawable.ic_more_horiz),
                        contentDescription = stringResource(Res.string.match_menu),
                        tint = colors.onSurfaceVariant,
                    )
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text(stringResource(Res.string.abandon_match)) },
                        onClick = { menuOpen = false; askingAbandon = true },
                    )
                }
            }
            state.pendingWinner?.let { winner ->
                // The Match-winning Checkout: the board takes no taps while this is open.
                Surface(
                    shape = RoundedCornerShape(t.radiusLg),
                    color = colors.surfaceContainerHighest,
                    modifier = Modifier.align(Alignment.Center).width(296.dp),
                ) {
                    Column(Modifier.padding(t.space6), verticalArrangement = Arrangement.spacedBy(t.space3)) {
                        Text(
                            stringResource(Res.string.wins_the_match, winner.text()),
                            style = MaterialTheme.typography.titleLarge,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Button(onClick = viewModel::confirm, modifier = Modifier.fillMaxWidth().height(56.dp)) {
                            Text(stringResource(Res.string.confirm), style = MaterialTheme.typography.labelLarge)
                        }
                        TextButton(onClick = viewModel::undo, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                            Text(stringResource(Res.string.undo), style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
    if (askingAbandon) {
        AlertDialog(
            onDismissRequest = { askingAbandon = false },
            title = { Text(stringResource(Res.string.abandon_question), style = MaterialTheme.typography.titleLarge) },
            text = { Text(stringResource(Res.string.abandon_explanation)) },
            confirmButton = {
                Button(
                    onClick = { askingAbandon = false; viewModel.abandon() },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.error, contentColor = colors.onError),
                ) { Text(stringResource(Res.string.abandon_match)) }
            },
            dismissButton = { TextButton(onClick = { askingAbandon = false }) { Text(stringResource(Res.string.keep_playing)) } },
            containerColor = colors.surfaceContainerHighest,
        )
    }
}

/** Dart labels longer than this are set smaller in the slots. */
private const val LONG_LABEL = 5
