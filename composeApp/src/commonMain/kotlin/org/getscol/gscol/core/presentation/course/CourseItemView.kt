package org.getscol.gscol.core.presentation.course

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import app.cash.paging.compose.LazyPagingItems
import org.getscol.gscol.bottombar.ScolBottomBarDefaults
import org.getscol.gscol.core.helper.toShortDate
import org.getscol.gscol.feature.home.domain.model.Course
import org.getscol.gscol.feature.home.presentation.HomeAction
import org.getscol.gscol.feature.home.presentation.components.CourseInfoCard
import org.getscol.gscol.feature.home.presentation.components.NoCoursesFound
import org.getscol.gscol.feature.home.presentation.components.NoIneligibleCoursesFound
import org.getscol.gscol.feature.home.presentation.components.NoSearchResultsFound
import org.getscol.gscol.feature.home.presentation.components.heroImageForCard
import org.getscol.gscol.feature.home.presentation.components.universityLogoForCard
import org.getscol.gscol.navigation.Navigator
import org.getscol.gscol.navigation.Route
import org.jetbrains.compose.resources.stringResource
import scol.composeapp.generated.resources.Res
import scol.composeapp.generated.resources.failed_to_load

// Memoize the divider color to avoid recreation on every frame
private val DIVIDER_COLOR = Color(0xFFE8E8E8)

// Memoize default bottom padding to avoid recreation
private val DEFAULT_PADDING = PaddingValues(bottom = 0.dp)

@Composable
fun CourseItemView(
    navigator: Navigator,
    action: (HomeAction) -> Unit,
    courses: LazyPagingItems<Course>,
    values: PaddingValues,
    isUsedForTopLevelScreen: Boolean = false,
    listState: LazyListState = rememberLazyListState(),
    isSearchResultScreen: Boolean = false,
    isIneligibleScreen: Boolean = false,
    /** Keep the loaded list on screen while a pull-to-refresh reload is running. */
    keepListWhileRefreshing: Boolean = false
) {
    val contentPadding = remember(values, isUsedForTopLevelScreen) {
        if (isUsedForTopLevelScreen) PaddingValues(
            bottom = values.calculateBottomPadding() + ScolBottomBarDefaults.ContentOverlap
        )
        else DEFAULT_PADDING
    }

    val refreshState = courses.loadState.refresh

    // On a manual refresh the list stays put - the pull indicator already shows the
    // progress, so swapping in the shimmer would just make the feed flash.
    val showShimmer = refreshState is LoadState.Loading &&
            !(keepListWhileRefreshing && courses.itemCount > 0)

    when {
        showShimmer -> {
            CourseListShimmer(contentPadding = contentPadding)
        }

        refreshState is LoadState.Error -> {
            FullScreenError(
                message = refreshState.error.message ?: stringResource(Res.string.failed_to_load),
                onRetry = { courses.retry() }
            )
        }

        else -> {
            if (courses.itemCount <= 0) {
                if (isSearchResultScreen) {
                    NoSearchResultsFound { navigator.navigateBack() }
                } else if (isIneligibleScreen) {
                    NoIneligibleCoursesFound()
                } else {
                    NoCoursesFound { navigator.navigateTo(Route.Consultant) }
                }
            } else {
                LazyColumn(state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = contentPadding
                ) {
                    items(
                        count = courses.itemCount,
                        key = { index ->
                            val courseId = courses.peek(index)?.courseId
                            if (courseId != null) "$courseId-$index"
                            else "placeholder_$index"
                        }) { index ->
                        courses[index]?.let { course ->
                            // Only memoize expensive callback creation
                            val onCourseClick: () -> Unit = remember(course.courseId, navigator) {
                                {
                                    navigator.navigateTo(
                                        route = Route.CourseDetails(courseId = course.courseId)
                                    )
                                }
                            }

                            CourseInfoCard(
                                courseId = course.courseId,
                                courseName = course.courseName,
                                city = course.city,
                                country = course.country,
                                universityName = course.universityName,
                                universityLogo = course.universityLogoForCard(),
                                backgroundImage = course.heroImageForCard(),
                                intake = course.intake.toShortDate(),
                                tuitionFees = course.tuitionFee,
                                duration = course.duration,
                                scholarship = course.scholarship,
                                initialDeposit = course.deposit,
                                ieltsBand = course.ieltsOverallRequired,
                                ieltsSingleBand = course.ieltsBandRequired,
                                isFavorite = course.isWishListed,
                                action = action,
                                onCourseClick = onCourseClick
                            )
                        }
                        // Add divider after each item except the last
                        if (index < courses.itemCount - 1) {
                            HorizontalDivider(
                                thickness = 9.dp,
                                color = DIVIDER_COLOR
                            )
                        }
                    }

                    when (courses.loadState.append) {
                        is LoadState.Loading -> {
                            item { PaginationLoader() }
                        }

                        is LoadState.Error -> {
                            item { PaginationError(onRetry = { courses.retry() }) }
                        }

                        else -> Unit
                    }
                }
            }
        }
    }
}