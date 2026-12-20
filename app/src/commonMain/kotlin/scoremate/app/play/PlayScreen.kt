package scoremate.app.play

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import scoremate.app.formatParts
import scoremate.app.resources.Res
import scoremate.app.resources.awaiting_confirmation
import scoremate.app.resources.ic_add
import scoremate.app.resources.ic_settings
import scoremate.app.resources.leg_number
import scoremate.app.resources.legs_score
import scoremate.app.resources.play_continue
import scoremate.app.resources.play_like_last_time
import scoremate.app.resources.play_new_match
import scoremate.app.resources.play_start
import scoremate.app.resources.play_title
import scoremate.app.resources.set_number
import scoremate.app.resources.sets_score
import scoremate.app.resources.settings
import scoremate.app.resources.starter_by_bull_off
import scoremate.app.resources.starter_by_draw
import scoremate.app.resources.to_throw
import scoremate.app.resources.versus
import scoremate.app.text
import scoremate.app.theme.invertedButton
import scoremate.app.theme.tabular
import scoremate.app.theme.tokens
import scoremate.app.ui.BullOffDialog
import scoremate.app.ui.CentredColumn
import scoremate.store.StarterFoundBy

/** Play, where the app opens (play-screen spec). */
@Composable
fun PlayScreen(
    viewModel: PlayViewModel,
    onResume: (String) -> Unit,
    onNewMatch: () -> Unit,
    onStarted: (String) -> Unit,
    onSettings: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.refresh() }
    val t = tokens

    CentredColumn(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .safeDrawingPadding()
            .padding(start = t.space4, end = t.space4, top = t.space6, bottom = t.space4),
        verticalArrangement = Arrangement.spacedBy(t.space3),
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Text(
                stringResource(Res.string.play_title),
                style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier.weight(1f).height(48.dp).padding(top = 6.dp),
            )
            // As in the artboard: the 48 dp button reaches 12 dp into the margin.
            IconButton(onClick = onSettings, modifier = Modifier.offset(x = 12.dp)) {
                Icon(
                    painterResource(Res.drawable.ic_settings),
                    contentDescription = stringResource(Res.string.settings),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.height(t.space1))
        if (!state.loaded) return@CentredColumn

        state.open.firstOrNull()?.let { ContinueCard(it, onClick = { onResume(it.id) }) }
        state.open.drop(1).forEach { OpenMatchRow(it, onClick = { onResume(it.id) }) }
        state.lastTime?.let { LikeLastTimeCard(it, onStart = { viewModel.startLikeLastTime(onStarted) }) }

        Button(
            onClick = onNewMatch,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ),
        ) {
            Icon(painterResource(Res.drawable.ic_add), contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(t.space2))
            Text(stringResource(Res.string.play_new_match), style = MaterialTheme.typography.labelLarge)
        }
    }

    val lastTime = state.lastTime
    if (state.askingBullOff && lastTime != null) {
        BullOffDialog(
            names = lastTime.names,
            onWinner = { viewModel.bullOffWonBy(it, onStarted) },
            onDismiss = viewModel::cancelBullOff,
        )
    }
}

@Composable
private fun matchTitle(item: OpenMatchItem): String =
    stringResource(Res.string.versus, item.names[0].text(), item.names[1].text())

/** "Leg 3 · Legs 1 : 1 · Paul am Zug", with Sets when the Match has them. */
@Composable
private fun matchDetails(item: OpenMatchItem, withTurn: Boolean): String = buildList {
    item.setNumber?.let { add(stringResource(Res.string.set_number, it)) }
    add(stringResource(Res.string.leg_number, item.legNumber))
    item.setsWon?.let { add(stringResource(Res.string.sets_score, it[0], it[1])) }
    add(stringResource(Res.string.legs_score, item.legsWon[0], item.legsWon[1]))
    if (withTurn) {
        add(item.toThrow?.let { stringResource(Res.string.to_throw, it.text()) } ?: stringResource(Res.string.awaiting_confirmation))
    }
}.joinToString(" · ")

/** The newest open Match, as a large card (play-screen spec, "Continue the newest open Match"). */
@Composable
private fun ContinueCard(item: OpenMatchItem, onClick: () -> Unit) {
    val t = tokens
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(t.radiusLg),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(t.space4), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(matchTitle(item), style = MaterialTheme.typography.titleLarge)
                Text(
                    matchDetails(item, withTurn = true),
                    style = MaterialTheme.typography.bodySmall.tabular(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(t.space3))
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            ) {
                Text(
                    stringResource(Res.string.play_continue),
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                )
            }
        }
    }
}

/** Another open Match, one compact row (play-screen spec, "The other open Matches"). */
@Composable
private fun OpenMatchRow(item: OpenMatchItem, onClick: () -> Unit) {
    val t = tokens
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .height(t.targetMin + 8.dp)
            .padding(horizontal = t.space4),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(matchTitle(item), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Text(
            matchDetails(item, withTurn = false),
            style = MaterialTheme.typography.bodySmall.tabular(),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** "Wie zuletzt" (play-screen spec, "Start like last time"). */
@Composable
private fun LikeLastTimeCard(item: LastTimeItem, onStart: () -> Unit) {
    val t = tokens
    val onContainer = MaterialTheme.colorScheme.onPrimaryContainer
    Surface(
        shape = RoundedCornerShape(t.radiusLg),
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = onContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            Modifier.padding(start = t.space4, end = t.space4, top = t.space6, bottom = t.space4),
            verticalArrangement = Arrangement.spacedBy(t.space2),
        ) {
            Text(stringResource(Res.string.play_like_last_time), style = MaterialTheme.typography.labelLarge)
            Text(
                stringResource(Res.string.versus, item.names[0].text(), item.names[1].text()),
                style = MaterialTheme.typography.headlineLarge,
            )
            val starter = stringResource(
                if (item.starterFoundBy == StarterFoundBy.BullOff) Res.string.starter_by_bull_off else Res.string.starter_by_draw,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(t.space2),
                verticalArrangement = Arrangement.spacedBy(t.space2),
                modifier = Modifier.padding(top = 4.dp, bottom = t.space3),
            ) {
                (formatParts(item.format) + starter).forEach { part ->
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.Transparent,
                        border = androidx.compose.foundation.BorderStroke(1.dp, onContainer),
                    ) {
                        Text(
                            part,
                            style = MaterialTheme.typography.bodySmall.tabular(),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }
            val role = MaterialTheme.colorScheme.invertedButton
            Button(
                onClick = onStart,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = role.container, contentColor = role.content),
            ) {
                Text(stringResource(Res.string.play_start), style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
