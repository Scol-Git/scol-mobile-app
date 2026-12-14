package com.getscol.feature.consultant.domain.repository

import com.getscol.feature.consultant.domain.model.ConsultantModel

interface ConsultantRepository {
    suspend fun getConsultants(): Result<List<ConsultantModel>>
    suspend fun getConsultantById(id: String): Result<ConsultantModel?>
}