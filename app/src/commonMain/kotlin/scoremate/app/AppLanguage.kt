package scoremate.app

import kotlinx.coroutines.flow.StateFlow
import scoremate.core.Language

/**
 * The language chosen for the app, or `null` for System (app-language spec). The platform keeps it:
 * on Android 13 and later it is Android's own per-app language, below that a file of the app
 * (app-language, design 1, 2 and 4).
 */
interface AppLanguage {
    /** The chosen language, or `null` for System; it also follows a choice made in Android's settings. */
    val chosen: StateFlow<Language?>

    /** Makes [language] the app's language at once, or the phone's for `null`. */
    fun choose(language: Language?)
}

/**
 * The core's number language for the phone's language code: German and Spanish as such, and
 * English for every other language, like the app's texts (android-app spec, "Three languages").
 */
fun languageFor(code: String): Language = when (code.lowercase()) {
    "de" -> Language.DE
    "es" -> Language.ES
    else -> Language.EN
}

/** The tag the app stores for [language]: the language alone, without a region. */
fun tagOf(language: Language): String = language.name.lowercase()

/**
 * The chosen language for a stored tag such as `de` or `de-AT`, by its language alone (app-language spec,
 * "A regional variant"). `null`, an empty tag and a language the app has no texts for count as System.
 */
fun chosenLanguageOf(tag: String?): Language? {
    val code = tag?.substringBefore('-')?.substringBefore('_')?.lowercase()
    return Language.entries.firstOrNull { tagOf(it) == code }
}

/**
 * What Android 13 and later get from the file kept on Android 8 to 12 when the phone was updated
 * (app-language, design 2): the kept language, unless Android has a language for the app already.
 * [androidTags] is Android's per-app language list as tags, empty for the system default.
 */
fun languageToHandOver(keptTag: String?, androidTags: String): Language? =
    if (androidTags.isNotBlank()) null else chosenLanguageOf(keptTag)
