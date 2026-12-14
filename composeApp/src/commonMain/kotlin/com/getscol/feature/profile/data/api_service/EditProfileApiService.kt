package com.getscol.feature.profile.data.api_service

import com.getscol.core.domain.DataError
import com.getscol.core.domain.Result
import com.getscol.feature.profile.data.dto.EditProfileDtoResponse

interface EditProfileApiService {
    suspend fun fetchEditProfile(): Result<EditProfileDtoResponse, DataError.Remote>
}

