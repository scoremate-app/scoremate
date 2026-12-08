package scoremate.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DartTest {
    @Test
    fun treble20() {
        assertEquals(60, t(20).points)
        assertTrue(t(20).countsAsTreble)
        assertFalse(t(20).countsAsDouble)
    }

    @Test
    fun bullseyeCountsAsDouble() {
        assertEquals(50, Dart.BULLSEYE.points)
        assertTrue(Dart.BULLSEYE.countsAsDouble)
        assertTrue(InRule.Double.isMetBy(Dart.BULLSEYE))
        assertTrue(OutRule.Double.isMetBy(Dart.BULLSEYE))
    }

    @Test
    fun singleBullCountsAsSingle() {
        assertEquals(25, Dart.SINGLE_BULL.points)
        assertFalse(Dart.SINGLE_BULL.countsAsDouble)
        assertFalse(Dart.SINGLE_BULL.countsAsTreble)
    }

    @Test
    fun missIsWorthNothingAndMeetsNoRule() {
        assertEquals(0, miss.points)
        assertFalse(InRule.Straight.isMetBy(miss))
        assertFalse(OutRule.Straight.isMetBy(miss))
    }

    @Test
    fun everyRealDartIsValid() {
        for (n in 1..20) for (ring in Ring.entries) assertNull(Dart(n, ring).rejection)
        assertNull(miss.rejection)
        assertNull(Dart.SINGLE_BULL.rejection)
        assertNull(Dart.BULLSEYE.rejection)
    }

    @Test
    fun trebleBullDoesNotExist() {
        assertEquals(RejectionReason.InvalidDart, Dart(25, Ring.Treble).rejection)
    }

    @Test
    fun otherImpossibleDartsAreInvalid() {
        for (dart in listOf(Dart(21, Ring.Single), Dart(-1, Ring.Single), Dart(0, Ring.Double), Dart(24, Ring.Single))) {
            assertEquals(RejectionReason.InvalidDart, dart.rejection, "$dart")
        }
    }

    @Test
    fun invalidDartIsRejectedByTheMatch() {
        assertEquals(RejectionReason.InvalidDart, start().rejectionOf(Intent.ThrowDart(Dart(25, Ring.Treble))))
    }
}
