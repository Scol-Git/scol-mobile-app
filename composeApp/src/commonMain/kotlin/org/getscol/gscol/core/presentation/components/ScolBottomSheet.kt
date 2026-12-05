package org.getscol.gscol.core.presentation.components

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.SheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/**
 * The app's bottom sheet: one look for every sheet, and one spring in both directions.
 *
 * Material 3 opens a sheet with its `defaultSpatial` spring (stiffness 700) but closes it
 * with `fastEffects` (stiffness 3800), so sheets slide up and then snap away. [sheetSpring]
 * replaces both. The motion scheme is scoped to the sheet, so nothing else in the app
 * changes speed.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScolBottomSheet(
    sheetState: SheetState,
    onDismissRequest: () -> Unit,
    shape: Shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    dragHandle: @Composable (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val baseMotion = MaterialTheme.motionScheme
    val sheetMotion = remember(baseMotion) { SmoothSheetMotion(baseMotion) }

    MaterialTheme(motionScheme = sheetMotion) {
        ModalBottomSheet(
            onDismissRequest = onDismissRequest,
            sheetState = sheetState,
            containerColor = Color.White,
            shape = shape,
            dragHandle = dragHandle,
            content = content,
        )
    }
}

/**
 * One unhurried, bounce-free spring for opening, closing and settling a drag. Lower the
 * stiffness to glide longer, raise it to snap; Material's own sheet springs sit at 700
 * (open) and 3800 (close).
 */
private fun <T> sheetSpring(): FiniteAnimationSpec<T> = spring(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = 400f,
)

private class SmoothSheetMotion(base: MotionScheme) : MotionScheme by base {
    /** Opening, and settling after a drag. */
    override fun <T> defaultSpatialSpec(): FiniteAnimationSpec<T> = sheetSpring()

    /** Closing. */
    override fun <T> fastEffectsSpec(): FiniteAnimationSpec<T> = sheetSpring()

    /** The scrim, so it fades in step with the sheet instead of clearing ahead of it. */
    override fun <T> defaultEffectsSpec(): FiniteAnimationSpec<T> = sheetSpring()
}
