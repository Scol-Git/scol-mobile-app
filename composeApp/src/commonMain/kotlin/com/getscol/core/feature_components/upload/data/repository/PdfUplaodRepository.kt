package com.getscol.core.feature_components.upload.data.repository

import com.getscol.core.domain.DataError
import com.getscol.core.domain.Result
import com.getscol.core.feature_components.upload.data.model.UploadUrlRequestBody
import com.getscol.core.feature_components.upload.data.model.UploadUrlResponse

interface PdfUploadRepository {
    suspend fun getPdfUploadUrl(
        applicationId: String,
        documentTypeId: String,
        urlRequestBody: UploadUrlRequestBody
    ): Result<UploadUrlResponse, DataError>

    suspend fun uploadToS3(
        uploadUrl: String,
        fileBytes: ByteArray,
        uploadProgress: (Float) -> Unit
    ): Result<Unit, DataError>

    suspend fun confirmUpload(
        applicationId: String,
        documentTypeId: String,
        documentId: String,
        documentVersionId: String
    ): Result<Unit, DataError>
}