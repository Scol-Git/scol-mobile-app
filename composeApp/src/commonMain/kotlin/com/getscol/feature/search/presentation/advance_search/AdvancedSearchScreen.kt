package com.getscol.feature.search.presentation.advance_search

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.serialization.json.Json
import com.getscol.core.components.AppDropdown
import com.getscol.core.components.DropdownOption
import com.getscol.core.presentation.BaseScreen
import com.getscol.currentYear
import com.getscol.navigation.Navigator
import com.getscol.navigation.Route
import com.getscol.theme.ScolTheme
import com.getscol.theme.appColors
import com.getscol.theme.color.AppColors
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.viewmodel.koinViewModel
import scol.composeapp.generated.resources.Res
import scol.composeapp.generated.resources.advanced_filters
import scol.composeapp.generated.resources.available
import scol.composeapp.generated.resources.course_hint
import scol.composeapp.generated.resources.duration
import scol.composeapp.generated.resources.duration_years_range
import scol.composeapp.generated.resources.month_apr
import scol.composeapp.generated.resources.month_aug
import scol.composeapp.generated.resources.month_dec
import scol.composeapp.generated.resources.month_feb
import scol.composeapp.generated.resources.month_jan
import scol.composeapp.generated.resources.month_jul
import scol.composeapp.generated.resources.month_jun
import scol.composeapp.generated.resources.month_mar
import scol.composeapp.generated.resources.month_may
import scol.composeapp.generated.resources.month_nov
import scol.composeapp.generated.resources.month_oct
import scol.composeapp.generated.resources.month_sep
import scol.composeapp.generated.resources.not_available
import scol.composeapp.generated.resources.scholarships
import scol.composeapp.generated.resources.search
import scol.composeapp.generated.resources.search_universities
import scol.composeapp.generated.resources.select_city
import scol.composeapp.generated.resources.select_country
import scol.composeapp.generated.resources.start_year_and_month
import scol.composeapp.generated.resources.tuition_range
import scol.composeapp.generated.resources.year
import kotlin.math.roundToInt

private const val TUITION_MAX = 50_000
private const val DURATION_YEARS_MAX = 5
private val SLIDER_THUMB_SIZE = 22.dp

private fun formatTuitionRangeLabel(maxUsd: Int): String {
    val maxPart =
        if (maxUsd >= TUITION_MAX) "50K+"
        else "${((maxUsd + 500).coerceAtLeast(0)) / 1000}K"
    return "$0K - $maxPart"
}

@Composable
private fun formatDurationRangeLabel(maxYears: Int): String {
    val y = maxYears.coerceIn(1, DURATION_YEARS_MAX)
    return pluralStringResource(Res.plurals.duration_years_range, y, y)
}

