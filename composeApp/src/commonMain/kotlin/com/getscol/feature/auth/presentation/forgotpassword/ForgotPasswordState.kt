package com.getscol.feature.auth.presentation.forgotpassword

import com.getscol.feature.auth.domain.model.ForgotPasswordData

data class ForgotPasswordState(
    val phoneNumber: String = "",
    val isLoading: Boolean = false,
    val phoneError: String? = null,
    val errorMessage: String? = null,
    val forgotPasswordData: ForgotPasswordData? = null
)
