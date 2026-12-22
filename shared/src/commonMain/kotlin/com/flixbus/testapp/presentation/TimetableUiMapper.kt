package com.flixbus.testapp.presentation

import com.flixbus.testapp.domain.Departure
import com.flixbus.testapp.domain.StationTimetable
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format
import kotlinx.datetime.format.char
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

private val timeFormat = LocalTime.Format {
    hour()
    char(':')
    minute()
}

internal fun StationTimetable.toContent(): TimetableUiState.Content {
    return TimetableUiState.Content(
        stationName = stationName,
        timeZoneId = timeZone.id,
        departures = departures.map { it.toUiModel(timeZone) },
    )
}

private fun Departure.toUiModel(timeZone: TimeZone): DepartureUiModel {
    return DepartureUiModel(
        id = id,
        lineCode = lineCode,
        direction = direction,
        departureTime = scheduledTime.formatTime(timeZone),
        delayedDepartureTime = estimatedTime
            ?.takeIf { it - scheduledTime >= 1.minutes }
            ?.formatTime(timeZone),
    )
}

// Always the station's zone, never the device's: a requirement of the brief.
private fun Instant.formatTime(timeZone: TimeZone): String {
    return toLocalDateTime(timeZone).time.format(timeFormat)
}
