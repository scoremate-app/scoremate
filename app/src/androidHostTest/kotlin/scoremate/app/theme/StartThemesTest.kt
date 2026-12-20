package scoremate.app.theme

import androidx.compose.ui.graphics.toArgb
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.fail
import org.w3c.dom.Element
import scoremate.store.Brightness
import scoremate.store.ColorTheme

/**
 * colour-themes spec, "The start shows the chosen look": `:androidApp` repeats the eight `surface`
 * colours for the start picture, and Android remembers its themes by name.
 */
class StartThemesTest {
    private val resources = File(System.getProperty("scoremate.repository") ?: fail("the build passes scoremate.repository"), "androidApp/src/main/res")

    private fun elements(file: String, tag: String): Map<String, Element> {
        val root = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(File(resources, file)).documentElement
        val found = root.getElementsByTagName(tag)
        return (0 until found.length).map { found.item(it) as Element }.associateBy { it.getAttribute("name") }
    }

    private fun item(theme: Element, name: String): String {
        val items = theme.getElementsByTagName("item")
        return (0 until items.length).map { items.item(it) as Element }.single { it.getAttribute("name") == name }.textContent
    }

    @Test
    fun theColoursAreThoseOfTheVariants() {
        val light = elements("values/start_colors.xml", "color").mapValues { it.value.textContent }
        val night = elements("values-night/start_colors.xml", "color").mapValues { it.value.textContent }
        for (theme in ColorTheme.entries) {
            val name = "start_${theme.name.lowercase()}"
            for (dark in listOf(true, false)) {
                val surface = "#%06X".format(colorSchemeFor(theme, dark).surface.toArgb() and 0xFFFFFF)
                assertEquals(surface, light["${name}_${if (dark) "dark" else "light"}"], "$theme, dark: $dark")
            }
            assertEquals("@color/${name}_light", light["${name}_system"])
            assertEquals("@color/${name}_dark", night["${name}_system"])
        }
    }

    @Test
    fun thereIsAThemeForEveryChoice() {
        // Written out, because these names must never change.
        val names = listOf(
            "Start.Indigo.System", "Start.Indigo.Dark", "Start.Indigo.Light",
            "Start.Green.System", "Start.Green.Dark", "Start.Green.Light",
            "Start.Amber.System", "Start.Amber.Dark", "Start.Amber.Light",
            "Start.Slate.System", "Start.Slate.Dark", "Start.Slate.Light",
        )
        val themes = elements("values-v31/start_themes.xml", "style") - "Start"
        assertEquals(names, themes.keys.toList())
        assertEquals(names.size, ColorTheme.entries.size * Brightness.entries.size)
        for ((name, theme) in themes) {
            val (_, color, brightness) = name.lowercase().split(".")
            assertEquals("@color/start_${color}_$brightness", item(theme, "android:windowSplashScreenBackground"), name)
            val lightBars = mapOf("system" to "@bool/start_system_is_light", "dark" to "false", "light" to "true").getValue(brightness)
            assertEquals(lightBars, item(theme, "android:windowLightStatusBar"), name)
            assertEquals(lightBars, item(theme, "android:windowLightNavigationBar"), name)
        }
    }
}
