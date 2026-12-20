package scoremate.app.licences

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import scoremate.app.TestApp

/** licences spec, "The Licences page": the libraries under each licence, by group. */
class LibraryReportTest {
    private fun module(group: String, artifact: String, vararg licences: Pair<String, String>) = """
        {"groupId": "$group", "artifactId": "$artifact", "version": "1.0", "name": "A name", "spdxLicenses": [${
        licences.joinToString { (id, name) -> """{"identifier": "$id", "name": "$name", "url": "https://example.org"}""" }
    }], "scm": {"url": "https://example.org"}, "added": {"later": [1, 2]}}"""

    private val apache = "Apache-2.0" to "Apache License 2.0"
    private val mit = "MIT" to "MIT License"

    private val sample = listOf(
        module("org.b", "one", mit),
        module("org.b", "two", apache),
        module("org.a", "one", apache),
        module("org.b", "three", apache),
        module("org.c", "both", mit, apache),
    ).joinToString(prefix = "[", postfix = "]")

    @Test
    fun modulesAreCountedAndGroupedUnderTheirLicence() = assertEquals(
        listOf(
            LibraryLicence("Apache-2.0", "Apache License 2.0", modules = 4, groups = listOf("org.a", "org.b", "org.c")),
            LibraryLicence("MIT", "MIT License", modules = 2, groups = listOf("org.b", "org.c")),
        ),
        readLibraryReport(sample),
    )

    @Test
    fun anythingElseIsNoReport() {
        for (text in listOf("", "{", "{}", """[{"artifactId": "a"}]""")) assertFails(text) { readLibraryReport(text) }
    }

    @Test
    fun thePageShowsTheList() = TestApp().use { app ->
        app.libraryReport = sample
        assertEquals(listOf(4, 2), LicencesViewModel(app.graph).libraries.value.map { it.modules })
    }

    @Test
    fun withoutAListThePageOpensWithoutLibraries() = TestApp().use { app ->
        for (unreadable in listOf(null, "not a report")) {
            app.libraryReport = unreadable
            assertEquals(emptyList(), LicencesViewModel(app.graph).libraries.value)
        }
    }
}
