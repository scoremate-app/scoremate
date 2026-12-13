package scoremate.app

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.test.fail
import org.w3c.dom.Element

/**
 * Every text exists in English, German and Spanish (android-app spec, "Three languages").
 * Fails, naming each key and the language it is missing in.
 */
class StringsParityTest {
    private val resources = File(
        System.getProperty("scoremate.composeResources") ?: fail("the build passes scoremate.composeResources"),
    )

    private fun keysOf(folder: String): Set<String> {
        val file = File(resources, "$folder/strings.xml")
        assertTrue(file.isFile, "missing $file")
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
        val root = document.documentElement
        return (0 until root.childNodes.length)
            .map { root.childNodes.item(it) }
            .filterIsInstance<Element>()
            .filter { it.tagName == "string" || it.tagName == "plurals" }
            .map { "${it.tagName} ${it.getAttribute("name")}" }
            .toSet()
    }

    @Test
    fun everyKeyIsInEveryLanguage() {
        val languages = mapOf("English" to "values", "German" to "values-de", "Spanish" to "values-es")
            .mapValues { keysOf(it.value) }
        val all = languages.values.flatten().toSortedSet()
        val missing = languages.flatMap { (language, keys) -> (all - keys).map { "$it is missing in $language" } }
        assertTrue(missing.isEmpty(), missing.joinToString("\n"))
    }
}
