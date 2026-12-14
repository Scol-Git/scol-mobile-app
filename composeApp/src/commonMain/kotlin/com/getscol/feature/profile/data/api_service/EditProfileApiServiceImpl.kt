package com.getscol.feature.profile.data.api_service

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import com.getscol.core.data.network.safeApiCall
import com.getscol.core.domain.DataError
import com.getscol.core.domain.Result
import com.getscol.feature.profile.data.dto.EditProfileDtoResponse

class EditProfileApiServiceImpl(
    private val client: HttpClient,
) : EditProfileApiService {
    override suspend fun fetchEditProfile(): Result<EditProfileDtoResponse, DataError.Remote> =
        safeApiCall { client.get("leads/profile") }
}
