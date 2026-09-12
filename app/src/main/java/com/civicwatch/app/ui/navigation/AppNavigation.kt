package com.civicwatch.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.civicwatch.app.ui.screens.activity.ActivityScreen
import com.civicwatch.app.ui.screens.complaints.ComplaintDetailsScreen
import com.civicwatch.app.ui.screens.complaints.ComplaintResolutionScreen
import com.civicwatch.app.ui.screens.complaints.ComplaintsScreen
import com.civicwatch.app.ui.screens.home.HomeScreen
import com.civicwatch.app.ui.screens.login.LoginScreen
import com.civicwatch.app.ui.screens.map.CivicMapScreen
import com.civicwatch.app.ui.screens.profile.ProfileScreen
import com.civicwatch.app.ui.screens.report.CameraCaptureScreen
import com.civicwatch.app.ui.screens.report.CameraReviewScreen
import com.civicwatch.app.ui.screens.report.ReportAiReviewScreen
import com.civicwatch.app.ui.screens.report.ReportDescriptionScreen
import com.civicwatch.app.ui.screens.report.ReportEvidenceScreen
import com.civicwatch.app.ui.screens.report.ReportFinalReviewScreen
import com.civicwatch.app.ui.screens.report.ReportIssueScreen
import com.civicwatch.app.ui.screens.report.ReportLocationScreen
import com.civicwatch.app.ui.screens.report.ReportSubcategoryScreen
import com.civicwatch.app.ui.screens.report.ReportSubmittedScreen
import com.civicwatch.app.ui.screens.splash.SplashScreen
import com.civicwatch.app.viewmodel.AuthViewModel
import com.civicwatch.app.viewmodel.ComplaintsViewModel
import com.civicwatch.app.viewmodel.HomeViewModel
import com.civicwatch.app.viewmodel.ReportIssueViewModel

sealed class AppDestination(val route: String, val label: String, val iconLabel: String) {
    object Splash : AppDestination(route = "splash", label = "Splash", iconLabel = "")
    object Login : AppDestination(route = "login", label = "Login", iconLabel = "")
    object Home : AppDestination(route = "home", label = "Home", iconLabel = "H")
    object ReportIssue : AppDestination(route = "report_issue", label = "Report issue", iconLabel = "!")
    object ReportSubcategory : AppDestination(route = "report_subcategory", label = "Report details", iconLabel = "")
    object ReportEvidence : AppDestination(route = "report_evidence", label = "Report evidence", iconLabel = "")
    object ReportCamera : AppDestination(route = "report_camera", label = "Capture evidence", iconLabel = "")
    object ReportCameraReview : AppDestination(route = "report_camera_review", label = "Review evidence", iconLabel = "")
    object ReportDescription : AppDestination(route = "report_description", label = "Report description", iconLabel = "")
    object ReportLocation : AppDestination(route = "report_location", label = "Report location", iconLabel = "")
    object ReportAiReview : AppDestination(route = "report_ai_review", label = "AI review", iconLabel = "")
    object ReportFinalReview : AppDestination(route = "report_final_review", label = "Final review", iconLabel = "")
    object ReportSubmitted : AppDestination(route = "report_submitted", label = "Submitted", iconLabel = "")
    object Complaints : AppDestination(route = "complaints", label = "Reports", iconLabel = "R")
    object ComplaintDetails : AppDestination(route = "complaint_details/{complaintId}", label = "Report details", iconLabel = "") {
        fun routeFor(complaintId: String) = "complaint_details/$complaintId"
    }
    object ComplaintResolution : AppDestination(route = "complaint_resolution/{complaintId}", label = "Resolution", iconLabel = "") {
        fun routeFor(complaintId: String) = "complaint_resolution/$complaintId"
    }
    object Map : AppDestination(route = "map", label = "Map", iconLabel = "M")
    object Activity : AppDestination(route = "activity", label = "Activity", iconLabel = "A")
    object Profile : AppDestination(route = "profile", label = "Profile", iconLabel = "P")
    object CivicCopilot : AppDestination(route = "civic_copilot", label = "AI Copilot", iconLabel = "AI")
}

