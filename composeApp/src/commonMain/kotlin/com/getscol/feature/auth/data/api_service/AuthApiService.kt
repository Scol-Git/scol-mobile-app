package com.getscol.feature.auth.data.api_service

import com.getscol.core.domain.BaseResponse
import com.getscol.core.domain.DataError
import com.getscol.core.domain.Result
import com.getscol.feature.auth.domain.model.ForgotPasswordResponse
import com.getscol.feature.auth.domain.model.LoginResponse
import com.getscol.feature.auth.domain.model.OtpVerificationResponse
import com.getscol.feature.auth.domain.model.RegistrationResponse
import com.getscol.feature.auth.domain.model.ResendOtpResponse

interface AuthApiService {
    suspend fun register(
        phone: String,
        password: String,
        fullName: String
    ): Result<RegistrationResponse, DataError>

    suspend fun login(
        phoneNumber: String,
        password: String
    ): Result<LoginResponse, DataError>

    suspend fun verifyOtp(otp: String, otpAccessToken: String): Result<OtpVerificationResponse, DataError>

    suspend fun resendOtp(otpAccessToken: String): Result<ResendOtpResponse, DataError>

    suspend fun forgotPassword(
        phone: String,
        newPassword: String
    ): Result<ForgotPasswordResponse, DataError>

    suspend fun deleteAccount(password: String): Result<BaseResponse, DataError>

}