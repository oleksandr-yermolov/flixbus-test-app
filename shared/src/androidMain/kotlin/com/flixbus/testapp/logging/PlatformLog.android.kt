package com.flixbus.testapp.logging

import android.util.Log

internal actual fun writePlatformLog(level: LogLevel, tag: String, message: String) {
    val priority = when (level) {
        LogLevel.INFO -> Log.INFO
        LogLevel.WARN -> Log.WARN
        LogLevel.ERROR -> Log.ERROR
    }
    Log.println(priority, tag, message)
}
