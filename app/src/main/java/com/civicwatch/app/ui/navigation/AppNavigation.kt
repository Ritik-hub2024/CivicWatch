package com.civicwatch.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.civicwatch.app.ui.screens.complaints.ComplaintsScreen
import com.civicwatch.app.ui.screens.home.HomeScreen
import com.civicwatch.app.ui.screens.login.LoginScreen
import com.civicwatch.app.ui.screens.map.CivicMapScreen
import com.civicwatch.app.ui.screens.profile.ProfileScreen
import com.civicwatch.app.ui.screens.report.ReportIssueScreen
import com.civicwatch.app.ui.screens.splash.SplashScreen

sealed class AppDestination(val route: String, val label: String, val iconLabel: String) {
    object Splash : AppDestination(route = "splash", label = "Splash", iconLabel = "")
    object Login : AppDestination(route = "login", label = "Login", iconLabel = "")
    object Home : AppDestination(route = "home", label = "Home", iconLabel = "H")
    object ReportIssue : AppDestination(route = "report_issue", label = "Report issue", iconLabel = "!")
    object Complaints : AppDestination(route = "complaints", label = "Reports", iconLabel = "R")
    object Map : AppDestination(route = "map", label = "Map", iconLabel = "M")
    object Profile : AppDestination(route = "profile", label = "Profile", iconLabel = "P")
}

private val bottomNavDestinations = listOf(
    AppDestination.Home,
    AppDestination.Map,
    AppDestination.Complaints,
    AppDestination.Profile
)

@Composable
fun AppNavHost(navController: NavHostController = rememberNavController()) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val showBottomBar = bottomNavDestinations.any { it.route == currentDestination?.route }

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
                    onContinue = {
                        navController.navigate(AppDestination.Home.route) {
                            popUpTo(AppDestination.Login.route) { inclusive = true }
                        }
                    }
                )
            }
            composable(AppDestination.Home.route) {
                HomeScreen(onReportIssue = { navController.navigate(AppDestination.ReportIssue.route) })
            }
            composable(AppDestination.ReportIssue.route) {
                ReportIssueScreen(onBack = { navController.navigateUp() })
            }
            composable(AppDestination.Complaints.route) { ComplaintsScreen() }
            composable(AppDestination.Map.route) { CivicMapScreen() }
            composable(AppDestination.Profile.route) { ProfileScreen() }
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
            NavigationBarItem(
                selected = currentDestination?.route == destination.route,
                onClick = {
                    navController.navigate(destination.route) {
                        popUpTo(AppDestination.Home.route) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = { Text(text = destination.iconLabel) },
                label = { Text(text = destination.label) }
            )
        }
    }
}
