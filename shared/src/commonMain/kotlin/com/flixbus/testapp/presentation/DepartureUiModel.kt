package com.flixbus.testapp.presentation

data class DepartureUiModel(
    val id: String,
    val lineCode: String,
    val direction: String,
    val departureTime: String,
    /** Estimated time when the bus runs late, otherwise null. */
    val delayedDepartureTime: String?,
)
