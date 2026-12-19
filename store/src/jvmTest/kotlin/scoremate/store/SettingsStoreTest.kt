package scoremate.store

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import scoremate.core.InputMethod
import scoremate.store.db.ScoreMateDatabase
import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/** match-storage spec, "The input method is remembered". */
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
}
