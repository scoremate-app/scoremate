package scoremate.app

import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import scoremate.store.Brightness
import scoremate.store.ColorTheme
import scoremate.store.Look

/** settings spec, "A choice applies at once"; colour-themes spec, "The start shows the chosen look". */
class LookSettingsTest {
    private var app = TestApp()
    private val settings get() = app.graph.look

    @AfterTest
    fun close() = app.close()

    private fun slow() {
        app.close()
        app = TestApp(slow = true)
    }

    /** What the next start of the app would read. */
    private fun afterRestart(): Look? {
        val next = LookSettings(app.graph.settings, app.graph.io)
        next.load()
        app.finishSaving()
        return next.look.value
    }

    @Test
    fun nothingUntilTheChoiceIsRead() {
        slow()
        assertNull(settings.look.value)
        settings.load()
        assertNull(settings.look.value)
        app.finishSaving()
        assertEquals(Look(ColorTheme.Indigo, Brightness.Dark), settings.look.value)
    }

    @Test
    fun aChoiceAppliesBeforeItIsSaved() {
        slow()
        settings.load()
        app.finishSaving()
        settings.choose(ColorTheme.Green)
        assertEquals(Look(ColorTheme.Green, Brightness.Dark), settings.look.value)
        assertEquals(Look.DEFAULT, app.graph.settings.look())
        settings.choose(Brightness.Light)
        assertEquals(Look(ColorTheme.Green, Brightness.Light), settings.look.value)
        app.finishSaving()
        assertEquals(Look(ColorTheme.Green, Brightness.Light), afterRestart())
    }

    @Test
    fun theLastOfSeveralQuickTapsIsStored() {
        slow()
        settings.load()
        app.finishSaving()
        for (color in listOf(ColorTheme.Green, ColorTheme.Amber, ColorTheme.Slate)) settings.choose(color)
        assertEquals(ColorTheme.Slate, settings.look.value?.color)
        app.finishSaving()
        assertEquals(Look(ColorTheme.Slate, Brightness.Dark), afterRestart())
    }

    @Test
    fun aChoiceThatCannotBeSavedHoldsUntilTheAppEnds() {
        settings.load()
        settings.choose(ColorTheme.Amber)
        app.driver.execute(null, "CREATE TRIGGER full BEFORE INSERT ON settings BEGIN SELECT RAISE(FAIL, 'disk full'); END", 0)
        settings.choose(ColorTheme.Green)
        settings.choose(Brightness.Light)
        assertEquals(Look(ColorTheme.Green, Brightness.Light), settings.look.value)
        assertEquals(Look(ColorTheme.Amber, Brightness.Dark), afterRestart())
        // A failure does not stop later choices from being saved.
        app.driver.execute(null, "DROP TRIGGER full", 0)
        settings.choose(ColorTheme.Slate)
        assertEquals(Look(ColorTheme.Slate, Brightness.Dark), afterRestart())
    }

    @Test
    fun aChoiceThatCannotBeReadIsTheDefault() {
        app.driver.execute(null, "DROP TABLE settings", 0)
        settings.load()
        assertEquals(Look.DEFAULT, settings.look.value)
    }

    @Test
    fun readingAgainKeepsTheChoice() {
        settings.load()
        app.driver.execute(null, "CREATE TRIGGER full BEFORE INSERT ON settings BEGIN SELECT RAISE(FAIL, 'disk full'); END", 0)
        settings.choose(ColorTheme.Green)
        settings.load() // as when the activity is created again
        assertEquals(ColorTheme.Green, settings.look.value?.color)
    }
}
