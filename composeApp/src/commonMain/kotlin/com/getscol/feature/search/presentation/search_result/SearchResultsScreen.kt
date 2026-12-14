package com.getscol.feature.search.presentation.search_result

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import app.cash.paging.compose.collectAsLazyPagingItems
import com.getscol.core.presentation.BaseScreen
import com.getscol.core.presentation.components.LoginPromptBottomSheet
import com.getscol.core.presentation.course.CourseItemView
import com.getscol.feature.home.presentation.HomeAction
import com.getscol.feature.search.domain.model.AdvancedSearchParams
import com.getscol.navigation.Navigator
import com.getscol.navigation.Route
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import scol.composeapp.generated.resources.Res
import scol.composeapp.generated.resources.login_to_add_wishlist
import scol.composeapp.generated.resources.search_result

@Composable
fun SearchResultsScreenRoot(
    searchText: String,
    advancedParams: AdvancedSearchParams?,
    navigator: Navigator,
) {
    val viewModel: SearchResultsViewModel = koinViewModel(
        key = "SearchResults-$searchText-${advancedParams != null}"
    )
    LaunchedEffect(searchText, advancedParams) {
        viewModel.setParams(searchText, advancedParams)
    }

    val courses = viewModel.courses.collectAsLazyPagingItems()
    val action = viewModel::onAction
    val wishlistUi by viewModel.wishlistMutationUiState.collectAsState()

    BaseScreen(
        title = stringResource(Res.string.search_result),
        onBackPress = { navigator.navigateBack() },
        showLoader = wishlistUi.isMutating
    ) {
        CourseItemView(navigator, action, courses, it, isSearchResultScreen = true)
    }

    if(wishlistUi.showLoginPromptBottomSheet){
        LoginPromptBottomSheet(
            message = stringResource(Res.string.login_to_add_wishlist),
            onDismiss = { action(HomeAction.OnHideLoginPromptBottomSheet) },
            onLoginClick = {
                action(HomeAction.OnHideLoginPromptBottomSheet)
                navigator.navigateTo(Route.Login)
            }
        )
    }

}