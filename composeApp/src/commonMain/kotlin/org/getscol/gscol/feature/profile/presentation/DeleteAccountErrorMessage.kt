package org.getscol.gscol.feature.profile.presentation

import org.getscol.gscol.core.domain.DataError

/**
 * Deletion failures only tell the user what they can act on. Raw server text
 * (`Cannot DELETE /delete`, stack traces, status strings) is never surfaced.
 */
fun DataError.toDeleteAccountUiMessage(): String = when (this) {
    DataError.Remote.NO_INTERNET ->
        "No internet connection. Check your connection and try again."

    DataError.Remote.REQUEST_TIMEOUT ->
        "The request timed out. Please try again."

    else ->
        "We couldn't delete your account right now. Please try again later."
}
