package com.flixbus.testapp.di

import com.flixbus.testapp.data.TimetableRepositoryImpl
import com.flixbus.testapp.data.network.createHttpClient
import com.flixbus.testapp.domain.GetUpcomingDeparturesUseCase
import com.flixbus.testapp.domain.TimetableRepository
import org.koin.core.context.startKoin
import org.koin.dsl.module

val appModule = module {
    single { createHttpClient() }
    single<TimetableRepository> { TimetableRepositoryImpl(get()) }
    factory { GetUpcomingDeparturesUseCase(get()) }
}

fun initKoin() {
    startKoin { modules(appModule) }
}
