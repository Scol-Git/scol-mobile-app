package com.getscol

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.window.ComposeUIViewController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import com.getscol.core.di.initKoin
import com.getscol.navigation.LogoutEventManager
import com.getscol.navigation.NavigationAction
import com.getscol.theme.ScolTheme
import org.getscol.scol_chuker.CmpChucker

fun MainViewController() = ComposeUIViewController {

    initKoin()
    NetworkMonitor.start()

    val scope = rememberCoroutineScope()
    val logoutEvent = remember { MutableStateFlow<NavigationAction?>(null) }

    remember {
        scope.launch {
            LogoutEventManager.logoutEvent.collect {
                logoutEvent.value = it
            }
        }
    }
    val currentLogoutEvent by logoutEvent.collectAsState()
    ScolTheme {
        ScolApp(
            currentLogoutEvent = currentLogoutEvent,
            onLogoutHandler = { logoutEvent.value = null }
        )
    }

    CmpChucker.init()
}