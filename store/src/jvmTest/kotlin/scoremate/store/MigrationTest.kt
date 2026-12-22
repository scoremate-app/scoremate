package scoremate.store

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import scoremate.core.BoardPosition
import scoremate.core.Dart
import scoremate.core.FinishedVisit
import scoremate.core.InRule
import scoremate.core.InputMethod
import scoremate.core.Intent
import scoremate.core.OutRule
import scoremate.core.Phase
import scoremate.core.ProfileFigures
import scoremate.store.db.ScoreMateDatabase
import java.io.File
import java.sql.DriverManager
import java.util.Properties
import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.fail

/**
 * match-storage spec, "Saved data survives app updates": a database as a released version left it is
 * migrated to the current schema, with nothing lost. The build's own check compares only the schemas.
 *
 * `version-N.sql` holds what the app really wrote with schema version N and is never regenerated. The
 * expected values are written out here, so that a change of the store or of the core shows up too.
 */
class MigrationTest {
    private val paul = "1b6d9ae5-8bd1-4396-ab7f-56707ef3843b"
    private val max = "0cdc5452-b615-4e3f-9615-18b6b2f7aa4d"
    private val udo = "4d2f1d61-7d44-46e8-9ef5-ed989c1d4c91"
    private val finished = "b41e6da4-5f8c-41e5-aae3-5e2672a8ca44"
    private val open = "fd3d5bce-8870-4761-bfb6-954571048fc7"

    // --- Version 1, as release 0.2.0 wrote it

    @Test
    fun everyRowOfVersion1IsUnchanged() {
        val file = databaseOfVersion(1)
        val tables = listOf("profiles", "matches", "match_sides", "intents")
        val before = tables.associateWith { rowsOf(file, it) }
        assertEquals(listOf(2, 2, 4, 26), before.values.map { it.size })
        migrate(file, from = 1)
        for (table in tables) assertEquals(before[table], rowsOf(file, table, columns = before[table]!!.first().keys), table)
    }

    @Test
    fun profilesAndRememberedSetupOfVersion1() = withMigrated(1) { f ->
        assertEquals(listOf(Profile(paul, "Paul"), Profile(max, "Max")), f.profiles.recentFirst())
        assertEquals(
            RememberedSetup(
                players = listOf(PlayerChoice.Existing(paul, "Paul"), PlayerChoice.Guest("Onkel Udo")),
                format = Format(101, 2, null, InRule.Straight, OutRule.Double),
                starterFoundBy = StarterFoundBy.BullOff,
            ),
            f.matches.rememberedSetup(),
        )
    }

    @Test
    fun finishedMatchOfVersion1() = withMigrated(1) { f ->
        val stored = f.matches.load(finished)!!
        assertEquals(Format(101, 1, 2, InRule.Straight, OutRule.Master), stored.format)
        assertEquals(listOf(MatchPlayer("A", paul, paul, "Paul"), MatchPlayer("B", max, max, "Max")), stored.players)
        assertEquals("B", stored.setup.starter)
        assertEquals(StarterFoundBy.Draw, stored.starterFoundBy)
        assertEquals(1797588000000, stored.startedAt)
        assertEquals(1797588071953, stored.lastPlayedAt)
        val state = stored.match.state
        assertEquals(Phase.Finished, state.phase)
        assertEquals("A", state.winner)
        assertEquals(listOf(2, 0), state.sides.map { it.setsWon })
        assertEquals(listOf(0, 64), state.sides.map { it.remaining })
        assertEquals(listOf(202L to 6L, 62L to 6L), state.players.map { it.pointsScored to it.dartsCounted })
        assertEquals(
            listOf(
                Dart.single(20), Dart.single(5), Dart.MISS,
                Dart.treble(17), Dart.BULLSEYE,
                Dart.treble(20), Dart.single(1), Dart.SINGLE_BULL,
                Dart.single(19), Dart.double(3), Dart.single(12),
                Dart.treble(5),
            ),
            stored.match.effectiveDarts,
        )
        // With the mis-tap, its Undo and the confirmation.
        assertEquals(15, stored.match.intents.size)
        assertEquals(BoardPosition(-17, -7), stored.match.effectiveThrows[4].position)
    }

