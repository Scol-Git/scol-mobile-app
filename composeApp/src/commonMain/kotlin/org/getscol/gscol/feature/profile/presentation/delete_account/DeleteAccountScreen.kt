package org.getscol.gscol.feature.profile.presentation.delete_account

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.getscol.gscol.core.components.AppTextField
import org.getscol.gscol.core.presentation.BaseScreen
import org.getscol.gscol.core.presentation.components.ConfirmationBottomSheet
import org.getscol.gscol.core.presentation.components.ErrorMsgBottomSheet
import org.getscol.gscol.core.presentation.components.PrimaryButton
import org.getscol.gscol.feature.profile.presentation.ProfileAction
import org.getscol.gscol.feature.profile.presentation.ProfileViewmodel
import org.getscol.gscol.navigation.AccountDeletionEventManager
import org.getscol.gscol.navigation.Navigator
import org.getscol.gscol.navigation.Route
import org.getscol.gscol.theme.appColors
import org.koin.compose.viewmodel.koinViewModel


@Composable
fun DeleteAccountScreenRoute(
    navigator: Navigator,
    viewmodel: ProfileViewmodel = koinViewModel(),
) {
    BaseScreen(title = "Delete Account", onBackPress = navigator::navigateBack) {
        DeleteAccountScreen(navigator = navigator, viewmodel = viewmodel)
    }
}

@Composable
private fun DeleteAccountScreen(
    navigator: Navigator,
    viewmodel: ProfileViewmodel,
) {
    val onAction = viewmodel::onAction
    val state by viewmodel.state.collectAsState()
    var showConfirmSheet by remember { mutableStateOf(false) }

    // Deletion ends the same way a logout does — back on home — and the success sheet is
    // raised by ScolApp, since this screen is no longer composed by then.
    val performDeleteAccount: () -> Unit = {
        onAction(
            ProfileAction.OnDeleteAccount {
                navigator.navigateTo(Route.HomeRoute, true)
                AccountDeletionEventManager.sendDeletionSuccess(
                    "Your account and all its data have been permanently deleted."
                )
            }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
            Text(
                text = "Confirm your password",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = appColors().customPrimaryText
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "For your security, enter your password to delete your account.",
                fontSize = 14.sp,
                color = appColors().customSecondaryText,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            AppTextField(
                value = state.password,
                onValueChange = { onAction(ProfileAction.OnPasswordChange(it)) },
                label = "Password",
                isPassword = true,
                keyboardType = KeyboardType.Password
            )

            Spacer(modifier = Modifier.height(32.dp))

            PrimaryButton(
                text = "Delete Account",
                enabled = state.canDeleteAccount,
                onClick = { showConfirmSheet = true }
            )
        }

        // Blocks the screen while the deletion request is in flight.
        if (state.isDeletingAccount) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = appColors().customPrimary)
            }
        }
    }

    // ── Delete account confirmation bottom sheet ───────────────────────
    ConfirmationBottomSheet(
        showBottomSheet = showConfirmSheet,
        onDismiss = { showConfirmSheet = false },
        title = "Delete Account?",
        message = "Your account and all its data will be permanently deleted. " +
                "This cannot be undone.",
        confirmButtonText = "Yes, Delete Account",
        cancelButtonText = "Keep My Account",
        onConfirm = performDeleteAccount
    )

    // ── Deletion failed ────────────────────────────────────────────────
    ErrorMsgBottomSheet(
        showBottomSheet = state.deleteErrorMessage != null,
        onDismiss = { onAction(ProfileAction.OnDismissDeleteError) },
        message = state.deleteErrorMessage.orEmpty()
    )
}
