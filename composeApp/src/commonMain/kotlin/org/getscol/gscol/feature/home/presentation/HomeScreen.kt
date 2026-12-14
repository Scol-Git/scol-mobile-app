package org.getscol.gscol.feature.home.presentation

import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.backhandler.BackHandler
import androidx.paging.LoadState
import app.cash.paging.compose.collectAsLazyPagingItems
import org.getscol.gscol.core.presentation.BaseScreen
import org.getscol.gscol.core.presentation.components.ExitConfirmationDialog
import org.getscol.gscol.core.presentation.components.LoginPromptBottomSheet
import org.getscol.gscol.core.presentation.components.ScolPullToRefreshBox
import org.getscol.gscol.core.presentation.course.CourseItemView
import org.getscol.gscol.core.utils.closeApp
import org.getscol.gscol.feature.home.presentation.components.HomeAppBar
import org.getscol.gscol.navigation.LocalTabReselect
import org.getscol.gscol.navigation.Navigator
import org.getscol.gscol.navigation.Route
import org.getscol.gscol.navigation.TopLevelDestination
import kotlinx.coroutines.flow.filter
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import scol.composeapp.generated.resources.Res
import scol.composeapp.generated.resources.login_to_add_wishlist


/** Items to jump over before animating the rest of the way to the top. */
private const val SMOOTH_SCROLL_BACK_ITEMS = 8

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun HomeScreenRoot(
    viewmodel: HomeViewmodel = koinViewModel(),
    navigator: Navigator
) {

    // Memoize the action callback to prevent recreation on every recomposition
    val action: (HomeAction) -> Unit = remember(viewmodel) {
        { data -> viewmodel.onAction(data) }
    }

    val listState = rememberLazyListState()
    val courses = viewmodel.courses.collectAsLazyPagingItems()

    LaunchedEffect(Unit) {
        viewmodel.scrollResetEvent.collect { listState.scrollToItem(0) }
    }

    // True only for a refresh the user asked for (pull, or a Home tab tap), so the
    // indicator shows for those and not for Paging's own first load.
    var isRefreshing by remember { mutableStateOf(false) }

    val refreshFeed: () -> Unit = remember(courses) {
        {
            isRefreshing = true
            courses.refresh()
        }
    }

    // Paging owns the outcome; drop the flag once its reload settles either way.
    val refreshLoadState = courses.loadState.refresh
    LaunchedEffect(refreshLoadState) {
        if (refreshLoadState !is LoadState.Loading) isRefreshing = false
    }

    // Home tab tapped while already on Home: jump to the top and reload,
    val tabReselect = LocalTabReselect.current
    LaunchedEffect(tabReselect, courses) {
        tabReselect.events
            .filter { it == TopLevelDestination.HOME }
            .collect {
                // Long feeds are cut short first so the ride back up stays quick.
                if (listState.firstVisibleItemIndex > SMOOTH_SCROLL_BACK_ITEMS) {
                    listState.scrollToItem(SMOOTH_SCROLL_BACK_ITEMS)
                }
                listState.animateScrollToItem(0)
                refreshFeed()
            }
    }

    val academicFormSubmitTrigger by viewmodel.session.academicFormSubmitTrigger.collectAsState(
        initial = 0
    )

    val isUserLogin by viewmodel.session.isUserLoggedIn.collectAsState(initial = false)
    val isUserFillupAcademicForm: Boolean = academicFormSubmitTrigger > 0
    var showExitDialog by remember { mutableStateOf(false) }

    // Memoize the back handler callback
    val onBackPressed = remember {
        { showExitDialog = true }
    }

    BackHandler(onBack = onBackPressed)

    val wishlistUi by viewmodel.wishlistMutationUiState.collectAsState()

    BaseScreen(topBar = {
        HomeAppBar(
            navigator = navigator,
            action,
            isUserFillupAcademicForm,
            isUserLogin
        )
    }, isTopLevelScreen = true, showLoader = wishlistUi.isMutating) {
        ScolPullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = refreshFeed,
        ) {
            CourseItemView(
                navigator,
                action,
                courses,
                it,
                true,
                listState = listState,
                keepListWhileRefreshing = true
            )
        }
    }

    if (showExitDialog) {
        ExitConfirmationDialog(onConfirm = { closeApp() }, onDismiss = { showExitDialog = false })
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