package scoremate.app.figures

import scoremate.core.Language
import scoremate.core.PlayerFigures
import scoremate.core.Ratio
import scoremate.core.format
import scoremate.core.formatPercent
import scoremate.core.formatWhole

/** A row of the figures table, in the order the table shows them (match-screen, "Rows of the figures table"). */
enum class Figure { ThreeDartAverage, CheckoutRate, FirstNineAverage, HighestCheckout, BestLeg, Count180, Count140, Count100, BedAndBreakfast }

/**
 * One Player's value in a row of the figures table, formatted by the core: "–" for a figure without
 * a value. [detail] goes under it, as "3 / 8" under the Checkout rate. [darts] is set for Best Leg,
 * which the screen writes with the word for Darts.
 */
data class FigureValue(val text: String, val detail: String? = null, val darts: Int? = null)

/** A row of the figures table: one value per Player, in Side order. */
data class FigureRow(val figure: Figure, val values: List<FigureValue>)

/**
 * The rows of the figures table of one Match, shared by the summary and the details (match-screen,
 * "The figures table"; match-history, "The figures in the details"), with every number written for
 * [language]. A count row is left out when it is 0 for every Player; the other rows are always there.
 */
fun figureRows(figures: List<PlayerFigures>, language: Language): List<FigureRow> = buildList {
    fun row(figure: Figure, value: (PlayerFigures) -> FigureValue) = add(FigureRow(figure, figures.map(value)))
    fun ratio(value: Ratio?) = FigureValue(value?.format(language) ?: ABSENT)
    fun count(figure: Figure, count: (PlayerFigures) -> Int) {
        if (figures.any { count(it) > 0 }) row(figure) { FigureValue(formatWhole(count(it))) }
    }
    row(Figure.ThreeDartAverage) { ratio(it.threeDartAverage) }
    row(Figure.CheckoutRate) { p ->
        p.checkoutRate?.let { FigureValue(it.formatPercent(language), "${formatWhole(p.checkouts)} / ${formatWhole(p.checkoutAttempts)}") }
            ?: FigureValue(ABSENT)
    }
    row(Figure.FirstNineAverage) { ratio(it.firstNineAverage) }
    row(Figure.HighestCheckout) { FigureValue(it.highestCheckout?.let(::formatWhole) ?: ABSENT) }
    row(Figure.BestLeg) { p -> p.bestLeg?.let { FigureValue(formatWhole(it), darts = it) } ?: FigureValue(ABSENT) }
    count(Figure.Count180) { it.count180 }
    count(Figure.Count140) { it.count140 }
    count(Figure.Count100) { it.count100 }
    count(Figure.BedAndBreakfast) { it.bedAndBreakfast }
}

/** Shown for a figure without a value, never 0 (match-screen, "The figures table"). */
private const val ABSENT = "–"
