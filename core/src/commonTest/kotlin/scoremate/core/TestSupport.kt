package scoremate.core

import kotlin.test.assertIs
import kotlin.test.fail

/** Setup used by most tests: Side A (Player a) against Side B (Player b), A starts. */
fun setup(
    startScore: Int = 501,
    legsToWin: Int = 3,
    setsToWin: Int? = null,
    inRule: InRule = InRule.Straight,
    outRule: OutRule = OutRule.Double,
    starter: String = "A",
) = MatchSetup(startScore, legsToWin, setsToWin, inRule, outRule, listOf(Side("A", "a"), Side("B", "b")), starter)

fun start(setup: MatchSetup = setup()): Match = assertIs<StartResult.Started>(Match.start(setup)).match

/** Applies intents that must all be accepted. */
fun Match.play(vararg intents: Intent): Match = intents.fold(this) { match, intent ->
    when (val result = match.apply(intent)) {
        is ApplyResult.Accepted -> result.match
        is ApplyResult.Rejected -> fail("$intent was rejected with ${result.reason}")
    }
}

/** A Dart entered with Keypad input, which carries no position. */
fun keypad(dart: Dart, at: Long = 0) = Intent.ThrowDart(dart, InputMethod.Keypad, null, at)

/** A Dart entered with Board input at ([x], [y]). */
fun board(dart: Dart, x: Int, y: Int, at: Long = 0) = Intent.ThrowDart(dart, InputMethod.Board, BoardPosition(x, y), at)

val undo = Intent.Undo(at = 0)

val confirm = Intent.ConfirmCheckout(at = 0)

val abandon = Intent.Abandon(at = 0)

fun Match.darts(vararg darts: Dart): Match = play(*darts.map { keypad(it) }.toTypedArray())

fun Match.rejectionOf(intent: Intent): RejectionReason = assertIs<ApplyResult.Rejected>(apply(intent)).reason

fun t(n: Int) = Dart.treble(n)

fun d(n: Int) = Dart.double(n)

fun s(n: Int) = Dart.single(n)

val miss = Dart.MISS