@Composable
fun AdvancedSearchScreenRoot(
    navigator: Navigator,
    viewModel: AdvancedSearchViewModel = koinViewModel()
) {
    LaunchedEffect(Unit) {
        viewModel.uiEffect.collect { effect ->
            when (effect) {
                is AdvancedSearchUiEffect.NavigateToResults -> {
                    navigator.navigateToRoute(
                        Route.SearchResults(
                            searchText = effect.searchText,
                            advancedParamsJson = Json.encodeToString(effect.advancedParams)
                        )
                    )
                }
            }
        }
    }
    val state by viewModel.state.collectAsState()
    val onAction = viewModel::onAction

    BaseScreen(
        title = stringResource(Res.string.search_universities),
        showLoader = state.showLoader,
        bgColorContent = appColors().customBackground,
        onBackPress = { navigator.navigateBack() }) {
        AdvancedSearchScreen(state, onAction)
    }

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdvancedSearchScreen(
    state: AdvancedSearchState,
    onAction: (AdvancedSearchAction) -> Unit,
) {
    val colors = appColors()
    val scrollState = rememberScrollState()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        AppDropdown(
            selectedOption = state.selectedCountry,
            options = state.countryOptions,
            onOptionSelected = { onAction(AdvancedSearchAction.CountrySelected(it)) },
            placeholder = stringResource(Res.string.select_country),
            modifier = Modifier.fillMaxWidth(),
            leadingIcon = Icons.Default.Flag
        )
        Spacer(modifier = Modifier.height(12.dp))
        AppDropdown(
            selectedOption = state.selectedCity,
            options = state.cityOptions,
            onOptionSelected = { onAction(AdvancedSearchAction.CitySelected(it)) },
            placeholder = stringResource(Res.string.select_city),
            modifier = Modifier.fillMaxWidth(),
            leadingIcon = Icons.Default.LocationCity
        )
        Spacer(modifier = Modifier.height(12.dp))
        AppDropdown(
            selectedOption = state.selectedCourse,
            options = state.courseOptions,
            onOptionSelected = { onAction(AdvancedSearchAction.CourseSelected(it)) },
            placeholder = stringResource(Res.string.course_hint),
            modifier = Modifier.fillMaxWidth(),
            leadingIcon = Icons.Default.School
        )
        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SectionTitle(
                text = stringResource(Res.string.start_year_and_month),
                colors = colors,
                modifier = Modifier.weight(1f)
            )
            AppDropdown(
                selectedOption = DropdownOption(
                    state.selectedIntakeYear.coerceIn(currentYear(), currentYear() + 5).toString(),
                    state.selectedIntakeYear.coerceIn(currentYear(), currentYear() + 5).toString()
                ),
                options = (currentYear()..currentYear() + 5).map {
                    DropdownOption(
                        it.toString(),
                        it.toString()
                    )
                },
                onOptionSelected = {
                    onAction(
                        AdvancedSearchAction.IntakeYearSelected(
                            it.id.toIntOrNull() ?: state.selectedIntakeYear
                        )
                    )
                },
                placeholder = stringResource(Res.string.year),
                modifier = Modifier.width(150.dp),
                leadingIcon = Icons.Default.CalendarMonth
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                1 to stringResource(Res.string.month_jan),
                2 to stringResource(Res.string.month_feb),
                3 to stringResource(Res.string.month_mar),
                4 to stringResource(Res.string.month_apr),
                5 to stringResource(Res.string.month_may),
                6 to stringResource(Res.string.month_jun)
            ).forEach { (month, label) ->
                IntakeMonthChip(
                    label = label,
                    selected = month in state.selectedIntakeMonths,
                    onClick = { onAction(AdvancedSearchAction.IntakeMonthSelected(month)) },
                    colors = colors,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                7 to stringResource(Res.string.month_jul),
                8 to stringResource(Res.string.month_aug),
                9 to stringResource(Res.string.month_sep),
                10 to stringResource(Res.string.month_oct),
                11 to stringResource(Res.string.month_nov),
                12 to stringResource(Res.string.month_dec)
            ).forEach { (month, label) ->
                IntakeMonthChip(
                    label = label,
                    selected = month in state.selectedIntakeMonths,
                    onClick = { onAction(AdvancedSearchAction.IntakeMonthSelected(month)) },
                    colors = colors,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Spacer(modifier = Modifier.height(28.dp))
        SectionTitle(
            text = stringResource(Res.string.advanced_filters),
            colors = colors
        )
        Spacer(modifier = Modifier.height(16.dp))
        FilterSlider(
            title = stringResource(Res.string.tuition_range),
            value = state.tuitionRangeMax,
            valueRange = 0..TUITION_MAX,
            valueLabel = { formatTuitionRangeLabel(it) },
            onValueCommitted = { onAction(AdvancedSearchAction.TuitionRangeChange(it)) },
            colors = colors,
            toValue = { it.toInt() }
        )
        Spacer(modifier = Modifier.height(16.dp))
        FilterSlider(
            title = stringResource(Res.string.duration),
            value = state.durationMaxYears,
            valueRange = 1..DURATION_YEARS_MAX,
            valueLabel = { formatDurationRangeLabel(it) },
            onValueCommitted = { onAction(AdvancedSearchAction.DurationChange(it)) },
            colors = colors,
            toValue = { it.roundToInt().coerceIn(1, DURATION_YEARS_MAX) }
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            stringResource(Res.string.scholarships),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = colors.customPrimaryText
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = {
                    onAction(
                        AdvancedSearchAction.ScholarshipFilterChange(
                            if (state.scholarshipFilter == true) null else true
                        )
                    )
                },
                shape = RoundedCornerShape(8.dp),
                border = filterBorder(state.scholarshipFilter == true, colors),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                colors = buttonDefaultsForFilter(state.scholarshipFilter == true, colors),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp)
            ) {
                Text(
                    stringResource(Res.string.available),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Button(
                onClick = {
                    onAction(
                        AdvancedSearchAction.ScholarshipFilterChange(
                            if (state.scholarshipFilter == false) null else false
                        )
                    )
                },
                shape = RoundedCornerShape(8.dp),
                border = filterBorder(state.scholarshipFilter == false, colors),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                colors = buttonDefaultsForFilter(state.scholarshipFilter == false, colors),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp)
            ) {
                Text(
                    stringResource(Res.string.not_available),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = { onAction(AdvancedSearchAction.Submit) },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.customPrimary,
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(12.dp),
        ) {
            Text(
                stringResource(Res.string.search),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(32.dp))
    }

}

/**
 * Slider that keeps the dragged value locally so dragging only recomposes this
 * component, then reports the final value to the ViewModel when the drag ends.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilterSlider(
    title: String,
    value: Int,
    valueRange: IntRange,
    valueLabel: @Composable (Int) -> String,
    onValueCommitted: (Int) -> Unit,
    colors: AppColors,
    toValue: (Float) -> Int,
) {
    var sliderValue by remember(value) { mutableFloatStateOf(value.toFloat()) }
    val currentValue = toValue(sliderValue)
    val sliderColors = SliderDefaults.colors(
        thumbColor = colors.customPrimary,
        activeTrackColor = colors.customPrimary,
        inactiveTrackColor = colors.customSecondary
    )
    val interactionSource = remember { MutableInteractionSource() }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = colors.customPrimaryText
            )
            Text(
                text = valueLabel(currentValue),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = colors.customPrimary
            )
        }
        Slider(
            value = sliderValue,
            onValueChange = { sliderValue = it },
            onValueChangeFinished = {
                // Glide freely while dragging, then settle on the final whole value.
                sliderValue = currentValue.toFloat()
                if (currentValue != value) onValueCommitted(currentValue)
            },
            valueRange = valueRange.first.toFloat()..valueRange.last.toFloat(),
            // Material insets the track by half the thumb width; offset that so the
            // track's start/end line up with the title and value label above it.
            modifier = Modifier
                .extendHorizontally(SLIDER_THUMB_SIZE / 2)
                .fillMaxWidth(),
            colors = sliderColors,
            interactionSource = interactionSource,
            thumb = {
                Box(
                    modifier = Modifier
                        .size(SLIDER_THUMB_SIZE)
                        .shadow(elevation = 2.dp, shape = CircleShape)
                        .background(Color.White, CircleShape)
                        .border(BorderStroke(5.dp, colors.customPrimary), CircleShape)
                )
            },
            track = { sliderState ->
                SliderDefaults.Track(
                    sliderState = sliderState,
                    modifier = Modifier.height(6.dp),
                    colors = sliderColors,
                    enabled = true,
                    drawStopIndicator = null,
                    thumbTrackGapSize = 0.dp,
                    trackInsideCornerSize = 3.dp
                )
            }
        )
    }
}

private fun Modifier.extendHorizontally(extra: Dp): Modifier = layout { measurable, constraints ->
    val extraPx = extra.roundToPx()
    if (!constraints.hasBoundedWidth) {
        val placeable = measurable.measure(constraints)
        return@layout layout(placeable.width, placeable.height) { placeable.place(0, 0) }
    }
    val placeable = measurable.measure(
        constraints.copy(
            minWidth = constraints.minWidth + extraPx * 2,
            maxWidth = constraints.maxWidth + extraPx * 2
        )
    )
    layout(placeable.width - extraPx * 2, placeable.height) {
        placeable.place(-extraPx, 0)
    }
}

@Composable
private fun SectionTitle(
    text: String,
    colors: AppColors,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = colors.customPrimaryText,
        modifier = modifier
    )
}

private fun filterBorder(selected: Boolean, colors: AppColors): BorderStroke =
    BorderStroke(
        width = 1.dp,
        color = if (selected) colors.customPrimary else colors.outline.copy(alpha = 0.5f)
    )

@Composable
private fun buttonDefaultsForFilter(
    selected: Boolean,
    colors: AppColors
): androidx.compose.material3.ButtonColors =
    ButtonDefaults.buttonColors(
        containerColor = if (selected) colors.customPrimary else colors.customBackground,
        contentColor = if (selected) Color.White else colors.customPrimaryText
    )

@Composable
private fun IntakeMonthChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    colors: AppColors,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(36.dp),
        shape = RoundedCornerShape(20.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) colors.customPrimary.copy(alpha = 0.2f) else colors.customSecondary,
            contentColor = if (selected) colors.customPrimary else colors.customPrimaryText
        ),
        border = if (selected) BorderStroke(1.dp, colors.customPrimary) else null,
        contentPadding = PaddingValues(horizontal = 2.dp, vertical = 0.dp),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp)
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip,
            textAlign = TextAlign.Center
        )
    }
}

@Preview
@Composable
private fun AdvancedSearchScreenPreview() {
    ScolTheme {
        Box(modifier = Modifier.background(appColors().customBackground)) {
            AdvancedSearchScreen(
                state = AdvancedSearchState(
                    selectedCountry = DropdownOption("1", "Canada"),
                    firstSelectedMonth = 3,
                    lastSelectedMonth = 5,
                    tuitionRangeMax = 25_000,
                    durationMaxYears = 3,
                    scholarshipFilter = true,
                    showLoader = false
                ),
                onAction = {}
            )
        }
    }
}
