package com.getscol.feature.application.data.api_service

import io.ktor.client.HttpClient
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import com.getscol.core.data.network.newSafeApiCall
import com.getscol.core.domain.DataError
import com.getscol.core.domain.Result
import com.getscol.feature.application.data.dto.request.ApplicationCreateRequestBodyDto
import com.getscol.feature.application.data.dto.response.ApplicationCreateResponseDto
import com.getscol.feature.application.data.dto.response.ApplicationDetailsResponseDto
import com.getscol.feature.application.data.dto.response.ApplicationListResponseDto
import com.getscol.feature.application.data.dto.response.ApplicationStageResponseDto

class ApplicationApiServiceImp(private val httpClient: HttpClient) : ApplicationApiService {
    override suspend fun getApplicationStatus(applicationId: String): Result<ApplicationStageResponseDto, DataError> {
        return newSafeApiCall {
            httpClient.get("/applications/${applicationId}/stage-progress")
        }
    }

    override suspend fun getApplicationList(): Result<ApplicationListResponseDto, DataError> {
        return newSafeApiCall {
            httpClient.get("applications")
        }
    }

    override suspend fun createApplication(applicationFormRequest: ApplicationCreateRequestBodyDto): Result<ApplicationCreateResponseDto, DataError> {
        return newSafeApiCall {
            httpClient.post("applications") {
                setBody(applicationFormRequest)
            }
        }
    }

    override suspend fun getApplicationById(applicationId: String): Result<ApplicationDetailsResponseDto, DataError> {
        return newSafeApiCall {
            httpClient.get("applications/${applicationId}")
        }
    }

    override suspend fun deleteDocument(
        applicationId: String,
        documentId: String
    ): Result<Unit, DataError> {
        return newSafeApiCall {
            httpClient.delete("applications/${applicationId}/documents/${documentId}")
        }
    }

}