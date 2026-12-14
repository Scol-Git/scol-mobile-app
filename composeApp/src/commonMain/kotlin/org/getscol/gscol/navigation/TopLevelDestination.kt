package org.getscol.gscol.navigation

import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.StringResource
import scol.composeapp.generated.resources.Res
import scol.composeapp.generated.resources.nav_application
import scol.composeapp.generated.resources.nav_consultant
import scol.composeapp.generated.resources.nav_home
import scol.composeapp.generated.resources.profile

enum class TopLevelDestination(
    val route: Any,
    val icon: String,
    val label: StringResource
) {

    HOME(
        route = Route.HomeRoute,
        icon = "files/ic_home.svg",
        label = Res.string.nav_home
    ),

    APPLICATION(
        route = Route.ApplicationList,
        icon = "files/ic_com.svg",
        label = Res.string.nav_application
    ),

    CONSULTANT(
        route = Route.Consultant,
        icon = "files/ic_consultant.svg",
        label = Res.string.nav_consultant
    ),

    PROFILE(
        route = Route.Profile,
        icon = "files/ic_profile.svg",
        label = Res.string.profile
    );

    @OptIn(ExperimentalResourceApi::class)
    fun getIconUri(): String = Res.getUri(icon)
}