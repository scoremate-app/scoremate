package scoremate.app.match

/** How a name is shown: at which size, and what stands on each line. */
internal data class FittedName<S>(val size: S, val lines: List<String>)

/**
 * The [name] on at most two lines that are each at most [width] wide, at the first of [sizes] where that
 * works; they go from the largest to the smallest. A line ends only between words, or after a hyphen.
 * Where even the smallest size is too large, what does not fit ends in "…" (match-screen spec, "Large
 * text fits the Visit").
 */
internal fun <S> fitName(name: String, sizes: List<S>, width: Int, widthOf: (String, S) -> Int): FittedName<S> {
    val words = WORD.findAll(name).map { it.value }.filter { it.isNotEmpty() }.toList()
    for (size in sizes) {
        val lines = wrap(words) { widthOf(it, size) <= width }
        if (lines != null && lines.size <= 2) return FittedName(size, lines)
    }
    val smallest = sizes.last()
    fun fits(text: String) = widthOf(text, smallest) <= width
    val lines = wrap(words.map { word -> cut(word.trimEnd(), ::fits) + " ".takeIf { word.endsWith(' ') }.orEmpty() }, ::fits) ?: listOf("…")
    return FittedName(smallest, if (lines.size <= 2) lines else listOf(lines[0], cut(lines.drop(1).joinToString(" "), ::fits)))
}

/** A word with the space or the hyphen that ends it. */
private val WORD = Regex("[^ -]*[ -]?")

/** As many [words] on each line as [fits] allows, or null when one of them does not fit on a line. */
private fun wrap(words: List<String>, fits: (String) -> Boolean): List<String>? {
    val lines = mutableListOf<String>()
    for (word in words) {
        val longer = lines.lastOrNull()?.plus(word)
        when {
            longer != null && fits(longer.trimEnd()) -> lines[lines.lastIndex] = longer
            fits(word.trimEnd()) -> lines += word
            else -> return null
        }
    }
    return lines.map { it.trimEnd() }
}

/** The [text], or as much of its start as [fits] together with "…". */
private fun cut(text: String, fits: (String) -> Boolean): String {
    if (fits(text)) return text
    for (length in text.length - 1 downTo 1) {
        // Never half of a character that takes two.
        if (text[length - 1].isHighSurrogate()) continue
        val start = text.take(length).trimEnd() + "…"
        if (fits(start)) return start
    }
    return "…"
}
