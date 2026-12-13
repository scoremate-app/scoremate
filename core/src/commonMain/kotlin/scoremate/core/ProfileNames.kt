package scoremate.core

/** Why a Profile name was refused (profile-names spec). Codes, never text (R16). */
enum class NameRejection {
    /** Nothing left after tidying. */
    Empty,

    /** More than [ProfileNames.MAX_LENGTH] characters. */
    TooLong,

    /** The same as an existing Profile's name, ignoring case. */
    Taken,
}

/**
 * The rules for Profile names, the same on every platform (profile-names spec): names are tidied,
 * hold 1 to [MAX_LENGTH] characters, and two names are the same when their [key]s are equal.
 */
object ProfileNames {
    /** Longest valid name, counted in Unicode code points. */
    const val MAX_LENGTH = 24

    /** Removes whitespace at both ends and turns every run of whitespace inside into one space. */
    fun tidy(name: String): String = buildString {
        var pendingSpace = false
        for (char in name) {
            if (char.isWhitespace()) {
                pendingSpace = isNotEmpty()
            } else {
                if (pendingSpace) append(' ')
                pendingSpace = false
                append(char)
            }
        }
    }

    /**
     * What makes two names the same: the tidied name with every character mapped to its lowercase
     * form one by one (Unicode's simple case mapping), so "ß" and "ss" stay different.
     */
    fun key(name: String): String = buildString { tidy(name).forEach { append(it.lowercaseChar()) } }

    /** Why [name] cannot be a new Profile's name among [existing] ones, or `null` if it can. */
    fun check(name: String, existing: Collection<String>): NameRejection? {
        val tidied = tidy(name)
        val key = key(tidied)
        return when {
            tidied.isEmpty() -> NameRejection.Empty
            codePoints(tidied) > MAX_LENGTH -> NameRejection.TooLong
            existing.any { key(it) == key } -> NameRejection.Taken
            else -> null
        }
    }

    /** Characters as a person counts them: a surrogate pair is one code point. */
    private fun codePoints(text: String): Int = text.indices.count { i -> !(text[i].isLowSurrogate() && i > 0 && text[i - 1].isHighSurrogate()) }
}
