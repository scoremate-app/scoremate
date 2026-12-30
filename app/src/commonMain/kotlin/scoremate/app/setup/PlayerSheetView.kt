package scoremate.app.setup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import scoremate.app.resources.Res
import scoremate.app.resources.ic_add
import scoremate.app.resources.ic_check
import scoremate.app.resources.ic_person
import scoremate.app.resources.ic_search
import scoremate.app.resources.name_hint
import scoremate.app.resources.name_too_long
import scoremate.app.resources.play_as_guest
import scoremate.app.resources.play_as_guest_named
import scoremate.app.resources.use_as_new_profile
import scoremate.app.theme.avatar
import scoremate.app.theme.avatarOnChosenOption
import scoremate.app.theme.chosenOption
import scoremate.app.theme.sheetOption
import scoremate.app.theme.tokens
import scoremate.store.Profile

/** The sheet for picking one Side's Player (artboard "Neues Match · Spieler wählen"). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerSheetView(
    sheet: PlayerSheet,
    title: String,
    onQuery: (String) -> Unit,
    onProfile: (Profile) -> Unit,
    onNewProfile: () -> Unit,
    onGuest: () -> Unit,
    onDismiss: () -> Unit,
) {
    val t = tokens
    val colors = MaterialTheme.colorScheme
    // Too low for the list and the keyboard together, such as a phone in landscape (design 10): the
    // sheet opens without the keyboard, and everything in it scrolls together.
    val low = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.height.toDp() } < LOW_WINDOW.dp
    // Otherwise the name field has the focus at once, so typing can start right away.
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { if (!low) focus.requestFocus() }
    val scroll = rememberScrollState()
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        // Only fully open or hidden: the name field and the list need the room.
        sheetState = rememberBottomSheetState(SheetValue.Hidden, setOf(SheetValue.Hidden, SheetValue.Expanded)),
        containerColor = colors.sheetOption.container,
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .fillMaxHeight(if (low) 1f else 0.85f)
                .imePadding()
                .then(if (low) Modifier.verticalScroll(scroll) else Modifier)
                .padding(start = t.space4, end = t.space4, bottom = t.space4),
            verticalArrangement = Arrangement.spacedBy(t.space4),
        ) {
            Text(title, style = MaterialTheme.typography.titleLarge)
            TextField(
                value = sheet.query,
                onValueChange = onQuery,
                placeholder = { Text(stringResource(Res.string.name_hint)) },
                leadingIcon = { Icon(painterResource(Res.drawable.ic_search), contentDescription = null) },
                singleLine = true,
                isError = sheet.tooLong,
                supportingText = if (sheet.tooLong) {
                    { Text(stringResource(Res.string.name_too_long)) }
                } else {
                    null
                },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                shape = RoundedCornerShape(50),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = colors.surfaceContainerHighest,
                    unfocusedContainerColor = colors.surfaceContainerHighest,
                    errorContainerColor = colors.surfaceContainerHighest,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    errorIndicatorColor = Color.Transparent,
                ),
                textStyle = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.fillMaxWidth().focusRequester(focus),
            )
            if (low) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    sheet.newProfileName?.let { NewProfileRow(it, onNewProfile) }
                    sheet.profiles.forEach { ProfileRow(it, sheet.chosenProfileId, onProfile) }
                }
            } else {
                LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    sheet.newProfileName?.let { item(key = "new") { NewProfileRow(it, onNewProfile) } }
                    items(sheet.profiles, key = { it.id }) { ProfileRow(it, sheet.chosenProfileId, onProfile) }
                }
            }
            Button(
                onClick = onGuest,
                enabled = !sheet.tooLong,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = colors.secondaryContainer, contentColor = colors.onSecondaryContainer),
            ) {
                Icon(painterResource(Res.drawable.ic_person), contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(t.space2))
                Text(
                    sheet.guestName?.let { stringResource(Res.string.play_as_guest_named, it) } ?: stringResource(Res.string.play_as_guest),
                    style = MaterialTheme.typography.titleSmall,
                )
            }
        }
    }
}

/** Windows lower than this, in dp, cannot hold the sheet's list above the keyboard. */
private const val LOW_WINDOW = 480

@Composable
private fun NewProfileRow(name: String, onClick: () -> Unit) = SheetRow(
    stringResource(Res.string.use_as_new_profile, name),
    initial = null,
    chosen = false,
    onClick = onClick,
    style = MaterialTheme.typography.bodyLarge,
)

@Composable
private fun ProfileRow(profile: Profile, chosenId: String?, onClick: (Profile) -> Unit) =
    SheetRow(profile.name, initial = profile.name, chosen = profile.id == chosenId, onClick = { onClick(profile) })

/**
 * A row of a sheet that picks a Player or a page: an avatar with [initial], or [icon] without one,
 * and a check when [chosen]. The Stats sheet uses it too, so both mark the choice the same way.
 */
@Composable
internal fun SheetRow(
    label: String,
    initial: String?,
    chosen: Boolean,
    onClick: () -> Unit,
    style: TextStyle = MaterialTheme.typography.titleLarge,
    icon: DrawableResource = Res.drawable.ic_add,
) {
    val t = tokens
    val colors = MaterialTheme.colorScheme
    val role = if (chosen) colors.chosenOption else colors.sheetOption
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(t.radiusMd),
        color = role.container,
        contentColor = role.content,
        modifier = Modifier.fillMaxWidth().height(56.dp),
    ) {
        Row(Modifier.padding(horizontal = t.space3), verticalAlignment = Alignment.CenterVertically) {
            if (initial != null) {
                Avatar(initial, if (chosen) colors.avatarOnChosenOption else colors.avatar)
            } else {
                Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(40.dp).padding(8.dp))
            }
            Spacer(Modifier.width(t.space3))
            Text(label, style = style, modifier = Modifier.weight(1f))
            if (chosen) Icon(painterResource(Res.drawable.ic_check), contentDescription = null, modifier = Modifier.size(20.dp))
        }
    }
}
