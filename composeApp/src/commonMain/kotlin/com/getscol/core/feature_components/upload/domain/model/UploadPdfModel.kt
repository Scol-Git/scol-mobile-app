package com.getscol.core.feature_components.upload.domain.model

import com.getscol.core.presentation.components.PickedFile

data class UploadPdfModel(
    val documentTypeId: String,
    val applicationId: String,
    val pickedFile : PickedFile,
)