package scoremate.app

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.runtime.Composable

/**
 * Hides the status and navigation bars while it is in the composition; a swipe from the edge shows
 * them briefly (match-screen spec, "Full height in landscape").
 */
@Composable
expect fun HideSystemBars()

/**
 * Makes the window follow the app's look: system bar icons that can be read on it, and the theme's
 * `surface` behind everything, so that no other colour shows through while rotating or resizing.
 */
@Composable
expect fun WindowFollowsLook(dark: Boolean)

/** The room the system bars take when they are visible, whether or not they are right now. */
@get:Composable
expect val systemBarsWhenVisible: WindowInsets
