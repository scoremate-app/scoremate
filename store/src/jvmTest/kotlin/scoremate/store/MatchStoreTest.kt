package scoremate.store

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import scoremate.core.Dart
import scoremate.core.InRule
import scoremate.core.Intent
import scoremate.core.NameRejection
import scoremate.core.OutRule
import scoremate.core.Phase
import scoremate.store.db.ScoreMateDatabase
import java.io.File
import java.util.Properties
import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The match-storage spec, on the JVM with the SQLite JDBC driver. */
class MatchStoreTest {
    private val f = StoreFixture()

    // --- Every accepted intent is saved at once

    @Test
    fun killedAfterADart() {
        val file = File(createTempDirectory("scoremate").toFile(), "scoremate.db")
        fun open() = JdbcSqliteDriver("jdbc:sqlite:${file.path}", Properties().apply { put("foreign_keys", "true") })
        val first = open().also { ScoreMateDatabase.Schema.create(it) }
        val before = StoreFixture(first)
        val stored = before.start()
        before.play(stored, board(Dart.treble(20), 0, 1030, at = 2000))
        first.close() // the process ends here

        val after = StoreFixture(open())
        val resumed = after.matches.load(stored.id)!!
        assertEquals(listOf(Dart.treble(20)), resumed.match.state.currentVisit)
    }

    @Test
    fun aFailedWriteSavesNothing() {
        // No such Match: the foreign key refuses the intent, and nothing is left behind.
        assertFailsWith<Exception> { f.matches.append("missing", keypad(Dart.single(20), 1), Phase.InProgress) }
        assertEquals(0L, f.db.matchQueries.intentCount("missing").executeAsOne())
    }

    // --- A Match is rebuilt by replay

    @Test
    fun resumeMidVisit() {
        // 101: A throws T20 on the board (41 left), so the route for two Darts is shown.
        val stored = f.start(format = SHORT)
        val played = f.play(stored, board(Dart.treble(20), 0, 1030, at = 2000))
        val resumed = f.matches.load(stored.id)!!
        assertEquals(played.match, resumed.match)
        assertEquals(played.match.state, resumed.match.state)
        assertEquals("A", resumed.match.state.sideToThrow)
        assertEquals(listOf(Dart.treble(20)), resumed.match.state.currentVisit)
        assertEquals(played.match.effectiveThrows, resumed.match.effectiveThrows)
        assertEquals(played.match.state.checkoutRoute, resumed.match.state.checkoutRoute)
        assertTrue(resumed.match.state.checkoutRoute != null)
    }

    @Test
    fun undosSurvive() {
        val stored = f.start()
        val intents = listOf(
            board(Dart.treble(20), 0, 1030, at = 1),
            Intent.Undo(at = 2),
            keypad(Dart.single(20), at = 3),
            board(Dart.MISS, 2000, 0, at = 4),
            Intent.Undo(at = 5),
        )
        val played = f.play(stored, *intents.toTypedArray())
        val resumed = f.matches.load(stored.id)!!
        assertEquals(intents, resumed.match.intents)
        assertEquals(played.match.effectiveThrows, resumed.match.effectiveThrows)
        assertEquals(listOf(Dart.single(20)), resumed.match.effectiveDarts)
    }

    @Test
    fun cachedPhaseMatchesReplay() {
        val open = f.start(now = 1)
        f.play(open, keypad(Dart.single(20), at = 2))
        val won = f.start(format = SHORT, now = 3)
        f.play(won, *winShort(at = 4), Intent.ConfirmCheckout(at = 20))
        val awaiting = f.start(format = SHORT, now = 30)
        f.play(awaiting, *winShort(at = 31))
        val abandoned = f.start(now = 50)
        f.play(abandoned, board(Dart.double(20), 0, 1650, at = 51), Intent.Abandon(at = 52))

        val expected = mapOf(
            open.id to "in_progress",
            won.id to "finished",
            awaiting.id to "awaiting_confirmation",
            abandoned.id to "abandoned",
        )
        assertEquals(expected, f.matches.cachedPhases())
        for ((id, phase) in f.matches.cachedPhases()) {
            assertEquals(phase, Codec.phase(f.matches.load(id)!!.match.state.phase))
        }
    }

