package com.getscol.feature.consultant.data.repository

import com.getscol.feature.consultant.data.api_service.ConsultantApiService
import com.getscol.feature.consultant.domain.model.ConsultantModel
import com.getscol.feature.consultant.domain.repository.ConsultantRepository

class ConsultantRepositoryImpl(
    private val apiService: ConsultantApiService
) : ConsultantRepository {
    override suspend fun getConsultants(): Result<List<ConsultantModel>> {
        return try {
            Result.success(apiService.getConsultants())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getConsultantById(id: String): Result<ConsultantModel?> {
        return try {
            Result.success(apiService.getConsultantById(id))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

}