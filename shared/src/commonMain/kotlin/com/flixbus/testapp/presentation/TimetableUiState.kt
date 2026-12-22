package com.flixbus.testapp.presentation

sealed interface TimetableUiState {
    data object Loading : TimetableUiState
    data object Error : TimetableUiState
    data class Content(
        val stationName: String,
        val timeZoneId: String,
        val departures: List<DepartureUiModel>,
        val isRefreshing: Boolean = false,
        val refreshFailed: Boolean = false,
    ) : TimetableUiState
}
