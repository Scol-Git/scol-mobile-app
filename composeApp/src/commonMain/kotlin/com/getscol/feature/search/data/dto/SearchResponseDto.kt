package com.getscol.feature.search.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import com.getscol.core.data.dto.BaseDto
import com.getscol.feature.home.data.dto.CourseListDto

@Serializable
data class SearchResponseDto(
    @SerialName("data") val data: CourseListDto? = null
) : BaseDto()
