package scoremate.store

import android.os.Build
import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import scoremate.core.ApplyResult
import scoremate.core.Board
import scoremate.core.BoardPosition
import scoremate.core.Dart
import scoremate.core.InRule
import scoremate.core.InputMethod
import scoremate.core.Intent
import scoremate.core.Match
import scoremate.core.OutRule
import scoremate.core.Phase
import scoremate.core.ProfileFigures
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

/**
 * The load tests of profile-statistics, "Ready in time without a cache" (match-figures design 7), and
 * of stats-screen, "Ready in time" (stats-tab design 3): 1000 generated finished Matches are written,
 * then read five times in a row, without a warm-up. Each median must be at most 1 second.
 */
@RunWith(AndroidJUnit4::class)
class LoadTest {
    @Test
    fun profileFiguresOf1000Matches() = measure("profile figures") { store, paul ->
        val figures = ProfileFigures.of(store.finishedMatchesOf(paul).map { it.played })
        assertEquals(MATCHES, figures.matchesPlayed)
    }

    /** What Paul's page reads: all his Matches, the figures of the finished ones, and what each row needs. */
    @Test
    fun paulsPageOf1000Matches() = measure("Paul's page") { store, paul ->
        val matches = store.matchesOf(paul)
        val figures = ProfileFigures.of(matches.map { it.played })
        // Each row: the result from the state, and Paul's 3-Dart Average in that Match.
        val rows = matches.map { m -> m.stored.match.state to m.stored.match.figures.player(m.playerId).threeDartAverage }
        assertEquals(MATCHES, figures.matchesPlayed)
        assertEquals(MATCHES, rows.count { (state, average) -> state.phase == Phase.Finished && average != null })
    }

    /** What "Alle Matches" reads: every Match and its state for the result. */
    @Test
    fun allMatchesOf1000Matches() = measure("Alle Matches") { store, _ ->
        val all = store.allMatches()
        assertEquals(MATCHES, all.count { it.match.state.winner != null })
    }

    /** Writes the Matches, then runs [read] five times and checks the median against the limit. */
    private fun measure(case: String, read: (MatchStore, String) -> Unit) {
        val driver = deviceDriver("load-test.db")
        val db = scoreMateDatabase(driver)
        var ids = 0
        val store = MatchStore(db) { "m${(++ids).toString().padStart(5, '0')}" }
        val generated = MatchGenerator(Random(2026)).writeMatches(db, store, MATCHES)
        val paul = ProfileStore(db).sameNameAs("Paul")!!.id

        val times = List(RUNS) {
            val start = System.nanoTime()
            read(store, paul)
            (System.nanoTime() - start) / 1_000_000.0
        }
        val median = times.sorted()[RUNS / 2]
        val report = "$case on Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT}), ${Build.MODEL}: " +
            "$MATCHES Matches, ${generated.darts} Darts in all (${generated.paulsDarts} by Paul), " +
            "${generated.boardDarts} with a position; runs ${times.joinToString { "%.1f ms".format(it) }}; median %.1f ms".format(median)
        Log.i("LoadTest", report)
        driver.close()
        assertTrue("median over 1 second: $report", median <= LIMIT_MILLIS)
    }

    private companion object {
        const val MATCHES = 1000
        const val RUNS = 5
        const val LIMIT_MILLIS = 1000.0
    }
}

/** What was generated, for the report. */
class Generated(val darts: Int, val paulsDarts: Int, val boardDarts: Int)

/**
 * Plays Matches of 501, First to 3 Legs, Straight In, Double Out, Paul against a Guest, through the
 * core: Visits around a 3-Dart Average of 60, a Double hit with 40 % per Checkout attempt. Every
 * second Match is entered on the board, with a position for each Dart.
 */
class MatchGenerator(private val random: Random) {
    private val format = Format(501, 3, null, InRule.Straight, OutRule.Double)
    private var clock = 1_790_000_000_000L

    fun writeMatches(db: scoremate.store.db.ScoreMateDatabase, store: MatchStore, count: Int): Generated {
        var darts = 0
        var paulsDarts = 0
        var boardDarts = 0
        db.transaction {
            var paul: PlayerChoice = PlayerChoice.NewProfile("Paul")
            repeat(count) { n ->
                val started = store.start(NewMatch(listOf(paul, PlayerChoice.Guest(null)), format, n % 2, StarterFoundBy.Draw), clock++)
                val stored = (started as StartOutcome.Started).match
                paul = PlayerChoice.Existing(stored.players[0].profileId!!, "Paul")
                val onBoard = n % 2 == 0
                var match = stored.match
                while (match.state.phase != Phase.Finished) {
                    val intent = if (match.state.phase == Phase.AwaitingConfirmation) {
                        Intent.ConfirmCheckout(clock++)
                    } else {
                        val side = match.state.side(match.state.sideToThrow!!)
                        val dart = throwAt(side.remaining)
                        darts++
                        if (side.sideId == "A") paulsDarts++
                        if (onBoard) boardDarts++
                        if (onBoard) Intent.ThrowDart(dart, InputMethod.Board, positionOf(dart), clock++)
                        else Intent.ThrowDart(dart, InputMethod.Keypad, null, clock++)
                    }
                    match = (match.apply(intent) as ApplyResult.Accepted).match
                    store.append(stored.id, intent, match.state.phase)
                }
                clock += 60_000
            }
        }
        return Generated(darts, paulsDarts, boardDarts)
    }

    /** Where a Player on [remaining] aims, and where the Dart lands. */
    private fun throwAt(remaining: Int): Dart {
        val roll = random.nextInt(100)
        return when {
            OutRule.Double.isFinishableWithOneDart(remaining) -> {
                val number = if (remaining == 50) 25 else remaining / 2
                when {
                    roll < 40 -> Dart(number, scoremate.core.Ring.Double)
                    roll < 70 -> Dart(number, scoremate.core.Ring.Single)
                    else -> Dart.MISS
                }
            }
            remaining > 60 -> when {
                roll < 15 -> Dart.treble(20)
                roll < 75 -> Dart.single(20)
                roll < 88 -> Dart.single(1)
                else -> Dart.single(5)
            }
            remaining > 40 -> if (roll < 90) Dart.single(remaining - 40) else Dart.MISS
            else -> if (roll < 90) Dart.single(1) else Dart.MISS
        }
    }

    /** A spot that gives [dart] on a real board, checked against the core; Misses land beside the board. */
    private fun positionOf(dart: Dart): BoardPosition {
        val radius = when {
            dart.isMiss -> 2000.0
            dart == Dart.BULLSEYE -> 0.0
            dart == Dart.SINGLE_BULL -> 110.0
            dart.ring == scoremate.core.Ring.Treble -> 1030.0
            dart.ring == scoremate.core.Ring.Double -> 1660.0
            else -> 600.0
        }
        val index = if (dart.isMiss) random.nextInt(20) else Board.SEGMENT_ORDER.indexOf(dart.segment).coerceAtLeast(0)
        // Segment 20 is at the top and the numbers go round clockwise, 18° each.
        val angle = Math.toRadians(90.0 - 18.0 * index)
        val position = BoardPosition((radius * cos(angle)).roundToInt(), (radius * sin(angle)).roundToInt())
        check(Board.dartAt(position) == dart) { "$position does not give $dart" }
        return position
    }
}
