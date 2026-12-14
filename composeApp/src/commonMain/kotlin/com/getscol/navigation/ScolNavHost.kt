package com.getscol.navigation

import ApplicationFormScreenRoute
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.toRoute
import kotlinx.serialization.json.Json
import com.getscol.auth.presentation.splash.SplashScreen
import com.getscol.core.helper.composableNoAnimation
import com.getscol.core.helper.fromNavJson
import com.getscol.feature.academic_form.presentation.AcademicFormRoute
import com.getscol.feature.application.presentation.application_details.ApplicationDetailsRoute
import com.getscol.feature.application.presentation.application_screen.ApplicationListScreenRoute
import com.getscol.feature.application.presentation.application_screen.ApplicationListViewmodel
import com.getscol.feature.application.presentation.application_status_tracker.ApplicationStatusScreenRoute
import com.getscol.feature.auth.presentation.forgotpassword.ForgotPasswordScreenRoot
import com.getscol.feature.auth.presentation.login.LoginScreenRoot
import com.getscol.feature.auth.presentation.otp.OtpVerificationScreenRoot
import com.getscol.feature.auth.presentation.registration.RegistrationScreenRoot
import com.getscol.feature.auth.presentation.resetpassword.ResetPasswordRoute
import com.getscol.feature.common_media.presentation.InAppWebViewScreenRoot
import com.getscol.feature.compare.presentation.FavouriteScreenRoot
import com.getscol.feature.consultant.presentation.consultant.ConsultantScreenRoot
import com.getscol.feature.consultant.presentation.details.ConsultantDetailsScreenRoot
import com.getscol.feature.course_details.domain.model.CourseDetails
import com.getscol.feature.course_details.presentation.course_details.CourseDetailsScreenRoot
import com.getscol.feature.home.presentation.HomeScreenRoot
import com.getscol.feature.home.presentation.InEligibleScreenRoute
import com.getscol.feature.profile.presentation.ProfileScreenRoute
import com.getscol.feature.profile.presentation.delete_account.DeleteAccountScreenRoute
import com.getscol.feature.profile.presentation.edit_profile.EditProfileScreenRoute
import com.getscol.feature.search.domain.model.AdvancedSearchParams
import com.getscol.feature.search.presentation.advance_search.AdvancedSearchScreenRoot
import com.getscol.feature.search.presentation.search.SearchScreenRoot
import com.getscol.feature.search.presentation.search_result.SearchResultsScreenRoot
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ScolNavHost(
    navController: NavHostController,
    navigator: Navigator,
) {
    NavHost(
        navController = navController,
        startDestination = Route.Splash,
    ) {
        composableNoAnimation<Route.Splash> {
            SplashScreen(
                onNavigateToHome = {
                    navController.navigate(Route.HomeRoute) {
                        popUpTo(Route.Splash) { inclusive = true }
                    }
                }
            )
        }

        composableNoAnimation<Route.HomeRoute> {
            HomeScreenRoot(navigator = navigator)
        }
        composableNoAnimation<Route.Search> {
            SearchScreenRoot(navigator = navigator)
        }
        composableNoAnimation<Route.SearchResults> { backStackEntry ->
            val args = backStackEntry.toRoute<Route.SearchResults>()
            val advancedParams = args.advancedParamsJson?.let { json ->
                try {
                    Json.decodeFromString<AdvancedSearchParams>(json)
                } catch (_: Exception) {
                    null
                }
            }
            SearchResultsScreenRoot(
                searchText = args.searchText,
                advancedParams = advancedParams,
                navigator = navigator
            )
        }
        composableNoAnimation<Route.AdvancedSearch> {
            AdvancedSearchScreenRoot(navigator = navigator)
        }
        composableNoAnimation<Route.FavouriteRoute> {
            FavouriteScreenRoot(navigator = navigator)
        }
        composableNoAnimation<Route.Profile> {
            ProfileScreenRoute(navigator = navigator)
        }
        composableNoAnimation<Route.EditProfile> {
            EditProfileScreenRoute(navigator = navigator)
        }
        composableNoAnimation<Route.DeleteAccount> {
            DeleteAccountScreenRoute(navigator = navigator)
        }
        composableNoAnimation<Route.Consultant> {
            ConsultantScreenRoot(navigator = navigator)
        }
        composableNoAnimation<Route.ConsultantDetails> { backStackEntry ->
            val args = backStackEntry.toRoute<Route.ConsultantDetails>()
            ConsultantDetailsScreenRoot(
                consultantId = args.consultantId,
                navigator = navigator,
            )
        }
        composableNoAnimation<Route.Login> {
            LoginScreenRoot(navigator = navigator)
        }
        composableNoAnimation<Route.SignUp> {
            RegistrationScreenRoot(navigator = navigator)
        }
        composableNoAnimation<Route.ForgotPassword> {
            ForgotPasswordScreenRoot(navigator = navigator)
        }
        composableNoAnimation<Route.OtpVerification> { backStackEntry ->
            val args = backStackEntry.toRoute<Route.OtpVerification>()
            OtpVerificationScreenRoot(navigator = navigator, otpNumber = args.otp.orEmpty())
        }
        composableNoAnimation<Route.ResetPassword> {
            ResetPasswordRoute(navigator = navigator)
        }
        composableNoAnimation<Route.AcademicForm> {
            AcademicFormRoute(navigator)
        }
        composableNoAnimation<Route.CourseDetails> { backStackEntry ->
            val args = backStackEntry.toRoute<Route.CourseDetails>()
            CourseDetailsScreenRoot(courseId = args.courseId, navigator = navigator)
        }
        composableNoAnimation<Route.CourseVideoPlayer> { backStackEntry ->
            val args = backStackEntry.toRoute<Route.CourseVideoPlayer>()
            InAppWebViewScreenRoot(title = args.title, url = args.videoUrl, navigator = navigator)
        }
        composableNoAnimation<Route.WebViewRoute> { backStackEntry ->
            val args = backStackEntry.toRoute<Route.WebViewRoute>()
            InAppWebViewScreenRoot(title = args.title, url = args.url, navigator = navigator)
        }

        composableNoAnimation<Route.InEligibleScreen> {
            InEligibleScreenRoute(navigator = navigator)
        }
        composableNoAnimation<Route.InEligibleScreen> {
            InEligibleScreenRoute(navigator = navigator)

        }
        composableNoAnimation<Route.ApplicationFormRoute> {
            val args = it.toRoute<Route.ApplicationFormRoute>()
            val courseDetails = args.courseDetails.fromNavJson<CourseDetails>()
            ApplicationFormScreenRoute(courseDetails = courseDetails, navigator = navigator)
        }

        composableNoAnimation<Route.ApplicationStatusTrackerRoute> { backStackEntry ->
            val args = backStackEntry.toRoute<Route.ApplicationStatusTrackerRoute>()
            ApplicationStatusScreenRoute(navigator = navigator, applicationId = args.applicationId)
        }

        composableNoAnimation<Route.ApplicationList> { backStackEntry ->
            // Scope ViewModel to HomeRoute entry (always alive)
            val homeEntry = remember(backStackEntry) {
                try {
                    navController.getBackStackEntry<Route.HomeRoute>()
                } catch (e: Exception) {
                    null
                }
            }
            // Koin handles repo injection automatically
            val viewModel: ApplicationListViewmodel = if (homeEntry != null) koinViewModel(
                viewModelStoreOwner = homeEntry
            ) else koinViewModel()

            ApplicationListScreenRoute(navigator, viewModel)
        }

        composableNoAnimation<Route.Application> {
            val args = it.toRoute<Route.Application>()
            val applicationId = args.applicationId
            ApplicationDetailsRoute(navigator, applicationId)
        }
    }
}