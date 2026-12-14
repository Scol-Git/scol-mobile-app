package com.getscol.feature.profile.data.api_service

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import com.getscol.core.data.network.safeApiCall
import com.getscol.core.domain.DataError
import com.getscol.core.domain.Result

class DocumentDownloadApiServiceImpl(
    private val client: HttpClient,
) : DocumentDownloadApiService {

    override suspend fun requestDownloadLink(
        documentId: String,
    ): Result<DocumentDownloadUrlResponse, DataError.Remote> = safeApiCall {
        client.get("leads/profile/documents/$documentId")
    }
}
