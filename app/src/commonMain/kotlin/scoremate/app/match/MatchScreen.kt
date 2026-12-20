package scoremate.app.match

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import scoremate.app.HideSystemBars
import scoremate.app.board.DartBoard
import scoremate.app.resources.Res
import scoremate.app.resources.abandon_explanation
import scoremate.app.resources.abandon_match
import scoremate.app.resources.abandon_question
import scoremate.app.resources.board_description
import scoremate.app.resources.confirm
import scoremate.app.resources.ic_more_horiz
import scoremate.app.resources.keep_playing
import scoremate.app.resources.keypad_no_room
import scoremate.app.resources.match_menu
import scoremate.app.resources.not_saved
import scoremate.app.resources.switch_to_board
import scoremate.app.resources.switch_to_keypad
import scoremate.app.resources.undo
import scoremate.app.resources.wins_the_match
import scoremate.app.systemBarsWhenVisible
import scoremate.app.text
import scoremate.app.theme.tokens
import scoremate.app.ui.NoRoomNotice
import scoremate.core.InputMethod
import scoremate.core.Phase
import scoremate.core.Ring

/**
 * The Match screen with Board or Keypad input (match-screen spec). [matchLayoutFor] picks the layout for the
 * window; every layout shows the same state, so rotating only lays it out anew. The phone's screen
 * stays on while this is shown.
 *
 * @param onWon the Match was just confirmed as won: the Match-won Moment leads to the summary.
 * @param onFinished the Match was already finished when it was opened: straight to the summary.
 */
@Composable
fun MatchScreen(viewModel: MatchViewModel, onWon: () -> Unit, onFinished: () -> Unit, onLeave: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val ring by viewModel.ring.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    // Kept here, above the layouts, so that rotating closes neither.
    var menuOpen by remember { mutableStateOf(false) }
    var askingAbandon by remember { mutableStateOf(false) }

    LaunchedEffect(state.phase, state.missing) {
        when {
            state.missing || state.phase == Phase.Abandoned -> onLeave()
            state.phase == Phase.Finished -> {
                val fresh = state.feedback?.let { it.moment == Moment.MatchWon && !it.played } == true
                if (fresh) {
                    viewModel.feedbackPlayed()
                    onWon()
                } else {
                    onFinished()
                }
            }
        }
    }
    NotSavedMessage(state.notSaved, stringResource(Res.string.not_saved), snackbar, viewModel::notSavedShown)
    val moment = playFeedback(state.feedback, viewModel::feedbackPlayed)

    val menu = @Composable { modifier: Modifier ->
        MatchMenu(state.input, menuOpen, onOpen = { menuOpen = it }, viewModel::switchInput, onAbandon = { askingAbandon = true }, modifier)
    }
    // The two usable sizes of design 2: without the cutouts, and without the system bars as well.
    val cutout = WindowInsets.displayCutout
    val barsAndCutout = systemBarsWhenVisible.union(cutout)
    BoxWithConstraints(Modifier.fillMaxSize().keepScreenOn()) {
        if (!state.loaded || state.sides.isEmpty()) return@BoxWithConstraints
        val window = DpSize(maxWidth, maxHeight)
        val landscape = window - cutout
        when (val layout = matchLayoutFor(landscape, portrait = window - barsAndCutout, state.input, LocalDensity.current.density)) {
            MatchLayout.Landscape -> {
                HideSystemBars()
                LandscapeMatch(state, ring, viewModel, moment, landscapeCardWidth(landscape), menu, Modifier.windowInsetsPadding(cutout))
            }
            else -> PortraitMatch(state, ring, viewModel, moment, layout, menu, barsAndCutout)
        }
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).windowInsetsPadding(WindowInsets.safeDrawing))
    }
    if (askingAbandon) AbandonDialog(onAbandon = { askingAbandon = false; viewModel.abandon() }, onDismiss = { askingAbandon = false })
}

/** Tells the player that the last input was not saved (match-storage spec). */
@Composable
internal fun NotSavedMessage(notSaved: Boolean, message: String, snackbar: SnackbarHostState, onShown: () -> Unit) {
    LaunchedEffect(notSaved) {
        if (notSaved) {
            snackbar.showSnackbar(message)
            // Only now: this changes the key, which would cancel a message that is still shown.
            onShown()
        }
    }
}

