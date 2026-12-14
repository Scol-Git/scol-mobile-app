package com.getscol.feature.application.presentation.application_screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import com.getscol.core.data.session.Session
import com.getscol.core.domain.Result
import com.getscol.feature.application.data.repository.ApplicationRepository
import com.getscol.feature.application.domain.model.response.ApplicationInfo

@OptIn(ExperimentalCoroutinesApi::class)
class ApplicationListViewmodel(
    private val repository: ApplicationRepository,
    private val session: Session
) : ViewModel() {

    private val _applicationListUiState = MutableStateFlow(ApplicationListUiState())
    val applicationListUiState: StateFlow<ApplicationListUiState> = _applicationListUiState

    private val _applicationListUiEffect = Channel<ApplicationListUiEffect>(Channel.BUFFERED)
    val applicationListUiEffect = _applicationListUiEffect.receiveAsFlow()


    init {
        getApplicationList()
        viewModelScope.launch {
            session.triggerApplicationListScreen.collect {
                getApplicationList()
            }
        }
    }

    private fun getApplicationList(isRefresh: Boolean = false) {
        viewModelScope.launch {
            repository.getApplicationList()
                .onStart {
                    _applicationListUiState.value = if (isRefresh) {
                        _applicationListUiState.value.copy(isRefreshing = true)
                    } else ApplicationListUiState(
                        isLoading = true,
                    )
                }.collect { result ->
                    when (result) {
                        is Result.Success -> {
                            if (result.data.applications.isEmpty()) {
                                _applicationListUiState.value =
                                    ApplicationListUiState(showEmptyView = true, isLoading = false)
                                return@collect
                            }

                            _applicationListUiState.value = ApplicationListUiState(
                                isLoading = false,
                                isRefreshing = false,
                                applications = result.data.applications,
                                showEmptyView = false
                            )
                        }

                        is Result.Error -> {
                            _applicationListUiState.value = ApplicationListUiState(
                                isLoading = false,
                                isRefreshing = false,
                                showEmptyView = true
                            )
                        }
                    }
                }
        }
    }

    fun onAction(action: ApplicationListAction) {
        when (action) {
            is ApplicationListAction.OnClickApplication -> {
                viewModelScope.launch {
                    _applicationListUiEffect.send(
                        ApplicationListUiEffect.NavigateToApplicationScreen(action.applicationId)
                    )
                }
            }
            is ApplicationListAction.OnRefreshApplicationList -> {
                getApplicationList(true)
            }
        }
    }

}

data class ApplicationListUiState(
    val applications: List<ApplicationInfo>? = null,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val showEmptyView: Boolean = false
)

sealed interface ApplicationListUiEffect {
    data class NavigateToApplicationScreen(val applicationId: String) : ApplicationListUiEffect
}

sealed interface ApplicationListAction {
    data object OnRefreshApplicationList : ApplicationListAction
    data class OnClickApplication(val applicationId: String) : ApplicationListAction
}