package com.flixbus.testapp.data.network

import kotlinx.serialization.Serializable

// Only the fields the app uses. Required ones are non-null so a broken response fails loudly;
// optional real-time data has defaults so its absence never breaks the screen.
@Serializable
internal data class DeparturesResponse(
    val station: StationDto,
    val rides: List<RideDto> = emptyList(),
)
