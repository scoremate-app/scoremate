package scoremate.app

import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.stringResource
import scoremate.app.resources.Res
import scoremate.app.resources.miss
import scoremate.core.Dart
import scoremate.core.Ring

/**
 * A Dart in the notation of the route list (design 7): 20, D20, T20, 25, Bullseye; or `null` for a
 * Miss, whose word depends on the language.
 */
fun notation(dart: Dart): String? = when {
    dart.isMiss -> null
    dart == Dart.BULLSEYE -> "Bullseye"
    dart == Dart.SINGLE_BULL -> "25"
    dart.ring == Ring.Double -> "D${dart.segment}"
    dart.ring == Ring.Treble -> "T${dart.segment}"
    else -> dart.segment.toString()
}

@Composable
fun Dart.text(): String = notation(this) ?: stringResource(Res.string.miss)
