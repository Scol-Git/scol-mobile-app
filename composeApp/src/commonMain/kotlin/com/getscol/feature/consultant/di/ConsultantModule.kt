package com.getscol.feature.consultant.di

import com.getscol.feature.consultant.data.api_service.ConsultantApiService
import com.getscol.feature.consultant.data.api_service.ConsultantApiServiceImpl
import com.getscol.feature.consultant.data.repository.ConsultantRepositoryImpl
import com.getscol.feature.consultant.domain.repository.ConsultantRepository
import com.getscol.feature.consultant.presentation.consultant.ConsultantViewModel
import com.getscol.feature.consultant.presentation.details.ConsultantDetailsViewModel
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module
import org.koin.core.module.dsl.viewModel

val consultantModule = module {
    singleOf(::ConsultantApiServiceImpl).bind<ConsultantApiService>()
    singleOf(::ConsultantRepositoryImpl).bind<ConsultantRepository>()

    viewModelOf(::ConsultantViewModel)
    viewModel { params ->
        ConsultantDetailsViewModel(
            consultantId = params.get(),
            repository = get(),
        )
    }
}