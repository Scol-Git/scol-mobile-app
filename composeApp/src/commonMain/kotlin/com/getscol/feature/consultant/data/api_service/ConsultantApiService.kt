package com.getscol.feature.consultant.data.api_service

import com.getscol.feature.consultant.domain.model.ConsultantModel

interface ConsultantApiService {
    suspend fun getConsultants(): List<ConsultantModel>
    suspend fun getConsultantById(id: String): ConsultantModel?
}