package scoremate.app.licences

/**
 * A licence text as paragraphs that wrap to any width. The files are broken into lines of about 75
 * characters, which would break twice on a phone. Only line breaks and indentation change, never a word.
 * A line that was not broken for its length keeps its break: a short one such as a title, a copyright
 * line, and a ruled line.
 */
fun licenceParagraphs(text: String): List<String> =
    text.split(BLANK_LINES)
        .map { block ->
            val lines = block.lines().map { it.trim() }.filter { it.isNotEmpty() }
            buildString {
                lines.forEachIndexed { i, line ->
                    append(line)
                    if (i < lines.lastIndex) append(if (line.endsOnPurpose()) '\n' else ' ')
                }
            }
        }
        .filter { it.isNotEmpty() }

private fun String.endsOnPurpose() = length < SHORT_LINE || startsWith("Copyright") || none { it.isLetter() }

private val BLANK_LINES = Regex("""\n\s*\n""")

/** Lines shorter than this were not broken for their length. */
private const val SHORT_LINE = 50
