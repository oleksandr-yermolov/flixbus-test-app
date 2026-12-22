package com.flixbus.testapp.data.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class DeviationDto(
    @SerialName("deviation_timestamp")
    val deviationTimestamp: String? = null,
)
