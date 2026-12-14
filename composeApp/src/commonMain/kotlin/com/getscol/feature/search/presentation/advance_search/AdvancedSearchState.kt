package com.getscol.feature.search.presentation.advance_search

import com.getscol.core.components.DropdownOption

data class AdvancedSearchState(
    val countryOptions: List<DropdownOption> = emptyList(),
    val cityOptions: List<DropdownOption> = emptyList(),
    val courseOptions: List<DropdownOption> = emptyList(),
    val selectedCountry: DropdownOption? = null,
    val selectedCity: DropdownOption? = null,
    val selectedCourse: DropdownOption? = null,
    val selectedIntakeYear: Int = 2026,
    val firstSelectedMonth: Int? = null,
    val lastSelectedMonth: Int? = null,
    val tuitionRangeMax: Int = 50_000,
    val durationMaxYears: Int = 5,
    val scholarshipFilter: Boolean? = null,
    val showLoader: Boolean = true
) {
    /**
     * Intake months: 1st tap = single month; 2nd tap = inclusive range between the two;
     * 3rd tap = reset and select only the tapped month (cycle repeats).
     */
    val selectedIntakeMonths: Set<Int>
        get() = when {
            firstSelectedMonth == null -> emptySet()
            lastSelectedMonth == null -> setOf(firstSelectedMonth)
            else -> (minOf(firstSelectedMonth, lastSelectedMonth)..maxOf(firstSelectedMonth, lastSelectedMonth)).toSet()
        }
}
