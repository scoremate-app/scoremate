package scoremate.app.setup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import scoremate.app.PlayerName
import scoremate.app.resources.Res
import scoremate.app.resources.back
import scoremate.app.resources.bull_off
import scoremate.app.resources.choose_player
import scoremate.app.resources.draw
import scoremate.app.resources.ic_arrow_back
import scoremate.app.resources.in_rule
import scoremate.app.resources.kind_guest
import scoremate.app.resources.kind_new_profile
import scoremate.app.resources.kind_profile
import scoremate.app.resources.legs_to_win
import scoremate.app.resources.more
import scoremate.app.resources.out_rule
import scoremate.app.resources.play_new_match
import scoremate.app.resources.player_number
import scoremate.app.resources.rule_double
import scoremate.app.resources.rule_master
import scoremate.app.resources.rule_straight
import scoremate.app.resources.sets
import scoremate.app.resources.sets_to_win
import scoremate.app.resources.start
import scoremate.app.resources.start_score
import scoremate.app.resources.who_starts
import scoremate.app.text
import scoremate.app.theme.tokens
import scoremate.app.ui.BullOffDialog
import scoremate.app.ui.CentredColumn
import scoremate.app.ui.ChoiceChip
import scoremate.app.ui.ConnectedGroup
import scoremate.core.InRule
import scoremate.core.OutRule
import scoremate.store.PlayerChoice
import scoremate.store.StarterFoundBy

/** The Setup for a new Match (match-setup spec; artboard "Neues Match (Einrichtung)"). */
@Composable
fun SetupScreen(viewModel: SetupViewModel, onBack: () -> Unit, onStarted: (String) -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val t = tokens

    CentredColumn(
        Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(start = t.space4, end = t.space4, top = t.space6, bottom = t.space4),
        verticalArrangement = Arrangement.spacedBy(t.space4),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // As in the artboard: the 48 dp back button reaches 12 dp into the margin.
            IconButton(onClick = onBack, modifier = Modifier.offset(x = (-12).dp)) {
                Icon(painterResource(Res.drawable.ic_arrow_back), contentDescription = stringResource(Res.string.back))
            }
            Text(
                stringResource(Res.string.play_new_match),
                style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier.offset(x = (-12).dp + t.space2),
            )
        }
        if (!state.loaded) return@CentredColumn

        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(t.space4),
        ) {
            val names = state.names
            Column(verticalArrangement = Arrangement.spacedBy(t.space1)) {
                for (side in 0..1) {
                    val big = t.radiusLg
                    val small = t.radiusSm
                    PlayerRow(
                        side = side,
                        choice = state.players[side],
                        name = names[side],
                        shape = if (side == 0) RoundedCornerShape(big, big, small, small) else RoundedCornerShape(small, small, big, big),
                        onClick = { viewModel.openSheet(side) },
                    )
                }
            }

            Section(stringResource(Res.string.start_score)) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(t.space2), verticalArrangement = Arrangement.spacedBy(t.space2)) {
                    for (score in SetupViewModel.CHIP_START_SCORES) {
                        ChoiceChip(score.toString(), state.startScore == score, onClick = { viewModel.setStartScore(score) })
                    }
                    MoreScores(state.startScore, viewModel::setStartScore)
                }
            }

            Section(stringResource(Res.string.legs_to_win)) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(t.space2), verticalArrangement = Arrangement.spacedBy(t.space2)) {
                    for (legs in 1..5) {
                        ChoiceChip(legs.toString(), state.legsToWin == legs, onClick = { viewModel.setLegsToWin(legs) }, square = true)
                    }
                    ChoiceChip(stringResource(Res.string.sets), state.setsToWin != null, onClick = viewModel::toggleSets)
                }
            }

            state.setsToWin?.let { sets ->
                Section(stringResource(Res.string.sets_to_win)) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(t.space2)) {
                        for (n in 1..5) ChoiceChip(n.toString(), sets == n, onClick = { viewModel.setSetsToWin(n) }, square = true)
                    }
                }
            }

            val straight = stringResource(Res.string.rule_straight)
            val double = stringResource(Res.string.rule_double)
            val master = stringResource(Res.string.rule_master)
            Section(stringResource(Res.string.in_rule)) {
                ConnectedGroup(
                    listOf(InRule.Straight to straight, InRule.Double to double, InRule.Master to master),
                    state.inRule,
                    viewModel::setInRule,
                )
            }
            Section(stringResource(Res.string.out_rule)) {
                ConnectedGroup(
                    listOf(OutRule.Straight to straight, OutRule.Double to double, OutRule.Master to master),
                    state.outRule,
                    viewModel::setOutRule,
                )
            }
            Section(stringResource(Res.string.who_starts)) {
                ConnectedGroup(
                    listOf(StarterFoundBy.Draw to stringResource(Res.string.draw), StarterFoundBy.BullOff to stringResource(Res.string.bull_off)),
                    state.starterFoundBy,
                    viewModel::setStarterFoundBy,
                )
            }
        }

        Button(
            onClick = { viewModel.start(onStarted) },
            enabled = state.canStart,
            modifier = Modifier.fillMaxWidth().height(56.dp),
        ) {
            Text(stringResource(Res.string.start), style = MaterialTheme.typography.titleSmall)
        }
    }

    state.sheet?.let { sheet ->
        PlayerSheetView(
            sheet = sheet,
            title = stringResource(Res.string.player_number, sheet.side + 1),
            onQuery = viewModel::type,
            onProfile = viewModel::chooseProfile,
            onNewProfile = viewModel::chooseNewProfile,
            onGuest = viewModel::chooseGuest,
            onDismiss = viewModel::closeSheet,
        )
    }

    if (state.askingBullOff) {
        BullOffDialog(
            names = state.names.map { it!! },
            onWinner = { viewModel.bullOffWonBy(it, onStarted) },
            onDismiss = viewModel::cancelBullOff,
        )
    }
}

