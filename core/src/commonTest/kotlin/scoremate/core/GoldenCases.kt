package scoremate.core

import kotlin.test.Test
import kotlin.test.fail

/**
 * The golden cases (rules-parity spec). Every expected line was worked out by hand from the
 * rules; they must render identically on JVM, JS, Wasm and iOS.
 */
val GOLDEN_CASES: List<String> = listOf(
    // --- In Rules

    """
        case: straight-in
        setup: 501 legs=1 sets=- in=straight out=double starter=A
        darts T20 T20 T20 -> ok
        darts S1 S1 S1 -> ok
        dart TB -> rejected InvalidDart
        expect:
        phase in-progress | set - | leg 1 | starter A | turn A | visit - | winner -
        A remaining 321 legs 0 sets 0 in yes | avg de 180,00 en 180.00 es 180,00
        B remaining 498 legs 0 sets 0 in yes | avg de 3,00 en 3.00 es 3,00
    """,
    """
        case: double-in
        # A gets in with the third Dart; B with the second (Treble does not count).
        setup: 501 legs=1 sets=- in=double out=double starter=A
        darts S20 T19 D16 -> ok
        darts T20 D20 S5 -> ok
        expect:
        phase in-progress | set - | leg 1 | starter A | turn A | visit - | winner -
        A remaining 469 legs 0 sets 0 in yes | avg de 32,00 en 32.00 es 32,00
        B remaining 456 legs 0 sets 0 in yes | avg de 45,00 en 45.00 es 45,00
    """,
    """
        case: master-in
        # A gets in with a Treble; B with the Bullseye (Single Bull does not count).
        setup: 501 legs=1 sets=- in=master out=double starter=A
        darts S20 S20 T20 -> ok
        darts SB DB S1 -> ok
        dart S7 -> ok
        expect:
        phase in-progress | set - | leg 1 | starter A | turn A | visit S7 | winner -
        A remaining 434 legs 0 sets 0 in yes | avg de 50,25 en 50.25 es 50,25
        B remaining 450 legs 0 sets 0 in yes | avg de 51,00 en 51.00 es 51,00
    """,

    // --- Out Rules and Checkout confirmation

    """
        case: straight-out
        # Leaving 1 is allowed under Straight Out; a Single finishes.
        setup: 101 legs=1 sets=- in=straight out=straight starter=A
        darts T20 S20 S20 -> ok
        darts M M M -> ok
        dart S1 -> ok
        expect:
        phase awaiting-confirmation | set - | leg 1 | starter A | turn - | visit S1 | winner -
        A remaining 0 legs 1 sets 0 in yes | avg de 75,75 en 75.75 es 75,75
        B remaining 101 legs 0 sets 0 in no | avg de 0,00 en 0.00 es 0,00
    """,
    """
        case: master-out
        setup: 101 legs=1 sets=- in=straight out=master starter=A
        darts S20 S20 S4 -> ok
        darts M M M -> ok
        dart T19 -> ok
        confirm -> ok
        expect:
        phase finished | set - | leg 1 | starter A | turn - | visit T19 | winner A
        A remaining 0 legs 1 sets 0 in yes | avg de 75,75 en 75.75 es 75,75
        B remaining 101 legs 0 sets 0 in no | avg de 0,00 en 0.00 es 0,00
    """,
    """
        case: double-out-confirmed
        setup: 101 legs=1 sets=- in=straight out=double starter=A
        darts T20 S1 M -> ok
        darts M M M -> ok
        dart D20 -> ok
        dart S1 -> rejected AwaitingConfirmation
        confirm -> ok
        undo -> rejected MatchFinished
        confirm -> rejected MatchFinished
        expect:
        phase finished | set - | leg 1 | starter A | turn - | visit D20 | winner A
        A remaining 0 legs 1 sets 0 in yes | avg de 75,75 en 75.75 es 75,75
        B remaining 101 legs 0 sets 0 in no | avg de 0,00 en 0.00 es 0,00
    """,
    """
        case: checkout-taken-back
        # D10 would win the Match; it is taken back and A throws D5 instead.
        setup: 101 legs=1 sets=- in=straight out=double starter=A
        confirm -> rejected NothingToConfirm
        darts T20 S1 M -> ok
        darts M M M -> ok
        darts S20 D10 -> ok
        undo -> ok
        dart D5 -> ok
        expect:
        phase in-progress | set - | leg 1 | starter A | turn A | visit S20 D5 | winner -
        A remaining 10 legs 0 sets 0 in yes | avg de 54,60 en 54.60 es 54,60
        B remaining 101 legs 0 sets 0 in no | avg de 0,00 en 0.00 es 0,00
    """,

    // --- Bust (a busted Visit adds 0 points and 3 Darts)

    """
        case: bust-below-zero
        setup: 101 legs=1 sets=- in=straight out=double starter=A
        darts T20 S1 M -> ok
        darts M M M -> ok
        darts S20 T20 -> ok
        expect:
        phase in-progress | set - | leg 1 | starter A | turn B | visit - | winner -
        A remaining 40 legs 0 sets 0 in yes | avg de 30,50 en 30.50 es 30,50
        B remaining 101 legs 0 sets 0 in no | avg de 0,00 en 0.00 es 0,00
    """,
    """
        case: bust-zero-without-double
        setup: 101 legs=1 sets=- in=straight out=double starter=A
        darts T20 S1 M -> ok
        darts M M M -> ok
        darts S20 S20 -> ok
        expect:
        phase in-progress | set - | leg 1 | starter A | turn B | visit - | winner -
        A remaining 40 legs 0 sets 0 in yes | avg de 30,50 en 30.50 es 30,50
        B remaining 101 legs 0 sets 0 in no | avg de 0,00 en 0.00 es 0,00
    """,
    """
        case: bust-left-on-one
        setup: 101 legs=1 sets=- in=straight out=double starter=A
        darts T20 S20 M -> ok
        darts M M M -> ok
        dart S20 -> ok
        expect:
        phase in-progress | set - | leg 1 | starter A | turn B | visit - | winner -
        A remaining 21 legs 0 sets 0 in yes | avg de 40,00 en 40.00 es 40,00
        B remaining 101 legs 0 sets 0 in no | avg de 0,00 en 0.00 es 0,00
    """,

    """
        case: bust-resets-in
        # Double In: D20 gets A in, T20 leaves 1 and busts. The Bust restores 101 and "not in",
        # so in A's next Visit the S20 scores nothing until D5 gets A in again.
        setup: 101 legs=1 sets=- in=double out=double starter=A
        darts D20 T20 -> ok
        darts M M M -> ok
        darts S20 D5 M -> ok
        expect:
        phase in-progress | set - | leg 1 | starter A | turn B | visit - | winner -
        A remaining 91 legs 0 sets 0 in yes | avg de 5,00 en 5.00 es 5,00
        B remaining 101 legs 0 sets 0 in no | avg de 0,00 en 0.00 es 0,00
    """,

    // --- Sets and Undo across a Leg boundary

    """
        case: sets
        # Set 1: A starts and wins. Set 2: B starts and wins. Set 3: A starts again.
        # B has only missed in Set 3, so B is not in yet (a Miss never meets an In Rule).
        setup: 101 legs=1 sets=2 in=straight out=double starter=A
        darts T20 S1 M -> ok
        darts M M M -> ok
        darts S20 D10 -> ok
        darts T20 S1 M -> ok
        darts M M M -> ok
        dart D20 -> ok
        darts T20 S1 M -> ok
        darts M M M -> ok
        dart S20 -> ok
        expect:
        phase in-progress | set 3 | leg 1 | starter A | turn A | visit S20 | winner -
        A remaining 20 legs 0 sets 1 in yes | avg de 45,50 en 45.50 es 45,50
        B remaining 101 legs 0 sets 1 in no | avg de 30,30 en 30.30 es 30,30
    """,
    """
        case: undo-across-leg-boundary
        setup: 101 legs=2 sets=- in=straight out=double starter=A
        darts T20 S1 M -> ok
        darts M M M -> ok
        darts S20 D10 -> ok
        undo -> ok
        expect:
        phase in-progress | set - | leg 1 | starter A | turn A | visit S20 | winner -
        A remaining 20 legs 0 sets 0 in yes | avg de 60,75 en 60.75 es 60,75
        B remaining 101 legs 0 sets 0 in no | avg de 0,00 en 0.00 es 0,00
    """,

    // --- Exactly halfway: A has 607 points in 40 Darts = 45.525, which floating point stores
    //     as 45.52499… and would round down. Exact rounding gives 45.53.

    """
        case: halfway-rounding
        setup: 1001 legs=1 sets=- in=straight out=double starter=A
        darts T15 S1 M  M M M -> ok
        darts T15 S1 M  M M M -> ok
        darts T15 S1 M  M M M -> ok
        darts T15 S1 M  M M M -> ok
        darts T15 S1 M  M M M -> ok
        darts T15 S1 M  M M M -> ok
        darts T15 S1 M  M M M -> ok
        darts T15 S1 M  M M M -> ok
        darts T15 S1 M  M M M -> ok
        darts T15 S1 M  M M M -> ok
        darts T15 S1 M  M M M -> ok
        darts T15 S1 M  M M M -> ok
        darts T15 S1 M  M M M -> ok
        dart S9 -> ok
        expect:
        phase in-progress | set - | leg 1 | starter A | turn A | visit S9 | winner -
        A remaining 394 legs 0 sets 0 in yes | avg de 45,53 en 45.53 es 45,53
        B remaining 1001 legs 0 sets 0 in no | avg de 0,00 en 0.00 es 0,00
    """,
).map { it.trimIndent() }

class GoldenCasesTest {
    @Test
    fun everyGoldenCaseMatches() {
        val failures = GOLDEN_CASES.mapNotNull { checkGoldenCase(it) }
        if (failures.isNotEmpty()) fail(failures.joinToString("\n\n"))
    }
}
