package com.getscol.feature.auth.domain.repository

import com.getscol.core.domain.DataError
import com.getscol.core.domain.Result
import com.getscol.feature.auth.domain.model.ForgotPasswordResponse
import com.getscol.feature.auth.domain.model.RegistrationResponse
import com.getscol.feature.auth.domain.model.ResendOtpResponse

interface AuthRepository {
    suspend fun register(phone: String, password: String, fullName: String): Result<RegistrationResponse, DataError>
    suspend fun login(phoneNumber: String, password: String): Result<Unit, DataError>
    suspend fun verifyOtp(otp: String): Result<Unit, DataError>
    suspend fun resendOtp(): Result<ResendOtpResponse, DataError>
    suspend fun forgotPassword(phone: String, newPassword: String): Result<ForgotPasswordResponse, DataError>

    /** Deletes the account and, on success, clears the session the way a logout does. */
    suspend fun deleteAccount(password: String): Result<Unit, DataError>
}