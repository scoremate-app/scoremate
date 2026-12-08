package scoremate.core

/** The languages ScoreMate ships in (R16). */
enum class Language(val decimalSeparator: Char) {
    DE(','),
    EN('.'),
    ES(','),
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
