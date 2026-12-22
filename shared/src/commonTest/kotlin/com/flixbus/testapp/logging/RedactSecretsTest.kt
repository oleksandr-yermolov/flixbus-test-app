package com.flixbus.testapp.logging

import kotlin.test.Test
import kotlin.test.assertEquals

class RedactSecretsTest {

    @Test
    fun removesApiKeyFromKtorErrorMessage() {
        val message = "Client request(GET https://global.api.flixbus.com/gis/departures?from=a&to=b&apiKey=test-key-123) invalid: 401"

        assertEquals(
            "Client request(GET https://global.api.flixbus.com/gis/departures?from=a&to=b&apiKey=***) invalid: 401",
            redactSecrets(message),
        )
    }

    @Test
    fun keepsParametersAfterTheKey() {
        assertEquals("?apiKey=***&from=a", redactSecrets("?apiKey=test-key-123&from=a"))
    }

    @Test
    fun leavesTextWithoutSecretsUnchanged() {
        assertEquals("Loaded 17 departures", redactSecrets("Loaded 17 departures"))
    }
}