/** This window size less what [insets] take on each side, never below nothing. */
@Composable
private operator fun DpSize.minus(insets: WindowInsets): DpSize {
    val padding = insets.asPaddingValues()
    val direction = LocalLayoutDirection.current
    return DpSize(
        (width - padding.calculateLeftPadding(direction) - padding.calculateRightPadding(direction)).coerceAtLeast(0.dp),
        (height - padding.calculateTopPadding() - padding.calculateBottomPadding()).coerceAtLeast(0.dp),
    )
}

/** One card per Side beside the board or the Keypad (artboards "Match · … · Querformat"). */
@Composable
private fun LandscapeMatch(
    state: MatchUiState,
    ring: Ring,
    viewModel: MatchViewModel,
    moment: ShownMoment?,
    cardWidth: Dp,
    menu: @Composable (Modifier) -> Unit,
    modifier: Modifier,
) {
    Row(
        modifier.fillMaxSize().padding(horizontal = LANDSCAPE_EDGE.dp),
        horizontalArrangement = Arrangement.spacedBy(LANDSCAPE_GAP.dp),
    ) {
        LandscapeCard(state.sides[0], cardWidth)
        Box(Modifier.weight(1f).fillMaxHeight()) {
            if (state.input == InputMethod.Keypad) {
                Keypad(state, ring, viewModel, menu, undo = { UndoButton(state.canUndo, viewModel::undo) })
            } else {
                Board(state, viewModel)
                menu(Modifier.align(Alignment.TopEnd).padding(top = LANDSCAPE_CORNER.dp))
                UndoButton(state.canUndo, viewModel::undo, Modifier.align(Alignment.BottomEnd).padding(bottom = LANDSCAPE_CORNER.dp))
            }
            moment?.let { MomentView(it) }
            ConfirmDialog(state, viewModel, Modifier.align(Alignment.Center))
        }
        LandscapeCard(state.sides[1], cardWidth)
    }
}

/**
 * Scores on top, the Visit row, and the board or the Keypad in the thumb zone (artboards "Portrait" and
 * "PortraitKeypad"); in small windows with both Sides in one row.
 */
@Composable
private fun PortraitMatch(
    state: MatchUiState,
    ring: Ring,
    viewModel: MatchViewModel,
    moment: ShownMoment?,
    layout: MatchLayout,
    menu: @Composable (Modifier) -> Unit,
    insets: WindowInsets,
) {
    val t = tokens
    val withInput = layout != MatchLayout.CompactWithNotice
    val keypad = state.input == InputMethod.Keypad
    val sides = insets.only(WindowInsetsSides.Horizontal)
    BoxWithConstraints(Modifier.fillMaxSize()) {
        // Without room for the input, even the rest may not fit: then everything scrolls.
        val noticeHeight = (maxHeight - insets.asPaddingValues().calculateTopPadding() - COMPACT_ABOVE_THE_INPUT.dp).coerceAtLeast(MIN_NOTICE.dp)
        Column(if (withInput) Modifier.fillMaxSize() else Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            Column(
                Modifier
                    .windowInsetsPadding(insets.only(WindowInsetsSides.Top).union(sides))
                    .padding(start = t.space4, end = t.space4, top = t.space2, bottom = t.space3),
                verticalArrangement = Arrangement.spacedBy(t.space2),
            ) {
                if (layout == MatchLayout.Portrait) PortraitCards(state.sides) else CompactCards(state.sides)
                VisitRowView(state.visit, canUndo = state.canUndo, onUndo = viewModel::undo)
            }
            Surface(
                // The Keypad has no panel behind it.
                color = if (keypad && withInput) Color.Transparent else MaterialTheme.colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(topStart = t.radiusLg, topEnd = t.radiusLg),
                modifier = if (withInput) Modifier.fillMaxWidth().weight(1f) else Modifier.fillMaxWidth().height(noticeHeight),
            ) {
                Box(Modifier.windowInsetsPadding(insets.only(WindowInsetsSides.Bottom).union(sides))) {
                    if (keypad && withInput) {
                        Keypad(state, ring, viewModel, menu, undo = null, Modifier.padding(horizontal = KEYPAD_EDGE.dp))
                    } else {
                        if (keypad) {
                            NoRoomNotice(stringResource(Res.string.keypad_no_room), Modifier.align(Alignment.Center))
                        } else {
                            Board(state, viewModel)
                        }
                        menu(Modifier.align(Alignment.TopEnd).padding(2.dp))
                    }
                    moment?.let { MomentView(it) }
                    if (withInput) ConfirmDialog(state, viewModel, Modifier.align(Alignment.Center))
                }
            }
        }
        // No input area to open over: the dialog takes the whole window, where both buttons can be reached.
        if (!withInput) ConfirmDialog(state, viewModel, Modifier.windowInsetsPadding(insets).align(Alignment.Center))
    }
}

