package com.getscol.feature.auth.presentation.registration.components


sealed interface RegistrationUiEffect {
    object RegistrationSuccess : RegistrationUiEffect
}