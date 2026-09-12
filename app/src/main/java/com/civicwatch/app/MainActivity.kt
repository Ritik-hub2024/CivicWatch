package com.civicwatch.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.civicwatch.app.ui.navigation.AppNavHost
import com.civicwatch.app.ui.theme.CivicWatchTheme
import com.civicwatch.app.viewmodel.HomeViewModel
import com.civicwatch.app.viewmodel.AuthViewModel
import com.civicwatch.app.viewmodel.ComplaintsViewModel
import com.civicwatch.app.viewmodel.ReportIssueViewModel

class MainActivity : ComponentActivity() {
    private val homeViewModel: HomeViewModel by viewModels()
    private val authViewModel: AuthViewModel by viewModels()
    private val complaintsViewModel: ComplaintsViewModel by viewModels()
    private val reportIssueViewModel: ReportIssueViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        com.civicwatch.app.data.network.CivicNetworkConfig.init(this)
        enableEdgeToEdge()
        setContent {
            var darkTheme by rememberSaveable { mutableStateOf(false) }
            CivicWatchTheme(darkTheme = darkTheme) {
                AppNavHost(
                    homeViewModel = homeViewModel,
                    authViewModel = authViewModel,
                    complaintsViewModel = complaintsViewModel,
                    reportIssueViewModel = reportIssueViewModel,
                    darkTheme = darkTheme,
                    onDarkThemeChanged = { darkTheme = it }
                )
            }
        }
    }
}
