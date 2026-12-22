package com.flixbus.testapp.data.network

import kotlinx.serialization.Serializable

@Serializable
internal data class StationDto(
    val name: String,
    val timezone: String,
)