private val bottomNavDestinations = listOf(
    AppDestination.Home,
    AppDestination.Map,
    AppDestination.Complaints,
    AppDestination.Activity,
    AppDestination.Profile
)

@Composable
fun AppNavHost(
    homeViewModel: HomeViewModel,
    authViewModel: AuthViewModel,
    complaintsViewModel: ComplaintsViewModel,
    reportIssueViewModel: ReportIssueViewModel,
    darkTheme: Boolean,
    onDarkThemeChanged: (Boolean) -> Unit,
    navController: NavHostController = rememberNavController()
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val showBottomBar = bottomNavDestinations.any { it.route == currentDestination?.route }
    val homeUiState by homeViewModel.uiState.collectAsState()
    val authUiState by authViewModel.uiState.collectAsState()
    val complaintsUiState by complaintsViewModel.uiState.collectAsState()
    val reportUiState by reportIssueViewModel.uiState.collectAsState()

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                BottomNavBar(
                    navController = navController,
                    currentDestination = currentDestination
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppDestination.Splash.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(AppDestination.Splash.route) {
                SplashScreen(
                    onContinue = {
                        navController.navigate(AppDestination.Login.route) {
                            popUpTo(AppDestination.Splash.route) { inclusive = true }
                        }
                    }
                )
            }
            composable(AppDestination.Login.route) {
                LoginScreen(
                    uiState = authUiState,
                    onSignIn = authViewModel::signIn,
                    onRegister = authViewModel::register,
                    onAuthenticated = {
                        navController.navigate(AppDestination.Home.route) {
                            popUpTo(AppDestination.Login.route) { inclusive = true }
                        }
                    }
                )
            }
            composable(AppDestination.Home.route) {
                HomeScreen(
                    uiState = homeUiState,
                    onReportIssue = {
                        reportIssueViewModel.startNewReport()
                        navController.navigate(AppDestination.ReportIssue.route)
                    },
                    onQuickReport = { category ->
                        reportIssueViewModel.startNewReport()
                        reportIssueViewModel.selectCategory(category)
                        navController.navigate(AppDestination.ReportIssue.route)
                    },
                    onViewReports = { navController.navigate(AppDestination.Complaints.route) },
                    onComplaintClick = { id -> navController.navigate(AppDestination.ComplaintDetails.routeFor(id)) },
                    onProfileClick = { navController.navigate(AppDestination.Profile.route) },
                    onMarkNotificationsRead = homeViewModel::markNotificationsRead,
                    onOpenCopilot = { navController.navigate(AppDestination.CivicCopilot.route) }
                )
            }
            composable(AppDestination.ReportIssue.route) {
                ReportIssueScreen(
                    uiState = reportUiState,
                    onSelectCategory = reportIssueViewModel::selectCategory,
                    onContinue = { navController.navigate(AppDestination.ReportSubcategory.route) },
                    onBack = { navController.navigateUp() }
                )
            }
            composable(AppDestination.ReportSubcategory.route) {
                ReportSubcategoryScreen(
                    uiState = reportUiState,
                    subcategories = reportIssueViewModel.subcategoriesFor(reportUiState.selectedCategory),
                    onSelectSubcategory = reportIssueViewModel::selectSubcategory,
                    onContinue = { navController.navigate(AppDestination.ReportEvidence.route) },
                    onBack = { navController.navigateUp() }
                )
            }
            composable(AppDestination.ReportEvidence.route) {
                ReportEvidenceScreen(
                    uiState = reportUiState,
                    onOpenCamera = { navController.navigate(AppDestination.ReportCamera.route) },
                    onGalleryPicked = reportIssueViewModel::addGalleryEvidence,
                    onRemoveEvidence = reportIssueViewModel::removeEvidence,
                    onClearEvidence = reportIssueViewModel::clearEvidence,
                    onAutoFill = reportIssueViewModel::autoFillFromEvidence,
                    onContinue = { navController.navigate(AppDestination.ReportDescription.route) },
                    onBack = { navController.navigateUp() }
                )
            }
            composable(AppDestination.ReportCamera.route) {
                CameraCaptureScreen(
                    onPhotoCaptured = { uri ->
                        reportIssueViewModel.setPendingCameraEvidence(uri)
                        navController.navigate(AppDestination.ReportCameraReview.route)
                    },
                    onBack = { navController.navigateUp() }
                )
            }
            composable(AppDestination.ReportCameraReview.route) {
                CameraReviewScreen(
                    pendingUri = reportUiState.pendingCameraUri,
                    onRetake = {
                        reportIssueViewModel.discardPendingCameraEvidence()
                        navController.popBackStack(AppDestination.ReportCamera.route, inclusive = false)
                    },
                    onUsePhoto = {
                        reportIssueViewModel.confirmPendingCameraEvidence()
                        navController.popBackStack(AppDestination.ReportEvidence.route, inclusive = false)
                    },
                    onBack = {
                        reportIssueViewModel.discardPendingCameraEvidence()
                        navController.popBackStack(AppDestination.ReportEvidence.route, inclusive = false)
                    }
                )
            }
            composable(AppDestination.ReportDescription.route) {
                ReportDescriptionScreen(
                    uiState = reportUiState,
                    onTitleChanged = reportIssueViewModel::updateTitle,
                    onDescriptionChanged = reportIssueViewModel::updateDescription,
                    onSeverityChanged = reportIssueViewModel::updateSeverity,
                    onVoiceParsed = reportIssueViewModel::applyVoiceTranscript,
                    onContinue = { navController.navigate(AppDestination.ReportLocation.route) },
                    onBack = { navController.navigateUp() }
                )
            }
            composable(AppDestination.ReportLocation.route) {
                ReportLocationScreen(
                    uiState = reportUiState,
                    onRequestLocation = reportIssueViewModel::fetchCurrentLocation,
                    onPermissionDenied = reportIssueViewModel::locationPermissionDenied,
                    onSaveManualLocation = reportIssueViewModel::saveManualLocation,
                    onContinue = { navController.navigate(AppDestination.ReportAiReview.route) },
                    onBack = { navController.navigateUp() }
                )
            }
            composable(AppDestination.ReportAiReview.route) {
                ReportAiReviewScreen(
                    uiState = reportUiState,
                    onRetry = reportIssueViewModel::requestAiAnalysis,
                    onAccept = reportIssueViewModel::setAiSuggestionsAccepted,
                    onContinue = { navController.navigate(AppDestination.ReportFinalReview.route) },
                    onBack = { navController.navigateUp() }
                )
            }
            composable(AppDestination.ReportFinalReview.route) {
                ReportFinalReviewScreen(
                    uiState = reportUiState,
                    onEditCategory = { navController.popBackStack(AppDestination.ReportIssue.route, inclusive = false) },
                    onEditSubcategory = { navController.popBackStack(AppDestination.ReportSubcategory.route, inclusive = false) },
                    onEditEvidence = { navController.popBackStack(AppDestination.ReportEvidence.route, inclusive = false) },
                    onEditDescription = { navController.popBackStack(AppDestination.ReportDescription.route, inclusive = false) },
                    onEditLocation = { navController.popBackStack(AppDestination.ReportLocation.route, inclusive = false) },
                    onSubmit = { reportIssueViewModel.submit(authUiState.citizen?.email) },
                    onSubmissionSuccess = { navController.navigate(AppDestination.ReportSubmitted.route) },
                    onBack = { navController.navigateUp() }
                )
            }
            composable(AppDestination.ReportSubmitted.route) {
                ReportSubmittedScreen(
                    uiState = reportUiState,
                    onTrackComplaint = {
                        navController.navigate(AppDestination.Complaints.route) {
                            popUpTo(AppDestination.ReportIssue.route) { inclusive = true }
                        }
                    },
                    onBackToHome = {
                        navController.navigate(AppDestination.Home.route) {
                            popUpTo(AppDestination.ReportIssue.route) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }
            composable(AppDestination.Complaints.route) {
                ComplaintsScreen(
                    uiState = complaintsUiState,
                    onSelectTab = complaintsViewModel::selectTab,
                    onComplaintSelected = { id -> navController.navigate(AppDestination.ComplaintDetails.routeFor(id)) },
                    onReportIssue = {
                        reportIssueViewModel.startNewReport()
                        navController.navigate(AppDestination.ReportIssue.route)
                    },
                    onRetry = complaintsViewModel::retry
                )
            }
            composable(AppDestination.ComplaintDetails.route) { entry ->
                val id = entry.arguments?.getString("complaintId").orEmpty()
                LaunchedEffect(id) {
                    if (id.isNotBlank()) {
                        complaintsViewModel.refreshComplaint(id)
                    }
                }
                val complaint = complaintsUiState.complaints.firstOrNull { it.id == id }
                ComplaintDetailsScreen(
                    complaint = complaint,
                    actionInProgress = complaintsUiState.actionInProgress,
                    actionMessage = complaintsUiState.actionMessage,
                    onBack = { navController.navigateUp() },
                    onViewResolution = { navController.navigate(AppDestination.ComplaintResolution.routeFor(id)) },
                    onVerify = { complaintsViewModel.verifyResolved(id) },
                    onReopen = { reason -> complaintsViewModel.reopen(id, reason) }
                )
            }
            composable(AppDestination.ComplaintResolution.route) { entry ->
                val id = entry.arguments?.getString("complaintId").orEmpty()
                LaunchedEffect(id) {
                    if (id.isNotBlank()) {
                        complaintsViewModel.refreshComplaint(id)
                    }
                }
                val complaint = complaintsUiState.complaints.firstOrNull { it.id == id }
                ComplaintResolutionScreen(
                    complaint = complaint,
                    actionInProgress = complaintsUiState.actionInProgress,
                    actionMessage = complaintsUiState.actionMessage,
                    onBack = { navController.navigateUp() },
                    onVerify = { complaintsViewModel.verifyResolved(id) },
                    onReopen = { reason -> complaintsViewModel.reopen(id, reason) }
                )
            }
            composable(AppDestination.Map.route) {
                CivicMapScreen(
                    complaints = complaintsUiState.complaints,
                    onComplaintSelected = { id -> navController.navigate(AppDestination.ComplaintDetails.routeFor(id)) }
                )
            }
            composable(AppDestination.Activity.route) {
                ActivityScreen(
                    uiState = complaintsUiState,
                    onComplaintSelected = { id -> navController.navigate(AppDestination.ComplaintDetails.routeFor(id)) }
                )
            }
            composable(AppDestination.Profile.route) {
                ProfileScreen(
                    citizen = authUiState.citizen,
                    complaints = complaintsUiState.complaints,
                    darkMode = darkTheme,
                    onDarkModeChange = onDarkThemeChanged,
                    onSignOut = {
                        authViewModel.signOut()
                        navController.navigate(AppDestination.Login.route) {
                            popUpTo(AppDestination.Home.route) { inclusive = true }
                        }
                    }
                )
            }
            composable(AppDestination.CivicCopilot.route) {
                com.civicwatch.app.ui.screens.copilot.CivicCopilotScreen(
                    complaints = complaintsUiState.complaints,
                    onOpenComplaint = { id -> navController.navigate(AppDestination.ComplaintDetails.routeFor(id)) },
                    onStartReport = {
                        reportIssueViewModel.startNewReport()
                        navController.navigate(AppDestination.ReportIssue.route)
                    },
                    onBack = { navController.navigateUp() }
                )
            }
        }
    }
}

@Composable
fun BottomNavBar(
    navController: NavHostController,
    currentDestination: NavDestination?
) {
    NavigationBar {
        bottomNavDestinations.forEach { destination ->
            val isSelected = currentDestination?.route == destination.route
            NavigationBarItem(
                selected = isSelected,
                onClick = {
                    navController.navigate(destination.route) {
                        popUpTo(AppDestination.Home.route) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = {
                    val icon = when (destination) {
                        AppDestination.Home -> Icons.Default.Home
                        AppDestination.Map -> Icons.Default.Map
                        AppDestination.Complaints -> Icons.AutoMirrored.Filled.Assignment
                        AppDestination.Activity -> Icons.Default.NotificationsActive
                        AppDestination.Profile -> Icons.Default.Person
                        else -> Icons.Default.Home
                    }
                    Icon(icon, contentDescription = destination.label)
                },
                label = { Text(text = destination.label.uppercase(), style = MaterialTheme.typography.labelSmall) },
                alwaysShowLabel = true,
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    indicatorColor = Color.Transparent
                )
            )
        }
    }
}
