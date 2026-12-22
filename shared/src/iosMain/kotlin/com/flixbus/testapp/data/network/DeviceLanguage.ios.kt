package com.flixbus.testapp.data.network

import platform.Foundation.NSLocale
import platform.Foundation.countryCode
import platform.Foundation.currentLocale
import platform.Foundation.languageCode

// currentLocale has the app's language (one of CFBundleLocalizations) and the device's region.
internal actual fun deviceLanguageTag(): String {
    val locale = NSLocale.currentLocale
    val region = locale.countryCode
    return if (region != null) "${locale.languageCode}-$region" else locale.languageCode
}
