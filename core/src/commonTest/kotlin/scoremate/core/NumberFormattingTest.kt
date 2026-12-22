package scoremate.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class NumberFormattingTest {
    private val halfway = Ratio(9133, 200) // exactly 45.665

    @Test
    fun exactlyHalfwayRoundsUp() {
        assertEquals(4567, halfway.roundedHundredths())
    }

    @Test
    fun repeatingDecimalRoundsUp() {
        assertEquals(4567, Ratio(137 * 3, 9).roundedHundredths()) // 45.666…
    }

    @Test
    fun belowHalfwayRoundsDown() {
        assertEquals(4533, Ratio(136, 3).roundedHundredths()) // 45.333…
    }

    @Test
    fun halfwayThatFloatingPointWouldGetWrong() {
        // 45.525 is stored as 45.52499… in binary floating point; exact rounding gives 45.53.
        assertEquals("45.53", Ratio(1821, 40).format(Language.EN))
    }

    @Test
    fun german() = assertEquals("45,67", halfway.format(Language.DE))

    @Test
    fun english() = assertEquals("45.67", halfway.format(Language.EN))

    @Test
    fun spanish() = assertEquals("45,67", halfway.format(Language.ES))

    @Test
    fun wholeNumberAndZero() {
        assertEquals("100.00", Ratio(100, 1).format(Language.EN))
        assertEquals("0.00", Ratio(0, 1).format(Language.EN))
    }

    @Test
    fun largeValueHasNoGrouping() {
        assertEquals("1234,50", Ratio(2469, 2).format(Language.DE))
    }

    @Test
    fun absentFigureStaysAbsent() {
        for (language in Language.entries) assertNull(formatFigure(null, language))
    }

    @Test
    fun ratiosAreKeptInLowestTerms() {
        assertEquals(Ratio(83, 1), Ratio(498, 6))
    }

    // --- Percentages (number-formatting, "Percentages")

    @Test
    fun percentGerman() = assertEquals("37,50\u00A0%", Ratio(3, 8).formatPercent(Language.DE))

    @Test
    fun percentEnglish() = assertEquals("37.50%", Ratio(3, 8).formatPercent(Language.EN))

    @Test
    fun percentSpanish() = assertEquals("37,50\u00A0%", Ratio(3, 8).formatPercent(Language.ES))

    @Test
    fun percentExactlyHalfway() = assertEquals("0.13%", Ratio(1, 800).formatPercent(Language.EN))

    @Test
    fun percentRepeatingDecimal() = assertEquals("38,46\u00A0%", Ratio(5, 13).formatPercent(Language.DE))

    @Test
    fun percentAllAndNone() {
        assertEquals("100.00%", Ratio(1, 1).formatPercent(Language.EN))
        assertEquals("0.00%", Ratio(0, 1).formatPercent(Language.EN))
    }

    @Test
    fun percentSignNeverAfterAPlainSpace() {
        for (language in Language.entries) {
            val text = Ratio(3, 8).formatPercent(language)
            assertEquals(false, " %" in text, "$language: $text")
        }
        assertEquals(true, '\u00A0' in Ratio(3, 8).formatPercent(Language.DE))
        assertEquals(true, '\u00A0' in Ratio(3, 8).formatPercent(Language.ES))
    }

    // --- Whole numbers (number-formatting, "Whole numbers")

    @Test
    fun largeCount() {
        assertEquals("1234", formatWhole(1234))
        assertEquals("1234", formatWhole(1234L))
    }
}
