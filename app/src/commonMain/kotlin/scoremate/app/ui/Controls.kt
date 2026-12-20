package scoremate.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import scoremate.app.resources.Res
import scoremate.app.resources.back
import scoremate.app.resources.ic_arrow_back
import scoremate.app.resources.ic_check
import scoremate.app.theme.chipOption
import scoremate.app.theme.chosenOption
import scoremate.app.theme.groupOption
import scoremate.app.theme.tabular
import scoremate.app.theme.tokens

/** A 48 dp choice chip as on the Setup artboard: outlined, or filled with a check when chosen. */
@Composable
fun ChoiceChip(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier, square: Boolean = false) {
    val colors = MaterialTheme.colorScheme
    val role = if (selected) colors.chosenOption else colors.chipOption
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = role.container,
        contentColor = role.content,
        border = if (selected) null else BorderStroke(1.dp, colors.outlineVariant),
        modifier = modifier.height(48.dp).widthIn(min = 48.dp).semantics { this.selected = selected; this.role = Role.Checkbox },
    ) {
        Row(
            Modifier.padding(horizontal = if (square) 0.dp else 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (selected && !square) {
                Icon(painterResource(Res.drawable.ic_check), contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
            }
            Text(label, style = MaterialTheme.typography.labelLarge.tabular())
        }
    }
}

/** A connected group with exactly one option chosen, as the In, Out and Starter groups on the Setup. */
@Composable
fun <T> ConnectedGroup(options: List<Pair<T, String>>, selected: T, onSelect: (T) -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(tokens.space1)) {
        for ((value, label) in options) {
            val on = value == selected
            val role = if (on) colors.chosenOption else colors.groupOption
            Surface(
                onClick = { onSelect(value) },
                shape = if (on) RoundedCornerShape(50) else RoundedCornerShape(tokens.radiusMd),
                color = role.container,
                contentColor = role.content,
                modifier = Modifier.weight(1f).height(48.dp).semantics { this.selected = on; this.role = Role.RadioButton },
            ) {
                Box(contentAlignment = Alignment.Center) {
                    OneLine(label, MaterialTheme.typography.labelLarge, min = 8.sp, Modifier.padding(horizontal = tokens.space1), TextAlign.Center)
                }
            }
        }
    }
}

/** [text] on one line, in [style] or as much smaller as the width asks for, down to [min]. */
@Composable
fun OneLine(text: String, style: TextStyle, min: TextUnit, modifier: Modifier = Modifier, align: TextAlign? = null) = Text(
    text,
    style = style,
    autoSize = TextAutoSize.StepBased(minFontSize = min, maxFontSize = style.fontSize, stepSize = 0.5.sp),
    maxLines = 1,
    softWrap = false,
    textAlign = align,
    modifier = modifier,
)

/** The top of every screen that is opened from Play: the back arrow and the [title]. */
@Composable
fun ScreenHeader(title: String, onBack: () -> Unit) = ScreenHeader(onBack) { modifier ->
    OneLine(title, MaterialTheme.typography.headlineLarge, min = 16.sp, modifier)
}

@Composable
fun ScreenHeader(onBack: () -> Unit, title: @Composable (Modifier) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        // As in the artboards: the 48 dp back button reaches 12 dp into the margin.
        IconButton(onClick = onBack, modifier = Modifier.offset(x = (-12).dp)) {
            Icon(painterResource(Res.drawable.ic_arrow_back), contentDescription = stringResource(Res.string.back))
        }
        title(Modifier.offset(x = (-12).dp + tokens.space2))
    }
}

/** A quiet row that leads somewhere, with an optional [caption] under its [label]. */
@Composable
fun LinkRow(label: String, icon: DrawableResource, onClick: () -> Unit, caption: String? = null) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).heightIn(min = if (caption == null) 56.dp else 64.dp),
        horizontalArrangement = Arrangement.spacedBy(tokens.space3),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyLarge)
            caption?.let { Text(it, style = MaterialTheme.typography.bodySmall.tabular(), color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
        Icon(painterResource(icon), contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(24.dp))
    }
}

/** The small label above a group of choices or rows. */
@Composable
fun SectionLabel(text: String) =
    Text(text, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)

/** One column, centred and no wider than 560 dp, for the screens that stay a single column in landscape. */
@Composable
fun CentredColumn(modifier: Modifier, verticalArrangement: Arrangement.Vertical, content: @Composable ColumnScope.() -> Unit) {
    Box(modifier, contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 560.dp).fillMaxWidth(), verticalArrangement = verticalArrangement, content = content)
    }
}

/** Takes the place of the board or the Keypad in a window without room for it. */
@Composable
fun NoRoomNotice(text: String, modifier: Modifier = Modifier) = Text(
    text,
    style = MaterialTheme.typography.bodyLarge,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
    textAlign = TextAlign.Center,
    // Clear of the ⋯ button in the corner.
    modifier = modifier.padding(horizontal = 56.dp),
)
