package scoremate.app

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.runtime.Composable

/**
 * Hides the status and navigation bars while it is in the composition; a swipe from the edge shows
 * them briefly (match-screen spec, "Full height in landscape").
 */
@Composable
expect fun HideSystemBars()

/** The room the system bars take when they are visible, whether or not they are right now. */
@get:Composable
expect val systemBarsWhenVisible: WindowInsets
