package com.getscol.feature.compare.presentation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.dp
import com.getscol.bottombar.ScolBottomBarDefaults
import com.getscol.core.presentation.BaseScreen
import com.getscol.core.presentation.components.ScolPullToRefreshBox
import com.getscol.core.presentation.course.CourseListShimmer
import com.getscol.core.presentation.course.FullScreenError
import com.getscol.feature.compare.presentation.components.WishlistEmptyState
import com.getscol.navigation.Navigator
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import scol.composeapp.generated.resources.Res
import scol.composeapp.generated.resources.wishlist

@Composable
fun FavouriteScreenRoot(navigator: Navigator) {
    val viewModel: CompareViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()
    val compareState = uiState
    val wishlistOverlayBusy =
        compareState is CompareUiState.Content && compareState.isWishlistMutating
    // The first load is covered by the course-card shimmer, so only a wishlist
    // mutation needs the blocking overlay.
    val initialOrMutationLoader = wishlistOverlayBusy

    BaseScreen(
        title = stringResource(Res.string.wishlist),
        onBackPress = navigator::navigateBack,
        showLoader = initialOrMutationLoader
    ) { paddingValues ->
        val listBottomPadding =
            paddingValues.calculateBottomPadding() + ScolBottomBarDefaults.ContentOverlap
        val listContentPadding = PaddingValues(bottom = listBottomPadding)

        when (val state = uiState) {
            is CompareUiState.Loading -> {
                CourseListShimmer(contentPadding = listContentPadding)
            }

            is CompareUiState.Error -> {
                ScolPullToRefreshBox(
                    isRefreshing = isRefreshing,
                    onRefresh = viewModel::onRefresh,
                ) {
                    FullScreenError(
                        message = state.message,
                        onRetry = viewModel::loadWishlists
                    )
                }
            }

            is CompareUiState.Content -> {
                ScolPullToRefreshBox(
                    isRefreshing = isRefreshing,
                    onRefresh = viewModel::onRefresh,
                ) {
                    if (state.courses.isEmpty()) {
                        WishlistEmptyState()
                    } else {
                        FavouriteList(
                            navigator = navigator,
                            action = viewModel::onAction,
                            courses = state.courses,
                            contentPadding = listContentPadding,
                        )
                    }
                }
            }
        }
    }
}
