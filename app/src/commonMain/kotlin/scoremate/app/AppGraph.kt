package scoremate.app

import app.cash.sqldelight.db.SqlDriver
import kotlin.random.Random
import kotlinx.coroutines.CoroutineDispatcher
import scoremate.store.MatchStore
import scoremate.store.ProfileStore
import scoremate.store.SettingsStore
import scoremate.store.scoreMateDatabase

/**
 * The composition root (design 7): built once per process, with plain constructors. View models get
 * what they need from here.
 */
class AppGraph(
    driver: SqlDriver,
    /** Milliseconds since 1970-01-01 00:00 UTC, stamped on every intent. */
    val clock: () -> Long,
    /** Draws the Starter. */
    val random: Random,
    /** Where the database is read and written; never the main thread. */
    val io: CoroutineDispatcher,
) {
    private val database = scoreMateDatabase(driver)
    val profiles = ProfileStore(database)
    val matches = MatchStore(database)
    val settings = SettingsStore(database)
}
