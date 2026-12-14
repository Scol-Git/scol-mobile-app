package com.getscol.feature.home.data.paging

import androidx.paging.PagingState
import app.cash.paging.PagingSource
import com.getscol.core.domain.Result
import com.getscol.feature.home.data.api_service.HomeApiService
import com.getscol.feature.home.data.mapper.toCourses
import com.getscol.feature.home.domain.model.Course
import com.getscol.feature.home.domain.model.CourseRequest
import com.getscol.feature.home.domain.model.PaginationRequest

class HomePagingSource(
    private val homeApiService: HomeApiService,
    private val isUserLogin: Boolean,
    private val isEligible: String?
) : PagingSource<String, Course>() {

    override fun getRefreshKey(state: PagingState<String, Course>): String? = null

    override suspend fun load(params: LoadParams<String>): LoadResult<String, Course> {
        return try {
            val cursor = params.key
            val courseRequest = CourseRequest(
                pagination = PaginationRequest(cursor = cursor, limit = 20),
                listType = isEligible
            )

            val result = homeApiService.getHomeData(courseRequest, isUserLogin)
            when (result) {
                is Result.Success -> {

                    val courses = result.data.data?.courses.orEmpty()
                    val nextCursor = result.data.data?.pagination?.cursor
                    println("UserState===> ${result.data.data?.userState}")
                    LoadResult.Page(
                        data = courses.toCourses(),
                        prevKey = null,
                        nextKey = if(cursor == nextCursor) null else nextCursor
                    )
                }

                is Result.Error -> {
                    LoadResult.Error(Exception(result.error.toString()))
                }
            }

        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }
}