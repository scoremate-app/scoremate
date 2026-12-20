package scoremate.android

import android.app.Application
import kotlin.random.Random
import kotlinx.coroutines.Dispatchers
import scoremate.app.AppGraph
import scoremate.store.androidDriver

/** Holds the one [AppGraph] of the process, so the database is opened once. */
class ScoreMateApplication : Application() {
    val graph: AppGraph by lazy {
        AppGraph(
            driver = androidDriver(this),
            clock = System::currentTimeMillis,
            random = Random.Default,
            io = Dispatchers.IO,
            version = packageManager.getPackageInfo(packageName, 0).versionName.orEmpty(),
            // Made by Licensee (build.gradle.kts).
            libraryReport = { assets.open("app/cash/licensee/artifacts.json").bufferedReader().use { it.readText() } },
        )
    }
}
