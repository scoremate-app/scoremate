package scoremate.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/** The scenarios of date-formatting, and every name of its table. */
class DateFormattingTest {
    private val today = CalendarDay(2026, 12, 30)

    private fun write(day: CalendarDay, style: DateStyle, language: Language, on: CalendarDay = today) =
        formatDay(day, on, style, language)

    @Test
    fun weekdaysOfKnownDays() {
        assertEquals(4, CalendarDay(1970, 1, 1).weekday) // Thursday
        assertEquals(7, CalendarDay(2026, 12, 20).weekday)
        assertEquals(5, CalendarDay(2026, 5, 8).weekday)
        assertEquals(3, CalendarDay(2025, 12, 3).weekday)
        assertEquals(2, CalendarDay(2000, 2, 29).weekday)
        assertEquals(1, CalendarDay(1969, 12, 29).weekday)
    }

    @Test
    fun impossibleDaysAreRefused() {
        assertFailsWith<IllegalArgumentException> { CalendarDay(2026, 2, 29) }
        assertFailsWith<IllegalArgumentException> { CalendarDay(2026, 13, 1) }
        assertFailsWith<IllegalArgumentException> { CalendarDay(2026, 4, 31) }
    }

    @Test
    fun mayInGerman() = assertEquals("Fr., 8. Mai", write(CalendarDay(2026, 5, 8), DateStyle.WithWeekday, Language.DE))

    @Test
    fun withWeekdayThisYear() {
        val day = CalendarDay(2026, 12, 20)
        assertEquals("So., 20. Dez.", write(day, DateStyle.WithWeekday, Language.DE))
        assertEquals("Sun, Dec 20", write(day, DateStyle.WithWeekday, Language.EN))
        assertEquals("dom, 20 dic", write(day, DateStyle.WithWeekday, Language.ES))
    }

    @Test
    fun withWeekdayAnotherYear() {
        assertEquals("Mi., 3. Dez. 2025", write(CalendarDay(2025, 12, 3), DateStyle.WithWeekday, Language.DE, on = CalendarDay(2026, 1, 2)))
        val day = CalendarDay(2026, 12, 20)
        val nextYear = CalendarDay(2027, 1, 2)
        assertEquals("So., 20. Dez. 2026", write(day, DateStyle.WithWeekday, Language.DE, nextYear))
        assertEquals("Sun, Dec 20, 2026", write(day, DateStyle.WithWeekday, Language.EN, nextYear))
        assertEquals("dom, 20 dic 2026", write(day, DateStyle.WithWeekday, Language.ES, nextYear))
    }

    @Test
    fun withWeekdayAndYearInTheCurrentYear() {
        val day = CalendarDay(2026, 12, 20)
        assertEquals("So., 20. Dez. 2026", write(day, DateStyle.WithWeekdayAndYear, Language.DE))
        assertEquals("Sun, Dec 20, 2026", write(day, DateStyle.WithWeekdayAndYear, Language.EN))
        assertEquals("dom, 20 dic 2026", write(day, DateStyle.WithWeekdayAndYear, Language.ES))
    }

    @Test
    fun dayAndMonth() {
        assertEquals("14 dic", write(CalendarDay(2026, 12, 14), DateStyle.DayAndMonth, Language.ES))
        assertEquals("Dec 14, 2025", write(CalendarDay(2025, 12, 14), DateStyle.DayAndMonth, Language.EN))
        assertEquals("14. Dez.", write(CalendarDay(2026, 12, 14), DateStyle.DayAndMonth, Language.DE))
        assertEquals("14. Dez. 2025", write(CalendarDay(2025, 12, 14), DateStyle.DayAndMonth, Language.DE))
        assertEquals("Dec 14", write(CalendarDay(2026, 12, 14), DateStyle.DayAndMonth, Language.EN))
        assertEquals("14 dic 2025", write(CalendarDay(2025, 12, 14), DateStyle.DayAndMonth, Language.ES))
    }

    @Test
    fun noLeadingZero() = assertEquals("Fr., 1. Jan.", write(CalendarDay(2027, 1, 1), DateStyle.WithWeekday, Language.DE, CalendarDay(2027, 1, 1)))

    // The names exactly as date-formatting lists them, dots included.
    private val weekdays = mapOf(
        Language.DE to "Mo. Di. Mi. Do. Fr. Sa. So.",
        Language.EN to "Mon Tue Wed Thu Fri Sat Sun",
        Language.ES to "lun mar mié jue vie sáb dom",
    )
    private val months = mapOf(
        Language.DE to "Jan. Feb. März Apr. Mai Juni Juli Aug. Sept. Okt. Nov. Dez.",
        Language.EN to "Jan Feb Mar Apr May Jun Jul Aug Sep Oct Nov Dec",
        Language.ES to "ene feb mar abr may jun jul ago sept oct nov dic",
    )

    @Test
    fun everyWeekday() {
        for (language in Language.entries) {
            val written = (0..6).map { offset ->
                val day = CalendarDay(2027, 1, 4 + offset) // Monday 2027-01-04 to Sunday 2027-01-10
                write(day, DateStyle.WithWeekday, language, CalendarDay(2027, 1, 1)).substringBefore(',')
            }
            assertEquals(weekdays.getValue(language), written.joinToString(" "), "weekdays in $language")
        }
    }

    @Test
    fun everyMonth() {
        val expected = mapOf(
            Language.DE to { m: String -> "1. $m" },
            Language.EN to { m: String -> "$m 1" },
            Language.ES to { m: String -> "1 $m" },
        )
        for (language in Language.entries) {
            val names = months.getValue(language).split(" ")
            for (month in 1..12) {
                assertEquals(
                    expected.getValue(language)(names[month - 1]),
                    write(CalendarDay(2026, month, 1), DateStyle.DayAndMonth, language),
                    "month $month in $language",
                )
            }
        }
    }
}
