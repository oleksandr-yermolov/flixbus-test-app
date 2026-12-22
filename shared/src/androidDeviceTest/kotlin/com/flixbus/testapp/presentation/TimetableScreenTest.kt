package com.flixbus.testapp.presentation

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performCustomAccessibilityActionWithLabel
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import com.flixbus.testapp.domain.Departure
import com.flixbus.testapp.domain.GetUpcomingDeparturesUseCase
import com.flixbus.testapp.domain.StationTimetable
import com.flixbus.testapp.domain.TimetableRepository
import com.flixbus.testapp.logging.RecordingLogger
import kotlinx.datetime.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import kotlin.time.Instant

@OptIn(ExperimentalTestApi::class) // performCustomAccessibilityActionWithLabel
class TimetableScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val repository = FakeRepository()

    private fun showScreen() {
        val viewModel = TimetableViewModel(GetUpcomingDeparturesUseCase(repository), RecordingLogger())
        composeRule.setContent { MaterialTheme { TimetableScreen(viewModel) } }
    }

    private fun pullToRefresh() {
        composeRule.onNode(hasScrollAction()).performTouchInput { swipeDown() }
    }

    // Departure rows expose their text only through the screen-reader description.
    private fun departureRow(direction: String) = hasContentDescription(direction, substring = true)

    private fun waitForText(text: String) {
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodes(hasText(text) or departureRow(text)).fetchSemanticsNodes().isNotEmpty()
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
        composeRule.onNode(departureRow("Prague")).assertIsDisplayed()
        assertEquals(2, repository.calls)
    }

    @Test
    fun pullDownWorksOnEmptyList() {
        repository.results += { timetable() }
        repository.results += { timetable("Prague") }
        showScreen()
        waitForText(NO_DEPARTURES)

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
        composeRule.onNode(departureRow("Hamburg")).assertIsDisplayed()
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

    @Test
    fun refreshActionReloadsDeparturesWithoutGesture() {
        repository.results += { timetable("Hamburg") }
        repository.results += { timetable("Prague") }
        showScreen()
        waitForText("Hamburg")

        composeRule.onNode(departureRow("Hamburg")).performCustomAccessibilityActionWithLabel("Refresh departures")

        waitForText("Prague")
        assertEquals(2, repository.calls)
    }

    @Test
    fun emptyListOffersRefreshAction() {
        repository.results += { timetable() }
        repository.results += { timetable("Prague") }
        showScreen()
        waitForText(NO_DEPARTURES)

        composeRule.onNodeWithText(NO_DEPARTURES).performCustomAccessibilityActionWithLabel("Refresh departures")

        waitForText("Prague")
    }

    @Test
    fun departureRowDescribesDepartureForScreenReaders() {
        repository.results += {
            timetable().copy(
                departures = listOf(
                    Departure(
                        id = "late",
                        lineCode = "N160",
                        direction = "Prague",
                        scheduledTime = Instant.parse("2026-12-21T16:00:00Z"),
                        estimatedTime = Instant.parse("2026-12-21T16:15:00Z"),
                    ),
                ),
            )
        }
        showScreen()

        waitForText("Prague")
        composeRule.onNode(hasContentDescription("Line N160 to Prague, departs 16:00, delayed, expected 16:15"))
            .assertIsDisplayed()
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
        const val NO_DEPARTURES = "No departures in the next 2 hours"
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
