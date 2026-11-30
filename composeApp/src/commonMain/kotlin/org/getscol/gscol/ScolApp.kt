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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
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
import org.getscol.gscol.core.presentation.components.LoginPromptBottomSheet
import org.getscol.gscol.navigation.NavigationAction
import org.getscol.gscol.navigation.Route
import org.getscol.gscol.navigation.ScolNavHost
import org.getscol.gscol.navigation.TopLevelDestination
import org.getscol.gscol.navigation.rememberNavigator
import org.getscol.scol_chuker.ui.overlay.CmpChuckerOverlay
import kotlin.time.Duration.Companion.milliseconds

/** Scroll deltas below this are ignored so the bar does not flicker on tiny moves. */
private const val BOTTOM_BAR_SCROLL_THRESHOLD = 1f

private const val BOTTOM_BAR_SLIDE_DURATION_MS = 250

/** How long the content must stay still before the bar comes back on its own. */
private const val BOTTOM_BAR_IDLE_DELAY_MS = 250L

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

    // Get the current showing screen
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    //Determine if bottom bar should show
    val shouldShowBottomBar = topLevelRouteNames.contains(currentRoute?.substringBefore("?"))

    // Hidden while the user scrolls the content up (finger moving up, list going
    // down), shown again on the first downward scroll or once scrolling stops.
    var isBottomBarVisible by remember { mutableStateOf(true) }

    // Bumped on every scroll frame that moves the content; the idle effect below
    // watches it to notice when scrolling (drag or fling) has stopped.
    val scrollActivity = remember { mutableLongStateOf(0L) }

    val bottomBarScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (available.y < -BOTTOM_BAR_SCROLL_THRESHOLD) {
                    isBottomBarVisible = false
                    scrollActivity.longValue++
                } else if (available.y > BOTTOM_BAR_SCROLL_THRESHOLD) {
                    isBottomBarVisible = true
                    scrollActivity.longValue++
                }
                return Offset.Zero
            }
        }
    }

    // Scrolling stopped (finger lifted and any fling settled) -> bring the bar back.
    LaunchedEffect(Unit) {
        snapshotFlow { scrollActivity.longValue }
            .debounce(BOTTOM_BAR_IDLE_DELAY_MS.milliseconds)
            .collect { isBottomBarVisible = true }
    }

    // A new screen always starts with the bar on screen.
    LaunchedEffect(currentRoute) { isBottomBarVisible = true }

    LaunchedEffect(currentLogoutEvent){
        currentLogoutEvent?.let { navigator.navigateTo(Route.HomeRoute, true) }
        onLogoutHandler()
    }

    // Remembered so recomposition does not build a new flow and restart the collection.
    val onlineFlow = remember { NetworkStatus.isAvailable.debounce(1000L.milliseconds) }
    val isOnline by onlineFlow.collectAsState(initial = true)

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            bottomBar = {
                if (shouldShowBottomBar) {
                    val barHeightPx = remember { mutableIntStateOf(0) }
                    val slideFraction = animateFloatAsState(
                        targetValue = if (isBottomBarVisible) 0f else 1f,
                        animationSpec = tween(
                            durationMillis = BOTTOM_BAR_SLIDE_DURATION_MS,
                            easing = FastOutSlowInEasing
                        ),
                        label = "bottomBarSlide",
                    )

                    ScolBottomBar(
                        destinations = TopLevelDestination.entries,
                        currentRoute = currentRoute,
                        onNavigateDestination = { destinations ->
                            navigator.navigateToTopLevel(destinations)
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


        AnimatedVisibility(
            visible = !isOnline,
            enter = slideInVertically() + fadeIn(),
            exit = slideOutVertically() + fadeOut()
        ) { NoInternetScreen() }
    }

    CmpChuckerOverlay()

}