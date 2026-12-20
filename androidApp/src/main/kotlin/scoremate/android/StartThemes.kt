package scoremate.android

import android.app.Activity
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.annotation.StyleRes
import scoremate.store.Brightness
import scoremate.store.ColorTheme
import scoremate.store.Look

/**
 * Tells Android which start picture to draw the next time, before any code of the app runs
 * (settings-and-colours, design 3). Before Android 12 there is nothing to tell.
 */
fun Activity.startNextTimeWith(look: Look) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) splashScreen.setSplashScreenTheme(startTheme(look))
}

@RequiresApi(Build.VERSION_CODES.S)
@StyleRes
private fun startTheme(look: Look): Int = when (look.color) {
    ColorTheme.Indigo -> look.brightness.pick(R.style.Start_Indigo_System, R.style.Start_Indigo_Dark, R.style.Start_Indigo_Light)
    ColorTheme.Green -> look.brightness.pick(R.style.Start_Green_System, R.style.Start_Green_Dark, R.style.Start_Green_Light)
    ColorTheme.Amber -> look.brightness.pick(R.style.Start_Amber_System, R.style.Start_Amber_Dark, R.style.Start_Amber_Light)
    ColorTheme.Slate -> look.brightness.pick(R.style.Start_Slate_System, R.style.Start_Slate_Dark, R.style.Start_Slate_Light)
}

private fun Brightness.pick(system: Int, dark: Int, light: Int): Int = when (this) {
    Brightness.System -> system
    Brightness.Dark -> dark
    Brightness.Light -> light
}
