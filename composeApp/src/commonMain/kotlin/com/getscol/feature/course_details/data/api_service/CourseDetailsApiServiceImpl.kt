package com.getscol.feature.course_details.data.api_service

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import com.getscol.core.data.network.markAsNoAuth
import com.getscol.core.data.network.safeApiCall
import com.getscol.core.data.session.Session
import com.getscol.core.domain.DataError
import com.getscol.core.domain.Result
import com.getscol.feature.course_details.data.dto.CourseDetailsResponseDto

class CourseDetailsApiServiceImpl(
    private val httpClient: HttpClient,
    private val session: Session
) : CourseDetailsApiService {

    override suspend fun getCourseDetails(courseId: String): Result<CourseDetailsResponseDto, DataError.Remote> {
        return safeApiCall {
            httpClient.get("/courses/$courseId") {
                if (!session.isUserLoggedIn.value) markAsNoAuth()
            }
        }
    }
}
