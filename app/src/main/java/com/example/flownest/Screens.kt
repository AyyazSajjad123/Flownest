package com.flownest.featureflows

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun PlaceholderScreen(title: String, onPrimary: () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(16.dp))
            Button(onClick = onPrimary) { Text("Continue") }
        }
    }
}

@Composable
fun DailyBoardScreen(onOpenBuilder: () -> Unit, onInsights: () -> Unit, onTemplates: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Daily Board", style = MaterialTheme.typography.headlineSmall)
        Button(onClick = onOpenBuilder) { Text("Open Flow Builder") }
        Button(onClick = onInsights) { Text("Open Insights") }
        Button(onClick = onTemplates) { Text("Open Templates") }
    }
}

@Composable
fun FlowBuilderScreen(onBack: () -> Unit) {
    PlaceholderScreen(title = "Flow Builder", onPrimary = onBack)
}

@Composable
fun TemplatesScreen(onBack: () -> Unit) {
    PlaceholderScreen(title = "Templates", onPrimary = onBack)
}
