package com.getscol.feature.search.presentation.search

data class SearchState(
    val query: String = "",
    val searchHistory: List<String> = emptyList()
)