package com.getscol.feature.home.domain.repository

import app.cash.paging.PagingData
import kotlinx.coroutines.flow.Flow
import com.getscol.feature.home.domain.model.Course

interface HomeRepository {
    suspend fun getHomeCoursesStream(
        isLoggedIn: Boolean,
        isEligible: String? = null
    ): Flow<PagingData<Course>>
}