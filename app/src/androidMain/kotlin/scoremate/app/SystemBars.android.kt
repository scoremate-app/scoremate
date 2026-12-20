package scoremate.app

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import android.view.View
import android.view.ViewGroup
import android.view.Window
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.systemBarsIgnoringVisibility
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.graphics.drawable.toDrawable
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.children

@Composable
actual fun HideSystemBars() {
    val view = LocalView.current
    DisposableEffect(view) {
        val window = view.context.activity()?.window ?: return@DisposableEffect onDispose {}
        val controller = WindowCompat.getInsetsController(window, view)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
        window.barIcons.overVeil = true
        onDispose {
            controller.show(WindowInsetsCompat.Type.systemBars())
            window.barIcons.overVeil = false
        }
    }
}

@Composable
actual fun WindowFollowsLook(dark: Boolean) {
    val view = LocalView.current
    val surface = MaterialTheme.colorScheme.surface.toArgb()
    SideEffect {
        val window = view.context.activity()?.window ?: return@SideEffect
        window.setBackgroundDrawable(surface.toDrawable())
        window.barIcons.onLight = !dark
    }
}

/**
 * Sets the colour of the bars' icons. At every change of the configuration, enableEdgeToEdge puts back the
 * style it was first called with, through a view in the window. This hidden view comes after that one, so
 * it is told after it and has the last word.
 */
@SuppressLint("ViewConstructor")
private class BarIcons(private val window: Window) : View(window.context) {
    /** Whether the app's surfaces are light. */
    var onLight = false
        set(value) {
            field = value
            apply()
        }

    /** Whether the bars are hidden. Android lays a dark veil under swiped-in ones, so they need light icons. */
    var overVeil = false
        set(value) {
            field = value
            apply()
        }

    init {
        visibility = GONE
    }

    override fun onConfigurationChanged(newConfig: Configuration) = apply()

    private fun apply() {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.isAppearanceLightStatusBars = onLight && !overVeil
        controller.isAppearanceLightNavigationBars = onLight && !overVeil
    }
}

private val Window.barIcons: BarIcons
    get() {
        val decor = decorView as ViewGroup
        return decor.children.filterIsInstance<BarIcons>().firstOrNull() ?: BarIcons(this).also(decor::addView)
    }

@OptIn(ExperimentalLayoutApi::class)
@get:Composable
actual val systemBarsWhenVisible: WindowInsets
    get() = WindowInsets.systemBarsIgnoringVisibility

private tailrec fun Context.activity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.activity()
    else -> null
}
