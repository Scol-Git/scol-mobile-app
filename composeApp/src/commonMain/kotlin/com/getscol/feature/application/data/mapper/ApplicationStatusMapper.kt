package com.getscol.feature.application.data.mapper

import com.getscol.feature.application.data.dto.response.ApplicationProgressBarItemDto
import com.getscol.feature.application.data.dto.response.ApplicationStageDataDto
import com.getscol.feature.application.data.dto.response.ApplicationStageItemDto
import com.getscol.feature.application.domain.model.response.ApplicationStage
import com.getscol.feature.application.domain.model.response.ProgressItems
import com.getscol.feature.application.domain.model.response.StageItem
import com.getscol.feature.application.presentation.ApplicationStageState


fun ApplicationStageDataDto.toDomain(): ApplicationStage {
    return ApplicationStage(
        totalStages = totalStages ?: 0,
        completedStages = completedStages ?: 0,
        currentStage = currentStage?.toDomain(),
        progressItems = progressBarItems?.map { it.toDomain() } ?: emptyList()
    )
}

fun ApplicationStageItemDto.toDomain(): StageItem {
    return StageItem(
        stageCode = stageCode.orEmpty(),
        stageName = stageName.orEmpty()
    )
}

fun ApplicationProgressBarItemDto.toDomain(): ProgressItems {
    return ProgressItems(
        stageCode = stageCode.orEmpty(),
        stageName = stageName.orEmpty(),
        order = order ?: 0,
        state = state.toStageState()
    )
}

fun String?.toStageState(): ApplicationStageState {
    return when (this?.uppercase()) {
        "COMPLETED" -> ApplicationStageState.COMPLETED
        "CURRENT" -> ApplicationStageState.CURRENT
        "UPCOMING" -> ApplicationStageState.UPCOMING
        else -> ApplicationStageState.UNKNOWN
    }
}