@Composable
private fun Section(label: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(tokens.space2)) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        content()
    }
}

/** The "Mehr" chip: every Start score from 101 to 1001; a picked one replaces its label. */
@Composable
private fun MoreScores(current: Int, onPick: (Int) -> Unit) {
    var open by remember { mutableStateOf(false) }
    val other = current !in SetupViewModel.CHIP_START_SCORES
    Box {
        ChoiceChip(if (other) current.toString() else stringResource(Res.string.more), other, onClick = { open = true })
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            for (score in SetupViewModel.ALL_START_SCORES) {
                DropdownMenuItem(text = { Text(score.toString()) }, onClick = { open = false; onPick(score) })
            }
        }
    }
}

@Composable
private fun PlayerRow(side: Int, choice: PlayerChoice?, name: PlayerName?, shape: Shape, onClick: () -> Unit) {
    val t = tokens
    val colors = MaterialTheme.colorScheme
    Surface(onClick = onClick, shape = shape, color = colors.surfaceContainer, modifier = Modifier.fillMaxWidth().height(64.dp)) {
        Row(Modifier.padding(horizontal = t.space4), verticalAlignment = Alignment.CenterVertically) {
            val label = name?.text()
            Avatar(label, highlighted = side == 0)
            Spacer(Modifier.size(t.space3))
            Column(Modifier.weight(1f)) {
                Text(label ?: stringResource(Res.string.player_number, side + 1), style = MaterialTheme.typography.titleLarge)
                Text(
                    when (choice) {
                        is PlayerChoice.Existing -> stringResource(Res.string.kind_profile)
                        is PlayerChoice.NewProfile -> stringResource(Res.string.kind_new_profile)
                        is PlayerChoice.Guest -> stringResource(Res.string.kind_guest)
                        null -> stringResource(Res.string.choose_player)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
            Icon(
                painterResource(Res.drawable.ic_arrow_back),
                contentDescription = null,
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(20.dp).graphicsLayer { rotationZ = 180f },
            )
        }
    }
}

/** A round initial, as in the artboards. */
@Composable
fun Avatar(name: String?, highlighted: Boolean) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = CircleShape,
        color = if (highlighted) colors.primaryContainer else colors.surfaceContainerHighest,
        contentColor = if (highlighted) colors.onPrimaryContainer else colors.onSurfaceVariant,
        modifier = Modifier.size(40.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(name?.firstOrNull()?.uppercase() ?: "?", style = MaterialTheme.typography.labelLarge)
        }
    }
}
