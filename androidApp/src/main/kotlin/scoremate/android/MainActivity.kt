package scoremate.android

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.ViewTreeObserver
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch
import scoremate.app.App

/** The single activity. It holds no screens; they all live in the `app` module. */
class MainActivity : ComponentActivity() {
    private var ready = false

    override fun onCreate(savedInstanceState: Bundle?) {
        // Transparent bars without a scrim. The colour of their icons follows the app's look (App).
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        val look = (application as ScoreMateApplication).graph.look
        look.load()
        setContent { App((application as ScoreMateApplication).graph, onReady = { ready = true }) }
        holdFirstFrame()
        // With every choice, and at every start: a restored backup brings the choice, but not Android's note of it.
        lifecycleScope.launch { look.look.filterNotNull().collect { startNextTimeWith(it) } }
    }

    /** Keeps the phone's start picture until the app is composed in the chosen look (design 3). */
    private fun holdFirstFrame() {
        val content = findViewById<View>(android.R.id.content)
        content.viewTreeObserver.addOnPreDrawListener(
            object : ViewTreeObserver.OnPreDrawListener {
                override fun onPreDraw(): Boolean {
                    if (ready) content.viewTreeObserver.removeOnPreDrawListener(this)
                    return ready
                }
            },
        )
    }
}
