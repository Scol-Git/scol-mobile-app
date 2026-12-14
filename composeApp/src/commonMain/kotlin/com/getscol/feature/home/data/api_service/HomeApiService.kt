package com.getscol.feature.home.data.api_service

import com.getscol.core.domain.DataError
import com.getscol.core.domain.Result

import com.getscol.feature.home.data.dto.HomeResponseDto
import com.getscol.feature.home.domain.model.CourseRequest

interface HomeApiService {
    suspend fun getHomeData(courseRequest: CourseRequest, isLogin: Boolean): Result<HomeResponseDto, DataError.Remote>
}
