package scoremate.store

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import scoremate.core.InputMethod
import scoremate.store.db.ScoreMateDatabase
import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/** match-storage spec, "The input method is remembered" and "The look is remembered". */
class SettingsStoreTest {
    private val db = scoreMateDatabase(inMemoryDriver())
    private val settings = SettingsStore(db)

    @Test
    fun boardBeforeTheFirstSwitch() = assertEquals(InputMethod.Board, settings.inputMethod())

    @Test
    fun theLastChoiceWins() {
        settings.setInputMethod(InputMethod.Keypad)
        assertEquals(InputMethod.Keypad, settings.inputMethod())
        assertEquals("keypad", db.settingsQueries.valueOf("input_method").executeAsOne())
        settings.setInputMethod(InputMethod.Board)
        assertEquals(InputMethod.Board, settings.inputMethod())
    }

    @Test
    fun anUnknownValueMeansBoard() {
        for (value in listOf("voice", "camera", "")) {
            db.settingsQueries.put("input_method", value)
            assertEquals(InputMethod.Board, settings.inputMethod(), "\"$value\"")
        }
        assertFailsWith<IllegalArgumentException> { settings.setInputMethod(InputMethod.Camera) }
    }

    @Test
    fun stillThereAfterReopening() {
        val file = File(createTempDirectory("scoremate").toFile(), DATABASE_NAME)
        val first = JdbcSqliteDriver("jdbc:sqlite:${file.path}").also { ScoreMateDatabase.Schema.create(it) }
        SettingsStore(scoreMateDatabase(first)).setInputMethod(InputMethod.Keypad)
        first.close()
        val second = JdbcSqliteDriver("jdbc:sqlite:${file.path}")
        assertEquals(InputMethod.Keypad, SettingsStore(scoreMateDatabase(second)).inputMethod())
        second.close()
    }

    @Test
    fun indigoAndDarkBeforeTheFirstChoice() = assertEquals(Look(ColorTheme.Indigo, Brightness.Dark), settings.look())

    @Test
    fun theLookIsStillThereAfterReopening() {
        val file = File(createTempDirectory("scoremate").toFile(), DATABASE_NAME)
        val first = JdbcSqliteDriver("jdbc:sqlite:${file.path}").also { ScoreMateDatabase.Schema.create(it) }
        SettingsStore(scoreMateDatabase(first)).run {
            setColor(ColorTheme.Slate)
            setBrightness(Brightness.System)
        }
        first.close()
        val second = JdbcSqliteDriver("jdbc:sqlite:${file.path}")
        assertEquals(Look(ColorTheme.Slate, Brightness.System), SettingsStore(scoreMateDatabase(second)).look())
        second.close()
    }

    @Test
    fun colourAndBrightnessAreRememberedEachOnItsOwn() {
        settings.setColor(ColorTheme.Green)
        assertEquals(Look(ColorTheme.Green, Brightness.Dark), settings.look())
        assertEquals(null, db.settingsQueries.valueOf("brightness").executeAsOneOrNull())
        settings.setBrightness(Brightness.Light)
        settings.setColor(ColorTheme.Amber)
        assertEquals(Look(ColorTheme.Amber, Brightness.Light), settings.look())
    }

    @Test
    fun anUnknownColourOrBrightnessIsNoChoice() {
        settings.setColor(ColorTheme.Slate)
        settings.setBrightness(Brightness.Light)
        db.settingsQueries.put("color_theme", "purple")
        assertEquals(Look(ColorTheme.Indigo, Brightness.Light), settings.look())
        settings.setColor(ColorTheme.Slate)
        db.settingsQueries.put("brightness", "")
        assertEquals(Look(ColorTheme.Slate, Brightness.Dark), settings.look())
    }

    @Test
    fun theStoredTextsNeverChange() {
        val colours = ColorTheme.entries.associateWith { settings.setColor(it); db.settingsQueries.valueOf("color_theme").executeAsOne() }
        assertEquals(
            mapOf(ColorTheme.Indigo to "indigo", ColorTheme.Green to "green", ColorTheme.Amber to "amber", ColorTheme.Slate to "slate"),
            colours,
        )
        val brightnesses = Brightness.entries.associateWith { settings.setBrightness(it); db.settingsQueries.valueOf("brightness").executeAsOne() }
        assertEquals(mapOf(Brightness.System to "system", Brightness.Dark to "dark", Brightness.Light to "light"), brightnesses)
    }

    // --- The choice on Stats is remembered

    @Test
    fun noStatsChoiceBeforeTheFirst() = assertEquals(null, settings.statsChoice())

    @Test
    fun allMatchesAfterARestart() {
        val file = File(createTempDirectory("scoremate").toFile(), DATABASE_NAME)
        val first = JdbcSqliteDriver("jdbc:sqlite:${file.path}").also { ScoreMateDatabase.Schema.create(it) }
        SettingsStore(scoreMateDatabase(first)).setStatsChoice(StatsChoice.AllMatches)
        first.close()
        val second = JdbcSqliteDriver("jdbc:sqlite:${file.path}")
        assertEquals(StatsChoice.AllMatches, SettingsStore(scoreMateDatabase(second)).statsChoice())
        second.close()
    }

    @Test
    fun aProfileIsRemembered() {
        db.profileQueries.insert("p1", "Paul", "paul", 1)
        settings.setStatsChoice(StatsChoice.OfProfile("p1"))
        assertEquals(StatsChoice.OfProfile("p1"), settings.statsChoice())
        assertEquals("profile:p1", db.settingsQueries.valueOf("stats_choice").executeAsOne())
    }

    @Test
    fun aProfileThatNoLongerExistsIsNoChoice() {
        settings.setStatsChoice(StatsChoice.OfProfile("gone"))
        assertEquals(null, settings.statsChoice())
    }

    @Test
    fun anUnknownStatsChoiceIsNoChoice() {
        for (value in listOf("everyone", "", "profile")) {
            db.settingsQueries.put("stats_choice", value)
            assertEquals(null, settings.statsChoice(), "\"$value\"")
        }
    }

    @Test
    fun theStatsChoiceChangesNoOtherSetting() {
        settings.setInputMethod(InputMethod.Keypad)
        settings.setColor(ColorTheme.Green)
        settings.setStatsChoice(StatsChoice.AllMatches)
        assertEquals(InputMethod.Keypad, settings.inputMethod())
        assertEquals(Look(ColorTheme.Green, Brightness.Dark), settings.look())
    }
}
