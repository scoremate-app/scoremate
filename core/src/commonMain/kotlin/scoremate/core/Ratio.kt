package scoremate.core

/**
 * An exact, non-negative ratio of whole numbers, always stored in lowest terms.
 *
 * Every derived figure (such as the 3-Dart Average) is a Ratio, never a floating-point
 * number, so every platform computes and rounds it identically (ADR-0003, R22).
 */
class Ratio(numerator: Long, denominator: Long) : Comparable<Ratio> {
    val numerator: Long
    val denominator: Long

    init {
        require(denominator > 0) { "denominator must be positive" }
        require(numerator >= 0) { "numerator must not be negative" }
        val divisor = gcd(numerator, denominator)
        this.numerator = numerator / divisor
        this.denominator = denominator / divisor
    }

    /**
     * The value rounded half-up to two decimals, as a whole number of hundredths.
     * For n/d this is floor((200·n + d) / (2·d)), which is floor(100·n/d + 1/2) in integers.
     */
    fun roundedHundredths(): Long = (200 * numerator + denominator) / (2 * denominator)

    /** Compares exact values by cross-multiplication, never by a rounded text. */
    override fun compareTo(other: Ratio): Int = (numerator * other.denominator).compareTo(other.numerator * denominator)

    override fun equals(other: Any?): Boolean =
        other is Ratio && numerator == other.numerator && denominator == other.denominator

    override fun hashCode(): Int = 31 * numerator.hashCode() + denominator.hashCode()

    override fun toString(): String = "$numerator/$denominator"

    private companion object {
        tailrec fun gcd(a: Long, b: Long): Long = if (b == 0L) a else gcd(b, a % b)
    }
}