    // --- Profiles are kept with unique names

    @Test
    fun duplicateRefused() {
        f.start(players = listOf(PlayerChoice.NewProfile("Max"), PlayerChoice.Guest(null)))
        val outcome = f.matches.start(
            NewMatch(listOf(PlayerChoice.NewProfile("MAX"), PlayerChoice.Guest(null)), Format.DEFAULT, 0, StarterFoundBy.Draw),
            now = 2000,
        )
        assertEquals(StartOutcome.NameRejected("MAX", NameRejection.Taken), outcome)
        assertEquals(listOf("Max"), f.profiles.recentFirst().map { it.name })
        assertEquals(1, f.matches.openMatches().size)
    }

    @Test
    fun uniqueKeyRefusesEvenWithoutTheCheck() {
        f.db.profileQueries.insert("p1", "Max", "max", 1)
        assertFailsWith<Exception> { f.db.profileQueries.insert("p2", "MAX", "max", 2) }
    }

    @Test
    fun newProfileIsTidiedAndFoundIgnoringCase() {
        f.start(players = listOf(PlayerChoice.NewProfile("  Ana   María "), PlayerChoice.Guest(null)))
        assertEquals("Ana María", f.profiles.recentFirst().single().name)
        assertEquals("Ana María", f.profiles.sameNameAs("ana maría")?.name)
        assertEquals(NameRejection.Taken, f.profiles.check("ANA MARÍA"))
        assertNull(f.profiles.check("Ana"))
    }

    @Test
    fun profilesMostRecentlyPlayedFirst() {
        val first = f.start(players = listOf(PlayerChoice.NewProfile("Paul"), PlayerChoice.NewProfile("Max")), now = 100)
        val paul = first.players[0].profileId!!
        f.start(players = listOf(PlayerChoice.NewProfile("Lena"), PlayerChoice.Existing(paul, "Paul")), now = 200)
        f.play(first, keypad(Dart.single(1), at = 300)) // Paul and Max played last
        assertEquals(listOf("Max", "Paul", "Lena"), f.profiles.recentFirst().map { it.name })
    }

    // --- Guests stay with their Match

    @Test
    fun namedGuest() {
        val stored = f.start(players = listOf(PlayerChoice.NewProfile("Paul"), PlayerChoice.Guest("Onkel Udo")))
        assertEquals("Onkel Udo", f.matches.load(stored.id)!!.players[1].name)
        assertTrue(f.matches.load(stored.id)!!.players[1].isGuest)
        assertEquals(listOf("Paul"), f.profiles.recentFirst().map { it.name })
    }

    @Test
    fun unnamedGuestsHaveNoName() {
        val stored = f.start(players = listOf(PlayerChoice.Guest(null), PlayerChoice.Guest("  ")))
        assertEquals(listOf(null, null), f.matches.load(stored.id)!!.players.map { it.name })
    }

    // --- Open Matches by recency

    @Test
    fun twoOpenMatches() {
        val x = f.start(now = 100)
        val y = f.start(now = 150)
        f.play(x, keypad(Dart.single(20), at = 2000))
        f.play(y, keypad(Dart.single(20), at = 2100))
        assertEquals(listOf(y.id, x.id), f.matches.openMatches().map { it.id })
        f.play(x, keypad(Dart.single(20), at = 2200))
        assertEquals(listOf(x.id, y.id), f.matches.openMatches().map { it.id })
    }

    @Test
    fun aMatchWithoutIntentsCountsFromItsStart() {
        val older = f.start(now = 100)
        val newer = f.start(now = 200)
        assertEquals(listOf(newer.id, older.id), f.matches.openMatches().map { it.id })
    }

    @Test
    fun finishedAndAbandonedMatchesAreNotOpen() {
        val won = f.start(format = SHORT, now = 1)
        f.play(won, *winShort(at = 2), Intent.ConfirmCheckout(at = 20))
        val abandoned = f.start(now = 30)
        f.play(abandoned, Intent.Abandon(at = 31))
        val awaiting = f.start(format = SHORT, now = 40)
        f.play(awaiting, *winShort(at = 41))
        assertEquals(listOf(awaiting.id), f.matches.openMatches().map { it.id })
    }

