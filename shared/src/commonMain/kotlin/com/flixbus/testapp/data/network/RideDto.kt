package com.flixbus.testapp.data.network

import kotlinx.serialization.Serializable

@Serializable
internal data class RideDto(
    val id: String,
    val line: LineDto,
    val status: RideStatusDto,
)
