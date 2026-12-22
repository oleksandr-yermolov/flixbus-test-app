package com.flixbus.testapp.logging

import platform.Foundation.NSLog

internal actual fun writePlatformLog(level: LogLevel, tag: String, message: String) {
    // "%" is doubled so the text itself is never read as format specifiers.
    NSLog("${level.name} $tag: $message".replace("%", "%%"))
}
