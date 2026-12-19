package scoremate.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import scoremate.app.resources.Res
import scoremate.app.resources.ic_check
import scoremate.app.theme.tabular
import scoremate.app.theme.tokens

/** A 48 dp choice chip as on the Setup artboard: outlined, or filled with a check when chosen. */
@Composable
fun ChoiceChip(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier, square: Boolean = false) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) colors.secondaryContainer else Color.Transparent,
        contentColor = if (selected) colors.onSecondaryContainer else colors.onSurface,
        border = if (selected) null else BorderStroke(1.dp, colors.outlineVariant),
        modifier = modifier.height(48.dp).widthIn(min = 48.dp).semantics { this.selected = selected; role = Role.Checkbox },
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
            Surface(
                onClick = { onSelect(value) },
                shape = if (on) RoundedCornerShape(50) else RoundedCornerShape(tokens.radiusMd),
                color = if (on) colors.secondaryContainer else colors.surfaceContainerHigh,
                contentColor = if (on) colors.onSecondaryContainer else colors.onSurface,
                modifier = Modifier.weight(1f).height(48.dp).semantics { this.selected = on; role = Role.RadioButton },
            ) {
                Box(contentAlignment = Alignment.Center) { Text(label, style = MaterialTheme.typography.labelLarge) }
            }
        }
    }
}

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
