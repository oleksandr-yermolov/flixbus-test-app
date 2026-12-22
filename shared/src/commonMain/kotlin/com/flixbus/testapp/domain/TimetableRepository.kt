package com.flixbus.testapp.domain

import kotlin.time.Instant

interface TimetableRepository {
    suspend fun getDepartures(from: Instant, to: Instant): StationTimetable
}