    @Test
    fun finishedMatchOfVersion1CountsForItsProfile() = withMigrated(1) { f ->
        // Saved by 0.2.0 and migrated to schema 2, which 0.3.1 still uses (profile-statistics, "Matches from earlier versions").
        val found = f.matches.finishedMatchesOf(paul).single()
        assertEquals(finished, found.stored.id)
        assertEquals(paul, found.playerId)
        val figures = ProfileFigures.of(listOf(found.played))
        assertEquals(1, figures.matchesPlayed)
        assertEquals(1, figures.matchesWon)
        assertEquals(2, figures.legsWon)
        assertEquals(202L to 6L, figures.pointsScored to figures.dartsCounted)
        // Master Out: the Bullseye at 50, the Single Bull at 40 and T5 at 15 are attempts; two are Checkouts.
        assertEquals(2 to 3, figures.checkouts to figures.checkoutAttempts)
        assertEquals(101, figures.highestCheckout!!.value)
        assertEquals(2, figures.bestLeg!!.value)
        assertEquals(1, figures.count100)
        assertEquals(emptyList(), figures.doubles)
        assertEquals(1797588071953, figures.progression.single().finishedAt)
        assertTrue(BoardPosition(-17, -7) in figures.heatmap.map { it.position })
        assertEquals(1, f.matches.finishedMatchesOf(max).size)
    }

    @Test
    fun openMatchOfVersion1() = withMigrated(1) { f ->
        val stored = f.matches.openMatches().single()
        assertEquals(open, stored.id)
        assertEquals(listOf(MatchPlayer("A", paul, paul, "Paul"), MatchPlayer("B", udo, null, "Onkel Udo")), stored.players)
        assertEquals(StarterFoundBy.BullOff, stored.starterFoundBy)
        assertEquals(1797588671953, stored.startedAt)
        assertEquals(1797588725835, stored.lastPlayedAt)
        assertEquals(
            listOf(
                tap(Dart.treble(20), 77, 1047, 1797588680220),
                tap(Dart.single(20), -191, 1509, 1797588685259),
                tap(Dart.single(19), -331, -1333, 1797588687032),
                tap(Dart.single(5), -261, 1220, 1797588688694),
                Intent.Undo(1797588695609),
                tap(Dart.treble(19), -403, -974, 1797588704439),
                tap(Dart.single(4), 990, 916, 1797588710377),
                tap(Dart.MISS, -393, -1933, 1797588712445),
                tap(Dart.single(1), 593, 1300, 1797588716892),
                tap(Dart.MISS, 1191, 1362, 1797588723483),
                tap(Dart.single(20), -147, 1339, 1797588725835),
            ),
            stored.match.intents,
        )
        val state = stored.match.state
        assertEquals(Phase.InProgress, state.phase)
        assertEquals("B", state.sideToThrow)
        assertEquals(listOf(2, 20), state.sides.map { it.remaining })
        assertEquals(listOf(0, 0), state.sides.map { it.legsWon })
        assertEquals(listOf(Dart.MISS, Dart.single(20)), state.currentVisit)
        assertEquals(FinishedVisit("A", paul, listOf(Dart.single(1)), points = 0, busted = true), state.lastVisit)
        assertEquals(listOf(Dart.double(10)), state.checkoutRoute)
    }

    @Test
    fun openMatchOfVersion1IsPlayedOnWithTheKeypad() {
        val file = databaseOfVersion(1)
        migrate(file, from = 1)
        val darts = listOf(
            Dart.double(10), // the third Dart of the open Visit: Leg 1 to Udo
            Dart.MISS, Dart.MISS, Dart.MISS, Dart.treble(20), Dart.single(1), Dart.double(20), // Leg 2 to Paul
            Dart.treble(20), Dart.single(1), Dart.double(20), // Leg 3 and the Match to Paul
        )
        val later = 1797600000000
        val played = withStores(file) { f ->
            val intents = darts.mapIndexed { i, dart -> keypad(dart, later + i) } + Intent.ConfirmCheckout(later + darts.size)
            f.play(f.matches.load(open)!!, *intents.toTypedArray())
        }
        withStores(file) { f -> // closed and opened again
            val stored = f.matches.load(open)!!
            assertEquals(played, stored)
            assertEquals(Phase.Finished, stored.match.state.phase)
            assertEquals("A", stored.match.state.winner)
            assertEquals(listOf(2, 1), stored.match.state.sides.map { it.legsWon })
            assertEquals(later + darts.size, stored.lastPlayedAt)
            val throws = stored.match.intents.filterIsInstance<Intent.ThrowDart>()
            assertEquals(List(10) { InputMethod.Board } + List(10) { InputMethod.Keypad }, throws.map { it.input })
            assertEquals(BoardPosition(-147, 1339), throws[9].position)
            assertTrue(throws.drop(10).all { it.position == null })
            assertEquals(emptyList(), f.matches.openMatches())
        }
    }

