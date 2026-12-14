package com.getscol.feature.application.data.repository

import kotlinx.coroutines.flow.Flow
import com.getscol.core.domain.DataError
import com.getscol.core.domain.Result
import com.getscol.feature.application.domain.model.request.ApplicationCreateRequestBody
import com.getscol.feature.application.domain.model.response.ApplicationDetails
import com.getscol.feature.application.domain.model.response.ApplicationListResponse
import com.getscol.feature.application.domain.model.response.ApplicationStage

interface ApplicationRepository {
    suspend fun getApplicationStatus(applicationId: String): Flow<Result<ApplicationStage, DataError>>
    suspend fun getApplicationList() : Flow<Result<ApplicationListResponse, DataError>>
    suspend fun createApplication(applicationFormRequest: ApplicationCreateRequestBody) : Flow<Result<String?, DataError>>
    suspend fun getApplicationById(applicationId: String): Flow<Result<ApplicationDetails, DataError>>
    suspend fun deleteDocument(applicationId:String, documentId: String): Flow<Result<Unit, DataError>>
}