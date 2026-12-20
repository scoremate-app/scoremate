package scoremate.store

/** The colour of the whole app. */
enum class ColorTheme { Indigo, Green, Amber, Slate }

/** Dark, light, or whichever the phone is. */
enum class Brightness { System, Dark, Light }

/** How the app looks on this device (match-storage spec, "The look is remembered"). */
data class Look(val color: ColorTheme, val brightness: Brightness) {
    companion object {
        /** Until something is chosen. */
        val DEFAULT = Look(ColorTheme.Indigo, Brightness.Dark)
    }
}
