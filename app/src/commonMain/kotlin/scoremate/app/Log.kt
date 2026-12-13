package scoremate.app

/** Writes a line to the device's local log. Nothing ever leaves the device. */
expect fun logWarning(tag: String, message: String)
