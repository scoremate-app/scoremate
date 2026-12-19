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

    private companion object {
        const val INPUT = "input_method"
    }
}
