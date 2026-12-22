package com.flixbus.testapp.data

import com.flixbus.testapp.data.network.DeparturesResponse
import com.flixbus.testapp.data.network.RideDto
import com.flixbus.testapp.domain.Departure
import com.flixbus.testapp.domain.StationTimetable
import kotlinx.datetime.TimeZoneContext
import kotlin.time.Instant

internal fun DeparturesResponse.toDomain(): StationTimetable {
    return StationTimetable(
        stationName = station.name,
        timeZone = TimeZoneContext.System.get(station.timezone),
        departures = rides.map { it.toDomain() },
    )
}

private fun RideDto.toDomain(): Departure {
    return Departure(
        id = id,
        lineCode = line.code,
        direction = line.direction,
        scheduledTime = Instant.parse(status.scheduledTimestamp),
        estimatedTime = status.deviation?.deviationTimestamp?.let(Instant::parseOrNull),
    )
}
