package com.flixbus.testapp.data

import com.flixbus.testapp.data.network.configureApi
import com.flixbus.testapp.data.network.deviceLanguageTag
import com.flixbus.testapp.domain.Departure
import com.flixbus.testapp.logging.RecordingLogger
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.ResponseException
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import kotlin.time.Instant

class TimetableRepositoryImplTest {

    private val from = Instant.parse("2026-12-21T15:02:12.485Z")
    private val to = Instant.parse("2026-12-21T17:02:12.485Z")
    private var lastRequest: HttpRequestData? = null
    private val logger = RecordingLogger()

    private fun repository(body: String, status: HttpStatusCode = HttpStatusCode.OK): TimetableRepositoryImpl {
        val engine = MockEngine { request ->
            lastRequest = request
            respond(body, status, headersOf(HttpHeaders.ContentType, "application/json"))
        }
        return TimetableRepositoryImpl(HttpClient(engine) { configureApi() }, logger)
    }

    @Test
    fun mapsResponseToDomain() = runTest {
        val timetable = repository(RESPONSE).getDepartures(from, to)

        assertEquals("Berlin central bus station", timetable.stationName)
        assertEquals("Europe/Berlin", timetable.timeZone.id)
        assertEquals(
            listOf(
                Departure(
                    id = "late-ride",
                    lineCode = "N3216",
                    direction = "Kyiv (Central Bus Station)",
                    scheduledTime = Instant.parse("2026-12-21T14:40:00Z"),
                    estimatedTime = Instant.parse("2026-12-21T19:07:54Z"),
                ),
                Departure(
                    id = "no-realtime-ride",
                    lineCode = "060",
                    direction = "Bremen Fernbusterminal",
                    scheduledTime = Instant.parse("2026-12-21T15:10:00Z"),
                    estimatedTime = null,
                ),
            ),
            timetable.departures,
        )
        assertTrue(logger.entries.single().startsWith("I/TimetableRepository: Loaded 2 departures"))
    }

    @Test
    fun requestsStationDeparturesForTheWindow() = runTest {
        repository(RESPONSE).getDepartures(from, to)

        val url = lastRequest!!.url
        assertEquals("global.api.flixbus.com", url.host)
        assertEquals("/gis/v2/timetable/dcbaaee6-9603-11e6-9066-549f350fcb0c/departures", url.encodedPath)
        assertEquals("2026-12-21T15:02:12.485Z", url.parameters["from"])
        assertEquals("2026-12-21T17:02:12.485Z", url.parameters["to"])
        assertTrue(!url.parameters["apiKey"].isNullOrBlank())
        assertEquals(deviceLanguageTag(), lastRequest!!.headers[HttpHeaders.AcceptLanguage])
    }

    @Test
    fun missingRidesMeansNoDepartures() = runTest {
        val body = """{"station": {"name": "Berlin central bus station", "timezone": "Europe/Berlin"}}"""

        assertEquals(emptyList(), repository(body).getDepartures(from, to).departures)
    }

    @Test
    fun throwsOnHttpError() = runTest {
        val repository = repository("Missing or invalid api-key", HttpStatusCode.Unauthorized)

        assertFailsWith<ResponseException> { repository.getDepartures(from, to) }
    }

    private companion object {
        // Trimmed from a real response; extra and null fields kept to cover lenient parsing.
        const val RESPONSE = """
        {
          "rides": [
            {
              "id": "late-ride",
              "status": {
                "segment": null,
                "has_arrived_at_next_stop": false,
                "deviation": {
                  "deviation_timestamp": "2026-12-21T19:07:54Z",
                  "deviation_seconds": 16074,
                  "reason": null,
                  "deviation_class": "LATE",
                  "deviation_type": "ESTIMATED"
                },
                "scheduled_timestamp": "2026-12-21T14:40:00Z"
              },
              "line": {
                "code": "N3216",
                "direction": "Kyiv (Central Bus Station)",
                "name": "Berlin - Kyiv",
                "trip_number": 1,
                "means_of_transport": "BUS",
                "brand": null
              },
              "calls": [],
              "vehicle": {"id": "x", "type": "BUS", "license_plate": null}
            },
            {
              "id": "no-realtime-ride",
              "status": {"deviation": null, "scheduled_timestamp": "2026-12-21T15:10:00Z"},
              "line": {"code": "060", "direction": "Bremen Fernbusterminal"}
            }
          ],
          "station": {
            "id": "dcbaaee6-9603-11e6-9066-549f350fcb0c",
            "name": "Berlin central bus station",
            "timezone": "Europe/Berlin",
            "coordinates": {"latitude": 52.507171, "longitude": 13.279399}
          }
        }
        """
    }
}
