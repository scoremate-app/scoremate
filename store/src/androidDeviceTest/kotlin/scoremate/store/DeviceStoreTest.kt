package scoremate.store

import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import scoremate.store.db.ScoreMateDatabase

/** A database file of its own on the device, opened like the app's (foreign keys on). */
fun deviceDriver(name: String): SqlDriver {
    val context = InstrumentationRegistry.getInstrumentation().targetContext
    context.deleteDatabase(name)
    return AndroidSqliteDriver(
        schema = ScoreMateDatabase.Schema,
        context = context,
        name = name,
        callback = object : AndroidSqliteDriver.Callback(ScoreMateDatabase.Schema) {
            override fun onOpen(db: SupportSQLiteDatabase) {
                db.setForeignKeyConstraintsEnabled(true)
            }
        },
    )
}

/** The store on Android's own SQLite: a Profile is saved and read back. */
@RunWith(AndroidJUnit4::class)
class DeviceStoreTest {
    @Test
    fun profileIsSavedAndReadBack() {
        val driver = deviceDriver("device-test.db")
        val profiles = ProfileStore(scoreMateDatabase(driver))
        val stored = MatchStore(scoreMateDatabase(driver)).start(
            NewMatch(listOf(PlayerChoice.NewProfile("Paul"), PlayerChoice.Guest(null)), Format.DEFAULT, 0, StarterFoundBy.Draw),
            now = 1000,
        )
        assertEquals(true, stored is StartOutcome.Started)
        assertEquals("Paul", profiles.sameNameAs("paul")?.name)
        driver.close()
    }
}
