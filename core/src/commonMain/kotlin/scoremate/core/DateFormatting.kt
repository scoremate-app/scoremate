package scoremate.core

/**
 * A calendar day in the device's time zone (date-formatting, "The calendar day of a time"). The
 * platform turns a time into this day; the core never reads a clock or a time zone itself.
 */
data class CalendarDay(val year: Int, val month: Int, val day: Int) {
    init {
        require(month in 1..12) { "month must be 1–12: $month" }
        require(day in 1..daysIn(year, month)) { "no day $day in $year-$month" }
    }

    /** 1 for Monday to 7 for Sunday, as ISO 8601 counts them. */
    val weekday: Int get() = ((daysSinceEpoch(year, month, day) + 3).mod(7L) + 1).toInt()

    private companion object {
        fun isLeap(year: Int) = year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)

        fun daysIn(year: Int, month: Int) = when (month) {
            2 -> if (isLeap(year)) 29 else 28
            4, 6, 9, 11 -> 30
            else -> 31
        }

        /** Days from 1970-01-01, a Thursday, in the proleptic Gregorian calendar. */
        fun daysSinceEpoch(year: Int, month: Int, day: Int): Long {
            val y = if (month <= 2) year - 1L else year.toLong()
            val era = y.floorDiv(400L)
            val yearOfEra = y - era * 400
            val dayOfYear = (153 * ((month + 9) % 12) + 2) / 5 + day - 1
            val dayOfEra = yearOfEra * 365 + yearOfEra / 4 - yearOfEra / 100 + dayOfYear
            return era * 146097 + dayOfEra - 719468
        }
    }
}

/** How a date is written (date-formatting). */
enum class DateStyle {
    /** "So., 20. Dez.", with the year only when it is not the current year. */
    WithWeekday,

    /** "So., 20. Dez. 2026", always with the year. */
    WithWeekdayAndYear,

    /** "14. Dez.", with the year only when it is not the current year. */
    DayAndMonth,
}

/**
 * Writes [day] in [style] for [language], after the Unicode CLDR patterns with month abbreviations
 * (`MMMEd`, `yMMMEd`, `MMMd`, `yMMMd`). [today] decides whether the year is written.
 */
fun formatDay(day: CalendarDay, today: CalendarDay, style: DateStyle, language: Language): String {
    val withYear = style == DateStyle.WithWeekdayAndYear || day.year != today.year
    val weekday = WEEKDAYS.getValue(language)[day.weekday - 1]
    val month = MONTHS.getValue(language)[day.month - 1]
    val date = when (language) {
        Language.DE -> "${day.day}. $month" + if (withYear) " ${day.year}" else ""
        Language.EN -> "$month ${day.day}" + if (withYear) ", ${day.year}" else ""
        Language.ES -> "${day.day} $month" + if (withYear) " ${day.year}" else ""
    }
    return if (style == DateStyle.DayAndMonth) date else "$weekday, $date"
}

/** Abbreviated weekdays, Monday first, as the CLDR writes them (read 2026-12-30, CLDR 47). */
private val WEEKDAYS = mapOf(
    Language.DE to listOf("Mo.", "Di.", "Mi.", "Do.", "Fr.", "Sa.", "So."),
    Language.EN to listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"),
    Language.ES to listOf("lun", "mar", "mié", "jue", "vie", "sáb", "dom"),
)

/** Abbreviated months in their format form, January first, as the CLDR writes them. */
private val MONTHS = mapOf(
    Language.DE to listOf("Jan.", "Feb.", "März", "Apr.", "Mai", "Juni", "Juli", "Aug.", "Sept.", "Okt.", "Nov.", "Dez."),
    Language.EN to listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"),
    Language.ES to listOf("ene", "feb", "mar", "abr", "may", "jun", "jul", "ago", "sept", "oct", "nov", "dic"),
)
