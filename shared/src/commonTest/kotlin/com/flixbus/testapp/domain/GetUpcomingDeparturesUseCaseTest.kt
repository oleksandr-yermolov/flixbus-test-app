package com.flixbus.testapp.domain

import kotlinx.coroutines.test.runTest
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Clock
import kotlin.time.Instant

class GetUpcomingDeparturesUseCaseTest {

    private val now = Instant.parse("2026-12-21T15:02:12Z")
    private val fixedClock = object : Clock {
        override fun now() = now
    }

    @Test
    fun requestsTheNextTwoHours() = runTest {
        val repository = FakeRepository(emptyList())

        GetUpcomingDeparturesUseCase(repository, fixedClock)()

        assertEquals(now, repository.requestedFrom)
        assertEquals(Instant.parse("2026-12-21T17:02:12Z"), repository.requestedTo)
    }

    @Test
    fun sortsDeparturesByScheduledTime() = runTest {
        val repository = FakeRepository(
            listOf(departure("b", "16:00"), departure("c", "16:20"), departure("a", "15:10")),
        )

        val result = GetUpcomingDeparturesUseCase(repository, fixedClock)()

        assertEquals(listOf("a", "b", "c"), result.departures.map { it.id })
    }

    private fun departure(id: String, utcTime: String) = Departure(
        id = id,
        lineCode = "N160",
        direction = "Trieste",
        scheduledTime = Instant.parse("2026-12-21T${utcTime}:00Z"),
        estimatedTime = null,
    )

    private class FakeRepository(private val departures: List<Departure>) : TimetableRepository {
        var requestedFrom: Instant? = null
        var requestedTo: Instant? = null

        override suspend fun getDepartures(from: Instant, to: Instant): StationTimetable {
            requestedFrom = from
            requestedTo = to
            return StationTimetable("Berlin central bus station", TimeZone.UTC, departures)
        }
    }
}
