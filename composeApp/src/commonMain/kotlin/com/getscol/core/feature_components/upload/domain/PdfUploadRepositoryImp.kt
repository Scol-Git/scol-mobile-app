package com.getscol.core.feature_components.upload.domain

import com.getscol.core.domain.DataError
import com.getscol.core.domain.Result
import com.getscol.core.feature_components.upload.data.model.UploadUrlRequestBody
import com.getscol.core.feature_components.upload.data.model.UploadUrlResponse
import com.getscol.core.feature_components.upload.data.repository.PdfUploadRepository
import com.getscol.core.feature_components.upload.data.service.PdfUploaderService

class PdfUploadRepositoryImp(private val service: PdfUploaderService) : PdfUploadRepository {

    override suspend fun getPdfUploadUrl(
        applicationId: String,
        documentTypeId: String,
        urlRequestBody: UploadUrlRequestBody
    ): Result<UploadUrlResponse, DataError> {
        return service.getPdfUploadUrl(applicationId, documentTypeId, urlRequestBody)
    }

    override suspend fun uploadToS3(
        uploadUrl: String,
        fileBytes: ByteArray,
        uploadProgress: (Float) -> Unit
    ): Result<Unit, DataError> {
        return service.uploadToS3(uploadUrl, fileBytes, uploadProgress)
    }

    override suspend fun confirmUpload(
        applicationId: String,
        documentTypeId: String,
        documentId: String,
        documentVersionId: String
    ): Result<Unit, DataError> {
        return service.confirmUpload(applicationId, documentTypeId, documentId, documentVersionId)
    }

}