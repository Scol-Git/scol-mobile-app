package com.getscol.feature.application.data.api_service

import com.getscol.core.domain.DataError
import com.getscol.core.domain.Result
import com.getscol.feature.application.data.dto.request.ApplicationCreateRequestBodyDto
import com.getscol.feature.application.data.dto.response.ApplicationCreateResponseDto
import com.getscol.feature.application.data.dto.response.ApplicationDetailsResponseDto
import com.getscol.feature.application.data.dto.response.ApplicationListResponseDto
import com.getscol.feature.application.data.dto.response.ApplicationStageResponseDto

interface ApplicationApiService {

    suspend fun getApplicationStatus(applicationId: String): Result<ApplicationStageResponseDto, DataError>
    suspend fun getApplicationList(): Result<ApplicationListResponseDto, DataError>
    suspend fun createApplication(applicationFormRequest: ApplicationCreateRequestBodyDto): Result<ApplicationCreateResponseDto, DataError>
    suspend fun getApplicationById(applicationId: String): Result<ApplicationDetailsResponseDto, DataError>
    suspend fun deleteDocument(applicationId:String, documentId: String): Result<Unit, DataError>

}