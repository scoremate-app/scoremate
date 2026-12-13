package scoremate.core

import kotlin.test.Test
import kotlin.test.assertEquals

/** How a Dart was entered and where it landed ("x01-match" spec). */
class PositionsTest {
    // --- A Dart records how it was entered

    @Test
    fun boardInputWithAPosition() {
        val match = start().play(board(t(20), 0, 1030))
        val recorded = match.effectiveThrows.single()
        assertEquals(InputMethod.Board, recorded.input)
        assertEquals(BoardPosition(0, 1030), recorded.position)
        assertEquals(441, match.state.side("A").remaining)
    }

    @Test
    fun keypadInputWithoutAPosition() {
        assertEquals(441, start().play(keypad(t(20))).state.side("A").remaining)
    }

    @Test
    fun cameraInputWithAPosition() {
        val match = start().play(Intent.ThrowDart(t(20), InputMethod.Camera, BoardPosition(0, 1030), at = 0))
        assertEquals(InputMethod.Camera, match.effectiveThrows.single().input)
    }

    @Test
    fun boardOrCameraInputWithoutAPosition() {
        for (input in listOf(InputMethod.Board, InputMethod.Camera)) {
            assertEquals(RejectionReason.InvalidPosition, start().rejectionOf(Intent.ThrowDart(t(20), input, null, at = 0)), "$input")
        }
    }

    @Test
    fun keypadInputWithAPosition() {
        val intent = Intent.ThrowDart(t(20), InputMethod.Keypad, BoardPosition(0, 1030), at = 0)
        assertEquals(RejectionReason.InvalidPosition, start().rejectionOf(intent))
    }

    @Test
    fun positionOutOfRange() {
        assertEquals(RejectionReason.InvalidPosition, start().rejectionOf(board(miss, 0, 10001)))
        assertEquals(RejectionReason.InvalidPosition, start().rejectionOf(board(miss, Int.MIN_VALUE, 0)))
    }

    // --- A position must give its Dart

    @Test
    fun matchingPosition() {
        assertEquals(461, start().play(board(d(20), 0, 1650)).state.side("A").remaining)
    }

    @Test
    fun mismatchingPosition() {
        val match = start()
        assertEquals(ApplyResult.Rejected(RejectionReason.PositionMismatch), match.apply(board(s(20), 0, 1650)))
        assertEquals(emptyList(), match.intents)
        assertEquals(501, match.state.side("A").remaining)
    }

    @Test
    fun missBesideTheBoard() {
        val match = start().play(board(miss, 2000, 0))
        assertEquals(listOf(miss), match.effectiveDarts)
    }

    // --- Order of the checks (design 2)

    @Test
    fun invalidDartComesBeforeThePosition() {
        assertEquals(RejectionReason.InvalidDart, start().rejectionOf(Intent.ThrowDart(Dart(25, Ring.Treble), InputMethod.Board, null, at = 0)))
    }

    @Test
    fun awaitingConfirmationComesBeforeThePosition() {
        val awaiting = start(setup(startScore = 101, legsToWin = 1)).darts(t(20), s(1), miss, miss, miss, miss, s(20), d(10))
        assertEquals(RejectionReason.AwaitingConfirmation, awaiting.rejectionOf(board(s(20), 0, 1650)))
    }
}
