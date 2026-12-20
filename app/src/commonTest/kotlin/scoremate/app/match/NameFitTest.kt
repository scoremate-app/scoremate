package scoremate.app.match

import kotlin.test.Test
import kotlin.test.assertEquals

/** Every character is as wide as the size, so a width of 40 holds 4 characters at size 10 and 8 at size 5. */
class NameFitTest {
    private fun fit(name: String, width: Int) = fitName(name, listOf(10, 8, 5), width) { text, size -> text.length * size }

    @Test
    fun aNameThatFitsKeepsItsSizeAndItsLine() {
        assertEquals(FittedName(10, listOf("Max")), fit("Max", 30))
        assertEquals(FittedName(10, listOf("Anna Lena")), fit("Anna Lena", 90))
    }

    @Test
    fun aWordGetsSmallerInsteadOfBreaking() {
        assertEquals(FittedName(8, listOf("Max")), fit("Max", 29))
        assertEquals(FittedName(5, listOf("Maximilian")), fit("Maximilian", 50))
    }

    @Test
    fun wordsMayStandBelowEachOtherBeforeTheyGetSmaller() {
        assertEquals(FittedName(10, listOf("Anna", "Lena")), fit("Anna Lena", 40))
        assertEquals(FittedName(8, listOf("Anna", "Lena")), fit("Anna Lena", 39))
        assertEquals(FittedName(10, listOf("Karl-", "Heinz")), fit("Karl-Heinz", 50))
    }

    @Test
    fun neverMoreThanTwoLines() {
        assertEquals(FittedName(8, listOf("Anna Eva", "Lena")), fit("Anna Eva Lena", 64))
        assertEquals(FittedName(10, listOf("Anna", "Lena")), fit("Anna Lena", 85))
    }

    @Test
    fun aWordThatIsTooLongEvenAtTheSmallestSizeEndsInAnEllipsis() {
        assertEquals(FittedName(5, listOf("Maximil…")), fit("Maximilian", 40))
        assertEquals(FittedName(5, listOf("Maximil…", "Anna")), fit("Maximilian Anna", 40))
        assertEquals(FittedName(5, listOf("Anna", "Maximil…")), fit("Anna Maximilian", 40))
    }

    @Test
    fun wordsThatNeedAThirdLineEndInAnEllipsis() {
        assertEquals(FittedName(5, listOf("Anna", "Maria M…")), fit("Anna Maria Magda", 40))
    }

    @Test
    fun anEllipsisNeverSplitsACharacter() {
        assertEquals(FittedName(5, listOf("ab…")), fit("ab\uD83C\uDFAFcdef", 20))
    }

    @Test
    fun aNameWithoutRoomStillShowsThatItIsThere() {
        assertEquals(FittedName(5, listOf("…")), fit("Max", 1))
    }
}
