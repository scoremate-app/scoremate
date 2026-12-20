package scoremate.app.match

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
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
import scoremate.app.theme.invertedButton
import scoremate.app.theme.tabular
import scoremate.app.theme.tokens
import scoremate.app.ui.OneLine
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
                NameAndWon(side, Modifier.weight(1f)) { name, style ->
                    Text(name, style = style, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
                        NameAndWon(side, Modifier.weight(1f)) { name, style -> OneLine(name, style, min = 8.sp) }
                        // The line is as high as its digits, so the route still fits under them.
                        OneLine(side.remaining.toString(), t.scoreMd.copy(lineHeight = 0.85.em), min = 20.sp, Modifier.weight(if (side.setsWon == null) 1.8f else 1.2f), TextAlign.End)
                    }
                    // At a large font size the route shrinks, not the room for the score above it.
                    side.route?.let {
                        val style = MaterialTheme.typography.bodySmall
                        RoutePill(it, Modifier.fillMaxWidth().heightIn(max = 20.dp), vertical = 1.dp, style = style.copy(lineHeight = 1.33.em))
                    }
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
                LandscapeName(side.name.text(), Modifier.weight(1f))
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

/**
 * The name beside the total, on up to two lines that end only between words. It shrinks to the width, but
 * not below [SMALLEST_NAME], which does not grow with the phone's font size.
 */
@Composable
private fun LandscapeName(name: String, modifier: Modifier) {
    BoxWithConstraints(modifier) {
        val style = MaterialTheme.typography.titleLarge.copy(lineHeight = 1.4.em)
        val density = LocalDensity.current
        val measurer = rememberTextMeasurer()
        val width = constraints.maxWidth
        val fitted = remember(name, style, density, width, measurer) {
            val largest = style.fontSize.value
            val smallest = minOf(largest, with(density) { SMALLEST_NAME.toSp() }.value)
            val sizes = generateSequence(largest) { it - 0.25f }.takeWhile { it > smallest }.toList() + smallest
            fitName(name, sizes, width) { text, size -> measurer.measure(text, style.copy(fontSize = size.sp), softWrap = false, maxLines = 1).size.width }
        }
        Text(
            fitted.lines.joinToString("\n"),
            style = style.copy(fontSize = fitted.size.sp),
            // Screen readers get the name as it is, also when it is cut off.
            modifier = Modifier.clearAndSetSemantics { text = AnnotatedString(name) },
        )
    }
}

/** At this size "Maximilian" fits beside "180" on the narrowest card at the largest font size. */
private val SMALLEST_NAME = 9.dp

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

/**
 * The [name] with the Sets and Legs won below it. At a large font size the two lines can be higher than
 * their room: then both shrink by the same share, so that neither is cut off and the card keeps its
 * height (match-screen spec, "Large text fits the portrait cards").
 */
@Composable
private fun NameAndWon(side: SideCard, modifier: Modifier, name: @Composable (String, TextStyle) -> Unit) {
    BoxWithConstraints(modifier, contentAlignment = Alignment.CenterStart) {
        val nameStyle = MaterialTheme.typography.titleLarge
        val wonStyle = MaterialTheme.typography.bodySmall
        val density = LocalDensity.current
        val share = with(density) { maxHeight / (nameStyle.lineInDp(this) + wonStyle.lineInDp(this)) }
        Column {
            name(side.name.text(), nameStyle.shrunkTo(share, density))
            Won(side, style = wonStyle.shrunkTo(share, density))
        }
    }
}

/** How high a line is. The line grows with the font size, which large sizes do not scale in proportion. */
private fun TextStyle.lineInDp(density: Density): Dp = with(density) { fontSize.toDp() * (lineHeight.value / fontSize.value) }

/** This style at [share] of its size, or as it is when the share is 1 or more. */
private fun TextStyle.shrunkTo(share: Float, density: Density): TextStyle =
    if (share >= 1f) this else copy(fontSize = with(density) { (fontSize.toDp() * share).toSp() }, lineHeight = (lineHeight.value / fontSize.value).em)

/** "Legs 1", or "Sets 1 · Legs 0", in full: it shrinks to the width. */
@Composable
private fun Won(side: SideCard, modifier: Modifier = Modifier, style: TextStyle = MaterialTheme.typography.bodySmall) = OneLine(
    side.setsWon?.let { stringResource(Res.string.sets_and_legs_won, it, side.legsWon) } ?: stringResource(Res.string.legs_won, side.legsWon),
    style.tabular(),
    min = 4.sp,
    modifier,
)

/** The Checkout route, such as "T20 T20 Bullseye". */
@Composable
private fun RoutePill(
    route: List<Dart>,
    modifier: Modifier = Modifier,
    vertical: Dp = 4.dp,
    style: TextStyle = MaterialTheme.typography.labelLarge,
) {
    val role = MaterialTheme.colorScheme.invertedButton
    Surface(shape = RoundedCornerShape(50), color = role.container, contentColor = role.content, modifier = modifier) {
        OneLine(
            route.map { it.text() }.joinToString("  "),
            style.tabular(),
            min = 4.sp, // At the largest font size this is still 8 dp.
            Modifier.padding(horizontal = 8.dp, vertical = vertical),
            TextAlign.Center,
        )
    }
}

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
        // The width is fixed, so that the slots never move: at a large font size the total shrinks to it.
        OneLine(
            visit.total?.toString() ?: "",
            MaterialTheme.typography.titleLarge.tabular().copy(color = if (visit.busted) colors.error else colors.onSurface),
            min = 6.sp,
            Modifier.width(48.dp),
            TextAlign.Center,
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
            // At the largest font size 3 sp are 6 dp, which "Bullseye" needs on the narrowest landscape card.
            OneLine(dart.text(), style.tabular(), min = 3.sp, Modifier.padding(horizontal = 3.dp), TextAlign.Center)
        }
    }
}
