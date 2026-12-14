package org.getscol.gscol.feature.home.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.getscol.gscol.core.presentation.components.ShimmerAsyncImage
import org.getscol.gscol.feature.home.presentation.HomeAction
import org.getscol.gscol.theme.appColors
import org.jetbrains.compose.resources.stringResource
import scol.composeapp.generated.resources.Res
import scol.composeapp.generated.resources.apply_now
import scol.composeapp.generated.resources.cd_course_image
import scol.composeapp.generated.resources.cd_favorite
import scol.composeapp.generated.resources.cd_university_logo
import scol.composeapp.generated.resources.duration
import scol.composeapp.generated.resources.duration_icon
import scol.composeapp.generated.resources.ielts_score_required
import scol.composeapp.generated.resources.initial_deposit
import scol.composeapp.generated.resources.intake
import scol.composeapp.generated.resources.intake_icon
import scol.composeapp.generated.resources.scholarship
import scol.composeapp.generated.resources.tuition
import scol.composeapp.generated.resources.tution_fee_icon

private val DIVIDER_COLOR_CARD = Color(0xFFF0F0F0)
private val BUTTON_CONTENT_PADDING = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
private val BUTTON_SHAPE = RoundedCornerShape(4.dp)
private val ICON_BUTTON_SIZE = 24.dp
private val FAVORITE_TINT_FAVORITED = Color.Red
private val FAVORITE_TINT_UNFAVORITED = Color.White
private val COURSE_NAME_AUTO_SIZE = TextAutoSize.StepBased(minFontSize = 8.sp, maxFontSize = 15.sp, stepSize = 1.sp)
private val SUBTITLE_AUTO_SIZE = TextAutoSize.StepBased(minFontSize = 8.sp, maxFontSize = 14.sp, stepSize = 1.sp)

@Composable
fun CourseInfoCard(
    courseId: String,
    courseName: String,
    city: String,
    country: String,
    universityName: String,
    universityLogo: String,
    backgroundImage: String,
    intake: String,
    tuitionFees: String,
    duration: String,
    scholarship: String,
    initialDeposit: String,
    ieltsBand: String,
    ieltsSingleBand: String,
    isFavorite: Boolean,
    action: (HomeAction) -> Unit,
    onCourseClick: () -> Unit,
) {
    val colors = appColors()

    val applyButtonContainerColor = remember(colors.customPrimary) {
        colors.customPrimary.copy(alpha = 0.15f)
    }
    val applyButtonColors = ButtonDefaults.buttonColors(containerColor = applyButtonContainerColor)

    val onWishlistClick = remember(courseId, isFavorite, action) {
        {
            action(
                HomeAction.AddToWishlist(
                    courseId = courseId,
                    isWishListed = isFavorite
                )
            )
        }
    }

    Surface(
        modifier = Modifier.fillMaxWidth()
            .clickable(onClick = onCourseClick),
    ) {
        Column {
            // Header Row with Logo and Course Info
            Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ShimmerAsyncImage(
                    model = universityLogo,
                    contentDescription = stringResource(Res.string.cd_university_logo),
                    modifier = Modifier.size(48.dp)
                        .clip(CircleShape)
                        .background(colors.customBackground),
                )
                Column {
                    Text(
                        text = courseName,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.customPrimaryText,
                        maxLines = 1,
                        lineHeight = 24.sp,
                        autoSize = COURSE_NAME_AUTO_SIZE,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "$city | $universityName | $country",
                        fontSize = 14.sp,
                        color = colors.customSecondaryText,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        autoSize = SUBTITLE_AUTO_SIZE,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            // Background Image with Favorite Button
            Box(
                modifier = Modifier.fillMaxWidth().height(200.dp)
            ) {
                ShimmerAsyncImage(
                    model = backgroundImage,
                    contentDescription = stringResource(Res.string.cd_course_image),
                    modifier = Modifier.fillMaxSize()
                        .background(colors.customBackground),
                    contentScale = ContentScale.FillBounds,
                )

                IconButton(
                    onClick = onWishlistClick,
                    modifier = Modifier.align(Alignment.TopEnd)
                        .padding(16.dp)
                        .size(ICON_BUTTON_SIZE)
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = stringResource(Res.string.cd_favorite),
                        tint = if (isFavorite) FAVORITE_TINT_FAVORITED else FAVORITE_TINT_UNFAVORITED
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // First Info Chips Row
            Row(
                modifier = Modifier.fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                InfoChip(
                    modifier = Modifier.weight(1f),
                    iconPath = Res.drawable.intake_icon,
                    title = stringResource(Res.string.intake),
                    text = intake,
                )
                InfoChip(
                    modifier = Modifier.weight(1f),
                    iconPath = Res.drawable.tution_fee_icon,
                    title = stringResource(Res.string.tuition),
                    text = tuitionFees,
                )
                InfoChip(
                    modifier = Modifier.weight(1f),
                    iconPath = Res.drawable.duration_icon,
                    title = stringResource(Res.string.duration),
                    text = duration,
                    backgroundColor = colors.customPrimaryContainer,
                    textColor = colors.customPrimary,
                    shouldFade = true,
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Second Info Chips Row
            Row(
                modifier = Modifier.fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                InfoChip(
                    modifier = Modifier.weight(1f),
                    iconPath = Res.drawable.intake_icon,
                    title = stringResource(Res.string.scholarship),
                    text = scholarship,
                    backgroundColor = colors.customPrimaryContainer,
                    textColor = colors.customPrimary,
                    shouldFade = true,
                )
                InfoChip(
                    modifier = Modifier.weight(1f),
                    iconPath = Res.drawable.tution_fee_icon,
                    title = stringResource(Res.string.initial_deposit),
                    text = initialDeposit,
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            HorizontalDivider(
                modifier = Modifier.fillMaxWidth()
                    .padding(horizontal = 16.dp),
                color = DIVIDER_COLOR_CARD,
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Footer Row with IELTS Score and Apply Button
            Row(
                modifier = Modifier.fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(Res.string.ielts_score_required),
                        fontSize = 12.sp,
                        color = colors.customPrimary,
                    )
                    Text(
                        text = "$ieltsSingleBand/$ieltsBand",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.customPrimary,
                    )
                }

                Button(
                    onClick = onCourseClick,
                    colors = applyButtonColors,
                    shape = BUTTON_SHAPE,
                    contentPadding = BUTTON_CONTENT_PADDING
                ) {
                    Text(
                        text = stringResource(Res.string.apply_now),
                        color = colors.customPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
