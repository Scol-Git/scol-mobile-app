package com.getscol.feature.course_details.domain.repository

import com.getscol.core.domain.DataError
import com.getscol.core.domain.Result
import com.getscol.feature.course_details.domain.model.CourseDetails

interface CourseDetailsRepository {
    suspend fun getCourseDetails(courseId: String): Result<CourseDetails, DataError.Remote>
}

