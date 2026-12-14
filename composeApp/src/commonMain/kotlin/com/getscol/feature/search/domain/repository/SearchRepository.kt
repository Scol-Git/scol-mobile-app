package com.getscol.feature.search.domain.repository

import app.cash.paging.PagingData
import kotlinx.coroutines.flow.Flow
import com.getscol.core.domain.DataError
import com.getscol.core.domain.Result
import com.getscol.feature.home.domain.model.Course
import com.getscol.feature.search.domain.model.AdvancedFilterOptions
import com.getscol.feature.search.domain.model.AdvancedSearchParams
import com.getscol.feature.search.domain.model.FilterOption

interface SearchRepository {
    fun getSearchResultsStream(
        searchText: String,
        advancedParams: AdvancedSearchParams? = null
    ): Flow<PagingData<Course>>
    suspend fun getSearchHistory(): List<String>
    suspend fun addToSearchHistory(query: String)
    suspend fun removeFromSearchHistory(query: String)
    suspend fun getAdvancedFilterOptions(): Result<AdvancedFilterOptions, DataError.Remote>
    suspend fun getCities(countryId: String): Result<List<FilterOption>, DataError.Remote>
}
