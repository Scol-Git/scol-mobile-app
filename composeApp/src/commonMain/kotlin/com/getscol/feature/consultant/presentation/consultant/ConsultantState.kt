package com.getscol.feature.consultant.presentation.consultant

import com.getscol.feature.consultant.domain.model.ConsultantModel

data class ConsultantState(
    val isLoading: Boolean = false,
    val items: List<ConsultantModel> = emptyList(),
    val errorMessage: String? = null,
)

