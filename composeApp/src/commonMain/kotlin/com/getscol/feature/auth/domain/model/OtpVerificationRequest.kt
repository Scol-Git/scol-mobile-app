package com.getscol.feature.auth.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class OtpVerificationRequest(
    @SerialName("otp") val otp: String,
    @SerialName("otpAccessToken") val otpAccessToken: String
)
