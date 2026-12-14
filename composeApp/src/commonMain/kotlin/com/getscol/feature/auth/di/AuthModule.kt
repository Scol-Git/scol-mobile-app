package com.getscol.feature.auth.di

import com.getscol.feature.auth.data.AuthTokenProvider
import com.getscol.feature.auth.data.api_service.AuthApiService
import com.getscol.feature.auth.data.api_service.AuthApiServiceImpl
import com.getscol.feature.auth.data.repository.AuthRepositoryImpl
import com.getscol.feature.auth.domain.repository.AuthRepository
import com.getscol.feature.auth.presentation.forgotpassword.ForgotPasswordViewModel
import com.getscol.feature.auth.presentation.login.LoginViewModel
import com.getscol.feature.auth.presentation.otp.OtpVerificationViewModel
import com.getscol.feature.auth.presentation.registration.RegistrationViewModel
import com.getscol.feature.auth.presentation.resetpassword.ResetPasswordViewmodel
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val authModule = module {

    singleOf(::AuthTokenProvider)
    // API Service
    singleOf(::AuthApiServiceImpl).bind<AuthApiService>()
    
    // Repository
    singleOf(::AuthRepositoryImpl).bind<AuthRepository>()
    
    // ViewModels
    viewModelOf(::LoginViewModel)
    viewModelOf(::RegistrationViewModel)
    viewModelOf(::OtpVerificationViewModel)
    viewModelOf(::ForgotPasswordViewModel)
    viewModelOf(::ResetPasswordViewmodel)
}
