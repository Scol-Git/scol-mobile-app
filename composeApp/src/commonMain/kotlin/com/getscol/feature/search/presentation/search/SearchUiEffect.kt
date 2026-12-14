package com.getscol.feature.search.presentation.search

sealed interface SearchUiEffect {
    data class NavigateToResults(val searchText: String) : SearchUiEffect
}