    // --- The setup is remembered

    @Test
    fun firstMatchEver() {
        assertNull(f.matches.rememberedSetup())
        assertEquals(Format(501, 3, null, InRule.Straight, OutRule.Double), Format.DEFAULT)
    }

    @Test
    fun afterAMatch() {
        val format = Format(301, 2, null, InRule.Double, OutRule.Master)
        val stored = f.start(format = format, by = StarterFoundBy.BullOff, starterIndex = 1)
        val remembered = f.matches.rememberedSetup()!!
        assertEquals(format, remembered.format)
        assertEquals(StarterFoundBy.BullOff, remembered.starterFoundBy)
        assertEquals(
            listOf(
                PlayerChoice.Existing(stored.players[0].profileId!!, "Paul"),
                PlayerChoice.Existing(stored.players[1].profileId!!, "Max"),
            ),
            remembered.players,
        )
    }

    @Test
    fun aRematchKeepsTheRememberedWayToFindTheStarter() {
        val first = f.start(by = StarterFoundBy.BullOff, now = 1)
        f.start(
            players = first.players.map { PlayerChoice.Existing(it.profileId!!, it.name!!) },
            by = StarterFoundBy.Rematch,
            starterIndex = 1,
            now = 2,
        )
        assertEquals(StarterFoundBy.BullOff, f.matches.rememberedSetup()!!.starterFoundBy)
    }

    @Test
    fun guestsAreRememberedAsGuests() {
        f.start(players = listOf(PlayerChoice.NewProfile("Paul"), PlayerChoice.Guest("Onkel Udo")))
        assertEquals(PlayerChoice.Guest("Onkel Udo"), f.matches.rememberedSetup()!!.players[1])
    }

    @Test
    fun anInvalidSetupSavesNothing() {
        val outcome = f.matches.start(
            NewMatch(listOf(PlayerChoice.NewProfile("Paul"), PlayerChoice.Guest(null)), Format(500, 3, null, InRule.Straight, OutRule.Double), 0, StarterFoundBy.Draw),
            now = 1,
        )
        assertIs<StartOutcome.SetupRejected>(outcome)
        assertEquals(emptyList(), f.profiles.recentFirst())
        assertEquals(emptyList(), f.matches.openMatches())
    }

    // --- A Profile's finished Matches

    @Test
    fun paulsFinishedMatches() {
        val againstMax = f.play(f.start(format = SHORT, now = 100), *winShort(101), Intent.ConfirmCheckout(200))
        val paul = f.profiles.sameNameAs("Paul")!!.id
        val max = f.profiles.sameNameAs("Max")!!.id
        val againstGuest = f.start(players = f.named("Paul") + PlayerChoice.Guest("Onkel Udo"), format = SHORT, now = 300)
        f.play(againstGuest, *winShort(301), Intent.ConfirmCheckout(400))
        val withoutPaul = f.start(players = f.named("Max") + PlayerChoice.Guest(null), format = SHORT, now = 500)
        f.play(withoutPaul, *winShort(501), Intent.ConfirmCheckout(600))
        f.start(format = SHORT, now = 700) // open
        f.play(f.start(format = SHORT, now = 800), keypad(Dart.single(20), 801), Intent.Abandon(802))

        val found = f.matches.finishedMatchesOf(paul)
        assertEquals(setOf(againstMax.id, againstGuest.id), found.map { it.stored.id }.toSet())
        assertTrue(found.all { Phase.Finished == it.stored.match.state.phase })
        assertEquals(listOf(paul, paul), found.map { it.playerId })
        assertEquals(found.map { it.stored }, found.map { f.matches.load(it.stored.id) })
        assertEquals(setOf(againstMax.id, withoutPaul.id), f.matches.finishedMatchesOf(max).map { it.stored.id }.toSet())
    }

