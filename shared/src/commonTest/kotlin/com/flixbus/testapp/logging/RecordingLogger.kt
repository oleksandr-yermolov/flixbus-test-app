package com.flixbus.testapp.logging

class RecordingLogger : AppLogger {
    val entries = mutableListOf<String>()

    override fun info(tag: String, message: String) {
        entries += "I/$tag: $message"
    }

    override fun warn(tag: String, message: String, throwable: Throwable?) {
        entries += "W/$tag: $message"
    }

    override fun error(tag: String, message: String, throwable: Throwable?) {
        entries += "E/$tag: $message"
    }
}
