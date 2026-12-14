package org.getscol.gscol

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.debounce
import org.getscol.gscol.bottombar.ScolBottomBar
import org.getscol.gscol.core.presentation.components.APP_BAR_SLIDE_DURATION_MS
import org.getscol.gscol.core.presentation.components.ApiResponseBottomSheet
import org.getscol.gscol.core.presentation.components.AppBarsVisibilityState
import org.getscol.gscol.core.presentation.components.LocalAppBarsVisibility
import org.getscol.gscol.core.presentation.components.LoginPromptBottomSheet
import org.getscol.gscol.navigation.AccountDeletionEventManager
import org.getscol.gscol.navigation.LocalTabReselect
import org.getscol.gscol.navigation.NavigationAction
import org.getscol.gscol.navigation.Route
import org.getscol.gscol.navigation.ScolNavHost
import org.getscol.gscol.navigation.TabReselectBus
import org.getscol.gscol.navigation.TopLevelDestination
import org.getscol.gscol.navigation.rememberNavigator
import org.getscol.scol_chuker.ui.overlay.CmpChuckerOverlay
import org.jetbrains.compose.resources.stringResource
import scol.composeapp.generated.resources.Res
import scol.composeapp.generated.resources.account_deleted
import kotlin.time.Duration.Companion.milliseconds

/** Scroll deltas below this are ignored so the bar does not flicker on tiny moves. */
private const val BOTTOM_BAR_SCROLL_THRESHOLD = 1f

/** Route names of the destinations that keep the bottom bar, resolved once per process. */
private val topLevelRouteNames: Set<String?> by lazy {
    TopLevelDestination.entries.mapTo(mutableSetOf()) { it.route::class.qualifiedName }
}

@OptIn(FlowPreview::class)
@Composable
fun ScolApp(
    currentLogoutEvent: NavigationAction? = null,
    onLogoutHandler: () -> Unit = {}
) {
    val navController = rememberNavController()

    var authMessage by remember { mutableStateOf<String?>(null) }
    // Account deletion drops the user on home, so the confirmation is shown from here
    // rather than from the profile screen that started it.
    var accountDeletedMessage by remember { mutableStateOf<String?>(null) }
    val navigator = rememberNavigator(navController) { msg ->
        authMessage = msg
    }

    authMessage?.let { message ->
        LoginPromptBottomSheet(
            message = message,
            onDismiss = { authMessage = null },
            onLoginClick = {
                authMessage = null
                navigator.navigateTo(Route.Login)
            }
        )
    }

    LaunchedEffect(Unit) {
        AccountDeletionEventManager.deletionSuccessEvent.collect { message ->
            accountDeletedMessage = message
        }
    }

    accountDeletedMessage?.let { message ->
        ApiResponseBottomSheet(
            showBottomSheet = true,
            onDismiss = { accountDeletedMessage = null },
            isSuccess = true,
            title = stringResource(Res.string.account_deleted),
            message = message
        )
    }

    // Get the current showing screen
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    //Determine if bottom bar should show
    val shouldShowBottomBar = topLevelRouteNames.contains(currentRoute?.substringBefore("?"))

    // Hidden while the user scrolls the content up (finger moving up, list going
    // down) and shown again only on a downward scroll - stopping does not bring
    // them back. Shared with the screens' top bars through [LocalAppBarsVisibility].
    val barsVisibility = remember { AppBarsVisibilityState() }

    val bottomBarScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (available.y < -BOTTOM_BAR_SCROLL_THRESHOLD) {
                    barsVisibility.isVisible = false
                } else if (available.y > BOTTOM_BAR_SCROLL_THRESHOLD) {
                    barsVisibility.isVisible = true
                }
                return Offset.Zero
            }
        }
    }

    // Tapping the tab you are already on is not navigation; the screen handles it.
    val tabReselect = remember { TabReselectBus() }

    // A new screen always starts with the bars on screen.
    LaunchedEffect(currentRoute) { barsVisibility.isVisible = true }

    LaunchedEffect(currentLogoutEvent){
        currentLogoutEvent?.let { navigator.navigateTo(Route.HomeRoute, true) }
        onLogoutHandler()
    }

    // Remembered so recomposition does not build a new flow and restart the collection.
    val onlineFlow = remember { NetworkStatus.isAvailable.debounce(1000L.milliseconds) }
    val isOnline by onlineFlow.collectAsState(initial = true)

    Box(modifier = Modifier.fillMaxSize()) {
        CompositionLocalProvider(
            LocalAppBarsVisibility provides barsVisibility,
            LocalTabReselect provides tabReselect,
        ) {
            Scaffold(
                bottomBar = {
                    if (shouldShowBottomBar) {
                        val barHeightPx = remember { mutableIntStateOf(0) }
                        val slideFraction = animateFloatAsState(
                            targetValue = if (barsVisibility.isVisible) 0f else 1f,
                            animationSpec = tween(
                                durationMillis = APP_BAR_SLIDE_DURATION_MS,
                                easing = FastOutSlowInEasing
                            ),
                            label = "bottomBarSlide",
                        )

                        ScolBottomBar(
                            destinations = TopLevelDestination.entries,
                            currentRoute = currentRoute,
                            onNavigateDestination = { destination ->
                                val isReselect = currentRoute?.substringBefore("?") ==
                                        destination.route::class.qualifiedName
                                if (isReselect) {
                                    // Same tab tapped again: let the screen react and
                                    // bring the bars back, since no route change will.
                                    barsVisibility.isVisible = true
                                    tabReselect.reselected(destination)
                                } else {
                                    navigator.navigateToTopLevel(destination)
                                }
                            },
                            // Both reads happen inside the layer block, so a frame of this
                            // animation costs one draw pass: no recomposition, no re-measure,
                            // and the bar never leaves composition.
                            modifier = Modifier
                                .onSizeChanged { barHeightPx.intValue = it.height }
                                .graphicsLayer {
                                    translationY = slideFraction.value * barHeightPx.intValue
                                },
                        )
                    }
                }
            ) { paddingValues ->
                // The bottom bar is translucent and floats over the content, so screens
                // are not inset by [paddingValues]; they reserve room with
                // ScolBottomBarDefaults.ContentOverlap instead.
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .nestedScroll(bottomBarScrollConnection)
                ) {
                    ScolNavHost(
                        navController = navController,
                        navigator = navigator,
                    )
                }
            }


        }

        AnimatedVisibility(
            visible = !isOnline,
            enter = slideInVertically() + fadeIn(),
            exit = slideOutVertically() + fadeOut()
        ) { NoInternetScreen() }
    }

    CmpChuckerOverlay()

}