package scoremate.app.match

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import scoremate.app.resources.Res
import scoremate.app.resources.keypad_no_room
import scoremate.app.resources.ring_double
import scoremate.app.resources.ring_single
import scoremate.app.resources.ring_treble
import scoremate.app.text
import scoremate.app.theme.chosenRingKey
import scoremate.app.theme.ringKey
import scoremate.app.theme.tabular
import scoremate.app.theme.tokens
import scoremate.app.ui.OneLine
import scoremate.app.ui.NoRoomNotice
import scoremate.app.ui.detectTaps
import scoremate.core.Dart
import scoremate.core.Ring

/**
 * The Keypad at the bottom of its area and as wide as it (keypad-input spec; artboards "Match · Keypad
 * input"): the rings with the ⋯ [menu] beside them, the numbers 1 to 20, and 25, Bullseye and Miss.
 * In landscape the [undo] button stands beside these, where it is beside the board.
 *
 * @param onNumber a number was tapped, to be taken in the chosen [ring].
 * @param onKey 25, Bullseye or Miss was tapped.
 */
@Composable
internal fun Keypad(
    ring: Ring,
    enabled: Boolean,
    onRing: (Ring) -> Unit,
    onNumber: (Int) -> Unit,
    onKey: (Dart) -> Unit,
    menu: @Composable (Modifier) -> Unit,
    undo: (@Composable () -> Unit)?,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier.fillMaxSize()) {
        val density = LocalDensity.current
        val sizes = keypadSizes(constraints.maxWidth, constraints.maxHeight, density.density, landscape = undo != null)
        if (sizes == null) {
            // The layouts leave enough room; this is only so that none can cut off a key.
            NoRoomNotice(stringResource(Res.string.keypad_no_room), Modifier.align(Alignment.Center))
            menu(Modifier.align(Alignment.TopEnd))
            return@BoxWithConstraints
        }
        val gap = Arrangement.spacedBy(with(density) { sizes.columnGap.toDp() })
        fun Modifier.rowHeight(pixels: Int) = fillMaxWidth().height(with(density) { pixels.toDp() })

        Column(
            Modifier.fillMaxSize().padding(bottom = with(density) { sizes.below.toDp() }),
            verticalArrangement = Arrangement.spacedBy(with(density) { sizes.gap.toDp() }, Alignment.Bottom),
        ) {
            Row(Modifier.rowHeight(sizes.rings), gap, Alignment.CenterVertically) {
                Rings(ring, enabled, onRing, Modifier.weight(1f))
                menu(Modifier)
            }
            val numberStyle = MaterialTheme.typography.titleLarge.tabular().copy(fontSize = 24.sp, lineHeight = 1.2.em)
            for (row in (1..20).chunked(5)) {
                Row(Modifier.rowHeight(sizes.number), gap) {
                    for (number in row) Key(number.toString(), numberStyle, enabled, { onNumber(number) }, Modifier.weight(1f))
                }
            }
            val wordStyle = MaterialTheme.typography.labelLarge.tabular().copy(fontSize = 16.sp, lineHeight = 1.2.em)
            Row(Modifier.rowHeight(sizes.bottom), gap) {
                for (dart in listOf(Dart.SINGLE_BULL, Dart.BULLSEYE, Dart.MISS)) {
                    Key(dart.text(), wordStyle, enabled, { onKey(dart) }, Modifier.weight(1f))
                }
                undo?.invoke()
            }
        }
    }
}

/** Single, Double and Treble as one connected group. A wrongly chosen ring enters nothing, so these are ordinary buttons. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun Rings(chosen: Ring, enabled: Boolean, onRing: (Ring) -> Unit, modifier: Modifier) {
    val t = tokens
    val colors = MaterialTheme.colorScheme
    val inner = t.radiusSm
    val outer = 26.dp
    val labels = listOf(
        Ring.Single to stringResource(Res.string.ring_single),
        Ring.Double to stringResource(Res.string.ring_double),
        Ring.Treble to stringResource(Res.string.ring_treble),
    )
    Row(modifier.fillMaxHeight().selectableGroup(), Arrangement.spacedBy(t.space1)) {
        for ((ring, label) in labels) {
            ToggleButton(
                checked = ring == chosen,
                onCheckedChange = { onRing(ring) },
                enabled = enabled,
                shapes = when (ring) {
                    Ring.Single -> ButtonGroupDefaults.connectedLeadingButtonShapes(RoundedCornerShape(outer, inner, inner, outer))
                    Ring.Double -> ButtonGroupDefaults.connectedMiddleButtonShapes(RoundedCornerShape(inner))
                    Ring.Treble -> ButtonGroupDefaults.connectedTrailingButtonShapes(RoundedCornerShape(inner, outer, outer, inner))
                },
                colors = ToggleButtonDefaults.colors(
                    containerColor = colors.ringKey.container,
                    contentColor = colors.ringKey.content,
                    checkedContainerColor = colors.chosenRingKey.container,
                    checkedContentColor = colors.chosenRingKey.content,
                ),
                contentPadding = PaddingValues(horizontal = t.space1),
                modifier = Modifier.weight(1f).fillMaxHeight().semantics { role = Role.RadioButton },
            ) {
                OneLine(label, MaterialTheme.typography.labelLarge.copy(lineHeight = 1.2.em), min = 8.sp, align = TextAlign.Center)
            }
        }
    }
}

/**
 * A key that enters a Dart. It follows the board's tap rule: Material's clickable would also accept a
 * finger that slides within the key, as when the hidden system bars are swiped in (design 4).
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun Key(label: String, style: TextStyle, enabled: Boolean, onTap: () -> Unit, modifier: Modifier) {
    val t = tokens
    val colors = MaterialTheme.colorScheme
    val currentOnTap by rememberUpdatedState(onTap)
    val currentEnabled by rememberUpdatedState(enabled)
    var pressed by remember { mutableStateOf(false) }
    // Pressed keys morph one step rounder (docs/design, "Type, shape, spacing").
    val radius by animateDpAsState(if (pressed && enabled) t.radiusLg else t.radiusMd, MaterialTheme.motionScheme.fastSpatialSpec())
    Box(
        modifier
            .fillMaxHeight()
            .background(
                if (enabled) colors.surfaceContainerHigh else colors.surfaceContainerHigh.copy(alpha = 0.5f),
                RoundedCornerShape(radius.coerceAtLeast(0.dp)),
            )
            .semantics(mergeDescendants = true) {
                role = Role.Button
                if (enabled) onClick { currentOnTap(); true } else disabled()
            }
            .pointerInput(Unit) {
                detectTaps(onPressed = { pressed = it }) { if (currentEnabled) currentOnTap() }
            },
        contentAlignment = Alignment.Center,
    ) {
        OneLine(
            label,
            style.copy(color = if (enabled) colors.onSurface else colors.onSurface.copy(alpha = 0.38f)),
            min = 8.sp,
            Modifier.padding(horizontal = 4.dp),
            TextAlign.Center,
        )
    }
}
