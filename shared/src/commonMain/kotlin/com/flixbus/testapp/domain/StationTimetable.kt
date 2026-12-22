package com.flixbus.testapp.domain

import kotlinx.datetime.TimeZone

data class StationTimetable(
    val stationName: String,
    /** Departure times are shown in this zone, not the device's. */
    val timeZone: TimeZone,
    val departures: List<Departure>,
)
