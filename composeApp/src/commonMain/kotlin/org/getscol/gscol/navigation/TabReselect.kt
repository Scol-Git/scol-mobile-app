package org.getscol.gscol.navigation

import androidx.compose.runtime.Stable
import androidx.compose.runtime.staticCompositionLocalOf
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * Carries "the user tapped the tab they are already on" from the bottom bar down to the
 * screen itself, which is the only place that knows what to do with it (Home scrolls to
 * the top and refreshes). Taps are dropped rather than queued: a reselect is only
 * interesting while the screen is on display.
 */
@Stable
class TabReselectBus {
    private val _events = MutableSharedFlow<TopLevelDestination>(
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val events = _events.asSharedFlow()

    fun reselected(destination: TopLevelDestination) {
        _events.tryEmit(destination)
    }
}

val LocalTabReselect = staticCompositionLocalOf { TabReselectBus() }
