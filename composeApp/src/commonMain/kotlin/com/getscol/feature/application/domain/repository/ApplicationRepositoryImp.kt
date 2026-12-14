package com.getscol.feature.application.domain.repository

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import com.getscol.core.domain.DataError
import com.getscol.core.domain.Result
import com.getscol.core.domain.map
import com.getscol.feature.application.data.api_service.ApplicationApiService
import com.getscol.feature.application.data.mapper.toDomain
import com.getscol.feature.application.data.repository.ApplicationRepository
import com.getscol.feature.application.domain.model.request.ApplicationCreateRequestBody
import com.getscol.feature.application.domain.model.response.ApplicationDetails
import com.getscol.feature.application.domain.model.response.ApplicationListResponse
import com.getscol.feature.application.domain.model.response.ApplicationStage
import toDto

class ApplicationRepositoryImp(private val applicationService: ApplicationApiService) :
    ApplicationRepository {

    override suspend fun getApplicationStatus(applicationId: String): Flow<Result<ApplicationStage, DataError>> {
        return flow {
            val result = applicationService.getApplicationStatus(applicationId)
            emit(result.map { it.data?.toDomain() ?: ApplicationStage() })
        }.flowOn(Dispatchers.IO)
    }

    override suspend fun getApplicationList(): Flow<Result<ApplicationListResponse, DataError>> {
        return flow {
            val result = applicationService.getApplicationList()
            emit(result.map { it.toDomain() })
        }.flowOn(Dispatchers.IO)
    }

    override suspend fun createApplication(applicationFormRequest: ApplicationCreateRequestBody): Flow<Result<String?, DataError>> {
        return flow {
            val result = applicationService.createApplication(applicationFormRequest.toDto())
            emit(result.map { it.data?.applicationId })
        }.flowOn(Dispatchers.IO)
    }

    override suspend fun getApplicationById(applicationId: String): Flow<Result<ApplicationDetails, DataError>> {
        return flow {
            val result = applicationService.getApplicationById(applicationId)
            emit(result.map { it.toDomain() })
        }.flowOn(Dispatchers.IO)
    }

    override suspend fun deleteDocument(
        applicationId: String,
        documentId: String
    ): Flow<Result<Unit, DataError>> {
        return flow {
            val result = applicationService.deleteDocument(applicationId, documentId)
            emit(result.map { })
        }.flowOn(Dispatchers.IO)
    }

}