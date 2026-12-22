package com.flixbus.testapp.data.network

import java.util.Locale

internal actual fun deviceLanguageTag(): String = Locale.getDefault().toLanguageTag()
