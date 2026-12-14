package com.getscol.feature.search.data.api_service

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import com.getscol.core.data.network.markAsNoAuth
import com.getscol.core.data.network.safeApiCall
import com.getscol.core.data.session.Session
import com.getscol.core.domain.DataError
import com.getscol.core.domain.Result
import com.getscol.feature.search.data.dto.AdvancedFiltersResponseDto
import com.getscol.feature.search.data.dto.AdvancedSearchRequestDto
import com.getscol.feature.search.data.dto.CitiesResponseDto
import com.getscol.feature.search.data.dto.SearchRequestDto
import com.getscol.feature.search.data.dto.SearchResponseDto

class SearchApiServiceImpl(
    private val httpClient: HttpClient,
    private val session: Session
) : SearchApiService {
    override suspend fun search(request: SearchRequestDto): Result<SearchResponseDto, DataError.Remote> {
        return safeApiCall {
            httpClient.post("/search") {
                contentType(ContentType.Application.Json)
                setBody(request)
                if (!session.isUserLoggedIn.value) markAsNoAuth()
            }
        }
    }

    override suspend fun advancedSearch(request: AdvancedSearchRequestDto): Result<SearchResponseDto, DataError.Remote> {
        return safeApiCall {
            httpClient.post("/search/advanced") {
                contentType(ContentType.Application.Json)
                setBody(request)
                if (!session.isUserLoggedIn.value) markAsNoAuth()
            }
        }
    }

    override suspend fun getAdvancedFilters(): Result<AdvancedFiltersResponseDto, DataError.Remote> {
        return safeApiCall {
            httpClient.get("/search/advanced/filters") {
                markAsNoAuth()
            }
        }
    }

    override suspend fun getCities(countryId: String): Result<CitiesResponseDto, DataError.Remote> {
        return safeApiCall {
            httpClient.get("/categories/cities") {
                parameter("countryId", countryId)
                markAsNoAuth()
            }
        }
    }
}
