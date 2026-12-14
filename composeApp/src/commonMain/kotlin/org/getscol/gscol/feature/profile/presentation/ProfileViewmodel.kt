package org.getscol.gscol.feature.profile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.getscol.gscol.core.data.session.Session
import org.getscol.gscol.core.domain.Result
import org.getscol.gscol.feature.auth.domain.repository.AuthRepository

class ProfileViewmodel(
    val session: Session,
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileState())
    val state = _state.asStateFlow()

    fun onAction(action: ProfileAction) {
        when (action) {
            is ProfileAction.OnResetPref -> resetPref()
            is ProfileAction.OnPasswordChange ->
                _state.value = _state.value.copy(password = action.password)

            is ProfileAction.OnDeleteAccount -> deleteAccount(action.onDeleted)
            is ProfileAction.OnDismissDeleteError ->
                _state.value = _state.value.copy(deleteErrorMessage = null)
        }
    }

    private fun resetPref() {
        viewModelScope.launch {
            session.resetUserPref()
        }
    }

    /**
     * The repository clears the session on success and [onDeleted] takes the user back
     * to home; on failure nothing is cleared and the message feeds the error sheet so
     * the user can retry.
     */
    private fun deleteAccount(onDeleted: () -> Unit) {
        if (_state.value.isDeletingAccount) return

        viewModelScope.launch {
            _state.value = _state.value.copy(isDeletingAccount = true, deleteErrorMessage = null)

            when (val result = authRepository.deleteAccount(_state.value.password)) {
                is Result.Success -> {
                    _state.value = _state.value.copy(isDeletingAccount = false)
                    onDeleted()
                }

                is Result.Error -> {
                    _state.value = _state.value.copy(
                        isDeletingAccount = false,
                        deleteErrorMessage = result.error.toDeleteAccountUiMessage()
                    )
                }
            }
        }
    }
}

data class ProfileState(
    val password: String = "",
    val isDeletingAccount: Boolean = false,
    val deleteErrorMessage: String? = null,
) {
    /** Deletion can only be confirmed once a password has been typed. */
    val canDeleteAccount: Boolean get() = password.isNotBlank() && !isDeletingAccount
}

sealed interface ProfileAction {
    data object OnResetPref : ProfileAction
    data class OnPasswordChange(val password: String) : ProfileAction
    data class OnDeleteAccount(val onDeleted: () -> Unit) : ProfileAction
    data object OnDismissDeleteError : ProfileAction
}
