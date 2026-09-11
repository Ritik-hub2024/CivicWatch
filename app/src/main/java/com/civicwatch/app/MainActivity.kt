package com.civicwatch.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.civicwatch.app.ui.navigation.AppNavHost
import com.civicwatch.app.ui.theme.CivicWatchTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CivicWatchTheme {
                AppNavHost()
            }
        }
    }
}
