package com.getscol.feature.academic_form.domain.repository

import kotlinx.coroutines.flow.Flow
import com.getscol.core.domain.DataError
import com.getscol.core.domain.Result
import com.getscol.feature.academic_form.data.academic_dto.AcademicInfoRequest
import com.getscol.feature.academic_form.domain.model.AcademicProfile

interface AcademicRepository {
    fun fetchAcademicInfo(): Flow<Result<AcademicProfile, DataError.Remote>>

    suspend fun updateAcademicInfo(academicInfoRequest: AcademicInfoRequest): Result<Unit, DataError.Remote>
}