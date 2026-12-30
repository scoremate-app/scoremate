package scoremate.app.stats

import scoremate.app.PlayerName
import scoremate.core.CalendarDay
import scoremate.core.DateStyle
import scoremate.core.DoubleTally
import scoremate.core.Language
import scoremate.core.ProfileFigures
import scoremate.core.Ratio
import scoremate.core.format
import scoremate.core.formatDay
import scoremate.core.formatPercent
import scoremate.store.Format
import scoremate.store.Profile
import scoremate.store.StatsChoice

/** A record or top Checkout, with the day it was set and the Match it comes from (stats-screen, "Checkout"). */
data class Dated<T>(val value: T, val matchId: String, val day: CalendarDay)

/** What a Profile's page shows above its Matches, from its finished Matches (profile-statistics). */
data class ProfileSummary(
    val figures: ProfileFigures,
    val highestCheckout: Dated<Int>?,
    val bestLeg: Dated<Int>?,
    val bestMatchAverage: Dated<Ratio>?,
    val topCheckouts: List<Dated<Int>>,
    /** The three Doubles with the most attempts, in the order of match-statistics; empty leaves the section out. */
    val doubles: List<DoubleTally>,
) {
    companion object {
        const val DOUBLE_ROWS = 3
    }
}

/** One row of a Match history (match-history), the most recently played first. */
sealed interface HistoryRow {
    val matchId: String

    /** An open Match: both Sides, the current Leg (and Set) and the Legs (and Sets) won, as on Play. */
    data class Open(
        override val matchId: String,
        val names: List<PlayerName>,
        val legNumber: Int,
        val setNumber: Int?,
        val legsWon: List<Int>,
        val setsWon: List<Int>?,
    ) : HistoryRow

    /** A finished or abandoned Match. */
    data class Ended(
        override val matchId: String,
        /** The day the Match was last played. */
        val day: CalendarDay,
        val abandoned: Boolean,
        /** On a Profile's page only the opponents ("gegen Max"); in "Alle Matches" every Side in Side order. */
        val names: List<PlayerName>,
        val onProfilePage: Boolean,
        /** Sets won when the Match has Sets, otherwise Legs; on a Profile's page the Profile's first. */
        val score: List<Int>,
        val format: Format,
        /** The Profile's 3-Dart Average in this Match; always `null` in "Alle Matches". */
        val average: Ratio?,
    ) : HistoryRow
}

/** One page of Stats, read and computed together (stats-tab design 3). */
sealed interface StatsPage {
    val choice: StatsChoice
    val rows: List<HistoryRow>

    data class OfProfile(
        val profile: Profile,
        /** `null` when the Profile has no finished Match: the page shows a sentence instead. */
        val summary: ProfileSummary?,
        override val rows: List<HistoryRow>,
    ) : StatsPage {
        override val choice: StatsChoice get() = StatsChoice.OfProfile(profile.id)
    }

    data class All(override val rows: List<HistoryRow>) : StatsPage {
        override val choice: StatsChoice get() = StatsChoice.AllMatches
    }
}

/**
 * The texts of the Stats page that hold a number or a date, written by the core for [language]
 * (stats-tab design, Goals). The words around them come from the string resources.
 */
object StatsTexts {
    /** Shown for a figure without a value, never 0 (stats-screen, "Figures without a value"). */
    const val ABSENT = "–"

    fun figure(value: Ratio?, language: Language): String = value?.format(language) ?: ABSENT

    fun percent(value: Ratio?, language: Language): String = value?.formatPercent(language) ?: ABSENT

    /** "3 : 1": the score of a row, the Profile's first on its page. */
    fun score(score: List<Int>): String = score.joinToString(" : ")

    /** "So., 20. Dez.", with the year only when it is not this year (match-history, rows). */
    fun rowDay(day: CalendarDay, today: CalendarDay, language: Language): String =
        formatDay(day, today, DateStyle.WithWeekday, language)

    /** "14. Dez.", the date of a record or top Checkout. */
    fun recordDay(day: CalendarDay, today: CalendarDay, language: Language): String =
        formatDay(day, today, DateStyle.DayAndMonth, language)

    /** "D16", or "Bullseye" for the Double Bull (stats-screen, "Doubles"). */
    fun double(segment: Int): String = if (segment == 25) "Bullseye" else "D$segment"
}
