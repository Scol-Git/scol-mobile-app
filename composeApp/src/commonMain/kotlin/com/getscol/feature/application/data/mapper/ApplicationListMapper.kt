package com.getscol.feature.application.data.mapper

import com.getscol.feature.application.data.dto.response.ApplicationDto
import com.getscol.feature.application.data.dto.response.ApplicationListResponseDto
import com.getscol.feature.application.data.dto.response.StageDto
import com.getscol.feature.application.domain.model.response.ApplicationInfo
import com.getscol.feature.application.domain.model.response.ApplicationListResponse
import com.getscol.feature.application.domain.model.response.Stage

fun ApplicationListResponseDto.toDomain(): ApplicationListResponse =
    ApplicationListResponse(
        applications = data?.applications
            ?.mapNotNull { it.toDomain() }
            ?: emptyList()
    )

fun ApplicationDto.toDomain(): ApplicationInfo? {
    val id = applicationId ?: return null

    return ApplicationInfo(
        applicationId = id,
        universityLogoUrl = applicationOverview?.universityInfo?.universityLogoUrl,
        universityName = applicationOverview?.universityInfo?.universityName,
        courseName = applicationOverview?.courseInfo?.courseName,
        currentStage = applicationOverview?.currentStage?.toDomain(),
    )
}

fun StageDto.toDomain(): Stage = Stage(stageCode = stageCode, applicationStageName = stageName)