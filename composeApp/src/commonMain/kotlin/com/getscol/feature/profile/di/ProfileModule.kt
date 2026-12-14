package com.getscol.feature.profile.di

import com.getscol.feature.profile.data.api_service.DocumentDownloadApiService
import com.getscol.feature.profile.data.api_service.DocumentDownloadApiServiceImpl
import com.getscol.feature.profile.data.api_service.EditProfileApiService
import com.getscol.feature.profile.data.api_service.EditProfileApiServiceImpl
import com.getscol.feature.profile.data.repository.EditProfileRepositoryImpl
import com.getscol.feature.profile.domain.repository.EditProfileRepository
import com.getscol.feature.profile.presentation.ProfileViewmodel
import com.getscol.feature.profile.presentation.edit_profile.EditProfileViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module


val profileModule = module {
    viewModelOf(::ProfileViewmodel)
    viewModelOf(::EditProfileViewModel)

    single<EditProfileApiService> { EditProfileApiServiceImpl(get()) }
    single<DocumentDownloadApiService> { DocumentDownloadApiServiceImpl(get()) }
    single<EditProfileRepository> { EditProfileRepositoryImpl(get(), get()) }
}
