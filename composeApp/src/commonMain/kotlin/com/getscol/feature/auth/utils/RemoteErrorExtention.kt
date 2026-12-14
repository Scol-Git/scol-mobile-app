package com.getscol.feature.auth.utils

import com.getscol.core.domain.DataError

fun DataError.toUiMessage(): String =
    when (this) {
        DataError.Remote.REQUEST_TIMEOUT -> "Request timeout. Please try again."
        DataError.Remote.NO_INTERNET -> "No internet connection."
        DataError.Remote.SERVER -> "Server error. Please try later."
        DataError.Remote.SERIALIZATION -> "Invalid server response."
        DataError.Remote.TOO_MANY_REQUESTS -> "Too many requests. Try again later."
        DataError.Remote.UNKNOWN -> "Something went wrong. Please try again."
        is DataError.RemoteMessage -> { this.message ?: "Something went wrong. Please try again." }
    }