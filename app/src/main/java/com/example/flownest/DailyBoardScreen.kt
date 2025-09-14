package com.flownest.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.flownest.app.core.model.Step

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyBoardScreen(
    onCreate: () -> Unit,
    onInsights: () -> Unit,
    vm: DailyBoardViewModel = hiltViewModel()
) {
    val itemsState by vm.uiState.collectAsState(initial = emptyList())

    Scaffold(
        topBar = { TopAppBar(title = { Text("FlowNest — Today") }) }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onCreate) { Text("New flow") }
                OutlinedButton(onClick = onInsights) { Text("Insights") }
            }
            Spacer(Modifier.height(12.dp))

            if (itemsState.isEmpty()) {
                EmptyState(onCreate)
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(itemsState, key = { it.id }) { item ->
                        ElevatedCard(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                Text("Streak: ${item.streak}  ${if (item.todayDone) "• Done today" else ""}")
                                StepsRow(item.steps)
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                    Button(onClick = {
                                        val first = item.steps.firstOrNull()
                                        if (first != null) vm.checkinFirstStep(item.id, first.id)
                                    }, enabled = !item.todayDone) { Text("One-tap check-in") }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyState(onCreate: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(top = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Nothing scheduled right now", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        Text("Create a flow with an anchor time, and it will appear here within ±2 hours.")
        Spacer(Modifier.height(16.dp))
        Button(onClick = onCreate) { Text("Create your first flow") }
    }
}

@Composable
private fun StepsRow(steps: List<Step>) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
        steps.forEach { s ->
            AssistChip(onClick = {}, label = { Text(s.title) })
            Spacer(Modifier.width(6.dp))
        }
    }
}
