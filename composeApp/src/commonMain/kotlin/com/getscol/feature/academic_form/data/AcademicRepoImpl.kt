package com.getscol.feature.academic_form.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import com.getscol.core.domain.DataError
import com.getscol.core.domain.Result
import com.getscol.core.domain.asUnit
import com.getscol.core.domain.map
import com.getscol.feature.academic_form.data.academic_dto.AcademicInfoRequest
import com.getscol.feature.academic_form.data.api_service.AcademicApiService
import com.getscol.feature.academic_form.data.mapper.toAcademicProfile
import com.getscol.feature.academic_form.domain.model.AcademicProfile
import com.getscol.feature.academic_form.domain.repository.AcademicRepository

class AcademicRepoImpl(private val academicApiService: AcademicApiService) : AcademicRepository {
    override fun fetchAcademicInfo(): Flow<Result<AcademicProfile, DataError.Remote>> = flow {
        val result = academicApiService.fetchAcademicInfo()
        emit(result.map { it.toAcademicProfile() })
    }

    override suspend fun updateAcademicInfo(academicInfoRequest: AcademicInfoRequest): Result<Unit, DataError.Remote> {
        return academicApiService.updateAcademicInfo(academicInfoRequest).asUnit()
    }
}
