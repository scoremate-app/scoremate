package scoremate.core

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * The core's route tables must equal the reviewed list in docs/checkout-routes.md row for row
 * (checkout-routes spec). Editing either side alone fails here. Gradle runs JVM tests in the
 * `core` module's directory, so the docs are one level up.
 */
class CheckoutRoutesDocTest {
    private val sections = mapOf("Double Out" to OutRule.Double, "Master Out" to OutRule.Master, "Straight Out" to OutRule.Straight)

    @Test
    fun coreTablesEqualTheReviewedList() {
        val doc = File("../docs/checkout-routes.md").readLines()
        val rowsInDoc = mutableMapOf<OutRule, MutableList<String>>()
        var section: OutRule? = null
        for (line in doc) {
            if (line.startsWith("## ")) section = sections[line.removePrefix("## ").trim()]
            else if (section != null && ROW_START.containsMatchIn(line)) rowsInDoc.getOrPut(section) { mutableListOf() } += line
        }
        assertEquals(sections.values.toSet(), rowsInDoc.keys, "docs/checkout-routes.md needs one table per Out Rule")
        for ((outRule, table) in CheckoutRoutes.TABLES) {
            assertEquals(rowsInDoc.getValue(outRule), table.lines().filter { it.isNotBlank() }, "$outRule table differs from docs/checkout-routes.md")
        }
    }

    private companion object {
        val ROW_START = Regex("""^\| [0-9]""")
    }
}
