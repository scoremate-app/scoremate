package scoremate.app.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import scoremate.store.ColorTheme

/**
 * The roles that this app adds to Material's (settings-and-colours, design 5). Components take them
 * from here, and the contrast test checks the same ones in all eight variants.
 */
@Immutable
data class RoleColors(val container: Color, val content: Color)

/** The chosen one in chips, connected groups and the player sheet. */
val ColorScheme.chosenOption get() = RoleColors(secondary, onSecondary)

/** The avatar in the chosen Profile's row: the row's two colours the other way round. */
val ColorScheme.avatarOnChosenOption get() = RoleColors(onSecondary, secondary)

/** Player 1's avatar on the Setup, on a plain row. */
val ColorScheme.highlightedAvatar get() = RoleColors(primaryContainer, onPrimaryContainer)

/** Every other avatar. */
val ColorScheme.avatar get() = RoleColors(surfaceContainerHighest, onSurfaceVariant)

/** An option of a connected group that is not chosen. */
val ColorScheme.groupOption get() = RoleColors(surfaceContainerHigh, onSurface)

/** A chip that is not chosen: the page, with an outline. */
val ColorScheme.chipOption get() = RoleColors(surface, onSurface)

/** A row of the player sheet that is not chosen: the sheet itself. */
val ColorScheme.sheetOption get() = RoleColors(surfaceContainerLow, onSurface)

/** The chosen one of Single, Double and Treble: keys that are pressed all the time, not a setting. */
val ColorScheme.chosenRingKey get() = RoleColors(primary, onPrimary)

/** The other two ring keys. */
val ColorScheme.ringKey get() = RoleColors(secondaryContainer, onSecondaryContainer)

/** "Starten" and the Checkout route on a card in `primary-container`: the card's colours the other way round. */
val ColorScheme.invertedButton get() = RoleColors(onPrimaryContainer, primaryContainer)

/** A Dart's dot on the board: the light tone of the colour, also when the app is light (board-input spec). */
fun dartDotFor(theme: ColorTheme): Color = colorSchemeFor(theme, dark = true).primary
