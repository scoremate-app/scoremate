package scoremate.core

/**
 * The languages ScoreMate ships in (R16). [percentSuffix] follows the Unicode CLDR percent pattern:
 * a no-break space before "%" in German and Spanish, none in English.
 */
enum class Language(val decimalSeparator: Char, val percentSuffix: String) {
    DE(',', "\u00A0%"),
    EN('.', "%"),
    ES(',', "\u00A0%"),
}

/**
 * Writes a figure rounded half-up to two decimals, with the language's decimal separator
 * and no grouping separators. Platforms never format figures themselves (ADR-0003).
 */
fun Ratio.format(language: Language): String {
    val hundredths = roundedHundredths()
    val whole = hundredths / 100
    val fraction = (hundredths % 100).toString().padStart(2, '0')
    return "$whole${language.decimalSeparator}$fraction"
}

/**
 * Formats a figure that may not exist. An absent figure (for example the 3-Dart Average
 * of a Player without Darts) stays absent and is never shown as zero.
 */
fun formatFigure(figure: Ratio?, language: Language): String? = figure?.format(language)

/**
 * Writes a rate, such as the Checkout rate, as a percentage: the rate times 100, rounded half-up to
 * two decimals from its exact value, with the language's percent sign (number-formatting, "Percentages").
 */
fun Ratio.formatPercent(language: Language): String =
    Ratio(numerator * 100, denominator).format(language) + language.percentSuffix

/** Writes a whole number with the digits 0–9, without grouping separators, in every language. */
fun formatWhole(value: Long): String = value.toString()

/** Writes a whole number with the digits 0–9, without grouping separators, in every language. */
fun formatWhole(value: Int): String = value.toString()
