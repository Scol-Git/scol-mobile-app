package com.getscol.feature.course_details.data.api_service

import com.getscol.core.domain.DataError
import com.getscol.core.domain.Result
import com.getscol.feature.course_details.data.dto.CourseDetailsResponseDto

interface CourseDetailsApiService {
    suspend fun getCourseDetails(courseId: String): Result<CourseDetailsResponseDto, DataError.Remote>
}

