package com.flixbus.testapp.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.flixbus.testapp.domain.GetUpcomingDeparturesUseCase
import com.flixbus.testapp.logging.AppLogger
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

class TimetableViewModel(
    private val getUpcomingDepartures: GetUpcomingDeparturesUseCase,
    private val logger: AppLogger,
) : ViewModel() {

    private val _uiState = MutableStateFlow<TimetableUiState>(TimetableUiState.Loading)
    val uiState: StateFlow<TimetableUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        refresh()
    }

    /** First load, retry and pull-to-refresh. Keeps the current list on screen while reloading. */
    fun refresh() {
        if (loadJob?.isActive == true) {
            return
        }

        val current = _uiState.value as? TimetableUiState.Content
        _uiState.value = current?.copy(isRefreshing = true, refreshFailed = false) ?: TimetableUiState.Loading
        loadJob = viewModelScope.launch {
            _uiState.value = try {
                getUpcomingDepartures().toContent()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (current == null) {
                    logger.error(TAG, "Couldn't load departures", e)
                    TimetableUiState.Error
                } else {
                    logger.warn(TAG, "Couldn't refresh departures, keeping ${current.departures.size} on screen", e)
                    current.copy(isRefreshing = false, refreshFailed = true)
                }
            }
        }
    }

    fun onRefreshErrorShown() {
        _uiState.update {
            (it as? TimetableUiState.Content)?.copy(refreshFailed = false) ?: it
        }
    }

    private companion object {
        const val TAG = "TimetableViewModel"
    }
}