    @Test
    fun readingChangesNothing() {
        val stored = f.play(f.start(format = SHORT, now = 100), *winShort(101), Intent.ConfirmCheckout(200))
        val paul = f.profiles.sameNameAs("Paul")!!.id
        val phases = f.matches.cachedPhases()
        val before = f.matches.load(stored.id)
        repeat(2) { f.matches.finishedMatchesOf(paul) }
        assertEquals(phases, f.matches.cachedPhases())
        assertEquals(before, f.matches.load(stored.id))
        assertEquals(9L, f.db.matchQueries.intentCount(stored.id).executeAsOne())
    }

    @Test
    fun aProfileWithoutFinishedMatches() {
        f.start(format = SHORT)
        assertEquals(emptyList(), f.matches.finishedMatchesOf(f.profiles.sameNameAs("Paul")!!.id))
    }

    // --- All Matches of a Profile, every Match of the device, Profiles by their last Match

    @Test
    fun paulsMatchesInEveryPhase() {
        val abandoned = f.play(f.start(format = SHORT, now = 100), keypad(Dart.single(20), 101), Intent.Abandon(102))
        val finished = f.play(f.start(format = SHORT, now = 300), *winShort(301), Intent.ConfirmCheckout(400))
        val withoutPaul = f.play(f.start(players = f.named("Max") + PlayerChoice.Guest(null), format = SHORT, now = 450), *winShort(451), Intent.ConfirmCheckout(460))
        val open = f.play(f.start(format = SHORT, now = 500), keypad(Dart.single(20), 600))
        val paul = f.profiles.sameNameAs("Paul")!!.id

        val found = f.matches.matchesOf(paul)
        assertEquals(listOf(open.id, finished.id, abandoned.id), found.map { it.stored.id })
        assertEquals(listOf(paul, paul, paul), found.map { it.playerId })
        assertEquals(found.map { it.stored }, found.map { f.matches.load(it.stored.id) })
        assertEquals(listOf(Phase.InProgress, Phase.Finished, Phase.Abandoned), found.map { it.stored.match.state.phase })
        assertTrue(withoutPaul.id !in found.map { it.stored.id })
    }

    @Test
    fun everyMatchOfTheDevice() {
        val paulAndMax = f.play(f.start(format = SHORT, now = 100), *winShort(101), Intent.ConfirmCheckout(200))
        val guests = f.play(
            f.start(players = listOf(PlayerChoice.Guest(null), PlayerChoice.Guest(null)), format = SHORT, now = 300),
            *winShort(301), Intent.ConfirmCheckout(400),
        )
        val open = f.start(format = SHORT, now = 350)
        val all = f.matches.allMatches()
        assertEquals(listOf(guests.id, open.id, paulAndMax.id), all.map { it.id })
        assertEquals(all, all.map { f.matches.load(it.id) })
        assertEquals(listOf(null, null), all.first().players.map { it.profileId })
    }

    @Test
    fun readingEveryMatchChangesNothing() {
        val stored = f.play(f.start(format = SHORT, now = 100), *winShort(101), Intent.ConfirmCheckout(200))
        val paul = f.profiles.sameNameAs("Paul")!!.id
        val phases = f.matches.cachedPhases()
        val version = f.matches.version.value
        repeat(2) { f.matches.matchesOf(paul); f.matches.allMatches() }
        assertEquals(phases, f.matches.cachedPhases())
        assertEquals(version, f.matches.version.value)
        assertEquals(9L, f.db.matchQueries.intentCount(stored.id).executeAsOne())
    }

    @Test
    fun profilesByTheirLastMatch() {
        f.start(players = f.named("Paul", "Max"), format = SHORT, now = 100) // yesterday
        f.play(f.start(players = f.named("Max") + PlayerChoice.Guest(null), format = SHORT, now = 200), keypad(Dart.single(20), 300)) // today
        // Profiles without a Match left, as after deleting it; by name ignoring case.
        f.db.profileQueries.insert("bob", "bob", "bob", 50)
        f.db.profileQueries.insert("ana", "Ana", "ana", 900)
        assertEquals(listOf("Max", "Paul", "Ana", "bob"), f.profiles.byLastMatch().map { it.name })
    }

