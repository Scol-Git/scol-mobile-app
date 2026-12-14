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
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import scol.composeapp.generated.resources.Res
import scol.composeapp.generated.resources.account_deleted_message
import scol.composeapp.generated.resources.confirm_your_password
import scol.composeapp.generated.resources.delete_account
import scol.composeapp.generated.resources.delete_account_password_prompt
import scol.composeapp.generated.resources.delete_account_question
import scol.composeapp.generated.resources.delete_account_warning
import scol.composeapp.generated.resources.keep_my_account
import scol.composeapp.generated.resources.password
import scol.composeapp.generated.resources.yes_delete_account


@Composable
fun DeleteAccountScreenRoute(
    navigator: Navigator,
    viewmodel: ProfileViewmodel = koinViewModel(),
) {
    BaseScreen(title = stringResource(Res.string.delete_account), onBackPress = navigator::navigateBack) {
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
    val accountDeletedMessage = stringResource(Res.string.account_deleted_message)
    val performDeleteAccount: () -> Unit = {
        onAction(
            ProfileAction.OnDeleteAccount {
                navigator.navigateTo(Route.HomeRoute, true)
                AccountDeletionEventManager.sendDeletionSuccess(accountDeletedMessage)
            }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
            Text(
                text = stringResource(Res.string.confirm_your_password),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = appColors().customPrimaryText
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(Res.string.delete_account_password_prompt),
                fontSize = 14.sp,
                color = appColors().customSecondaryText,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            AppTextField(
                value = state.password,
                onValueChange = { onAction(ProfileAction.OnPasswordChange(it)) },
                label = stringResource(Res.string.password),
                isPassword = true,
                keyboardType = KeyboardType.Password
            )

            Spacer(modifier = Modifier.height(32.dp))

            PrimaryButton(
                text = stringResource(Res.string.delete_account),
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
        title = stringResource(Res.string.delete_account_question),
        message = stringResource(Res.string.delete_account_warning),
        confirmButtonText = stringResource(Res.string.yes_delete_account),
        cancelButtonText = stringResource(Res.string.keep_my_account),
        onConfirm = performDeleteAccount
    )

    // ── Deletion failed ────────────────────────────────────────────────
    ErrorMsgBottomSheet(
        showBottomSheet = state.deleteErrorMessage != null,
        onDismiss = { onAction(ProfileAction.OnDismissDeleteError) },
        message = state.deleteErrorMessage.orEmpty()
    )
}
