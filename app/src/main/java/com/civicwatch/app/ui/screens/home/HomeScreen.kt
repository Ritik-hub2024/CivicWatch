package com.civicwatch.app.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.civicwatch.app.ui.components.PrimaryButton

@Composable
fun HomeScreen(onReportIssue: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(text = "Good day, citizen", style = MaterialTheme.typography.headlineSmall)
        Text(
            text = "Help keep your neighbourhood safe, accessible, and well maintained.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Card(modifier = Modifier.padding(top = 8.dp)) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(text = "See something that needs attention?", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "Share a civic issue with the right local team.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        PrimaryButton(text = "Report an issue", onClick = onReportIssue)
    }
}
