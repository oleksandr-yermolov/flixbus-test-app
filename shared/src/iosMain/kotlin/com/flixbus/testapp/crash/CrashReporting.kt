package com.flixbus.testapp.crash

import com.flixbus.testapp.logging.redactSecrets
import kotlin.experimental.ExperimentalNativeApi

interface CrashReporter {
    fun recordFatalException(type: String, message: String, stackFrames: List<String>)
}

/**
 * Call once at app start. An uncaught Kotlin exception ends the app with abort(), which Crashlytics
 * records without the exception's type or message, so this records them first.
 */
@OptIn(ExperimentalNativeApi::class)
fun reportUnhandledExceptions(crashReporter: CrashReporter) {
    installCrashHook(crashReporter) { terminateWithUnhandledException(it) }
}

@OptIn(ExperimentalNativeApi::class)
internal fun installCrashHook(crashReporter: CrashReporter, terminate: (Throwable) -> Unit) {
    setUnhandledExceptionHook { throwable ->
        crashReporter.recordFatalException(
            type = throwable::class.qualifiedName ?: "Throwable",
            message = redactSecrets(throwable.message.orEmpty()),
            stackFrames = redactSecrets(throwable.stackTraceToString())
                .lines()
                .drop(1) // the "Type: message" line
                .map(String::trim)
                .filter(String::isNotEmpty),
        )
        // An uncaught coroutine exception only ends the app if the hook does it; without this the app
        // would keep running in a broken state.
        terminate(throwable)
    }
}