    @Test
    fun theVersionRisesWithEveryWrite() {
        val v0 = f.matches.version.value
        val stored = f.start(format = SHORT, now = 100)
        val v1 = f.matches.version.value
        f.play(stored, keypad(Dart.single(20), 101))
        val v2 = f.matches.version.value
        assertTrue(v0 < v1 && v1 < v2, "versions $v0, $v1, $v2")
    }

    // --- Deleting a Match

    @Test
    fun deletedMatch() {
        val stored = f.play(f.start(format = SHORT, now = 100), *winShort(101), Intent.ConfirmCheckout(200))
        val paul = f.profiles.sameNameAs("Paul")!!.id
        val max = f.profiles.sameNameAs("Max")!!.id
        val version = f.matches.version.value

        assertTrue(f.matches.delete(stored.id))
        assertNull(f.matches.load(stored.id))
        assertEquals(emptyList(), f.matches.allMatches())
        assertEquals(emptyList(), f.matches.matchesOf(paul))
        assertEquals(emptyList(), f.matches.matchesOf(max))
        assertEquals(0L, f.db.matchQueries.intentCount(stored.id).executeAsOne())
        assertEquals(emptyList(), f.db.matchQueries.sidesOf(stored.id).executeAsList())
        assertEquals(setOf("Paul", "Max"), f.profiles.byLastMatch().map { it.name }.toSet())
        assertTrue(f.matches.version.value > version)
    }

    @Test
    fun anAbandonedMatchCanBeDeleted() {
        val stored = f.play(f.start(format = SHORT, now = 100), keypad(Dart.single(20), 101), Intent.Abandon(102))
        assertTrue(f.matches.delete(stored.id))
        assertNull(f.matches.load(stored.id))
    }

    @Test
    fun openMatchRefused() {
        val stored = f.play(f.start(format = SHORT, now = 100), keypad(Dart.single(20), 101))
        val version = f.matches.version.value
        assertEquals(false, f.matches.delete(stored.id))
        assertEquals(stored, f.matches.load(stored.id))
        assertEquals(version, f.matches.version.value)
    }

    @Test
    fun awaitingConfirmationIsOpenToo() {
        val stored = f.play(f.start(format = SHORT, now = 100), *winShort(101))
        assertEquals(Phase.AwaitingConfirmation, stored.match.state.phase)
        assertEquals(false, f.matches.delete(stored.id))
        assertEquals(stored, f.matches.load(stored.id))
    }

    @Test
    fun deletingAMissingMatchDoesNothing() {
        assertEquals(false, f.matches.delete("missing"))
    }

    @Test
    fun aFailedDeleteDeletesNothing() {
        val stored = f.play(f.start(format = SHORT, now = 100), *winShort(101), Intent.ConfirmCheckout(200))
        // The last of the three deletes fails, so the first two must be rolled back with it.
        f.driver.execute(null, "CREATE TRIGGER refuse BEFORE DELETE ON matches BEGIN SELECT RAISE(ABORT, 'refused'); END", 0)
        assertFailsWith<Exception> { f.matches.delete(stored.id) }
        assertEquals(stored, f.matches.load(stored.id))
        assertEquals(9L, f.db.matchQueries.intentCount(stored.id).executeAsOne())
    }

    @Test
    fun deletingTheLastMatchRemembersTheOneBefore() {
        f.start(format = SHORT, now = 100)
        val newest = f.play(
            f.start(players = f.named("Paul") + PlayerChoice.Guest("Onkel Udo"), format = Format.DEFAULT, by = StarterFoundBy.BullOff, now = 300),
            keypad(Dart.single(20), 301), Intent.Abandon(302),
        )
        assertEquals(Format.DEFAULT, f.matches.rememberedSetup()!!.format)
        assertTrue(f.matches.delete(newest.id))
        val remembered = f.matches.rememberedSetup()!!
        assertEquals(SHORT, remembered.format)
        assertEquals(StarterFoundBy.Draw, remembered.starterFoundBy)
        assertEquals(listOf("Paul", "Max"), remembered.players.map { (it as PlayerChoice.Existing).name })
    }
}
