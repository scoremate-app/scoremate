package scoremate.app

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.fail
import org.w3c.dom.Element

/**
 * The languages Android offers for ScoreMate are exactly those the app has texts for (app-language spec,
 * "The app and Android agree"). `values` holds the English texts; every `values-<language>` folder adds one.
 */
class LocalesConfigTest {
    private val repository = File(System.getProperty("scoremate.repository") ?: fail("the build passes scoremate.repository"))
    private val resources = File(System.getProperty("scoremate.composeResources") ?: fail("the build passes scoremate.composeResources"))

    @Test
    fun androidOffersTheLanguagesOfTheTexts() {
        val texts = resources.listFiles().orEmpty()
            .filter { it.isDirectory && (it.name == "values" || it.name.startsWith("values-")) }
            .map { if (it.name == "values") "en" else it.name.removePrefix("values-") }
            .toSortedSet()
        val config = DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }.newDocumentBuilder()
            .parse(File(repository, "androidApp/src/main/res/xml/locales_config.xml")).documentElement
        val locales = config.getElementsByTagName("locale")
        val offered = (0 until locales.length)
            .map { (locales.item(it) as Element).getAttributeNS("http://schemas.android.com/apk/res/android", "name") }
            .toSortedSet()
        assertEquals(texts, offered, "androidApp/src/main/res/xml/locales_config.xml against the values-* folders of composeResources")
    }
}
