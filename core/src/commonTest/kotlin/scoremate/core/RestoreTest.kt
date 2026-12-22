package scoremate.core

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals

/** [Match.restore] gives exactly what applying the same intents one by one gives. */
class RestoreTest {
    @Test
    fun everyGoldenCaseIsRestored() {
        for (case in GOLDEN_CASES) {
            val match = goldenMatch(case)
            assertEquals(RestoreResult.Restored(match), Match.restore(match.setup, match.intents), case.lines().first())
        }
    }

    @Test
    fun refusedLikeApply() {
        val finished = start(setup(startScore = 101, legsToWin = 1)).darts(t(20), s(1), miss, miss, miss, miss, s(20), d(10)).play(confirm)
        assertEquals(RestoreResult.Rejected(9, RejectionReason.MatchFinished), Match.restore(finished.setup, finished.intents + keypad(s(1))))
        assertEquals(RestoreResult.Rejected(0, RejectionReason.NothingToUndo), Match.restore(setup(), listOf(undo)))
        assertEquals(RestoreResult.Rejected(0, RejectionReason.NothingToConfirm), Match.restore(setup(), listOf(confirm)))
        assertEquals(RestoreResult.Rejected(1, RejectionReason.MatchAbandoned), Match.restore(setup(), listOf(abandon, keypad(s(1)))))
        assertEquals(RestoreResult.Rejected(0, RejectionReason.PositionMismatch), Match.restore(setup(), listOf(board(s(20), 0, 1030))))
        val awaiting = finished.intents.dropLast(1)
        assertEquals(RestoreResult.Rejected(8, RejectionReason.AwaitingConfirmation), Match.restore(finished.setup, awaiting + keypad(s(1))))
        assertEquals(RestoreResult.SetupRejected(listOf(RejectionReason.InvalidStartScore)), Match.restore(setup(startScore = 500), emptyList()))
    }

    @Test
    fun randomIntentsGiveTheSameAsApply() {
        val random = Random(22)
        val darts = listOf(t(20), s(20), d(20), s(1), s(5), d(10), d(5), d(1), s(2), Dart.BULLSEYE, Dart.SINGLE_BULL, miss, t(19), Dart(25, Ring.Treble))
        val phases = mutableListOf<Phase>()
        repeat(400) { round ->
            val setup = setup(
                startScore = listOf(101, 201, 301)[random.nextInt(3)],
                legsToWin = 1 + random.nextInt(2),
                setsToWin = if (random.nextInt(4) == 0) 2 else null,
                inRule = InRule.entries[random.nextInt(3)],
                outRule = OutRule.entries[random.nextInt(3)],
            )
            var match = start(setup)
            val intents = mutableListOf<Intent>()
            var expected: RestoreResult? = null
            for (i in 0 until 1 + random.nextInt(120)) {
                val roll = random.nextInt(100)
                val intent = when {
                    roll < 80 -> keypad(darts[random.nextInt(darts.size)], i.toLong())
                    roll < 85 -> board(t(20), 0, 1030, i.toLong())
                    roll < 92 -> Intent.Undo(i.toLong())
                    roll < 99 -> Intent.ConfirmCheckout(i.toLong())
                    else -> Intent.Abandon(i.toLong())
                }
                intents += intent
                when (val result = match.apply(intent)) {
                    is ApplyResult.Accepted -> match = result.match
                    is ApplyResult.Rejected -> {
                        // Mostly the refused intent is dropped, as the app never saves it, so the Match goes on;
                        // sometimes it stays as the last saved intent, which restore must refuse the same way.
                        if (random.nextInt(8) == 0) {
                            expected = RestoreResult.Rejected(intents.lastIndex, result.reason)
                            break
                        }
                        intents.removeAt(intents.lastIndex)
                    }
                }
            }
            phases += match.state.phase
            assertEquals(expected ?: RestoreResult.Restored(match), Match.restore(setup, intents), "round $round")
        }
        // The rounds reach every phase, so every rule of restore is exercised.
        assertEquals(Phase.entries.toSet(), phases.toSet())
    }
}
