package com.flixbus.testapp.data.network

/**
 * Language and region of the device, e.g. "de-DE", sent so the API returns localized station names.
 * Must include the region: the API ignores a bare "de".
 */
internal expect fun deviceLanguageTag(): String
