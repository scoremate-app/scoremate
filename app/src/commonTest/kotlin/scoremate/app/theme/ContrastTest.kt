package scoremate.app.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertTrue
import scoremate.app.board.DIMMED
import scoremate.store.ColorTheme

/**
 * colour-themes spec, "Contrast limits", in all eight variants. Each check is a line of the table in
 * the proposal of settings-and-colours, and takes its colours from the roles that the components use.
 */
class ContrastTest {
    private class Check(val what: String, val color: Color, val on: Color, val limit: Double) {
        val contrast = contrast(color, on)
    }

    private val board = BoardColors()

    private fun checks(c: ColorScheme, theme: ColorTheme): List<Check> = buildList {
        fun text(what: String, color: Color, on: Color) = add(Check(what, color, on, TEXT))
        fun text(what: String, role: RoleColors) = text(what, role.content, role.container)
        fun seen(what: String, color: Color, on: Color) = add(Check(what, color, on, SEEN))

        // Every text colour on the background it is made for.
        text("on-primary", c.onPrimary, c.primary)
        text("on-primary-container", c.onPrimaryContainer, c.primaryContainer)
        text("on-secondary", c.onSecondary, c.secondary)
        text("on-secondary-container", c.onSecondaryContainer, c.secondaryContainer)
        text("on-tertiary", c.onTertiary, c.tertiary)
        text("on-tertiary-container", c.onTertiaryContainer, c.tertiaryContainer)
        text("on-error", c.onError, c.error)
        text("on-error-container", c.onErrorContainer, c.errorContainer)
        text("on-background", c.onBackground, c.background)
        text("snackbar", c.inverseOnSurface, c.inverseSurface)
        val surfaces = listOf(
            c.surface, c.surfaceContainerLowest, c.surfaceContainerLow, c.surfaceContainer, c.surfaceContainerHigh, c.surfaceContainerHighest,
        )
        for (surface in surfaces) {
            text("on-surface", c.onSurface, surface)
            text("on-surface-variant", c.onSurfaceVariant, surface)
        }
        // "Fertig" on the summary, and the text buttons of the dialogs.
        for (surface in listOf(c.surface, c.surfaceContainerHighest)) text("text button", c.primary, surface)
        // A busted Visit's total in portrait and on a landscape card, and a name that is too long.
        for (surface in listOf(c.surface, c.surfaceContainer, c.surfaceContainerLow)) text("error text", c.error, surface)

        val dot = dartDotFor(theme)
        seen("dot on black", dot, board.black)
        seen("dimmed dot on black", dot.copy(alpha = DIMMED).compositeOver(board.black), board.black)
        for (field in listOf(board.cream, board.red, board.green)) seen("ring of a dot", board.black, field)

        seen("Starten on its card", c.invertedButton.container, c.primaryContainer)
        text("text on Starten", c.invertedButton)

        seen("chosen option beside another", c.chosenOption.container, c.groupOption.container)
        seen("chosen chip on the page", c.chosenOption.container, c.chipOption.container)
        seen("chosen Profile on the sheet", c.chosenOption.container, c.sheetOption.container)
        seen("avatar on the chosen Profile's row", c.avatarOnChosenOption.container, c.chosenOption.container)
        seen("chosen ring key beside another", c.chosenRingKey.container, c.ringKey.container)
        text("text on a chosen option", c.chosenOption)
        text("letter of the chosen Profile's avatar", c.avatarOnChosenOption)
        text("text on the chosen ring key", c.chosenRingKey)
        text("text on another ring key", c.ringKey)
        for (option in listOf(c.groupOption, c.chipOption, c.sheetOption)) text("text on an option that is not chosen", option)
        for (avatar in listOf(c.avatar, c.highlightedAvatar)) text("letter of an avatar", avatar)
    }

    @Test
    fun everyVariantKeepsTheLimits() {
        val failures = ColorTheme.entries.flatMap { theme ->
            listOf(true, false).flatMap { dark ->
                checks(colorSchemeFor(theme, dark), theme).filter { it.contrast < it.limit }.map {
                    "$theme ${if (dark) "dark" else "light"}, ${it.what}: ${it.color.hex()} on ${it.on.hex()} " +
                        "has ${(it.contrast * 100).toInt() / 100.0}:1, needs ${it.limit}:1"
                }
            }
        }
        assertTrue(failures.isEmpty(), failures.joinToString("\n", prefix = "\n"))
    }

    private companion object {
        const val TEXT = 4.5
        const val SEEN = 3.0

        /** The contrast of two opaque colours as WCAG 2 defines it, from 1 to 21. */
        fun contrast(a: Color, b: Color): Double {
            val (first, second) = a.luminance().toDouble() to b.luminance().toDouble()
            return (max(first, second) + 0.05) / (min(first, second) + 0.05)
        }

        fun Color.hex() = "#" + listOf(red, green, blue).joinToString("") { (it * 255).roundToInt().toString(16).padStart(2, '0') }
    }
}
