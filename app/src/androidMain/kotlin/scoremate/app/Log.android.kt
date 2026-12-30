package scoremate.app

import android.util.Log

actual fun logWarning(tag: String, message: String) {
    Log.w(tag, message)
}

actual fun logInfo(tag: String, message: String) {
    Log.i(tag, message)
}
