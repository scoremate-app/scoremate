package scoremate.app.licences

/**
 * Something in the app that is not a library, with its licence. The build cannot find these by itself,
 * so they are the only entries kept by hand (settings-and-colours, design 9).
 */
data class OwnEntry(
    /** As the Licences page shows it, the same in every language. */
    val name: String,
    /** The licence's name, the same in every language. */
    val licence: String,
    /** The id of its text, see [licenceTextPath]. */
    val textId: String,
    /** The files in `composeResources/font/` this entry is for. A test fails for a font without an entry. */
    val fonts: List<String> = emptyList(),
)

val OWN_ENTRIES = listOf(
    OwnEntry("ScoreMate", "GNU General Public License 3.0 or later", "GPL-3.0-or-later"),
    OwnEntry("Google Sans Flex", "SIL Open Font License 1.1", "OFL-1.1-google-sans-flex", fonts = listOf("google_sans_flex.ttf")),
    OwnEntry("Material Symbols", "Apache License 2.0", "Apache-2.0"),
)

/**
 * Where the licence text [id] lies in the resources. For a licence used by libraries the id is its SPDX
 * identifier; the task `checkLicenceTexts` in `:androidApp` relies on that.
 */
fun licenceTextPath(id: String): String = "files/licences/$id.txt"

/** Where the source code is, for the link on the Licences page. */
const val SOURCE_CODE_URL = "https://github.com/scoremate-app/scoremate"
