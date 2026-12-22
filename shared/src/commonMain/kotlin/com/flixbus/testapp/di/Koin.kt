package com.flixbus.testapp.di

import com.flixbus.testapp.data.network.createHttpClient
import org.koin.core.context.startKoin
import org.koin.dsl.module

val appModule = module {
    single { createHttpClient() }
}

fun initKoin() {
    startKoin { modules(appModule) }
}
