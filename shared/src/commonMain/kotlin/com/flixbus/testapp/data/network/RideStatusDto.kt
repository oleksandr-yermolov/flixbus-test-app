package com.flixbus.testapp.data.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class RideStatusDto(
    @SerialName("scheduled_timestamp")
    val scheduledTimestamp: String,
    val deviation: DeviationDto? = null,
)
