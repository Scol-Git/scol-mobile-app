package org.getscol.gscol.feature.home.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import app.cash.paging.compose.collectAsLazyPagingItems
import org.getscol.gscol.core.presentation.BaseScreen
import org.getscol.gscol.core.presentation.components.LoginPromptBottomSheet
import org.getscol.gscol.core.presentation.course.CourseItemView
import org.getscol.gscol.navigation.Navigator
import org.getscol.gscol.navigation.Route
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import scol.composeapp.generated.resources.Res
import scol.composeapp.generated.resources.ineligible_courses
import scol.composeapp.generated.resources.login_to_add_wishlist


@Composable
fun InEligibleScreenRoute(
    viewmodel: InEligibleCourseViewmodel = koinViewModel(),
    navigator: Navigator
) {

    val action = viewmodel::onAction
    val wishlistUi by viewmodel.wishlistMutationUiState.collectAsState()
    BaseScreen(
        title = stringResource(Res.string.ineligible_courses),
        onBackPress = { navigator.navigateBack() },
        showLoader = wishlistUi.isMutating
    ) {
        CourseItemView(
            navigator,
            action,
            viewmodel.courses.collectAsLazyPagingItems(),
            it,
            isIneligibleScreen = true
        )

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
}