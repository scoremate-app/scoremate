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

/** The store on Android's own SQLite, which is 3.18 on Android 8.0 and older than the JVM's. */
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

    /** The order of match-storage, "Profiles by their last Match", also without NULLS LAST. */
    @Test
    fun profilesByTheirLastMatch() {
        val driver = deviceDriver("device-order.db")
        val db = scoreMateDatabase(driver)
        val matches = MatchStore(db)
        val profiles = ProfileStore(db)
        fun choice(name: String) = profiles.sameNameAs(name)?.let { PlayerChoice.Existing(it.id, it.name) } ?: PlayerChoice.NewProfile(name)
        val format = Format(101, 1, null, scoremate.core.InRule.Straight, scoremate.core.OutRule.Double)
        matches.start(NewMatch(listOf(choice("Paul"), choice("Max")), format, 0, StarterFoundBy.Draw), now = 100)
        val today = (matches.start(NewMatch(listOf(choice("Max"), PlayerChoice.Guest(null)), format, 0, StarterFoundBy.Draw), now = 200) as StartOutcome.Started).match
        matches.append(today.id, scoremate.core.Intent.ThrowDart(scoremate.core.Dart.single(20), scoremate.core.InputMethod.Keypad, null, 300), scoremate.core.Phase.InProgress)
        db.profileQueries.insert("bob", "bob", "bob", 50)
        db.profileQueries.insert("ana", "Ana", "ana", 900)
        assertEquals(listOf("Max", "Paul", "Ana", "bob"), profiles.byLastMatch().map { it.name })
        driver.close()
    }
}
