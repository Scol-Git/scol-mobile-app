package com.getscol.feature.home.di

import com.getscol.feature.home.data.api_service.HomeApiService
import com.getscol.feature.home.data.api_service.HomeApiServiceImpl
import com.getscol.feature.home.data.repository.HomeRepositoryImpl
import com.getscol.feature.home.domain.repository.HomeRepository
import com.getscol.feature.home.presentation.HomeViewmodel
import com.getscol.feature.home.presentation.InEligibleCourseViewmodel
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module


val homeModule = module {

 /*   single<HomeApiService> { HomeApiServiceImpl(get(named("mock"))) }  for mock client*/

    singleOf(::HomeApiServiceImpl).bind<HomeApiService>()
    singleOf(::HomeRepositoryImpl).bind<HomeRepository>()
    viewModelOf(::HomeViewmodel)
    viewModelOf(::InEligibleCourseViewmodel)
}