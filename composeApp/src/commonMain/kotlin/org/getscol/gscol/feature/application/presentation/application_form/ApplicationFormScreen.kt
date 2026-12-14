import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.getscol.gscol.core.helper.ObserveEffect
import org.getscol.gscol.core.helper.orFalse
import org.getscol.gscol.core.presentation.BaseScreen
import org.getscol.gscol.core.presentation.components.ApiResponseBottomSheet
import org.getscol.gscol.core.presentation.components.MaterialDropdown
import org.getscol.gscol.core.presentation.components.PrimaryButton
import org.getscol.gscol.feature.academic_form.presentation.DropDownUiModel
import org.getscol.gscol.feature.application.presentation.application_form.ApplicationFormScreenAction
import org.getscol.gscol.feature.application.presentation.application_form.ApplicationFormUIEffect
import org.getscol.gscol.feature.application.presentation.application_form.ApplicationFormUiState
import org.getscol.gscol.feature.application.presentation.application_form.ApplicationFormViewmodel
import org.getscol.gscol.feature.application.presentation.components.FormField
import org.getscol.gscol.feature.course_details.domain.model.CourseDetails
import org.getscol.gscol.navigation.Navigator
import org.getscol.gscol.navigation.Route
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import scol.composeapp.generated.resources.Res
import scol.composeapp.generated.resources.applications_form
import scol.composeapp.generated.resources.create_application
import scol.composeapp.generated.resources.intake
import scol.composeapp.generated.resources.program
import scol.composeapp.generated.resources.select_intake
import scol.composeapp.generated.resources.university


@Composable
fun ApplicationFormScreenRoute(
    courseDetails: CourseDetails,
    navigator: Navigator,
    viewmodel: ApplicationFormViewmodel = koinViewModel(
        key = "ApplicationForm-$courseDetails",
        parameters = { parametersOf(courseDetails) }
    )
) {
    val state by viewmodel.applicationFormUiState.collectAsState()
    val action = viewmodel::action

    ObserveEffect(viewmodel.applicationFormUiEffect) { effect ->
        when (effect) {
            is ApplicationFormUIEffect.NavigateToApplicationJourney -> {
                navigator.navigateTo(route = Route.Application(effect.applicationId), true)
            }
        }
    }


    BaseScreen(
        title = stringResource(Res.string.applications_form),
        showLoader = state.isLoading,
        onBackPress = { navigator.navigateBack() }) {
        AddApplicationContent(state, action)
    }

    ApiResponseBottomSheet(
        showBottomSheet = state.showApiResponseBottomSheet.orFalse(),
        isSuccess = state.isApiSuccess.orFalse(),
        message = if (state.isApiSuccess) state.successMsg else state.errorMsg,
        onDismiss = {
            if (state.isApiSuccess) {
                action(ApplicationFormScreenAction.OnNavigateToApplicationJourney)
            }
            action(ApplicationFormScreenAction.OnDismissApiResponseSheet)
        }
    )
}

@Composable
fun AddApplicationContent(
    state: ApplicationFormUiState?,
    action: (ApplicationFormScreenAction) -> Unit,
    modifier: Modifier = Modifier,
) {

    var intakeExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // University
        FormField(
            label = stringResource(Res.string.university),
            value = state?.universityName.orEmpty(),
        )

        // Program
        FormField(
            label = stringResource(Res.string.program),
            value = state?.courseName.orEmpty(),
        )

        // Intake
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = stringResource(Res.string.intake),
                fontSize = 13.sp,
                fontWeight = FontWeight.Normal,
                color = Color(0xFF666666),
            )
            MaterialDropdown(
                selectedValue = state?.selectedIntake.orEmpty(),
                placeholder = stringResource(Res.string.select_intake),
                options = state?.intakes?.map { DropDownUiModel(itemName = it) }.orEmpty(),
                expanded = intakeExpanded,
                onExpandedChange = { intakeExpanded = it },
                onOptionSelected = {
                    val intakeName = it.itemName
                    if (intakeName != null) {
                        action(ApplicationFormScreenAction.OnIntakeSelection(intakeName))
                    }
                },
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        // Submit button
        PrimaryButton(
            enabled = state?.enableCreateBtn.orFalse(),
            text = stringResource(Res.string.create_application),
            onClick = { action(ApplicationFormScreenAction.OnCreateApplication)},
            modifier = Modifier.padding(bottom = 10.dp),
        )
    }
}