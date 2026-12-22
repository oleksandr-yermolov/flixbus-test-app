package com.flixbus.testapp.presentation

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import com.flixbus.testapp.domain.Departure
import com.flixbus.testapp.domain.GetUpcomingDeparturesUseCase
import com.flixbus.testapp.domain.StationTimetable
import com.flixbus.testapp.domain.TimetableRepository
import kotlinx.datetime.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import kotlin.time.Instant

class TimetableScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val repository = FakeRepository()

    private fun showScreen() {
        val viewModel = TimetableViewModel(GetUpcomingDeparturesUseCase(repository))
        composeRule.setContent { MaterialTheme { TimetableScreen(viewModel) } }
    }

    private fun pullToRefresh() {
        composeRule.onNode(hasScrollAction()).performTouchInput { swipeDown() }
    }

    private fun waitForText(text: String) {
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodes(hasText(text)).fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun pullDownLoadsFreshDepartures() {
        repository.results += { timetable("Hamburg") }
        repository.results += { timetable("Prague") }
        showScreen()
        waitForText("Hamburg")

        pullToRefresh()

        waitForText("Prague")
        composeRule.onNodeWithText("Prague").assertIsDisplayed()
        assertEquals(2, repository.calls)
    }

    @Test
    fun pullDownWorksOnEmptyList() {
        repository.results += { timetable() }
        repository.results += { timetable("Prague") }
        showScreen()
        waitForText("No departures in the next 2 hours")

        pullToRefresh()

        waitForText("Prague")
        assertEquals(2, repository.calls)
    }

    @Test
    fun failedRefreshKeepsDeparturesAndShowsMessage() {
        repository.results += { timetable("Hamburg") }
        repository.results += { error("offline") }
        showScreen()
        waitForText("Hamburg")

        pullToRefresh()

        waitForText("Couldn’t refresh departures")
        composeRule.onNodeWithText("Hamburg").assertIsDisplayed()
    }

    @Test
    fun failedLoadShowsErrorAndRetryLoadsDepartures() {
        repository.results += { error("offline") }
        repository.results += { timetable("Prague") }
        showScreen()
        waitForText(LOAD_FAILED)

        composeRule.onNodeWithText("Retry").performClick()

        waitForText("Prague")
        composeRule.onNodeWithText(LOAD_FAILED).assertDoesNotExist()
        assertEquals(2, repository.calls)
    }

    @Test
    fun failedRetryKeepsErrorScreen() {
        repository.results += { error("offline") }
        repository.results += { error("still offline") }
        showScreen()
        waitForText(LOAD_FAILED)

        composeRule.onNodeWithText("Retry").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) { repository.calls == 2 }
        composeRule.waitForIdle()
        composeRule.onNodeWithText(LOAD_FAILED).assertIsDisplayed()
        composeRule.onNodeWithText("Retry").assertIsDisplayed()
    }

    private fun timetable(vararg directions: String) = StationTimetable(
        stationName = "Berlin central bus station",
        timeZone = TimeZone.UTC,
        departures = directions.map { direction ->
            Departure(
                id = direction,
                lineCode = "N160",
                direction = direction,
                scheduledTime = Instant.parse("2026-12-21T16:00:00Z"),
                estimatedTime = null,
            )
        },
    )

    private companion object {
        const val LOAD_FAILED = "Couldn’t load departures. Check your connection and try again."
    }

    private class FakeRepository : TimetableRepository {
        val results = ArrayDeque<() -> StationTimetable>()
        var calls = 0

        override suspend fun getDepartures(from: Instant, to: Instant): StationTimetable {
            calls++
            return results.removeFirst()()
        }
    }
}
