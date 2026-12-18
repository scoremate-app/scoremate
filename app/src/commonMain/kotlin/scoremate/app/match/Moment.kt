package scoremate.app.match

import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import kotlinx.coroutines.delay
import scoremate.core.MatchState
import scoremate.core.Phase

/** How the app reacts when something happens (moments spec, docs/design/moments.md). */
enum class Moment { Bust, LegWon, OneEighty, MatchWon }

/**
 * The reaction to the input that was just accepted: a light tick, or a [moment]. Each has its own
 * [number], so the same Moment twice in a row plays twice.
 */
data class Feedback(
    val number: Int,
    val moment: Moment?,
    /** The screen has taken it up, so a recreated screen does not repeat it. */
    val played: Boolean = false,
)

/**
 * The Moment of an accepted Dart that led from [before] to [after], or `null`: the first that applies
 * of Bust, Leg won and 180 (moments spec, "What triggers a Moment"). Match won is not a Dart's
 * Moment; confirming the Checkout triggers it.
 */
fun momentOf(before: MatchState, after: MatchState): Moment? {
    if (after.phase == Phase.AwaitingConfirmation || after.currentVisit.isNotEmpty()) return null
    val visit = after.lastVisit ?: return null
    return when {
        visit.busted -> Moment.Bust
        after.legNumber != before.legNumber || after.setNumber != before.setNumber -> Moment.LegWon
        visit.points == MAX_VISIT_POINTS -> Moment.OneEighty
        else -> null
    }
}

private const val MAX_VISIT_POINTS = 180

/** One of the system's ready-made effects, [delayMillis] after the one before it. */
private data class Effect(val type: HapticFeedbackType, val delayMillis: Long = 0)

/**
 * The haptics (design 9): only ready-made effects, so the app needs no vibration permission, and the
 * phone's own touch feedback setting applies. These numbers are tuned on the phone.
 */
private fun effectsOf(moment: Moment?): List<Effect> = when (moment) {
    null -> listOf(Effect(HapticFeedbackType.SegmentTick))
    Moment.Bust -> listOf(Effect(HapticFeedbackType.Reject))
    Moment.LegWon -> listOf(Effect(HapticFeedbackType.Confirm))
    Moment.OneEighty -> listOf(
        Effect(HapticFeedbackType.LongPress),
        Effect(HapticFeedbackType.LongPress, 90),
        Effect(HapticFeedbackType.LongPress, 90),
        Effect(HapticFeedbackType.Confirm, 90),
    )
    Moment.MatchWon -> listOf(
        Effect(HapticFeedbackType.Confirm),
        Effect(HapticFeedbackType.LongPress, 140),
        Effect(HapticFeedbackType.LongPress, 140),
    )
}

/** Gives the haptic of [moment], or the light tick of an ordinary Dart for `null`. */
suspend fun HapticFeedback.perform(moment: Moment?) {
    for (effect in effectsOf(moment)) {
        if (effect.delayMillis > 0) delay(effect.delayMillis)
        performHapticFeedback(effect.type)
    }
}
