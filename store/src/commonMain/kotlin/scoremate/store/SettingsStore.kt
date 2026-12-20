package scoremate.store

import scoremate.core.InputMethod
import scoremate.store.db.ScoreMateDatabase

/** The settings of this device, as keys and fixed strings. They apply to every Match on it. */
class SettingsStore(private val db: ScoreMateDatabase) {
    private val queries get() = db.settingsQueries

    /** Board or Keypad input, whichever was chosen last; Board before the first choice. */
    fun inputMethod(): InputMethod =
        if (queries.valueOf(INPUT).executeAsOneOrNull() == Codec.input(InputMethod.Keypad)) InputMethod.Keypad else InputMethod.Board

    /** Remembers [method], Board or Keypad input. Throws if the write fails; then nothing changes. */
    fun setInputMethod(method: InputMethod) {
        require(method == InputMethod.Board || method == InputMethod.Keypad) { "not an input a player can choose: $method" }
        queries.put(INPUT, Codec.input(method))
    }

    /** The colour and the brightness chosen last, each on its own; the default for one without a choice the app knows. */
    fun look(): Look = Look(
        color = queries.valueOf(COLOR).executeAsOneOrNull()?.let(Codec::color) ?: Look.DEFAULT.color,
        brightness = queries.valueOf(BRIGHTNESS).executeAsOneOrNull()?.let(Codec::brightness) ?: Look.DEFAULT.brightness,
    )

    /** Remembers [color]. Throws if the write fails; then nothing changes. */
    fun setColor(color: ColorTheme) {
        queries.put(COLOR, Codec.color(color))
    }

    /** Remembers [brightness]. Throws if the write fails; then nothing changes. */
    fun setBrightness(brightness: Brightness) {
        queries.put(BRIGHTNESS, Codec.brightness(brightness))
    }

    private companion object {
        const val INPUT = "input_method"
        const val COLOR = "color_theme"
        const val BRIGHTNESS = "brightness"
    }
}
