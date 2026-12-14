package org.getscol.gscol.feature.profile.presentation

import org.getscol.gscol.core.domain.DataError

fun DataError.toDeleteAccountUiMessage(): String = when (this) {
    is DataError.RemoteMessage ->
        message?.takeIf { it.isNotBlank() }
            ?: "We couldn't delete your account right now. Please try again later."

    DataError.Remote.NO_INTERNET ->
        "No internet connection. Check your connection and try again."

    DataError.Remote.REQUEST_TIMEOUT ->
        "The request timed out. Please try again."

    else ->
        "We couldn't delete your account right now. Please try again later."
}
