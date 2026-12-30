package scoremate.app

import app.cash.sqldelight.db.SqlDriver
import kotlin.random.Random
import kotlinx.coroutines.CoroutineDispatcher
import scoremate.core.CalendarDay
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
    /** The version name of the installed app, for Settings. */
    val version: String,
    /** Reads the list of libraries that the build put into the app. Called on [io]; may throw. */
    val libraryReport: () -> String,
    /** The calendar day of an instant from [clock], in the device's time zone (stats-tab design 8). */
    val dayOf: (Long) -> CalendarDay = ::calendarDayOf,
) {
    private val database = scoreMateDatabase(driver)
    val profiles = ProfileStore(database)
    val matches = MatchStore(database)
    val settings = SettingsStore(database)
    val look = LookSettings(settings, io)
    val pendingDeletion = PendingDeletion()
}
