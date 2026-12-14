package com.getscol.feature.academic_form.di

import com.getscol.feature.academic_form.data.AcademicRepoImpl
import com.getscol.feature.academic_form.data.api_service.AcademicApiService
import com.getscol.feature.academic_form.data.api_service.AcademicApiServiceImpl
import com.getscol.feature.academic_form.domain.repository.AcademicRepository
import com.getscol.feature.academic_form.presentation.AcademicViewmodel
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val academicModule = module {
    singleOf(::AcademicApiServiceImpl).bind<AcademicApiService>()
    singleOf(::AcademicRepoImpl).bind<AcademicRepository>()
    viewModelOf(::AcademicViewmodel)
}