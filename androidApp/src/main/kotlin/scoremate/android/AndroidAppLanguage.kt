package scoremate.android

import android.app.Activity
import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Build
import android.os.LocaleList
import android.view.ViewTreeObserver
import androidx.annotation.RequiresApi
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import scoremate.app.AppLanguage
import scoremate.app.chosenLanguageOf
import scoremate.app.languageToHandOver
import scoremate.app.tagOf
import scoremate.core.Language

/**
 * The app's language on Android (app-language, design 1 and 2). From Android 13 on it is Android's own
 * per-app language and nothing else, so the app and Android's settings always agree. Android 8 to 12 have
 * no such setting: there the choice is a preferences file of one key, applied to the activity before it
 * has resources.
 */
class AndroidAppLanguage(private val activity: Activity) : AppLanguage {
    private val _chosen = MutableStateFlow(read(activity))
    override val chosen: StateFlow<Language?> = _chosen.asStateFlow()

    /** Reads the choice again: on Android 13 and later it may have been changed in Android's settings. */
    fun refresh() {
        _chosen.value = read(activity)
    }

    override fun choose(language: Language?) {
        _chosen.value = language
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Android changes the configuration in place (configChanges), so nothing on the screen closes.
            localeManager(activity).applicationLocales = if (language == null) LocaleList.getEmptyLocaleList() else LocaleList.forLanguageTags(tagOf(language))
        } else {
            // apply() changes the value in memory at once, so the rebuilt activity reads it already.
            preferences(activity).edit().apply { if (language == null) remove(KEY) else putString(KEY, tagOf(language)) }.apply()
            // The override can be set only once per activity, so it is built anew.
            recreateOnceFocused()
        }
    }

    /**
     * Rebuilds the activity once its window has the focus again. The choice comes from the menu, whose
     * pop-up has the focus until it is gone; rebuilt before that, Android 12 left the focus on the removed
     * pop-up, and the next Back made the app not respond (seen on the emulator, app-language task 3.1).
     */
    private fun recreateOnceFocused() {
        val decor = activity.window.decorView
        if (decor.hasWindowFocus()) {
            activity.recreate()
            return
        }
        decor.viewTreeObserver.addOnWindowFocusChangeListener(
            object : ViewTreeObserver.OnWindowFocusChangeListener {
                override fun onWindowFocusChanged(hasFocus: Boolean) {
                    if (!hasFocus) return
                    decor.viewTreeObserver.removeOnWindowFocusChangeListener(this)
                    activity.recreate()
                }
            },
        )
    }

    companion object {
        private const val FILE = "app_language"
        private const val KEY = "language"

        /** The chosen language, or `null` for System. */
        fun read(context: Context): Language? =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                chosenLanguageOf(localeManager(context).applicationLocales.get(0)?.toLanguageTag())
            } else {
                chosenLanguageOf(preferences(context).getString(KEY, null))
            }

        /**
         * Below Android 13, from `attachBaseContext`: gives [activity] the chosen language before it has
         * resources, so its configuration (also on rotation), Compose's texts and numbers all follow it.
         * With System it puts back the phone's languages, which an earlier choice in this process replaced.
         */
        fun applyBeforeResources(activity: Activity, base: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) return
            val language = chosenLanguageOf(preferences(base).getString(KEY, null))
            if (language == null) {
                LocaleList.setDefault(Resources.getSystem().configuration.locales)
                return
            }
            val locale = Locale.forLanguageTag(tagOf(language))
            LocaleList.setDefault(LocaleList(locale))
            activity.applyOverrideConfiguration(Configuration().apply { setLocale(locale) })
        }

        /**
         * Below Android 13, from `onConfigurationChanged` before `super`: Android sets the default locale
         * back to the phone's with every configuration change, also on rotation (app-language, design 2).
         * Compose's texts take their language from it.
         */
        fun keepDefault(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) return
            val language = chosenLanguageOf(preferences(context).getString(KEY, null)) ?: return
            LocaleList.setDefault(LocaleList(Locale.forLanguageTag(tagOf(language))))
        }

        /**
         * From Android 13 on, once after the phone was updated: a language kept in the file becomes
         * Android's per-app language, unless Android has one already. Then the file is deleted.
         */
        fun handOver(context: Context) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
            val preferences = preferences(context)
            if (!preferences.contains(KEY)) return
            val manager = localeManager(context)
            languageToHandOver(preferences.getString(KEY, null), manager.applicationLocales.toLanguageTags())
                ?.let { manager.applicationLocales = LocaleList.forLanguageTags(tagOf(it)) }
            context.deleteSharedPreferences(FILE)
        }

        private fun preferences(context: Context) = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)

        @RequiresApi(Build.VERSION_CODES.TIRAMISU)
        private fun localeManager(context: Context): LocaleManager = context.getSystemService(LocaleManager::class.java)
    }
}
