package com.flixbus.testapp.domain

import kotlin.time.Instant

data class Departure(
    val id: String,
    val lineCode: String,
    val direction: String,
    val scheduledTime: Instant,
    val estimatedTime: Instant?,
)
