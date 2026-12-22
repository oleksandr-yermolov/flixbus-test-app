package com.flixbus.testapp.logging

internal enum class LogLevel { INFO, WARN, ERROR }

/** Logcat on Android, the system log on iOS. Secrets are removed before anything is written. */
internal class PlatformLogger : AppLogger {
    override fun info(tag: String, message: String) {
        write(LogLevel.INFO, tag, message, null)
    }

    override fun warn(tag: String, message: String, throwable: Throwable?) {
        write(LogLevel.WARN, tag, message, throwable)
    }

    override fun error(tag: String, message: String, throwable: Throwable?) {
        write(LogLevel.ERROR, tag, message, throwable)
    }

    private fun write(level: LogLevel, tag: String, message: String, throwable: Throwable?) {
        val text = if (throwable == null) message else "$message\n${throwable.stackTraceToString()}"
        writePlatformLog(level, tag, redactSecrets(text))
    }
}

// Ktor exceptions include the request URL, and the API key travels in it as a query parameter.
private val apiKeyParameter = Regex("""(apiKey=)[^&\s)"]+""", RegexOption.IGNORE_CASE)

internal fun redactSecrets(text: String): String = text.replace(apiKeyParameter, "$1***")

internal expect fun writePlatformLog(level: LogLevel, tag: String, message: String)
