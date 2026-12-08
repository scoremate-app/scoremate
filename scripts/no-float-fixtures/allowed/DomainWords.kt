// Fixture for scripts/check-no-float-test.sh: domain uses of "Double" that the guard must allow.
// A comment may mention 45.665 or 1.5f or Double.NaN without being flagged.
package fixture

enum class Ring(val multiplier: Int) { Single(1), Double(2), Treble(3) }

enum class InRule { Straight, Double, Master }

/* Block comments too: val x: Double = 2.5 */
fun describe(ring: Ring, rule: InRule): String {
    val doubled = Ring.Double.multiplier * 20
    val isDouble = ring == Ring.Double
    val inRule = rule == InRule.Double
    val label = "Double In, average 45.665"
    val raw = """Double Out: 1.5 and 2e3"""
    val range = 1..20
    val big = 1_000L
    return when (rule) {
        InRule.Double -> "$label $raw $doubled $isDouble $inRule $range $big"
        else -> "Double"
    }
}
