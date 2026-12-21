package com.flixbus.testapp

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
