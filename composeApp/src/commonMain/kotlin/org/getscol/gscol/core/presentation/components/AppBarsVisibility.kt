package org.getscol.gscol.core.presentation.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.layout
import kotlin.math.roundToInt

/** How long the bars take to slide out of / back into view. */
const val APP_BAR_SLIDE_DURATION_MS = 250

/**
 * Shared "are the app bars on screen" flag. Owned by `ScolApp`, which flips it from the
 * content scroll, and read by both the bottom bar and the collapsing top bars.
 */
@Stable
class AppBarsVisibilityState {
    var isVisible by mutableStateOf(true)
}

val LocalAppBarsVisibility = staticCompositionLocalOf { AppBarsVisibilityState() }

/**
 * Slides the bar out through the top edge and hands the freed space back to the
 * content, so the screen moves up with the bar instead of leaving a gap.
 *
 * The animated value is only read inside the measure block, so a frame of this
 * animation costs a re-layout - no recomposition - and the bar stays in composition.
 */
@Composable
fun Modifier.collapseOnScroll(visible: Boolean): Modifier {
    val slideFraction by animateFloatAsState(
        targetValue = if (visible) 0f else 1f,
        animationSpec = tween(
            durationMillis = APP_BAR_SLIDE_DURATION_MS,
            easing = FastOutSlowInEasing
        ),
        label = "topBarSlide",
    )

    return this
        .clipToBounds()
        .layout { measurable, constraints ->
            val placeable = measurable.measure(constraints)
            val hidden = (placeable.height * slideFraction).roundToInt()
            layout(placeable.width, placeable.height - hidden) {
                placeable.place(0, -hidden)
            }
        }
}
