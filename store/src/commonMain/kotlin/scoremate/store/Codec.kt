package scoremate.store

import scoremate.core.InRule
import scoremate.core.InputMethod
import scoremate.core.OutRule
import scoremate.core.Phase
import scoremate.core.Ring

/**
 * Fixed strings for every enum the store keeps. Renaming a Kotlin constant must never change
 * stored data, so these never use Enum.name.
 */
internal object Codec {
    fun inRule(rule: InRule) = when (rule) {
        InRule.Straight -> "straight"
        InRule.Double -> "double"
        InRule.Master -> "master"
    }

    fun inRule(text: String) = InRule.entries.single { inRule(it) == text }

    fun outRule(rule: OutRule) = when (rule) {
        OutRule.Straight -> "straight"
        OutRule.Double -> "double"
        OutRule.Master -> "master"
    }

    fun outRule(text: String) = OutRule.entries.single { outRule(it) == text }

    fun phase(phase: Phase) = when (phase) {
        Phase.InProgress -> "in_progress"
        Phase.AwaitingConfirmation -> "awaiting_confirmation"
        Phase.Finished -> "finished"
        Phase.Abandoned -> "abandoned"
    }

    fun ring(ring: Ring) = when (ring) {
        Ring.Single -> "single"
        Ring.Double -> "double"
        Ring.Treble -> "treble"
    }

    fun ring(text: String) = Ring.entries.single { ring(it) == text }

    fun input(input: InputMethod) = when (input) {
        InputMethod.Board -> "board"
        InputMethod.Keypad -> "keypad"
        InputMethod.Camera -> "camera"
    }

    fun input(text: String) = InputMethod.entries.single { input(it) == text }

    fun starterFoundBy(by: StarterFoundBy) = when (by) {
        StarterFoundBy.Draw -> "draw"
        StarterFoundBy.BullOff -> "bull_off"
        StarterFoundBy.Rematch -> "rematch"
    }

    fun starterFoundBy(text: String) = StarterFoundBy.entries.single { starterFoundBy(it) == text }

    fun color(color: ColorTheme) = when (color) {
        ColorTheme.Indigo -> "indigo"
        ColorTheme.Green -> "green"
        ColorTheme.Amber -> "amber"
        ColorTheme.Slate -> "slate"
    }

    /** `null` for a text this version does not know, as after a restored backup of a later version. */
    fun color(text: String) = ColorTheme.entries.find { color(it) == text }

    fun brightness(brightness: Brightness) = when (brightness) {
        Brightness.System -> "system"
        Brightness.Dark -> "dark"
        Brightness.Light -> "light"
    }

    /** `null` for a text this version does not know. */
    fun brightness(text: String) = Brightness.entries.find { brightness(it) == text }
}
