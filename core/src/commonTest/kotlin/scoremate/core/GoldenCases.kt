package scoremate.core

import kotlin.test.Test
import kotlin.test.fail

/**
 * The golden cases (rules-parity spec). Every expected line was worked out by hand from the
 * rules; they must render identically on JVM, Android, JS, Wasm and iOS.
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
        phase in-progress | set - | leg 1 | starter A | turn A | visit - | winner - | route -
        last B S1 S1 S1 =3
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
        phase in-progress | set - | leg 1 | starter A | turn A | visit - | winner - | route -
        last B T20 D20 S5 =45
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
        phase in-progress | set - | leg 1 | starter A | turn A | visit S7 =7 | winner - | route -
        last B SB DB S1 =51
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
        phase awaiting-confirmation | set - | leg 1 | starter A | turn - | visit S1 =1 | winner - | route -
        last B M M M =0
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
        phase finished | set - | leg 1 | starter A | turn - | visit T19 =57 | winner A | route -
        last B M M M =0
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
        phase finished | set - | leg 1 | starter A | turn - | visit D20 =40 | winner A | route -
        last B M M M =0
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
        phase in-progress | set - | leg 1 | starter A | turn A | visit S20 D5 =30 | winner - | route D5
        last B M M M =0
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
        phase in-progress | set - | leg 1 | starter A | turn B | visit - | winner - | route -
        last A S20 T20 bust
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
        phase in-progress | set - | leg 1 | starter A | turn B | visit - | winner - | route -
        last A S20 S20 bust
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
        phase in-progress | set - | leg 1 | starter A | turn B | visit - | winner - | route -
        last A S20 bust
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
        phase in-progress | set - | leg 1 | starter A | turn B | visit - | winner - | route -
        last A S20 D5 M =10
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
        phase in-progress | set 3 | leg 1 | starter A | turn A | visit S20 =20 | winner - | route D10
        last B M M M =0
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
        phase in-progress | set - | leg 1 | starter A | turn A | visit S20 =20 | winner - | route D10
        last B M M M =0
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
        phase in-progress | set - | leg 1 | starter A | turn A | visit S9 =9 | winner - | route -
        last B M M M =0
        A remaining 394 legs 0 sets 0 in yes | avg de 45,53 en 45.53 es 45,53
        B remaining 1001 legs 0 sets 0 in no | avg de 0,00 en 0.00 es 0,00
    """,

    // --- Abandoning a Match

    """
        case: abandoned
        # A scores 60, B 45, A throws S20; then the Match is abandoned and accepts nothing more.
        setup: 501 legs=1 sets=- in=straight out=double starter=A
        darts T20 M M -> ok
        darts T15 M M -> ok
        dart S20 -> ok
        abandon -> ok
        undo -> rejected MatchAbandoned
        dart S1 -> rejected MatchAbandoned
        confirm -> rejected MatchAbandoned
        abandon -> rejected MatchAbandoned
        expect:
        phase abandoned | set - | leg 1 | starter A | turn - | visit S20 =20 | winner - | route -
        last B T15 M M =45
        A remaining 421 legs 0 sets 0 in yes | avg de 60,00 en 60.00 es 60,00
        B remaining 456 legs 0 sets 0 in yes | avg de 45,00 en 45.00 es 45,00
    """,
    """
        case: abandoned-instead-of-confirming
        # A's D20 would win the Match; abandoning instead leaves it without a winner.
        setup: 101 legs=1 sets=- in=straight out=double starter=A
        darts T20 S1 M -> ok
        darts M M M -> ok
        dart D20 -> ok
        abandon -> ok
        confirm -> rejected MatchAbandoned
        expect:
        phase abandoned | set - | leg 1 | starter A | turn - | visit D20 =40 | winner - | route -
        last B M M M =0
        A remaining 0 legs 1 sets 0 in yes | avg de 75,75 en 75.75 es 75,75
        B remaining 101 legs 0 sets 0 in no | avg de 0,00 en 0.00 es 0,00
    """,

    // --- Positions

    """
        case: positions-next-to-wires
        # (0,1070) is exactly on the outer Treble wire and counts inside; (0,1071) is just outside.
        # The 20/1 wire crosses y = 1650 at x = 261.3: (261,1650) is Double 20, (262,1650) Double 1.
        # (0,63) is inside the Bullseye, (0,64) just outside it; (2000,0) is beside the board.
        setup: 501 legs=1 sets=- in=straight out=double starter=A
        darts T20@0,1070 S20@0,1071 D20@261,1650 -> ok
        darts D1@262,1650 M@2000,0 SB@0,64 -> ok
        dart DB@0,63 -> ok
        expect:
        phase in-progress | set - | leg 1 | starter A | turn A | visit DB =50 | winner - | route -
        last B D1 M SB =27
        A remaining 331 legs 0 sets 0 in yes | avg de 127,50 en 127.50 es 127,50
        B remaining 474 legs 0 sets 0 in yes | avg de 27,00 en 27.00 es 27,00
    """,
    """
        case: position-mismatch
        # (0,1650) is in the Double 20, so a Single 20 there is rejected and changes nothing.
        setup: 501 legs=1 sets=- in=straight out=double starter=A
        dart S20@0,1650 -> rejected PositionMismatch
        dart M@0,10001 -> rejected InvalidPosition
        dart D20@0,1650 -> ok
        dart T20@0,1030 -> ok
        expect:
        phase in-progress | set - | leg 1 | starter A | turn A | visit D20 T20 =100 | winner - | route -
        last -
        A remaining 401 legs 0 sets 0 in yes | avg de 150,00 en 150.00 es 150,00
        B remaining 501 legs 0 sets 0 in no | avg -
    """,

    // --- Checkout routes

    """
        case: route-changes-within-a-visit
        # A reaches 170 (180, then 151) while B misses. On 170 the route is T20 T20 DB;
        # after the T20 it is T20 DB for the 110 left with two Darts.
        setup: 501 legs=1 sets=- in=straight out=double starter=A
        darts T20 T20 T20 -> ok
        darts M M M -> ok
        darts T20 T17 D20 -> ok
        darts M M M -> ok
        dart T20 -> ok
        expect:
        phase in-progress | set - | leg 1 | starter A | turn A | visit T20 =60 | winner - | route T20 DB
        last B M M M =0
        A remaining 110 legs 0 sets 0 in yes | avg de 167,57 en 167.57 es 167,57
        B remaining 501 legs 0 sets 0 in no | avg de 0,00 en 0.00 es 0,00
    """,
    """
        case: no-route-before-getting-in
        # Double In from 101: A misses the Double and stays out. B is to throw on 101, which
        # has a route, but B is not in yet, so none is shown.
        setup: 101 legs=1 sets=- in=double out=double starter=A
        darts S20 T20 S5 -> ok
        expect:
        phase in-progress | set - | leg 1 | starter A | turn B | visit - | winner - | route -
        last A S20 T20 S5 =0
        A remaining 101 legs 0 sets 0 in no | avg de 0,00 en 0.00 es 0,00
        B remaining 101 legs 0 sets 0 in no | avg -
    """,

    // --- The last finished Visit and the Rematch (android-portrait-app)

    """
        case: last-visit-after-bust
        # A scores 61 to 40; B busts on its second Dart and is restored to 101, not in.
        setup: 101 legs=2 sets=- in=straight out=double starter=A
        darts T20 S1 M -> ok
        darts T20 T20 -> ok
        rematch -> rejected MatchNotFinished
        expect:
        phase in-progress | set - | leg 1 | starter A | turn A | visit - | winner - | route D20
        last B T20 T20 bust
        A remaining 40 legs 0 sets 0 in yes | avg de 61,00 en 61.00 es 61,00
        B remaining 101 legs 0 sets 0 in no | avg de 0,00 en 0.00 es 0,00
    """,
    """
        case: last-visit-after-leg-checkout
        # As above, then A checks out with S10 D15: the Checkout Visit is the last Visit, B starts Leg 2.
        setup: 101 legs=2 sets=- in=straight out=double starter=A
        darts T20 S1 M -> ok
        darts T20 T20 -> ok
        darts S10 D15 -> ok
        expect:
        phase in-progress | set - | leg 2 | starter B | turn B | visit - | winner - | route -
        last A S10 D15 =40
        A remaining 101 legs 1 sets 0 in no | avg de 60,60 en 60.60 es 60,60
        B remaining 101 legs 0 sets 0 in no | avg de 0,00 en 0.00 es 0,00
    """,
    """
        case: rematch-after-finish
        # A starts and wins 2 : 1; the Rematch is started by B, the Side after A.
        # Averages: A 263 points in 12 Darts (65.75), B 101 in 10 (30.30, the bust counts 3).
        setup: 101 legs=2 sets=- in=straight out=double starter=A
        darts T20 S1 M -> ok
        darts T20 T20 -> ok
        darts S10 D15 -> ok
        darts T20 S1 M -> ok
        darts T20 S1 M -> ok
        dart D20 -> ok
        darts T20 S1 M -> ok
        darts M M M -> ok
        dart D20 -> ok
        rematch -> rejected MatchNotFinished
        confirm -> ok
        rematch -> starter B
        expect:
        phase finished | set - | leg 3 | starter A | turn - | visit D20 =40 | winner A | route -
        last B M M M =0
        A remaining 0 legs 2 sets 0 in yes | avg de 65,75 en 65.75 es 65,75
        B remaining 101 legs 1 sets 0 in no | avg de 30,30 en 30.30 es 30,30
    """,
    // --- Figures (rules-parity: First 9 Average, Checkouts, counts and Best Leg)

    """
        case: figures-first-nine-bust
        # First 9 Average with a Bust within the first nine Darts: 45, a Bust on the second Dart, 30.
        # Both T20 at 36 and the last S10 at 36 are Checkout attempts at Double 18; the Bust is a busting attempt.
        setup: 101 legs=1 sets=- in=straight out=double starter=A
        darts S15 S15 S15 -> ok
        darts M M M -> ok
        darts S20 T20 -> ok
        darts M M M -> ok
        darts S10 S10 S10 -> ok
        darts M M M -> ok
        abandon -> ok
        expect:
        phase abandoned | set - | leg 1 | starter A | turn - | visit - | winner - | route -
        last B M M M =0
        A remaining 26 legs 0 sets 0 in yes | avg de 25,00 en 25.00 es 25,00
        B remaining 101 legs 0 sets 0 in no | avg de 0,00 en 0.00 es 0,00
        a figures | f9 de 25,00 en 25.00 es 25,00 | co 0/2 de 0,00_% en 0.00% es 0,00_% | hc - | bl - | legs 0 | 100 0 | 140 0 | 180 0 | bnb 0 | doubles D18 0/2
        b figures | f9 de 0,00 en 0.00 es 0,00 | co 0/0 - | hc - | bl - | legs 0 | 100 0 | 140 0 | 180 0 | bnb 0 | doubles -
    """,
    """
        case: figures-first-nine-double-in-short-leg
        # Darts before the In Rule count with 0 points (A's S20 T19). Leg 1 ends before B's third Visit,
        # Leg 2 before A's second: those Legs count with the Visits thrown. D1 is ordered first by its 2 attempts.
        setup: 101 legs=2 sets=- in=double out=double starter=A
        darts S20 T19 D16 -> ok
        darts M M M -> ok
        darts T19 S10 M -> ok
        darts M M M -> ok
        dart D1 -> ok
        darts D20 S20 S20 -> ok
        darts M M M -> ok
        darts S1 D10 -> ok
        abandon -> ok
        expect:
        phase abandoned | set - | leg 3 | starter A | turn - | visit - | winner - | route -
        last B S1 D10 =21
        A remaining 101 legs 1 sets 0 in no | avg de 30,30 en 30.30 es 30,30
        B remaining 101 legs 1 sets 0 in no | avg de 27,55 en 27.55 es 27,55
        a figures | f9 de 30,30 en 30.30 es 30,30 | co 1/3 de 33,33_% en 33.33% es 33,33_% | hc 2 | bl 7 | legs 1 | 100 0 | 140 0 | 180 0 | bnb 0 | doubles D1 1/2 D6 0/1
        b figures | f9 de 27,55 en 27.55 es 27,55 | co 1/1 de 100,00_% en 100.00% es 100,00_% | hc 21 | bl 5 | legs 1 | 100 0 | 140 0 | 180 0 | bnb 0 | doubles D10 1/1
    """,
    """
        case: figures-checkout-attempts-double-out
        # S10 at 50 is an attempt at the Bullseye and leaves 40, so the next two Darts are attempts at Double 20.
        # S20 at 20 busts and is an attempt. The undone D10 is no attempt. Doubles with equal attempts: the higher first.
        setup: 101 legs=1 sets=- in=straight out=double starter=A
        darts S1 T16 S2 -> ok
        darts M M M -> ok
        darts S10 M S20 -> ok
        darts M M M -> ok
        dart S20 -> ok
        darts M M M -> ok
        dart D10 -> ok
        undo -> ok
        darts S10 D5 -> ok
        confirm -> ok
        expect:
        phase finished | set - | leg 1 | starter A | turn - | visit S10 D5 =20 | winner A | route -
        last B M M M =0
        A remaining 0 legs 1 sets 0 in yes | avg de 27,55 en 27.55 es 27,55
        B remaining 101 legs 0 sets 0 in no | avg de 0,00 en 0.00 es 0,00
        a figures | f9 de 27,00 en 27.00 es 27,00 | co 1/6 de 16,67_% en 16.67% es 16,67_% | hc 20 | bl 11 | legs 1 | 100 0 | 140 0 | 180 0 | bnb 0 | doubles D20 0/2 D10 0/2 DB 0/1 D5 1/1
        b figures | f9 de 0,00 en 0.00 es 0,00 | co 0/0 - | hc - | bl - | legs 0 | 100 0 | 140 0 | 180 0 | bnb 0 | doubles -
    """,
    """
        case: figures-attempts-master-out
        # Master Out: 36 and 24 are attempts, 23 is not, 21 is (Treble 7). No list per Double.
        setup: 101 legs=1 sets=- in=straight out=master starter=A
        darts M T20 S5 -> ok
        darts M M M -> ok
        darts S12 S1 S2 -> ok
        darts M M M -> ok
        dart T7 -> ok
        confirm -> ok
        expect:
        phase finished | set - | leg 1 | starter A | turn - | visit T7 =21 | winner A | route -
        last B M M M =0
        A remaining 0 legs 1 sets 0 in yes | avg de 43,29 en 43.29 es 43,29
        B remaining 101 legs 0 sets 0 in no | avg de 0,00 en 0.00 es 0,00
        a figures | f9 de 43,29 en 43.29 es 43,29 | co 1/3 de 33,33_% en 33.33% es 33,33_% | hc 21 | bl 7 | legs 1 | 100 0 | 140 0 | 180 0 | bnb 0 | doubles -
        b figures | f9 de 0,00 en 0.00 es 0,00 | co 0/0 - | hc - | bl - | legs 0 | 100 0 | 140 0 | 180 0 | bnb 0 | doubles -
    """,
    """
        case: figures-attempts-straight-out
        # Straight Out: 41 is no attempt; 25 (Single Bull), 24 and 20 are.
        setup: 101 legs=1 sets=- in=straight out=straight starter=A
        darts M T20 S16 -> ok
        darts M M M -> ok
        darts S1 M S4 -> ok
        darts M M M -> ok
        dart S20 -> ok
        confirm -> ok
        expect:
        phase finished | set - | leg 1 | starter A | turn - | visit S20 =20 | winner A | route -
        last B M M M =0
        A remaining 0 legs 1 sets 0 in yes | avg de 43,29 en 43.29 es 43,29
        B remaining 101 legs 0 sets 0 in no | avg de 0,00 en 0.00 es 0,00
        a figures | f9 de 43,29 en 43.29 es 43,29 | co 1/4 de 25,00_% en 25.00% es 25,00_% | hc 20 | bl 7 | legs 1 | 100 0 | 140 0 | 180 0 | bnb 0 | doubles -
        b figures | f9 de 0,00 en 0.00 es 0,00 | co 0/0 - | hc - | bl - | legs 0 | 100 0 | 140 0 | 180 0 | bnb 0 | doubles -
    """,
    """
        case: figures-checkout-rate-halfway
        # A leaves 40, then misses 31 times at Double 20 and hits with the 32nd attempt:
        # 1 / 32 is exactly 3.125 %, which rounds up to 3.13 %.
        setup: 101 legs=1 sets=- in=straight out=double starter=A
        darts M T20 S1 -> ok
        darts M M M -> ok
        darts M M M -> ok
        darts M M M -> ok
        darts M M M -> ok
        darts M M M -> ok
        darts M M M -> ok
        darts M M M -> ok
        darts M M M -> ok
        darts M M M -> ok
        darts M M M -> ok
        darts M M M -> ok
        darts M M M -> ok
        darts M M M -> ok
        darts M M M -> ok
        darts M M M -> ok
        darts M M M -> ok
        darts M M M -> ok
        darts M M M -> ok
        darts M M M -> ok
        darts M M M -> ok
        darts M M M -> ok
        darts M D20 -> ok
        confirm -> ok
        expect:
        phase finished | set - | leg 1 | starter A | turn - | visit M D20 =40 | winner A | route -
        last B M M M =0
        A remaining 0 legs 1 sets 0 in yes | avg de 8,66 en 8.66 es 8,66
        B remaining 101 legs 0 sets 0 in no | avg de 0,00 en 0.00 es 0,00
        a figures | f9 de 20,33 en 20.33 es 20,33 | co 1/32 de 3,13_% en 3.13% es 3,13_% | hc 40 | bl 35 | legs 1 | 100 0 | 140 0 | 180 0 | bnb 0 | doubles D20 1/32
        b figures | f9 de 0,00 en 0.00 es 0,00 | co 0/0 - | hc - | bl - | legs 0 | 100 0 | 140 0 | 180 0 | bnb 0 | doubles -
    """,
    """
        case: figures-counts-and-best-leg
        # A: a 180, a Bust on the second Dart, a Checkout of 121 that counts as 100+; Best Leg 9 with the Bust.
        # B: a 140, then T20 T20 T20 that busts and counts as no 180.
        setup: 301 legs=1 sets=- in=straight out=double starter=A
        darts T20 T20 T20 -> ok
        darts T20 T20 S20 -> ok
        darts T20 T20 -> ok
        darts T20 T20 T20 -> ok
        darts T20 T17 D5 -> ok
        confirm -> ok
        expect:
        phase finished | set - | leg 1 | starter A | turn - | visit T20 T17 D5 =121 | winner A | route -
        last B T20 T20 T20 bust
        A remaining 0 legs 1 sets 0 in yes | avg de 100,33 en 100.33 es 100,33
        B remaining 161 legs 0 sets 0 in yes | avg de 70,00 en 70.00 es 70,00
        a figures | f9 de 100,33 en 100.33 es 100,33 | co 1/1 de 100,00_% en 100.00% es 100,00_% | hc 121 | bl 9 | legs 1 | 100 1 | 140 0 | 180 1 | bnb 0 | doubles D5 1/1
        b figures | f9 de 70,00 en 70.00 es 70,00 | co 0/0 - | hc - | bl - | legs 0 | 100 0 | 140 1 | 180 0 | bnb 0 | doubles -
    """,
    """
        case: figures-bed-and-breakfast
        # A's Bed and Breakfast before the In Rule scores nothing but counts; B's comes in another order.
        setup: 501 legs=1 sets=- in=double out=double starter=A
        darts S20 S5 S1 -> ok
        darts D20 T20 T20 -> ok
        darts D1 S20 S20 -> ok
        darts S5 S1 S20 -> ok
        abandon -> ok
        expect:
        phase abandoned | set - | leg 1 | starter A | turn - | visit - | winner - | route -
        last B S5 S1 S20 =26
        A remaining 459 legs 0 sets 0 in yes | avg de 21,00 en 21.00 es 21,00
        B remaining 315 legs 0 sets 0 in yes | avg de 93,00 en 93.00 es 93,00
        a figures | f9 de 21,00 en 21.00 es 21,00 | co 0/0 - | hc - | bl - | legs 0 | 100 0 | 140 0 | 180 0 | bnb 1 | doubles -
        b figures | f9 de 93,00 en 93.00 es 93,00 | co 0/0 - | hc - | bl - | legs 0 | 100 0 | 140 1 | 180 0 | bnb 1 | doubles -
    """,
).map { it.trimIndent() }

class GoldenCasesTest {
    @Test
    fun everyGoldenCaseMatches() {
        val failures = GOLDEN_CASES.mapNotNull { checkGoldenCase(it) }
        if (failures.isNotEmpty()) fail(failures.joinToString("\n\n"))
    }
}
