package com.getscol.feature.academic_form.presentation

import com.getscol.feature.academic_form.domain.model.Degree
import com.getscol.feature.academic_form.domain.model.EnglishTest
import com.getscol.feature.academic_form.domain.model.Preference

data class AcademicUiState(
    val ssc: Degree? = null,
    val hsc: Degree? = null,
    val bsc: Degree? = null,
    val msc: Degree? = null,

    val lastInstitute: String? = null,
    val lastInstituteEditable: Boolean? = true,

    val testTypeList: List<EnglishTest>? = null,
    val selectedTestType: EnglishTest? = null,

    val programmePreferenceList: List<Preference>? = null,
    val selectedProgrammePreference: Preference? = null,
    val selectedProgrammePreferenceEditable: Boolean? = null,

    val programmeCountryList: List<Preference>? = null,
    val selectedCountryPreference: Preference? = null,
    val selectedCountryPreferenceEditable: Boolean? = null,

    val showLoader: Boolean = true,
    val formSubmitSuccess: Boolean  = false,
    val enableSubmitButton: Boolean = false,

    val showApiResponseBottomSheet: Boolean = false,
    val isApiSuccess: Boolean = false,
    val successMsg: String = "",
    val errorMsg: String = ""
)

fun List<Preference>.toListDropDownUiModel() = map { it.toDropDownUiModel() }

fun List<EnglishTest>.toListDropDownUiModel2() = map { it.toDropDownUiModel2() }

fun Preference.toDropDownUiModel() = DropDownUiModel(id.orEmpty(), name.orEmpty())

fun EnglishTest.toDropDownUiModel2() = DropDownUiModel(testId.orEmpty(), testName.orEmpty())


data class DropDownUiModel(
    val id: String? = null,
    val itemName: String? = null
)