package scoremate.app

import scoremate.core.CalendarDay

/**
 * The calendar day in the device's time zone at the instant [epochMillis], milliseconds since
 * 1970-01-01 00:00 UTC (stats-tab design 8). The core writes the day; only the platform knows the zone.
 */
expect fun calendarDayOf(epochMillis: Long): CalendarDay
