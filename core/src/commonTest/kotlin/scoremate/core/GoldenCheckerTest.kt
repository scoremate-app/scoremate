package scoremate.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The golden-case checker itself must catch a wrong line and say where. */
class GoldenCheckerTest {
    private val case = """
        case: checker-self-test
        setup: 501 legs=1 sets=- in=straight out=double starter=A
        darts T20 T20 T20 -> ok
        expect:
        phase in-progress | set - | leg 1 | starter A | turn B | visit - | winner - | route -
        last A T20 T20 T20 =180
        A remaining 321 legs 0 sets 0 in yes | avg de 180,00 en 180.00 es 180,00
        B remaining 501 legs 0 sets 0 in no | avg -
    """.trimIndent()

    @Test
    fun matchingCasePasses() = assertNull(checkGoldenCase(case))

    @Test
    fun wrongExpectedLineIsReportedWithCaseNameAndLine() {
        val wrong = case.replace("en 180.00", "en 180,00")
        val message = assertNotNull(checkGoldenCase(wrong))
        assertTrue(message.startsWith("golden case 'checker-self-test', line 7:"), message)
        assertTrue("expected: A remaining 321 legs 0 sets 0 in yes | avg de 180,00 en 180,00 es 180,00" in message, message)
        assertTrue("actual:   A remaining 321 legs 0 sets 0 in yes | avg de 180,00 en 180.00 es 180,00" in message, message)
    }

    @Test
    fun wrongIntentResultIsReported() {
        val wrong = case.replace("darts T20 T20 T20 -> ok", "darts T20 T20 T20 -> rejected InvalidDart")
        assertEquals(
            "golden case 'checker-self-test', line 3:\n" +
                "  expected: darts T20 T20 T20 -> rejected InvalidDart\n" +
                "  actual:   darts T20 T20 T20 -> ok",
            checkGoldenCase(wrong),
        )
    }

    @Test
    fun missingStateLineIsReported() {
        val wrong = case.lines().dropLast(1).joinToString("\n")
        assertTrue(assertNotNull(checkGoldenCase(wrong)).contains("expected: <nothing>"))
    }
}
