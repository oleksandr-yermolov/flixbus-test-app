package com.flixbus.testapp.crash

import kotlin.experimental.ExperimentalNativeApi
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalNativeApi::class)
class CrashReportingIosTest {

    private class Recorded(val type: String, val message: String, val stackFrames: List<String>)

    private val recorded = mutableListOf<Recorded>()
    private val crashReporter = object : CrashReporter {
        override fun recordFatalException(type: String, message: String, stackFrames: List<String>) {
            recorded += Recorded(type, message, stackFrames)
        }
    }

    @AfterTest
    fun removeHook() {
        setUnhandledExceptionHook(null)
    }

    private val terminated = mutableListOf<Throwable>()

    @Test
    fun uncaughtKotlinExceptionIsRecordedWithoutSecretsThenEndsTheApp() {
        installCrashHook(crashReporter) { terminated += it }

        // Runs the hook the way an uncaught exception would, without ending the test process.
        val exception = IllegalStateException("crash at https://host/x?apiKey=test-key-123")
        processUnhandledException(exception)

        val crash = recorded.single()
        assertEquals("kotlin.IllegalStateException", crash.type)
        assertEquals("crash at https://host/x?apiKey=***", crash.message)
        assertTrue(crash.stackFrames.isNotEmpty())
        assertTrue(crash.stackFrames.none { "test-key-123" in it })
        assertEquals(listOf<Throwable>(exception), terminated)
    }
}
