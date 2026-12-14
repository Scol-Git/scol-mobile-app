package com.getscol.feature.auth.presentation.resetpassword

sealed interface ResetPasswordUiEffect {
    data class ShowToast(val message: String) : ResetPasswordUiEffect
    object PasswordResetSuccess : ResetPasswordUiEffect
    object NavigateBack : ResetPasswordUiEffect
}