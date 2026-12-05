package org.getscol.gscol.navigation

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.onFailure
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow

/**
 * Carries the "account deleted" confirmation out of the profile screen: the screen is
 * gone by the time the sheet shows, since deletion drops the user back on home the way
 * a logout does, so the sheet is hosted by [org.getscol.gscol.ScolApp] instead.
 */
object AccountDeletionEventManager {
    private val _deletionSuccessEvent = Channel<String>(Channel.BUFFERED)
    val deletionSuccessEvent: Flow<String> = _deletionSuccessEvent.receiveAsFlow()

    fun sendDeletionSuccess(message: String) {
        _deletionSuccessEvent.trySend(message)
            .onFailure { println("Error sending account deletion event: $it") }
    }
}
