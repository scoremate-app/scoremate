package scoremate.store

import app.cash.sqldelight.db.SqlDriver
import scoremate.core.ApplyResult
import scoremate.core.BoardPosition
import scoremate.core.Dart
import scoremate.core.InRule
import scoremate.core.InputMethod
import scoremate.core.Intent
import scoremate.core.OutRule
import kotlin.test.assertIs
import kotlin.test.fail

/** A store on a fresh in-memory database, with readable ids. */
class StoreFixture(val driver: SqlDriver = inMemoryDriver()) {
    private var ids = 0
    val db = scoreMateDatabase(driver)
    val profiles = ProfileStore(db)
    val matches = MatchStore(db) { "id${++ids}" }

    fun start(
        players: List<PlayerChoice> = named("Paul", "Max"),
        format: Format = Format.DEFAULT,
        starterIndex: Int = 0,
        by: StarterFoundBy = StarterFoundBy.Draw,
        now: Long = 1000,
    ): StoredMatch = assertIs<StartOutcome.Started>(matches.start(NewMatch(players, format, starterIndex, by), now)).match

    /** Players by name: an existing Profile with that name, otherwise a new one. */
    fun named(vararg names: String): List<PlayerChoice> = names.map { name ->
        profiles.sameNameAs(name)?.let { PlayerChoice.Existing(it.id, it.name) } ?: PlayerChoice.NewProfile(name)
    }

    /** Applies [intents] through the core and appends each accepted one, as the app does. */
    fun play(stored: StoredMatch, vararg intents: Intent): StoredMatch {
        var match = stored.match
        for (intent in intents) {
            match = when (val result = match.apply(intent)) {
                is ApplyResult.Accepted -> result.match
                is ApplyResult.Rejected -> fail("$intent rejected: ${result.reason}")
            }
            matches.append(stored.id, intent, match.state.phase)
        }
        return matches.load(stored.id)!!
    }
}

fun keypad(dart: Dart, at: Long) = Intent.ThrowDart(dart, InputMethod.Keypad, null, at)

fun board(dart: Dart, x: Int, y: Int, at: Long) = Intent.ThrowDart(dart, InputMethod.Board, BoardPosition(x, y), at)

/** 101, one Leg, Straight In, Double Out: a short Match to finish quickly. */
val SHORT = Format(101, 1, null, InRule.Straight, OutRule.Double)

/** The Darts that win [SHORT] for the starting Side: T20 S1 M, opponent M M M, then S20 D10. */
fun winShort(at: Long): Array<Intent> = listOf(
    Dart.treble(20), Dart.single(1), Dart.MISS, Dart.MISS, Dart.MISS, Dart.MISS, Dart.single(20), Dart.double(10),
).mapIndexed { i, d -> keypad(d, at + i) }.toTypedArray()
