package com.flixbus.testapp.di

import com.flixbus.testapp.data.TimetableRepositoryImpl
import com.flixbus.testapp.data.network.createHttpClient
import com.flixbus.testapp.domain.GetUpcomingDeparturesUseCase
import com.flixbus.testapp.domain.TimetableRepository
import com.flixbus.testapp.presentation.TimetableViewModel
import org.koin.core.context.startKoin
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single { createHttpClient() }
    single<TimetableRepository> { TimetableRepositoryImpl(get()) }
    factory { GetUpcomingDeparturesUseCase(get()) }
    viewModel { TimetableViewModel(get()) }
}

fun initKoin() {
    startKoin { modules(appModule) }
}
