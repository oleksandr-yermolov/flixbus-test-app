package com.flixbus.testapp.data

import com.flixbus.testapp.data.network.DeparturesResponse
import com.flixbus.testapp.domain.StationTimetable
import com.flixbus.testapp.domain.TimetableRepository
import com.flixbus.testapp.logging.AppLogger
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import kotlin.time.Instant

internal class TimetableRepositoryImpl(
    private val client: HttpClient,
    private val logger: AppLogger,
) : TimetableRepository {

    override suspend fun getDepartures(from: Instant, to: Instant): StationTimetable {
        val timetable = client.get("gis/v2/timetable/$STATION_ID/departures") {
            parameter("from", from.toString())
            parameter("to", to.toString())
            parameter("apiKey", ApiConfig.API_KEY)
        }.body<DeparturesResponse>().toDomain()
        logger.info(TAG, "Loaded ${timetable.departures.size} departures for ${timetable.stationName} ($from to $to)")
        return timetable
    }

    private companion object {
        const val STATION_ID = "dcbaaee6-9603-11e6-9066-549f350fcb0c" // Berlin central bus station
        const val TAG = "TimetableRepository"
    }
}
