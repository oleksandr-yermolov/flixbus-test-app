package com.flixbus.testapp

import android.app.Application
import com.flixbus.testapp.di.initKoin

class FlixBusApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin()
    }
}
