package scoremate.app

/** Writes a line to the device's local log. Nothing ever leaves the device. */
expect fun logWarning(tag: String, message: String)

/** Writes an information line to the device's local log, such as how long a page took. Nothing leaves the device. */
expect fun logInfo(tag: String, message: String)
