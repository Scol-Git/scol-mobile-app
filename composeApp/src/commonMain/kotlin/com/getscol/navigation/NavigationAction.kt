package com.getscol.navigation

sealed interface NavigationAction {
    data object NavigateToLogInScreen : NavigationAction
}