    @Test
    fun settingsAreEmptyAfterVersion1() = withMigrated(1) { f ->
        val settings = SettingsStore(f.db)
        assertEquals(InputMethod.Board, settings.inputMethod())
        assertEquals(Look(ColorTheme.Indigo, Brightness.Dark), settings.look())
        for (key in listOf("input_method", "color_theme", "brightness")) {
            assertEquals(null, f.db.settingsQueries.valueOf(key).executeAsOneOrNull(), key)
        }
        settings.setInputMethod(InputMethod.Keypad)
        assertEquals(InputMethod.Keypad, settings.inputMethod())
    }

    // --- Version 2, as the last build before the colours wrote it

    @Test
    fun keypadAndOpenMatchOfVersion2() = withMigrated(2) { f ->
        val settings = SettingsStore(f.db)
        assertEquals(InputMethod.Keypad, settings.inputMethod())
        assertEquals(Look(ColorTheme.Indigo, Brightness.Dark), settings.look())
        settings.setColor(ColorTheme.Green)
        assertEquals(InputMethod.Keypad, settings.inputMethod())

        val stored = f.matches.openMatches().single()
        assertEquals(listOf("Paul", "Max"), stored.players.map { it.name })
        assertEquals(Format(301, 2, null, InRule.Straight, OutRule.Double), stored.format)
        assertEquals(
            listOf(
                tap(Dart.treble(20), 0, 1017, 1797775401892),
                tap(Dart.single(18), 719, 1349, 1797775402205),
                keypad(Dart.treble(19), 1797775412622),
                keypad(Dart.treble(20), 1797775620345),
            ),
            stored.match.intents,
        )
        val state = stored.match.state
        assertEquals("A", state.sideToThrow)
        assertEquals(listOf(241, 166), state.sides.map { it.remaining })
        assertEquals(listOf(Dart.treble(20)), state.currentVisit)
    }

    private fun tap(dart: Dart, x: Int, y: Int, at: Long) = board(dart, x, y, at)

    // --- Opening old databases

    private fun withMigrated(version: Int, check: (StoreFixture) -> Unit) {
        val file = databaseOfVersion(version)
        migrate(file, from = version)
        withStores(file, check)
    }

    private fun <T> withStores(file: File, use: (StoreFixture) -> T): T {
        val driver = driverFor(file)
        return try { use(StoreFixture(driver)) } finally { driver.close() }
    }

    /** The schema kept as `N.db`, filled with what the app wrote with it. */
    private fun databaseOfVersion(version: Int): File {
        val schemas = System.getProperty("scoremate.schemas") ?: fail("the build passes scoremate.schemas")
        val file = File(createTempDirectory("scoremate").toFile(), DATABASE_NAME)
        File(schemas, "$version.db").copyTo(file)
        val script = javaClass.getResource("/version-$version.sql")?.readText() ?: fail("no data for version $version")
        connect(file) { it.createStatement().use { statement -> statement.executeUpdate(script) } }
        return file
    }

    private fun migrate(file: File, from: Int) {
        val driver = driverFor(file)
        ScoreMateDatabase.Schema.migrate(driver, from.toLong(), ScoreMateDatabase.Schema.version)
        driver.close()
    }

    private fun driverFor(file: File) =
        JdbcSqliteDriver("jdbc:sqlite:${file.path}", Properties().apply { put("foreign_keys", "true") })

    /** Every row of [table] as column to value, read without the store. */
    private fun rowsOf(file: File, table: String, columns: Set<String>? = null): List<Map<String, Any?>> = connect(file) { connection ->
        connection.createStatement().use { statement ->
            val rows = statement.executeQuery("SELECT ${columns?.joinToString() ?: "*"} FROM $table ORDER BY rowid")
            val names = (1..rows.metaData.columnCount).map { rows.metaData.getColumnName(it) }
            buildList { while (rows.next()) add(names.associateWith { rows.getObject(it) }) }
        }
    }

    private fun <T> connect(file: File, use: (java.sql.Connection) -> T): T =
        DriverManager.getConnection("jdbc:sqlite:${file.path}").use(use)
}
