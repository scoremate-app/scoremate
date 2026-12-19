package scoremate.app.match

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import scoremate.app.resources.Res
import scoremate.app.resources.ic_undo
import scoremate.app.resources.legs_won
import scoremate.app.resources.sets_and_legs_won
import scoremate.app.resources.undo
import scoremate.app.text
import scoremate.app.theme.tabular
import scoremate.app.theme.tokens
import scoremate.core.Dart

/** The score area in portrait: both cards keep their place, and the area its height, while they spring. */
@Composable
internal fun PortraitCards(sides: List<SideCard>) {
    Column(Modifier.height(PORTRAIT_CARDS.dp), verticalArrangement = Arrangement.spacedBy(tokens.space2)) {
        sides.forEach { PortraitCard(it) }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PortraitCard(side: SideCard) {
    val t = tokens
    val height by animateDpAsState((if (side.active) ACTIVE_CARD else WAITING_CARD).dp, MaterialTheme.motionScheme.defaultSpatialSpec())
    CardSurface(side, Modifier.fillMaxWidth().height(height)) {
        Column(Modifier.padding(horizontal = t.space4, vertical = t.space3), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(Modifier.height(52.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(t.space2)) {
                Column(Modifier.weight(1f)) {
                    Text(side.name.text(), style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Won(side)
                }
                if (!side.active) OneLine(side.remaining.toString(), t.scoreMd, min = 24.sp, Modifier.weight(1f), TextAlign.End)
                side.route?.let { RoutePill(it) }
            }
            if (side.active) {
                // Only the width may shrink the score, not the card's height while it springs open.
                OneLine(
                    side.remaining.toString(),
                    t.scoreXl.copy(fontSize = 108.sp, lineHeight = 1.em),
                    min = 48.sp,
                    Modifier.fillMaxWidth().wrapContentHeight(Alignment.Top, unbounded = true),
                )
            }
        }
    }
}

/** Both Sides in one low row, told apart by colour only (match-screen spec, "Small windows"). */
@Composable
internal fun CompactCards(sides: List<SideCard>) {
    val t = tokens
    Row(Modifier.height(COMPACT_CARDS.dp), horizontalArrangement = Arrangement.spacedBy(t.space2)) {
        for (side in sides) {
            CardSurface(side, Modifier.weight(1f).fillMaxHeight()) {
                Column(Modifier.padding(horizontal = t.space3, vertical = 6.dp), verticalArrangement = Arrangement.Center) {
                    Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(t.space1)) {
                        Column(Modifier.weight(1f)) {
                            OneLine(side.name.text(), MaterialTheme.typography.titleLarge, min = 12.sp)
                            Won(side)
                        }
                        // The line is as high as its digits, so the route still fits under them.
                        OneLine(side.remaining.toString(), t.scoreMd.copy(lineHeight = 0.85.em), min = 20.sp, Modifier.weight(1.8f), TextAlign.End)
                    }
                    side.route?.let { RoutePill(it, Modifier.fillMaxWidth(), vertical = 1.dp, style = MaterialTheme.typography.bodySmall) }
                }
            }
        }
    }
}

/** One Side's card beside the board (match-screen spec, "Scores in landscape"; artboard "Querformat"). */
@Composable
internal fun LandscapeCard(side: SideCard, width: Dp) {
    val t = tokens
    val colors = MaterialTheme.colorScheme
    val narrow = width < LANDSCAPE_CARD.dp
    val edge = if (narrow) t.space3 else t.space4
    CardSurface(side, Modifier.width(width).fillMaxHeight().padding(vertical = t.space4)) {
        Column(Modifier.padding(vertical = edge)) {
            Row(Modifier.padding(horizontal = edge), horizontalArrangement = Arrangement.spacedBy(t.space2)) {
                // Two lines: a long name is shown in full beside the total, also on a narrow card.
                Text(
                    side.name.text(),
                    style = MaterialTheme.typography.titleLarge.copy(lineHeight = 1.4.em),
                    autoSize = TextAutoSize.StepBased(minFontSize = 12.sp, maxFontSize = MaterialTheme.typography.titleLarge.fontSize),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                side.visit.total?.let { total ->
                    Text(
                        total.toString(),
                        style = MaterialTheme.typography.titleLarge.tabular(),
                        color = if (side.visit.busted) colors.error else Color.Unspecified,
                        maxLines = 1,
                    )
                }
            }
            Won(side, Modifier.padding(horizontal = edge))
            Column(Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.Center) {
                OneLine(
                    side.remaining.toString(),
                    t.scoreXl.copy(fontSize = 92.sp, lineHeight = 1.em, letterSpacing = (-0.03).em),
                    min = 32.sp,
                    // On a narrow card the digits' own side bearings reach into the edge, so that three
                    // of them still get 72 sp.
                    Modifier.weight(1f, fill = false).fillMaxWidth()
                        .padding(start = if (narrow) edge - 4.dp else edge, end = if (narrow) edge - 8.dp else edge),
                )
                // Always there, so the score stays where it is when a route appears.
                Box(Modifier.height(28.dp).padding(horizontal = edge)) { side.route?.let { RoutePill(it) } }
            }
            Row(Modifier.padding(horizontal = edge), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (i in 0..2) {
                    DartSlot(
                        side.visit.darts.getOrNull(i),
                        side.visit.finished,
                        MaterialTheme.typography.labelLarge,
                        Modifier.weight(1f).height(48.dp),
                        emptyOutline = LocalContentColor.current.copy(alpha = 0.4f),
                    )
                }
            }
        }
    }
}

/** A card in the colour that marks the Side to throw. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CardSurface(side: SideCard, modifier: Modifier, content: @Composable () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val container by animateColorAsState(
        if (side.active) colors.primaryContainer else colors.surfaceContainer,
        MaterialTheme.motionScheme.defaultEffectsSpec(),
    )
    Surface(
        shape = RoundedCornerShape(tokens.radiusLg),
        color = container,
        contentColor = if (side.active) colors.onPrimaryContainer else colors.onSurfaceVariant,
        modifier = modifier,
        content = content,
    )
}

/** "Legs 1", or "Sets 1 · Legs 0". */
@Composable
private fun Won(side: SideCard, modifier: Modifier = Modifier) = Text(
    side.setsWon?.let { stringResource(Res.string.sets_and_legs_won, it, side.legsWon) } ?: stringResource(Res.string.legs_won, side.legsWon),
    style = MaterialTheme.typography.bodySmall.tabular(),
    maxLines = 1,
    overflow = TextOverflow.Ellipsis,
    modifier = modifier,
)

/** The Checkout route, such as "T20 T20 Bullseye". */
@Composable
private fun RoutePill(
    route: List<Dart>,
    modifier: Modifier = Modifier,
    vertical: Dp = 4.dp,
    style: TextStyle = MaterialTheme.typography.labelLarge,
) {
    val colors = MaterialTheme.colorScheme
    Surface(shape = RoundedCornerShape(50), color = colors.onPrimaryContainer, contentColor = colors.primaryContainer, modifier = modifier) {
        OneLine(
            route.map { it.text() }.joinToString("  "),
            style.tabular(),
            min = 8.sp,
            Modifier.padding(horizontal = 8.dp, vertical = vertical),
            TextAlign.Center,
        )
    }
}

/** [text] on one line, in [style] or as much smaller as the width asks for, down to [min]. */
@Composable
internal fun OneLine(text: String, style: TextStyle, min: TextUnit, modifier: Modifier = Modifier, align: TextAlign? = null) = Text(
    text,
    style = style,
    autoSize = TextAutoSize.StepBased(minFontSize = min, maxFontSize = style.fontSize, stepSize = 0.5.sp),
    maxLines = 1,
    softWrap = false,
    textAlign = align,
    modifier = modifier,
)

/** Under the scores in portrait: the Dart slots, the Visit's total and Undo. */
@Composable
internal fun VisitRowView(visit: VisitRow, canUndo: Boolean, onUndo: () -> Unit) {
    val t = tokens
    val colors = MaterialTheme.colorScheme
    Row(Modifier.height(VISIT_ROW.dp), horizontalArrangement = Arrangement.spacedBy(t.space2), verticalAlignment = Alignment.CenterVertically) {
        for (i in 0..2) {
            DartSlot(
                visit.darts.getOrNull(i),
                visit.finished,
                MaterialTheme.typography.titleLarge,
                Modifier.weight(1f).height(VISIT_ROW.dp),
                emptyOutline = colors.outlineVariant,
            )
        }
        Text(
            visit.total?.toString() ?: "",
            style = MaterialTheme.typography.titleLarge.tabular(),
            color = if (visit.busted) colors.error else colors.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(48.dp),
        )
        UndoButton(canUndo, onUndo)
    }
}

/** The round Undo button. */
@Composable
internal fun UndoButton(enabled: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    FilledTonalIconButton(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        modifier = modifier.size(UNDO_BUTTON.dp),
        colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = colors.secondaryContainer,
            contentColor = colors.onSecondaryContainer,
        ),
    ) {
        Icon(painterResource(Res.drawable.ic_undo), contentDescription = stringResource(Res.string.undo))
    }
}

/** One Dart of a Visit, dimmed once the Visit is [finished]; without a Dart a dashed outline. */
@Composable
private fun DartSlot(dart: Dart?, finished: Boolean, style: TextStyle, modifier: Modifier, emptyOutline: Color) {
    val colors = MaterialTheme.colorScheme
    val radius = tokens.radiusSm
    if (dart == null) {
        Box(
            modifier.drawBehind {
                drawRoundRect(
                    emptyOutline,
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
        modifier = modifier,
    ) {
        Box(contentAlignment = Alignment.Center) {
            OneLine(dart.text(), style.tabular(), min = 6.sp, Modifier.padding(horizontal = 3.dp), TextAlign.Center)
        }
    }
}
