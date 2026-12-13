package scoremate.app

import scoremate.core.Language

/**
 * The core's number language for the phone's language code: German and Spanish as such, and
 * English for every other language, like the app's texts (android-app spec, "Three languages").
 */
fun languageFor(code: String): Language = when (code.lowercase()) {
    "de" -> Language.DE
    "es" -> Language.ES
    else -> Language.EN
}
