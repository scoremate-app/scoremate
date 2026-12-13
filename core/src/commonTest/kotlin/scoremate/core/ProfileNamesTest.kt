package scoremate.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull

/**
 * The profile-names spec. These run on every target, so they are also the check that every
 * platform tidies, checks and compares names alike ("The same answer on every platform").
 */
class ProfileNamesTest {
    private fun same(a: String, b: String) = ProfileNames.key(a) == ProfileNames.key(b)

    @Test
    fun extraSpaces() {
        assertEquals("Ana María", ProfileNames.tidy("  Ana   María "))
        assertEquals("Ana María", ProfileNames.tidy("\tAna\n María"))
    }

    @Test
    fun onlySpaces() {
        assertEquals(NameRejection.Empty, ProfileNames.check("   ", emptyList()))
    }

    @Test
    fun tooLong() {
        assertEquals(NameRejection.TooLong, ProfileNames.check("a".repeat(25), emptyList()))
        assertNull(ProfileNames.check("a".repeat(24), emptyList()))
    }

    @Test
    fun accentsCountOnce() {
        val name = "Jürgen Íñigo Ñandú Zoë A" // 24 code points
        assertEquals(24, name.length)
        assertNull(ProfileNames.check(name, emptyList()))
        // A character outside the Basic Multilingual Plane is one code point but two Chars.
        assertNull(ProfileNames.check("a".repeat(23) + "𝐀", emptyList()))
        assertEquals(NameRejection.TooLong, ProfileNames.check("a".repeat(24) + "𝐀", emptyList()))
    }

    @Test
    fun differentCase() {
        assertEquals(true, same("Paul", "PAUL"))
    }

    @Test
    fun umlautsAndEnye() {
        assertEquals(true, same("Jürgen", "JÜRGEN"))
        assertEquals(true, same("Íñigo", "ÍÑIGO"))
        assertEquals("jürgen", ProfileNames.key("JÜRGEN"))
        assertEquals("íñigo", ProfileNames.key("ÍÑIGO"))
    }

    @Test
    fun accentsMatter() {
        assertEquals(false, same("Jose", "José"))
    }

    @Test
    fun sharpSIsNotFolded() {
        assertEquals(false, same("Straße", "STRASSE"))
        assertNotEquals(ProfileNames.key("ß"), ProfileNames.key("ss"))
    }

    @Test
    fun spacesAreTidiedFirst() {
        assertEquals(true, same("ana maría", " Ana  María"))
    }

    @Test
    fun takenInAnotherCase() {
        assertEquals(NameRejection.Taken, ProfileNames.check("max", listOf("Max")))
        assertNull(ProfileNames.check("Maxi", listOf("Max")))
    }
}
