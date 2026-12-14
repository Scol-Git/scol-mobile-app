package com.getscol.feature.search.presentation.search_result

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import androidx.paging.map
import app.cash.paging.PagingData
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import com.getscol.core.data.session.Session
import com.getscol.core.domain.Result
import com.getscol.feature.home.domain.model.Course
import com.getscol.feature.home.presentation.HomeAction
import com.getscol.feature.search.domain.model.AdvancedSearchParams
import com.getscol.feature.search.domain.repository.SearchRepository
import com.getscol.feature.wishlist.WishlistMutationUiState
import com.getscol.feature.wishlist.domain.repository.WishlistRepository

data class SearchResultsParams(
    val searchText: String,
    val advancedParams: AdvancedSearchParams?
)

@OptIn(ExperimentalCoroutinesApi::class)
class SearchResultsViewModel(
    private val searchRepository: SearchRepository,
    private val wishlistRepository: WishlistRepository,
    private val session: Session
) : ViewModel() {

    private val wishlistMutationMutex = Mutex()
    private val _wishlistMutationUiState = MutableStateFlow(WishlistMutationUiState())
    val wishlistMutationUiState = _wishlistMutationUiState.asStateFlow()

    private val params = MutableStateFlow<SearchResultsParams?>(null)
    private val favoriteUpdates = MutableStateFlow<Map<String, Boolean>>(emptyMap())

    fun setParams(searchText: String, advancedParams: AdvancedSearchParams?) {
        params.update {
            if (it?.searchText == searchText && it.advancedParams == advancedParams) it
            else SearchResultsParams(searchText, advancedParams)
        }
    }


    val baseCourses: Flow<PagingData<Course>> = params.flatMapLatest { p ->
        if (p == null) flow<PagingData<Course>> { }
        else session.isUserLoggedIn
            .flatMapLatest { isLoggedIn ->
                searchRepository.getSearchResultsStream(
                    searchText = p.searchText,
                    advancedParams = p.advancedParams
                )
            }
    }.cachedIn(viewModelScope)

    val courses: Flow<PagingData<Course>> =
        combine(baseCourses, favoriteUpdates) { pagingData, favourite ->
            pagingData.map { course ->
                favourite[course.courseId]?.let { newValue ->
                    course.copy(isWishListed = newValue)
                } ?: course
            }
        }

    fun onAction(action: HomeAction) {
        when (action) {
            is HomeAction.AddToWishlist -> {
                if(!session.isUserLoggedIn.value){
                    _wishlistMutationUiState.update { it.copy(showLoginPromptBottomSheet = true) }
                    return
                }

                viewModelScope.launch {
                    if (!session.isUserLoggedIn.first()) return@launch
                    wishlistMutationMutex.withLock {
                        _wishlistMutationUiState.update { it.copy(isMutating = true) }
                        try {
                            if (action.isWishListed) {
                                when (wishlistRepository.removeFromWishlist(action.courseId)) {
                                    is Result.Success -> favoriteUpdates.update { it + (action.courseId to false) }
                                    is Result.Error -> Unit
                                }
                            } else {
                                when (wishlistRepository.addToWishlist(action.courseId)) {
                                    is Result.Success -> favoriteUpdates.update { it + (action.courseId to true) }
                                    is Result.Error -> Unit
                                }
                            }
                        } finally {
                            _wishlistMutationUiState.update { it.copy(isMutating = false) }
                        }
                    }
                }
            }

            HomeAction.OnHideLoginPromptBottomSheet -> {
                _wishlistMutationUiState.update { it.copy(showLoginPromptBottomSheet = false) }

            }
        }
    }
}
