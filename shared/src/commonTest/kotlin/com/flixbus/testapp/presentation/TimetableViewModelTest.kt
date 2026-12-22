package com.flixbus.testapp.presentation

import com.flixbus.testapp.domain.Departure
import com.flixbus.testapp.domain.GetUpcomingDeparturesUseCase
import com.flixbus.testapp.domain.StationTimetable
import com.flixbus.testapp.domain.TimetableRepository
import com.flixbus.testapp.logging.RecordingLogger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.TimeZoneContext
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class TimetableViewModelTest {

    private val repository = FakeRepository()
    private val logger = RecordingLogger()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel() = TimetableViewModel(GetUpcomingDeparturesUseCase(repository), logger)

    @Test
    fun showsTimesInStationTimeZone() {
        // New York, not the dev machine's Berlin, so formatting in the device zone would fail.
        repository.result = { timetable("America/New_York") }

        val state = viewModel().uiState.value

        assertEquals(
            TimetableUiState.Content(
                stationName = "Station",
                timeZoneId = "America/New_York",
                departures = listOf(
                    DepartureUiModel("late", "N3216", "Kyiv", departureTime = "09:40", delayedDepartureTime = "14:07"),
                    DepartureUiModel("on-time", "060", "Bremen", departureTime = "10:10", delayedDepartureTime = null),
                ),
            ),
            state,
        )
    }

    @Test
    fun showsErrorWhenFirstLoadFails_thenRetrySucceeds() {
        repository.result = { error("offline") }
        val viewModel = viewModel()
        assertEquals(TimetableUiState.Error, viewModel.uiState.value)
        assertEquals(listOf("E/TimetableViewModel: Couldn't load departures"), logger.entries)

        repository.result = { timetable("Europe/Berlin") }
        viewModel.refresh()

        assertEquals(2, (viewModel.uiState.value as TimetableUiState.Content).departures.size)
    }

    @Test
    fun keepsDeparturesWhenRefreshFails() {
        repository.result = { timetable("Europe/Berlin") }
        val viewModel = viewModel()
        val loaded = viewModel.uiState.value as TimetableUiState.Content

        repository.result = { error("offline") }
        viewModel.refresh()
        assertEquals(loaded.copy(refreshFailed = true), viewModel.uiState.value)
        assertEquals(listOf("W/TimetableViewModel: Couldn't refresh departures, keeping 2 on screen"), logger.entries)

        viewModel.onRefreshErrorShown()
        assertEquals(loaded, viewModel.uiState.value)
    }

    private fun timetable(zone: String) = StationTimetable(
        stationName = "Station",
        timeZone = TimeZoneContext.System.get(zone),
        departures = listOf(
            Departure(
                id = "late",
                lineCode = "N3216",
                direction = "Kyiv",
                scheduledTime = Instant.parse("2026-12-21T14:40:00Z"),
                estimatedTime = Instant.parse("2026-12-21T19:07:54Z"),
            ),
            Departure(
                id = "on-time",
                lineCode = "060",
                direction = "Bremen",
                scheduledTime = Instant.parse("2026-12-21T15:10:00Z"),
                estimatedTime = Instant.parse("2026-12-21T15:10:00Z"),
            ),
        ),
    )

    private class FakeRepository : TimetableRepository {
        var result: () -> StationTimetable = { error("not set") }

        override suspend fun getDepartures(from: Instant, to: Instant) = result()
    }
}
