package com.flixbus.testapp.domain

import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours

class GetUpcomingDeparturesUseCase(
    private val repository: TimetableRepository,
    private val clock: Clock = Clock.System,
) {
    suspend operator fun invoke(): StationTimetable {
        val now = clock.now()
        val timetable = repository.getDepartures(from = now, to = now + WINDOW)
        return timetable.copy(departures = timetable.departures.sortedBy { it.scheduledTime })
    }

    private companion object {
        val WINDOW = 2.hours
    }
}
