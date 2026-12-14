package com.getscol.feature.application

import com.getscol.feature.application.data.api_service.ApplicationApiService
import com.getscol.feature.application.data.api_service.ApplicationApiServiceImp
import com.getscol.feature.application.data.repository.ApplicationRepository
import com.getscol.feature.application.domain.repository.ApplicationRepositoryImp
import com.getscol.feature.application.presentation.application_details.ApplicationDetailsViewmodel
import com.getscol.feature.application.presentation.application_form.ApplicationFormViewmodel
import com.getscol.feature.application.presentation.application_screen.ApplicationListViewmodel
import com.getscol.feature.application.presentation.application_status_tracker.ApplicationStatusViewmodel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val applicationModule = module {

    single<ApplicationApiService> { ApplicationApiServiceImp(get()) }
    single<ApplicationRepository> { ApplicationRepositoryImp(get()) }

    viewModel { ApplicationListViewmodel(get(),get()) }
    viewModel { params -> ApplicationFormViewmodel(courseDetails = params.get(), get(),get()) }
    viewModel { params -> ApplicationStatusViewmodel(applicationId = params.get(), get()) }
    viewModel { params -> ApplicationDetailsViewmodel(applicationId = params.get(), get(), get()) }
}

