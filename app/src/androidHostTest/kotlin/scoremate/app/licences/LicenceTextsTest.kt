package scoremate.app.licences

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.fail

/** licences spec, "Licence texts are in the app" and "Fonts have a licence text". */
class LicenceTextsTest {
    private val resources = File(System.getProperty("scoremate.composeResources") ?: fail("the build passes scoremate.composeResources"))
    private val repository = File(System.getProperty("scoremate.repository") ?: fail("the build passes scoremate.repository"))

    private fun textOf(entry: OwnEntry) = File(resources, licenceTextPath(entry.textId))

    @Test
    fun everyFontHasAnEntryAndAText() {
        val fonts = File(resources, "font").listFiles().orEmpty().filter { it.isFile }.map { it.name }.sorted()
        assertTrue(fonts.isNotEmpty(), "no fonts found in $resources")
        val problems = fonts.mapNotNull { font ->
            val entry = OWN_ENTRIES.find { font in it.fonts }
            when {
                entry == null -> "font/$font has no entry in OWN_ENTRIES"
                !textOf(entry).isFile -> "font/$font has no licence text: ${licenceTextPath(entry.textId)} is missing"
                else -> null
            }
        }
        assertTrue(problems.isEmpty(), problems.joinToString("\n"))
        assertEquals(fonts, OWN_ENTRIES.flatMap { it.fonts }.sorted(), "an entry names a font that is not there")
    }

    @Test
    fun everyEntryHasAText() {
        for (entry in OWN_ENTRIES) assertTrue(textOf(entry).let { it.isFile && it.length() > 0 }, "${entry.name}: no text ${entry.textId}")
    }

    @Test
    fun theFontsTextCarriesItsCopyrightLine() {
        val text = textOf(OWN_ENTRIES.single { "google_sans_flex.ttf" in it.fonts }).readText()
        assertTrue(text.startsWith("Copyright 2015 The Google Sans Flex Authors"), text.lineSequence().first())
    }

    @Test
    fun theGplTextIsTheRepositorysLicence() {
        val shown = File(resources, licenceTextPath("GPL-3.0-or-later"))
        assertTrue(shown.readBytes().contentEquals(File(repository, "LICENSE").readBytes()), "$shown differs from LICENSE")
    }

    @Test
    fun paragraphsKeepEveryWordOfEveryText() {
        val texts = File(resources, "files/licences").listFiles().orEmpty()
        assertTrue(texts.size >= 3)
        for (file in texts) {
            val paragraphs = licenceParagraphs(file.readText())
            fun words(text: String) = text.split(Regex("""\s+""")).filter { it.isNotEmpty() }
            assertEquals(words(file.readText()), paragraphs.flatMap(::words), file.name)
            assertTrue(paragraphs.size > 10, "${file.name}: ${paragraphs.size} paragraphs")
        }
    }

    @Test
    fun longLinesFlowAndShortOnesStay() = assertEquals(
        listOf("A TITLE\nVersion 3", "The first line of a paragraph that was broken for its length goes on.", "${"-".repeat(59)}\nEnd"),
        licenceParagraphs("   A TITLE\n   Version 3\n\n  The first line of a paragraph that was broken for its\nlength goes on.\n \n\n${"-".repeat(59)}\nEnd\n"),
    )
}