/** The least height of the notice that replaces the input, with the ⋯ button beside it. */
private const val MIN_NOTICE = 72

@Composable
private fun Board(state: MatchUiState, viewModel: MatchViewModel) = DartBoard(
    marks = state.marks,
    enabled = state.phase == Phase.InProgress,
    description = stringResource(Res.string.board_description),
    onTap = viewModel::tap,
    modifier = Modifier.fillMaxSize(),
)

@Composable
private fun Keypad(
    state: MatchUiState,
    ring: Ring,
    viewModel: MatchViewModel,
    menu: @Composable (Modifier) -> Unit,
    undo: (@Composable () -> Unit)?,
    modifier: Modifier = Modifier,
) = Keypad(
    ring = ring,
    enabled = state.phase == Phase.InProgress,
    onRing = viewModel::chooseRing,
    onNumber = viewModel::tapNumber,
    onKey = viewModel::tapKey,
    menu = menu,
    undo = undo,
    modifier = modifier,
)

@Composable
private fun MatchMenu(
    input: InputMethod,
    open: Boolean,
    onOpen: (Boolean) -> Unit,
    onSwitchInput: () -> Unit,
    onAbandon: () -> Unit,
    modifier: Modifier,
) {
    Box(modifier) {
        IconButton(onClick = { onOpen(true) }, modifier = Modifier.size(48.dp)) {
            Icon(
                painterResource(Res.drawable.ic_more_horiz),
                contentDescription = stringResource(Res.string.match_menu),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        DropdownMenu(
            expanded = open,
            onDismissRequest = { onOpen(false) },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
        ) {
            DropdownMenuItem(
                text = { Text(stringResource(if (input == InputMethod.Keypad) Res.string.switch_to_board else Res.string.switch_to_keypad)) },
                onClick = { onOpen(false); onSwitchInput() },
            )
            DropdownMenuItem(
                text = { Text(stringResource(Res.string.abandon_match)) },
                onClick = { onOpen(false); onAbandon() },
            )
        }
    }
}

/**
 * The Match-winning Checkout, while it awaits confirmation: neither the board nor the Keypad takes taps
 * while this is open.
 * In a window too low for it, it scrolls.
 */
@Composable
private fun ConfirmDialog(state: MatchUiState, viewModel: MatchViewModel, modifier: Modifier) {
    val winner = state.pendingWinner ?: return
    val t = tokens
    Surface(
        shape = RoundedCornerShape(t.radiusLg),
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        modifier = modifier.width(296.dp),
    ) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(t.space6), verticalArrangement = Arrangement.spacedBy(t.space3)) {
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

@Composable
private fun AbandonDialog(onAbandon: () -> Unit, onDismiss: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.abandon_question), style = MaterialTheme.typography.titleLarge) },
        text = { Text(stringResource(Res.string.abandon_explanation)) },
        confirmButton = {
            Button(
                onClick = onAbandon,
                colors = ButtonDefaults.buttonColors(containerColor = colors.error, contentColor = colors.onError),
            ) { Text(stringResource(Res.string.abandon_match)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(Res.string.keep_playing)) } },
        containerColor = colors.surfaceContainerHighest,
    )
}
