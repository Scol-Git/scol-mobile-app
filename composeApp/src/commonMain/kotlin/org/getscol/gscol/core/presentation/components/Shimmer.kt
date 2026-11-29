package org.getscol.gscol.core.presentation.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

private const val SHIMMER_DURATION_MS = 1200
private const val SHIMMER_TRAVEL = 1000f
private const val SHIMMER_BAND_WIDTH = 200f

private val ShimmerColors = listOf(
    Color(0xFF8B3838).copy(alpha = 0.15f),
    Color(0xFF8B3838).copy(alpha = 0.05f),
    Color(0xFF8B3838).copy(alpha = 0.15f)
)

/**
 * Sweeping gradient used for every skeleton placeholder in the app.
 *
 * The animated value is read inside [drawBehind], so a running shimmer only
 * invalidates the draw phase instead of recomposing on every frame — it matters
 * because a skeleton screen holds dozens of these at once.
 */
fun Modifier.shimmerEffect(): Modifier = composed {

    val transition = rememberInfiniteTransition(label = "shimmer")

    val translateAnim = transition.animateFloat(
        initialValue = 0f,
        targetValue = SHIMMER_TRAVEL,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = SHIMMER_DURATION_MS,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerAnim"
    )

    drawBehind {
        val offset = translateAnim.value
        drawRect(
            brush = Brush.linearGradient(
                colors = ShimmerColors,
                start = Offset(offset - SHIMMER_BAND_WIDTH, 0f),
                end = Offset(offset, 0f)
            )
        )
    }
}
