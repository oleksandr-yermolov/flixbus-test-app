package com.flixbus.testapp.data.network

import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.header
import io.ktor.http.HttpHeaders
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

private const val BASE_URL = "https://global.api.flixbus.com/"
private const val REQUEST_TIMEOUT_MS = 15_000L

fun createHttpClient(): HttpClient = HttpClient { configureApi() }

// Separate from createHttpClient so tests can apply it to a MockEngine.
internal fun HttpClientConfig<*>.configureApi() {
    expectSuccess = true
    install(HttpTimeout) {
        requestTimeoutMillis = REQUEST_TIMEOUT_MS
    }
    install(ContentNegotiation) {
        json(Json { ignoreUnknownKeys = true }) // the API sends many fields the app doesn't use
    }
    defaultRequest {
        url(BASE_URL)
        header(HttpHeaders.AcceptLanguage, deviceLanguageTag())
    }
}
