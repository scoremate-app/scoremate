package scoremate.app

import kotlin.test.Test
import kotlin.test.assertEquals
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
}
