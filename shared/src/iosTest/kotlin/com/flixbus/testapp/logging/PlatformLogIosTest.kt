package com.flixbus.testapp.logging

import kotlin.test.Test

class PlatformLogIosTest {

    @Test
    fun writesMessagesContainingFormatSpecifiers() {
        writePlatformLog(LogLevel.INFO, "PlatformLogIosTest", "100% done, %@ %s %d are not format arguments")
        PlatformLogger().error("PlatformLogIosTest", "failure", IllegalStateException("50% broken"))
    }
}
