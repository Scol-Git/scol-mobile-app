package com.getscol.feature.search.data.paging

import androidx.paging.PagingState
import app.cash.paging.PagingSource
import com.getscol.core.domain.Result
import com.getscol.feature.home.data.mapper.toCourses
import com.getscol.feature.home.domain.model.Course
import com.getscol.feature.home.domain.model.PaginationRequest
import com.getscol.feature.search.data.api_service.SearchApiService
import com.getscol.feature.search.data.dto.AdvancedSearchFiltersDto
import com.getscol.feature.search.data.dto.AdvancedSearchFlagsDto
import com.getscol.feature.search.data.dto.AdvancedSearchRequestDto
import com.getscol.feature.search.data.dto.IntakeFilterDto
import com.getscol.feature.search.data.dto.AdvancedSearchRangesDto
import com.getscol.feature.search.data.dto.MinMaxDto
import com.getscol.feature.search.data.dto.SearchRequestDto
import com.getscol.feature.search.domain.model.AdvancedFilters
import com.getscol.feature.search.domain.model.AdvancedFlags
import com.getscol.feature.search.domain.model.AdvancedRanges
import com.getscol.feature.search.domain.model.AdvancedSearchParams
import com.getscol.feature.search.domain.model.MinMax

class SearchPagingSource(
    private val searchApiService: SearchApiService,
    private val searchText: String,
    private val advancedParams: AdvancedSearchParams? = null
) : PagingSource<String, Course>() {

    override fun getRefreshKey(state: PagingState<String, Course>): String? = null

    override suspend fun load(params: LoadParams<String>): LoadResult<String, Course> {
        return try {
            val cursor = params.key
            val pagination = PaginationRequest(cursor = cursor, limit = 15)
            val result = if (advancedParams == null) {
                searchApiService.search(
                    SearchRequestDto(
                        pagination = pagination,
                        searchText = searchText,
                    )
                )
            } else {
                searchApiService.advancedSearch(
                    AdvancedSearchRequestDto(
                        pagination = pagination,
                        filters = advancedParams.filters?.toDto(),
                        ranges = advancedParams.ranges?.toDto(),
                        flags = advancedParams.flags?.toDto()
                    )
                )
            }
            when (result) {
                is Result.Success -> {
                    val courses = result.data.data?.courses.orEmpty()
                    val nextCursor = result.data.data?.pagination?.cursor
                    val hasNext = result.data.data?.pagination?.hasNext == true
                    LoadResult.Page(
                        data = courses.toCourses(),
                        prevKey = null,
                        nextKey = if (hasNext && nextCursor != null) nextCursor else null
                    )
                }
                is Result.Error -> LoadResult.Error(Exception(result.error.toString()))
            }
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }
}

private fun AdvancedFilters.toDto(): AdvancedSearchFiltersDto =
    AdvancedSearchFiltersDto(
        countryIds = countryIds,
        cityIds = cityIds,
        programmeIds = programmeIds,
        intake = intake?.let { IntakeFilterDto(year = it.year, fromMonth = it.fromMonth, toMonth = it.toMonth) }
    )

private fun AdvancedRanges.toDto(): AdvancedSearchRangesDto =
    AdvancedSearchRangesDto(
        tuitionFee = tuitionFee?.toDto(),
        durationMonths = durationMonths?.toDto()
    )

private fun MinMax.toDto(): MinMaxDto =
    MinMaxDto(min = min, max = max)

private fun AdvancedFlags.toDto(): AdvancedSearchFlagsDto =
    AdvancedSearchFlagsDto(hasScholarship = hasScholarship)
