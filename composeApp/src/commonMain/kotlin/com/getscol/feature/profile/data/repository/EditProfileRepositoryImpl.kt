package com.getscol.feature.profile.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import com.getscol.core.domain.DataError
import com.getscol.core.domain.Result
import com.getscol.core.domain.map
import com.getscol.feature.profile.data.api_service.DocumentDownloadApiService
import com.getscol.feature.profile.data.api_service.EditProfileApiService
import com.getscol.feature.profile.data.mapper.toDomain
import com.getscol.feature.profile.domain.model.EditProfile
import com.getscol.feature.profile.domain.repository.EditProfileRepository

class EditProfileRepositoryImpl(
    private val apiService: EditProfileApiService,
    private val documentDownloadApiService: DocumentDownloadApiService,
) : EditProfileRepository {
    override fun fetchEditProfile(): Flow<Result<EditProfile, DataError.Remote>> = flow {
        val result = apiService.fetchEditProfile()
        emit(result.map { it.toDomain() })
    }

    override suspend fun getDocumentDownloadUrl(documentId: String): Result<String, DataError.Remote> {
        return when (val result = documentDownloadApiService.requestDownloadLink(documentId)) {
            is Result.Success -> {
                val url = result.data.data?.url
                if (url.isNullOrBlank()) {
                    Result.Error(DataError.Remote.SERIALIZATION)
                } else {
                    Result.Success(url)
                }
            }
            is Result.Error -> Result.Error(result.error)
        }
    }
}
