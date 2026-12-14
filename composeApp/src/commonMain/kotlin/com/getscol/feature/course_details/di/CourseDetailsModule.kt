package com.getscol.feature.course_details.di

import com.getscol.feature.course_details.data.api_service.CourseDetailsApiService
import com.getscol.feature.course_details.data.api_service.CourseDetailsApiServiceImpl
import com.getscol.feature.course_details.data.repository.CourseDetailsRepositoryImpl
import com.getscol.feature.course_details.domain.repository.CourseDetailsRepository
import com.getscol.feature.course_details.presentation.course_details.CourseDetailsViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val courseDetailsModule = module {
    single<CourseDetailsApiService> { CourseDetailsApiServiceImpl(get(),get()) }
    single<CourseDetailsRepository> { CourseDetailsRepositoryImpl(get()) }
    viewModel { params ->
        CourseDetailsViewModel(courseId = params.get(), repository = get(), session = get())
    }
}
