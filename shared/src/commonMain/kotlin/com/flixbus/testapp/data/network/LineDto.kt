package com.flixbus.testapp.data.network

import kotlinx.serialization.Serializable

@Serializable
internal data class LineDto(
    val code: String,
    val direction: String,
)
