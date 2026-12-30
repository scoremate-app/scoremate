package scoremate.app

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import java.time.ZoneId
import java.util.Properties
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import scoremate.app.board.BoardLayout
import scoremate.core.ApplyResult
import scoremate.core.Board
import scoremate.core.Dart
import scoremate.core.InRule
import scoremate.core.InputMethod
import scoremate.core.Intent
import scoremate.core.OutRule
import scoremate.core.Ring
import scoremate.store.Format
import scoremate.store.NewMatch
import scoremate.store.PlayerChoice
import scoremate.store.StartOutcome
import scoremate.store.StarterFoundBy
import scoremate.store.db.ScoreMateDatabase

/**
 * The app's graph on an in-memory database, for view-model tests on the JVM. Everything runs on
 * one unconfined test dispatcher, so each call has finished when it returns. Call [close] at the end.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class TestApp(
    /** The side index every draw gives. */
    drawnSide: Int = 0,
    /** Every read and write of the database waits for [finishSaving]. */
    slow: Boolean = false,
    /** The time zone the days of the Stats page are counted in. */
    zone: ZoneId = ZoneId.of("Europe/Berlin"),
) : AutoCloseable {
    private val dispatcher = UnconfinedTestDispatcher()
    private val io = if (slow) StandardTestDispatcher(dispatcher.scheduler) else dispatcher

    init {
        Dispatchers.setMain(dispatcher)
    }

    val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY, Properties().apply { put("foreign_keys", "true") })
        .also { ScoreMateDatabase.Schema.create(it) }

    var now = 1_000L

    /** What the build lists as the app's libraries; `null` for a list that cannot be read. */
    var libraryReport: String? = "[]"

    val graph = AppGraph(
        driver,
        clock = { now++ },
        random = FixedRandom(drawnSide),
        io = io,
        version = "1.2.3",
        libraryReport = { libraryReport ?: error("no report") },
        dayOf = { calendarDayIn(it, zone) },
    )

    /** Lets everything that waits for the database happen, when it is slow. */
    fun finishSaving() = dispatcher.scheduler.advanceUntilIdle()

    /**
     * Starts a Match between two Players (new Profiles, or existing ones by name; `null` for an
     * unnamed Guest, a name after `guest:` for a named one) and returns its id.
     */
    fun start(
        first: String? = "Paul",
        second: String? = "Max",
        format: Format = Format.DEFAULT,
        starter: Int = 0,
        by: StarterFoundBy = StarterFoundBy.Draw,
    ): String {
        val players = listOf(first, second).map { name ->
            when {
                name == null -> PlayerChoice.Guest(null)
                name.startsWith(GUEST) -> PlayerChoice.Guest(name.removePrefix(GUEST))
                else -> graph.profiles.sameNameAs(name)?.let { PlayerChoice.Existing(it.id, it.name) } ?: PlayerChoice.NewProfile(name)
            }
        }
        val outcome = graph.matches.start(NewMatch(players, format, starter, by), now++)
        return (outcome as StartOutcome.Started).match.id
    }

    /** Enters [darts] into Match [id] straight through the store, as the Match screen would. */
    fun play(id: String, vararg darts: Dart) {
        for (dart in darts) {
            val match = graph.matches.load(id)!!.match
            val intent = Intent.ThrowDart(dart, InputMethod.Keypad, null, now++)
            val next = (match.apply(intent) as ApplyResult.Accepted).match
            graph.matches.append(id, intent, next.state.phase)
        }
    }

    /** Applies [intent] (stamped now) to Match [id] and saves it, as the Match screen would. */
    fun send(id: String, intent: (at: Long) -> Intent) {
        val match = graph.matches.load(id)!!.match
        val stamped = intent(now++)
        val next = (match.apply(stamped) as ApplyResult.Accepted).match
        graph.matches.append(id, stamped, next.state.phase)
    }

    /** Confirms the winning Checkout of Match [id]. */
    fun confirm(id: String) = send(id) { Intent.ConfirmCheckout(it) }

    /** Abandons Match [id]. */
    fun abandon(id: String) = send(id) { Intent.Abandon(it) }

    override fun close() {
        driver.close()
        Dispatchers.resetMain()
    }

    /** A Random whose every draw is [value]. */
    private class FixedRandom(private val value: Int) : Random() {
        override fun nextBits(bitCount: Int): Int = value
        override fun nextInt(until: Int): Int = value
    }

    companion object {
        /** Marks a named Guest in [start]. */
        const val GUEST = "guest:"

        val SHORT = Format(101, 1, null, InRule.Straight, OutRule.Double)
        val SHORT_FIRST_TO_3 = Format(101, 3, null, InRule.Straight, OutRule.Double)

        private val layout = BoardLayout(184.0, 27.0)

        /** A tap in the middle of the drawn area of [dart], as the board would give it. */
        fun tapOn(dart: Dart): BoardLayout.Tap {
            val e = layout.edges
            val (r, index) = when {
                dart == Dart.BULLSEYE -> 0.0 to 0
                dart == Dart.SINGLE_BULL -> (e[0] + e[1]) / 2 to 0
                dart.isMiss -> e[6] to 0
                else -> {
                    val band = when (dart.ring) {
                        Ring.Treble -> e[2] to e[3]
                        Ring.Double -> e[4] to e[5]
                        Ring.Single -> e[3] to e[4]
                    }
                    (band.first + band.second) / 2 to Board.SEGMENT_ORDER.indexOf(dart.segment)
                }
            }
            val angle = (90.0 - 18.0 * index) * Math.PI / 180
            val tap = layout.tap(r * cos(angle), -r * sin(angle))
            check(tap.dart == dart) { "aimed at $dart, got ${tap.dart}" }
            return tap
        }
    }
}
