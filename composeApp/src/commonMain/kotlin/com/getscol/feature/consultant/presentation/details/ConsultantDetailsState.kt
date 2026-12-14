package com.getscol.feature.consultant.presentation.details

import com.getscol.feature.consultant.domain.model.ConsultantModel

data class ConsultantDetailsState(
    val isLoading: Boolean = false,
    val consultant: ConsultantModel? = null,
    val errorMessage: String? = null,
)

