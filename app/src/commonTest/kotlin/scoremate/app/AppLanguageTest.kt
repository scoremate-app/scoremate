package scoremate.app

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import scoremate.core.Language

class AppLanguageTest {
    @Test
    fun germanAndSpanishAreTheirOwn() {
        assertEquals(Language.DE, languageFor("de"))
        assertEquals(Language.ES, languageFor("es"))
    }

    @Test
    fun everyOtherLanguageIsEnglish() {
        assertEquals(Language.EN, languageFor("en"))
        assertEquals(Language.EN, languageFor("fr"))
        assertEquals(Language.EN, languageFor(""))
    }

    /** app-language spec, "A regional variant". */
    @Test
    fun aTagCountsByItsLanguage() {
        for (tag in listOf("de", "de-DE", "de-AT", "DE_ch")) assertEquals(Language.DE, chosenLanguageOf(tag), tag)
        assertEquals(Language.EN, chosenLanguageOf("en-US"))
        assertEquals(Language.ES, chosenLanguageOf("es-US"))
    }

    @Test
    fun noTagAndOtherLanguagesAreSystem() {
        for (tag in listOf(null, "", "fr", "fr-FR", "pt-BR")) assertNull(chosenLanguageOf(tag), "$tag")
    }

    @Test
    fun theStoredTagIsTheLanguageAlone() {
        assertEquals(listOf("de", "en", "es"), Language.entries.map(::tagOf))
        for (language in Language.entries) assertEquals(language, chosenLanguageOf(tagOf(language)))
    }

    /** app-language spec, "Android 8 to 12 keep the choice in the app": the hand-over to Android 13. */
    @Test
    fun theKeptLanguageGoesToAndroidOnlyWhenAndroidHasNone() {
        assertEquals(Language.DE, languageToHandOver("de", ""))
        assertNull(languageToHandOver("de", "es"))
        assertNull(languageToHandOver("de", "fr-FR"))
        assertNull(languageToHandOver(null, ""))
        assertNull(languageToHandOver(null, "es"))
    }
}
