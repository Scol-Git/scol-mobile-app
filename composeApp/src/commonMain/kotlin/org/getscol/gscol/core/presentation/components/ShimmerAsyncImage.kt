package org.getscol.gscol.core.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage
import coil3.compose.AsyncImagePainter

/**
 * [AsyncImage] that shimmers until the image is actually on screen.
 * The placeholder stays while the request is loading and also when it fails,
 * so a card never shows an empty hole where its image should be.
 */
@Composable
fun ShimmerAsyncImage(
    model: Any?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit,
) {
    var isLoaded by remember(model) { mutableStateOf(false) }

    Box(modifier = modifier) {
        AsyncImage(
            model = model,
            contentDescription = contentDescription,
            modifier = Modifier.matchParentSize(),
            contentScale = contentScale,
            onState = { state -> isLoaded = state is AsyncImagePainter.State.Success },
        )

        if (!isLoaded) {
            Box(modifier = Modifier.matchParentSize().shimmerEffect())
        }
    }
}
