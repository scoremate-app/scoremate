package scoremate.app

import java.time.Instant
import java.time.ZoneId
import scoremate.core.CalendarDay

actual fun calendarDayOf(epochMillis: Long): CalendarDay = calendarDayIn(epochMillis, ZoneId.systemDefault())

/** The calendar day of [epochMillis] in [zone]; tests give a fixed zone. */
internal fun calendarDayIn(epochMillis: Long, zone: ZoneId): CalendarDay {
    val date = Instant.ofEpochMilli(epochMillis).atZone(zone).toLocalDate()
    return CalendarDay(date.year, date.monthValue, date.dayOfMonth)
}
