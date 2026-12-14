package com.getscol.feature.profile.domain.repository

import kotlinx.coroutines.flow.Flow
import com.getscol.core.domain.DataError
import com.getscol.core.domain.Result
import com.getscol.feature.profile.domain.model.EditProfile

interface EditProfileRepository {
    fun fetchEditProfile(): Flow<Result<EditProfile, DataError.Remote>>
    suspend fun getDocumentDownloadUrl(documentId: String): Result<String, DataError.Remote>
}
