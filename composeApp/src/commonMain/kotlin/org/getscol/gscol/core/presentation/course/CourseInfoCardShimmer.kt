package org.getscol.gscol.core.presentation.course

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.getscol.gscol.core.presentation.components.shimmerEffect

private val DIVIDER_COLOR = Color(0xFFE8E8E8)
private const val SHIMMER_ITEM_COUNT = 3

/** Skeleton stand-in for [org.getscol.gscol.feature.home.presentation.components.CourseInfoCard]. */
@Composable
fun CourseInfoCardShimmer(modifier: Modifier = Modifier) {
    Surface(modifier = modifier.fillMaxWidth()) {
        Column {
            // Header: logo + course name and subtitle
            Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(48.dp)
                        .clip(CircleShape)
                        .shimmerEffect()
                )
                Column {
                    Box(
                        modifier = Modifier.width(200.dp)
                            .height(15.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .shimmerEffect()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier.width(140.dp)
                            .height(14.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .shimmerEffect()
                    )
                }
            }

            // Hero image
            Box(
                modifier = Modifier.fillMaxWidth()
                    .height(200.dp)
                    .shimmerEffect()
            )

            Spacer(modifier = Modifier.height(16.dp))

            ShimmerChipRow(chipCount = 3)

            Spacer(modifier = Modifier.height(16.dp))

            ShimmerChipRow(chipCount = 2)

            Spacer(modifier = Modifier.height(16.dp))

            HorizontalDivider(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                color = Color(0xFFF0F0F0),
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Footer: IELTS score + apply button
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.width(160.dp)
                        .height(16.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .shimmerEffect()
                )
                Box(
                    modifier = Modifier.width(90.dp)
                        .height(32.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .shimmerEffect()
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ShimmerChipRow(chipCount: Int) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        repeat(chipCount) {
            Box(
                modifier = Modifier.weight(1f)
                    .height(22.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .shimmerEffect()
            )
        }
        // Keep the two-chip row aligned with the three-chip row above it.
        repeat(3 - chipCount) { Spacer(modifier = Modifier.weight(1f)) }
    }
}

/** Full-list skeleton shown while the first page of courses is loading. */
@Composable
fun CourseListShimmer(
    contentPadding: PaddingValues = PaddingValues(),
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = contentPadding,
        userScrollEnabled = false,
    ) {
        items(SHIMMER_ITEM_COUNT) { index ->
            CourseInfoCardShimmer()
            if (index < SHIMMER_ITEM_COUNT - 1) {
                HorizontalDivider(thickness = 9.dp, color = DIVIDER_COLOR)
            }
        }
    }
}
