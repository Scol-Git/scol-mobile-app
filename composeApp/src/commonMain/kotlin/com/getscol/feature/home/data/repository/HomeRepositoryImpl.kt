package com.getscol.feature.home.data.repository

import app.cash.paging.Pager
import app.cash.paging.PagingConfig
import app.cash.paging.PagingData
import kotlinx.coroutines.flow.Flow
import com.getscol.feature.auth.data.AuthTokenProvider
import com.getscol.feature.home.data.api_service.HomeApiService
import com.getscol.feature.home.data.paging.HomePagingSource
import com.getscol.feature.home.domain.model.Course
import com.getscol.feature.home.domain.repository.HomeRepository

class HomeRepositoryImpl(
    private val homeApiService: HomeApiService,
) : HomeRepository {

    override suspend fun getHomeCoursesStream(
        isLoggedIn: Boolean,
        isEligible: String?
    ): Flow<PagingData<Course>> {
        return Pager(
            config = PagingConfig(
                pageSize = 4,
                enablePlaceholders = false,
                prefetchDistance = 10
            ),
            pagingSourceFactory = {
                HomePagingSource(
                    homeApiService,
                    isLoggedIn,
                    isEligible ?: "ELIGIBLE_ONLY"
                )
            }
        ).flow
    }
}