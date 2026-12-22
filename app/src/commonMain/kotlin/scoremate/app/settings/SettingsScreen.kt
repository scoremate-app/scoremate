package scoremate.app.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import scoremate.app.resources.Res
import scoremate.app.resources.brightness
import scoremate.app.resources.brightness_dark
import scoremate.app.resources.brightness_light
import scoremate.app.resources.brightness_system
import scoremate.app.resources.colour
import scoremate.app.resources.colour_amber
import scoremate.app.resources.colour_green
import scoremate.app.resources.colour_indigo
import scoremate.app.resources.colour_slate
import scoremate.app.resources.ic_arrow_drop_down
import scoremate.app.resources.ic_check
import scoremate.app.resources.ic_chevron_right
import scoremate.app.resources.language
import scoremate.app.resources.language_system
import scoremate.app.resources.licences
import scoremate.app.resources.settings
import scoremate.app.resources.version
import scoremate.app.theme.colorSchemeFor
import scoremate.app.theme.isDark
import scoremate.app.theme.tabular
import scoremate.app.theme.tokens
import scoremate.app.ui.CentredColumn
import scoremate.app.ui.ConnectedGroup
import scoremate.app.ui.LinkRow
import scoremate.app.ui.OneLine
import scoremate.app.ui.ScreenHeader
import scoremate.app.ui.SectionLabel
import scoremate.core.Language
import scoremate.store.Brightness
import scoremate.store.ColorTheme
import scoremate.store.Look

/** Settings (settings spec; artboards "Settings"). A tap applies at once, so the screen is its own preview. */
@Composable
fun SettingsScreen(
    look: Look,
    version: String,
    onColor: (ColorTheme) -> Unit,
    onBrightness: (Brightness) -> Unit,
    language: Language?,
    onLanguage: (Language?) -> Unit,
    onLicences: () -> Unit,
    onBack: () -> Unit,
) {
    val t = tokens
    CentredColumn(
        Modifier.fillMaxSize().safeDrawingPadding().padding(start = t.space4, end = t.space4, top = t.space6),
        verticalArrangement = Arrangement.spacedBy(t.space4),
    ) {
        ScreenHeader(stringResource(Res.string.settings), onBack)
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(bottom = t.space4),
            verticalArrangement = Arrangement.spacedBy(t.space6),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(t.space2)) {
                SectionLabel(stringResource(Res.string.colour))
                Row(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(t.space2)) {
                    for (color in ColorTheme.entries) {
                        ColourOption(color, look.isDark, color == look.color, onClick = { onColor(color) }, Modifier.weight(1f))
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(t.space2)) {
                SectionLabel(stringResource(Res.string.brightness))
                ConnectedGroup(
                    listOf(
                        Brightness.System to stringResource(Res.string.brightness_system),
                        Brightness.Dark to stringResource(Res.string.brightness_dark),
                        Brightness.Light to stringResource(Res.string.brightness_light),
                    ),
                    look.brightness,
                    onBrightness,
                )
            }
            Column {
                LanguageRow(language, onLanguage)
                LinkRow(stringResource(Res.string.licences), Res.drawable.ic_chevron_right, onLicences)
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 56.dp).semantics(mergeDescendants = true) {},
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(stringResource(Res.string.version), style = MaterialTheme.typography.bodyLarge)
                    Text(version, style = MaterialTheme.typography.bodyLarge.tabular(), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

/** A circle in the colour it stands for, in the app's current brightness, with its name below. */
@Composable
private fun ColourOption(color: ColorTheme, dark: Boolean, chosen: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val t = tokens
    val colors = MaterialTheme.colorScheme
    val shown = colorSchemeFor(color, dark)
    Column(
        modifier
            // Small corners, so that they do not cut into a name that fills the width.
            .clip(RoundedCornerShape(t.radiusSm))
            .selectable(selected = chosen, role = Role.RadioButton, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(t.space2),
    ) {
        Surface(
            shape = CircleShape,
            color = Color.Transparent,
            border = if (chosen) BorderStroke(3.dp, colors.primary) else null,
            modifier = Modifier.size(68.dp),
        ) {
            // The ring and the gap between it and the colour.
            Surface(shape = CircleShape, color = shown.primaryContainer, contentColor = shown.onPrimaryContainer, modifier = Modifier.padding(7.dp)) {
                if (chosen) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(painterResource(Res.drawable.ic_check), contentDescription = null, modifier = Modifier.size(24.dp))
                    }
                }
            }
        }
        OneLine(
            stringResource(
                when (color) {
                    ColorTheme.Indigo -> Res.string.colour_indigo
                    ColorTheme.Green -> Res.string.colour_green
                    ColorTheme.Amber -> Res.string.colour_amber
                    ColorTheme.Slate -> Res.string.colour_slate
                },
            ),
            MaterialTheme.typography.labelLarge.copy(color = if (chosen) colors.onSurface else colors.onSurfaceVariant),
            min = 6.sp,
            Modifier.padding(horizontal = 2.dp),
            align = TextAlign.Center,
        )
    }
}

/**
 * The row "Sprache" with the current language, and its menu (app-language, design 6). The languages are
 * written in their own names in every language; only System is translated. `null` is System.
 */
@Composable
private fun LanguageRow(chosen: Language?, onChoose: (Language?) -> Unit) {
    val colors = MaterialTheme.colorScheme
    var open by rememberSaveable { mutableStateOf(false) }
    val system = stringResource(Res.string.language_system)
    Box {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 56.dp)
                .clickable(role = Role.DropdownList) { open = true }
                .semantics(mergeDescendants = true) {},
            horizontalArrangement = Arrangement.spacedBy(tokens.space2),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(stringResource(Res.string.language), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            Text(chosen?.let(::ownName) ?: system, style = MaterialTheme.typography.bodyLarge, color = colors.onSurfaceVariant)
            Icon(painterResource(Res.drawable.ic_arrow_drop_down), contentDescription = null, tint = colors.onSurfaceVariant, modifier = Modifier.size(24.dp))
        }
        // Anchored at the row's lower right corner, so the menu ends where the row ends.
        Box(Modifier.align(Alignment.BottomEnd)) {
            DropdownMenu(expanded = open, onDismissRequest = { open = false }, containerColor = colors.surfaceContainerHighest) {
                for (option in listOf(null) + Language.entries) {
                    val on = option == chosen
                    DropdownMenuItem(
                        text = { Text(option?.let(::ownName) ?: system) },
                        onClick = {
                            open = false
                            if (!on) onChoose(option)
                        },
                        modifier = Modifier.semantics {
                            role = Role.RadioButton
                            selected = on
                        },
                        trailingIcon = if (on) {
                            { Icon(painterResource(Res.drawable.ic_check), contentDescription = null, tint = colors.primary, modifier = Modifier.size(24.dp)) }
                        } else {
                            null
                        },
                    )
                }
            }
        }
    }
}

/** A language in its own name, the same in every language of the app. */
private fun ownName(language: Language): String = when (language) {
    Language.DE -> "Deutsch"
    Language.EN -> "English"
    Language.ES -> "Español"
}
