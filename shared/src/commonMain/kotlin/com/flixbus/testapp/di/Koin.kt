package com.flixbus.testapp.di

import com.flixbus.testapp.data.TimetableRepositoryImpl
import com.flixbus.testapp.data.network.createHttpClient
import com.flixbus.testapp.domain.GetUpcomingDeparturesUseCase
import com.flixbus.testapp.domain.TimetableRepository
import com.flixbus.testapp.logging.AppLogger
import com.flixbus.testapp.logging.PlatformLogger
import com.flixbus.testapp.presentation.TimetableViewModel
import org.koin.core.context.startKoin
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single<AppLogger> { PlatformLogger() }
    single { createHttpClient() }
    single<TimetableRepository> { TimetableRepositoryImpl(get(), get()) }
    factory { GetUpcomingDeparturesUseCase(get()) }
    viewModel { TimetableViewModel(get(), get()) }
}

fun initKoin() {
    startKoin { modules(appModule) }
}
