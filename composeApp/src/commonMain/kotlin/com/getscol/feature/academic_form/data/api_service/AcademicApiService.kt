package com.getscol.feature.academic_form.data.api_service

import com.getscol.core.data.dto.BaseDto
import com.getscol.core.domain.DataError
import com.getscol.core.domain.Result
import com.getscol.feature.academic_form.data.academic_dto.AcademicInfoDtoResponse
import com.getscol.feature.academic_form.data.academic_dto.AcademicInfoRequest

interface AcademicApiService {
    suspend fun fetchAcademicInfo(): Result<AcademicInfoDtoResponse, DataError.Remote>
    suspend fun updateAcademicInfo(academicInfoRequest: AcademicInfoRequest): Result<BaseDto, DataError.Remote>
}