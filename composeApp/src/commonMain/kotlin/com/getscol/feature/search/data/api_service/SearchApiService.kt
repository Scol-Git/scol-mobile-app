package com.getscol.feature.search.data.api_service

import com.getscol.core.domain.DataError
import com.getscol.core.domain.Result
import com.getscol.feature.search.data.dto.AdvancedFiltersResponseDto
import com.getscol.feature.search.data.dto.AdvancedSearchRequestDto
import com.getscol.feature.search.data.dto.CitiesResponseDto
import com.getscol.feature.search.data.dto.SearchRequestDto
import com.getscol.feature.search.data.dto.SearchResponseDto

interface SearchApiService {
    suspend fun search(request: SearchRequestDto): Result<SearchResponseDto, DataError.Remote>
    suspend fun advancedSearch(request: AdvancedSearchRequestDto): Result<SearchResponseDto, DataError.Remote>
    suspend fun getAdvancedFilters(): Result<AdvancedFiltersResponseDto, DataError.Remote>
    suspend fun getCities(countryId: String): Result<CitiesResponseDto, DataError.Remote>
}
